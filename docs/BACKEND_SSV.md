# Backend Server-Side Verification (SSV) Architecture

> **Never issue Google Play recharge codes based solely on client-side coin balances!** Modded APKs can easily spoof local coins.

## Recommended Architecture

1. **Client (`PerkPulse`)** launches an Offerwall task with the signed-in user's `uid` (and an optional nonce).
2. **Offerwall Provider** validates completion and sends a signed HTTPS **SSV Postback** directly to your backend (Cloud Functions / Cloud Run / Node.js).
3. **Backend** verifies:
   - Cryptographic HMAC/RSA signature from the Offerwall partner
   - Transaction ID has **not** already been processed (idempotency!)
   - Daily earning cap & fraud heuristics (IP/device velocity, VPN checks)
4. **Backend** atomically increments `users/{uid}/wallet.voucherPoints` and logs the transaction inside Firestore/Postgres.
5. When a user taps **Request Code** on the Redeem screen, the client calls your authenticated endpoint (`POST /api/v1/redemptions`) which atomically deducts `voucherPoints` and creates a `PENDING_VERIFICATION` fulfillment job.
6. After anti-fraud review (automated or manual for new accounts), your backend purchases/assigns a legitimate authorized distributor gift code and emails it to the user — **zero bank account needed for the user**.

## Minimal Node.js / Express SSV Postback Example

```js
import crypto from "crypto";
import express from "express";

const app = express();
const OFFERWALL_SECRET = process.env.OFFERWALL_SSV_SECRET;

app.get("/api/v1/offerwall/postback", async (req, res) => {
  const { user_id, tx_id, reward_amount, signature } = req.query;
  if (!user_id || !tx_id || !reward_amount || !signature) {
    return res.status(400).send("missing params");
  }

  // 1. Verify HMAC signature from partner (exact formula varies per partner!)
  const expected = crypto
    .createHmac("sha256", OFFERWALL_SECRET)
    .update(`${user_id}:${tx_id}:${reward_amount}`)
    .digest("hex");

  const sigBuf = Buffer.from(String(signature), "utf8");
  const expBuf = Buffer.from(expected, "utf8");
  if (sigBuf.length !== expBuf.length || !crypto.timingSafeEqual(sigBuf, expBuf)) {
    return res.status(403).send("invalid signature");
  }

  // 2. Inside a DB transaction:
  //    - Check if tx_id already exists -> if so, return 200 OK (idempotent)
  //    - Insert tx_id record
  //    - Increment users[user_id].voucherPoints by Number(reward_amount)
  return res.status(200).send("OK");
});
```
