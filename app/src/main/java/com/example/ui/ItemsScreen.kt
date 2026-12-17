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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ItemType
import com.example.data.VyaparExtraConfig
import com.example.data.VyaparFormatters
import com.example.data.VyaparItem
import com.example.ui.theme.PayRed
import com.example.ui.theme.ReceiveGreen
import com.example.ui.theme.ReceiveGreenContainer
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberContainer

@Composable
fun ItemsScreen(
    state: VyaparUiState.Success,
    isSaving: Boolean,
    onSaveItem: (
        itemId: String?, name: String, itemType: ItemType, category: String,
        unit: String, hsnCode: String, barcode: String, salePrice: Double,
        wholesalePrice: Double, purchasePrice: Double, taxPercent: Double,
        stockQty: Double, minStockAlert: Double, partyRatesSummary: String,
        description: String, manufacturingNotes: String, customField: String, onDone: () -> Unit
    ) -> Unit,
    onAdjustStock: (itemId: String, deltaQty: Double) -> Unit,
    onDeleteItem: (itemId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces
    val extra = state.extra
    var query by remember { mutableStateOf("") }
    var lowStockOnly by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    var showSearchScanner by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<VyaparItem?>(null) }
    var deletingItem by remember { mutableStateOf<VyaparItem?>(null) }

    val categories = remember(state.items) {
        state.items.map { it.category.trim() }.filter { it.isNotEmpty() }.distinct().sorted()
    }

    val filtered = remember(state.items, query, lowStockOnly, selectedCategory) {
        state.items.filter { item ->
            val matchesQ = query.isBlank() ||
                item.name.contains(query, ignoreCase = true) ||
                item.hsnCode.contains(query, ignoreCase = true) ||
                item.barcode.contains(query, ignoreCase = true)
            val matchesLow = !lowStockOnly || item.lowStockAlertTriggered()
            val matchesCat = selectedCategory == null || item.category.equals(selectedCategory, ignoreCase = true)
            matchesQ && matchesLow && matchesCat
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "items_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${state.strings.stockItems} (${state.items.size})",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Stock Value: ${VyaparFormatters.formatAmount(state.totalStockValue, sym, dec)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { editingItem = null; showSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("add_item_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(state.strings.addItem)
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search name, barcode, or HSN") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (extra.barcodeScanEnabled) {
                            IconButton(onClick = { showSearchScanner = true }) {
                                Icon(Icons.Rounded.QrCodeScanner, contentDescription = "Scan barcode to search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !lowStockOnly && selectedCategory == null,
                        onClick = { lowStockOnly = false; selectedCategory = null },
                        label = { Text("All") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = lowStockOnly,
                        onClick = { lowStockOnly = !lowStockOnly },
                        label = { Text("Low Stock (${state.lowStockItems.size})") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    if (extra.itemCategoryEnabled) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                                label = { Text(cat) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "empty_items") {
                EmptySectionCard(
                    icon = Icons.Rounded.Inventory2,
                    title = "No items in stock",
                    subtitle = "Add products or services with sale, wholesale, purchase price, barcode, and stock quantity.",
                    actionLabel = state.strings.addItem,
                    onActionClick = { editingItem = null; showSheet = true }
                )
            }
        } else {
            items(items = filtered, key = { it.id }) { item ->
                ItemRowCard(
                    item = item,
                    currencySymbol = sym,
                    decimalPlaces = dec,
                    extra = extra,
                    onEditClick = { editingItem = item; showSheet = true },
                    onIncrement = { onAdjustStock(item.id, 1.0) },
                    onDecrement = { onAdjustStock(item.id, -1.0) },
                    onDeleteClick = { deletingItem = item }
                )
            }
        }
    }

    if (showSheet) {
        AddEditItemSheet(
            editingItem = editingItem,
            currencySymbol = sym,
            extra = extra,
            isSaving = isSaving,
            onDismiss = { showSheet = false },
            onSave = { name, iType, cat, unit, hsn, barcode, saleP, wholeP, purP, taxP, qty, minAlert, pRates, desc, mfg, custom ->
                onSaveItem(
                    editingItem?.id, name, iType, cat, unit, hsn, barcode,
                    saleP, wholeP, purP, taxP, qty, minAlert, pRates, desc, mfg, custom
                ) { showSheet = false }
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

    if (showSearchScanner) {
        BarcodeScannerDialog(
            title = "Scan Barcode to Search",
            onDismiss = { showSearchScanner = false },
            onBarcodeScanned = { scanned ->
                query = scanned
                showSearchScanner = false
            }
        )
    }
}

@Composable
fun ItemRowCard(
    item: VyaparItem,
    currencySymbol: String,
    decimalPlaces: Int,
    extra: VyaparExtraConfig,
    onEditClick: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isLow = item.lowStockAlertTriggered()
    Card(
        onClick = onEditClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth().testTag("item_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (item.category.isNotBlank()) {
                            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = item.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    val meta = buildString {
                        append("Sale: ${VyaparFormatters.formatAmount(item.salePrice, currencySymbol, decimalPlaces)}")
                        if (extra.wholesalePriceEnabled && item.wholesalePrice > 0.0) {
                            append(" • Whl: ${VyaparFormatters.formatAmount(item.wholesalePrice, currencySymbol, decimalPlaces)}")
                        }
                        if (extra.displayPurchasePrice) {
                            append(" • Buy: ${VyaparFormatters.formatAmount(item.purchasePrice, currencySymbol, decimalPlaces)}")
                        }
                        if (item.taxPercent > 0) append(" • Tax: ${VyaparFormatters.formatQty(item.taxPercent)}%")
                    }
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }

                if (item.resolvedItemType() == ItemType.PRODUCT && extra.stockMaintenanceEnabled) {
                    Surface(
                        color = if (isLow) WarmAmberContainer else ReceiveGreenContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${VyaparFormatters.formatQty(item.stockQty, extra.qtyDecimalPlaces)} ${item.unit}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isLow) WarmAmber else ReceiveGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = "Service",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isLow) "Low Stock Alert" else if (item.barcode.isNotBlank()) "Code: ${item.barcode}" else "Stock Value: ${VyaparFormatters.formatAmount(item.stockValue(), currencySymbol, decimalPlaces)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isLow) PayRed else MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (item.resolvedItemType() == ItemType.PRODUCT && extra.stockMaintenanceEnabled) {
                        IconButton(onClick = onDecrement) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease stock", modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onIncrement) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase stock", modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete item", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditItemSheet(
    editingItem: VyaparItem?,
    currencySymbol: String,
    extra: VyaparExtraConfig,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        name: String, itemType: ItemType, category: String, unit: String,
        hsn: String, barcode: String, salePrice: Double, wholesalePrice: Double,
        purchasePrice: Double, taxPercent: Double, stockQty: Double, minStockAlert: Double,
        partyRatesSummary: String, description: String, manufacturingNotes: String, customField: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(editingItem) { mutableStateOf(editingItem?.name ?: "") }
    var itemType by remember(editingItem) { mutableStateOf(editingItem?.resolvedItemType() ?: ItemType.PRODUCT) }
    var category by remember(editingItem) { mutableStateOf(editingItem?.category ?: "") }
    var unit by remember(editingItem) { mutableStateOf(editingItem?.unit ?: extra.defaultItemUnit.ifBlank { "Pcs" }) }
    var hsnCode by remember(editingItem) { mutableStateOf(editingItem?.hsnCode ?: "") }
    var barcode by remember(editingItem) { mutableStateOf(editingItem?.barcode ?: "") }
    var salePrice by remember(editingItem) { mutableStateOf(editingItem?.salePrice?.toString() ?: "") }
    var wholesalePrice by remember(editingItem) { mutableStateOf(editingItem?.wholesalePrice?.toString() ?: "") }
    var purchasePrice by remember(editingItem) { mutableStateOf(editingItem?.purchasePrice?.toString() ?: "") }
    var taxPercent by remember(editingItem, extra.defaultTaxRate) {
        mutableStateOf(
            editingItem?.taxPercent?.toString()
                ?: if (extra.defaultTaxRate > 0.0) VyaparFormatters.formatQty(extra.defaultTaxRate).replace(",", "") else "0"
        )
    }
    var stockQty by remember(editingItem) { mutableStateOf(editingItem?.stockQty?.toString() ?: "0") }
    var minAlert by remember(editingItem) { mutableStateOf(editingItem?.minStockAlert?.toString() ?: "5") }
    var partyRates by remember(editingItem) { mutableStateOf(editingItem?.partyRatesSummary ?: "") }
    var description by remember(editingItem) { mutableStateOf(editingItem?.description ?: "") }
    var manufacturingNotes by remember(editingItem) { mutableStateOf(editingItem?.manufacturingNotes ?: "") }
    var customField by remember(editingItem) { mutableStateOf(editingItem?.customField ?: "") }
    var nameError by remember { mutableStateOf<String?>(null) }
    var showBarcodeScanner by remember { mutableStateOf(false) }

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
                text = if (editingItem == null) "Add Item" else "Edit Item",
                style = MaterialTheme.typography.headlineSmall
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ItemType.entries.forEach { t ->
                    FilterChip(
                        selected = itemType == t,
                        onClick = { itemType = t },
                        label = { Text(t.label) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(100); nameError = null },
                label = { Text("Item Name *") },
                isError = nameError != null,
                supportingText = nameError?.let { msg -> { Text(msg) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("item_name_input")
            )

            if (extra.itemCategoryEnabled) {
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it.take(40) },
                    label = { Text("Item Category (e.g. Grocery, Electronics)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (extra.itemUnitsEnabled) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Pcs", "Kg", "Ltr", "Box", "Pack", "Dozen", "Bag", "Meter").forEach { u ->
                        FilterChip(
                            selected = unit == u,
                            onClick = { unit = u },
                            label = { Text(u) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = salePrice,
                    onValueChange = { salePrice = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Sale Price ($currencySymbol)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("item_sale_price_input")
                )
                OutlinedTextField(
                    value = purchasePrice,
                    onValueChange = { purchasePrice = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Purchase ($currencySymbol)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            if (extra.wholesalePriceEnabled) {
                OutlinedTextField(
                    value = wholesalePrice,
                    onValueChange = { wholesalePrice = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Wholesale Price ($currencySymbol)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (itemType == ItemType.PRODUCT && extra.stockMaintenanceEnabled) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stockQty,
                        onValueChange = { stockQty = it.filter { c -> c.isDigit() || c == '.' || c == '-' } },
                        label = { Text("Opening Stock") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minAlert,
                        onValueChange = { minAlert = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Low Stock Alert") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = taxPercent,
                    onValueChange = { taxPercent = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Tax %") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = hsnCode,
                    onValueChange = { hsnCode = it.take(20) },
                    label = { Text("HSN / Code") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            if (extra.barcodeScanEnabled) {
                OutlinedTextField(
                    value = barcode,
                    onValueChange = { barcode = it.take(48) },
                    label = { Text("Barcode / SKU") },
                    trailingIcon = {
                        IconButton(onClick = { showBarcodeScanner = true }) {
                            Icon(Icons.Rounded.QrCodeScanner, contentDescription = "Scan item barcode")
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (extra.partyWiseRateEnabled) {
                OutlinedTextField(
                    value = partyRates,
                    onValueChange = { partyRates = it.take(300) },
                    label = { Text("Party-wise Rates (e.g. Ali:450, Raza:420)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (extra.manufacturingEnabled && itemType == ItemType.PRODUCT) {
                OutlinedTextField(
                    value = manufacturingNotes,
                    onValueChange = { manufacturingNotes = it.take(250) },
                    label = { Text("Manufacturing / Raw Material Notes") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (extra.itemDescriptionEnabled) {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(250) },
                    label = { Text("Item Description") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (extra.itemAdditionalFieldsEnabled) {
                OutlinedTextField(
                    value = customField,
                    onValueChange = { customField = it.take(120) },
                    label = { Text("Additional Item Field (Batch / Size / Color)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Button(
                onClick = {
                    if (name.trim().isEmpty()) {
                        nameError = "Please enter item name"
                    } else {
                        onSave(
                            name, itemType, category, unit, hsnCode, barcode,
                            salePrice.toDoubleOrNull() ?: 0.0,
                            wholesalePrice.toDoubleOrNull() ?: 0.0,
                            purchasePrice.toDoubleOrNull() ?: 0.0,
                            taxPercent.toDoubleOrNull() ?: 0.0,
                            stockQty.toDoubleOrNull() ?: 0.0,
                            minAlert.toDoubleOrNull() ?: 5.0,
                            partyRates, description, manufacturingNotes, customField
                        )
                    }
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("save_item_button")
            ) {
                Text(if (isSaving) "Saving..." else "Save Item", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showBarcodeScanner) {
        BarcodeScannerDialog(
            title = "Scan Item Barcode",
            onDismiss = { showBarcodeScanner = false },
            onBarcodeScanned = { scanned ->
                barcode = scanned.take(48)
                showBarcodeScanner = false
            }
        )
    }
}
