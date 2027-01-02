import crypto from "node:crypto";
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";
import express from "express";
import admin from "firebase-admin";
import { getFirestore, FieldValue } from "firebase-admin/firestore";

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const PORT = Number(process.env.PORT || 8080);
const PROJECT_ID = process.env.GCP_PROJECT_ID || process.env.GOOGLE_CLOUD_PROJECT || "circular-ember-x3zd3";
const DATABASE_ID = process.env.FIRESTORE_DATABASE_ID || "perkpulse-db";
const REGION = process.env.CLOUD_RUN_REGION || "asia-southeast1";
const SSV_SECRET = process.env.OFFERWALL_SSV_SECRET || "";
const SUPPORT_EMAIL = process.env.SUPPORT_EMAIL || "satishverma62044@gmail.com";

if (!admin.apps.length) {
  admin.initializeApp({ projectId: PROJECT_ID });
}

const db = getFirestore(admin.app(), DATABASE_ID);
const app = express();
app.disable("x-powered-by");
app.use(express.json({ limit: "64kb" }));

// Minimal security headers for hosted legal/config pages
app.use((_req, res, next) => {
  res.setHeader("X-Content-Type-Options", "nosniff");
  res.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
  res.setHeader("X-Frame-Options", "DENY");
  next();
});

const VOUCHER_CATALOG = new Map([
  ["gplay_in_10", { title: "₹10 Google Play Recharge Code", cost: 120, regionCode: "IN" }],
  ["gplay_in_50", { title: "₹50 Google Play Recharge Code", cost: 550, regionCode: "IN" }],
  ["gplay_in_100", { title: "₹100 Google Play Recharge Code", cost: 1050, regionCode: "IN" }],
  ["gplay_us_5", { title: "$5 Google Play Recharge Code", cost: 600, regionCode: "US" }]
]);

const VALID_REGIONS = new Set(["IN", "US", "GLOBAL"]);

function pageShell(title, bodyHtml) {
  return `<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>${title} — Rewardix</title>
  <style>
    :root { color-scheme: dark; }
    body { margin: 0; font-family: system-ui, -apple-system, sans-serif; background: #0b1020; color: #f8fafc; line-height: 1.6; padding: 32px 16px; }
    main { max-width: 720px; margin: 0 auto; background: #141b30; border: 1px solid #2a3556; border-radius: 16px; padding: 28px; }
    h1 { margin-top: 0; font-size: 1.6rem; }
    h2 { font-size: 1.1rem; margin-top: 1.5rem; color: #918aff; }
    p, li { color: #cbd5e1; }
    a { color: #38bdf8; text-decoration: none; }
    a:hover { text-decoration: underline; }
    .badge { display: inline-block; background: rgba(34,197,94,0.16); color: #22c55e; padding: 4px 10px; border-radius: 999px; font-size: 0.78rem; font-weight: 600; margin-bottom: 12px; }
    .warn { background: rgba(245,158,11,0.12); border: 1px solid rgba(245,158,11,0.35); border-radius: 12px; padding: 12px 14px; font-size: 0.9rem; color: #fde68a; }
    .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 12px; margin-top: 16px; }
    .card { display: block; background: #1e2846; border: 1px solid #2a3556; border-radius: 12px; padding: 14px; color: #f8fafc; }
    .card small { display: block; color: #94a3b8; margin-top: 4px; }
    code { background: #1e2846; padding: 2px 6px; border-radius: 6px; font-size: 0.9em; }
    footer { margin-top: 24px; font-size: 0.8rem; color: #94a3b8; border-top: 1px solid #2a3556; padding-top: 12px; }
  </style>
</head>
<body>
  <main>
    ${bodyHtml}
    <footer>
      Developer &amp; Support: <a href="mailto:${SUPPORT_EMAIL}">${SUPPORT_EMAIL}</a><br/>
      Rewardix is an independent app and is not affiliated with, endorsed by, or sponsored by Google LLC, Google Play, Meta, X Corp., or Garena / Free Fire.
    </footer>
  </main>
</body>
</html>`;
}

// Verify Firebase Auth ID token for authenticated API endpoints
async function requireFirebaseUser(req, res, next) {
  const header = req.headers.authorization || "";
  if (!header.startsWith("Bearer ")) {
    return res.status(401).json({ error: "Missing Bearer Firebase ID token." });
  }
  const idToken = header.slice(7).trim();
  if (!idToken) {
    return res.status(401).json({ error: "Empty Bearer token." });
  }
  try {
    req.user = await admin.auth().verifyIdToken(idToken);
    return next();
  } catch (err) {
    return res.status(401).json({ error: "Invalid or expired Firebase ID token." });
  }
}

