#!/usr/bin/env node
/**
 * PerkPulse Admin CLI for reviewing PENDING_VERIFICATION Google Play recharge code requests.
 *
 * Usage (requires GOOGLE_APPLICATION_CREDENTIALS or gcloud ADC pointing to the project):
 *   node backend/scripts/review_redemptions.mjs list
 *   node backend/scripts/review_redemptions.mjs approve <REDEMPTION_ID> "Sent to user email"
 *   node backend/scripts/review_redemptions.mjs reject <REDEMPTION_ID> "Duplicate account / fraud check failed"
 */
import crypto from "node:crypto";
import admin from "firebase-admin";
import { getFirestore, FieldValue } from "firebase-admin/firestore";

const PROJECT_ID = process.env.GCP_PROJECT_ID || "circular-ember-x3zd3";
const DATABASE_ID = process.env.FIRESTORE_DATABASE_ID || "perkpulse-db";

if (!admin.apps.length) {
  admin.initializeApp({ projectId: PROJECT_ID });
}
const db = getFirestore(admin.app(), DATABASE_ID);

const [, , action, redemptionId, note = ""] = process.argv;

async function main() {
  if (action === "list") {
    const snap = await db
      .collection("redemptions")
      .where("status", "==", "PENDING_VERIFICATION")
      .limit(50)
      .get();
    if (snap.empty) {
      console.log("No pending redemptions.");
      return;
    }
    snap.forEach((doc) => {
      const d = doc.data();
      console.log(`${d.id} | ${d.rewardTitle} | ${d.cost} VP | ${d.regionCode} | ${d.deliveryEmail} | owner=${d.ownerId}`);
    });
    return;
  }

  if ((action === "approve" || action === "reject") && redemptionId) {
    await db.runTransaction(async (tx) => {
      const ref = db.collection("redemptions").doc(redemptionId);
      const snap = await tx.get(ref);
      if (!snap.exists) throw new Error(`Redemption ${redemptionId} not found.`);
      const data = snap.data();
      if (data.status !== "PENDING_VERIFICATION") {
        throw new Error(`Cannot transition ${redemptionId} from status ${data.status}.`);
      }

      if (action === "approve") {
        tx.update(ref, {
          status: "DELIVERED",
          adminNote: note || "Fulfilled via authorized distributor",
          reviewedAt: FieldValue.serverTimestamp()
        });
        console.log(`Approved ${redemptionId} -> DELIVERED.`);
      } else {
        tx.update(ref, {
          status: "REJECTED",
          adminNote: note || "Failed verification — Voucher Points refunded",
          reviewedAt: FieldValue.serverTimestamp()
        });
        // Atomic refund back to user wallet
        const walletRef = db.collection("wallets").doc(data.ownerId);
        tx.update(walletRef, {
          voucherPoints: FieldValue.increment(Number(data.cost || 0)),
          updatedAt: FieldValue.serverTimestamp()
        });
        const ledgerId = `ldg_ref_${crypto.randomBytes(5).toString("hex")}`;
        tx.set(db.collection("ledgers").doc(ledgerId), {
          id: ledgerId,
          ownerId: data.ownerId,
          walletType: "VOUCHER_POINTS",
          direction: "EARN",
          amount: Number(data.cost || 0),
          title: `Refund: ${data.rewardTitle}`,
          status: "REFUNDED",
          createdAt: FieldValue.serverTimestamp()
        });
        console.log(`Rejected ${redemptionId} -> REJECTED and refunded ${data.cost} VP to ${data.ownerId}.`);
      }
    });
    return;
  }

  console.log("Usage:");
  console.log("  node backend/scripts/review_redemptions.mjs list");
  console.log("  node backend/scripts/review_redemptions.mjs approve <REDEMPTION_ID> [note]");
  console.log("  node backend/scripts/review_redemptions.mjs reject <REDEMPTION_ID> [reason]");
}

main().catch((err) => {
  console.error(err.message || err);
  process.exit(1);
});
