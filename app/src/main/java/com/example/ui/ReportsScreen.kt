package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.PartyType
import com.example.data.PaymentAccount
import com.example.data.PaymentMode
import com.example.data.TransactionType
import com.example.data.VyaparFormatters
import com.example.data.VyaparItem
import com.example.data.VyaparParty
import com.example.data.VyaparTransaction
import com.example.ui.theme.PayRed
import com.example.ui.theme.ReceiveGreen

/**
 * Report IDs matching the exact 8 sections & 34 reports from the user screenshots
 */
enum class VyaparReportId(val title: String, val section: String) {
    // Section 1: Transaction
    SALE_REPORT("Sale Report", "Transaction"),
    PURCHASE_REPORT("Purchase Report", "Transaction"),
    DAY_BOOK("Day Book", "Transaction"),
    ALL_TRANSACTIONS("All Transactions", "Transaction"),
    BILL_WISE_PROFIT("Bill Wise Profit", "Transaction"),
    PROFIT_LOSS("Profit & Loss", "Transaction"),
    CASHFLOW("Cashflow", "Transaction"),
    BALANCE_SHEET("Balance Sheet", "Transaction"),

    // Section 2: Party reports
    PARTY_STATEMENT("Party Statement", "Party reports"),
    PARTY_WISE_PROFIT_LOSS("Party Wise Profit & Loss", "Party reports"),
    ALL_PARTIES_REPORT("All Parties Report", "Party reports"),
    PARTY_REPORT_BY_ITEMS("Party Report by Items", "Party reports"),
    SALE_PURCHASE_BY_PARTY("Sale/Purchase by Party", "Party reports"),

    // Section 3: Item/Stock reports
    STOCK_SUMMARY_REPORT("Stock Summary Report", "Item/Stock reports"),
    ITEM_REPORT_BY_PARTY("Item Report by Party", "Item/Stock reports"),
    ITEM_WISE_PROFIT_LOSS("Item Wise Profit & Loss", "Item/Stock reports"),
    LOW_STOCK_SUMMARY_REPORT("Low Stock Summary Report", "Item/Stock reports"),
    ITEM_DETAIL_REPORT("Item Detail Report", "Item/Stock reports"),
    STOCK_DETAIL_REPORT("Stock Detail Report", "Item/Stock reports"),
    SALE_PURCHASE_BY_ITEM_CATEGORY("Sale/Purchase By Item Category", "Item/Stock reports"),
    STOCK_SUMMARY_BY_ITEM_CATEGORY("Stock summary By Item Category", "Item/Stock reports"),
    ITEM_BATCH_REPORT("Item Batch Report", "Item/Stock reports"),
    ITEM_SERIAL_REPORT("Item Serial Report", "Item/Stock reports"),
    ITEM_WISE_DISCOUNT("Item Wise Discount", "Item/Stock reports"),

    // Section 4: Business status
    BANK_STATEMENT("Bank Statement", "Business status"),
    DISCOUNT_REPORT("Discount Report", "Business status"),

    // Section 5: Taxes
    TAX_REPORT("Tax Report", "Taxes"),
    TAX_RATE_REPORT("Tax Rate Report", "Taxes"),

    // Section 6: Expense reports
    EXPENSE_TRANSACTION_REPORT("Expense Transaction Report", "Expense reports"),
    EXPENSE_CATEGORY_REPORT("Expense Category Report", "Expense reports"),
    EXPENSE_ITEM_REPORT("Expense Item Report", "Expense reports"),

    // Section 7: Sale/Purchase Order reports
    SALE_PURCHASE_ORDER_TX_REPORT("Sale/Purchase Order Transaction Report", "Sale/Purchase Order reports"),
    SALE_PURCHASE_ORDER_ITEM_REPORT("Sale/Purchase Order Item Report", "Sale/Purchase Order reports"),

    // Section 8: Loan Reports
    LOAN_STATEMENT("Loan Statement", "Loan Reports")
}

data class ReportSection(
    val title: String,
    val reports: List<VyaparReportId>
)

