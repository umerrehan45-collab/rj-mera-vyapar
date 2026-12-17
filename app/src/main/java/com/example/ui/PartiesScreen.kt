package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PartyType
import com.example.data.TransactionType
import com.example.data.VyaparExtraConfig
import com.example.data.VyaparFormatters
import com.example.data.VyaparParty
import com.example.data.VyaparTransaction
import com.example.ui.theme.PayRed
import com.example.ui.theme.ReceiveGreen
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberContainer

@Composable
fun PartiesScreen(
    state: VyaparUiState.Success,
    selectedParty: VyaparParty?,
    isSaving: Boolean,
    onSelectParty: (VyaparParty?) -> Unit,
    onSaveParty: (
        partyId: String?, name: String, phone: String, email: String, gstin: String,
        tinNumber: String, partyGroup: String, address: String, shippingAddress: String,
        customField: String, type: PartyType, balance: Double, loyaltyPoints: Double, onDone: () -> Unit
    ) -> Unit,
    onDeleteParty: (String) -> Unit,
    onStartTransactionForParty: (TransactionType, VyaparParty) -> Unit,
    onViewTransaction: (VyaparTransaction) -> Unit,
    onDeleteTransaction: (VyaparTransaction) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPartySheet by remember { mutableStateOf(false) }
    var editingParty by remember { mutableStateOf<VyaparParty?>(null) }

    val liveSelectedParty = remember(selectedParty, state.parties) {
        selectedParty?.let { sel -> state.parties.firstOrNull { it.id == sel.id } ?: sel }
    }

    if (liveSelectedParty != null) {
        BackHandler { onSelectParty(null) }
        PartyDetailView(
            party = liveSelectedParty,
            transactions = state.transactions.filter { it.partyId == liveSelectedParty.id },
            state = state,
            onBack = { onSelectParty(null) },
            onEdit = {
                editingParty = liveSelectedParty
                showPartySheet = true
            },
            onDelete = { onDeleteParty(liveSelectedParty.id) },
            onActionTx = { txType -> onStartTransactionForParty(txType, liveSelectedParty) },
            onViewTransaction = onViewTransaction,
            onDeleteTransaction = onDeleteTransaction,
            modifier = modifier
        )
    } else {
        PartiesListView(
            state = state,
            onPartyClick = onSelectParty,
            onAddPartyClick = {
                editingParty = null
                showPartySheet = true
            },
            modifier = modifier
        )
    }

    if (showPartySheet) {
        AddEditPartySheet(
            editingParty = editingParty,
            currencySymbol = state.settings.currencySymbol,
            extra = state.extra,
            isSaving = isSaving,
            onDismiss = { showPartySheet = false },
            onSave = { name, phone, email, gstin, tin, group, addr, shipAddr, custom, type, balance, points ->
                onSaveParty(
                    editingParty?.id, name, phone, email, gstin, tin, group, addr, shipAddr, custom, type, balance, points
                ) { showPartySheet = false }
            }
        )
    }
}

