package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.PaymentAccount
import com.example.data.PaymentMode
import com.example.data.TransactionType
import com.example.data.VyaparFormatters
import com.example.data.VyaparLineItem
import com.example.data.VyaparParty
import com.example.data.VyaparTransaction
import com.example.ui.theme.ReceiveGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionEntrySheet(
    initialType: TransactionType,
    preselectedParty: VyaparParty?,
    state: VyaparUiState.Success,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        txType: TransactionType,
        invoiceNumber: String,
        partyId: String,
        partyName: String,
        dateKey: String,
        dueDate: String,
        paymentTerms: String,
        paymentMode: PaymentMode,
        paymentAccount: PaymentAccount,
        poNumber: String,
        transportDetails: String,
        additionalField: String,
        linkedTxId: String,
        printAmountOnChallan: Boolean,
        subtotal: Double,
        discountAmount: Double,
        taxAmount: Double,
        additionalCharges: Double,
        totalAmount: Double,
        paidAmount: Double,
        notes: String,
        lineItems: List<VyaparLineItem>
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces
    val extra = state.extra
    val taxEnabled = state.settings.taxEnabled && extra.txWiseTaxEnabled

    var txType by remember(initialType) { mutableStateOf(initialType) }

    if (txType == TransactionType.SALE) {
        SaleInvoiceEntryScreen(
            initialType = txType,
            preselectedParty = preselectedParty,
            state = state,
            isSaving = isSaving,
            onDismiss = onDismiss,
            onSubmit = onSubmit
        )
        return
    }

    var invoiceNumber by remember(txType) { mutableStateOf(state.nextInvoiceNumber(txType)) }
    var selectedParty by remember(preselectedParty) { mutableStateOf(preselectedParty) }
    var customPartyName by remember(preselectedParty, txType) {
        mutableStateOf(
            preselectedParty?.name ?: when (txType) {
                TransactionType.EXPENSE -> "Shop Expense"
                TransactionType.OTHER_INCOME -> "Other Income"
                TransactionType.CASH_ADJUST -> "Cash Adjustment"
                TransactionType.BANK_ADJUST -> "Bank Adjustment"
                else -> "Cash Party"
            }
        )
    }

    val lineItems = remember { mutableStateListOf<VyaparLineItem>() }
    var showAddLineForm by remember { mutableStateOf(false) }
    var lineName by remember { mutableStateOf("") }
    var lineQty by remember { mutableStateOf("1") }
    var lineFreeQty by remember { mutableStateOf("0") }
    var lineRate by remember { mutableStateOf("") }
    var lineTax by remember(extra.defaultTaxRate) {
        mutableStateOf(
            if (extra.defaultTaxRate > 0.0) VyaparFormatters.formatQty(extra.defaultTaxRate).replace(",", "") else "0"
        )
    }
    var barcodeFilter by remember { mutableStateOf("") }
    var showBarcodeScanner by remember { mutableStateOf(false) }

    var directAmountText by remember { mutableStateOf("") }
    var discountText by remember { mutableStateOf("") }
    var additionalChargesText by remember { mutableStateOf("") }
    var paidAmountText by remember { mutableStateOf("") }
    var paymentMode by remember {
        mutableStateOf(if (extra.cashSaleDefault) PaymentMode.CASH else PaymentMode.CREDIT)
    }
    var paymentAccount by remember {
        mutableStateOf(if (initialType == TransactionType.BANK_ADJUST) PaymentAccount.BANK else PaymentAccount.CASH)
    }
    var taxInclusive by remember { mutableStateOf(extra.inclusiveTaxDefault) }
    var dueDate by remember { mutableStateOf("") }
    var paymentTerms by remember { mutableStateOf("") }
    var poNumber by remember { mutableStateOf("") }
    var transportDetails by remember { mutableStateOf("") }
    var additionalField by remember { mutableStateOf("") }
    var printAmountOnChallan by remember { mutableStateOf(extra.printAmountOnChallan) }
    var linkedTx by remember { mutableStateOf<VyaparTransaction?>(null) }
    var notes by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val isItemDoc = txType.isItemDocument()

    val itemsSubtotal = lineItems.sumOf { it.qty * it.rate }
    val itemsTaxTotal = if (taxEnabled && !taxInclusive) {
        lineItems.sumOf { (it.qty * it.rate) * (it.taxPercent / 100.0) }
    } else 0.0
    val directAmt = directAmountText.toDoubleOrNull() ?: 0.0
    val discount = if (extra.txWiseDiscountEnabled) (discountText.toDoubleOrNull() ?: 0.0) else 0.0
    val extraCharges = if (extra.additionalChargesEnabled) (additionalChargesText.toDoubleOrNull() ?: 0.0) else 0.0

    val computedSubtotal = if (isItemDoc && lineItems.isNotEmpty()) itemsSubtotal else directAmt
    val computedTax = if (isItemDoc && lineItems.isNotEmpty()) itemsTaxTotal else 0.0
    val computedTotal = (computedSubtotal - discount + computedTax + extraCharges).coerceAtLeast(0.0)
    val estimatedCost = lineItems.sumOf { (it.qty + it.freeQty) * it.purchaseCost }
    val estimatedProfit = (computedSubtotal - discount - estimatedCost)

    val linkableInvoices = remember(selectedParty, txType, state.transactions) {
        if ((txType == TransactionType.PAYMENT_IN || txType == TransactionType.PAYMENT_OUT) && selectedParty != null) {
            state.transactions.filter {
                it.partyId == selectedParty?.id && it.balanceAmount > 0.01 &&
                    (it.resolvedType() == TransactionType.SALE || it.resolvedType() == TransactionType.PURCHASE)
            }
        } else emptyList()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = txType.displayLabel(state.lang),
                style = MaterialTheme.typography.headlineSmall
            )

            // Quick switch between all Vyapar transaction types
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    TransactionType.SALE,
                    TransactionType.PURCHASE,
                    TransactionType.PAYMENT_IN,
                    TransactionType.PAYMENT_OUT,
                    TransactionType.EXPENSE,
                    TransactionType.OTHER_INCOME,
                    TransactionType.SALE_ORDER,
                    TransactionType.PURCHASE_ORDER,
                    TransactionType.ESTIMATE,
                    TransactionType.DELIVERY_CHALLAN,
                    TransactionType.SALE_RETURN,
                    TransactionType.PURCHASE_RETURN,
                    TransactionType.CASH_ADJUST,
                    TransactionType.BANK_ADJUST
                ).forEach { type ->
                    FilterChip(
                        selected = txType == type,
                        onClick = {
                            txType = type
                            invoiceNumber = state.nextInvoiceNumber(type)
                            if (type == TransactionType.BANK_ADJUST) paymentAccount = PaymentAccount.BANK
                            if (type == TransactionType.CASH_ADJUST) paymentAccount = PaymentAccount.CASH
                            if (selectedParty == null) {
                                customPartyName = when (type) {
                                    TransactionType.EXPENSE -> "Shop Expense"
                                    TransactionType.OTHER_INCOME -> "Other Income"
                                    TransactionType.CASH_ADJUST -> "Cash Adjustment"
                                    TransactionType.BANK_ADJUST -> "Bank Adjustment"
                                    else -> "Cash Party"
                                }
                            }
                        },
                        label = { Text(type.displayShort(state.lang)) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = invoiceNumber,
                    onValueChange = { invoiceNumber = it.take(32) },
                    label = { Text("Bill / Ref #") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = VyaparFormatters.formatReadableDate(VyaparFormatters.todayDateKey(), state.settings.dateFormat),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Date") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            if (txType != TransactionType.EXPENSE && txType != TransactionType.OTHER_INCOME &&
                txType != TransactionType.CASH_ADJUST && txType != TransactionType.BANK_ADJUST
            ) {
                Text("Select Party", style = MaterialTheme.typography.labelLarge)
                if (state.parties.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedParty == null,
                            onClick = { selectedParty = null; customPartyName = "Cash Party"; linkedTx = null },
                            label = { Text("Cash / Walk-in") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                        state.parties.forEach { party ->
                            FilterChip(
                                selected = selectedParty?.id == party.id,
                                onClick = { selectedParty = party; customPartyName = party.name; linkedTx = null },
                                label = { Text(party.name) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = customPartyName,
                    onValueChange = {
                        customPartyName = it.take(80)
                        if (selectedParty != null && selectedParty?.name != it) selectedParty = null
                    },
                    label = { Text("Party / Billing Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("tx_party_input")
                )
            } else {
                OutlinedTextField(
                    value = customPartyName,
                    onValueChange = { customPartyName = it.take(80) },
                    label = {
                        Text(
                            when (txType) {
                                TransactionType.EXPENSE -> "Expense Category (e.g. Chai, Rent, Petrol)"
                                TransactionType.OTHER_INCOME -> "Income Source (e.g. Scrap, Rent, Commission)"
                                else -> "Adjustment Title"
                            }
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Link Payment to Invoice
            if (extra.linkPaymentsEnabled && linkableInvoices.isNotEmpty()) {
                Text("Link Payment to Unpaid Invoice", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    linkableInvoices.forEach { inv ->
                        FilterChip(
                            selected = linkedTx?.id == inv.id,
                            onClick = {
                                linkedTx = if (linkedTx?.id == inv.id) null else inv
                                if (linkedTx != null) {
                                    directAmountText = VyaparFormatters.formatQty(inv.balanceAmount, dec).replace(",", "")
                                }
                            },
                            label = { Text("#${inv.invoiceNumber} (${VyaparFormatters.formatAmount(inv.balanceAmount, sym, dec)})") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            if (isItemDoc) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Items", style = MaterialTheme.typography.labelLarge)
                    if (taxEnabled) {
                        FilterChip(
                            selected = taxInclusive,
                            onClick = { taxInclusive = !taxInclusive },
                            label = { Text(if (taxInclusive) "Tax Inclusive" else "Tax Exclusive") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                if (extra.barcodeScanEnabled && state.items.isNotEmpty()) {
                    OutlinedTextField(
                        value = barcodeFilter,
                        onValueChange = { barcodeFilter = it },
                        label = { Text("Search / Barcode Quick Add") },
                        trailingIcon = {
                            IconButton(onClick = { showBarcodeScanner = true }) {
                                Icon(Icons.Rounded.QrCodeScanner, contentDescription = "Scan product barcode")
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                val catalogFiltered = remember(state.items, barcodeFilter) {
                    if (barcodeFilter.isBlank()) state.items
                    else state.items.filter {
                        it.name.contains(barcodeFilter, ignoreCase = true) ||
                            it.barcode.contains(barcodeFilter, ignoreCase = true)
                    }
                }

                if (catalogFiltered.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        catalogFiltered.forEach { catalogItem ->
                            val rate = if (txType == TransactionType.PURCHASE || txType == TransactionType.PURCHASE_ORDER || txType == TransactionType.PURCHASE_RETURN) {
                                catalogItem.purchasePrice
                            } else if (extra.partyWiseRateEnabled && selectedParty != null) {
                                catalogItem.rateForParty(selectedParty!!.name)
                            } else {
                                catalogItem.salePrice
                            }
                            Surface(
                                onClick = {
                                    val tax = if (taxEnabled) catalogItem.taxPercent else 0.0
                                    val lineTot = if (taxInclusive) rate else rate * (1.0 + tax / 100.0)
                                    lineItems.add(
                                        VyaparLineItem(
                                            itemId = catalogItem.id,
                                            itemName = catalogItem.name,
                                            unit = catalogItem.unit,
                                            qty = 1.0,
                                            freeQty = 0.0,
                                            rate = rate,
                                            purchaseCost = catalogItem.purchasePrice,
                                            discountPercent = 0.0,
                                            taxPercent = tax,
                                            lineTotal = lineTot
                                        )
                                    )
                                    errorMsg = null
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${catalogItem.name} (${VyaparFormatters.formatAmount(rate, sym, dec)})",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }

                lineItems.forEachIndexed { index, item ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.itemName, style = MaterialTheme.typography.titleSmall)
                                val freeStr = if (item.freeQty > 0) " +${VyaparFormatters.formatQty(item.freeQty)} free" else ""
                                Text(
                                    text = "${VyaparFormatters.formatQty(item.qty)}$freeStr ${item.unit} x ${VyaparFormatters.formatAmount(item.rate, sym, dec)}" +
                                        if (item.taxPercent > 0) " (+${VyaparFormatters.formatQty(item.taxPercent)}% tax)" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(
                                    onClick = {
                                        val nextQty = (item.qty - 1.0).coerceAtLeast(1.0)
                                        val tax = if (taxEnabled && !taxInclusive) item.taxPercent else 0.0
                                        lineItems[index] = item.copy(
                                            qty = nextQty,
                                            lineTotal = nextQty * item.rate * (1.0 + tax / 100.0)
                                        )
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) { Text("-") }
                                Spacer(modifier = Modifier.width(4.dp))
                                OutlinedButton(
                                    onClick = {
                                        val nextQty = item.qty + 1.0
                                        val tax = if (taxEnabled && !taxInclusive) item.taxPercent else 0.0
                                        lineItems[index] = item.copy(
                                            qty = nextQty,
                                            lineTotal = nextQty * item.rate * (1.0 + tax / 100.0)
                                        )
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) { Text("+") }
                                IconButton(onClick = { lineItems.removeAt(index) }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove item", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                if (showAddLineForm) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = lineName,
                                onValueChange = { lineName = it.take(80) },
                                label = { Text("Custom Item Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = lineQty,
                                    onValueChange = { lineQty = it.filter { c -> c.isDigit() || c == '.' } },
                                    label = { Text("Qty") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                if (extra.freeItemQtyEnabled) {
                                    OutlinedTextField(
                                        value = lineFreeQty,
                                        onValueChange = { lineFreeQty = it.filter { c -> c.isDigit() || c == '.' } },
                                        label = { Text("Free") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                OutlinedTextField(
                                    value = lineRate,
                                    onValueChange = { lineRate = it.filter { c -> c.isDigit() || c == '.' } },
                                    label = { Text("Rate ($sym)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                if (taxEnabled) {
                                    OutlinedTextField(
                                        value = lineTax,
                                        onValueChange = { lineTax = it.filter { c -> c.isDigit() || c == '.' } },
                                        label = { Text("Tax%") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.weight(0.8f)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { showAddLineForm = false },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) { Text("Cancel") }
                                Button(
                                    onClick = {
                                        val q = lineQty.toDoubleOrNull() ?: 1.0
                                        val fq = lineFreeQty.toDoubleOrNull() ?: 0.0
                                        val r = lineRate.toDoubleOrNull() ?: 0.0
                                        val t = if (taxEnabled) (lineTax.toDoubleOrNull() ?: 0.0) else 0.0
                                        if (lineName.isNotBlank() && r > 0.0) {
                                            val tot = if (taxInclusive) q * r else q * r * (1.0 + t / 100.0)
                                            lineItems.add(
                                                VyaparLineItem(
                                                    itemId = "",
                                                    itemName = lineName.trim(),
                                                    unit = extra.defaultItemUnit.ifBlank { "Pcs" },
                                                    qty = q,
                                                    freeQty = fq,
                                                    rate = r,
                                                    taxPercent = t,
                                                    lineTotal = tot
                                                )
                                            )
                                            lineName = ""; lineQty = "1"; lineFreeQty = "0"; lineRate = ""
                                            lineTax = if (extra.defaultTaxRate > 0.0) VyaparFormatters.formatQty(extra.defaultTaxRate).replace(",", "") else "0"
                                            showAddLineForm = false; errorMsg = null
                                        }
                                    },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) { Text("Add Line") }
                            }
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = { showAddLineForm = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Custom Line Item")
                    }
                }
            }

            if (!isItemDoc || lineItems.isEmpty()) {
                OutlinedTextField(
                    value = directAmountText,
                    onValueChange = { directAmountText = it.filter { c -> c.isDigit() || c == '.' }; errorMsg = null },
                    label = { Text("Total Amount ($sym) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("tx_amount_input")
                )
            }

            if (isItemDoc) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (extra.txWiseDiscountEnabled) {
                        OutlinedTextField(
                            value = discountText,
                            onValueChange = { discountText = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Discount ($sym)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (extra.additionalChargesEnabled) {
                        OutlinedTextField(
                            value = additionalChargesText,
                            onValueChange = { additionalChargesText = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Extra Charges") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (txType != TransactionType.ESTIMATE && txType != TransactionType.DELIVERY_CHALLAN) {
                    OutlinedTextField(
                        value = paidAmountText,
                        onValueChange = { paidAmountText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text(if (txType == TransactionType.PURCHASE) "Paid ($sym)" else "Received ($sym)") },
                        placeholder = { Text(VyaparFormatters.formatQty(computedTotal, dec)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = paidAmountText == computedTotal.toString() || paidAmountText.isBlank(),
                            onClick = { paidAmountText = VyaparFormatters.formatQty(computedTotal, dec).replace(",", "") },
                            label = { Text("Full Paid") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                        FilterChip(
                            selected = paidAmountText == "0",
                            onClick = { paidAmountText = "0"; paymentMode = PaymentMode.CREDIT },
                            label = { Text("Unpaid / Credit") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            if (txType == TransactionType.DELIVERY_CHALLAN) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Print Amount on Challan", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = printAmountOnChallan, onCheckedChange = { printAmountOnChallan = it })
                }
            }

            // Payment Mode & Cash/Bank Account
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PaymentMode.entries.forEach { mode ->
                    FilterChip(
                        selected = paymentMode == mode,
                        onClick = {
                            paymentMode = mode
                            paymentAccount = if (mode == PaymentMode.ONLINE || mode == PaymentMode.CARD || mode == PaymentMode.CHEQUE) {
                                PaymentAccount.BANK
                            } else {
                                PaymentAccount.CASH
                            }
                        },
                        label = { Text(mode.displayLabel(state.lang)) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
                PaymentAccount.entries.forEach { acc ->
                    FilterChip(
                        selected = paymentAccount == acc,
                        onClick = { paymentAccount = acc },
                        label = { Text("${acc.label} A/c") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            if (extra.poDetailsEnabled && isItemDoc) {
                OutlinedTextField(
                    value = poNumber,
                    onValueChange = { poNumber = it.take(40) },
                    label = { Text("PO Number / Ref (Optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (extra.dueDatesEnabled && isItemDoc) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = { dueDate = it.take(16) },
                        label = { Text("Due Date (YYYY-MM-DD)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = paymentTerms,
                        onValueChange = { paymentTerms = it.take(40) },
                        label = { Text("Terms (e.g. Net 15)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (extra.transportDetailsEnabled && isItemDoc) {
                OutlinedTextField(
                    value = transportDetails,
                    onValueChange = { transportDetails = it.take(160) },
                    label = { Text("Transport / Vehicle / Bilty Details") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (extra.additionalFieldsEnabled) {
                OutlinedTextField(
                    value = additionalField,
                    onValueChange = { additionalField = it.take(120) },
                    label = { Text("Additional Field (Optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it.take(250) },
                label = { Text("Notes / Description") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Total + Profit Preview Box
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Grand Total", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            VyaparFormatters.formatAmount(computedTotal, sym, dec),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (extra.showProfitOnSale && txType == TransactionType.SALE && lineItems.isNotEmpty()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Estimated Profit", style = MaterialTheme.typography.bodySmall)
                            Text(
                                VyaparFormatters.formatAmount(estimatedProfit, sym, dec),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = ReceiveGreen
                            )
                        }
                    }
                    if (isItemDoc && txType != TransactionType.ESTIMATE && txType != TransactionType.DELIVERY_CHALLAN) {
                        val effectivePaid = if (paidAmountText.isBlank()) computedTotal else (paidAmountText.toDoubleOrNull() ?: 0.0).coerceAtMost(computedTotal)
                        val bal = (computedTotal - effectivePaid).coerceAtLeast(0.0)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Balance Due", style = MaterialTheme.typography.bodySmall)
                            Text(VyaparFormatters.formatAmount(bal, sym, dec), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            if (errorMsg != null) {
                Text(errorMsg.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    if (computedTotal <= 0.0 && txType != TransactionType.DELIVERY_CHALLAN) {
                        errorMsg = "Please add an item or enter an amount greater than 0"
                    } else {
                        val effectivePaid = if (isItemDoc && txType != TransactionType.ESTIMATE && txType != TransactionType.DELIVERY_CHALLAN) {
                            if (paidAmountText.isBlank()) computedTotal
                            else (paidAmountText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, computedTotal)
                        } else {
                            computedTotal
                        }
                        onSubmit(
                            txType,
                            invoiceNumber.ifBlank { state.nextInvoiceNumber(txType) },
                            selectedParty?.id ?: "",
                            customPartyName.ifBlank { "Cash Party" },
                            VyaparFormatters.todayDateKey(),
                            dueDate,
                            paymentTerms,
                            paymentMode,
                            paymentAccount,
                            poNumber,
                            transportDetails,
                            additionalField,
                            linkedTx?.id ?: "",
                            printAmountOnChallan,
                            computedSubtotal,
                            discount,
                            computedTax,
                            extraCharges,
                            computedTotal,
                            effectivePaid,
                            notes,
                            lineItems.toList()
                        )
                    }
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).testTag("save_tx_button")
            ) {
                Text(
                    text = if (isSaving) "Saving..." else "Save ${txType.displayShort(state.lang)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showBarcodeScanner) {
        BarcodeScannerDialog(
            title = "Scan Product Barcode",
            onDismiss = { showBarcodeScanner = false },
            onBarcodeScanned = { scanned ->
                val matched = state.items.firstOrNull {
                    it.barcode.equals(scanned, ignoreCase = true) ||
                        it.hsnCode.equals(scanned, ignoreCase = true)
                }
                if (matched != null) {
                    val existingIdx = lineItems.indexOfFirst { it.itemId == matched.id }
                    if (existingIdx >= 0) {
                        val cur = lineItems[existingIdx]
                        val nextQty = cur.qty + 1.0
                        val tax = if (taxEnabled && !taxInclusive) cur.taxPercent else 0.0
                        lineItems[existingIdx] = cur.copy(
                            qty = nextQty,
                            lineTotal = nextQty * cur.rate * (1.0 + tax / 100.0)
                        )
                    } else {
                        val rate = if (txType == TransactionType.PURCHASE || txType == TransactionType.PURCHASE_ORDER || txType == TransactionType.PURCHASE_RETURN) {
                            matched.purchasePrice
                        } else if (extra.partyWiseRateEnabled && selectedParty != null) {
                            matched.rateForParty(selectedParty!!.name)
                        } else {
                            matched.salePrice
                        }
                        val tax = if (taxEnabled) matched.taxPercent else 0.0
                        val lineTot = if (taxInclusive) rate else rate * (1.0 + tax / 100.0)
                        lineItems.add(
                            VyaparLineItem(
                                itemId = matched.id,
                                itemName = matched.name,
                                unit = matched.unit,
                                qty = 1.0,
                                freeQty = 0.0,
                                rate = rate,
                                purchaseCost = matched.purchasePrice,
                                discountPercent = 0.0,
                                taxPercent = tax,
                                lineTotal = lineTot
                            )
                        )
                    }
                    errorMsg = null
                } else {
                    barcodeFilter = scanned
                }
                showBarcodeScanner = false
            }
        )
    }
}
