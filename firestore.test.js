const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_merchant_123";
const BOB_UID = "bob_merchant_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, timestamp = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    shopName: "Patel Textile House",
    ownerName: "Ramesh Patel",
    mobile: "9876543210",
    address: "Ring Road, Surat, Gujarat",
    gstNumber: "24ABCDE1234F1Z5",
    upiId: "pateltextile@okicici",
    defaultBillType: "TAX_INVOICE",
    preferredLanguage: "EN",
    proEnabled: false,
    lastInvoiceSeq: 0,
    dailyBillDateKey: "",
    dailyBillsCreated: 0,
    monthlyBillMonthKey: "",
    monthlyBillsCreated: 0,
    createdAt: timestamp,
    updatedAt: timestamp,
  };
}

function validProductPayload(uid, timestamp = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    name: "Grey Cotton Kapda",
    rate: 42.5,
    unit: "meter",
    imageBase64: "",
    createdAt: timestamp,
    updatedAt: timestamp,
  };
}

function validInvoicePayload(uid, timestamp = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    billNumber: "INV-2026-0001",
    billType: "ESTIMATE",
    customerName: "Ramesh Bhai",
    customerPhone: "9876543210",
    shopName: "Patel Textile House",
    shopUpiId: "pateltextile@okicici",
    items: [
      {
        name: "Grey Kapda",
        quantity: 500,
        unit: "meter",
        rate: 42,
        amount: 21000,
      },
      {
        name: "Delivery Charge",
        quantity: 1,
        unit: "pcs",
        rate: 200,
        amount: 200,
      },
    ],
    subtotal: 21200,
    gstPercent: 5,
    gstAmount: 1060,
    discountAmount: 0,
    grandTotal: 22260,
    upiUri: "upi://pay?pa=pateltextile@okicici&pn=Patel%20Textile%20House&am=22260.00&cu=INR",
    dateKey: "2026-12-10",
    monthKey: "2026-12",
    paymentStatus: "PENDING",
    notes: "500 meter grey kapda 42 rupaye",
    createdAt: timestamp,
    updatedAt: timestamp,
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

test("Unauthenticated user: denied all reads and writes on users and invoices", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("invoices").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("invoices")
      .doc("inv_1")
      .set(validInvoicePayload(ALICE_UID))
  );
});

