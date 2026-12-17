package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import org.json.JSONObject
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

enum class AppLanguage(val code: String, val label: String) {
    EN("EN", "English"),
    UR("UR", "اردو (Urdu)");

    companion object {
        fun fromRaw(raw: String?): AppLanguage = entries.firstOrNull { it.code == raw } ?: EN
    }
}

enum class CompanyTag(val label: String) {
    REGULAR("Regular Business"),
    ESTIMATED_BILL("ESTIMATED BILL");

    companion object {
        fun fromRaw(raw: String?): CompanyTag = entries.firstOrNull { it.name == raw } ?: REGULAR
    }
}

enum class PartyType(val label: String, val urLabel: String) {
    CUSTOMER("Customer", "گاہک"),
    SUPPLIER("Supplier", "سپلائر"),
    BOTH("Customer & Supplier", "گاہک اور سپلائر");

    fun displayLabel(lang: AppLanguage): String = if (lang == AppLanguage.UR) urLabel else label

    companion object {
        fun fromRaw(raw: String?): PartyType = entries.firstOrNull { it.name == raw } ?: CUSTOMER
    }
}

enum class ItemType(val label: String, val urLabel: String) {
    PRODUCT("Product", "سامان (پروڈکٹ)"),
    SERVICE("Service", "سروس (خدمت)");

    fun displayLabel(lang: AppLanguage): String = if (lang == AppLanguage.UR) urLabel else label

    companion object {
        fun fromRaw(raw: String?): ItemType = entries.firstOrNull { it.name == raw } ?: PRODUCT
    }
}

enum class TransactionType(
    val label: String,
    val urLabel: String,
    val shortLabel: String,
    val urShortLabel: String,
    val prefix: String
) {
    SALE("Sale Invoice", "سیل بل", "Sale", "سیل", "INV-"),
    PURCHASE("Purchase Bill", "خریداری بل", "Purchase", "خریداری", "PUR-"),
    PAYMENT_IN("Payment In", "وصولی (Pay-In)", "Pay-In", "وصولی", "REC-"),
    PAYMENT_OUT("Payment Out", "ادائیگی (Pay-Out)", "Pay-Out", "ادائیگی", "PAY-"),
    EXPENSE("Expense", "خرچہ", "Expense", "خرچہ", "EXP-"),
    OTHER_INCOME("Other Income", "دوسری آمدنی", "Income", "آمدنی", "INC-"),
    SALE_ORDER("Sale Order", "سیل آرڈر", "Sale Order", "سیل آرڈر", "SO-"),
    PURCHASE_ORDER("Purchase Order", "پرچیز آرڈر", "Pur. Order", "پرچیز آرڈر", "PO-"),
    ESTIMATE("Estimate / Quotation", "ایسٹیمیٹ / کوٹیشن", "Estimate", "ایسٹیمیٹ", "EST-"),
    DELIVERY_CHALLAN("Delivery Challan", "ڈیلیوری چالان", "Challan", "چالان", "DC-"),
    SALE_RETURN("Sale Return / Credit Note", "سیل واپسی (کریڈٹ نوٹ)", "Sale Ret", "سیل واپسی", "SR-"),
    PURCHASE_RETURN("Purchase Return / Debit Note", "خریداری واپسی (ڈیبٹ نوٹ)", "Pur. Ret", "خرید واپسی", "PR-"),
    CASH_ADJUST("Cash Adjustment", "کیش ایڈجسٹمنٹ", "Cash Adj", "کیش", "CSH-"),
    BANK_ADJUST("Bank Adjustment", "بینک ایڈجسٹمنٹ", "Bank Adj", "بینک", "BNK-"),
    STOCK_TRANSFER("Stock Transfer", "اسٹاک ٹرانسفر", "Transfer", "ٹرانسفر", "TRN-");

    fun displayLabel(lang: AppLanguage): String = if (lang == AppLanguage.UR) urLabel else label
    fun displayShort(lang: AppLanguage): String = if (lang == AppLanguage.UR) urShortLabel else shortLabel

    fun isItemDocument(): Boolean = this == SALE ||
        this == PURCHASE ||
        this == SALE_ORDER ||
        this == PURCHASE_ORDER ||
        this == ESTIMATE ||
        this == DELIVERY_CHALLAN ||
        this == SALE_RETURN ||
        this == PURCHASE_RETURN

    companion object {
        fun fromRaw(raw: String?): TransactionType = entries.firstOrNull { it.name == raw } ?: SALE
    }
}

enum class PaymentMode(val label: String, val urLabel: String) {
    CASH("Cash", "کیش"),
    ONLINE("Online / Bank", "آن لائن / بینک"),
    CARD("Card / POS", "کارڈ / پی او ایس"),
    CHEQUE("Cheque", "چیک"),
    CREDIT("Credit / Unpaid", "ادھار");

    fun displayLabel(lang: AppLanguage): String = if (lang == AppLanguage.UR) urLabel else label

    companion object {
        fun fromRaw(raw: String?): PaymentMode = entries.firstOrNull { it.name == raw } ?: CASH
    }
}

enum class PaymentAccount(val label: String) {
    CASH("Cash"),
    BANK("Bank");

    companion object {
        fun fromRaw(raw: String?): PaymentAccount = entries.firstOrNull { it.name == raw } ?: CASH
    }
}

enum class ThemeColorOption(val label: String, val hexPreview: Long) {
    VYAPAR_RED("Standard Red", 0xFFD32F2F),
    ROYAL_BLUE("Royal Blue", 0xFF1565C0),
    EMERALD_GREEN("Emerald Green", 0xFF0F6B4E),
    DEEP_INDIGO("Deep Indigo", 0xFF3949AB);

    companion object {
        fun fromRaw(raw: String?): ThemeColorOption = entries.firstOrNull { it.name == raw } ?: VYAPAR_RED
    }
}

enum class ThemeModeOption(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System");

    companion object {
        fun fromRaw(raw: String?): ThemeModeOption = entries.firstOrNull { it.name == raw } ?: LIGHT
    }
}

enum class StaffRole(val label: String) {
    ADMIN("Admin (Full Access)"),
    MANAGER("Manager"),
    BILLING_OPERATOR("Billing Operator"),
    VIEWER("View Only");

    companion object {
        fun fromRaw(raw: String?): StaffRole = entries.firstOrNull { it.name == raw } ?: BILLING_OPERATOR
    }
}

@Keep
@IgnoreExtraProperties
data class VyaparCompany(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "My Company",
    val phone: String = "",
    val email: String = "",
    val gstin: String = "",
    val address: String = "",
    val companyTag: String = CompanyTag.REGULAR.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedTag(): CompanyTag = CompanyTag.fromRaw(companyTag)
}

