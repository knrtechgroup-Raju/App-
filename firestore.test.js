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
const ADMIN_UID = "admin_knr";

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

test("Unauthenticated users cannot read or write any Walk & Suraksha collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("leads").get());
  await assertFails(unauthDb.collection("walk_users").get());
  await assertFails(unauthDb.collection("walk_leads").get());
  await assertFails(unauthDb.collection("redeem_requests").get());
  await assertFails(unauthDb.collection("sos_alerts").get());
  await assertFails(unauthDb.collection("family_groups").get());
  await assertFails(unauthDb.collection("health_tips").get());
  await assertFails(unauthDb.collection("walk_routes").get());
});

test("Walk Users, Leads, Redeem Requests, SOS Alerts & Quiz Results: owner CRUD + CRM admin management", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "knrtechgroup@gmail.com",
      email_verified: true,
    })
    .firestore();
  const ts = new Date(Date.now() - 2000);

  // 1. walk_users & users Premium = true
  await assertSucceeds(
    aliceDb.collection("walk_users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "Ramesh Kumar",
      mobile: "9876543210",
      steps: 6200,
      coins: 155,
      heartRateBpm: 74,
      sleepHours: 7.5,
      premium: true,
      doubleCoinsEnabled: true,
      lastActiveDate: "2026-11-29",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "Ramesh Kumar",
      mobileNumber: "9876543210",
      languageCode: "mix",
      notificationsEnabled: true,
      premiumZeroAds: true,
      premium: true,
      doubleCoinsEnabled: true,
      lastPaymentMethod: "UPI",
      lastPaymentMode: "TEST",
      razorpayPaymentId: "pay_test_123456",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("walk_users").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(bobDb.collection("walk_users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // 2. walk_leads & status Call Done update by CRM Admin
  await assertSucceeds(
    aliceDb.collection("walk_leads").doc("wlead_1").set({
      userId: ALICE_UID,
      name: "Ramesh Kumar",
      mobileNumber: "9876543210",
      planId: "parama_raksha_life",
      planName: "Parama Raksha Life",
      rewardCoins: 155,
      status: "Pending",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    adminDb.collection("walk_leads").doc("wlead_1").update({
      status: "Call Done",
    })
  );

  // 3. redeem_requests & Approve -> Done + Voucher Code by CRM Admin
  await assertSucceeds(
    aliceDb.collection("redeem_requests").doc("req_1").set({
      userId: ALICE_UID,
      userName: "Ramesh Kumar",
      coins: 100,
      voucherType: "Amazon Voucher",
      status: "Pending",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    bobDb.collection("redeem_requests").doc("req_1").update({
      status: "Done",
      voucherCode: "HACK-123",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    adminDb.collection("redeem_requests").doc("req_1").update({
      status: "Done",
      voucherCode: "WS-AMZ-4821",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // 4. sos_alerts & CRM Admin Resolve
  await assertSucceeds(
    aliceDb.collection("sos_alerts").doc("sos_1").set({
      userId: ALICE_UID,
      userName: "Ramesh Kumar",
      locationMapLink: "https://maps.google.com/?q=17.385,78.486",
      timeLabel: "08:15 AM",
      source: "Red SOS Button",
      status: "Pending",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    adminDb.collection("sos_alerts").doc("sos_1").update({
      status: "Resolved",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // 5. quiz_results & health_tips
  await assertSucceeds(
    aliceDb.collection("quiz_results").doc("qr_1").set({
      userId: ALICE_UID,
      questionTitle: "Parama Raksha Life minimum entha?",
      selectedOption: "B) Rs 2000",
      correct: true,
      coinsAwarded: 5,
      createdAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("health_tips").doc("tip_1").set({
      userId: ALICE_UID,
      date: "2026-11-29",
      tipText: "Udayam 6 AM ki 20 nimishalu brisk walk cheyandi.\nRoju 8 glasses neellu thagandi, heart strong ga untundi.",
      titleTenglish: "Morning Brisk Walk",
      bodyTenglish: "Udayam 6 AM ki 20 nimishalu brisk walk cheyandi.\nRoju 8 glasses neellu thagandi, heart strong ga untundi.",
      category: "Walk",
      quizQuestion: "Sampoorna Raksha Promise cover entha?",
      quizOptions: ["Rs 10L", "Rs 25L", "Rs 50 Lakhs", "Rs 1Cr"],
      correctIndex: 2,
      explanation: "Sampoorna Raksha Promise offers Rs 50 Lakhs pure protection cover.",
      createdAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("health_tips").doc("tip_bad_date").set({
      userId: ALICE_UID,
      date: "29/11/2026",
      tipText: "Invalid date format tip test.",
      titleTenglish: "Bad Date",
      bodyTenglish: "Invalid date format tip test.",
      category: "Walk",
      createdAt: ts,
    })
  );
  await assertSucceeds(bobDb.collection("health_tips").get());

  // 6. walk_routes save + cross-user denial
  await assertSucceeds(
    aliceDb.collection("walk_routes").doc("route_1").set({
      userId: ALICE_UID,
      date: "2026-11-29",
      mode: "WALK",
      distanceKm: 2.5,
      durationMinutes: 25,
      caloriesKcal: 180,
      steps: 3500,
      coins: 10,
      routePoints: [
        { lat: 17.385, lng: 78.4867 },
        { lat: 17.389, lng: 78.4901 },
      ],
      createdAt: ts,
    })
  );
  await assertFails(bobDb.collection("walk_routes").doc("route_1").get());

  // 7. CRM Admin can list all collections
  await assertSucceeds(adminDb.collection("walk_users").get());
  await assertSucceeds(adminDb.collection("walk_leads").get());
  await assertSucceeds(adminDb.collection("redeem_requests").get());
  await assertSucceeds(adminDb.collection("sos_alerts").get());
  await assertSucceeds(adminDb.collection("walk_routes").get());
});

test("FamilyGroup & Members: owner can create group, add/update members; cross-user and invalid count fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("familyGroups").doc("FAM1234").set({
      ownerId: ALICE_UID,
      groupCode: "FAM1234",
      groupName: "Nanna Family Circle",
      memberCount: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("family_groups").doc("FAM1234").set({
      ownerId: ALICE_UID,
      groupCode: "FAM1234",
      groupName: "Nanna Family Circle",
      memberCount: 1,
      emergencyContactsSummary: "Nanna (9848012345)",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb
      .collection("familyGroups")
      .doc("FAM1234")
      .collection("members")
      .doc("mem_1")
      .set({
        ownerId: ALICE_UID,
        groupCode: "FAM1234",
        name: "Nanna",
        phone: "9848012345",
        relation: "Father",
        safetyStatus: "SAFE",
        latitude: 17.385,
        longitude: 78.4867,
        lastUpdatedText: "Just now",
        createdAt: ts,
        updatedAt: ts,
      })
  );

  await assertFails(bobDb.collection("familyGroups").doc("FAM1234").get());
  await assertFails(
    aliceDb.collection("family_groups").doc("FAM9999").set({
      ownerId: ALICE_UID,
      groupCode: "FAM9999",
      groupName: "Too Big Group",
      memberCount: 7,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("FamilySosSignals: both family members can get/resolve by groupCode; unauth & list fail", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("family_sos_signals").doc("FAM1234").get());
  await assertFails(aliceDb.collection("family_sos_signals").get());

  await assertSucceeds(
    aliceDb.collection("family_sos_signals").doc("FAM1234").set({
      groupCode: "FAM1234",
      alertId: "sos_1001",
      triggeredByUid: ALICE_UID,
      triggeredByName: "Sai",
      triggeredByPhone: "9848012345",
      locationMapLink: "https://maps.google.com/?q=17.385,78.4867",
      timeLabel: "10:15 AM",
      source: "Red SOS Button",
      status: "EMERGENCY",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Family member Bob can read the active SOS signal by groupCode and mark SAFE
  await assertSucceeds(bobDb.collection("family_sos_signals").doc("FAM1234").get());
  await assertSucceeds(
    bobDb.collection("family_sos_signals").doc("FAM1234").update({
      status: "SAFE",
      resolvedByUid: BOB_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot spoof Alice's triggeredByUid on a new EMERGENCY
  await assertFails(
    bobDb.collection("family_sos_signals").doc("FAM1234").update({
      status: "EMERGENCY",
      alertId: "sos_spoof",
      triggeredByUid: ALICE_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("FamilyParentalControls & ChildScreenMirrors: groupCode scoped, uid-validated, list denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("family_parental_controls").doc("FAM1234").get());
  await assertFails(aliceDb.collection("family_parental_controls").get());
  await assertFails(unauthDb.collection("family_screen_mirrors").doc("FAM1234").get());
  await assertFails(aliceDb.collection("family_screen_mirrors").get());

  await assertSucceeds(
    aliceDb.collection("family_parental_controls").doc("FAM1234").set({
      groupCode: "FAM1234",
      updatedByUid: ALICE_UID,
      parentName: "Sai",
      guardEnabled: true,
      bedtimeLockEnabled: false,
      safeWebFilterEnabled: true,
      youtubeMode: "LIMIT",
      youtubeLimitMinutes: 45,
      instagramMode: "BLOCK",
      instagramLimitMinutes: 0,
      whatsappMode: "ALLOW",
      whatsappLimitMinutes: 60,
      browsersMode: "LIMIT",
      browsersLimitMinutes: 30,
      gamesMode: "BLOCK",
      gamesLimitMinutes: 20,
      blockedSites: ["poki.com", "instagram.com"],
      updatedAt: ts,
    })
  );

  // Child (Bob) in same family group can fetch rules
  await assertSucceeds(bobDb.collection("family_parental_controls").doc("FAM1234").get());

  // Child (Bob) cannot spoof parent's UID when publishing screen mirror frame
  await assertFails(
    bobDb.collection("family_screen_mirrors").doc("FAM1234").set({
      groupCode: "FAM1234",
      updatedByUid: ALICE_UID,
      childName: "Child",
      activeAppLabel: "YouTube",
      isMirroring: true,
      updatedAt: ts,
    })
  );

  // Child (Bob) publishes real screen mirror frame with own UID
  await assertSucceeds(
    bobDb.collection("family_screen_mirrors").doc("FAM1234").set({
      groupCode: "FAM1234",
      updatedByUid: BOB_UID,
      childName: "Chintu",
      activeAppLabel: "YouTube",
      activePackage: "com.google.android.youtube",
      blockedAlertText: "",
      isMirroring: true,
      frameBase64: "abc123",
      frameWidth: 360,
      frameHeight: 640,
      updatedAt: ts,
    })
  );

  // Parent (Alice) can read child's live screen mirror frame
  await assertSucceeds(aliceDb.collection("family_screen_mirrors").doc("FAM1234").get());
});

test("BmiHistory: owner-scoped read/create/delete, spoofing and out-of-range metrics denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("bmi_history").get());

  // Valid BMI entry by Alice
  await assertSucceeds(
    aliceDb.collection("bmi_history").doc("bmi_1").set({
      userId: ALICE_UID,
      gender: "Male",
      age: 28,
      heightCm: 172,
      weightKg: 68,
      bmiValue: 23.0,
      category: "Normal",
      advice: "Maintain this with daily walking and balanced diet.",
      goalMin: 22.0,
      goalMax: 24.9,
      dateLabel: "12 Apr 2025",
      createdAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("bmi_history").doc("bmi_1").get());
  await assertFails(bobDb.collection("bmi_history").doc("bmi_1").get());

  // Spoofing userId fails
  await assertFails(
    bobDb.collection("bmi_history").doc("bmi_spoof").set({
      userId: ALICE_UID,
      gender: "Female",
      age: 26,
      heightCm: 165,
      weightKg: 58,
      bmiValue: 21.3,
      category: "Normal",
      createdAt: ts,
    })
  );

  // Out-of-range height fails
  await assertFails(
    aliceDb.collection("bmi_history").doc("bmi_bad").set({
      userId: ALICE_UID,
      gender: "Male",
      age: 28,
      heightCm: 10,
      weightKg: 68,
      bmiValue: 23.0,
      category: "Normal",
      createdAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("bmi_history").doc("bmi_1").delete());
});

test("FamilySafeZones & FamilyZoneAlerts: groupCode-scoped safe zone persistence and entry/exit alert validation", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("family_safe_zones").doc("FAM1234").get());
  await assertFails(aliceDb.collection("family_safe_zones").get());

  await assertSucceeds(
    aliceDb.collection("family_safe_zones").doc("FAM1234").set({
      groupCode: "FAM1234",
      updatedByUid: ALICE_UID,
      zones: [
        { id: "zone_home", name: "Home", radiusMeters: 500, active: true, zoneType: "HOME", latitude: 17.4418, longitude: 78.3472 },
        { id: "zone_park", name: "Green Park", radiusMeters: 400, active: true, zoneType: "PARK", latitude: 17.4375, longitude: 78.3538 },
      ],
      updatedAt: ts,
    })
  );

  // Family member Bob can fetch group safe zones
  await assertSucceeds(bobDb.collection("family_safe_zones").doc("FAM1234").get());

  // Spoofed updatedByUid fails
  await assertFails(
    bobDb.collection("family_safe_zones").doc("FAM1234").set({
      groupCode: "FAM1234",
      updatedByUid: ALICE_UID,
      zones: [],
      updatedAt: ts,
    })
  );

  // Safe Zone Entry / Exit alert creation
  await assertSucceeds(
    aliceDb.collection("family_zone_alerts").doc("alert_1").set({
      groupCode: "FAM1234",
      triggeredByUid: ALICE_UID,
      memberName: "Priya Sharma",
      zoneName: "Green Park",
      eventType: "ENTERED",
      timeLabel: "07:30 AM",
      createdAt: ts,
    })
  );

  // Invalid eventType fails
  await assertFails(
    aliceDb.collection("family_zone_alerts").doc("alert_bad").set({
      groupCode: "FAM1234",
      triggeredByUid: ALICE_UID,
      memberName: "Priya Sharma",
      zoneName: "Green Park",
      eventType: "UNKNOWN",
      createdAt: ts,
    })
  );
});

test("EmergencyContacts: owner-scoped save up to 5 contacts, cross-user & over-cap writes denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("emergency_contacts").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("emergency_contacts").doc(ALICE_UID).set({
      userId: ALICE_UID,
      locationSharingEnabled: true,
      contacts: [
        { slotIndex: 1, name: "Priya Sharma", phone: "+919876543210", relation: "Wife", isPrimary: true, avatarKey: "priya" },
        { slotIndex: 2, name: "Ramesh Kumar", phone: "+919812345678", relation: "Brother", isPrimary: false, avatarKey: "ramesh" },
      ],
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("emergency_contacts").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("emergency_contacts").doc(ALICE_UID).get());

  // Cross-user write spoof fails
  await assertFails(
    bobDb.collection("emergency_contacts").doc(ALICE_UID).set({
      userId: ALICE_UID,
      locationSharingEnabled: true,
      contacts: [],
      updatedAt: ts,
    })
  );

  // Over 5 contacts fails
  await assertFails(
    aliceDb.collection("emergency_contacts").doc(ALICE_UID).set({
      userId: ALICE_UID,
      locationSharingEnabled: true,
      contacts: [1, 2, 3, 4, 5, 6].map((n) => ({
        slotIndex: n,
        name: "Contact " + n,
        phone: "987654321" + n,
      })),
      updatedAt: ts,
    })
  );
});

test("SmartWatchSync: owner-scoped pairing & 10-min metrics sync, cross-user & invalid metrics denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("smart_watch_sync").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("smart_watch_sync").doc(ALICE_UID).set({
      userId: ALICE_UID,
      watchId: "walkband_pro",
      watchName: "WalkBand Pro",
      bluetoothVersion: "Bluetooth 5.3",
      connectionStatus: "CONNECTED",
      bluetoothEnabled: true,
      autoSyncEnabled: true,
      sleepTrackingEnabled: false,
      steps: 4500,
      distanceKm: 3.2,
      heartRateBpm: 78,
      sleepHours: 7.4,
      caloriesKcal: 185,
      lastSyncedLabel: "Synced Just now",
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("smart_watch_sync").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("smart_watch_sync").doc(ALICE_UID).get());

  // Cross-user spoof denied
  await assertFails(
    bobDb.collection("smart_watch_sync").doc(ALICE_UID).set({
      userId: ALICE_UID,
      watchId: "walkband_pro",
      watchName: "WalkBand Pro",
      bluetoothVersion: "Bluetooth 5.3",
      connectionStatus: "CONNECTED",
      bluetoothEnabled: true,
      autoSyncEnabled: true,
      sleepTrackingEnabled: false,
      steps: 4500,
      distanceKm: 3.2,
      heartRateBpm: 78,
      sleepHours: 7.4,
      caloriesKcal: 185,
      updatedAt: ts,
    })
  );

  // Invalid connection status / negative steps denied
  await assertFails(
    aliceDb.collection("smart_watch_sync").doc(ALICE_UID).set({
      userId: ALICE_UID,
      watchId: "walkband_pro",
      watchName: "WalkBand Pro",
      bluetoothVersion: "Bluetooth 5.3",
      connectionStatus: "INVALID_STATE",
      bluetoothEnabled: true,
      autoSyncEnabled: true,
      sleepTrackingEnabled: false,
      steps: -10,
      distanceKm: 3.2,
      heartRateBpm: 78,
      sleepHours: 7.4,
      caloriesKcal: 185,
      updatedAt: ts,
    })
  );
});

test("LeaderboardEntries: owner-scoped rank/steps/coins save, cross-user & invalid metrics denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("leaderboard_entries").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("leaderboard_entries").doc(ALICE_UID).set({
      userId: ALICE_UID,
      userName: "Ramesh Kumar",
      city: "Hyderabad",
      period: "WEEKLY",
      rank: 6,
      weeklySteps: 38060,
      coins: 761,
      rankDelta: 1,
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("leaderboard_entries").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("leaderboard_entries").doc(ALICE_UID).get());

  await assertFails(
    bobDb.collection("leaderboard_entries").doc(ALICE_UID).set({
      userId: ALICE_UID,
      userName: "Spoof",
      city: "Hyderabad",
      period: "WEEKLY",
      rank: 1,
      weeklySteps: 99999,
      coins: 1999,
      updatedAt: ts,
    })
  );

  await assertFails(
    aliceDb.collection("leaderboard_entries").doc(ALICE_UID).set({
      userId: ALICE_UID,
      userName: "Ramesh Kumar",
      city: "Hyderabad",
      period: "INVALID_PERIOD",
      rank: 0,
      weeklySteps: -100,
      coins: -5,
      updatedAt: ts,
    })
  );
});

test("FoodDietLogs: owner-scoped daily intake save, cross-user & invalid nutrition metrics denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("food_diet_logs").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("food_diet_logs").doc(ALICE_UID).set({
      userId: ALICE_UID,
      date: "2026-12-17",
      calorieGoal: 2000,
      totalKcal: 1240,
      proteinG: 78,
      carbsG: 145,
      fatG: 38,
      fiberG: 18,
      waterGlasses: 4,
      dietHealthScore: 82,
      loggedMealIds: ["meal_breakfast", "meal_lunch"],
      customFoods: [
        {
          id: "cf_1",
          foodId: "food_idli",
          name: "Idli (2 pcs) with Sambar",
          servingLabel: "2 pcs + 1 bowl",
          slotName: "Breakfast",
          kcal: 180,
          proteinG: 7,
          carbsG: 32,
          fatG: 2,
          fiberG: 4,
          loggedTimeLabel: "08:30 AM",
        },
      ],
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("food_diet_logs").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("food_diet_logs").doc(ALICE_UID).get());

  // Cross-user spoof denied
  await assertFails(
    bobDb.collection("food_diet_logs").doc(ALICE_UID).set({
      userId: ALICE_UID,
      date: "2026-12-17",
      calorieGoal: 2000,
      totalKcal: 1240,
      proteinG: 78,
      carbsG: 145,
      fatG: 38,
      fiberG: 18,
      waterGlasses: 4,
      dietHealthScore: 82,
      loggedMealIds: [],
      customFoods: [],
      updatedAt: ts,
    })
  );

  // Invalid date / negative calories denied
  await assertFails(
    aliceDb.collection("food_diet_logs").doc(ALICE_UID).set({
      userId: ALICE_UID,
      date: "17/12/2026",
      calorieGoal: 2000,
      totalKcal: -50,
      proteinG: 78,
      carbsG: 145,
      fatG: 38,
      fiberG: 18,
      waterGlasses: 4,
      dietHealthScore: 82,
      loggedMealIds: [],
      customFoods: [],
      updatedAt: ts,
    })
  );
});

test("KidsGuardAlerts: owner-scoped safety signals allowed, cross-user & private chatText denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("kids_guard_alerts").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("kids_guard_alerts").doc(ALICE_UID).set({
      userId: ALICE_UID,
      autoProtectionOn: true,
      privacyProtected: true,
      onDeviceAiOnly: true,
      blockedAlertIds: ["alert_wa_unknown"],
      reportedAlertIds: ["alert_sms_link"],
      allowedAlertIds: ["alert_wa_group"],
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("kids_guard_alerts").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("kids_guard_alerts").doc(ALICE_UID).get());

  // Cross-user spoof denied
  await assertFails(
    bobDb.collection("kids_guard_alerts").doc(ALICE_UID).set({
      userId: ALICE_UID,
      autoProtectionOn: true,
      privacyProtected: true,
      onDeviceAiOnly: true,
      blockedAlertIds: [],
      reportedAlertIds: [],
      allowedAlertIds: [],
      updatedAt: ts,
    })
  );

  // Storing raw chatText or smsBody is strictly denied
  await assertFails(
    aliceDb.collection("kids_guard_alerts").doc(ALICE_UID).set({
      userId: ALICE_UID,
      autoProtectionOn: true,
      privacyProtected: true,
      onDeviceAiOnly: true,
      blockedAlertIds: [],
      reportedAlertIds: [],
      allowedAlertIds: [],
      chatText: "Private chat text must never be stored",
      updatedAt: ts,
    })
  );
});

test("FallCrashEvents & FallCrashSettings: owner-scoped Time, Location, Type persistence; spoofing & invalid types denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("fall_crash_events").get());
  await assertFails(unauthDb.collection("fall_crash_settings").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("fall_crash_settings").doc(ALICE_UID).set({
      userId: ALICE_UID,
      protectionActive: true,
      fallDetectionEnabled: true,
      crashDetectionEnabled: true,
      sensitivity: "Medium",
      updatedAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("fall_crash_settings").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("fall_crash_settings").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("fall_crash_events").doc("evt_1").set({
      userId: ALICE_UID,
      eventType: "Fall",
      outcome: "Auto SOS Sent",
      sensitivity: "Medium",
      latitude: 17.4156,
      longitude: 78.4347,
      locationLabel: "Banjara Hills, Hyderabad",
      googleMapsLink: "https://maps.google.com/?q=17.4156,78.4347",
      timeLabel: "05:10 PM, 17 Dec 2026",
      createdAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("fall_crash_events").doc("evt_1").get());
  await assertFails(bobDb.collection("fall_crash_events").doc("evt_1").get());

  // Cross-user spoof denied
  await assertFails(
    bobDb.collection("fall_crash_events").doc("evt_spoof").set({
      userId: ALICE_UID,
      eventType: "Crash",
      outcome: "Auto SOS Sent",
      sensitivity: "High",
      latitude: 17.4156,
      longitude: 78.4347,
      locationLabel: "Banjara Hills, Hyderabad",
      googleMapsLink: "https://maps.google.com/?q=17.4156,78.4347",
      timeLabel: "05:10 PM, 17 Dec 2026",
      createdAt: ts,
    })
  );

  // Invalid eventType denied
  await assertFails(
    aliceDb.collection("fall_crash_events").doc("evt_bad").set({
      userId: ALICE_UID,
      eventType: "UnknownEvent",
      outcome: "Auto SOS Sent",
      sensitivity: "Medium",
      latitude: 17.4156,
      longitude: 78.4347,
      locationLabel: "Banjara Hills, Hyderabad",
      googleMapsLink: "https://maps.google.com/?q=17.4156,78.4347",
      timeLabel: "05:10 PM, 17 Dec 2026",
      createdAt: ts,
    })
  );
});

test("ChallengeEventJoins: owner-scoped challenge join + 1h reminder persistence, spoofing & invalid fields denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("challenge_event_joins").get());

  const joinDocId = `${ALICE_UID}_hyderabad_morning_walk_2026`;
  await assertSucceeds(
    aliceDb.collection("challenge_event_joins").doc(joinDocId).set({
      userId: ALICE_UID,
      eventId: "hyderabad_morning_walk_2026",
      title: "Hyderabad Morning Walk Marathon",
      category: "FEATURED",
      eventDateLabel: "APR 20 SUN • 6:00 AM Onwards",
      location: "Hussain Sagar, Hyderabad",
      prizeCoins: 500,
      reminder1HrBefore: true,
      liveTrackReady: true,
      joinedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("challenge_event_joins").doc(joinDocId).get());
  await assertFails(bobDb.collection("challenge_event_joins").doc(joinDocId).get());

  // Cross-user spoof denied
  await assertFails(
    bobDb.collection("challenge_event_joins").doc("spoof_join").set({
      userId: ALICE_UID,
      eventId: "hyderabad_morning_walk_2026",
      title: "Hyderabad Morning Walk Marathon",
      category: "FEATURED",
      eventDateLabel: "APR 20 SUN • 6:00 AM Onwards",
      location: "Hussain Sagar, Hyderabad",
      prizeCoins: 500,
      reminder1HrBefore: true,
      liveTrackReady: true,
      joinedAt: ts,
    })
  );

  // Negative prizeCoins denied
  await assertFails(
    aliceDb.collection("challenge_event_joins").doc("bad_join").set({
      userId: ALICE_UID,
      eventId: "weekend_family_walk_2026",
      title: "Weekend Family Walk Fest",
      category: "FAMILY",
      eventDateLabel: "APR 27",
      location: "PVNR Marg, Hyderabad",
      prizeCoins: -100,
      reminder1HrBefore: true,
      liveTrackReady: true,
      joinedAt: ts,
    })
  );
});

test("Medications: owner-scoped save/read/delete allowed, cross-user spoofing & invalid status denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("medications").get());

  const docId = `${ALICE_UID}_med_atorvastatin`;
  await assertSucceeds(
    aliceDb.collection("medications").doc(docId).set({
      userId: ALICE_UID,
      medId: "med_atorvastatin",
      medicineName: "Atorvastatin",
      dosage: "10 mg",
      quantity: "1 Tablet",
      time: "8:00 PM",
      foodTiming: "After Dinner",
      frequency: "Daily",
      status: "UPCOMING",
      alarmEnabled: true,
      colorTag: "PURPLE",
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("medications").doc(docId).get());
  await assertFails(bobDb.collection("medications").doc(docId).get());

  // Cross-user spoof denied
  await assertFails(
    bobDb.collection("medications").doc("spoof_med").set({
      userId: ALICE_UID,
      medId: "med_omega3",
      medicineName: "Omega 3",
      dosage: "1000 mg",
      quantity: "1 Capsule",
      time: "2:00 PM",
      foodTiming: "With Water",
      frequency: "Daily",
      status: "MISSED",
      alarmEnabled: true,
      colorTag: "ORANGE",
      updatedAt: ts,
    })
  );

  // Invalid status denied
  await assertFails(
    aliceDb.collection("medications").doc("bad_med").set({
      userId: ALICE_UID,
      medId: "med_bad",
      medicineName: "Paracetamol",
      dosage: "500 mg",
      quantity: "1 Tablet",
      time: "8:00 AM",
      foodTiming: "After Breakfast",
      frequency: "Daily",
      status: "SKIPPED_INVALID",
      alarmEnabled: true,
      colorTag: "GREEN",
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("medications").doc(docId).delete());
});

test("AiChats: owner-scoped save/read/feedback-update/delete allowed, cross-user & invalid role denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("ai_chats").get());

  const chatDocId = `${ALICE_UID}_msg_1`;
  await assertSucceeds(
    aliceDb.collection("ai_chats").doc(chatDocId).set({
      userId: ALICE_UID,
      messageId: "msg_1",
      role: "assistant",
      messageText: "Superb! Walk 15 mins after dinner to complete 10,000 steps.",
      teluguText: "సూపర్బ్! రాత్రి భోజనం తర్వాత 15 నిమిషాలు నడవండి.",
      englishText: "Walk 15 mins after dinner to complete 10,000 steps.",
      modelLabel: "Gemini AI",
      showStepsCard: true,
      dietSuggestion: "Light dinner with salad, dal & curd.",
      showInsuranceCard: true,
      feedback: 0,
      timeLabel: "9:38 AM",
      createdAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("ai_chats").doc(chatDocId).get());
  await assertFails(bobDb.collection("ai_chats").doc(chatDocId).get());

  // Owner can update feedback (like = 1)
  await assertSucceeds(
    aliceDb.collection("ai_chats").doc(chatDocId).update({ feedback: 1 })
  );

  // Cross-user spoof denied
  await assertFails(
    bobDb.collection("ai_chats").doc("spoof_chat").set({
      userId: ALICE_UID,
      messageId: "msg_spoof",
      role: "user",
      messageText: "Hello",
      modelLabel: "Gemini AI",
      showStepsCard: false,
      showInsuranceCard: false,
      feedback: 0,
      timeLabel: "9:40 AM",
      createdAt: ts,
    })
  );

  // Invalid role denied
  await assertFails(
    aliceDb.collection("ai_chats").doc("bad_chat").set({
      userId: ALICE_UID,
      messageId: "msg_bad",
      role: "system_admin",
      messageText: "Hello",
      modelLabel: "Gemini AI",
      showStepsCard: false,
      showInsuranceCard: false,
      feedback: 0,
      timeLabel: "9:40 AM",
      createdAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("ai_chats").doc(chatDocId).delete());
});


