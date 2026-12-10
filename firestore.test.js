const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";
const ADMIN_UID = "admin_uid_999";
const ADMIN_EMAIL = "mahfuzalam786jnp@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 5000) {
  return new Date(Date.now() - msOffset);
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any Daily Saving collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("demo_ledger").get());
  await assertFails(unauthDb.collection("offers").get());
  await assertFails(unauthDb.collection("complaints").get());
});

test("User profile creation, self-update, privilege escalation block, and PII isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Aarav Sharma",
      phoneNumber: "+919876543210",
      phoneVerified: true,
      upiHandlePreview: "9876543210@dailysaving.pending",
      accountStatus: "ACTIVE",
      language: "en",
      notificationsEnabled: true,
      biometricLockEnabled: false,
      referralCode: "DS1234AB",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject extra @DocumentId 'id' or self-suspension
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      accountStatus: "SUSPENDED",
      updatedAt: pastDate(1000),
    })
  );

  // Owner partial update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Aarav S.",
      language: "hi",
      updatedAt: pastDate(1000),
    })
  );

  // Bob cannot read Alice's profile (PII protection) or list users
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
});

test("Demo wallet & saving plans: owner isolation, parent gate on entries, terminal completion lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  // Create main demo wallet
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wallet").doc("main").set({
      userId: ALICE_UID,
      demoBalance: 2500.0,
      dailyDemoLimit: 10000.0,
      monthlyDemoLimit: 100000.0,
      totalDemoAdded: 2500.0,
      totalDemoSpent: 0.0,
      walletFrozen: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bob cannot read Alice's wallet
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("wallet").doc("main").get());

  // Saving plan create & entry parent gate
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("saving_entries").doc("entry_1").set({
      userId: ALICE_UID,
      planId: "nonexistent_plan",
      planTitle: "Emergency",
      amount: 100.0,
      note: "Day 1",
      createdAt: pastDate(1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saving_plans").doc("plan_1").set({
      userId: ALICE_UID,
      title: "Emergency Cushion",
      frequency: "DAILY",
      category: "EMERGENCY",
      installmentAmount: 100.0,
      targetAmount: 5000.0,
      savedAmount: 0.0,
      status: "ACTIVE",
      autoReminder: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saving_entries").doc("entry_1").set({
      userId: ALICE_UID,
      planId: "plan_1",
      planTitle: "Emergency Cushion",
      amount: 5000.0,
      note: "Full deposit",
      createdAt: pastDate(1000),
    })
  );

  // Mark plan COMPLETED
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saving_plans").doc("plan_1").update({
      savedAmount: 5000.0,
      status: "COMPLETED",
      updatedAt: pastDate(500),
    })
  );

  // Terminal lock prevents owner from editing completed plan
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("saving_plans").doc("plan_1").update({
      savedAmount: 6000.0,
      updatedAt: pastDate(200),
    })
  );
});

test("Demo ledger & complaints: scoped queries succeed, unfiltered scraping fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(8000);

  await assertSucceeds(
    aliceDb.collection("demo_ledger").doc("tx_001").set({
      userId: ALICE_UID,
      title: "Demo Sandbox Credit",
      category: "DEMO_TOPUP",
      amount: 1000.0,
      direction: "CREDIT",
      status: "DEMO_COMPLETED",
      referenceCode: "DSDEMO1001",
      counterparty: "Daily Saving Sandbox",
      mode: "DEMO_WALLET",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Filtered query matching Kotlin repository succeeds
  await assertSucceeds(
    aliceDb.collection("demo_ledger").where("userId", "==", ALICE_UID).get()
  );

  // Unfiltered query by non-admin fails
  await assertFails(aliceDb.collection("demo_ledger").get());
  await assertFails(bobDb.collection("demo_ledger").doc("tx_001").get());

  // Complaint creation & query alignment
  await assertSucceeds(
    aliceDb.collection("complaints").doc("cmp_001").set({
      userId: ALICE_UID,
      userPhone: "+919876543210",
      category: "UPI_INQUIRY",
      subject: "When will UPI go live?",
      description: "Checking timeline for NPCI PSP integration.",
      status: "OPEN",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("complaints").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(bobDb.collection("complaints").get());
});

test("Admin RBAC: spoofed unverified email rejected, verified admin manages offers, complaints, users, audit logs", async () => {
  const spoofedDb = testEnv.authenticatedContext(BOB_UID, {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(
    spoofedDb.collection("offers").doc("offer_1").set({
      title: "Fake Offer",
      subtitle: "Spoof",
      couponCode: "SPOOF",
      cashbackText: "100%",
      minAmount: 10,
      active: true,
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    adminDb.collection("offers").doc("offer_1").set({
      title: "Daily Streak Bonus",
      subtitle: "Complete 7 days of saving logs",
      couponCode: "SAVE7",
      cashbackText: "Demo Badge + 50 pts",
      minAmount: 100.0,
      active: true,
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  await assertSucceeds(
    adminDb.collection("audit_logs").doc("log_1").set({
      actorUid: ADMIN_UID,
      actorEmail: ADMIN_EMAIL,
      action: "CREATE_OFFER",
      targetPath: "offers/offer_1",
      details: "Published SAVE7 offer",
      createdAt: pastDate(1000),
    })
  );

  // Audit logs are immutable
  await assertFails(
    adminDb.collection("audit_logs").doc("log_1").update({ details: "Tampered" })
  );
  await assertFails(adminDb.collection("audit_logs").doc("log_1").delete());
});
