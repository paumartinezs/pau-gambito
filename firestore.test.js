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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function validProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Alicia",
    puzzleElo: 950,
    puzzlesSolved: 4,
    puzzleStreak: 2,
    lessonsCompletedCount: 1,
    openingsLearnedCount: 2,
    botsDefeatedCount: 1,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validProgress(uid, ts) {
  return {
    userId: uid,
    itemType: "puzzle",
    itemKey: "p_mate_1",
    title: "Mate del Pasillo",
    status: "completed",
    score: 850,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validGame(uid, ts) {
  return {
    userId: uid,
    title: "Mi partida italiana",
    whiteName: "Alicia",
    blackName: "Bot Sofía",
    pgn: "1. e4 e5 2. Nf3 Nc6 3. Bc4 Bc5",
    whiteAccuracy: 88,
    blackAccuracy: 82,
    summary: "Buena apertura con dominio del centro.",
    keyTakeaway: "Vigila el punto f7 antes de enrocar.",
    brilliantCount: 1,
    greatCount: 1,
    bestCount: 2,
    excellentCount: 1,
    goodCount: 1,
    inaccuracyCount: 0,
    mistakeCount: 0,
    blunderCount: 0,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user cannot read or write user profile, progress, or analyzed games", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("progress").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("analyzed_games").get());
});

test("Owner can create, read, and partially update their profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      puzzleElo: 975,
      puzzlesSolved: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field or immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation blocks Bob from Alice data", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("p_mate_1").set(validProgress(ALICE_UID, ts))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("analyzed_games").doc("g_1").set(validGame(ALICE_UID, ts))
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("progress").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("analyzed_games").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("progress").doc("p_hijack").set(validProgress(BOB_UID, ts))
  );
});

test("Owner can list and update progress and analyzed games while rejecting invalid bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("p_mate_1").set(validProgress(ALICE_UID, ts))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("progress").get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("p_mate_1").update({
      status: "mastered",
      score: 1200,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("analyzed_games").doc("g_1").set(validGame(ALICE_UID, ts))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("analyzed_games").get());

  // Reject future timestamp or invalid @DocumentId injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("analyzed_games").doc("g_bad").set({
      ...validGame(ALICE_UID, ts),
      id: "g_bad",
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("p_future").set(
      validProgress(ALICE_UID, new Date(Date.now() + 60000))
    )
  );
});
