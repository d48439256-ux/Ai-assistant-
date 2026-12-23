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

test("Unauthenticated users cannot read or write bookmarks, history, or preferences", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("history").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("preferences").doc("settings").get());
});

test("Owner can create, update, list, and delete valid bookmark (without @DocumentId id)", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("sf_1001");

  await assertSucceeds(
    ref.set({
      userId: ALICE_UID,
      title: "ISRO Gaganyaan milestone update",
      summary: "Crew escape test completed successfully.",
      category: "SPACE",
      sourceName: "Spaceflight News",
      sourceUrl: "https://example.com/isro",
      publishedAtMillis: Date.now() - 10000,
      agencyTag: "ISRO",
      badge: "LIVE_API",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    ref.update({
      title: "ISRO Gaganyaan crew test update",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());

  // Reject ghost field & future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("sf_bad").set({
      userId: ALICE_UID,
      id: "sf_bad",
      title: "Should fail",
      summary: "Extra id key",
      category: "SPACE",
      sourceName: "Test",
      sourceUrl: "https://example.com",
      publishedAtMillis: 1000,
      badge: "LIVE_API",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(
    ref.update({
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertSucceeds(ref.delete());
});

test("Cross-user isolation blocks reading or mutating another user's bookmarks and history", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).collection("bookmarks").doc("bm_1").set({
      userId: BOB_UID,
      title: "Bob private save",
      summary: "Private summary",
      category: "AI",
      sourceName: "arXiv",
      sourceUrl: "https://arxiv.org/abs/1",
      publishedAtMillis: 1000,
      badge: "LIVE_API",
      createdAt: created,
      updatedAt: created,
    });
  });

  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("bookmarks").doc("bm_1").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("bookmarks").doc("bm_1").delete());
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).collection("bookmarks").doc("bm_1").get());
});

test("Owner can manage preferences doc only at prefId 'settings'", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const validPayload = {
    userId: ALICE_UID,
    darkTheme: true,
    defaultAiStyle: "HINGLISH",
    followedCategories: ["SPACE", "AI", "SCIENCE"],
    observerCity: "New Delhi, IN",
    observerLat: 28.6139,
    observerLon: 77.209,
    morningBriefingEnabled: true,
    eveningSummaryEnabled: true,
    morningHour: 8,
    eveningHour: 20,
    createdAt: created,
    updatedAt: created,
  };

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("preferences").doc("settings").set(validPayload)
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("preferences").doc("other").set(validPayload)
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("preferences").doc("settings").update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
