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

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated user: cannot read or write any user profile or saved shipments", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("saved_shipments").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_shipments")
      .doc("TDL-000001")
      .set({
        userId: ALICE_UID,
        trackingNumber: "TDL-000001",
        notifyEnabled: true,
        createdAt: now,
        updatedAt: now,
      })
  );
});

test("Owner: can create, read, list, update notify, and delete saved shipment without id field", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_shipments")
      .doc("TDL-000001")
      .set({
        userId: ALICE_UID,
        trackingNumber: "TDL-000001",
        notifyEnabled: true,
        origin: "Guangzhou",
        destination: "Lagos",
        lastStatus: "in_transit",
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_shipments").get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_shipments")
      .doc("TDL-000001")
      .update({
        notifyEnabled: false,
        updatedAt: updated,
      })
  );

  // Reject ghost `id` field matching @DocumentId exclusion rule
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_shipments")
      .doc("TDL-000002")
      .set({
        id: "TDL-000002",
        userId: ALICE_UID,
        trackingNumber: "TDL-000002",
        notifyEnabled: true,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_shipments")
      .doc("TDL-000003")
      .set({
        userId: ALICE_UID,
        trackingNumber: "TDL-000003",
        notifyEnabled: true,
        createdAt: new Date(Date.now() + 60000),
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_shipments")
      .doc("TDL-000001")
      .delete()
  );
});

test("Cross-user isolation: Bob cannot read or mutate Alice profile or shipments", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      createdAt: created,
      updatedAt: created,
    });
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_shipments")
      .doc("TDL-000001")
      .set({
        userId: ALICE_UID,
        trackingNumber: "TDL-000001",
        notifyEnabled: true,
        createdAt: created,
        updatedAt: created,
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("saved_shipments").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_shipments")
      .doc("TDL-000001")
      .update({ notifyEnabled: false, updatedAt: new Date(Date.now() - 1000) })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_shipments")
      .doc("TDL-000001")
      .delete()
  );
});