@Keep
@IgnoreExtraProperties
data class VyaparParty(
    @DocumentId val id: String = "",
    val userId: String = "",
    val companyId: String = DEFAULT_COMPANY_ID,
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val gstin: String = "",
    val tinNumber: String = "",
    val partyGroup: String = "",
    val address: String = "",
    val shippingAddress: String = "",
    val customField: String = "",
    val partyType: String = PartyType.CUSTOMER.name,
    val balance: Double = 0.0, // Positive = To Receive, Negative = To Pay
    val loyaltyPoints: Double = 0.0,
    val recordStatus: String = STATUS_ACTIVE,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedType(): PartyType = PartyType.fromRaw(partyType)
    fun activeRecord(): Boolean = recordStatus != STATUS_TRASHED
}

@Keep
@IgnoreExtraProperties
data class VyaparItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val companyId: String = DEFAULT_COMPANY_ID,
    val name: String = "",
    val itemType: String = ItemType.PRODUCT.name,
    val category: String = "",
    val unit: String = "Pcs",
    val hsnCode: String = "",
    val barcode: String = "",
    val salePrice: Double = 0.0,
    val wholesalePrice: Double = 0.0,
    val purchasePrice: Double = 0.0,
    val taxPercent: Double = 0.0,
    val stockQty: Double = 0.0,
    val minStockAlert: Double = 5.0,
    val partyRatesSummary: String = "",
    val description: String = "",
    val manufacturingNotes: String = "",
    val customField: String = "",
    val recordStatus: String = STATUS_ACTIVE,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedItemType(): ItemType = ItemType.fromRaw(itemType)
    fun stockValue(): Double = (stockQty.coerceAtLeast(0.0)) * purchasePrice
    fun lowStockAlertTriggered(): Boolean = resolvedItemType() == ItemType.PRODUCT && stockQty <= minStockAlert
    fun activeRecord(): Boolean = recordStatus != STATUS_TRASHED

    fun rateForParty(partyName: String): Double {
        if (partyRatesSummary.isBlank() || partyName.isBlank()) return salePrice
        val entries = partyRatesSummary.split(",", ";", "\n")
        for (entry in entries) {
            val parts = entry.split(":", "=")
            if (parts.size == 2 && parts[0].trim().equals(partyName.trim(), ignoreCase = true)) {
                parts[1].trim().toDoubleOrNull()?.let { return it }
            }
        }
        return salePrice
    }
}

@Keep
@IgnoreExtraProperties
data class VyaparLineItem(
    val itemId: String = "",
    val itemName: String = "",
    val unit: String = "Pcs",
    val qty: Double = 1.0,
    val freeQty: Double = 0.0,
    val rate: Double = 0.0,
    val purchaseCost: Double = 0.0,
    val discountPercent: Double = 0.0,
    val taxPercent: Double = 0.0,
    val lineTotal: Double = 0.0
) {
    fun toMap(): Map<String, Any> = mapOf(
        "itemId" to itemId,
        "itemName" to itemName,
        "unit" to unit,
        "qty" to qty,
        "freeQty" to freeQty,
        "rate" to rate,
        "purchaseCost" to purchaseCost,
        "discountPercent" to discountPercent,
        "taxPercent" to taxPercent,
        "lineTotal" to lineTotal
    )
}

@Keep
@IgnoreExtraProperties
data class VyaparTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val companyId: String = DEFAULT_COMPANY_ID,
    val txType: String = TransactionType.SALE.name,
    val invoiceNumber: String = "",
    val partyId: String = "",
    val partyName: String = "",
    val dateKey: String = "",
    val dueDate: String = "",
    val paymentTerms: String = "",
    val txTime: String = "",
    val paymentMode: String = PaymentMode.CASH.name,
    val paymentAccount: String = PaymentAccount.CASH.name,
    val poNumber: String = "",
    val transportDetails: String = "",
    val additionalField: String = "",
    val linkedTxId: String = "",
    val printAmountOnChallan: Boolean = true,
    val subtotal: Double = 0.0,
    val discountAmount: Double = 0.0,
    val taxAmount: Double = 0.0,
    val additionalCharges: Double = 0.0,
    val totalAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val balanceAmount: Double = 0.0,
    val notes: String = "",
    val lineItems: List<VyaparLineItem> = emptyList(),
    val recordStatus: String = STATUS_ACTIVE,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedType(): TransactionType = TransactionType.fromRaw(txType)
    fun resolvedPaymentMode(): PaymentMode = PaymentMode.fromRaw(paymentMode)
    fun resolvedPaymentAccount(): PaymentAccount = PaymentAccount.fromRaw(paymentAccount)
    fun activeRecord(): Boolean = recordStatus != STATUS_TRASHED

    fun estimatedProfit(): Double {
        if (resolvedType() != TransactionType.SALE) return 0.0
        val cost = lineItems.sumOf { (it.qty + it.freeQty) * it.purchaseCost }
        return if (cost > 0.0) (subtotal - discountAmount - cost) else (subtotal - discountAmount)
    }

    fun paymentStatusLabel(lang: AppLanguage = AppLanguage.EN): String {
        val type = resolvedType()
        if (!type.isItemDocument() || type == TransactionType.SALE_ORDER ||
            type == TransactionType.PURCHASE_ORDER || type == TransactionType.ESTIMATE ||
            type == TransactionType.DELIVERY_CHALLAN
        ) {
            return resolvedPaymentMode().displayLabel(lang)
        }
        return when {
            balanceAmount <= 0.01 -> if (lang == AppLanguage.UR) "ادا شدہ" else "Paid"
            paidAmount <= 0.01 -> if (lang == AppLanguage.UR) "ادھار" else "Unpaid"
            else -> if (lang == AppLanguage.UR) "جزوی" else "Partial"
        }
    }
}

@Keep
@IgnoreExtraProperties
data class FixedAsset(
    @DocumentId val id: String = "",
    val userId: String = "",
    val companyId: String = DEFAULT_COMPANY_ID,
    val name: String = "",
    val category: String = "Furniture",
    val purchaseDate: String = "",
    val purchaseValue: Double = 0.0,
    val depreciationPercent: Double = 0.0,
    val notes: String = "",
    val recordStatus: String = STATUS_ACTIVE,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun currentValue(): Double = purchaseValue * (1.0 - (depreciationPercent.coerceIn(0.0, 100.0) / 100.0))
    fun activeRecord(): Boolean = recordStatus != STATUS_TRASHED
}

