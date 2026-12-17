package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.DataAuditReport
import com.example.data.ImportedItemDraft
import com.example.data.ImportedPartyDraft
import com.example.data.VyaparDataTools
import com.example.data.VyaparFormatters
import com.example.data.VyaparTransaction
import com.example.ui.theme.PayRed
import com.example.ui.theme.ReceiveGreen
import com.example.ui.theme.WarmAmber

@Composable
fun UtilitiesScreen(
    state: VyaparUiState.Success,
    isSaving: Boolean,
    onImportItems: (List<ImportedItemDraft>, String, () -> Unit) -> Unit,
    onImportParties: (List<ImportedPartyDraft>, () -> Unit) -> Unit,
    onRestoreParty: (String) -> Unit,
    onDeletePartyPermanent: (String) -> Unit,
    onRestoreItem: (String) -> Unit,
    onDeleteItemPermanent: (String) -> Unit,
    onRestoreTransaction: (VyaparTransaction) -> Unit,
    onDeleteTxPermanent: (String) -> Unit
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces

    var auditReport by remember { mutableStateOf<DataAuditReport?>(null) }
    var showCalculator by remember { mutableStateOf(false) }
    var importDialogMode by remember { mutableStateOf<String?>(null) } // ITEMS, BILLBOOK, PARTIES
    var importInputText by remember { mutableStateOf("") }
    var showRecycleBin by remember { mutableStateOf(false) }
    var showCloseFyDialog by remember { mutableStateOf(false) }

    val trashCount = state.trashedParties.size + state.trashedItems.size + state.trashedTransactions.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(state.strings.utilities, style = MaterialTheme.typography.titleLarge)
        }

        item {
            UtilityActionCard(
                icon = Icons.Rounded.Verified,
                title = "Verify my data",
                subtitle = "Check negative stock, duplicate bills, and balance integrity",
                onClick = {
                    auditReport = VyaparDataTools.verifyBusinessData(state.parties, state.items, state.transactions)
                }
            )
        }

        item {
            UtilityActionCard(
                icon = Icons.Rounded.Calculate,
                title = "Open Calculator",
                subtitle = "Built-in quick calculator right inside the app",
                onClick = { showCalculator = true }
            )
        }

        item {
            UtilityActionCard(
                icon = Icons.Rounded.Upload,
                title = "Import Items (CSV / JSON)",
                subtitle = "Paste CSV (Name,Unit,Sale,Purchase,Stock,Tax) or JSON",
                onClick = { importInputText = ""; importDialogMode = "ITEMS" }
            )
        }

        item {
            UtilityActionCard(
                icon = Icons.Rounded.Upload,
                title = "Import from BillBook (NEW)",
                subtitle = "Import MyBillBook JSON/CSV items directly into RJ Mera Vyapar",
                badgeText = "NEW",
                onClick = { importInputText = ""; importDialogMode = "BILLBOOK" }
            )
        }

        item {
            UtilityActionCard(
                icon = Icons.Rounded.Download,
                title = "Export Items (CSV)",
                subtitle = "Export all ${state.items.size} items to CSV file/share",
                onClick = {
                    val csv = VyaparDataTools.exportItemsToCsv(state.items)
                    sharePlainText(context, "${state.effectiveBusinessName} Items CSV", csv)
                }
            )
        }

        item {
            UtilityActionCard(
                icon = Icons.Rounded.Upload,
                title = "Import Parties (CSV / JSON)",
                subtitle = "Paste CSV (Name,Phone,CUSTOMER/SUPPLIER,Balance,Address)",
                onClick = { importInputText = ""; importDialogMode = "PARTIES" }
            )
        }

        item {
            UtilityActionCard(
                icon = Icons.Rounded.DeleteSweep,
                title = "Recycle Bin ($trashCount)",
                subtitle = "Restore deleted bills, parties, or items anytime",
                onClick = { showRecycleBin = true }
            )
        }

        item {
            UtilityActionCard(
                icon = Icons.Rounded.EventAvailable,
                title = "Close Financial Year",
                subtitle = "Review year-end closing balances, profit & stock carry-forward",
                onClick = { showCloseFyDialog = true }
            )
        }
    }

    auditReport?.let { report ->
        AlertDialog(
            onDismissRequest = { auditReport = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (report.isHealthy) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = if (report.isHealthy) ReceiveGreen else WarmAmber
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (report.isHealthy) "Data is Healthy!" else "Audit Warnings (${report.issues.size})")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Checked ${report.checkedParties} parties, ${report.checkedItems} items, ${report.checkedTransactions} bills.")
                    if (report.issues.isEmpty()) {
                        Text("No duplicate bills, negative stock, or overpaid invoices detected.", color = ReceiveGreen)
                    } else {
                        report.issues.take(8).forEach { issue ->
                            Text("• $issue", style = MaterialTheme.typography.bodySmall, color = PayRed)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { auditReport = null }) { Text("OK") } }
        )
    }

    if (showCalculator) {
        VyaparCalculatorDialog(onDismiss = { showCalculator = false })
    }

    importDialogMode?.let { mode ->
        val title = when (mode) {
            "BILLBOOK" -> "Import from BillBook (NEW)"
            "PARTIES" -> "Import Parties (CSV/JSON)"
            else -> "Import Items (CSV/JSON)"
        }
        val hint = when (mode) {
            "PARTIES" -> "Ali Traders,03001234567,CUSTOMER,1500,Main Market"
            "BILLBOOK" -> "{\"items\":[{\"itemName\":\"Sugar 1kg\",\"selling_price\":150,\"purchase_price\":130,\"opening_stock\":40}]}"
            else -> "Basmati Rice,Kg,320,270,50,5"
        }
        AlertDialog(
            onDismissRequest = { importDialogMode = null },
            title = { Text(title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Sample format:\n$hint", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = importInputText,
                        onValueChange = { importInputText = it },
                        label = { Text("Paste CSV or JSON") },
                        minLines = 4,
                        maxLines = 8
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (mode == "PARTIES") {
                            val parsed = VyaparDataTools.parsePartiesImport(importInputText)
                            if (parsed.isNotEmpty()) {
                                onImportParties(parsed) { importDialogMode = null }
                            }
                        } else {
                            val parsed = VyaparDataTools.parseItemsImport(importInputText)
                            if (parsed.isNotEmpty()) {
                                val src = if (mode == "BILLBOOK") "BillBook" else "CSV/JSON"
                                onImportItems(parsed, src) { importDialogMode = null }
                            }
                        }
                    },
                    enabled = !isSaving && importInputText.isNotBlank()
                ) { Text("Import") }
            },
            dismissButton = { TextButton(onClick = { importDialogMode = null }) { Text("Cancel") } }
        )
    }

    if (showRecycleBin) {
        AlertDialog(
            onDismissRequest = { showRecycleBin = false },
            title = { Text("Recycle Bin ($trashCount)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (trashCount == 0) {
                        Text("Recycle Bin is empty. Deleted parties, items, and bills appear here for safe recovery.")
                    } else {
                        state.trashedTransactions.forEach { tx ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("${tx.resolvedType().shortLabel} #${tx.invoiceNumber}", fontWeight = FontWeight.SemiBold)
                                    Text("${tx.partyName} • ${VyaparFormatters.formatAmount(tx.totalAmount, sym, dec)}", style = MaterialTheme.typography.labelSmall)
                                }
                                TextButton(onClick = { onRestoreTransaction(tx) }) {
                                    Icon(Icons.Rounded.RestoreFromTrash, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Restore")
                                }
                                TextButton(onClick = { onDeleteTxPermanent(tx.id) }) {
                                    Text("Del", color = PayRed)
                                }
                            }
                        }
                        state.trashedParties.forEach { p ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Party: ${p.name}", modifier = Modifier.weight(1f))
                                TextButton(onClick = { onRestoreParty(p.id) }) { Text("Restore") }
                                TextButton(onClick = { onDeletePartyPermanent(p.id) }) { Text("Del", color = PayRed) }
                            }
                        }
                        state.trashedItems.forEach { it ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Item: ${it.name}", modifier = Modifier.weight(1f))
                                TextButton(onClick = { onRestoreItem(it.id) }) { Text("Restore") }
                                TextButton(onClick = { onDeleteItemPermanent(it.id) }) { Text("Del", color = PayRed) }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showRecycleBin = false }) { Text("Close") } }
        )
    }

    if (showCloseFyDialog) {
        AlertDialog(
            onDismissRequest = { showCloseFyDialog = false },
            title = { Text("Close Financial Year Summary") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Business: ${state.effectiveBusinessName}", fontWeight = FontWeight.Bold)
                    HorizontalDivider()
                    Text("Total Sales: ${VyaparFormatters.formatAmount(state.totalSaleAll, sym, dec)}")
                    Text("Total Purchases: ${VyaparFormatters.formatAmount(state.totalPurchaseAll, sym, dec)}")
                    Text("Total Expenses: ${VyaparFormatters.formatAmount(state.totalExpenseAll, sym, dec)}")
                    Text("Net Profit: ${VyaparFormatters.formatAmount(state.netProfitAll, sym, dec)}", color = ReceiveGreen, fontWeight = FontWeight.Bold)
                    HorizontalDivider()
                    Text("Carry-Forward Stock Value: ${VyaparFormatters.formatAmount(state.totalStockValue, sym, dec)}")
                    Text("Carry-Forward Receivables: ${VyaparFormatters.formatAmount(state.totalToReceive, sym, dec)}")
                    Text("Carry-Forward Payables: ${VyaparFormatters.formatAmount(state.totalToPay, sym, dec)}")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val json = VyaparDataTools.exportBackupJson(
                            state.allCompanies, state.parties, state.items, state.transactions, state.fixedAssets, state.settings
                        )
                        sharePlainText(context, "FY Closing Archive - ${state.effectiveBusinessName}", json)
                        showCloseFyDialog = false
                    }
                ) { Text("Export Year-End Archive") }
            },
            dismissButton = { TextButton(onClick = { showCloseFyDialog = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun UtilityActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeText: String? = null,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    if (badgeText != null) {
                        Surface(color = ReceiveGreen, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun VyaparCalculatorDialog(onDismiss: () -> Unit) {
    var display by remember { mutableStateOf("0") }
    var firstOperand by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetNext by remember { mutableStateOf(false) }

    fun pressDigit(d: String) {
        if (resetNext || display == "0") {
            display = if (d == ".") "0." else d
            resetNext = false
        } else {
            if (d == "." && display.contains(".")) return
            display += d
        }
    }

    fun evaluate() {
        val a = firstOperand ?: return
        val b = display.toDoubleOrNull() ?: return
        val res = when (pendingOp) {
            "+" -> a + b
            "-" -> a - b
            "×" -> a * b
            "÷" -> if (b != 0.0) a / b else 0.0
            else -> b
        }
        display = VyaparFormatters.formatQty(res, 2).replace(",", "")
        firstOperand = null
        pendingOp = null
        resetNext = true
    }

    fun pressOp(op: String) {
        if (firstOperand != null && !resetNext) evaluate()
        firstOperand = display.toDoubleOrNull() ?: 0.0
        pendingOp = op
        resetNext = true
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Calculator") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = display,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth().padding(14.dp)
                    )
                }

                val rows = listOf(
                    listOf("C", "⌫", "%", "÷"),
                    listOf("7", "8", "9", "×"),
                    listOf("4", "5", "6", "-"),
                    listOf("1", "2", "3", "+"),
                    listOf("0", ".", "=")
                )
                rows.forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { key ->
                            val isOp = key in setOf("÷", "×", "-", "+", "=")
                            val weight = if (key == "0") 2f else 1f
                            if (isOp) {
                                Button(
                                    onClick = {
                                        if (key == "=") evaluate() else pressOp(key)
                                    },
                                    modifier = Modifier.weight(weight).heightIn(min = 48.dp)
                                ) { Text(key, fontWeight = FontWeight.Bold) }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        when (key) {
                                            "C" -> { display = "0"; firstOperand = null; pendingOp = null; resetNext = false }
                                            "⌫" -> display = if (display.length > 1) display.dropLast(1) else "0"
                                            "%" -> {
                                                val v = (display.toDoubleOrNull() ?: 0.0) / 100.0
                                                display = v.toString()
                                            }
                                            else -> pressDigit(key)
                                        }
                                    },
                                    modifier = Modifier.weight(weight).heightIn(min = 48.dp)
                                ) { Text(key, fontWeight = FontWeight.SemiBold) }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
