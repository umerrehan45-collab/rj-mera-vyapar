package com.example.ui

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ItemType
import com.example.data.PartyType
import com.example.data.TransactionType
import com.example.data.VyaparFormatters
import com.example.data.VyaparItem
import com.example.data.VyaparParty
import com.example.data.VyaparTransaction
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoBlueContainer
import com.example.ui.theme.PayRed
import com.example.ui.theme.PayRedContainer
import com.example.ui.theme.ReceiveGreen
import com.example.ui.theme.ReceiveGreenContainer
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberContainer

private enum class ClassicHomeTab(val label: String, val urLabel: String) {
    PARTIES("Parties", "پارٹیاں"),
    TRANSACTIONS("Transactions", "لین دین"),
    ITEMS("Items", "آئٹمز")
}

@Composable
fun ClassicVyaparHomeScreen(
    state: VyaparUiState.Success,
    isSaving: Boolean,
    onQuickTransaction: (TransactionType) -> Unit,
    onSelectParty: (VyaparParty) -> Unit,
    onSaveParty: (
        partyId: String?, name: String, phone: String, email: String, gstin: String,
        tinNumber: String, partyGroup: String, address: String, shippingAddress: String,
        customField: String, type: PartyType, balance: Double, loyaltyPoints: Double, onDone: () -> Unit
    ) -> Unit,
    onSaveItem: (
        itemId: String?, name: String, itemType: ItemType, category: String,
        unit: String, hsnCode: String, barcode: String, salePrice: Double,
        wholesalePrice: Double, purchasePrice: Double, taxPercent: Double,
        stockQty: Double, minStockAlert: Double, partyRatesSummary: String,
        description: String, manufacturingNotes: String, customField: String, onDone: () -> Unit
    ) -> Unit,
    onAdjustStock: (itemId: String, deltaQty: Double) -> Unit,
    onDeleteItem: (itemId: String) -> Unit,
    onViewTransaction: (VyaparTransaction) -> Unit,
    onDeleteTransaction: (VyaparTransaction) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces
    val lang = state.lang
    val s = state.strings

    var selectedTab by remember { mutableStateOf(ClassicHomeTab.PARTIES) }
    var partyQuery by remember { mutableStateOf("") }
    var partyBalFilter by remember { mutableStateOf("ALL") }
    var txQuery by remember { mutableStateOf("") }
    var txTypeFilter by remember { mutableStateOf<TransactionType?>(null) }
    var itemQuery by remember { mutableStateOf("") }
    var lowStockOnly by remember { mutableStateOf(false) }

    var showPartySheet by remember { mutableStateOf(false) }
    var editingParty by remember { mutableStateOf<VyaparParty?>(null) }
    var showItemSheet by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<VyaparItem?>(null) }
    var deletingItem by remember { mutableStateOf<VyaparItem?>(null) }
    var showBarcodeScanner by remember { mutableStateOf(false) }

    val isSkyTheme = state.extra.resolvedHomeStyle() == "SKY_LEDGER"
    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val listCanvasBg = when {
        isSkyTheme -> Color.Transparent
        isLight -> Color(0xFFF1F3F6)
        else -> MaterialTheme.colorScheme.background
    }
    val activePillBg = if (isLight) Color(0xFFFDECEF) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    val activePillBorder = Color(0xFFD92D46)
    val newActionPillBg = when {
        isSkyTheme -> if (isLight) Color.White else MaterialTheme.colorScheme.surface
        isLight -> Color(0xFFEAF4FF)
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
    val newActionBlue = if (isLight) Color(0xFF0077D4) else MaterialTheme.colorScheme.secondary
    val newActionTextColor = if (isSkyTheme) MaterialTheme.colorScheme.onSurface else newActionBlue

    val filteredParties = remember(state.parties, partyQuery, partyBalFilter) {
        state.parties.filter { p ->
            val matchesQ = partyQuery.isBlank() ||
                p.name.contains(partyQuery, ignoreCase = true) ||
                p.phone.contains(partyQuery, ignoreCase = true) ||
                p.partyGroup.contains(partyQuery, ignoreCase = true)
            val matchesF = when (partyBalFilter) {
                "RECEIVE" -> p.balance > 0.01
                "PAY" -> p.balance < -0.01
                else -> true
            }
            matchesQ && matchesF
        }
    }

    val filteredTx = remember(state.transactions, txQuery, txTypeFilter) {
        state.transactions.filter { tx ->
            val matchesT = txTypeFilter == null || tx.resolvedType() == txTypeFilter
            val q = txQuery.trim()
            val matchesQ = q.isEmpty() ||
                tx.partyName.contains(q, ignoreCase = true) ||
                tx.invoiceNumber.contains(q, ignoreCase = true)
            matchesT && matchesQ
        }
    }

    val filteredItems = remember(state.items, itemQuery, lowStockOnly) {
        state.items.filter { item ->
            val matchesQ = itemQuery.isBlank() ||
                item.name.contains(itemQuery, ignoreCase = true) ||
                item.hsnCode.contains(itemQuery, ignoreCase = true) ||
                item.barcode.contains(itemQuery, ignoreCase = true)
            val matchesL = !lowStockOnly || item.lowStockAlertTriggered()
            matchesQ && matchesL
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(listCanvasBg)
    ) {
        // Top control & pill segment strip matching the Vyapar Home screenshot
        Surface(
            color = if (isSkyTheme) Color.Transparent else MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClassicHomeTab.entries.forEach { tab ->
                        val selected = selectedTab == tab
                        Surface(
                            onClick = { selectedTab = tab },
                            shape = RoundedCornerShape(50),
                            color = if (selected) activePillBg else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) activePillBorder else MaterialTheme.colorScheme.outline.copy(alpha = if (isSkyTheme) 0.18f else 0.38f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("home_pill_${tab.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = if (s.isUrdu) tab.urLabel else tab.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (isSkyTheme) {
                    val receiveWholeDecimals = if (state.totalToReceive % 1.0 == 0.0) 0 else dec
                    val payWholeDecimals = if (state.totalToPay % 1.0 == 0.0) 0 else dec
                    val receiveCardBg = if (isLight) Color(0xFFCEFAD8) else ReceiveGreenContainer.copy(alpha = 0.35f)
                    val payCardBg = if (isLight) Color(0xFFFCD6DD) else PayRedContainer.copy(alpha = 0.35f)
                    val receiveTextColor = if (isLight) Color(0xFF15803D) else ReceiveGreen
                    val payTextColor = if (isLight) Color(0xFFC81E3A) else PayRed

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = {
                                selectedTab = ClassicHomeTab.PARTIES
                                partyBalFilter = if (partyBalFilter == "RECEIVE") "ALL" else "RECEIVE"
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = receiveCardBg,
                            border = BorderStroke(
                                width = if (partyBalFilter == "RECEIVE") 2.dp else 1.dp,
                                color = Color(0xFF22A947)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("sky_to_receive_card")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 8.dp)
                            ) {
                                Text(
                                    text = s.toReceive,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = receiveTextColor
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = VyaparFormatters.formatAmount(state.totalToReceive, sym, receiveWholeDecimals),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = receiveTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                selectedTab = ClassicHomeTab.PARTIES
                                partyBalFilter = if (partyBalFilter == "PAY") "ALL" else "PAY"
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = payCardBg,
                            border = BorderStroke(
                                width = if (partyBalFilter == "PAY") 2.dp else 1.dp,
                                color = Color(0xFFE11D48)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("sky_to_pay_card")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 8.dp)
                            ) {
                                Text(
                                    text = s.toPay,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = payTextColor
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = VyaparFormatters.formatAmount(state.totalToPay, sym, payWholeDecimals),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = payTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Sub-action bar row (+ New Party / + Add Sale / + New Item)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (selectedTab) {
                        ClassicHomeTab.PARTIES -> {
                            if (state.parties.isNotEmpty() && !isSkyTheme) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = "${s.toReceive}: ${VyaparFormatters.formatAmount(state.totalToReceive, sym, dec)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ReceiveGreen
                                    )
                                    Text(
                                        text = "${s.toPay}: ${VyaparFormatters.formatAmount(state.totalToPay, sym, dec)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = PayRed
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.width(1.dp))
                            }
                            Surface(
                                onClick = { editingParty = null; showPartySheet = true },
                                shape = RoundedCornerShape(50),
                                color = newActionPillBg,
                                shadowElevation = if (isSkyTheme) 1.dp else 0.dp,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("classic_new_party_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = newActionBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (s.isUrdu) "نئی پارٹی" else "New Party",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = newActionTextColor
                                    )
                                }
                            }
                        }

                        ClassicHomeTab.TRANSACTIONS -> {
                            Text(
                                text = "${state.transactions.size} ${if (s.isUrdu) "انٹریز" else "Transactions"}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                onClick = { onQuickTransaction(TransactionType.SALE) },
                                shape = RoundedCornerShape(50),
                                color = newActionPillBg,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("classic_new_sale_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = newActionBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (s.isUrdu) "نیا بل" else "New Sale",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = newActionTextColor
                                    )
                                }
                            }
                        }

                        ClassicHomeTab.ITEMS -> {
                            Text(
                                text = if (state.items.isNotEmpty()) {
                                    "Stock: ${VyaparFormatters.formatAmount(state.totalStockValue, sym, dec)}"
                                } else "",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                onClick = { editingItem = null; showItemSheet = true },
                                shape = RoundedCornerShape(50),
                                color = newActionPillBg,
                                shadowElevation = if (isSkyTheme) 1.dp else 0.dp,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("classic_new_item_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = newActionBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (s.isUrdu) "نیا آئٹم" else "New Item",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = newActionTextColor
                                    )
                                }
                            }
                        }
                    }
                }
                if (!isSkyTheme) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                }
            }
        }

        // Main Tab Content
        when (selectedTab) {
            ClassicHomeTab.PARTIES -> {
                if (state.parties.isEmpty()) {
                    // Exact centered empty state
                    Surface(
                        color = if (isSkyTheme) Color.Transparent else MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 42.dp)
                        ) {
                            AddPartiesIllustration()
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (s.isUrdu) "پارٹیاں شامل کریں" else "Add Parties",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (s.isUrdu) "اپنے کاروبار کے گاہک اور سپلائرز شامل کریں" else "Add customers (parties) of your business",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 100.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(key = "classic_party_filters") {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = partyQuery,
                                    onValueChange = { partyQuery = it },
                                    placeholder = { Text("Search party name, phone, or group") },
                                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = partyBalFilter == "ALL",
                                        onClick = { partyBalFilter = "ALL" },
                                        label = { Text("All (${state.parties.size})") },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                    FilterChip(
                                        selected = partyBalFilter == "RECEIVE",
                                        onClick = { partyBalFilter = "RECEIVE" },
                                        label = { Text(s.toReceive) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                    FilterChip(
                                        selected = partyBalFilter == "PAY",
                                        onClick = { partyBalFilter = "PAY" },
                                        label = { Text(s.toPay) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                        }
                        items(items = filteredParties, key = { it.id }) { party ->
                            PartyRowCard(
                                party = party,
                                currencySymbol = sym,
                                decimalPlaces = dec,
                                showLoyalty = state.extra.loyaltyPointsEnabled,
                                onClick = { onSelectParty(party) }
                            )
                        }
                    }
                }
            }

            ClassicHomeTab.TRANSACTIONS -> {
                if (state.transactions.isEmpty()) {
                    Surface(
                        color = if (isSkyTheme) Color.Transparent else MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 42.dp)
                        ) {
                            AddPartiesIllustration()
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (s.isUrdu) "کوئی لین دین نہیں ہے" else "Add Transactions",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (s.isUrdu) "سیل، پرچیز یا پیمنٹ انٹری بنائیں" else "Record sales, purchases, and payments",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 100.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(key = "classic_tx_filters") {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = txQuery,
                                    onValueChange = { txQuery = it },
                                    placeholder = { Text(s.searchTxHint) },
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
                                        selected = txTypeFilter == null,
                                        onClick = { txTypeFilter = null },
                                        label = { Text(if (s.isUrdu) "سب" else "All") },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                    listOf(
                                        TransactionType.SALE,
                                        TransactionType.PURCHASE,
                                        TransactionType.PAYMENT_IN,
                                        TransactionType.PAYMENT_OUT,
                                        TransactionType.EXPENSE,
                                        TransactionType.ESTIMATE
                                    ).forEach { type ->
                                        FilterChip(
                                            selected = txTypeFilter == type,
                                            onClick = { txTypeFilter = if (txTypeFilter == type) null else type },
                                            label = { Text(type.displayShort(lang)) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                            }
                        }
                        items(items = filteredTx, key = { it.id }) { tx ->
                            TransactionCard(
                                tx = tx,
                                currencySymbol = sym,
                                decimalPlaces = dec,
                                datePattern = state.settings.dateFormat,
                                lang = lang,
                                onClick = { onViewTransaction(tx) },
                                onShareClick = {
                                    shareOnWhatsApp(
                                        context = context,
                                        subject = "${tx.resolvedType().label} ${tx.invoiceNumber}",
                                        body = VyaparFormatters.buildInvoiceShareText(tx, state.settings)
                                    )
                                },
                                onDeleteClick = { onDeleteTransaction(tx) }
                            )
                        }
                    }
                }
            }

            ClassicHomeTab.ITEMS -> {
                if (state.items.isEmpty()) {
                    Surface(
                        color = if (isSkyTheme) Color.Transparent else MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 42.dp)
                        ) {
                            AddPartiesIllustration()
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (s.isUrdu) "آئٹمز شامل کریں" else "Add Items",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (s.isUrdu) "اپنے کاروبار کے پروڈکٹس اور سروسز شامل کریں" else "Add products or services of your business",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 100.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(key = "classic_item_filters") {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = itemQuery,
                                    onValueChange = { itemQuery = it },
                                    placeholder = { Text("Search name, barcode, or HSN") },
                                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                    trailingIcon = {
                                        if (state.extra.barcodeScanEnabled) {
                                            IconButton(onClick = { showBarcodeScanner = true }) {
                                                Icon(Icons.Rounded.QrCodeScanner, contentDescription = "Scan barcode")
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = !lowStockOnly,
                                        onClick = { lowStockOnly = false },
                                        label = { Text("All (${state.items.size})") },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                    FilterChip(
                                        selected = lowStockOnly,
                                        onClick = { lowStockOnly = !lowStockOnly },
                                        label = { Text("Low Stock (${state.lowStockItems.size})") },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                        }
                        items(items = filteredItems, key = { it.id }) { item ->
                            ItemRowCard(
                                item = item,
                                currencySymbol = sym,
                                decimalPlaces = dec,
                                extra = state.extra,
                                onEditClick = { editingItem = item; showItemSheet = true },
                                onIncrement = { onAdjustStock(item.id, 1.0) },
                                onDecrement = { onAdjustStock(item.id, -1.0) },
                                onDeleteClick = { deletingItem = item }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPartySheet) {
        AddEditPartySheet(
            editingParty = editingParty,
            currencySymbol = sym,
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

    if (showItemSheet) {
        AddEditItemSheet(
            editingItem = editingItem,
            currencySymbol = sym,
            extra = state.extra,
            isSaving = isSaving,
            onDismiss = { showItemSheet = false },
            onSave = { name, iType, cat, unit, hsn, barcode, saleP, wholeP, purP, taxP, qty, minAlert, pRates, desc, mfg, custom ->
                onSaveItem(
                    editingItem?.id, name, iType, cat, unit, hsn, barcode,
                    saleP, wholeP, purP, taxP, qty, minAlert, pRates, desc, mfg, custom
                ) { showItemSheet = false }
            }
        )
    }

    deletingItem?.let { item ->
        AlertDialog(
            onDismissRequest = { deletingItem = null },
            title = { Text("Move Item to Recycle Bin?") },
            text = { Text("'${item.name}' can be restored from Utilities -> Recycle Bin.") },
            confirmButton = {
                TextButton(onClick = { deletingItem = null; onDeleteItem(item.id) }) {
                    Text("Move to Bin", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingItem = null }) { Text("Cancel") }
            }
        )
    }

    if (showBarcodeScanner) {
        BarcodeScannerDialog(
            title = "Scan Barcode to Search",
            onDismiss = { showBarcodeScanner = false },
            onBarcodeScanned = { scanned ->
                itemQuery = scanned
                showBarcodeScanner = false
            }
        )
    }
}

@Composable
private fun AddPartiesIllustration() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MiniCardIllustrationChip(
            badgeColor = Color(0xFF7CB8A8),
            barTopColor = Color(0xFF88C3B4),
            barBottomColor = Color(0xFFD6ECE6)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MiniCardIllustrationChip(
                badgeColor = Color(0xFFEBC678),
                barTopColor = Color(0xFFF0D088),
                barBottomColor = Color(0xFFF9EED2)
            )
            MiniCardIllustrationChip(
                badgeColor = Color(0xFFF1736C),
                barTopColor = Color(0xFFF4847E),
                barBottomColor = Color(0xFFFCD8D6)
            )
        }
    }
}

@Composable
private fun MiniCardIllustrationChip(
    badgeColor: Color,
    barTopColor: Color,
    barBottomColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(width = 30.dp, height = 22.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(badgeColor)
        ) {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(barTopColor)
            )
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(barBottomColor)
            )
        }
    }
}

@Composable
fun HomeDashboardScreen(
    state: VyaparUiState.Success,
    onQuickTransaction: (TransactionType) -> Unit,
    onNavigate: (VyaparDestination) -> Unit,
    onEditBusinessName: () -> Unit,
    onViewTransaction: (VyaparTransaction) -> Unit,
    onDeleteTransaction: (VyaparTransaction) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces
    val lang = state.lang
    val s = state.strings
    var selectedFilter by remember { mutableStateOf<TransactionType?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredTx = remember(state.transactions, selectedFilter, searchQuery) {
        state.transactions.filter { tx ->
            val matchesType = selectedFilter == null || tx.resolvedType() == selectedFilter
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                tx.partyName.contains(q, ignoreCase = true) ||
                tx.invoiceNumber.contains(q, ignoreCase = true)
            matchesType && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 0. Enter Business Name / Switch Company Strip
        item(key = "business_name_strip") {
            Surface(
                onClick = onEditBusinessName,
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth().testTag("home_business_name_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Business,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = state.effectiveBusinessName.ifBlank { s.enterBusinessName },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${s.enterBusinessName} • ${state.allCompanies.size.coerceAtLeast(1)} firm(s)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButtonLabel(
                            icon = Icons.Rounded.SwapHoriz,
                            label = if (s.isUrdu) "بدلیں" else "Switch",
                            onClick = { onNavigate(VyaparDestination.COMPANIES) }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = s.enterBusinessName,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // 1. Vyapar Dual Balance Strip: To Receive (Green) / To Pay (Pink/Red)
        item(key = "kpi_balances") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BalanceSummaryCard(
                    title = s.toReceive,
                    amountText = VyaparFormatters.formatAmount(state.totalToReceive, sym, dec),
                    subtitle = s.fromCustomers,
                    accentColor = ReceiveGreen,
                    containerColor = ReceiveGreenContainer,
                    onClick = { onNavigate(VyaparDestination.PARTIES) },
                    modifier = Modifier.weight(1f)
                )
                BalanceSummaryCard(
                    title = s.toPay,
                    amountText = VyaparFormatters.formatAmount(state.totalToPay, sym, dec),
                    subtitle = s.toSuppliers,
                    accentColor = PayRed,
                    containerColor = PayRedContainer,
                    onClick = { onNavigate(VyaparDestination.PARTIES) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 2. Primary Vyapar List Shortcuts: Sale list, Purchase List, Stock Items, Parties
        item(key = "home_four_tiles") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeDirectoryTile(
                    icon = Icons.Rounded.PointOfSale,
                    title = s.saleList,
                    value = VyaparFormatters.formatAmount(state.totalSaleAll, sym, dec),
                    accent = ReceiveGreen,
                    bg = ReceiveGreenContainer,
                    onClick = { onNavigate(VyaparDestination.SALE) },
                    modifier = Modifier.weight(1f)
                )
                HomeDirectoryTile(
                    icon = Icons.Rounded.ShoppingBag,
                    title = s.purchaseList,
                    value = VyaparFormatters.formatAmount(state.totalPurchaseAll, sym, dec),
                    accent = PayRed,
                    bg = PayRedContainer,
                    onClick = { onNavigate(VyaparDestination.PURCHASE) },
                    modifier = Modifier.weight(1f)
                )
                HomeDirectoryTile(
                    icon = Icons.Rounded.Inventory2,
                    title = s.stockItems,
                    value = "${state.items.size}",
                    accent = WarmAmber,
                    bg = WarmAmberContainer,
                    onClick = { onNavigate(VyaparDestination.ITEMS) },
                    modifier = Modifier.weight(1f)
                )
                HomeDirectoryTile(
                    icon = Icons.Rounded.People,
                    title = s.parties,
                    value = "${state.parties.size}",
                    accent = InfoBlue,
                    bg = InfoBlueContainer,
                    onClick = { onNavigate(VyaparDestination.PARTIES) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Cash, Bank & Online Store Snapshot
        item(key = "kpi_cash_bank") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniMetricCard(
                    label = s.cashInHand,
                    value = VyaparFormatters.formatAmount(state.cashInHand, sym, dec),
                    accent = ReceiveGreen,
                    onClick = { onNavigate(VyaparDestination.CASH_BANK) },
                    modifier = Modifier.weight(1f)
                )
                MiniMetricCard(
                    label = s.bankBalance,
                    value = VyaparFormatters.formatAmount(state.bankBalance, sym, dec),
                    accent = InfoBlue,
                    onClick = { onNavigate(VyaparDestination.CASH_BANK) },
                    modifier = Modifier.weight(1f)
                )
                MiniMetricCard(
                    label = s.onlineStore,
                    value = if (state.extra.onlineStoreEnabled) "LIVE" else "OFF",
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = { onNavigate(VyaparDestination.ONLINE_STORE) },
                    modifier = Modifier.weight(0.8f)
                )
            }
        }

        // Low stock alert banner
        if (state.lowStockItems.isNotEmpty()) {
            item(key = "low_stock_alert") {
                Surface(
                    onClick = { onNavigate(VyaparDestination.ITEMS) },
                    color = WarmAmberContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = "Low stock alert",
                            tint = WarmAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${state.lowStockItems.size} ${s.lowStockAlert}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF5A3700)
                        )
                    }
                }
            }
        }

        // 4. Quick Links Strip (Orders, Estimates, Challan, Expenses, Other Income, Reports)
        item(key = "quick_actions") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (state.extra.estimateEnabled || state.extra.salePurchaseOrderEnabled) {
                        QuickPillAction(Icons.AutoMirrored.Rounded.Assignment, s.ordersEstimates) {
                            onNavigate(VyaparDestination.ORDERS_ESTIMATES)
                        }
                    }
                    if (state.extra.deliveryChallanEnabled || state.extra.goodsReturnOnChallanEnabled) {
                        QuickPillAction(Icons.Rounded.Storefront, s.deliveryChallan) {
                            onNavigate(VyaparDestination.CHALLAN_RETURNS)
                        }
                    }
                    QuickPillAction(Icons.Rounded.BarChart, if (s.isUrdu) "سیل رپورٹ" else "Sale Report") {
                        onNavigate(VyaparDestination.REPORTS)
                    }
                    QuickPillAction(Icons.AutoMirrored.Rounded.ReceiptLong, s.expenses) {
                        onQuickTransaction(TransactionType.EXPENSE)
                    }
                    if (state.extra.otherIncomeEnabled) {
                        QuickPillAction(Icons.Rounded.AccountBalanceWallet, s.otherIncome) {
                            onQuickTransaction(TransactionType.OTHER_INCOME)
                        }
                    }
                    QuickPillAction(Icons.Rounded.Backup, s.backupRestore) {
                        onNavigate(VyaparDestination.BACKUP_RESTORE)
                    }
                }
            }
        }

        // 5. Transaction Details Header + Search & Filter
        item(key = "tx_header") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.transactionDetails,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${filteredTx.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(s.searchTxHint) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedFilter == null,
                        onClick = { selectedFilter = null },
                        label = { Text(if (s.isUrdu) "سب" else "All") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    listOf(
                        TransactionType.SALE,
                        TransactionType.PURCHASE,
                        TransactionType.PAYMENT_IN,
                        TransactionType.PAYMENT_OUT,
                        TransactionType.EXPENSE,
                        TransactionType.ESTIMATE,
                        TransactionType.SALE_ORDER
                    ).forEach { type ->
                        FilterChip(
                            selected = selectedFilter == type,
                            onClick = { selectedFilter = if (selectedFilter == type) null else type },
                            label = { Text(type.displayShort(lang)) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }
        }

        if (filteredTx.isEmpty()) {
            item(key = "empty_home_tx") {
                EmptySectionCard(
                    icon = Icons.AutoMirrored.Rounded.Assignment,
                    title = if (s.isUrdu) "ابھی کوئی بل نہیں ہے" else "No transactions yet",
                    subtitle = if (s.isUrdu) "نیچے Sale یا + بٹن دبائیں اور اپنا پہلا بل بنائیں" else "Tap Sale, Purchase, or + below to create your first bill or entry.",
                    actionLabel = s.addSale,
                    onActionClick = { onQuickTransaction(TransactionType.SALE) }
                )
            }
        } else {
            items(items = filteredTx, key = { it.id }) { tx ->
                TransactionCard(
                    tx = tx,
                    currencySymbol = sym,
                    decimalPlaces = dec,
                    datePattern = state.settings.dateFormat,
                    lang = lang,
                    onClick = { onViewTransaction(tx) },
                    onShareClick = {
                        shareOnWhatsApp(
                            context = context,
                            subject = "${tx.resolvedType().label} ${tx.invoiceNumber}",
                            body = VyaparFormatters.buildInvoiceShareText(tx, state.settings)
                        )
                    },
                    onDeleteClick = { onDeleteTransaction(tx) }
                )
            }
        }
    }
}

@Composable
private fun IconButtonLabel(icon: ImageVector, label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
            Spacer(modifier = Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
    }
}

@Composable
private fun BalanceSummaryCard(
    title: String,
    amountText: String,
    subtitle: String,
    accentColor: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = amountText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun HomeDirectoryTile(
    icon: ImageVector,
    title: String,
    value: String,
    accent: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(bg)
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MiniMetricCard(
    label: String,
    value: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickPillAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}
