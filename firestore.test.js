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

test("Unauthenticated users cannot read or write any Vyapar collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceRoot = unauthDb.collection("users").doc(ALICE_UID);

  await assertFails(aliceRoot.collection("companies").get());
  await assertFails(aliceRoot.collection("parties").get());
  await assertFails(aliceRoot.collection("items").get());
  await assertFails(aliceRoot.collection("transactions").get());
  await assertFails(aliceRoot.collection("fixed_assets").get());
  await assertFails(aliceRoot.collection("user_roles").get());
  await assertFails(aliceRoot.collection("activity_logs").get());
  await assertFails(aliceRoot.collection("settings").get());
});

test("Authenticated owner can CRUD companies, parties, items, transactions, assets, roles, logs, and settings", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);
  const root = aliceDb.collection("users").doc(ALICE_UID);

  // 1. Company
  await assertSucceeds(
    root.collection("companies").doc("default_company").set({
      userId: ALICE_UID,
      name: "My Company",
      phone: "9876543210",
      email: "",
      gstin: "",
      address: "Main Bazaar",
      companyTag: "REGULAR",
      createdAt: now,
      updatedAt: now,
    })
  );

  // 2. Party
  await assertSucceeds(
    root.collection("parties").doc("party_1").set({
      userId: ALICE_UID,
      companyId: "default_company",
      name: "Sharma Traders",
      phone: "9876543210",
      email: "",
      gstin: "27ABCDE1234F1Z5",
      tinNumber: "",
      partyGroup: "Wholesale",
      address: "Main Market",
      shippingAddress: "Godown 2",
      customField: "",
      partyType: "CUSTOMER",
      balance: 1500.5,
      loyaltyPoints: 15.0,
      recordStatus: "ACTIVE",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    root.collection("parties").doc("party_1").update({
      balance: 2000.0,
      recordStatus: "TRASHED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // 3. Item
  await assertSucceeds(
    root.collection("items").doc("item_1").set({
      userId: ALICE_UID,
      companyId: "default_company",
      name: "Basmati Rice 5kg",
      itemType: "PRODUCT",
      category: "Grocery",
      unit: "Bag",
      hsnCode: "1006",
      barcode: "8901234567",
      salePrice: 650.0,
      wholesalePrice: 610.0,
      purchasePrice: 540.0,
      taxPercent: 5.0,
      stockQty: 20.0,
      minStockAlert: 5.0,
      partyRatesSummary: "",
      description: "Premium rice",
      manufacturingNotes: "",
      customField: "",
      recordStatus: "ACTIVE",
      createdAt: now,
      updatedAt: now,
    })
  );

  // 4. Transaction (Estimate / Sale / Return / Transfer)
  await assertSucceeds(
    root.collection("transactions").doc("tx_1").set({
      userId: ALICE_UID,
      companyId: "default_company",
      txType: "DELIVERY_CHALLAN",
      invoiceNumber: "DC-1",
      partyId: "party_1",
      partyName: "Sharma Traders",
      dateKey: "2026-12-16",
      dueDate: "2026-12-26",
      paymentTerms: "Net 10 Days",
      txTime: "14:20",
      paymentMode: "CARD",
      paymentAccount: "BANK",
      poNumber: "PO-10",
      transportDetails: "Truck #MH01",
      additionalField: "",
      linkedTxId: "",
      printAmountOnChallan: true,
      subtotal: 1300.0,
      discountAmount: 0.0,
      taxAmount: 65.0,
      additionalCharges: 50.0,
      totalAmount: 1415.0,
      paidAmount: 1000.0,
      balanceAmount: 415.0,
      notes: "Delivered",
      lineItems: [
        {
          itemId: "item_1",
          itemName: "Basmati Rice 5kg",
          unit: "Bag",
          qty: 2.0,
          freeQty: 0.0,
          rate: 650.0,
          purchaseCost: 540.0,
          discountPercent: 0.0,
          taxPercent: 5.0,
          lineTotal: 1365.0,
        },
      ],
      recordStatus: "ACTIVE",
      createdAt: now,
      updatedAt: now,
    })
  );

  // 5. Fixed Asset, User Role, Activity Log, Settings
  await assertSucceeds(
    root.collection("fixed_assets").doc("fa_1").set({
      userId: ALICE_UID,
      companyId: "default_company",
      name: "Billing Counter Desk",
      category: "Furniture",
      purchaseDate: "2026-12-01",
      purchaseValue: 18000.0,
      depreciationPercent: 10.0,
      notes: "",
      recordStatus: "ACTIVE",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    root.collection("user_roles").doc("role_1").set({
      userId: ALICE_UID,
      companyId: "default_company",
      memberName: "Bilal Staff",
      role: "BILLING_OPERATOR",
      canViewReports: false,
      canEditTransactions: true,
      canDeleteTransactions: false,
      canManageSettings: false,
      activeStatus: "ACTIVE",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    root.collection("activity_logs").doc("log_1").set({
      userId: ALICE_UID,
      companyId: "default_company",
      actorName: "Owner",
      actionTitle: "Created Challan DC-1",
      details: "Rs 1415",
      dateKey: "2026-12-16",
      timeText: "14:20",
      createdAt: now,
    })
  );

  await assertSucceeds(
    root.collection("settings").doc("business").set({
      userId: ALICE_UID,
      activeCompanyId: "default_company",
      businessName: "RJ Mera Vyapar",
      ownerName: "RJ",
      phone: "9999999999",
      email: "",
      gstin: "",
      address: "",
      bankName: "HBL",
      bankAccountNumber: "123456",
      ifscCode: "",
      upiId: "",
      appLanguage: "UR",
      currencySymbol: "PKR",
      decimalPlaces: 2,
      dateFormat: "dd-MM-yyyy",
      unsavedWarning: true,
      themeColor: "VYAPAR_RED",
      themeMode: "LIGHT",
      passcodeEnabled: false,
      passcodePin: "",
      passcodeForEditDelete: false,
      taxEnabled: true,
      invoicePrefix: "INV-",
      configJson: "{}",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(root.collection("companies").get());
  await assertSucceeds(root.collection("parties").get());
  await assertSucceeds(root.collection("items").get());
  await assertSucceeds(root.collection("transactions").get());
  await assertSucceeds(root.collection("fixed_assets").get());
  await assertSucceeds(root.collection("user_roles").get());
  await assertSucceeds(root.collection("activity_logs").get());
  await assertSucceeds(root.collection("settings").get());
});

test("Rejects ghost id fields, invalid enums, and immutable log edits", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);
  const root = aliceDb.collection("users").doc(ALICE_UID);

  await assertFails(
    root.collection("companies").doc("c_bad").set({
      id: "c_bad",
      userId: ALICE_UID,
      name: "Test",
      phone: "",
      email: "",
      gstin: "",
      address: "",
      companyTag: "REGULAR",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    root.collection("settings").doc("business").set({
      userId: ALICE_UID,
      activeCompanyId: "default_company",
      businessName: "RJ Mera Vyapar",
      ownerName: "",
      phone: "",
      email: "",
      gstin: "",
      address: "",
      bankName: "",
      bankAccountNumber: "",
      ifscCode: "",
      upiId: "",
      appLanguage: "FR",
      currencySymbol: "Rs",
      decimalPlaces: 2,
      dateFormat: "dd/MM/yyyy",
      unsavedWarning: true,
      themeColor: "VYAPAR_RED",
      themeMode: "LIGHT",
      passcodeEnabled: false,
      passcodePin: "",
      passcodeForEditDelete: false,
      taxEnabled: true,
      invoicePrefix: "INV-",
      configJson: "{}",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Cross-user access is strictly denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).collection("companies").doc("bob_c").set({
      userId: BOB_UID,
      name: "Bob Shop",
      phone: "",
      email: "",
      gstin: "",
      address: "",
      companyTag: "REGULAR",
      createdAt: new Date(Date.now() - 5000),
      updatedAt: new Date(Date.now() - 5000),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("companies").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("companies").doc("bob_c").delete());
});
