package com.example.data

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.zip.ZipInputStream

data class DataAuditReport(
    val isHealthy: Boolean,
    val checkedParties: Int,
    val checkedItems: Int,
    val checkedTransactions: Int,
    val issues: List<String>
)

data class ImportedPartyDraft(
    val name: String,
    val phone: String = "",
    val email: String = "",
    val gstin: String = "",
    val address: String = "",
    val partyType: PartyType = PartyType.CUSTOMER,
    val balance: Double = 0.0
)

data class ImportedItemDraft(
    val name: String,
    val unit: String = "Pcs",
    val category: String = "",
    val hsnCode: String = "",
    val barcode: String = "",
    val salePrice: Double = 0.0,
    val purchasePrice: Double = 0.0,
    val taxPercent: Double = 0.0,
    val stockQty: Double = 0.0
)

data class ImportedTransactionDraft(
    val txType: TransactionType = TransactionType.SALE,
    val invoiceNumber: String = "",
    val partyName: String = "Cash Party",
    val dateKey: String = VyaparFormatters.todayDateKey(),
    val paymentMode: PaymentMode = PaymentMode.CASH,
    val paymentAccount: PaymentAccount = PaymentAccount.CASH,
    val totalAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val balanceAmount: Double = 0.0,
    val notes: String = ""
)

data class ParsedBackupBundle(
    val sourceFormat: String,
    val parties: List<ImportedPartyDraft> = emptyList(),
    val items: List<ImportedItemDraft> = emptyList(),
    val transactions: List<ImportedTransactionDraft> = emptyList()
) {
    val totalCount: Int
        get() = parties.size + items.size + transactions.size
}

object VyaparDataTools {

    fun verifyBusinessData(
        parties: List<VyaparParty>,
        items: List<VyaparItem>,
        transactions: List<VyaparTransaction>
    ): DataAuditReport {
        val issues = mutableListOf<String>()

        items.filter { it.stockQty < 0.0 }.forEach {
            issues.add("Negative stock on '${it.name}' (${VyaparFormatters.formatQty(it.stockQty)} ${it.unit})")
        }
        items.filter { it.salePrice < it.purchasePrice && it.salePrice > 0.0 }.forEach {
            issues.add("Sale price lower than purchase price on '${it.name}'")
        }
        transactions.filter { it.paidAmount > it.totalAmount + 0.01 }.forEach {
            issues.add("Overpaid bill #${it.invoiceNumber} (${it.partyName})")
        }
        val duplicateInvoices = transactions
            .filter { it.invoiceNumber.isNotBlank() }
            .groupBy { "${it.txType}:${it.invoiceNumber}" }
            .filterValues { it.size > 1 }
        duplicateInvoices.forEach { (key, list) ->
            issues.add("Duplicate bill number $key (${list.size} times)")
        }

        return DataAuditReport(
            isHealthy = issues.isEmpty(),
            checkedParties = parties.size,
            checkedItems = items.size,
            checkedTransactions = transactions.size,
            issues = issues
        )
    }

    fun exportItemsToCsv(items: List<VyaparItem>): String = buildString {
        appendLine("Name,Type,Category,Unit,HSN,Barcode,SalePrice,WholesalePrice,PurchasePrice,TaxPercent,StockQty,MinAlert")
        items.forEach { i ->
            val safeName = i.name.replace(",", " ")
            val safeCat = i.category.replace(",", " ")
            appendLine("$safeName,${i.itemType},$safeCat,${i.unit},${i.hsnCode},${i.barcode},${i.salePrice},${i.wholesalePrice},${i.purchasePrice},${i.taxPercent},${i.stockQty},${i.minStockAlert}")
        }
    }