@Keep
@IgnoreExtraProperties
data class UserRoleMember(
    @DocumentId val id: String = "",
    val userId: String = "",
    val companyId: String = DEFAULT_COMPANY_ID,
    val memberName: String = "",
    val role: String = StaffRole.BILLING_OPERATOR.name,
    val canViewReports: Boolean = false,
    val canEditTransactions: Boolean = true,
    val canDeleteTransactions: Boolean = false,
    val canManageSettings: Boolean = false,
    val activeStatus: String = STATUS_ACTIVE,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedRole(): StaffRole = StaffRole.fromRaw(role)
}

@Keep
@IgnoreExtraProperties
data class ActivityLogEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val companyId: String = DEFAULT_COMPANY_ID,
    val actorName: String = "Owner",
    val actionTitle: String = "",
    val details: String = "",
    val dateKey: String = "",
    val timeText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class VyaparExtraConfig(
    // Backup & Sync & Online Store
    val autoBackupEnabled: Boolean = true,
    val backupFrequency: String = "DAILY",
    val lastBackupText: String = "Never",
    val enhancedSyncEnabled: Boolean = true,
    val onlineStoreEnabled: Boolean = true,
    val onlineStoreTagline: String = "Order fresh stock online via WhatsApp",
    val multiformEnabled: Boolean = true,
    val homeDisplayStyle: String = "SKY_LEDGER", // SKY_LEDGER, CLASSIC, DASHBOARD
    val homeDisplaySetByUser: Boolean = false,
    // Transaction Settings (19)
    val cashSaleDefault: Boolean = true,
    val billingNameOfParties: Boolean = true,
    val poDetailsEnabled: Boolean = true,
    val addTimeOnTxn: Boolean = true,
    val inclusiveTaxDefault: Boolean = false,
    val displayPurchasePrice: Boolean = true,
    val freeItemQtyEnabled: Boolean = true,
    val itemCountEnabled: Boolean = false,
    val barcodeScanEnabled: Boolean = true,
    val txWiseTaxEnabled: Boolean = true,
    val txWiseDiscountEnabled: Boolean = true,
    // More Transaction Features (20)
    val shareTransactionAs: String = "ASK", // ASK, PDF, TEXT
    val discountDuringPayment: Boolean = true,
    val linkPaymentsEnabled: Boolean = true,
    val dueDatesEnabled: Boolean = true,
    val invoicePreviewEnabled: Boolean = true,
    val additionalFieldsEnabled: Boolean = true,
    val transportDetailsEnabled: Boolean = true,
    val additionalChargesEnabled: Boolean = true,
    val showProfitOnSale: Boolean = true,
    // Prefixes
    val firmPrefix: String = "My Company",
    val saleOrderPrefix: String = "SO-",
    val purchasePrefix: String = "PUR-",
    val purchaseOrderPrefix: String = "PO-",
    val estimatePrefix: String = "EST-",
    val challanPrefix: String = "DC-",
    val creditNotePrefix: String = "SR-",
    val paymentInPrefix: String = "REC-",
    // Party Settings (22)
    val partyTinEnabled: Boolean = true,
    val partyGroupingEnabled: Boolean = true,
    val partyAdditionalFieldsEnabled: Boolean = true,
    val partyShippingEnabled: Boolean = true,
    val invitePartiesEnabled: Boolean = true,
    val loyaltyPointsEnabled: Boolean = true,
    // Item Settings (23)
    val itemsEnabled: Boolean = true,
    val itemTypeMode: String = "BOTH", // BOTH, PRODUCTS, SERVICES
    val stockMaintenanceEnabled: Boolean = true,
    val manufacturingEnabled: Boolean = true,
    val itemUnitsEnabled: Boolean = true,
    val defaultItemUnit: String = "Pcs",
    val itemCategoryEnabled: Boolean = true,
    val partyWiseRateEnabled: Boolean = true,
    val wholesalePriceEnabled: Boolean = true,
    val qtyDecimalPlaces: Int = 2,
    val itemWiseTaxEnabled: Boolean = true,
    val itemWiseDiscountEnabled: Boolean = true,
    val updateSalePriceFromTxn: Boolean = false,
    val itemAdditionalFieldsEnabled: Boolean = true,
    val itemDescriptionEnabled: Boolean = true,
    // Invoice Print Settings (Themes, Header, Totals & Taxes, Footer)
    val printStyle: String = "REGULAR", // REGULAR, THERMAL (default printer)
    val printThemeColor: String = "CLASSIC_TEAL", // CLASSIC_TEAL, VYAPAR_RED, ROYAL_BLUE, EMERALD, SLATE
    val printTextSize: String = "LARGE", // SMALL, MEDIUM, LARGE
    val printPageSize: String = "A4", // A4, A5, LETTER, THERMAL_80MM, THERMAL_58MM
    val printRepeatHeader: Boolean = true,
    val printCompanyName: Boolean = true,
    val printCompanyNameSize: String = "LARGE", // SMALL, MEDIUM, LARGE
    val printShowLogo: Boolean = true,
    val printShowAddress: Boolean = true,
    val printShowEmail: Boolean = true,
    val printShowPhone: Boolean = true,
    val printTinOnSale: Boolean = false,
    val printExtraTopSpaces: Int = 0,
    val printOriginalDuplicate: Boolean = false,
    val printSaleTitle: String = "Sale Invoice",
    val printEstimateTitle: String = "Estimate / Quotation",
    val printChallanTitle: String = "Delivery Challan",
    val printMinTableRows: Int = 0,
    val printColRate: Boolean = true,
    val printColQty: Boolean = true,
    val printColDiscount: Boolean = true,
    val printColTax: Boolean = true,
    val printTotalItemQty: Boolean = true,
    val printShowDecimal: Boolean = true,
    val printShowReceived: Boolean = true,
    val printShowBalance: Boolean = true,
    val printPartyCurrentBalance: Boolean = false,
    val printShowTaxDetails: Boolean = true,
    val printAmountGrouping: Boolean = true,
    val printShowAmountWords: Boolean = true,
    val printWordsFormat: String = "INDIAN", // INDIAN, INTERNATIONAL, OFF
    val printShowYouSaved: Boolean = true,
    val printShowDescription: Boolean = true,
    val printShowSignature: Boolean = true,
    val printShowPaymentMode: Boolean = false,
    val printAcknowledgement: Boolean = false,
    val printDescription: String = "Goods once sold will be exchanged within 7 days.",
    val printTerms: String = "1. Payment due on time.\n2. Subject to local jurisdiction.",
    val printSignatureText: String = "Authorized Signatory",
    val printAmountOnChallan: Boolean = false,
    // Pakistan / Regional & Invoice Extras
    val country: String = "Pakistan",
    val defaultTaxRate: Double = 18.0,
    val ntnNumber: String = "",
    val thankYouMessage: String = "Thank you for your business!",
    // Payment Reminder & Store Transfer Settings
    val paymentReminderEnabled: Boolean = true,
    val paymentReminderDaysBefore: Int = 1,
    val paymentReminderMessage: String = "Dear Customer, gentle reminder for your pending payment.",
    val storeTransferEnabled: Boolean = true,
    // More Transactions Toggles (General Settings)
    val estimateEnabled: Boolean = true,
    val otherIncomeEnabled: Boolean = true,
    val salePurchaseOrderEnabled: Boolean = true,
    val fixedAssetsEnabled: Boolean = true,
    val deliveryChallanEnabled: Boolean = true,
    val goodsReturnOnChallanEnabled: Boolean = true
) {
    fun resolvedHomeStyle(): String = when {
        homeDisplaySetByUser -> homeDisplayStyle
        homeDisplayStyle == "DASHBOARD" -> "DASHBOARD"
        else -> "SKY_LEDGER"
    }

    fun toJsonString(): String {
        val obj = JSONObject()
        obj.put("autoBackupEnabled", autoBackupEnabled)
        obj.put("backupFrequency", backupFrequency)
        obj.put("lastBackupText", lastBackupText)
        obj.put("enhancedSyncEnabled", enhancedSyncEnabled)
        obj.put("onlineStoreEnabled", onlineStoreEnabled)
        obj.put("onlineStoreTagline", onlineStoreTagline)
        obj.put("multiformEnabled", multiformEnabled)
        obj.put("homeDisplayStyle", homeDisplayStyle)
        obj.put("homeDisplaySetByUser", homeDisplaySetByUser)
        obj.put("cashSaleDefault", cashSaleDefault)
        obj.put("billingNameOfParties", billingNameOfParties)
        obj.put("poDetailsEnabled", poDetailsEnabled)
        obj.put("addTimeOnTxn", addTimeOnTxn)
        obj.put("inclusiveTaxDefault", inclusiveTaxDefault)
        obj.put("displayPurchasePrice", displayPurchasePrice)
        obj.put("freeItemQtyEnabled", freeItemQtyEnabled)
        obj.put("itemCountEnabled", itemCountEnabled)
        obj.put("barcodeScanEnabled", barcodeScanEnabled)
        obj.put("txWiseTaxEnabled", txWiseTaxEnabled)
        obj.put("txWiseDiscountEnabled", txWiseDiscountEnabled)
        obj.put("shareTransactionAs", shareTransactionAs)
        obj.put("discountDuringPayment", discountDuringPayment)
        obj.put("linkPaymentsEnabled", linkPaymentsEnabled)
        obj.put("dueDatesEnabled", dueDatesEnabled)
        obj.put("invoicePreviewEnabled", invoicePreviewEnabled)
        obj.put("additionalFieldsEnabled", additionalFieldsEnabled)
        obj.put("transportDetailsEnabled", transportDetailsEnabled)
        obj.put("additionalChargesEnabled", additionalChargesEnabled)
        obj.put("showProfitOnSale", showProfitOnSale)
        obj.put("firmPrefix", firmPrefix)
        obj.put("saleOrderPrefix", saleOrderPrefix)
        obj.put("purchasePrefix", purchasePrefix)
        obj.put("purchaseOrderPrefix", purchaseOrderPrefix)
        obj.put("estimatePrefix", estimatePrefix)
        obj.put("challanPrefix", challanPrefix)
        obj.put("creditNotePrefix", creditNotePrefix)
        obj.put("paymentInPrefix", paymentInPrefix)
        obj.put("partyTinEnabled", partyTinEnabled)
        obj.put("partyGroupingEnabled", partyGroupingEnabled)
        obj.put("partyAdditionalFieldsEnabled", partyAdditionalFieldsEnabled)
        obj.put("partyShippingEnabled", partyShippingEnabled)
        obj.put("invitePartiesEnabled", invitePartiesEnabled)
        obj.put("loyaltyPointsEnabled", loyaltyPointsEnabled)
        obj.put("itemsEnabled", itemsEnabled)
        obj.put("itemTypeMode", itemTypeMode)
        obj.put("stockMaintenanceEnabled", stockMaintenanceEnabled)
        obj.put("manufacturingEnabled", manufacturingEnabled)
        obj.put("itemUnitsEnabled", itemUnitsEnabled)
        obj.put("defaultItemUnit", defaultItemUnit)
        obj.put("itemCategoryEnabled", itemCategoryEnabled)
        obj.put("partyWiseRateEnabled", partyWiseRateEnabled)
        obj.put("wholesalePriceEnabled", wholesalePriceEnabled)
        obj.put("qtyDecimalPlaces", qtyDecimalPlaces)
        obj.put("itemWiseTaxEnabled", itemWiseTaxEnabled)
        obj.put("itemWiseDiscountEnabled", itemWiseDiscountEnabled)
        obj.put("updateSalePriceFromTxn", updateSalePriceFromTxn)
        obj.put("itemAdditionalFieldsEnabled", itemAdditionalFieldsEnabled)
        obj.put("itemDescriptionEnabled", itemDescriptionEnabled)
        obj.put("printStyle", printStyle)
        obj.put("printThemeColor", printThemeColor)
        obj.put("printTextSize", printTextSize)
        obj.put("printPageSize", printPageSize)
        obj.put("printRepeatHeader", printRepeatHeader)
        obj.put("printCompanyName", printCompanyName)
        obj.put("printCompanyNameSize", printCompanyNameSize)
        obj.put("printShowLogo", printShowLogo)
        obj.put("printShowAddress", printShowAddress)
        obj.put("printShowEmail", printShowEmail)
        obj.put("printShowPhone", printShowPhone)
        obj.put("printTinOnSale", printTinOnSale)
        obj.put("printExtraTopSpaces", printExtraTopSpaces)
        obj.put("printOriginalDuplicate", printOriginalDuplicate)
        obj.put("printSaleTitle", printSaleTitle)
        obj.put("printEstimateTitle", printEstimateTitle)
        obj.put("printChallanTitle", printChallanTitle)
        obj.put("printMinTableRows", printMinTableRows)
        obj.put("printColRate", printColRate)
        obj.put("printColQty", printColQty)
        obj.put("printColDiscount", printColDiscount)
        obj.put("printColTax", printColTax)
        obj.put("printTotalItemQty", printTotalItemQty)
        obj.put("printShowDecimal", printShowDecimal)
        obj.put("printShowReceived", printShowReceived)
        obj.put("printShowBalance", printShowBalance)
        obj.put("printPartyCurrentBalance", printPartyCurrentBalance)
        obj.put("printShowTaxDetails", printShowTaxDetails)
        obj.put("printAmountGrouping", printAmountGrouping)
        obj.put("printShowAmountWords", printShowAmountWords)
        obj.put("printWordsFormat", printWordsFormat)
        obj.put("printShowYouSaved", printShowYouSaved)
        obj.put("printShowDescription", printShowDescription)
        obj.put("printShowSignature", printShowSignature)
        obj.put("printShowPaymentMode", printShowPaymentMode)
        obj.put("printAcknowledgement", printAcknowledgement)
        obj.put("printDescription", printDescription)
        obj.put("printTerms", printTerms)
        obj.put("printSignatureText", printSignatureText)
        obj.put("printAmountOnChallan", printAmountOnChallan)
        obj.put("country", country)
        obj.put("defaultTaxRate", defaultTaxRate)
        obj.put("ntnNumber", ntnNumber)
        obj.put("thankYouMessage", thankYouMessage)
        obj.put("paymentReminderEnabled", paymentReminderEnabled)
        obj.put("paymentReminderDaysBefore", paymentReminderDaysBefore)
        obj.put("paymentReminderMessage", paymentReminderMessage)
        obj.put("storeTransferEnabled", storeTransferEnabled)
        obj.put("estimateEnabled", estimateEnabled)
        obj.put("otherIncomeEnabled", otherIncomeEnabled)
        obj.put("salePurchaseOrderEnabled", salePurchaseOrderEnabled)
        obj.put("fixedAssetsEnabled", fixedAssetsEnabled)
        obj.put("deliveryChallanEnabled", deliveryChallanEnabled)
        obj.put("goodsReturnOnChallanEnabled", goodsReturnOnChallanEnabled)
        return obj.toString()
    }

    companion object {
        fun fromJson(json: String?): VyaparExtraConfig {
            if (json.isNullOrBlank()) return VyaparExtraConfig()
            return try {
                val obj = JSONObject(json)
                val def = VyaparExtraConfig()
                VyaparExtraConfig(
                    autoBackupEnabled = obj.optBoolean("autoBackupEnabled", def.autoBackupEnabled),
                    backupFrequency = obj.optString("backupFrequency", def.backupFrequency),
                    lastBackupText = obj.optString("lastBackupText", def.lastBackupText),
                    enhancedSyncEnabled = obj.optBoolean("enhancedSyncEnabled", def.enhancedSyncEnabled),
                    onlineStoreEnabled = obj.optBoolean("onlineStoreEnabled", def.onlineStoreEnabled),
                    onlineStoreTagline = obj.optString("onlineStoreTagline", def.onlineStoreTagline),
                    multiformEnabled = obj.optBoolean("multiformEnabled", def.multiformEnabled),
                    homeDisplayStyle = obj.optString("homeDisplayStyle", def.homeDisplayStyle),
                    homeDisplaySetByUser = obj.optBoolean("homeDisplaySetByUser", false),
                    cashSaleDefault = obj.optBoolean("cashSaleDefault", def.cashSaleDefault),
                    billingNameOfParties = obj.optBoolean("billingNameOfParties", def.billingNameOfParties),
                    poDetailsEnabled = obj.optBoolean("poDetailsEnabled", def.poDetailsEnabled),
                    addTimeOnTxn = obj.optBoolean("addTimeOnTxn", def.addTimeOnTxn),
                    inclusiveTaxDefault = obj.optBoolean("inclusiveTaxDefault", def.inclusiveTaxDefault),
                    displayPurchasePrice = obj.optBoolean("displayPurchasePrice", def.displayPurchasePrice),
                    freeItemQtyEnabled = obj.optBoolean("freeItemQtyEnabled", def.freeItemQtyEnabled),
                    itemCountEnabled = obj.optBoolean("itemCountEnabled", def.itemCountEnabled),
                    barcodeScanEnabled = obj.optBoolean("barcodeScanEnabled", def.barcodeScanEnabled),
                    txWiseTaxEnabled = obj.optBoolean("txWiseTaxEnabled", def.txWiseTaxEnabled),
                    txWiseDiscountEnabled = obj.optBoolean("txWiseDiscountEnabled", def.txWiseDiscountEnabled),
                    shareTransactionAs = obj.optString("shareTransactionAs", def.shareTransactionAs),
                    discountDuringPayment = obj.optBoolean("discountDuringPayment", def.discountDuringPayment),
                    linkPaymentsEnabled = obj.optBoolean("linkPaymentsEnabled", def.linkPaymentsEnabled),
                    dueDatesEnabled = obj.optBoolean("dueDatesEnabled", def.dueDatesEnabled),
                    invoicePreviewEnabled = obj.optBoolean("invoicePreviewEnabled", def.invoicePreviewEnabled),
                    additionalFieldsEnabled = obj.optBoolean("additionalFieldsEnabled", def.additionalFieldsEnabled),
                    transportDetailsEnabled = obj.optBoolean("transportDetailsEnabled", def.transportDetailsEnabled),
                    additionalChargesEnabled = obj.optBoolean("additionalChargesEnabled", def.additionalChargesEnabled),
                    showProfitOnSale = obj.optBoolean("showProfitOnSale", def.showProfitOnSale),
                    firmPrefix = obj.optString("firmPrefix", def.firmPrefix),
                    saleOrderPrefix = obj.optString("saleOrderPrefix", def.saleOrderPrefix),
                    purchasePrefix = obj.optString("purchasePrefix", def.purchasePrefix),
                    purchaseOrderPrefix = obj.optString("purchaseOrderPrefix", def.purchaseOrderPrefix),
                    estimatePrefix = obj.optString("estimatePrefix", def.estimatePrefix),
                    challanPrefix = obj.optString("challanPrefix", def.challanPrefix),
                    creditNotePrefix = obj.optString("creditNotePrefix", def.creditNotePrefix),
                    paymentInPrefix = obj.optString("paymentInPrefix", def.paymentInPrefix),
                    partyTinEnabled = obj.optBoolean("partyTinEnabled", def.partyTinEnabled),
                    partyGroupingEnabled = obj.optBoolean("partyGroupingEnabled", def.partyGroupingEnabled),
                    partyAdditionalFieldsEnabled = obj.optBoolean("partyAdditionalFieldsEnabled", def.partyAdditionalFieldsEnabled),
                    partyShippingEnabled = obj.optBoolean("partyShippingEnabled", def.partyShippingEnabled),
                    invitePartiesEnabled = obj.optBoolean("invitePartiesEnabled", def.invitePartiesEnabled),
                    loyaltyPointsEnabled = obj.optBoolean("loyaltyPointsEnabled", def.loyaltyPointsEnabled),
                    itemsEnabled = obj.optBoolean("itemsEnabled", def.itemsEnabled),
                    itemTypeMode = obj.optString("itemTypeMode", def.itemTypeMode),
                    stockMaintenanceEnabled = obj.optBoolean("stockMaintenanceEnabled", def.stockMaintenanceEnabled),
                    manufacturingEnabled = obj.optBoolean("manufacturingEnabled", def.manufacturingEnabled),
                    itemUnitsEnabled = obj.optBoolean("itemUnitsEnabled", def.itemUnitsEnabled),
                    defaultItemUnit = obj.optString("defaultItemUnit", def.defaultItemUnit),
                    itemCategoryEnabled = obj.optBoolean("itemCategoryEnabled", def.itemCategoryEnabled),
                    partyWiseRateEnabled = obj.optBoolean("partyWiseRateEnabled", def.partyWiseRateEnabled),
                    wholesalePriceEnabled = obj.optBoolean("wholesalePriceEnabled", def.wholesalePriceEnabled),
                    qtyDecimalPlaces = obj.optInt("qtyDecimalPlaces", def.qtyDecimalPlaces).coerceIn(0, 3),
                    itemWiseTaxEnabled = obj.optBoolean("itemWiseTaxEnabled", def.itemWiseTaxEnabled),
                    itemWiseDiscountEnabled = obj.optBoolean("itemWiseDiscountEnabled", def.itemWiseDiscountEnabled),
                    updateSalePriceFromTxn = obj.optBoolean("updateSalePriceFromTxn", def.updateSalePriceFromTxn),
                    itemAdditionalFieldsEnabled = obj.optBoolean("itemAdditionalFieldsEnabled", def.itemAdditionalFieldsEnabled),
                    itemDescriptionEnabled = obj.optBoolean("itemDescriptionEnabled", def.itemDescriptionEnabled),
                    printStyle = obj.optString("printStyle", def.printStyle),
                    printThemeColor = obj.optString("printThemeColor", def.printThemeColor),
                    printTextSize = obj.optString("printTextSize", def.printTextSize),
                    printPageSize = obj.optString("printPageSize", def.printPageSize),
                    printRepeatHeader = obj.optBoolean("printRepeatHeader", def.printRepeatHeader),
                    printCompanyName = obj.optBoolean("printCompanyName", def.printCompanyName),
                    printCompanyNameSize = obj.optString("printCompanyNameSize", def.printCompanyNameSize),
                    printShowLogo = obj.optBoolean("printShowLogo", def.printShowLogo),
                    printShowAddress = obj.optBoolean("printShowAddress", def.printShowAddress),
                    printShowEmail = obj.optBoolean("printShowEmail", def.printShowEmail),
                    printShowPhone = obj.optBoolean("printShowPhone", def.printShowPhone),
                    printTinOnSale = obj.optBoolean("printTinOnSale", def.printTinOnSale),
                    printExtraTopSpaces = obj.optInt("printExtraTopSpaces", def.printExtraTopSpaces).coerceIn(0, 10),
                    printOriginalDuplicate = obj.optBoolean("printOriginalDuplicate", def.printOriginalDuplicate),
                    printSaleTitle = obj.optString("printSaleTitle", def.printSaleTitle),
                    printEstimateTitle = obj.optString("printEstimateTitle", def.printEstimateTitle),
                    printChallanTitle = obj.optString("printChallanTitle", def.printChallanTitle),
                    printMinTableRows = obj.optInt("printMinTableRows", def.printMinTableRows).coerceIn(0, 20),
                    printColRate = obj.optBoolean("printColRate", def.printColRate),
                    printColQty = obj.optBoolean("printColQty", def.printColQty),
                    printColDiscount = obj.optBoolean("printColDiscount", def.printColDiscount),
                    printColTax = obj.optBoolean("printColTax", def.printColTax),
                    printTotalItemQty = obj.optBoolean("printTotalItemQty", def.printTotalItemQty),
                    printShowDecimal = obj.optBoolean("printShowDecimal", def.printShowDecimal),
                    printShowReceived = obj.optBoolean("printShowReceived", def.printShowReceived),
                    printShowBalance = obj.optBoolean("printShowBalance", def.printShowBalance),
                    printPartyCurrentBalance = obj.optBoolean("printPartyCurrentBalance", def.printPartyCurrentBalance),
                    printShowTaxDetails = obj.optBoolean("printShowTaxDetails", def.printShowTaxDetails),
                    printAmountGrouping = obj.optBoolean("printAmountGrouping", def.printAmountGrouping),
                    printShowAmountWords = obj.optBoolean("printShowAmountWords", def.printShowAmountWords),
                    printWordsFormat = obj.optString("printWordsFormat", def.printWordsFormat),
                    printShowYouSaved = obj.optBoolean("printShowYouSaved", def.printShowYouSaved),
                    printShowDescription = obj.optBoolean("printShowDescription", def.printShowDescription),
                    printShowSignature = obj.optBoolean("printShowSignature", def.printShowSignature),
                    printShowPaymentMode = obj.optBoolean("printShowPaymentMode", def.printShowPaymentMode),
                    printAcknowledgement = obj.optBoolean("printAcknowledgement", def.printAcknowledgement),
                    printDescription = obj.optString("printDescription", def.printDescription),
                    printTerms = obj.optString("printTerms", def.printTerms),
                    printSignatureText = obj.optString("printSignatureText", def.printSignatureText),
                    printAmountOnChallan = obj.optBoolean("printAmountOnChallan", def.printAmountOnChallan),
                    country = obj.optString("country", def.country),
                    defaultTaxRate = obj.optDouble("defaultTaxRate", def.defaultTaxRate).coerceIn(0.0, 100.0),
                    ntnNumber = obj.optString("ntnNumber", def.ntnNumber),
                    thankYouMessage = obj.optString("thankYouMessage", def.thankYouMessage),
                    paymentReminderEnabled = obj.optBoolean("paymentReminderEnabled", def.paymentReminderEnabled),
                    paymentReminderDaysBefore = obj.optInt("paymentReminderDaysBefore", def.paymentReminderDaysBefore).coerceIn(0, 30),
                    paymentReminderMessage = obj.optString("paymentReminderMessage", def.paymentReminderMessage),
                    storeTransferEnabled = obj.optBoolean("storeTransferEnabled", def.storeTransferEnabled),
                    estimateEnabled = obj.optBoolean("estimateEnabled", def.estimateEnabled),
                    otherIncomeEnabled = obj.optBoolean("otherIncomeEnabled", def.otherIncomeEnabled),
                    salePurchaseOrderEnabled = obj.optBoolean("salePurchaseOrderEnabled", def.salePurchaseOrderEnabled),
                    fixedAssetsEnabled = obj.optBoolean("fixedAssetsEnabled", def.fixedAssetsEnabled),
                    deliveryChallanEnabled = obj.optBoolean("deliveryChallanEnabled", def.deliveryChallanEnabled),
                    goodsReturnOnChallanEnabled = obj.optBoolean("goodsReturnOnChallanEnabled", def.goodsReturnOnChallanEnabled)
                )
            } catch (_: Exception) {
                VyaparExtraConfig()
            }
        }
    }
}