// -----------------------------------------------------------------------------
// Public Pages & Remote Config (Required for Play Store, AdMob & Android App)
// -----------------------------------------------------------------------------

app.get("/", (_req, res) => {
  res.type("html").send(pageShell("Backend & Policy Portal", `
    <span class="badge">Live on Google Cloud Run • ${REGION}</span>
    <div style="display:flex;align-items:center;gap:14px;margin-bottom:10px"><img src="/logo.png" alt="Rewardix" style="width:56px;height:56px;border-radius:14px;background:#fff;padding:6px"/><h1 style="margin:0">Rewardix Backend &amp; Policy Portal</h1></div>
    <p>Hosted legal pages, remote ad configuration, and server-side verification API for the Rewardix Android app.</p>
    <div class="grid">
      <a class="card" href="/privacy"><strong>Privacy Policy</strong><small>Google Play Data Safety link</small></a>
      <a class="card" href="/terms"><strong>Terms of Service</strong><small>Dual-wallet &amp; region rules</small></a>
      <a class="card" href="/delete-account"><strong>Delete Account</strong><small>Mandatory Play Store deletion page</small></a>
      <a class="card" href="/ad_config.json"><strong>Remote Ad Config</strong><small>Switch ad networks without APK rebuild</small></a>
      <a class="card" href="/app-ads.txt"><strong>app-ads.txt</strong><small>AdMob / Unity verification file</small></a>
      <a class="card" href="/api/v1/health"><strong>API Health</strong><small>Service &amp; SSV mode status</small></a>
    </div>
  `));
});

app.get("/privacy", (_req, res) => {
  res.type("html").send(pageShell("Privacy Policy", `
    <span class="badge">Effective: January 2027</span>
    <h1>Rewardix Privacy Policy</h1>
    <p>Rewardix respects your privacy. This policy explains what data the app collects and how it is used.</p>
    <h2>1. Data Collected</h2>
    <ul>
      <li>Sign-in account details from your chosen provider (Google, Facebook, X, or email).</li>
      <li>Profile fields you choose inside the app (display name, username, avatar icon, region).</li>
      <li>In-app wallet balances, optional rewarded ad counts, offerwall task status, and redemption history.</li>
      <li>When production ad SDKs are enabled, Google Play Advertising ID (<code>AD_ID</code>) for ad delivery, capping, and fraud prevention subject to user consent.</li>
    </ul>
    <h2>2. Data Deletion</h2>
    <p>You can permanently delete your account inside the app (<strong>Profile &rarr; Delete Account &amp; Data</strong>) or via our <a href="/delete-account">Account Deletion page</a>.</p>
    <h2>3. Developer &amp; Support Contact</h2>
    <p>Questions or privacy requests? Contact <a href="mailto:${SUPPORT_EMAIL}"><code>${SUPPORT_EMAIL}</code></a>.</p>
  `));
});

app.get("/terms", (_req, res) => {
  res.type("html").send(pageShell("Terms of Service", `
    <span class="badge">Dual-Wallet Compliance</span>
    <h1>Rewardix Terms of Service</h1>
    <h2>1. Separate Wallets</h2>
    <ul>
      <li><strong>App Coins:</strong> Earned from optional rewarded ads (AdMob, Unity Ads, etc.). Non-monetary and redeemable <em>only</em> for in-app perks inside Rewardix.</li>
      <li><strong>Voucher Points:</strong> Earned solely from authorized Offerwall / survey partners verified server-side via SSV. Eligible for region-locked digital Google Play recharge codes where available.</li>
    </ul>
    <h2>2. Anti-Fraud &amp; Region Locks</h2>
    <p>Bots, emulators, multiple accounts, VPN region bypassing, or fraudulent ad clicks result in account suspension. Google Play recharge codes are locked to the issuing country.</p>
    <h2>3. Minimum Age</h2>
    <p>Users must be at least 13 years old (or the minimum age required by local law).</p>
    <h2>4. Developer &amp; Support Contact</h2>
    <p>For support, policy questions, or disputes, contact <a href="mailto:${SUPPORT_EMAIL}"><code>${SUPPORT_EMAIL}</code></a>.</p>
  `));
});

