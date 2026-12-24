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

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function makeUserPayload(uid, refCode, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    userId: uid,
    fullName: "Alice Pioneer",
    email: "alice@example.com",
    referralCode: refCode,
    balance: 0,
    totalMined: 0,
    teamEarnings: 0,
    miningActive: false,
    miningStartedAtMs: 0,
    miningEndsAtMs: 0,
    lastClaimedAtMs: 0,
    totalSessionsCompleted: 0,
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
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

test("Unauthenticated user cannot read or write any MKT collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(makeUserPayload(ALICE_UID, "MKT1001")));
  await assertFails(unauth.collection("referralCodes").doc("MKT1001").get());
  await assertFails(
    unauth.collection("chatRooms").doc("global").collection("messages").where("roomId", "==", "global").get()
  );
});

test("Owner can register, start 24h mining, claim max 2 MKT, and cannot cheat balance", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const userRef = aliceDb.collection("users").doc(ALICE_UID);

  // Create valid initial profile (balance must be 0)
  await assertSucceeds(userRef.set(makeUserPayload(ALICE_UID, "MKT1001")));

  // Reject creating profile with fake starting balance
  await assertFails(
    aliceDb.collection("users").doc("alice_bad").set(makeUserPayload("alice_bad", "MKT1002", { balance: 100 }))
  );

  // Start 24h mining session
  const startMs = Date.now() - 1000;
  const endMs = startMs + 86400000;
  await assertSucceeds(
    userRef.update({
      miningActive: true,
      miningStartedAtMs: startMs,
      miningEndsAtMs: endMs,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject claiming more than 2 MKT per session
  await assertFails(
    userRef.update({
      miningActive: false,
      miningStartedAtMs: 0,
      miningEndsAtMs: 0,
      balance: 5.0,
      totalMined: 5.0,
      lastClaimedAtMs: Date.now(),
      totalSessionsCompleted: 1,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Valid claim: +2.0 MKT
  await assertSucceeds(
    userRef.update({
      miningActive: false,
      miningStartedAtMs: 0,
      miningEndsAtMs: 0,
      balance: 2.0,
      totalMined: 2.0,
      lastClaimedAtMs: Date.now(),
      totalSessionsCompleted: 1,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Record immutable mining history entry
  const histRef = userRef.collection("miningHistory").doc("sess_1");
  await assertSucceeds(
    histRef.set({
      userId: ALICE_UID,
      amount: 2.0,
      startedAtMs: startMs,
      completedAtMs: endMs,
      createdAt: new Date(Date.now() - 200),
    })
  );

  // History entry > 2.0 MKT fails
  await assertFails(
    userRef.collection("miningHistory").doc("sess_bad").set({
      userId: ALICE_UID,
      amount: 3.0,
      startedAtMs: startMs,
      completedAtMs: endMs,
      createdAt: new Date(Date.now() - 200),
    })
  );

  // History entry is immutable (update/delete fail)
  await assertFails(histRef.update({ amount: 1.0 }));
  await assertFails(histRef.delete());

  // Cross-user isolation: Bob cannot read or edit Alice's profile
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ fullName: "Hacked" }));
});

test("Referral code registry & team member joining work safely with no PII leak", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(makeUserPayload(ALICE_UID, "MKT9999")));
  await assertSucceeds(
    aliceDb.collection("referralCodes").doc("MKT9999").set({
      code: "MKT9999",
      ownerUid: ALICE_UID,
      ownerName: "Alice Pioneer",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Bob can look up a specific referral code by ID
  await assertSucceeds(bobDb.collection("referralCodes").doc("MKT9999").get());
  // Bob CANNOT list/scrape all referral codes
  await assertFails(bobDb.collection("referralCodes").get());

  // Bob joins Alice's teamMembers under his own UID with bonus <= 0.5
  await assertSucceeds(
    bobDb.collection("users").doc(ALICE_UID).collection("teamMembers").doc(BOB_UID).set({
      memberUid: BOB_UID,
      memberName: "Bob Miner",
      active: true,
      bonusEarned: 0.5,
      createdAt: new Date(Date.now() - 500),
    })
  );

  // Bob CANNOT spoof another member or inflate bonus above 0.5
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("teamMembers").doc("fake_uid").set({
      memberUid: "fake_uid",
      memberName: "Fake",
      active: true,
      bonusEarned: 0.5,
      createdAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("teamMembers").doc("bob_high").set({
      memberUid: BOB_UID,
      memberName: "Bob",
      active: true,
      bonusEarned: 5.0,
      createdAt: new Date(Date.now() - 500),
    })
  );

  // Alice can list her teamMembers
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("teamMembers").get());
  // Bob cannot list Alice's teamMembers
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("teamMembers").get());
});

test("Global chat enforces roomId query filter, auth, and sender ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const msgRef = aliceDb.collection("chatRooms").doc("global").collection("messages").doc("msg_1");
  await assertSucceeds(
    msgRef.set({
      roomId: "global",
      senderUid: ALICE_UID,
      senderName: "Alice Pioneer",
      text: "Welcome to MKT Network!",
      badge: "Pioneer",
      createdAt: new Date(Date.now() - 500),
    })
  );

  // Query matching client repository (where roomId == 'global') succeeds
  await assertSucceeds(
    bobDb.collection("chatRooms").doc("global").collection("messages").where("roomId", "==", "global").get()
  );

  // Unfiltered list query fails
  await assertFails(
    bobDb.collection("chatRooms").doc("global").collection("messages").get()
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("chatRooms").doc("global").collection("messages").doc("msg_future").set({
      roomId: "global",
      senderUid: ALICE_UID,
      senderName: "Alice",
      text: "From future",
      badge: "Pioneer",
      createdAt: new Date(Date.now() + 60000),
    })
  );

  // Reject Bob deleting Alice's message
  await assertFails(
    bobDb.collection("chatRooms").doc("global").collection("messages").doc("msg_1").delete()
  );

  // Alice can delete her own message
  await assertSucceeds(msgRef.delete());
});