    fun exportBackupJson(
        companies: List<VyaparCompany>,
        parties: List<VyaparParty>,
        items: List<VyaparItem>,
        transactions: List<VyaparTransaction>,
        fixedAssets: List<FixedAsset>,
        settings: BusinessSettings
    ): String {
        val root = JSONObject()
        root.put("app", "RJ Mera Vyapar")
        root.put("exportedAt", VyaparFormatters.todayDateKey())
        root.put("businessName", settings.businessName)

        val compArr = JSONArray()
        companies.forEach { c ->
            compArr.put(
                JSONObject().apply {
                    put("name", c.name)
                    put("phone", c.phone)
                    put("email", c.email)
                    put("gstin", c.gstin)
                    put("address", c.address)
                    put("companyTag", c.companyTag)
                }
            )
        }
        root.put("companies", compArr)

        val partyArr = JSONArray()
        parties.forEach { p ->
            partyArr.put(
                JSONObject().apply {
                    put("name", p.name)
                    put("phone", p.phone)
                    put("email", p.email)
                    put("gstin", p.gstin)
                    put("address", p.address)
                    put("partyType", p.partyType)
                    put("balance", p.balance)
                }
            )
        }
        root.put("parties", partyArr)

        val itemArr = JSONArray()
        items.forEach { it ->
            itemArr.put(
                JSONObject().apply {
                    put("name", it.name)
                    put("itemType", it.itemType)
                    put("category", it.category)
                    put("unit", it.unit)
                    put("hsnCode", it.hsnCode)
                    put("barcode", it.barcode)
                    put("salePrice", it.salePrice)
                    put("purchasePrice", it.purchasePrice)
                    put("taxPercent", it.taxPercent)
                    put("stockQty", it.stockQty)
                }
            )
        }
        root.put("items", itemArr)

        val txArr = JSONArray()
        transactions.forEach { t ->
            txArr.put(
                JSONObject().apply {
                    put("txType", t.txType)
                    put("invoiceNumber", t.invoiceNumber)
                    put("partyName", t.partyName)
                    put("dateKey", t.dateKey)
                    put("paymentMode", t.paymentMode)
                    put("paymentAccount", t.paymentAccount)
                    put("totalAmount", t.totalAmount)
                    put("paidAmount", t.paidAmount)
                    put("balanceAmount", t.balanceAmount)
                    put("notes", t.notes)
                }
            )
        }
        root.put("transactions", txArr)

        val assetArr = JSONArray()
        fixedAssets.forEach { a ->
            assetArr.put(
                JSONObject().apply {
                    put("name", a.name)
                    put("category", a.category)
                    put("purchaseDate", a.purchaseDate)
                    put("purchaseValue", a.purchaseValue)
                }
            )
        }
        root.put("fixedAssets", assetArr)

        return root.toString(2)
    }

    fun parseBackupFromUri(context: Context, uri: Uri): ParsedBackupBundle {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Could not open selected backup file")
        return parseBackupBytes(context, bytes)
    }