@Composable
private fun PartiesListView(
    state: VyaparUiState.Success,
    onPartyClick: (VyaparParty) -> Unit,
    onAddPartyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces
    var query by remember { mutableStateOf("") }
    var balanceFilter by remember { mutableStateOf("ALL") }

    val filtered = remember(state.parties, query, balanceFilter) {
        state.parties.filter { p ->
            val matchesQ = query.isBlank() ||
                p.name.contains(query, ignoreCase = true) ||
                p.phone.contains(query, ignoreCase = true) ||
                p.partyGroup.contains(query, ignoreCase = true)
            val matchesFilter = when (balanceFilter) {
                "RECEIVE" -> p.balance > 0.01
                "PAY" -> p.balance < -0.01
                else -> true
            }
            matchesQ && matchesFilter
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "party_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${state.strings.parties} (${state.parties.size})",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (state.extra.invitePartiesEnabled) {
                            OutlinedButton(
                                onClick = {
                                    shareOnWhatsApp(
                                        context,
                                        "Join ${state.effectiveBusinessName}",
                                        "Assalam-o-Alaikum! You are invited to connect with *${state.effectiveBusinessName}* on RJ Mera Vyapar. Reply with your Name, Phone, Address & GSTIN/TIN to update your party profile."
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.PersonAdd, contentDescription = "Invite party", modifier = Modifier.size(18.dp))
                            }
                        }
                        Button(
                            onClick = onAddPartyClick,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("add_party_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(state.strings.addParty)
                        }
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search party name, phone, or group") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = balanceFilter == "ALL",
                        onClick = { balanceFilter = "ALL" },
                        label = { Text("All") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = balanceFilter == "RECEIVE",
                        onClick = { balanceFilter = "RECEIVE" },
                        label = { Text(state.strings.toReceive) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = balanceFilter == "PAY",
                        onClick = { balanceFilter = "PAY" },
                        label = { Text(state.strings.toPay) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "empty_parties") {
                EmptySectionCard(
                    icon = Icons.Rounded.People,
                    title = "No parties found",
                    subtitle = "Add your customers and suppliers to track bills, payments, loyalty points, and balances automatically.",
                    actionLabel = state.strings.addParty,
                    onActionClick = onAddPartyClick
                )
            }
        } else {
            items(items = filtered, key = { it.id }) { party ->
                PartyRowCard(
                    party = party,
                    currencySymbol = sym,
                    decimalPlaces = dec,
                    showLoyalty = state.extra.loyaltyPointsEnabled,
                    onClick = { onPartyClick(party) }
                )
            }
        }
    }
}

@Composable
fun PartyRowCard(
    party: VyaparParty,
    currencySymbol: String,
    decimalPlaces: Int,
    showLoyalty: Boolean,
    onClick: () -> Unit
) {
    val balanceColor = when {
        party.balance > 0.01 -> ReceiveGreen
        party.balance < -0.01 -> PayRed
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val balanceLabel = when {
        party.balance > 0.01 -> "To Receive"
        party.balance < -0.01 -> "To Pay"
        else -> "Settled"
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth().testTag("party_card_${party.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                Text(
                    text = party.name.firstOrNull()?.uppercase() ?: "P",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = party.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val sub = buildString {
                    append(party.resolvedType().label)
                    if (party.partyGroup.isNotBlank()) append(" • ${party.partyGroup}")
                    if (party.phone.isNotBlank()) append(" • ${party.phone}")
                }
                Text(
                    text = sub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (showLoyalty && party.loyaltyPoints > 0.1) {
                    Text(
                        text = "Loyalty: ${VyaparFormatters.formatQty(party.loyaltyPoints, 0)} pts",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmAmber
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = VyaparFormatters.formatAmount(kotlin.math.abs(party.balance), currencySymbol, decimalPlaces),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = balanceColor
                )
                Text(
                    text = balanceLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = balanceColor
                )
            }
        }
    }
}

@Composable
private fun PartyDetailView(
    party: VyaparParty,
    transactions: List<VyaparTransaction>,
    state: VyaparUiState.Success,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onActionTx: (TransactionType) -> Unit,
    onViewTransaction: (VyaparTransaction) -> Unit,
    onDeleteTransaction: (VyaparTransaction) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces
    var confirmDelete by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "party_detail_top") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Parties")
                    }
                    Text(
                        text = party.name,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit Party")
                    }
                    IconButton(onClick = { confirmDelete = true }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Party")
                    }
                }
            }
        }

        item(key = "party_summary_card") {
            val balColor = when {
                party.balance > 0.01 -> ReceiveGreen
                party.balance < -0.01 -> PayRed
                else -> MaterialTheme.colorScheme.onSurface
            }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = when {
                                party.balance > 0.01 -> "Receivable (To Receive)"
                                party.balance < -0.01 -> "Payable (To Pay)"
                                else -> "Account Settled"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (state.extra.loyaltyPointsEnabled) {
                            Surface(color = WarmAmberContainer, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "${VyaparFormatters.formatQty(party.loyaltyPoints, 0)} pts",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmAmber,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = VyaparFormatters.formatAmount(kotlin.math.abs(party.balance), sym, dec),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = balColor
                    )
                    if (party.phone.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(party.phone, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (party.partyGroup.isNotBlank()) Text("Group: ${party.partyGroup}", style = MaterialTheme.typography.bodySmall)
                    if (party.gstin.isNotBlank()) Text("GSTIN: ${party.gstin}", style = MaterialTheme.typography.bodySmall)
                    if (party.tinNumber.isNotBlank()) Text("TIN: ${party.tinNumber}", style = MaterialTheme.typography.bodySmall)
                    if (party.address.isNotBlank()) Text("Billing: ${party.address}", style = MaterialTheme.typography.bodySmall)
                    if (party.shippingAddress.isNotBlank()) Text("Shipping: ${party.shippingAddress}", style = MaterialTheme.typography.bodySmall)
                    if (party.customField.isNotBlank()) Text("Extra: ${party.customField}", style = MaterialTheme.typography.bodySmall)

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onActionTx(TransactionType.SALE) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text("+ Sale") }
                        OutlinedButton(
                            onClick = { onActionTx(TransactionType.PAYMENT_IN) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text("Pay-In") }
                        OutlinedButton(
                            onClick = { onActionTx(TransactionType.PAYMENT_OUT) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text("Pay-Out") }
                    }
                    OutlinedButton(
                        onClick = {
                            val statement = buildString {
                                appendLine("*${state.effectiveBusinessName} - Party Statement*")
                                appendLine("Party: ${party.name}")
                                appendLine("Current Balance: ${VyaparFormatters.formatAmount(party.balance, sym, dec)}")
                                transactions.take(10).forEach {
                                    appendLine("• ${it.resolvedType().shortLabel} #${it.invoiceNumber} (${VyaparFormatters.formatReadableDate(it.dateKey, state.settings.dateFormat)}): ${VyaparFormatters.formatAmount(it.totalAmount, sym, dec)}")
                                }
                            }
                            shareOnWhatsApp(context, "Ledger ${party.name}", statement)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(state.strings.shareWhatsApp)
                    }
                }
            }
        }

        item(key = "party_ledger_title") {
            Text(text = "Party Ledger (${transactions.size})", style = MaterialTheme.typography.titleMedium)
        }

        if (transactions.isEmpty()) {
            item(key = "party_no_tx") {
                EmptySectionCard(
                    icon = Icons.Rounded.People,
                    title = "No transactions with ${party.name}",
                    subtitle = "Create a Sale, Purchase, or Payment for this party."
                )
            }
        } else {
            items(items = transactions, key = { it.id }) { tx ->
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

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Move Party to Recycle Bin?") },
            text = { Text("${party.name} can be restored later from Utilities -> Recycle Bin.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDelete() }) {
                    Text("Move to Bin", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditPartySheet(
    editingParty: VyaparParty?,
    currencySymbol: String,
    extra: VyaparExtraConfig,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        name: String, phone: String, email: String, gstin: String,
        tinNumber: String, partyGroup: String, address: String,
        shippingAddress: String, customField: String, type: PartyType,
        balance: Double, loyaltyPoints: Double
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(editingParty) { mutableStateOf(editingParty?.name ?: "") }
    var phone by remember(editingParty) { mutableStateOf(editingParty?.phone ?: "") }
    var email by remember(editingParty) { mutableStateOf(editingParty?.email ?: "") }
    var gstin by remember(editingParty) { mutableStateOf(editingParty?.gstin ?: "") }
    var tinNumber by remember(editingParty) { mutableStateOf(editingParty?.tinNumber ?: "") }
    var partyGroup by remember(editingParty) { mutableStateOf(editingParty?.partyGroup ?: "") }
    var address by remember(editingParty) { mutableStateOf(editingParty?.address ?: "") }
    var shippingAddress by remember(editingParty) { mutableStateOf(editingParty?.shippingAddress ?: "") }
    var customField by remember(editingParty) { mutableStateOf(editingParty?.customField ?: "") }
    var partyType by remember(editingParty) { mutableStateOf(editingParty?.resolvedType() ?: PartyType.CUSTOMER) }
    var balanceText by remember(editingParty) {
        mutableStateOf(
            if (editingParty != null && kotlin.math.abs(editingParty.balance) > 0.0) {
                kotlin.math.abs(editingParty.balance).toString()
            } else ""
        )
    }
    var loyaltyText by remember(editingParty) {
        mutableStateOf(if ((editingParty?.loyaltyPoints ?: 0.0) > 0.0) editingParty?.loyaltyPoints?.toInt().toString() else "0")
    }
    var isToReceive by remember(editingParty) { mutableStateOf((editingParty?.balance ?: 0.0) >= 0.0) }
    var nameError by remember { mutableStateOf<String?>(null) }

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
                .padding(bottom = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (editingParty == null) "Add New Party" else "Edit Party",
                style = MaterialTheme.typography.headlineSmall
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PartyType.entries.forEach { t ->
                    FilterChip(
                        selected = partyType == t,
                        onClick = { partyType = t },
                        label = { Text(t.label) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(80); nameError = null },
                label = { Text("Party Name *") },
                isError = nameError != null,
                supportingText = nameError?.let { msg -> { Text(msg) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("party_name_input")
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it.take(24) },
                label = { Text("Phone Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = balanceText,
                    onValueChange = { balanceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Opening Bal ($currencySymbol)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterChip(
                        selected = isToReceive,
                        onClick = { isToReceive = true },
                        label = { Text("To Receive") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = !isToReceive,
                        onClick = { isToReceive = false },
                        label = { Text("To Pay") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            if (extra.partyGroupingEnabled) {
                OutlinedTextField(
                    value = partyGroup,
                    onValueChange = { partyGroup = it.take(40) },
                    label = { Text("Party Group (e.g. Wholesale, VIP)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = gstin,
                    onValueChange = { gstin = it.take(24) },
                    label = { Text("GSTIN") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                if (extra.partyTinEnabled) {
                    OutlinedTextField(
                        value = tinNumber,
                        onValueChange = { tinNumber = it.take(24) },
                        label = { Text("TIN Number") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it.take(80) },
                label = { Text("Email (Optional)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it.take(200) },
                label = { Text("Billing Address") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (extra.partyShippingEnabled) {
                OutlinedTextField(
                    value = shippingAddress,
                    onValueChange = { shippingAddress = it.take(200) },
                    label = { Text("Party Shipping Address") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (extra.partyAdditionalFieldsEnabled) {
                OutlinedTextField(
                    value = customField,
                    onValueChange = { customField = it.take(120) },
                    label = { Text("Additional Field (e.g. Route / Credit Limit)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (extra.loyaltyPointsEnabled) {
                OutlinedTextField(
                    value = loyaltyText,
                    onValueChange = { loyaltyText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Loyalty Points") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Button(
                onClick = {
                    if (name.trim().isEmpty()) {
                        nameError = "Please enter party name"
                    } else {
                        val absBal = balanceText.toDoubleOrNull() ?: 0.0
                        val signedBal = if (isToReceive) absBal else -absBal
                        onSave(
                            name, phone, email, gstin, tinNumber, partyGroup,
                            address, shippingAddress, customField, partyType, signedBal,
                            loyaltyText.toDoubleOrNull() ?: 0.0
                        )
                    }
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("save_party_button")
            ) {
                Text(if (isSaving) "Saving..." else "Save Party", fontWeight = FontWeight.Bold)
            }
        }
    }
}
