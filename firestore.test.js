const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const ADMIN_EMAIL = "ak933557m@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write user profiles or shared content", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("config").doc("pricing").get());
  await assertFails(db.collection("recruitmentUpdates").get());
  await assertFails(db.collection("questions").get());
});

test("Owner can create and partially update UserProfile; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Arjun Singh",
      language: "hi",
      career: "ARMY",
      onboardingComplete: true,
      streakDays: 0,
      totalRuns: 0,
      totalDistanceKm: 0,
      alarmHour: 5,
      alarmMinute: 0,
      alarmEnabled: true,
      subscriptionTier: "FREE",
      subscriptionActive: false,
      subscriptionMode: "FREE",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update preserving createdAt & userId
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Arjun Rajput",
      language: "en",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ fullName: "Hacked" }));

  // Ghost field & future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Future",
      updatedAt: new Date(Date.now() + 120000),
    })
  );
});

test("User subcollections (missions, runs, quizAttempts, payments) enforce ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("missions").doc("m_1").set({
      dateKey: "2026-12-26",
      titleEn: "Morning Warm-up",
      titleHi: "सुबह का वार्म-अप",
      timeLabel: "05:15 AM",
      category: "WARMUP",
      durationMin: 15,
      completed: false,
      orderIndex: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("runs").doc("r_1").set({
      dateKey: "2026-12-26",
      distanceMeters: 2150,
      durationSeconds: 720,
      avgPaceSecPerKm: 335,
      maxSpeedKmh: 12.4,
      calories: 165,
      manualEntry: false,
      routePoints: ["28.6139,77.2090", "28.6150,77.2102"],
      notes: "Good morning run",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Payment must be SANDBOX mode
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("payments").doc("p_live").set({
      planId: "PRO_MONTHLY",
      amountInr: 99,
      status: "SANDBOX_COMPLETED",
      gatewayRef: "ref_12345",
      mode: "LIVE",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("payments").doc("p_sbx").set({
      planId: "PRO_MONTHLY",
      amountInr: 99,
      status: "SANDBOX_COMPLETED",
      gatewayRef: "SBX_12345",
      mode: "SANDBOX",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Empty subcollection list works for owner, denied for other user
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("runs").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("missions").get());
});

test("Shared admin collections allow signed-in reads and block non-admin writes", async () => {
  const userDb = testEnv.authenticatedContext(ALICE_UID, { email: "user@example.com", email_verified: true }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const adminDb = testEnv.authenticatedContext("admin_1", { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertFails(
    userDb.collection("config").doc("pricing").set({
      monthlyInr: 1,
      sixMonthInr: 1,
      yearlyInr: 1,
      sandboxMode: true,
      updatedAt: now,
    })
  );

  // Spoofed unverified admin email rejected
  await assertFails(
    spoofAdminDb.collection("config").doc("pricing").set({
      monthlyInr: 99,
      sixMonthInr: 399,
      yearlyInr: 699,
      sandboxMode: true,
      updatedAt: now,
    })
  );

  // Verified admin succeeds
  await assertSucceeds(
    adminDb.collection("config").doc("pricing").set({
      monthlyInr: 99,
      sixMonthInr: 399,
      yearlyInr: 699,
      sandboxMode: true,
      updatedAt: now,
    })
  );

  await assertSucceeds(userDb.collection("config").doc("pricing").get());
  await assertSucceeds(userDb.collection("recruitmentUpdates").get());
});