@Keep
@IgnoreExtraProperties
data class BusinessSettings(
    @DocumentId val id: String = "business",
    val userId: String = "",
    val activeCompanyId: String = DEFAULT_COMPANY_ID,
    val businessName: String = "RJ Mera Vyapar",
    val ownerName: String = "",
    val phone: String = "",
    val email: String = "",
    val gstin: String = "",
    val address: String = "",
    val bankName: String = "",
    val bankAccountNumber: String = "",
    val ifscCode: String = "",
    val upiId: String = "",
    val appLanguage: String = AppLanguage.EN.code,
    val currencySymbol: String = "Rs",
    val decimalPlaces: Int = 2,
    val dateFormat: String = "dd/MM/yyyy",
    val unsavedWarning: Boolean = true,
    val themeColor: String = ThemeColorOption.VYAPAR_RED.name,
    val themeMode: String = ThemeModeOption.LIGHT.name,
    val passcodeEnabled: Boolean = false,
    val passcodePin: String = "",
    val passcodeForEditDelete: Boolean = false,
    val taxEnabled: Boolean = true,
    val invoicePrefix: String = "INV-",
    val configJson: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedThemeColor(): ThemeColorOption = ThemeColorOption.fromRaw(themeColor)
    fun resolvedThemeMode(): ThemeModeOption = ThemeModeOption.fromRaw(themeMode)
    fun resolvedLanguage(): AppLanguage = AppLanguage.fromRaw(appLanguage)
    fun extraConfig(): VyaparExtraConfig = VyaparExtraConfig.fromJson(configJson)
}

