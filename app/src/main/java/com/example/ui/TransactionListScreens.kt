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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.TransactionType
import com.example.data.VyaparFormatters
import com.example.data.VyaparTransaction
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.PayRed
import com.example.ui.theme.ReceiveGreen

@Composable
fun FilteredTransactionsScreen(
    title: String,
    primaryType: TransactionType,
    includedTypes: Set<TransactionType>,
    ctaLabel: String,
    secondaryCta: Pair<String, TransactionType>? = null,
    state: VyaparUiState.Success,
    onAddClick: (TransactionType) -> Unit,
    onViewTransaction: (VyaparTransaction) -> Unit,
    onDeleteTransaction: (VyaparTransaction) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces
    var activeFilter by remember(includedTypes) { mutableStateOf<TransactionType?>(null) }

    val filtered = remember(state.transactions, includedTypes, activeFilter) {
        state.transactions.filter { tx ->
            val t = tx.resolvedType()
            t in includedTypes && (activeFilter == null || t == activeFilter)
        }
    }
    val totalSum = remember(filtered) { filtered.sumOf { it.totalAmount } }
    val pendingSum = remember(filtered) { filtered.sumOf { it.balanceAmount } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "section_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (secondaryCta != null) {
                            OutlinedButton(
                                onClick = { onAddClick(secondaryCta.second) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(secondaryCta.first)
                            }
                        }
                        Button(
                            onClick = { onAddClick(primaryType) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(ctaLabel)
                        }
                    }
                }

                if (includedTypes.size > 1) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = activeFilter == null,
                            onClick = { activeFilter = null },
                            label = { Text("All") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                        includedTypes.forEach { t ->
                            FilterChip(
                                selected = activeFilter == t,
                                onClick = { activeFilter = if (activeFilter == t) null else t },
                                label = { Text(t.displayShort(state.lang)) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total ($title)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = VyaparFormatters.formatAmount(totalSum, sym, dec),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (primaryType == TransactionType.SALE || primaryType == TransactionType.PURCHASE) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Balance Due", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = VyaparFormatters.formatAmount(pendingSum, sym, dec),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = PayRed
                                )
                            }
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "empty_section") {
                val icon = when (primaryType) {
                    TransactionType.SALE -> Icons.Rounded.PointOfSale
                    TransactionType.PURCHASE -> Icons.Rounded.ShoppingBag
                    else -> Icons.AutoMirrored.Rounded.ReceiptLong
                }
                EmptySectionCard(
                    icon = icon,
                    title = "No $title entries yet",
                    subtitle = "Tap $ctaLabel to create your first entry.",
                    actionLabel = ctaLabel,
                    onActionClick = { onAddClick(primaryType) }
                )
            }
        } else {
            items(items = filtered, key = { it.id }) { tx ->
                TransactionCard(
                    tx = tx,
                    currencySymbol = sym,
                    decimalPlaces = dec,
                    datePattern = state.settings.dateFormat,
                    lang = state.lang,
                    onClick = { onViewTransaction(tx) },
                    onShareClick = {
                        shareOnWhatsApp(
                            context,
                            "${tx.resolvedType().label} ${tx.invoiceNumber}",
                            VyaparFormatters.buildInvoiceShareText(tx, state.settings)
                        )
                    },
                    onDeleteClick = { onDeleteTransaction(tx) }
                )
            }
        }
    }
}

@Composable
fun CashAndBankScreen(
    state: VyaparUiState.Success,
    onAdjustCashClick: () -> Unit,
    onAdjustBankClick: () -> Unit,
    onViewTransaction: (VyaparTransaction) -> Unit,
    onDeleteTransaction: (VyaparTransaction) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces
    val cashFlowTx = remember(state.transactions) {
        state.transactions.filter {
            val t = it.resolvedType()
            t != TransactionType.SALE_ORDER &&
                t != TransactionType.PURCHASE_ORDER &&
                t != TransactionType.ESTIMATE &&
                t != TransactionType.DELIVERY_CHALLAN
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "cash_bank_cards") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(state.strings.cashInHand, style = MaterialTheme.typography.labelLarge)
                            Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = ReceiveGreen, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = VyaparFormatters.formatAmount(state.cashInHand, sym, dec),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (state.cashInHand >= 0) ReceiveGreen else PayRed
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onAdjustCashClick,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Text("Adjust Cash")
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(state.strings.bankBalance, style = MaterialTheme.typography.labelLarge)
                            Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = InfoBlue, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = VyaparFormatters.formatAmount(state.bankBalance, sym, dec),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (state.bankBalance >= 0) InfoBlue else PayRed
                        )
                        if (state.settings.bankName.isNotBlank()) {
                            Text(
                                text = "${state.settings.bankName} ${state.settings.bankAccountNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onAdjustBankClick,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Text("Adjust Bank")
                        }
                    }
                }
            }
        }

        item(key = "cash_flow_title") {
            Text(text = "Cash & Bank Register (${cashFlowTx.size})", style = MaterialTheme.typography.titleMedium)
        }

        if (cashFlowTx.isEmpty()) {
            item(key = "empty_cash") {
                EmptySectionCard(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = "No cash or bank entries yet",
                    subtitle = "Cash & Bank payments, receipts, expenses, and adjustments appear here."
                )
            }
        } else {
            items(items = cashFlowTx, key = { it.id }) { tx ->
                TransactionCard(
                    tx = tx,
                    currencySymbol = sym,
                    decimalPlaces = dec,
                    datePattern = state.settings.dateFormat,
                    lang = state.lang,
                    onClick = { onViewTransaction(tx) },
                    onShareClick = {
                        shareOnWhatsApp(
                            context,
                            "${tx.resolvedType().label} ${tx.invoiceNumber}",
                            VyaparFormatters.buildInvoiceShareText(tx, state.settings)
                        )
                    },
                    onDeleteClick = { onDeleteTransaction(tx) }
                )
            }
        }
    }
}