app.get("/delete-account", (_req, res) => {
  res.type("html").send(pageShell("Delete Account & Data", `
    <span class="badge">Google Play Account Deletion Resource</span>
    <h1>Delete Your Rewardix Account &amp; Data</h1>
    <ol>
      <li><strong>In-App (Instant):</strong> Open Rewardix &rarr; <strong>Profile</strong> &rarr; <strong>Delete Account &amp; Data</strong> &rarr; confirm deletion.</li>
      <li><strong>By Email Request:</strong> Email <a href="mailto:${SUPPORT_EMAIL}?subject=Delete%20Rewardix%20Account"><code>${SUPPORT_EMAIL}</code></a> from your registered email with subject <code>Delete Rewardix Account</code>.</li>
    </ol>
    <h2>Data Deleted</h2>
    <ul>
      <li>Account ID, email, display name, username, and avatar settings.</li>
      <li>App Coins, Voucher Points, and unlocked in-app perks.</li>
    </ul>
    <p>Minimal accounting/anti-fraud logs for already-fulfilled digital recharge codes may be retained up to 90 days where required by law.</p>
  `));
});

app.get("/logo.png", (_req, res) => {
  const logoPath = path.join(__dirname, "public", "logo.png");
  if (!fs.existsSync(logoPath)) return res.status(404).end();
  res.setHeader("Cache-Control", "public, max-age=86400");
  return res.type("image/png").sendFile(logoPath);
});

app.get("/app-ads.txt", (_req, res) => {
  res.type("text/plain").send(
    "# Replace with your authorized AdMob / Unity Ads publisher lines before live launch:\n" +
    "# google.com, pub-0000000000000000, DIRECT, f08c47fec0942fa0\n"
  );
});

app.get("/ad_config.json", (_req, res) => {
  const cfgPath = path.join(__dirname, "public", "ad_config.json");
  try {
    const raw = fs.readFileSync(cfgPath, "utf8");
    res.setHeader("Cache-Control", "public, max-age=300");
    return res.type("application/json").send(raw);
  } catch (_err) {
    return res.status(500).json({ error: "ad_config.json unavailable." });
  }
});

app.get("/api/v1/health", (_req, res) => {
  res.json({
    status: "ok",
    service: "perkpulse-backend",
    database: DATABASE_ID,
    region: REGION,
    ssvConfigured: Boolean(SSV_SECRET),
    mode: SSV_SECRET ? "production-ssv-enabled" : "starter-tier-staging"
  });
});

// -----------------------------------------------------------------------------
// Authenticated User, Wallet & Redemption API (Firebase Auth + Firestore)
// -----------------------------------------------------------------------------

app.get("/api/v1/me", requireFirebaseUser, async (req, res) => {
  const uid = req.user.uid;
  try {
    const [profileSnap, walletSnap] = await Promise.all([
      db.collection("users").doc(uid).get(),
      db.collection("wallets").doc(uid).get()
    ]);
    return res.json({
      uid,
      profile: profileSnap.exists ? profileSnap.data() : null,
      wallet: walletSnap.exists ? walletSnap.data() : { appCoins: 0, voucherPoints: 0, unlockedPerkIds: [] }
    });
  } catch (err) {
    console.error("GET /api/v1/me failed:", err);
    return res.status(500).json({ error: "Failed to fetch profile." });
  }
});