    fun parseBackupBytes(context: Context, bytes: ByteArray): ParsedBackupBundle {
        if (bytes.isEmpty()) throw IllegalArgumentException("Backup file is empty")

        // 1. SQLite header check: "SQLite format 3"
        if (bytes.size >= 16) {
            val header = String(bytes, 0, 15, Charsets.US_ASCII)
            if (header == "SQLite format 3") {
                return parseVyaparSqliteBytes(context, bytes)
            }
        }

        // 2. ZIP archive check: PK\x03\x04 (Vyapar .vyp backups are often zipped SQLite databases)
        if (bytes.size >= 4 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte()) {
            ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory) {
                        val lower = entry.name.lowercase()
                        val entryBytes = zis.readBytes()
                        if (entryBytes.size >= 16 &&
                            String(entryBytes, 0, 15, Charsets.US_ASCII) == "SQLite format 3"
                        ) {
                            val sqliteParsed = parseVyaparSqliteBytes(context, entryBytes)
                            return sqliteParsed.copy(sourceFormat = "Vyapar ZIP (${entry.name})")
                        }
                        if (lower.endsWith(".json")) {
                            val text = entryBytes.toString(Charsets.UTF_8)
                            val jsonParsed = parseBackupJson(text)
                            if (jsonParsed.totalCount > 0) {
                                return jsonParsed.copy(sourceFormat = "Vyapar ZIP JSON (${entry.name})")
                            }
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
            throw IllegalArgumentException("ZIP archive does not contain a readable Vyapar SQLite (.vyp) or JSON file.")
        }

        // 3. Plain JSON backup fallback
        val asText = bytes.toString(Charsets.UTF_8).trim()
        if (asText.startsWith("{") || asText.startsWith("[")) {
            return parseBackupJson(asText)
        }

        throw IllegalArgumentException("Unsupported backup format. Choose a Vyapar (.vyp) or RJ Mera Vyapar (.json) file.")
    }

    fun parseBackupJson(rawJson: String): ParsedBackupBundle {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) return ParsedBackupBundle("JSON Backup")
        val obj = JSONObject(trimmed)
        val parties = parsePartiesImport(trimmed)
        val items = parseItemsImport(trimmed)
        val txList = buildList {
            val txArr = obj.optJSONArray("transactions") ?: JSONArray()
            for (i in 0 until txArr.length()) {
                val o = txArr.optJSONObject(i) ?: continue
                val total = o.optDouble("totalAmount", 0.0).coerceAtLeast(0.0)
                val paid = o.optDouble("paidAmount", total).coerceIn(0.0, total)
                val bal = o.optDouble("balanceAmount", (total - paid).coerceAtLeast(0.0)).coerceAtLeast(0.0)
                add(
                    ImportedTransactionDraft(
                        txType = TransactionType.fromRaw(o.optString("txType", "SALE")),
                        invoiceNumber = o.optString("invoiceNumber", ""),
                        partyName = o.optString("partyName", "Cash Party").ifBlank { "Cash Party" },
                        dateKey = normalizeDateKey(o.optString("dateKey", VyaparFormatters.todayDateKey())),
                        paymentMode = PaymentMode.fromRaw(o.optString("paymentMode", "CASH")),
                        paymentAccount = PaymentAccount.fromRaw(o.optString("paymentAccount", "CASH")),
                        totalAmount = total,
                        paidAmount = paid,
                        balanceAmount = bal,
                        notes = o.optString("notes", "")
                    )
                )
            }
        }
        return ParsedBackupBundle(
            sourceFormat = "JSON Backup",
            parties = parties,
            items = items,
            transactions = txList
        )
    }

