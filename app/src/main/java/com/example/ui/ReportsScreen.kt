package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PartyType
import com.example.data.TransactionType
import com.example.data.VyaparFormatters
import com.example.ui.theme.PayRed
import com.example.ui.theme.ReceiveGreen

enum class VyaparReportType(val label: String) {
    PROFIT_LOSS("Profit & Loss"),
    BALANCE_SHEET("Balance Sheet"),
    SALE("Sale Report"),
    DAILY_SALES("Daily Sales"),
    MONTHLY_SALES("Monthly Sales"),
    PURCHASE("Purchase Report"),
    EXPENSE_REPORT("Expense Report"),
    DAY_BOOK("Day Book"),
    PARTY_BALANCE("Party Statement"),
    STOCK_SUMMARY("Stock Summary"),
    GST_SUMMARY("GST / Tax"),
    ASSETS_CASH("Cash, Bank & FA")
}

@Composable
fun ReportsScreen(
    state: VyaparUiState.Success,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces
    var activeReport by remember { mutableStateOf(VyaparReportType.PROFIT_LOSS) }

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

    val dailySalesRows = remember(salesList) {
        salesList
            .groupBy { it.dateKey.ifBlank { todayKey } }
            .entries
            .sortedByDescending { it.key }
    }
    val monthlySalesRows = remember(salesList) {
        salesList
            .groupBy { it.dateKey.take(7).ifBlank { todayKey.take(7) } }
            .entries
            .sortedByDescending { it.key }
    }
    val expenseByCategory = remember(expensesList) {
        expensesList
            .groupBy { it.additionalField.ifBlank { it.partyName.ifBlank { "General Expense" } } }
            .entries
            .sortedByDescending { entry -> entry.value.sumOf { it.totalAmount } }
    }

    val reportShareBody = remember(activeReport, state) {
        buildString {
            appendLine("*${state.effectiveBusinessName} - ${activeReport.label}*")
            appendLine("Date: ${VyaparFormatters.formatReadableDate(todayKey, state.settings.dateFormat)}")
            appendLine("-------------------------")
            when (activeReport) {
                VyaparReportType.PROFIT_LOSS -> {
                    appendLine("Total Sale: ${VyaparFormatters.formatAmount(state.totalSaleAll, sym, dec)}")
                    appendLine("Other Income: ${VyaparFormatters.formatAmount(state.totalOtherIncomeAll, sym, dec)}")
                    appendLine("Total Purchase: ${VyaparFormatters.formatAmount(state.totalPurchaseAll, sym, dec)}")
                    appendLine("Total Expenses: ${VyaparFormatters.formatAmount(state.totalExpenseAll, sym, dec)}")
                    appendLine("Net Profit/Loss: ${VyaparFormatters.formatAmount(state.netProfitAll, sym, dec)}")
                }
                VyaparReportType.BALANCE_SHEET -> {
                    appendLine("ASSETS:")
                    appendLine("• Cash in Hand: ${VyaparFormatters.formatAmount(state.cashInHand, sym, dec)}")
                    appendLine("• Bank Balance: ${VyaparFormatters.formatAmount(state.bankBalance, sym, dec)}")
                    appendLine("• Receivable (Parties): ${VyaparFormatters.formatAmount(state.totalToReceive, sym, dec)}")
                    appendLine("• Closing Stock: ${VyaparFormatters.formatAmount(state.totalStockValue, sym, dec)}")
                    appendLine("• Fixed Assets: ${VyaparFormatters.formatAmount(state.totalFixedAssetValue, sym, dec)}")
                    appendLine("Total Assets: ${VyaparFormatters.formatAmount(totalAssets, sym, dec)}")
                    appendLine("LIABILITIES & EQUITY:")
                    appendLine("• Payable (Suppliers): ${VyaparFormatters.formatAmount(state.totalToPay, sym, dec)}")
                    appendLine("• Net Tax Payable: ${VyaparFormatters.formatAmount(netTaxPayable.coerceAtLeast(0.0), sym, dec)}")
                    appendLine("• Owner's Equity: ${VyaparFormatters.formatAmount(ownersEquity, sym, dec)}")
                }
                VyaparReportType.SALE -> {
                    appendLine("Invoices: ${salesList.size}")
                    appendLine("Total Sale: ${VyaparFormatters.formatAmount(state.totalSaleAll, sym, dec)}")
                    appendLine("Received: ${VyaparFormatters.formatAmount(salesList.sumOf { it.paidAmount }, sym, dec)}")
                    appendLine("Receivable: ${VyaparFormatters.formatAmount(salesList.sumOf { it.balanceAmount }, sym, dec)}")
                }
                VyaparReportType.DAILY_SALES -> {
                    appendLine("Days Recorded: ${dailySalesRows.size}")
                    dailySalesRows.take(30).forEach { (dateKey, txs) ->
                        val sum = txs.sumOf { it.totalAmount }
                        appendLine("• ${VyaparFormatters.formatReadableDate(dateKey, state.settings.dateFormat)} (${txs.size}): ${VyaparFormatters.formatAmount(sum, sym, dec)}")
                    }
                }
                VyaparReportType.MONTHLY_SALES -> {
                    appendLine("Months Recorded: ${monthlySalesRows.size}")
                    monthlySalesRows.forEach { (monthKey, txs) ->
                        val sum = txs.sumOf { it.totalAmount }
                        appendLine("• $monthKey (${txs.size} bills): ${VyaparFormatters.formatAmount(sum, sym, dec)}")
                    }
                }
                VyaparReportType.PURCHASE -> {
                    appendLine("Bills: ${purchasesList.size}")
                    appendLine("Total Purchase: ${VyaparFormatters.formatAmount(state.totalPurchaseAll, sym, dec)}")
                    appendLine("Paid: ${VyaparFormatters.formatAmount(purchasesList.sumOf { it.paidAmount }, sym, dec)}")
                    appendLine("Payable: ${VyaparFormatters.formatAmount(purchasesList.sumOf { it.balanceAmount }, sym, dec)}")
                }
                VyaparReportType.EXPENSE_REPORT -> {
                    appendLine("Total Expenses (${expensesList.size}): ${VyaparFormatters.formatAmount(state.totalExpenseAll, sym, dec)}")
                    expenseByCategory.forEach { (cat, txs) ->
                        appendLine("• $cat (${txs.size}): ${VyaparFormatters.formatAmount(txs.sumOf { it.totalAmount }, sym, dec)}")
                    }
                }
                VyaparReportType.DAY_BOOK -> {
                    val todayTx = state.transactions.filter { it.dateKey == todayKey }
                    appendLine("Today's Entries: ${todayTx.size}")
                    todayTx.forEach {
                        appendLine("• ${it.resolvedType().shortLabel} #${it.invoiceNumber} (${it.partyName}): ${VyaparFormatters.formatAmount(it.totalAmount, sym, dec)}")
                    }
                }
                VyaparReportType.PARTY_BALANCE -> {
                    appendLine("To Receive: ${VyaparFormatters.formatAmount(state.totalToReceive, sym, dec)}")
                    appendLine("To Pay: ${VyaparFormatters.formatAmount(state.totalToPay, sym, dec)}")
                    state.parties.forEach {
                        appendLine("• ${it.name} [${it.resolvedType().label}]: ${VyaparFormatters.formatAmount(it.balance, sym, dec)}")
                    }
                }
                VyaparReportType.STOCK_SUMMARY -> {
                    appendLine("Total Items: ${state.items.size}")
                    appendLine("Total Stock Value: ${VyaparFormatters.formatAmount(state.totalStockValue, sym, dec)}")
                    state.items.forEach {
                        appendLine("• ${it.name}: ${VyaparFormatters.formatQty(it.stockQty)} ${it.unit} (${VyaparFormatters.formatAmount(it.stockValue(), sym, dec)})")
                    }
                }
                VyaparReportType.GST_SUMMARY -> {
                    if (state.settings.gstin.isNotBlank()) appendLine("GST #: ${state.settings.gstin}")
                    if (state.extra.ntnNumber.isNotBlank()) appendLine("NTN / STRN: ${state.extra.ntnNumber}")
                    appendLine("Default Tax Rate: ${VyaparFormatters.formatQty(state.extra.defaultTaxRate, 1)}%")
                    appendLine("Output Tax (Sale): ${VyaparFormatters.formatAmount(saleTax, sym, dec)}")
                    appendLine("Input Tax (Purchase): ${VyaparFormatters.formatAmount(purTax, sym, dec)}")
                    appendLine("Net Tax Payable: ${VyaparFormatters.formatAmount(netTaxPayable, sym, dec)}")
                }
                VyaparReportType.ASSETS_CASH -> {
                    appendLine("Cash in Hand: ${VyaparFormatters.formatAmount(state.cashInHand, sym, dec)}")
                    appendLine("Bank Balance: ${VyaparFormatters.formatAmount(state.bankBalance, sym, dec)}")
                    appendLine("Fixed Assets Value: ${VyaparFormatters.formatAmount(state.totalFixedAssetValue, sym, dec)}")
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "report_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(state.strings.reports, style = MaterialTheme.typography.titleLarge)
                    Button(
                        onClick = {
                            shareOnWhatsApp(
                                context,
                                "${state.effectiveBusinessName} - ${activeReport.label}",
                                reportShareBody
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp")
                    }
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VyaparReportType.entries.forEach { r ->
                        FilterChip(
                            selected = activeReport == r,
                            onClick = { activeReport = r },
                            label = { Text(r.label) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }
        }

        item(key = "report_body") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(activeReport.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    HorizontalDivider()

                    when (activeReport) {
                        VyaparReportType.PROFIT_LOSS -> {
                            ReportLine("Total Sale (+)", VyaparFormatters.formatAmount(state.totalSaleAll, sym, dec), ReceiveGreen)
                            ReportLine("Other Income (+)", VyaparFormatters.formatAmount(state.totalOtherIncomeAll, sym, dec), ReceiveGreen)
                            ReportLine("Total Purchase (-)", VyaparFormatters.formatAmount(state.totalPurchaseAll, sym, dec), PayRed)
                            ReportLine("Total Expenses (-)", VyaparFormatters.formatAmount(state.totalExpenseAll, sym, dec), PayRed)
                            HorizontalDivider()
                            ReportLine(
                                "Net Profit / Loss",
                                VyaparFormatters.formatAmount(state.netProfitAll, sym, dec),
                                if (state.netProfitAll >= 0) ReceiveGreen else PayRed,
                                bold = true
                            )
                        }
                        VyaparReportType.BALANCE_SHEET -> {
                            Text("Assets", style = MaterialTheme.typography.labelLarge, color = ReceiveGreen, fontWeight = FontWeight.Bold)
                            ReportLine("Cash in Hand", VyaparFormatters.formatAmount(state.cashInHand.coerceAtLeast(0.0), sym, dec))
                            ReportLine("Bank Balance", VyaparFormatters.formatAmount(state.bankBalance.coerceAtLeast(0.0), sym, dec))
                            ReportLine("Accounts Receivable", VyaparFormatters.formatAmount(state.totalToReceive, sym, dec))
                            ReportLine("Closing Stock Value", VyaparFormatters.formatAmount(state.totalStockValue, sym, dec))
                            ReportLine("Fixed Assets (Net Value)", VyaparFormatters.formatAmount(state.totalFixedAssetValue, sym, dec))
                            ReportLine("Total Assets", VyaparFormatters.formatAmount(totalAssets, sym, dec), ReceiveGreen, bold = true)
                            HorizontalDivider()
                            Text("Liabilities & Capital", style = MaterialTheme.typography.labelLarge, color = PayRed, fontWeight = FontWeight.Bold)
                            ReportLine("Accounts Payable", VyaparFormatters.formatAmount(state.totalToPay, sym, dec), PayRed)
                            ReportLine("Net Tax Payable", VyaparFormatters.formatAmount(netTaxPayable.coerceAtLeast(0.0), sym, dec), PayRed)
                            if (bankOverdraft > 0.01) {
                                ReportLine("Cash / Bank Overdraft", VyaparFormatters.formatAmount(bankOverdraft, sym, dec), PayRed)
                            }
                            ReportLine(
                                "Owner's Equity (Net Worth)",
                                VyaparFormatters.formatAmount(ownersEquity, sym, dec),
                                if (ownersEquity >= 0) ReceiveGreen else PayRed,
                                bold = true
                            )
                            HorizontalDivider()
                            ReportLine(
                                "Total Liabilities & Equity",
                                VyaparFormatters.formatAmount(totalLiabilities + ownersEquity, sym, dec),
                                MaterialTheme.colorScheme.primary,
                                bold = true
                            )
                        }
                        VyaparReportType.SALE -> {
                            ReportLine("Total Sale Invoices", "${salesList.size}")
                            ReportLine("Total Sale Amount", VyaparFormatters.formatAmount(state.totalSaleAll, sym, dec), ReceiveGreen, bold = true)
                            ReportLine("Amount Received", VyaparFormatters.formatAmount(salesList.sumOf { it.paidAmount }, sym, dec))
                            ReportLine("Balance Receivable", VyaparFormatters.formatAmount(salesList.sumOf { it.balanceAmount }, sym, dec), PayRed)
                        }
                        VyaparReportType.DAILY_SALES -> {
                            val todaySaleTotal = salesList.filter { it.dateKey == todayKey }.sumOf { it.totalAmount }
                            ReportLine("Today's Sales", VyaparFormatters.formatAmount(todaySaleTotal, sym, dec), ReceiveGreen, bold = true)
                            ReportLine("Total Active Sale Days", "${dailySalesRows.size}")
                            HorizontalDivider()
                            if (dailySalesRows.isEmpty()) {
                                ReportLine("No sales recorded yet", "-")
                            } else {
                                dailySalesRows.take(30).forEach { (dayKey, txs) ->
                                    ReportLine(
                                        "${VyaparFormatters.formatReadableDate(dayKey, state.settings.dateFormat)} (${txs.size} bills)",
                                        VyaparFormatters.formatAmount(txs.sumOf { it.totalAmount }, sym, dec),
                                        ReceiveGreen
                                    )
                                }
                            }
                        }
                        VyaparReportType.MONTHLY_SALES -> {
                            ReportLine("This Month Sales", VyaparFormatters.formatAmount(state.monthSaleTotal, sym, dec), ReceiveGreen, bold = true)
                            ReportLine("All-Time Sales", VyaparFormatters.formatAmount(state.totalSaleAll, sym, dec))
                            HorizontalDivider()
                            if (monthlySalesRows.isEmpty()) {
                                ReportLine("No monthly sales yet", "-")
                            } else {
                                monthlySalesRows.forEach { (monthKey, txs) ->
                                    val total = txs.sumOf { it.totalAmount }
                                    val profit = txs.sumOf { it.estimatedProfit() }
                                    val label = if (state.extra.showProfitOnSale) {
                                        "$monthKey (${txs.size} bills • Est. Profit ${VyaparFormatters.formatAmount(profit, sym, dec)})"
                                    } else {
                                        "$monthKey (${txs.size} bills)"
                                    }
                                    ReportLine(label, VyaparFormatters.formatAmount(total, sym, dec), ReceiveGreen)
                                }
                            }
                        }
                        VyaparReportType.PURCHASE -> {
                            ReportLine("Total Purchase Bills", "${purchasesList.size}")
                            ReportLine("Total Purchase Amount", VyaparFormatters.formatAmount(state.totalPurchaseAll, sym, dec), PayRed, bold = true)
                            ReportLine("Amount Paid", VyaparFormatters.formatAmount(purchasesList.sumOf { it.paidAmount }, sym, dec))
                            ReportLine("Balance Payable", VyaparFormatters.formatAmount(purchasesList.sumOf { it.balanceAmount }, sym, dec), PayRed)
                        }
                        VyaparReportType.EXPENSE_REPORT -> {
                            ReportLine("Total Expense Entries", "${expensesList.size}")
                            ReportLine("Total Expenses", VyaparFormatters.formatAmount(state.totalExpenseAll, sym, dec), PayRed, bold = true)
                            HorizontalDivider()
                            if (expenseByCategory.isEmpty()) {
                                ReportLine("No expenses recorded yet", "-")
                            } else {
                                Text("By Category / Payee", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                expenseByCategory.forEach { (cat, txs) ->
                                    ReportLine(
                                        "$cat (${txs.size})",
                                        VyaparFormatters.formatAmount(txs.sumOf { it.totalAmount }, sym, dec),
                                        PayRed
                                    )
                                }
                                HorizontalDivider()
                                Text("Recent Expense Entries", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                expensesList.take(15).forEach { tx ->
                                    val title = tx.additionalField.ifBlank { tx.partyName.ifBlank { tx.notes.ifBlank { "Expense" } } }
                                    ReportLine(
                                        "${VyaparFormatters.formatReadableDate(tx.dateKey, state.settings.dateFormat)} • $title",
                                        VyaparFormatters.formatAmount(tx.totalAmount, sym, dec),
                                        PayRed
                                    )
                                }
                            }
                        }
                        VyaparReportType.DAY_BOOK -> {
                            val todayTx = state.transactions.filter { it.dateKey == todayKey }
                            ReportLine("Date", VyaparFormatters.formatReadableDate(todayKey, state.settings.dateFormat))
                            ReportLine("Transactions Today", "${todayTx.size}", bold = true)
                            todayTx.forEach { tx ->
                                ReportLine(
                                    "${tx.resolvedType().shortLabel} #${tx.invoiceNumber} (${tx.partyName})",
                                    VyaparFormatters.formatAmount(tx.totalAmount, sym, dec)
                                )
                            }
                        }
                        VyaparReportType.PARTY_BALANCE -> {
                            val customers = state.parties.filter {
                                it.resolvedType() == PartyType.CUSTOMER || it.resolvedType() == PartyType.BOTH || it.balance > 0
                            }
                            val suppliers = state.parties.filter {
                                it.resolvedType() == PartyType.SUPPLIER || (it.resolvedType() != PartyType.CUSTOMER && it.balance < 0)
                            }
                            ReportLine("Total To Receive (Customers)", VyaparFormatters.formatAmount(state.totalToReceive, sym, dec), ReceiveGreen, bold = true)
                            ReportLine("Total To Pay (Suppliers)", VyaparFormatters.formatAmount(state.totalToPay, sym, dec), PayRed, bold = true)
                            HorizontalDivider()
                            Text("Customers (${customers.size})", style = MaterialTheme.typography.labelLarge, color = ReceiveGreen, fontWeight = FontWeight.Bold)
                            customers.forEach { p ->
                                ReportLine(
                                    p.name,
                                    VyaparFormatters.formatAmount(p.balance, sym, dec),
                                    if (p.balance >= 0) ReceiveGreen else PayRed
                                )
                            }
                            HorizontalDivider()
                            Text("Suppliers (${suppliers.size})", style = MaterialTheme.typography.labelLarge, color = PayRed, fontWeight = FontWeight.Bold)
                            suppliers.forEach { p ->
                                ReportLine(
                                    p.name,
                                    VyaparFormatters.formatAmount(p.balance, sym, dec),
                                    if (p.balance >= 0) ReceiveGreen else PayRed
                                )
                            }
                        }
                        VyaparReportType.STOCK_SUMMARY -> {
                            ReportLine("Total Catalog Items", "${state.items.size}")
                            ReportLine("Low Stock Items", "${state.lowStockItems.size}", PayRed)
                            ReportLine("Total Stock Value", VyaparFormatters.formatAmount(state.totalStockValue, sym, dec), MaterialTheme.colorScheme.primary, bold = true)
                            HorizontalDivider()
                            state.items.forEach { item ->
                                ReportLine(
                                    "${item.name} (${VyaparFormatters.formatQty(item.stockQty)} ${item.unit})",
                                    VyaparFormatters.formatAmount(item.stockValue(), sym, dec)
                                )
                            }
                        }
                        VyaparReportType.GST_SUMMARY -> {
                            if (state.settings.gstin.isNotBlank()) {
                                ReportLine("GST / GSTIN Number", state.settings.gstin)
                            }
                            if (state.extra.ntnNumber.isNotBlank()) {
                                ReportLine("NTN / STRN Number", state.extra.ntnNumber)
                            }
                            ReportLine("Default Sales Tax Rate", "${VyaparFormatters.formatQty(state.extra.defaultTaxRate, 1)}%")
                            HorizontalDivider()
                            ReportLine("Output Tax (On Sales)", VyaparFormatters.formatAmount(saleTax, sym, dec))
                            ReportLine("Input Tax Credit (Purchases)", VyaparFormatters.formatAmount(purTax, sym, dec))
                            HorizontalDivider()
                            ReportLine(
                                "Net Tax Liability",
                                VyaparFormatters.formatAmount(netTaxPayable, sym, dec),
                                MaterialTheme.colorScheme.primary,
                                bold = true
                            )
                        }
                        VyaparReportType.ASSETS_CASH -> {
                            ReportLine("Cash in Hand", VyaparFormatters.formatAmount(state.cashInHand, sym, dec), ReceiveGreen)
                            ReportLine("Bank Balance", VyaparFormatters.formatAmount(state.bankBalance, sym, dec))
                            ReportLine("Fixed Assets (${state.fixedAssets.size})", VyaparFormatters.formatAmount(state.totalFixedAssetValue, sym, dec), bold = true)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportLine(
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
