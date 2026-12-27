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

function sampleProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Sofía Luna",
    email: "sofia@escuela.edu",
    career: "Diseño Digital",
    semester: "4° Semestre",
    birthday: "3 Abril",
    windowTitle: "sofia.exe",
    fontId: "QUICKSAND",
    avatarIndex: 1,
    themeId: "PINK",
    darkMode: "LIGHT",
    dailyReminderEnabled: true,
    dailyReminderHour: 8,
    dailyReminderMinute: 0,
    classReminderMinutes: 15,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated users cannot read or write any user collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(sampleProfile(ALICE_UID, past)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("courses").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("schedule").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("tasks").get());
});

test("UserProfile: owner create, partial update, immutable guards, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 10000);
  const later = new Date(Date.now() - 1000);

  // Owner create succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(sampleProfile(ALICE_UID, past)));

  // Listing /users is always denied (PII protection)
  await assertFails(aliceDb.collection("users").get());

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ themeId: "BLUE", updatedAt: later }));

  // Owner partial update succeeds including MONO theme and new fontId enum values
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      themeId: "MONO",
      darkMode: "LIGHT",
      birthday: "15 Mayo",
      windowTitle: "luna.nube",
      fontId: "BASKERVILLE",
      updatedAt: later,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      themeId: "BLUE",
      fontId: "FREDOKA",
      updatedAt: later,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fontId: "SYSTEM",
      updatedAt: later,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fontId: "CUSTOM",
      updatedAt: later,
    })
  );

  // Reject removed & invalid fontId values
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fontId: "SPECIAL_ELITE",
      updatedAt: later,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fontId: "PATRICK_HAND",
      updatedAt: later,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fontId: "COMIC_SANS",
      updatedAt: later,
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: later,
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: later,
      updatedAt: later,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      themeId: "MINT",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Courses, Schedule, and Tasks: Kotlin-mirrored create/list/update/delete and bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 10000);
  const later = new Date(Date.now() - 1000);

  // Empty list queries succeed for owner, fail for non-owner
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("courses").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("schedule").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("tasks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tasks").get());

  // Course create (no `id` field, with new icon & emoji)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("courses").doc("course_1").set({
      userId: ALICE_UID,
      name: "Cálculo I",
      professor: "Dra. Herrera",
      room: "Aula 204",
      colorId: "BLUE",
      iconId: "ECONOMY",
      emoji: "📐",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject @DocumentId `id` inside doc body
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("courses").doc("course_bad").set({
      id: "course_bad",
      userId: ALICE_UID,
      name: "Historia",
      colorId: "PINK",
      iconId: "HISTORY",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Schedule create with iconId & emoji & invalid time range rejection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("schedule").doc("sched_1").set({
      userId: ALICE_UID,
      courseId: "course_1",
      courseName: "Cálculo I",
      room: "Aula 204",
      colorId: "BLUE",
      iconId: "ECONOMY",
      emoji: "📐",
      dayOfWeek: 1,
      startMinute: 480,
      endMinute: 570,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("schedule").doc("sched_bad").set({
      userId: ALICE_UID,
      courseId: "course_1",
      courseName: "Cálculo I",
      colorId: "BLUE",
      dayOfWeek: 1,
      startMinute: 600,
      endMinute: 540, // end <= start must fail
      createdAt: past,
      updatedAt: past,
    })
  );

  // Task create with subtasks, dueTimeMinutes, estimatedMinutes, iconId, emoji
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").set({
      userId: ALICE_UID,
      title: "Resolver guía de límites",
      notes: "Ejercicios 1 al 15",
      courseId: "course_1",
      courseName: "Cálculo I",
      colorId: "PINK",
      dueDateMillis: Date.now() + 86400000,
      dueTimeMinutes: 1080,
      estimatedMinutes: 90,
      subtasks: [
        { id: "st1", title: "Leer apuntes", done: false },
        { id: "st2", title: "Ejercicios 1-5", done: true },
      ],
      iconId: "MATH",
      emoji: "📚",
      priority: "HIGH",
      taskKind: "ESSAY",
      done: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Toggle subtasks only
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").update({
      subtasks: [
        { id: "st1", title: "Leer apuntes", done: true },
        { id: "st2", title: "Ejercicios 1-5", done: true },
      ],
      updatedAt: later,
    })
  );

  // Reject invalid iconId
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").update({
      iconId: "NOT_AN_ICON",
      updatedAt: later,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").update({
      done: true,
      updatedAt: later,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").update({
      title: "Resolver guía de límites y derivadas",
      priority: "MEDIUM",
      dueTimeMinutes: 1140,
      estimatedMinutes: 120,
      emoji: "",
      iconId: "STAR",
      updatedAt: later,
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").delete()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").delete()
  );
});

test("Course archive, CourseResources, and Flashcards: owner CRUD and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 10000);
  const later = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("courses").doc("course_arc").set({
      userId: ALICE_UID,
      name: "Química Orgánica",
      colorId: "MINT",
      iconId: "SCIENCE",
      emoji: "",
      archived: false,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("courses").doc("course_arc").update({
      archived: true,
      updatedAt: later,
    })
  );

  // Resource LINK & FILE
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("resources").doc("res_1").set({
      userId: ALICE_UID,
      courseId: "course_arc",
      title: "Guía de alcanos",
      kind: "LINK",
      url: "https://example.edu/alcanos",
      fileName: "",
      mimeType: "",
      sizeBytes: 0,
      localFileName: "",
      extractedText: "",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("resources").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("resources").doc("res_bad").set({
      userId: ALICE_UID,
      courseId: "course_arc",
      title: "Bad kind",
      kind: "VIDEO",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Flashcards
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("flashcards").doc("fc_1").set({
      userId: ALICE_UID,
      courseId: "course_arc",
      sourceResourceId: "res_1",
      front: "¿Qué es un alcano?",
      back: "Hidrocarburo saturado con enlaces simples.",
      mastered: false,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("flashcards").doc("fc_1").update({
      mastered: true,
      updatedAt: later,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("flashcards").doc("fc_1").delete()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("flashcards").doc("fc_1").delete()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("resources").doc("res_1").delete()
  );
});