    fun parseVyaparSqliteBytes(context: Context, sqliteBytes: ByteArray): ParsedBackupBundle {
        val tempFile = File.createTempFile("vyapar_import_", ".db", context.cacheDir)
        return try {
            tempFile.writeBytes(sqliteBytes)
            val db = SQLiteDatabase.openDatabase(tempFile.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
            db.use { sqlite ->
                val tables = mutableSetOf<String>()
                sqlite.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type='table'",
                    null
                ).use { c ->
                    while (c.moveToNext()) {
                        tables.add(c.getString(0).lowercase())
                    }
                }

                val partiesById = mutableMapOf<String, String>()
                val parties = mutableListOf<ImportedPartyDraft>()
                val partyTable = listOf("kb_names", "parties", "party").firstOrNull { it in tables }
                if (partyTable != null) {
                    sqlite.rawQuery("SELECT * FROM $partyTable", null).use { c ->
                        while (c.moveToNext()) {
                            val name = c.getStrAny("full_name", "name", "party_name").trim()
                            if (name.isEmpty()) continue
                            val id = c.getStrAny("name_id", "id", "_id")
                            if (id.isNotBlank()) partiesById[id] = name
                            val typeRaw = c.getStrAny("name_type", "party_type", "partyType")
                            val pType = when (typeRaw.trim().uppercase()) {
                                "2", "SUPPLIER", "VENDOR" -> PartyType.SUPPLIER
                                "3", "BOTH" -> PartyType.BOTH
                                else -> PartyType.CUSTOMER
                            }
                            parties.add(
                                ImportedPartyDraft(
                                    name = name,
                                    phone = c.getStrAny("phone_number", "phone", "mobile"),
                                    email = c.getStrAny("email"),
                                    gstin = c.getStrAny("gst_no", "gstin"),
                                    address = c.getStrAny("address", "billing_address"),
                                    partyType = pType,
                                    balance = c.getDblAny("amount", "balance", "opening_balance")
                                )
                            )
                        }
                    }
                }

                val items = mutableListOf<ImportedItemDraft>()
                val itemTable = listOf("kb_items", "items", "products").firstOrNull { it in tables }
                if (itemTable != null) {
                    sqlite.rawQuery("SELECT * FROM $itemTable", null).use { c ->
                        while (c.moveToNext()) {
                            val name = c.getStrAny("item_name", "name", "product_name").trim()
                            if (name.isEmpty()) continue
                            items.add(
                                ImportedItemDraft(
                                    name = name,
                                    unit = c.getStrAny("item_unit", "unit", "primary_unit").ifBlank { "Pcs" },
                                    category = c.getStrAny("item_category", "category"),
                                    hsnCode = c.getStrAny("item_hsn_code", "hsnCode", "hsn"),
                                    barcode = c.getStrAny("item_code", "barcode", "sku"),
                                    salePrice = c.getDblAny("item_sale_unit_price", "salePrice", "sale_price"),
                                    purchasePrice = c.getDblAny("item_purchase_unit_price", "purchasePrice", "purchase_price"),
                                    taxPercent = c.getDblAny("item_tax_rate", "taxPercent", "gst"),
                                    stockQty = c.getDblAny("item_stock_quantity", "stockQty", "stock", "opening_stock")
                                )
                            )
                        }
                    }
                }

                val transactions = mutableListOf<ImportedTransactionDraft>()
                val txTable = listOf("kb_transactions", "transactions", "txns").firstOrNull { it in tables }
                if (txTable != null) {
                    sqlite.rawQuery("SELECT * FROM $txTable", null).use { c ->
                        while (c.moveToNext()) {
                            val total = c.getDblAny("txn_total_amount", "totalAmount", "total_amount", "amount")
                            val cash = c.getDblAny("txn_cash_amount", "paidAmount", "paid_amount")
                            val bal = c.getDblAny("txn_balance_amount", "balanceAmount", "balance_amount")
                            val effectiveTotal = if (total > 0.0) total else (cash + bal)
                            val effectivePaid = if (cash > 0.0) cash else (effectiveTotal - bal).coerceAtLeast(0.0)
                            val effectiveBal = if (bal > 0.0) bal else (effectiveTotal - effectivePaid).coerceAtLeast(0.0)

                            val rawType = c.getStrAny("txn_type", "txType", "type")
                            val txType = mapVyaparTxnType(rawType)
                            val partyIdRef = c.getStrAny("txn_name_id", "partyId", "party_id")
                            val partyName = c.getStrAny("partyName", "party_name")
                                .ifBlank { partiesById[partyIdRef].orEmpty() }
                                .ifBlank { "Cash Party" }
                            val rawDate = c.getStrAny("txn_date", "dateKey", "date")
                            transactions.add(
                                ImportedTransactionDraft(
                                    txType = txType,
                                    invoiceNumber = c.getStrAny("txn_ref_no", "invoiceNumber", "invoice_no"),
                                    partyName = partyName,
                                    dateKey = normalizeDateKey(rawDate),
                                    paymentMode = if (effectiveBal > 0.01 && effectivePaid <= 0.01) PaymentMode.CREDIT else PaymentMode.CASH,
                                    paymentAccount = PaymentAccount.CASH,
                                    totalAmount = effectiveTotal.coerceAtLeast(0.0),
                                    paidAmount = effectivePaid.coerceIn(0.0, effectiveTotal.coerceAtLeast(0.0)),
                                    balanceAmount = effectiveBal.coerceAtLeast(0.0),
                                    notes = c.getStrAny("txn_description", "notes", "description")
                                )
                            )
                        }
                    }
                }

                ParsedBackupBundle(
                    sourceFormat = "Vyapar SQLite (.vyp)",
                    parties = parties,
                    items = items,
                    transactions = transactions
                )
            }
        } finally {
            tempFile.delete()
        }
    }