app.post("/api/v1/profile", requireFirebaseUser, async (req, res) => {
  const uid = req.user.uid;
  const {
    displayName = "",
    username = "",
    avatarEmoji = "gamepad",
    avatarColorHex = 0xFF4F46E5,
    regionCode = "IN",
    acceptedTerms = false,
    confirmedMinAge = false
  } = req.body || {};

  const cleanName = String(displayName).trim();
  const cleanHandle = String(username).trim().toLowerCase().replace(/^@/, "");
  const cleanRegion = String(regionCode).trim().toUpperCase();

  if (cleanName.length < 2 || cleanName.length > 60) {
    return res.status(400).json({ error: "displayName must be 2–60 characters." });
  }
  if (!/^[a-z0-9_]{3,20}$/.test(cleanHandle)) {
    return res.status(400).json({ error: "username must be 3–20 chars (a-z, 0-9, _)." });
  }
  if (!VALID_REGIONS.has(cleanRegion)) {
    return res.status(400).json({ error: "regionCode must be IN, US, or GLOBAL." });
  }
  if (acceptedTerms !== true || confirmedMinAge !== true) {
    return res.status(400).json({ error: "Terms acceptance and minimum age confirmation are required." });
  }

  try {
    const userRef = db.collection("users").doc(uid);
    const privRef = db.collection("users_private").doc(uid);
    const walletRef = db.collection("wallets").doc(uid);

    await db.runTransaction(async (tx) => {
      const existing = await tx.get(userRef);
      const walletExisting = await tx.get(walletRef);

      const effectiveRegion = (existing.exists && existing.data().profileCompleted)
        ? existing.data().regionCode
        : cleanRegion;

      tx.set(
        userRef,
        {
          uid,
          displayName: cleanName,
          username: cleanHandle,
          avatarEmoji: String(avatarEmoji).slice(0, 16),
          avatarColorHex: Math.trunc(Number(avatarColorHex) || 0xFF6C63FF),
          regionCode: effectiveRegion,
          acceptedTerms: true,
          confirmedMinAge: true,
          profileCompleted: true,
          role: existing.exists ? existing.data().role || "user" : "user",
          createdAt: existing.exists ? existing.data().createdAt : FieldValue.serverTimestamp(),
          updatedAt: FieldValue.serverTimestamp()
        },
        { merge: true }
      );

      if (req.user.email) {
        tx.set(
          privRef,
          {
            uid,
            email: String(req.user.email).slice(0, 254),
            authProvider: String(req.user.firebase?.sign_in_provider || "unknown").slice(0, 64),
            updatedAt: FieldValue.serverTimestamp()
          },
          { merge: true }
        );
      }

      if (!walletExisting.exists) {
        tx.set(walletRef, {
          uid,
          appCoins: 0,
          voucherPoints: 0,
          adsWatchedToday: 0,
          streakDays: 0,
          unlockedPerkIds: [],
          updatedAt: FieldValue.serverTimestamp()
        });
      }
    });

    return res.json({ status: "saved", uid });
  } catch (err) {
    console.error("POST /api/v1/profile failed:", err);
    return res.status(500).json({ error: "Failed to save profile." });
  }
});

app.get("/api/v1/history", requireFirebaseUser, async (req, res) => {
  const uid = req.user.uid;
  try {
    const [ledgersSnap, redemptionsSnap] = await Promise.all([
      db.collection("ledgers").where("ownerId", "==", uid).limit(50).get(),
      db.collection("redemptions").where("ownerId", "==", uid).limit(50).get()
    ]);
    return res.json({
      ledgers: ledgersSnap.docs.map((d) => d.data()),
      redemptions: redemptionsSnap.docs.map((d) => d.data())
    });
  } catch (err) {
    console.error("GET /api/v1/history failed:", err);
    return res.status(500).json({ error: "Failed to fetch history." });
  }
});

app.post("/api/v1/redemptions", requireFirebaseUser, async (req, res) => {
  const uid = req.user.uid;
  if (req.user.email_verified !== true) {
    return res.status(403).json({
      error: "Please verify your email address before requesting digital recharge codes."
    });
  }
  const rewardId = String(req.body?.rewardId || "").trim();
  const item = VOUCHER_CATALOG.get(rewardId);
  if (!item) {
    return res.status(400).json({ error: "Unknown or ineligible rewardId." });
  }

  try {
    const redemptionId = `rdm_${crypto.randomBytes(5).toString("hex").toUpperCase()}`;
    const result = await db.runTransaction(async (tx) => {
      const userSnap = await tx.get(db.collection("users").doc(uid));
      const walletRef = db.collection("wallets").doc(uid);
      const walletSnap = await tx.get(walletRef);

      if (!userSnap.exists || !userSnap.data().profileCompleted) {
        throw Object.assign(new Error("Complete your profile first."), { code: 400 });
      }
      if (userSnap.data().regionCode !== item.regionCode) {
        throw Object.assign(
          new Error(`Code is locked to region ${item.regionCode}.`),
          { code: 400 }
        );
      }
      const currentVP = walletSnap.exists ? Number(walletSnap.data().voucherPoints || 0) : 0;
      if (currentVP < item.cost) {
        throw Object.assign(
          new Error(`Need ${item.cost - currentVP} more verified Voucher Points.`),
          { code: 400 }
        );
      }

      tx.update(walletRef, {
        voucherPoints: currentVP - item.cost,
        updatedAt: FieldValue.serverTimestamp()
      });

      const record = {
        id: redemptionId,
        ownerId: uid,
        rewardId,
        rewardTitle: item.title,
        cost: item.cost,
        walletType: "VOUCHER_POINTS",
        regionCode: item.regionCode,
        deliveryEmail: String(req.user.email || ""),
        status: "PENDING_VERIFICATION",
        createdAt: FieldValue.serverTimestamp()
      };
      tx.set(db.collection("redemptions").doc(redemptionId), record);

      const ledgerId = `ldg_${crypto.randomBytes(5).toString("hex")}`;
      tx.set(db.collection("ledgers").doc(ledgerId), {
        id: ledgerId,
        ownerId: uid,
        walletType: "VOUCHER_POINTS",
        direction: "SPEND",
        amount: item.cost,
        title: `Redeemed: ${item.title}`,
        status: "PENDING_VERIFICATION",
        createdAt: FieldValue.serverTimestamp()
      });

      return record;
    });

    return res.status(201).json({ redemption: result });
  } catch (err) {
    if (err.code === 400) {
      return res.status(400).json({ error: err.message });
    }
    console.error("POST /api/v1/redemptions failed:", err);
    return res.status(500).json({ error: "Failed to create redemption request." });
  }
});