test("UserProfile: owner create, get, and valid partial updates succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(profileRef.set(validProfilePayload(ALICE_UID)));
  await assertSucceeds(profileRef.get());

  // Action 1: Update business profile details & auto-reminder schedule
  await assertSucceeds(
    profileRef.update({
      shopName: "Patel Fabrics & Looms",
      upiId: "patelfabrics@oksbi",
      defaultBillType: "ESTIMATE",
      reminderIntervalDays: 15,
      autoReminderEnabled: true,
      autoReminderChannel: "SMS",
      whatsappApp: "WHATSAPP_BUSINESS",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 2b: Quick-switch shop WhatsApp app preference
  await assertSucceeds(
    profileRef.update({
      whatsappApp: "WHATSAPP",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid autoReminderChannel value
  await assertFails(
    profileRef.update({
      autoReminderChannel: "EMAIL",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid whatsappApp value
  await assertFails(
    profileRef.update({
      whatsappApp: "TELEGRAM",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 2: Switch preferred language
  await assertSucceeds(
    profileRef.update({
      preferredLanguage: "GU",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 3: Toggle HIP Pro entitlement & record Razorpay subscription receipt
  await assertSucceeds(
    profileRef.update({
      proEnabled: true,
      proPlanId: "hip_pro_monthly",
      proPaymentId: "pay_RzpTest123456",
      proValidUntilKey: "2027-01-11",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 3b: Activate Starter Monthly plan (₹49)
  await assertSucceeds(
    profileRef.update({
      proEnabled: true,
      proPlanId: "hip_starter_monthly",
      proPaymentId: "pay_RzpStarter49",
      proValidUntilKey: "2027-01-11",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid subscription plan ID or malformed expiry date
  await assertFails(
    profileRef.update({
      proEnabled: true,
      proPlanId: "invalid_plan",
      proPaymentId: "pay_RzpTest123456",
      proValidUntilKey: "2027-01-11",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 4: Increment sequence counter & monthly bill quota
  await assertSucceeds(
    profileRef.update({
      lastInvoiceSeq: 1,
      monthlyBillMonthKey: "2026-12",
      monthlyBillsCreated: 10,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Decrementing monthlyBillsCreated in the same month must be rejected (anti-delete-cheat)
  await assertFails(
    profileRef.update({
      lastInvoiceSeq: 1,
      monthlyBillMonthKey: "2026-12",
      monthlyBillsCreated: 9,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Starting a fresh count in a new month succeeds
  await assertSucceeds(
    profileRef.update({
      lastInvoiceSeq: 2,
      monthlyBillMonthKey: "2027-01",
      monthlyBillsCreated: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("UserProfile: rejects shadow fields, immutable mutation, future timestamps, and cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceRef = aliceDb.collection("users").doc(ALICE_UID);

  // Reject extra ghost field (including @DocumentId 'id')
  await assertFails(
    aliceRef.set({
      ...validProfilePayload(ALICE_UID),
      id: ALICE_UID,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceRef.set(validProfilePayload(ALICE_UID, new Date(Date.now() + 60000)))
  );

  // Seed valid profile
  await assertSucceeds(aliceRef.set(validProfilePayload(ALICE_UID)));

  // Reject immutable createdAt mutation
  await assertFails(
    aliceRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject listing /users collection
  await assertFails(aliceDb.collection("users").get());

  // Reject cross-user read and write (PII isolation)
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      shopName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Invoices: owner create, list, status toggle, edit, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const invoicesCol = aliceDb.collection("users").doc(ALICE_UID).collection("invoices");

  // Empty subcollection list query must succeed (matches Kotlin observeInvoices)
  await assertSucceeds(invoicesCol.orderBy("createdAt", "desc").get());

  // Create valid invoice
  const invRef = invoicesCol.doc("inv_001");
  await assertSucceeds(invRef.set(validInvoicePayload(ALICE_UID)));

  // Read & list
  await assertSucceeds(invRef.get());
  await assertSucceeds(invoicesCol.orderBy("createdAt", "desc").get());

  // Action 2: Record lastReminderDateKey while invoice is PENDING (allowed)
  await assertSucceeds(
    invRef.update({
      lastReminderDateKey: "2026-12-14",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 1b: Record a partial payment (Jama-Udhaar) while PENDING
  await assertSucceeds(
    invRef.update({
      paidAmount: 5000,
      remainingAmount: 17260,
      paymentHistory: [{ amount: 5000, method: "UPI", dateKey: "2026-12-14" }],
      paymentStatus: "PENDING",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject decreasing paidAmount (monotonic payment enforcement)
  await assertFails(
    invRef.update({
      paidAmount: 2000,
      remainingAmount: 20260,
      paymentHistory: [{ amount: 2000, method: "CASH", dateKey: "2026-12-14" }],
      paymentStatus: "PENDING",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 1: Mark PENDING invoice as PAID (allowed)
  await assertSucceeds(
    invRef.update({
      paidAmount: 22260,
      remainingAmount: 0,
      paymentStatus: "PAID",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Irreversible PAID lock: reverting PAID back to PENDING must be rejected
  await assertFails(
    invRef.update({
      paymentStatus: "PENDING",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 2: Edit invoice details while keeping PAID status succeeds
  await assertSucceeds(
    invRef.update({
      customerName: "Rameshbhai Patel",
      customerPhone: "9876500000",
      discountAmount: 200,
      grandTotal: 22060,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Delete invoice
  await assertSucceeds(invRef.delete());
});

test("Invoices: rejects invalid slabs, empty items, ghost fields, immutable mutation, and cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceInvoices = aliceDb.collection("users").doc(ALICE_UID).collection("invoices");

  // Reject invalid GST slab
  await assertFails(
    aliceInvoices.doc("bad_gst").set({
      ...validInvoicePayload(ALICE_UID),
      gstPercent: 28,
    })
  );

  // Reject empty items array
  await assertFails(
    aliceInvoices.doc("empty_items").set({
      ...validInvoicePayload(ALICE_UID),
      items: [],
    })
  );

  // Reject extra 'id' key
  await assertFails(
    aliceInvoices.doc("ghost_id").set({
      ...validInvoicePayload(ALICE_UID),
      id: "ghost_id",
    })
  );

  // Reject identity spoofing (writing Bob's UID inside Alice's path)
  await assertFails(
    aliceInvoices.doc("spoof_uid").set(validInvoicePayload(BOB_UID))
  );

  // Seed valid Alice invoice
  await assertSucceeds(aliceInvoices.doc("inv_alice").set(validInvoicePayload(ALICE_UID)));

  // Reject immutable billNumber change
  await assertFails(
    aliceInvoices.doc("inv_alice").update({
      billNumber: "HIP-9999-9999",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject Bob reading, listing, modifying, or deleting Alice's invoices
  const bobTargetingAlice = bobDb.collection("users").doc(ALICE_UID).collection("invoices");
  await assertFails(bobTargetingAlice.get());
  await assertFails(bobTargetingAlice.doc("inv_alice").get());
  await assertFails(
    bobTargetingAlice.doc("inv_alice").update({
      paymentStatus: "PAID",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobTargetingAlice.doc("inv_alice").delete());
});

test("Products: owner CRUD succeeds and invalid payloads or cross-user access are rejected", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceProducts = aliceDb.collection("users").doc(ALICE_UID).collection("products");

  // Unauthenticated denied
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("products").get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("products")
      .doc("prod_1")
      .set(validProductPayload(ALICE_UID))
  );

  // Empty list query ordered by name succeeds (matches Kotlin observeProducts)
  await assertSucceeds(aliceProducts.orderBy("name", "asc").get());

  // Create valid product
  const prodRef = aliceProducts.doc("prod_001");
  await assertSucceeds(prodRef.set(validProductPayload(ALICE_UID)));
  await assertSucceeds(prodRef.get());
  await assertSucceeds(aliceProducts.orderBy("name", "asc").get());

  // Update product name, rate, optional purchasePrice, unit, barcode, and photo
  await assertSucceeds(
    prodRef.update({
      name: "Premium Grey Kapda",
      rate: 48,
      purchasePrice: 32.5,
      unit: "meter",
      barcode: "8901234567890",
      imageBase64: "/9j/4AAQSkZJRgABAQ==",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject negative purchasePrice
  await assertFails(
    prodRef.update({
      purchasePrice: -5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject oversized barcode (> 64 chars)
  await assertFails(
    prodRef.update({
      barcode: "1".repeat(65),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid rate (<= 0), blank name, oversized imageBase64, and ghost 'id' field
  await assertFails(
    aliceProducts.doc("bad_rate").set({
      ...validProductPayload(ALICE_UID),
      rate: 0,
    })
  );
  await assertFails(
    aliceProducts.doc("bad_name").set({
      ...validProductPayload(ALICE_UID),
      name: "",
    })
  );
  await assertFails(
    aliceProducts.doc("huge_img").set({
      ...validProductPayload(ALICE_UID),
      imageBase64: "A".repeat(120005),
    })
  );
  await assertFails(
    aliceProducts.doc("ghost_id").set({
      ...validProductPayload(ALICE_UID),
      id: "ghost_id",
    })
  );

  // Reject cross-user read, list, update, delete
  const bobTargetingAlice = bobDb.collection("users").doc(ALICE_UID).collection("products");
  await assertFails(bobTargetingAlice.get());
  await assertFails(bobTargetingAlice.doc("prod_001").get());
  await assertFails(
    bobTargetingAlice.doc("prod_001").update({
      rate: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobTargetingAlice.doc("prod_001").delete());

  // Owner delete succeeds
  await assertSucceeds(prodRef.delete());
});