    private fun mapVyaparTxnType(raw: String): TransactionType {
        return when (raw.trim().uppercase()) {
            "1", "SALE", "SALE INVOICE" -> TransactionType.SALE
            "2", "PURCHASE", "PURCHASE BILL" -> TransactionType.PURCHASE
            "3", "PAYMENT_IN", "PAYMENT IN" -> TransactionType.PAYMENT_IN
            "4", "PAYMENT_OUT", "PAYMENT OUT" -> TransactionType.PAYMENT_OUT
            "5", "EXPENSE" -> TransactionType.EXPENSE
            "6", "SALE_RETURN", "CREDIT_NOTE" -> TransactionType.SALE_RETURN
            "7", "PURCHASE_RETURN", "DEBIT_NOTE" -> TransactionType.PURCHASE_RETURN
            "8", "OTHER_INCOME" -> TransactionType.OTHER_INCOME
            "9", "PURCHASE_ORDER" -> TransactionType.PURCHASE_ORDER
            "10", "SALE_ORDER" -> TransactionType.SALE_ORDER
            "11", "DELIVERY_CHALLAN" -> TransactionType.DELIVERY_CHALLAN
            "27", "ESTIMATE", "QUOTATION" -> TransactionType.ESTIMATE
            else -> TransactionType.fromRaw(raw.trim().uppercase())
        }
    }

    private fun normalizeDateKey(raw: String): String {
        val clean = raw.trim().take(10)
        if (Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(clean)) return clean
        val parsers = listOf("dd-MM-yyyy", "dd/MM/yyyy", "MM/dd/yyyy", "yyyy/MM/dd")
        val outFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        for (p in parsers) {
            try {
                val parsed = SimpleDateFormat(p, Locale.US).parse(clean)
                if (parsed != null) return outFmt.format(parsed)
            } catch (_: Exception) {
            }
        }
        return VyaparFormatters.todayDateKey()
    }

    private fun Cursor.getStrAny(vararg candidates: String): String {
        for (col in candidates) {
            val idx = getColumnIndex(col)
            if (idx >= 0 && !isNull(idx)) {
                return getString(idx).orEmpty()
            }
        }
        return ""
    }

    private fun Cursor.getDblAny(vararg candidates: String): Double {
        for (col in candidates) {
            val idx = getColumnIndex(col)
            if (idx >= 0 && !isNull(idx)) {
                return getDouble(idx)
            }
        }
        return 0.0
    }

    /**
     * Parses CSV (Name,Unit,SalePrice,PurchasePrice,StockQty,Tax) OR JSON (including BillBook export JSON)
     */
    fun parseItemsImport(rawText: String): List<ImportedItemDraft> {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) return emptyList()