// Google Play Account Deletion API endpoint
app.delete("/api/v1/me", requireFirebaseUser, async (req, res) => {
  const uid = req.user.uid;
  try {
    const batch = db.batch();
    batch.delete(db.collection("users").doc(uid));
    batch.delete(db.collection("users_private").doc(uid));
    batch.delete(db.collection("wallets").doc(uid));

    const [ledgers, redemptions] = await Promise.all([
      db.collection("ledgers").where("ownerId", "==", uid).get(),
      db.collection("redemptions").where("ownerId", "==", uid).get()
    ]);
    ledgers.forEach((doc) => batch.delete(doc.ref));
    redemptions.forEach((doc) => batch.delete(doc.ref));
    await batch.commit();

    return res.json({ status: "deleted", uid });
  } catch (err) {
    console.error("DELETE /api/v1/me failed:", err);
    return res.status(500).json({ error: "Failed to delete user data." });
  }
});

// -----------------------------------------------------------------------------
// Offerwall SSV Postback Webhook (FAIL-CLOSED when OFFERWALL_SSV_SECRET unset)
// -----------------------------------------------------------------------------

app.get("/api/v1/offerwall/postback", async (req, res) => {
  if (!SSV_SECRET) {
    return res.status(503).json({
      error: "SSV postback disabled until OFFERWALL_SSV_SECRET is mounted via Secret Manager (upgrade project from Starter Tier before accepting live offerwall payouts)."
    });
  }

  const userId = String(req.query.user_id || "").trim();
  const txId = String(req.query.tx_id || "").trim();
  const amount = Number(req.query.reward_amount || 0);
  const signature = String(req.query.signature || "").trim();

  if (!userId || !txId || !Number.isFinite(amount) || amount <= 0 || amount > 5000 || !signature) {
    return res.status(400).send("invalid params");
  }

  const expected = crypto
    .createHmac("sha256", SSV_SECRET)
    .update(`${userId}:${txId}:${amount}`)
    .digest("hex");

  const sigBuf = Buffer.from(signature, "utf8");
  const expBuf = Buffer.from(expected, "utf8");
  if (sigBuf.length !== expBuf.length || !crypto.timingSafeEqual(sigBuf, expBuf)) {
    return res.status(403).send("invalid signature");
  }

  try {
    await db.runTransaction(async (tx) => {
      const txRef = db.collection("ssv_transactions").doc(txId);
      const txSnap = await tx.get(txRef);
      if (txSnap.exists) return; // Idempotent replay protection

      const walletRef = db.collection("wallets").doc(userId);
      tx.set(txRef, {
        txId,
        userId,
        amount,
        provider: "OFFERWALL",
        createdAt: FieldValue.serverTimestamp()
      });
      tx.set(
        walletRef,
        {
          uid: userId,
          voucherPoints: FieldValue.increment(Math.floor(amount)),
          updatedAt: FieldValue.serverTimestamp()
        },
        { merge: true }
      );
      const ledgerId = `ldg_ssv_${crypto.randomBytes(5).toString("hex")}`;
      tx.set(db.collection("ledgers").doc(ledgerId), {
        id: ledgerId,
        ownerId: userId,
        walletType: "VOUCHER_POINTS",
        direction: "EARN",
        amount: Math.floor(amount),
        title: "Verified Offerwall Task",
        status: "SSV_VERIFIED",
        createdAt: FieldValue.serverTimestamp()
      });
    });
    return res.status(200).send("OK");
  } catch (err) {
    console.error("SSV postback failed:", err);
    return res.status(500).send("internal error");
  }
});

app.listen(PORT, "0.0.0.0", () => {
  console.log(`Rewardix backend listening on :${PORT} (project=${PROJECT_ID}, db=${DATABASE_ID})`);
});