@Composable
fun ReportsScreen(
    state: VyaparUiState.Success,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }
    var selectedReport by remember { mutableStateOf<VyaparReportId?>(null) }

    // Intercept back button: close report details if open, else navigate back to Home
    BackHandler {
        if (selectedReport != null) {
            selectedReport = null
        } else if (isSearchActive) {
            isSearchActive = false
            searchQuery = ""
        } else {
            onBack()
        }
    }

    // Exact sections in order matching the screenshots
    val sections = remember {
        listOf(
            ReportSection(
                title = "Transaction",
                reports = listOf(
                    VyaparReportId.SALE_REPORT,
                    VyaparReportId.PURCHASE_REPORT,
                    VyaparReportId.DAY_BOOK,
                    VyaparReportId.ALL_TRANSACTIONS,
                    VyaparReportId.BILL_WISE_PROFIT,
                    VyaparReportId.PROFIT_LOSS,
                    VyaparReportId.CASHFLOW,
                    VyaparReportId.BALANCE_SHEET
                )
            ),
            ReportSection(
                title = "Party reports",
                reports = listOf(
                    VyaparReportId.PARTY_STATEMENT,
                    VyaparReportId.PARTY_WISE_PROFIT_LOSS,
                    VyaparReportId.ALL_PARTIES_REPORT,
                    VyaparReportId.PARTY_REPORT_BY_ITEMS,
                    VyaparReportId.SALE_PURCHASE_BY_PARTY
                )
            ),
            ReportSection(
                title = "Item/Stock reports",
                reports = listOf(
                    VyaparReportId.STOCK_SUMMARY_REPORT,
                    VyaparReportId.ITEM_REPORT_BY_PARTY,
                    VyaparReportId.ITEM_WISE_PROFIT_LOSS,
                    VyaparReportId.LOW_STOCK_SUMMARY_REPORT,
                    VyaparReportId.ITEM_DETAIL_REPORT,
                    VyaparReportId.STOCK_DETAIL_REPORT,
                    VyaparReportId.SALE_PURCHASE_BY_ITEM_CATEGORY,
                    VyaparReportId.STOCK_SUMMARY_BY_ITEM_CATEGORY,
                    VyaparReportId.ITEM_BATCH_REPORT,
                    VyaparReportId.ITEM_SERIAL_REPORT,
                    VyaparReportId.ITEM_WISE_DISCOUNT
                )
            ),
            ReportSection(
                title = "Business status",
                reports = listOf(
                    VyaparReportId.BANK_STATEMENT,
                    VyaparReportId.DISCOUNT_REPORT
                )
            ),
            ReportSection(
                title = "Taxes",
                reports = listOf(
                    VyaparReportId.TAX_REPORT,
                    VyaparReportId.TAX_RATE_REPORT
                )
            ),
            ReportSection(
                title = "Expense reports",
                reports = listOf(
                    VyaparReportId.EXPENSE_TRANSACTION_REPORT,
                    VyaparReportId.EXPENSE_CATEGORY_REPORT,
                    VyaparReportId.EXPENSE_ITEM_REPORT
                )
            ),
            ReportSection(
                title = "Sale/Purchase Order reports",
                reports = listOf(
                    VyaparReportId.SALE_PURCHASE_ORDER_TX_REPORT,
                    VyaparReportId.SALE_PURCHASE_ORDER_ITEM_REPORT
                )
            ),
            ReportSection(
                title = "Loan Reports",
                reports = listOf(
                    VyaparReportId.LOAN_STATEMENT
                )
            )
        )
    }

    // Filtered sections based on search query
    val filteredSections = remember(searchQuery, sections) {
        val query = searchQuery.trim().lowercase()
        if (query.isBlank()) {
            sections
        } else {
            sections.mapNotNull { sec ->
                val matchingReports = sec.reports.filter {
                    it.title.lowercase().contains(query) || sec.title.lowercase().contains(query)
                }
                if (matchingReports.isNotEmpty()) {
                    sec.copy(reports = matchingReports)
                } else null
            }
        }
    }

    // Themed Header Background: uses current app theme color with a light soft tint (matching screenshots)
    val headerBackground = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.40f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // TOP APP BAR (matching screenshots with Theme Color integration)
        Surface(
            color = headerBackground,
            shadowElevation = 0.5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                if (isSearchActive) {
                    // Search Bar Mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                isSearchActive = false
                                searchQuery = ""
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("reports_search_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search reports...", fontSize = 16.sp) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reports_search_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            ),
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { searchQuery = "" },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear",
                                            tint = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        )
                    }
                } else {
                    // Normal Top Bar matching Screenshot 1
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("reports_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Text(
                            text = "Reports",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp)
                        )

                        IconButton(
                            onClick = { isSearchActive = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("reports_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search Reports",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // REPORTS LIST (matching Screenshots exactly: clean white surface, bold headers, bold rows)
        if (filteredSections.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No reports found for \"$searchQuery\"",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("reports_list"),
                contentPadding = PaddingValues(top = 10.dp, bottom = 48.dp)
            ) {
                filteredSections.forEach { section ->
                    // Section Header (e.g. "Transaction", "Party reports", "Item/Stock reports")
                    item(key = "section_${section.title}") {
                        Text(
                            text = section.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 14.dp)
                        )
                    }

                    // Section Items (clean text rows, ample touch target, ripple effect)
                    items(section.reports, key = { it.name }) { report ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { selectedReport = report }
                                .padding(horizontal = 24.dp, vertical = 13.dp)
                                .testTag("report_item_${report.name.lowercase()}"),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = report.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.95f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    // DETAILED REPORT VIEWER DIALOG
    if (selectedReport != null) {
        ReportDetailViewerDialog(
            reportId = selectedReport!!,
            state = state,
            onDismiss = { selectedReport = null }
        )
    }
}

/**
 * Interactive, full-featured Report Detail Dialog
 */
@Composable
private fun ReportDetailViewerDialog(
    reportId: VyaparReportId,
    state: VyaparUiState.Success,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces
    val todayKey = remember { VyaparFormatters.todayDateKey() }

    val salesList = remember(state.transactions) {
        state.transactions.filter { it.resolvedType() == TransactionType.SALE }
    }
    val purchasesList = remember(state.transactions) {
        state.transactions.filter { it.resolvedType() == TransactionType.PURCHASE }
    }
    val expensesList = remember(state.transactions) {
        state.transactions.filter { it.resolvedType() == TransactionType.EXPENSE }
    }
    val saleTax = remember(salesList) { salesList.sumOf { it.taxAmount } }
    val purTax = remember(purchasesList) { purchasesList.sumOf { it.taxAmount } }
    val netTaxPayable = saleTax - purTax

    val totalAssets = state.cashInHand.coerceAtLeast(0.0) +
        state.bankBalance.coerceAtLeast(0.0) +
        state.totalToReceive +
        state.totalStockValue +
        state.totalFixedAssetValue
    val bankOverdraft = (-state.bankBalance).coerceAtLeast(0.0) + (-state.cashInHand).coerceAtLeast(0.0)
    val totalLiabilities = state.totalToPay + netTaxPayable.coerceAtLeast(0.0) + bankOverdraft
    val ownersEquity = totalAssets - totalLiabilities

    // Formatted WhatsApp share text
    val shareContent = remember(reportId, state) {
        buildString {
            appendLine("*${state.effectiveBusinessName} — ${reportId.title}*")
            appendLine("Date: ${VyaparFormatters.formatReadableDate(todayKey, state.settings.dateFormat)}")
            appendLine("--------------------------------")
            when (reportId) {
                VyaparReportId.SALE_REPORT -> {
                    appendLine("Total Invoices: ${salesList.size}")
                    appendLine("Total Sale: ${VyaparFormatters.formatAmount(state.totalSaleAll, sym, dec)}")
                    appendLine("Received: ${VyaparFormatters.formatAmount(salesList.sumOf { it.paidAmount }, sym, dec)}")
                    appendLine("Receivable: ${VyaparFormatters.formatAmount(salesList.sumOf { it.balanceAmount }, sym, dec)}")
                }
                VyaparReportId.PURCHASE_REPORT -> {
                    appendLine("Total Bills: ${purchasesList.size}")
                    appendLine("Total Purchase: ${VyaparFormatters.formatAmount(state.totalPurchaseAll, sym, dec)}")
                    appendLine("Paid: ${VyaparFormatters.formatAmount(purchasesList.sumOf { it.paidAmount }, sym, dec)}")
                    appendLine("Payable: ${VyaparFormatters.formatAmount(purchasesList.sumOf { it.balanceAmount }, sym, dec)}")
                }
                VyaparReportId.PROFIT_LOSS -> {
                    appendLine("Total Sale: ${VyaparFormatters.formatAmount(state.totalSaleAll, sym, dec)}")
                    appendLine("Other Income: ${VyaparFormatters.formatAmount(state.totalOtherIncomeAll, sym, dec)}")
                    appendLine("Total Purchase: ${VyaparFormatters.formatAmount(state.totalPurchaseAll, sym, dec)}")
                    appendLine("Total Expenses: ${VyaparFormatters.formatAmount(state.totalExpenseAll, sym, dec)}")
                    appendLine("Net Profit/Loss: ${VyaparFormatters.formatAmount(state.netProfitAll, sym, dec)}")
                }
                VyaparReportId.DAY_BOOK -> {
                    val todayTxs = state.transactions.filter { it.dateKey == todayKey }
                    appendLine("Today's Entries: ${todayTxs.size}")
                    todayTxs.forEach {
                        appendLine("• ${it.resolvedType().shortLabel} #${it.invoiceNumber} (${it.partyName}): ${VyaparFormatters.formatAmount(it.totalAmount, sym, dec)}")
                    }
                }
                VyaparReportId.STOCK_SUMMARY_REPORT -> {
                    appendLine("Total Items: ${state.items.size}")
                    appendLine("Stock Value: ${VyaparFormatters.formatAmount(state.totalStockValue, sym, dec)}")
                    state.items.forEach {
                        appendLine("• ${it.name}: ${VyaparFormatters.formatQty(it.stockQty)} ${it.unit} (${VyaparFormatters.formatAmount(it.stockValue(), sym, dec)})")
                    }
                }
                VyaparReportId.BALANCE_SHEET -> {
                    appendLine("Total Assets: ${VyaparFormatters.formatAmount(totalAssets, sym, dec)}")
                    appendLine("Total Liabilities: ${VyaparFormatters.formatAmount(totalLiabilities, sym, dec)}")
                    appendLine("Owner's Equity: ${VyaparFormatters.formatAmount(ownersEquity, sym, dec)}")
                }
                else -> {
                    appendLine("Summary: Generated from RJ Mera Vyapar")
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top App Bar with theme color
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.40f),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("report_detail_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Text(
                            text = reportId.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        IconButton(
                            onClick = {
                                shareOnWhatsApp(
                                    context = context,
                                    subject = "${state.effectiveBusinessName} - ${reportId.title}",
                                    body = shareContent
                                )
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("report_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Report Body
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (reportId) {
                        VyaparReportId.SALE_REPORT -> {
                            item {
                                KpiRow(
                                    title1 = "Total Sale",
                                    val1 = VyaparFormatters.formatAmount(state.totalSaleAll, sym, dec),
                                    color1 = ReceiveGreen,
                                    title2 = "Total Invoices",
                                    val2 = "${salesList.size}"
                                )
                            }
                            item {
                                KpiRow(
                                    title1 = "Received",
                                    val1 = VyaparFormatters.formatAmount(salesList.sumOf { it.paidAmount }, sym, dec),
                                    color1 = ReceiveGreen,
                                    title2 = "Receivable",
                                    val2 = VyaparFormatters.formatAmount(salesList.sumOf { it.balanceAmount }, sym, dec),
                                    color2 = PayRed
                                )
                            }
                            item {
                                SectionTitle("Sale Invoices (${salesList.size})")
                            }
                            items(salesList) { tx ->
                                TransactionReportCard(tx, sym, dec, state.settings.dateFormat)
                            }
                        }

                        VyaparReportId.PURCHASE_REPORT -> {
                            item {
                                KpiRow(
                                    title1 = "Total Purchase",
                                    val1 = VyaparFormatters.formatAmount(state.totalPurchaseAll, sym, dec),
                                    color1 = PayRed,
                                    title2 = "Total Bills",
                                    val2 = "${purchasesList.size}"
                                )
                            }
                            item {
                                KpiRow(
                                    title1 = "Paid",
                                    val1 = VyaparFormatters.formatAmount(purchasesList.sumOf { it.paidAmount }, sym, dec),
                                    title2 = "Payable",
                                    val2 = VyaparFormatters.formatAmount(purchasesList.sumOf { it.balanceAmount }, sym, dec),
                                    color2 = PayRed
                                )
                            }
                            item {
                                SectionTitle("Purchase Bills (${purchasesList.size})")
                            }
                            items(purchasesList) { tx ->
                                TransactionReportCard(tx, sym, dec, state.settings.dateFormat)
                            }
                        }

                        VyaparReportId.DAY_BOOK -> {
                            val todayTxs = state.transactions.filter { it.dateKey == todayKey }
                            item {
                                KpiRow(
                                    title1 = "Date",
                                    val1 = VyaparFormatters.formatReadableDate(todayKey, state.settings.dateFormat),
                                    title2 = "Total Entries",
                                    val2 = "${todayTxs.size}"
                                )
                            }
                            item {
                                SectionTitle("Today's Transactions")
                            }
                            if (todayTxs.isEmpty()) {
                                item { EmptyReportCard("No transactions recorded today yet.") }
                            } else {
                                items(todayTxs) { tx ->
                                    TransactionReportCard(tx, sym, dec, state.settings.dateFormat)
                                }
                            }
                        }

                        VyaparReportId.ALL_TRANSACTIONS -> {
                            item {
                                SectionTitle("All Transactions (${state.transactions.size})")
                            }
                            items(state.transactions) { tx ->
                                TransactionReportCard(tx, sym, dec, state.settings.dateFormat)
                            }
                        }

                        VyaparReportId.BILL_WISE_PROFIT -> {
                            item {
                                val totalProfit = salesList.sumOf { it.estimatedProfit() }
                                KpiRow(
                                    title1 = "Total Sales",
                                    val1 = VyaparFormatters.formatAmount(state.totalSaleAll, sym, dec),
                                    title2 = "Total Profit",
                                    val2 = VyaparFormatters.formatAmount(totalProfit, sym, dec),
                                    color2 = if (totalProfit >= 0) ReceiveGreen else PayRed
                                )
                            }
                            item { SectionTitle("Sale Bill Wise Profits") }
                            items(salesList) { tx ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("#${tx.invoiceNumber} • ${tx.partyName}", fontWeight = FontWeight.Bold)
                                            Text(VyaparFormatters.formatReadableDate(tx.dateKey, state.settings.dateFormat), style = MaterialTheme.typography.bodySmall)
                                        }
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Sale: ${VyaparFormatters.formatAmount(tx.totalAmount, sym, dec)}")
                                            val profit = tx.estimatedProfit()
                                            Text(
                                                "Profit: ${VyaparFormatters.formatAmount(profit, sym, dec)}",
                                                fontWeight = FontWeight.Bold,
                                                color = if (profit >= 0) ReceiveGreen else PayRed
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        VyaparReportId.PROFIT_LOSS -> {
                            item {
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        ReportDataLine("Total Sale (+)", VyaparFormatters.formatAmount(state.totalSaleAll, sym, dec), ReceiveGreen)
                                        ReportDataLine("Other Income (+)", VyaparFormatters.formatAmount(state.totalOtherIncomeAll, sym, dec), ReceiveGreen)
                                        ReportDataLine("Total Purchase (-)", VyaparFormatters.formatAmount(state.totalPurchaseAll, sym, dec), PayRed)
                                        ReportDataLine("Total Expenses (-)", VyaparFormatters.formatAmount(state.totalExpenseAll, sym, dec), PayRed)
                                        HorizontalDivider()
                                        ReportDataLine(
                                            "Net Profit / Loss",
                                            VyaparFormatters.formatAmount(state.netProfitAll, sym, dec),
                                            if (state.netProfitAll >= 0) ReceiveGreen else PayRed,
                                            bold = true
                                        )
                                    }
                                }
                            }
                        }

                        VyaparReportId.CASHFLOW -> {
                            item {
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        ReportDataLine("Cash in Hand", VyaparFormatters.formatAmount(state.cashInHand, sym, dec), ReceiveGreen, bold = true)
                                        ReportDataLine("Bank Accounts Balance", VyaparFormatters.formatAmount(state.bankBalance, sym, dec), ReceiveGreen, bold = true)
                                        HorizontalDivider()
                                        ReportDataLine("Total Liquid Cash & Bank", VyaparFormatters.formatAmount(state.cashInHand + state.bankBalance, sym, dec), MaterialTheme.colorScheme.primary, bold = true)
                                    }
                                }
                            }
                        }

                        VyaparReportId.BALANCE_SHEET -> {
                            item {
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Assets", fontWeight = FontWeight.Bold, color = ReceiveGreen)
                                        ReportDataLine("Cash in Hand", VyaparFormatters.formatAmount(state.cashInHand.coerceAtLeast(0.0), sym, dec))
                                        ReportDataLine("Bank Balance", VyaparFormatters.formatAmount(state.bankBalance.coerceAtLeast(0.0), sym, dec))
                                        ReportDataLine("Receivable (Parties)", VyaparFormatters.formatAmount(state.totalToReceive, sym, dec))
                                        ReportDataLine("Closing Stock Value", VyaparFormatters.formatAmount(state.totalStockValue, sym, dec))
                                        ReportDataLine("Fixed Assets", VyaparFormatters.formatAmount(state.totalFixedAssetValue, sym, dec))
                                        ReportDataLine("Total Assets", VyaparFormatters.formatAmount(totalAssets, sym, dec), ReceiveGreen, bold = true)
                                        HorizontalDivider()
                                        Text("Liabilities & Owner's Equity", fontWeight = FontWeight.Bold, color = PayRed)
                                        ReportDataLine("Payable (Suppliers)", VyaparFormatters.formatAmount(state.totalToPay, sym, dec), PayRed)
                                        ReportDataLine("Net Tax Payable", VyaparFormatters.formatAmount(netTaxPayable.coerceAtLeast(0.0), sym, dec), PayRed)
                                        ReportDataLine("Owner's Equity", VyaparFormatters.formatAmount(ownersEquity, sym, dec), bold = true)
                                        HorizontalDivider()
                                        ReportDataLine("Total Liabilities & Equity", VyaparFormatters.formatAmount(totalLiabilities + ownersEquity, sym, dec), MaterialTheme.colorScheme.primary, bold = true)
                                    }
                                }
                            }
                        }

                        VyaparReportId.PARTY_STATEMENT, VyaparReportId.ALL_PARTIES_REPORT -> {
                            item {
                                KpiRow(
                                    title1 = "To Receive",
                                    val1 = VyaparFormatters.formatAmount(state.totalToReceive, sym, dec),
                                    color1 = ReceiveGreen,
                                    title2 = "To Pay",
                                    val2 = VyaparFormatters.formatAmount(state.totalToPay, sym, dec),
                                    color2 = PayRed
                                )
                            }
                            item { SectionTitle("Parties (${state.parties.size})") }
                            items(state.parties) { party ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(party.name, fontWeight = FontWeight.Bold)
                                            if (party.phone.isNotBlank()) {
                                                Text(party.phone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                            }
                                        }
                                        Text(
                                            text = VyaparFormatters.formatAmount(party.balance, sym, dec),
                                            fontWeight = FontWeight.Bold,
                                            color = if (party.balance >= 0) ReceiveGreen else PayRed
                                        )
                                    }
                                }
                            }
                        }

                        VyaparReportId.STOCK_SUMMARY_REPORT, VyaparReportId.ITEM_DETAIL_REPORT, VyaparReportId.STOCK_DETAIL_REPORT -> {
                            item {
                                KpiRow(
                                    title1 = "Catalog Items",
                                    val1 = "${state.items.size}",
                                    title2 = "Total Stock Value",
                                    val2 = VyaparFormatters.formatAmount(state.totalStockValue, sym, dec),
                                    color2 = MaterialTheme.colorScheme.primary
                                )
                            }
                            item { SectionTitle("Stock Items (${state.items.size})") }
                            items(state.items) { item ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.name, fontWeight = FontWeight.Bold)
                                            Text(
                                                "Rate: ${VyaparFormatters.formatAmount(item.salePrice, sym, dec)} • Cost: ${VyaparFormatters.formatAmount(item.purchasePrice, sym, dec)}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                "${VyaparFormatters.formatQty(item.stockQty)} ${item.unit}",
                                                fontWeight = FontWeight.Bold,
                                                color = if (item.stockQty <= item.minStockAlert) PayRed else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                VyaparFormatters.formatAmount(item.stockValue(), sym, dec),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        VyaparReportId.LOW_STOCK_SUMMARY_REPORT -> {
                            item {
                                KpiRow(
                                    title1 = "Low Stock Alert",
                                    val1 = "${state.lowStockItems.size} items",
                                    color1 = PayRed,
                                    title2 = "Catalog Total",
                                    val2 = "${state.items.size}"
                                )
                            }
                            if (state.lowStockItems.isEmpty()) {
                                item { EmptyReportCard("No low stock items. All stock levels are sufficient!") }
                            } else {
                                items(state.lowStockItems) { item ->
                                    Card(
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, PayRed.copy(alpha = 0.4f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(item.name, fontWeight = FontWeight.Bold)
                                                Text("Min Alert: ${VyaparFormatters.formatQty(item.minStockAlert)} ${item.unit}", style = MaterialTheme.typography.bodySmall)
                                            }
                                            Text(
                                                "${VyaparFormatters.formatQty(item.stockQty)} ${item.unit}",
                                                fontWeight = FontWeight.Bold,
                                                color = PayRed
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        VyaparReportId.TAX_REPORT, VyaparReportId.TAX_RATE_REPORT -> {
                            item {
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        if (state.settings.gstin.isNotBlank()) {
                                            ReportDataLine("GST / Tax ID", state.settings.gstin)
                                        }
                                        ReportDataLine("Output Tax (On Sales)", VyaparFormatters.formatAmount(saleTax, sym, dec), ReceiveGreen)
                                        ReportDataLine("Input Tax (Purchases)", VyaparFormatters.formatAmount(purTax, sym, dec), PayRed)
                                        HorizontalDivider()
                                        ReportDataLine(
                                            "Net Tax Liability",
                                            VyaparFormatters.formatAmount(netTaxPayable, sym, dec),
                                            MaterialTheme.colorScheme.primary,
                                            bold = true
                                        )
                                    }
                                }
                            }
                        }

                        VyaparReportId.EXPENSE_TRANSACTION_REPORT, VyaparReportId.EXPENSE_CATEGORY_REPORT, VyaparReportId.EXPENSE_ITEM_REPORT -> {
                            item {
                                KpiRow(
                                    title1 = "Total Expenses",
                                    val1 = VyaparFormatters.formatAmount(state.totalExpenseAll, sym, dec),
                                    color1 = PayRed,
                                    title2 = "Vouchers",
                                    val2 = "${expensesList.size}"
                                )
                            }
                            item { SectionTitle("Expense Entries (${expensesList.size})") }
                            if (expensesList.isEmpty()) {
                                item { EmptyReportCard("No expense vouchers recorded yet.") }
                            } else {
                                items(expensesList) { tx ->
                                    TransactionReportCard(tx, sym, dec, state.settings.dateFormat)
                                }
                            }
                        }

                        else -> {
                            // General Report Detail View for any other report type
                            item {
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(reportId.title, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                        Text(
                                            "Section: ${reportId.section}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        HorizontalDivider()
                                        ReportDataLine("Company", state.effectiveBusinessName)
                                        ReportDataLine("Total Sale All", VyaparFormatters.formatAmount(state.totalSaleAll, sym, dec), ReceiveGreen)
                                        ReportDataLine("Total Purchase All", VyaparFormatters.formatAmount(state.totalPurchaseAll, sym, dec), PayRed)
                                        ReportDataLine("Total To Receive", VyaparFormatters.formatAmount(state.totalToReceive, sym, dec), ReceiveGreen)
                                        ReportDataLine("Total To Pay", VyaparFormatters.formatAmount(state.totalToPay, sym, dec), PayRed)
                                        ReportDataLine("Stock Valuation", VyaparFormatters.formatAmount(state.totalStockValue, sym, dec))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiRow(
    title1: String,
    val1: String,
    color1: Color = MaterialTheme.colorScheme.onSurface,
    title2: String,
    val2: String,
    color2: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(title1, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                Spacer(modifier = Modifier.height(4.dp))
                Text(val1, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = color1)
            }
        }
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(title2, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                Spacer(modifier = Modifier.height(4.dp))
                Text(val2, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = color2)
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}

@Composable
private fun EmptyReportCard(message: String) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(message, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
    }
}

@Composable
private fun TransactionReportCard(
    tx: VyaparTransaction,
    sym: String,
    dec: Int,
    dateFormat: String
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${tx.resolvedType().shortLabel} #${tx.invoiceNumber} • ${tx.partyName.ifBlank { "Cash" }}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = VyaparFormatters.formatReadableDate(tx.dateKey, dateFormat),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Text(
                text = VyaparFormatters.formatAmount(tx.totalAmount, sym, dec),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = when (tx.resolvedType()) {
                    TransactionType.SALE, TransactionType.PAYMENT_IN, TransactionType.OTHER_INCOME -> ReceiveGreen
                    TransactionType.PURCHASE, TransactionType.PAYMENT_OUT, TransactionType.EXPENSE -> PayRed
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}

@Composable
private fun ReportDataLine(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
            color = valueColor
        )
    }
}