        if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
            return try {
                val arr = if (trimmed.startsWith("[")) {
                    JSONArray(trimmed)
                } else {
                    val obj = JSONObject(trimmed)
                    obj.optJSONArray("items")
                        ?: obj.optJSONArray("products")
                        ?: obj.optJSONArray("inventory")
                        ?: JSONArray()
                }
                buildList {
                    for (idx in 0 until arr.length()) {
                        val o = arr.optJSONObject(idx) ?: continue
                        val name = o.optString("name", o.optString("itemName", o.optString("product_name", ""))).trim()
                        if (name.isEmpty()) continue
                        add(
                            ImportedItemDraft(
                                name = name,
                                unit = o.optString("unit", o.optString("primary_unit", "Pcs")).ifBlank { "Pcs" },
                                category = o.optString("category", ""),
                                hsnCode = o.optString("hsnCode", o.optString("hsn", "")),
                                barcode = o.optString("barcode", o.optString("sku", "")),
                                salePrice = o.optDouble("salePrice", o.optDouble("selling_price", 0.0)),
                                purchasePrice = o.optDouble("purchasePrice", o.optDouble("purchase_price", 0.0)),
                                taxPercent = o.optDouble("taxPercent", o.optDouble("gst", 0.0)),
                                stockQty = o.optDouble("stockQty", o.optDouble("stock", o.optDouble("opening_stock", 0.0)))
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }

        val lines = trimmed.lines().map { it.trim() }.filter { it.isNotEmpty() }
        return buildList {
            lines.forEachIndexed { index, line ->
                val cols = line.split(",").map { it.trim() }
                if (cols.isEmpty()) return@forEachIndexed
                val firstLower = cols[0].lowercase()
                if (index == 0 && (firstLower == "name" || firstLower == "item name" || firstLower == "itemname")) {
                    return@forEachIndexed
                }
                val name = cols[0]
                if (name.isBlank()) return@forEachIndexed
                // Support both 12-col full CSV and simple Name,Unit,Sale,Purchase,Stock,Tax CSV
                if (cols.size >= 10) {
                    add(
                        ImportedItemDraft(
                            name = name,
                            category = cols.getOrElse(2) { "" },
                            unit = cols.getOrElse(3) { "Pcs" }.ifBlank { "Pcs" },
                            hsnCode = cols.getOrElse(4) { "" },
                            barcode = cols.getOrElse(5) { "" },
                            salePrice = cols.getOrElse(6) { "0" }.toDoubleOrNull() ?: 0.0,
                            purchasePrice = cols.getOrElse(8) { "0" }.toDoubleOrNull() ?: 0.0,
                            taxPercent = cols.getOrElse(9) { "0" }.toDoubleOrNull() ?: 0.0,
                            stockQty = cols.getOrElse(10) { "0" }.toDoubleOrNull() ?: 0.0
                        )
                    )
                } else {
                    add(
                        ImportedItemDraft(
                            name = name,
                            unit = cols.getOrElse(1) { "Pcs" }.ifBlank { "Pcs" },
                            salePrice = cols.getOrElse(2) { "0" }.toDoubleOrNull() ?: 0.0,
                            purchasePrice = cols.getOrElse(3) { "0" }.toDoubleOrNull() ?: 0.0,
                            stockQty = cols.getOrElse(4) { "0" }.toDoubleOrNull() ?: 0.0,
                            taxPercent = cols.getOrElse(5) { "0" }.toDoubleOrNull() ?: 0.0
                        )
                    )
                }
            }
        }
    }

    fun parsePartiesImport(rawText: String): List<ImportedPartyDraft> {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) return emptyList()

        if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
            return try {
                val arr = if (trimmed.startsWith("[")) JSONArray(trimmed)
                else JSONObject(trimmed).optJSONArray("parties") ?: JSONArray()
                buildList {
                    for (idx in 0 until arr.length()) {
                        val o = arr.optJSONObject(idx) ?: continue
                        val name = o.optString("name", o.optString("partyName", "")).trim()
                        if (name.isEmpty()) continue
                        add(
                            ImportedPartyDraft(
                                name = name,
                                phone = o.optString("phone", o.optString("mobile", "")),
                                email = o.optString("email", ""),
                                gstin = o.optString("gstin", ""),
                                address = o.optString("address", ""),
                                partyType = PartyType.fromRaw(o.optString("partyType", "CUSTOMER")),
                                balance = o.optDouble("balance", 0.0)
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }

        val lines = trimmed.lines().map { it.trim() }.filter { it.isNotEmpty() }
        return buildList {
            lines.forEachIndexed { index, line ->
                val cols = line.split(",").map { it.trim() }
                if (cols.isEmpty()) return@forEachIndexed
                if (index == 0 && cols[0].lowercase() in setOf("name", "party", "party name")) return@forEachIndexed
                val name = cols[0]
                if (name.isBlank()) return@forEachIndexed
                add(
                    ImportedPartyDraft(
                        name = name,
                        phone = cols.getOrElse(1) { "" },
                        partyType = PartyType.fromRaw(cols.getOrElse(2) { "CUSTOMER" }.uppercase()),
                        balance = cols.getOrElse(3) { "0" }.toDoubleOrNull() ?: 0.0,
                        address = cols.getOrElse(4) { "" }
                    )
                )
            }
        }
    }
}
