const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";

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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("paperStates").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("uploadedPapers").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      branch: "CSE",
      selectedSemester: 4,
      streakDays: 1,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Owner can create and partially update UserProfile; shadow & cross-user rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Verma",
      email: "alice@example.edu",
      branch: "CSE",
      selectedSemester: 4,
      targetYear: "2027",
      streakDays: 3,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      branch: "ECE",
      selectedSemester: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read & write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      selectedSemester: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Invalid semester rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedSemester: 12,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedSemester: 6,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Shadow field rejected on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can manage paperStates subcollection; cross-user & mismatch rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Empty list query succeeds for owner
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("paperStates").get());

  // Cross-user list fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("paperStates").get());

  // Valid create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("paperStates").doc("cse-s4-cs401-2024").set({
      paperId: "cse-s4-cs401-2024",
      bookmarked: true,
      solved: false,
      personalNote: "Revise Dijkstra proof and NP-completeness.",
      lastReviewedAt: created,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("paperStates").doc("cse-s4-cs401-2024").update({
      solved: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Mismatched paperId rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("paperStates").doc("doc_a").set({
      paperId: "doc_b",
      bookmarked: true,
      solved: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user read rejected
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("paperStates").doc("cse-s4-cs401-2024").get()
  );
});

test("Owner can create, update, list, and delete uploadedPapers", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("uploadedPapers").doc("custom-1").set({
      userId: ALICE_UID,
      subjectCode: "CS499",
      subjectName: "Quantum Computing Foundations",
      branch: "CSE",
      semester: 7,
      year: 2025,
      examType: "END_SEM",
      difficulty: "TOUGH",
      questions: ["Derive Grover's search complexity.", "Explain Bell state entanglement."],
      durationMinutes: 180,
      totalMarks: 100,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("uploadedPapers").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("uploadedPapers").get());

  // Extra @DocumentId `id` field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("uploadedPapers").doc("custom-2").set({
      id: "custom-2",
      userId: ALICE_UID,
      subjectCode: "CS498",
      subjectName: "Bad Payload",
      branch: "CSE",
      semester: 7,
      year: 2025,
      examType: "END_SEM",
      difficulty: "CORE",
      questions: ["Test"],
      durationMinutes: 120,
      totalMarks: 60,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("uploadedPapers").doc("custom-1").delete()
  );
});
