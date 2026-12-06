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
const ADMIN_UID = "admin_789";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, ts = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    language: "Hindi",
    videoCategories: ["Short Reels", "Music"],
    contentSource: "Direct Web Links",
    ageGroup: "25-34",
    gender: "Male",
    country: "India",
    videoQuality: "1080p Full HD",
    networkPreference: "Wi-Fi + Mobile",
    subtitleLanguage: "Auto Match",
    storageMode: "Auto-Sort Folders",
    speedMode: "Turbo Multi-Thread",
    onboardingCompleted: true,
    launcherPromptDismissed: false,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validDownloadPayload(uid, ts = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    title: "Sample Travel Reel",
    sourceUrl: "https://example.com/videos/sample.mp4",
    quality: "1080p",
    format: "MP4",
    category: "Short Reels",
    status: "QUEUED",
    fileSizeMb: 24,
    systemDownloadId: 1001,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validRemoteConfigPayload(uid, ts = new Date(Date.now() - 2000)) {
  return {
    homeLauncherPromptEnabled: true,
    adsEnabled: true,
    bannerAdUnitId: "ca-app-pub-3940256099942544/6300978111",
    nativeAdUnitId: "ca-app-pub-3940256099942544/2247696110",
    actionButtonUrl: "https://www.google.com",
    actionButtonLabel: "Open in Chrome",
    updatedBy: uid,
    createdAt: ts,
    updatedAt: ts,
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

test("Unauthenticated user cannot read or write profiles, downloads, or remote config", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("downloads").get()
  );
  await assertFails(
    unauthDb.collection("app_config").doc("remote_settings").get()
  );
});

test("Authenticated owner can create and partially update own profile; ghost fields & immutable changes fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      launcherPromptDismissed: true,
      language: "English",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      language: "Spanish",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation on profiles and downloads subcollection", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfilePayload(BOB_UID, created));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("downloads")
      .doc("dl_1")
      .set(validDownloadPayload(BOB_UID, created));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("downloads").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("downloads").doc("dl_1").delete()
  );
});

test("Owner can CRUD downloads subcollection, and COMPLETED status is terminal", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("downloads")
      .doc("dl_1")
      .set(validDownloadPayload(ALICE_UID, created))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("downloads").get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("downloads")
      .doc("dl_1")
      .update({
        status: "COMPLETED",
        updatedAt: new Date(Date.now() - 2000),
      })
  );

  // Terminal state lock: once COMPLETED, updates are rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("downloads")
      .doc("dl_1")
      .update({
        status: "QUEUED",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject invalid non-http URL
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("downloads")
      .doc("dl_2")
      .set({
        ...validDownloadPayload(ALICE_UID, created),
        sourceUrl: "javascript:alert(1)",
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("downloads")
      .doc("dl_1")
      .delete()
  );
});

test("Remote config readable by signed-in users, writable ONLY by verified admin", async () => {
  const created = new Date(Date.now() - 10000);

  // Verified admin creates remote_settings
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "cloud.xonsole@gmail.com",
      email_verified: true,
    })
    .firestore();

  await assertSucceeds(
    adminDb
      .collection("app_config")
      .doc("remote_settings")
      .set(validRemoteConfigPayload(ADMIN_UID, created))
  );

  // Spoofed unverified admin email MUST fail
  const spoofAdminDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: "cloud.xonsole@gmail.com",
      email_verified: false,
    })
    .firestore();

  await assertFails(
    spoofAdminDb.collection("app_config").doc("remote_settings").update({
      actionButtonUrl: "https://evil.example.com",
      updatedBy: "spoof_uid",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Regular signed-in user can GET remote_settings, cannot LIST or UPDATE
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("app_config").doc("remote_settings").get()
  );
  await assertFails(aliceDb.collection("app_config").get());
  await assertFails(
    aliceDb.collection("app_config").doc("remote_settings").update({
      homeLauncherPromptEnabled: false,
      updatedBy: ALICE_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Verified admin can update remote_settings with valid https URL
  await assertSucceeds(
    adminDb.collection("app_config").doc("remote_settings").update({
      homeLauncherPromptEnabled: false,
      actionButtonUrl: "https://developer.android.com",
      bannerAdUnitId: "ca-app-pub-1111111111111111/2222222222",
      updatedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