const val DEFAULT_COMPANY_ID = "default_company"
const val STATUS_ACTIVE = "ACTIVE"
const val STATUS_TRASHED = "TRASHED"

object VyaparFormatters {
    private val dateKeyFormatter: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private val timeFormatter: SimpleDateFormat
        get() = SimpleDateFormat("HH:mm", Locale.US)

    private val monthPrefixFormatter: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM", Locale.US)

    fun todayDateKey(): String = dateKeyFormatter.format(Date())

    fun currentTimeText(): String = timeFormatter.format(Date())

    fun currentMonthPrefix(): String = monthPrefixFormatter.format(Date())

    fun formatReadableDate(dateKey: String, pattern: String = "dd/MM/yyyy"): String {
        return try {
            val d = dateKeyFormatter.parse(dateKey)
            val targetPattern = when (pattern) {
                "dd/MM/yyyy", "dd-MM-yyyy", "MM/dd/yyyy", "dd MMM yyyy", "yyyy-MM-dd" -> pattern
                else -> "dd-MM-yyyy"
            }
            if (d != null) SimpleDateFormat(targetPattern, Locale.US).format(d) else dateKey
        } catch (_: Exception) {
            dateKey
        }
    }

    fun formatAmount(
        amount: Double,
        symbol: String = "Rs",
        decimalPlaces: Int = 2,
        grouping: Boolean = true
    ): String {
        val absVal = abs(amount)
        val groupPrefix = if (grouping) "#,##" else "###"
        val pattern = when (decimalPlaces.coerceIn(0, 3)) {
            0 -> "${groupPrefix}0"
            1 -> "${groupPrefix}0.0"
            3 -> "${groupPrefix}0.000"
            else -> "${groupPrefix}0.00"
        }
        val formatted = DecimalFormat(pattern).format(absVal)
        return if (amount < -0.005) "-$symbol $formatted" else "$symbol $formatted"
    }

