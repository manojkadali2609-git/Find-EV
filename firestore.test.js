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

function validConfigPayload(uid) {
  const now = new Date();
  return {
    userId: uid,
    evId: "lucid_air_sapphire",
    brand: "Lucid",
    model: "Air",
    trimId: "sapphire",
    trimName: "Sapphire Tri-Motor",
    paintName: "Sapphire Blue",
    paintHex: "#1E3A8A",
    wheelSizeInches: 20,
    interiorName: "Mojave Alcantara",
    estimatedRangeWltpKm: 694,
    batteryChemistry: "NCA 21700 Cylindrical",
    batteryKwh: 118.0,
    peakDcKw: 300,
    priceUsd: 249000,
    notes: "Track aero setup",
    createdAt: now,
    updatedAt: now,
  };
}

function validComparisonPayload(uid) {
  const now = new Date();
  return {
    userId: uid,
    title: "Hyper-Sedan Showdown",
    slotKeys: ["lucid_air_sapphire|sapphire", "porsche_taycan_gt|turbo_gt", "tesla_model_s|plaid"],
    slotLabels: ["Lucid Air Sapphire", "Porsche Taycan Turbo GT", "Tesla Model S Plaid"],
    rangeCycle: "WLTP",
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated user cannot read or write savedConfigs or savedComparisons", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("savedConfigs").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("savedConfigs").doc("cfg_1").set(validConfigPayload(ALICE_UID))
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("savedComparisons").get());
});

test("Owner can create, list, update, and delete savedConfigs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const docRef = aliceDb.collection("users").doc(ALICE_UID).collection("savedConfigs").doc("cfg_1");
  await assertSucceeds(docRef.set(validConfigPayload(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("savedConfigs").get());
  await assertSucceeds(docRef.update({ wheelSizeInches: 21, estimatedRangeWltpKm: 660, updatedAt: new Date() }));
  await assertSucceeds(docRef.delete());
});

test("Cross-user access to savedConfigs and savedComparisons is denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedConfigs").doc("cfg_1").set(validConfigPayload(ALICE_UID))
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("savedConfigs").doc("cfg_1").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("savedConfigs").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("savedConfigs").doc("cfg_2").set(validConfigPayload(BOB_UID))
  );
});

test("Shadow update with ghost field or identity spoofing is rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const badPayload = { ...validConfigPayload(ALICE_UID), isAdmin: true };
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedConfigs").doc("cfg_bad").set(badPayload)
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedConfigs").doc("cfg_spoof").set(validConfigPayload(BOB_UID))
  );
});

test("Owner can create and read savedComparisons with 2-3 slots, rejects 1 slot", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const compRef = aliceDb.collection("users").doc(ALICE_UID).collection("savedComparisons").doc("cmp_1");
  await assertSucceeds(compRef.set(validComparisonPayload(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("savedComparisons").get());

  const invalidOneSlot = {
    ...validComparisonPayload(ALICE_UID),
    slotKeys: ["only_one|trim"],
    slotLabels: ["Only One"],
  };
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedComparisons").doc("cmp_bad").set(invalidOneSlot)
  );
});