    fun formatQty(qty: Double, decimals: Int = 2): String {
        val pattern = when (decimals.coerceIn(0, 3)) {
            0 -> "#,##0"
            1 -> "#,##0.#"
            3 -> "#,##0.###"
            else -> "#,##0.##"
        }
        return DecimalFormat(pattern).format(qty)
    }

    fun amountInWords(amount: Double, format: String = "INDIAN"): String {
        val whole = abs(amount).toLong()
        if (whole == 0L) return "Zero Only"
        return if (format == "INTERNATIONAL") {
            "${convertNumberToInternationalWords(whole)} Only"
        } else {
            "${convertNumberToWords(whole)} Only"
        }
    }

    private fun convertNumberToInternationalWords(n: Long): String {
        val units = arrayOf(
            "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
            "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
            "Seventeen", "Eighteen", "Nineteen"
        )
        val tens = arrayOf("", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety")
        fun threeDigits(v: Int): String {
            val h = v / 100
            val rem = v % 100
            val two = if (rem < 20) units[rem] else "${tens[rem / 10]}${if (rem % 10 > 0) " ${units[rem % 10]}" else ""}"
            return buildString {
                if (h > 0) append("${units[h]} Hundred")
                if (two.isNotEmpty()) {
                    if (isNotEmpty()) append(" ")
                    append(two)
                }
            }
        }
        if (n < 1000L) return threeDigits(n.toInt())
        val billion = (n / 1_000_000_000L).toInt()
        val million = ((n / 1_000_000L) % 1000L).toInt()
        val thousand = ((n / 1_000L) % 1000L).toInt()
        val rest = (n % 1000L).toInt()
        return buildString {
            if (billion > 0) append("${threeDigits(billion)} Billion ")
            if (million > 0) append("${threeDigits(million)} Million ")
            if (thousand > 0) append("${threeDigits(thousand)} Thousand ")
            if (rest > 0) append(threeDigits(rest))
        }.trim()
    }

    private fun convertNumberToWords(n: Long): String {
        val units = arrayOf(
            "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
            "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
            "Seventeen", "Eighteen", "Nineteen"
        )
        val tens = arrayOf("", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety")
        fun twoDigits(v: Int): String = if (v < 20) units[v] else "${tens[v / 10]}${if (v % 10 > 0) " ${units[v % 10]}" else ""}"
        fun threeDigits(v: Int): String {
            val h = v / 100
            val rem = v % 100
            return buildString {
                if (h > 0) append("${units[h]} Hundred")
                if (rem > 0) {
                    if (isNotEmpty()) append(" ")
                    append(twoDigits(rem))
                }
            }
        }
        if (n < 1000) return threeDigits(n.toInt())
        val crore = (n / 10_000_000L).toInt()
        val lakh = ((n / 100_000L) % 100).toInt()
        val thousand = ((n / 1_000L) % 100).toInt()
        val rest = (n % 1000L).toInt()
        return buildString {
            if (crore > 0) append("${convertNumberToWords(crore.toLong())} Crore ")
            if (lakh > 0) append("${twoDigits(lakh)} Lakh ")
            if (thousand > 0) append("${twoDigits(thousand)} Thousand ")
            if (rest > 0) append(threeDigits(rest))
        }.trim()
    }

    fun printTransactionTitle(txType: TransactionType, extra: VyaparExtraConfig): String = when (txType) {
        TransactionType.SALE -> extra.printSaleTitle.ifBlank { txType.label }
        TransactionType.ESTIMATE -> extra.printEstimateTitle.ifBlank { txType.label }
        TransactionType.DELIVERY_CHALLAN -> extra.printChallanTitle.ifBlank { txType.label }
        else -> txType.label
    }

    fun buildInvoiceShareText(tx: VyaparTransaction, settings: BusinessSettings): String {
        val sym = settings.currencySymbol
        val extra = settings.extraConfig()
        val dec = if (extra.printShowDecimal) settings.decimalPlaces else 0
        val grouping = extra.printAmountGrouping
        val showAmt = tx.resolvedType() != TransactionType.DELIVERY_CHALLAN || extra.printAmountOnChallan || tx.printAmountOnChallan
        return buildString {
            if (extra.printCompanyName) appendLine("*${settings.businessName}*")
            if (extra.printShowAddress && settings.address.isNotBlank()) appendLine(settings.address)
            if (extra.printShowPhone && settings.phone.isNotBlank()) appendLine("Ph: ${settings.phone}")
            if (extra.printShowEmail && settings.email.isNotBlank()) appendLine("Email: ${settings.email}")
            if (extra.printTinOnSale && settings.gstin.isNotBlank()) appendLine("GST/TIN: ${settings.gstin}")
            if (extra.ntnNumber.isNotBlank()) appendLine("NTN: ${extra.ntnNumber}")
            appendLine("-------------------------")
            appendLine("${printTransactionTitle(tx.resolvedType(), extra)}: ${tx.invoiceNumber}")
            append("Date: ${formatReadableDate(tx.dateKey, settings.dateFormat)}")
            if (extra.addTimeOnTxn && tx.txTime.isNotBlank()) append(" ${tx.txTime}")
            appendLine()
            if (tx.dueDate.isNotBlank()) appendLine("Due Date: ${formatReadableDate(tx.dueDate, settings.dateFormat)}")
            appendLine("Party: ${tx.partyName}")
            if (tx.poNumber.isNotBlank()) appendLine("PO #: ${tx.poNumber}")
            if (tx.transportDetails.isNotBlank()) appendLine("Transport: ${tx.transportDetails}")
            if (tx.lineItems.isNotEmpty()) {
                appendLine("Items:")
                tx.lineItems.forEach { item ->
                    val freeNote = if (item.freeQty > 0) " +${formatQty(item.freeQty)} free" else ""
                    if (showAmt) {
                        appendLine("• ${item.itemName} (${formatQty(item.qty, extra.qtyDecimalPlaces)}$freeNote ${item.unit} x ${formatAmount(item.rate, sym, dec, grouping)}) = ${formatAmount(item.lineTotal, sym, dec, grouping)}")
                    } else {
                        appendLine("• ${item.itemName} (${formatQty(item.qty, extra.qtyDecimalPlaces)}$freeNote ${item.unit})")
                    }
                }
                if (extra.printTotalItemQty) {
                    val totalQty = tx.lineItems.sumOf { it.qty + it.freeQty }
                    appendLine("Total Qty: ${formatQty(totalQty, extra.qtyDecimalPlaces)}")
                }
            }
            if (showAmt) {
                appendLine("-------------------------")
                if (extra.printShowTaxDetails && tx.taxAmount > 0.01) {
                    appendLine("Tax: ${formatAmount(tx.taxAmount, sym, dec, grouping)}")
                }
                if (extra.printShowYouSaved && tx.discountAmount > 0.01) {
                    appendLine("You Saved: ${formatAmount(tx.discountAmount, sym, dec, grouping)}")
                }
                if (tx.additionalCharges > 0.01) {
                    appendLine("Extra Charges: ${formatAmount(tx.additionalCharges, sym, dec, grouping)}")
                }
                appendLine("Total: ${formatAmount(tx.totalAmount, sym, dec, grouping)}")
                if (extra.printShowAmountWords && extra.printWordsFormat != "OFF") {
                    appendLine("In Words: ${amountInWords(tx.totalAmount, extra.printWordsFormat)}")
                }
                if (tx.resolvedType().isItemDocument() && tx.resolvedType() != TransactionType.ESTIMATE) {
                    if (extra.printShowReceived) appendLine("Paid/Received: ${formatAmount(tx.paidAmount, sym, dec, grouping)}")
                    if (extra.printShowBalance && tx.balanceAmount > 0.01) {
                        appendLine("Balance Due: ${formatAmount(tx.balanceAmount, sym, dec, grouping)}")
                    }
                }
                if (extra.printShowPaymentMode) {
                    appendLine("Mode: ${tx.resolvedPaymentMode().label} (${tx.resolvedPaymentAccount().label})")
                }
            }
            if (tx.notes.isNotBlank()) appendLine("Note: ${tx.notes}")
            if (extra.printShowDescription && extra.printDescription.isNotBlank()) appendLine(extra.printDescription)
            if (extra.printTerms.isNotBlank()) appendLine("Terms: ${extra.printTerms.replace("\n", " | ")}")
            if (extra.thankYouMessage.isNotBlank()) appendLine(extra.thankYouMessage)
        }
    }
}
