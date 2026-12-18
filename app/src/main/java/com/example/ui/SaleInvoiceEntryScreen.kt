package com.example.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.PaymentAccount
import com.example.data.PaymentMode
import com.example.data.TransactionType
import com.example.data.VyaparFormatters
import com.example.data.VyaparItem
import com.example.data.VyaparLineItem
import com.example.data.VyaparParty
import com.example.data.VyaparTransaction
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

private val VyaparBlue = Color(0xFF0077E6)
private val VyaparGreen = Color(0xFF00B569)
private val VyaparRed = Color(0xFFE01E37)
private val OutlineBorderColor = Color(0xFFD1D5DB)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaleInvoiceEntryScreen(
    initialType: TransactionType = TransactionType.SALE,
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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces
    val extra = state.extra

    var txType by remember(initialType) { mutableStateOf(initialType) }
    var invoiceNumber by remember(txType) { mutableStateOf(state.nextInvoiceNumber(txType)) }
    var selectedDateKey by remember { mutableStateOf(VyaparFormatters.todayDateKey()) }

    var selectedParty by remember(preselectedParty) { mutableStateOf(preselectedParty) }
    var customerName by remember(preselectedParty) {
        mutableStateOf(preselectedParty?.name ?: "")
    }

    // Toggle Credit / Cash
    var isCreditSelected by remember {
        mutableStateOf(!extra.cashSaleDefault)
    }

    val lineItems = remember { mutableStateListOf<VyaparLineItem>() }

    var showAddItemDialog by remember { mutableStateOf(false) }
    var editingLineItemIndex by remember { mutableStateOf<Int?>(null) }
    var showCustomerPicker by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showChargesDialog by remember { mutableStateOf(false) }
    var showInvoiceNumberDialog by remember { mutableStateOf(false) }

    // Optional fields configured via Settings / ₹ button
    var discountAmount by remember { mutableDoubleStateOf(0.0) }
    var additionalCharges by remember { mutableDoubleStateOf(0.0) }
    var taxAmount by remember { mutableDoubleStateOf(0.0) }
    var dueDate by remember { mutableStateOf("") }
    var paymentTerms by remember { mutableStateOf("") }
    var poNumber by remember { mutableStateOf("") }
    var transportDetails by remember { mutableStateOf("") }
    var additionalField by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var directAmountText by remember { mutableStateOf("") }
    var showDirectAmountDialog by remember { mutableStateOf(false) }

    val itemsSubtotal = lineItems.sumOf { it.qty * it.rate }
    val directSubtotal = directAmountText.toDoubleOrNull() ?: 0.0
    val computedSubtotal = if (lineItems.isNotEmpty()) itemsSubtotal else directSubtotal
    val computedTotal = (computedSubtotal - discountAmount + taxAmount + additionalCharges).coerceAtLeast(0.0)

    val paymentMode = if (isCreditSelected) PaymentMode.CREDIT else PaymentMode.CASH
    val paymentAccount = PaymentAccount.CASH

    fun validateAndSubmit(stayForNew: Boolean = false, shareAfterSave: Boolean = false) {
        val trimmedCustomer = customerName.trim()
        if (trimmedCustomer.isBlank()) {
            scope.launch { snackbarHostState.showSnackbar("Customer name is required") }
            return
        }
        if (lineItems.isEmpty() && computedTotal <= 0.0) {
            scope.launch { snackbarHostState.showSnackbar("Please add at least 1 item or enter total amount") }
            return
        }

        val effectivePaid = if (isCreditSelected) 0.0 else computedTotal
        val finalLineItems = if (lineItems.isNotEmpty()) {
            lineItems.toList()
        } else {
            listOf(
                VyaparLineItem(
                    itemName = "General Sale",
                    unit = extra.defaultItemUnit.ifBlank { "Pcs" },
                    qty = 1.0,
                    rate = computedSubtotal,
                    lineTotal = computedSubtotal
                )
            )
        }

        onSubmit(
            txType,
            invoiceNumber.ifBlank { state.nextInvoiceNumber(txType) },
            selectedParty?.id ?: "",
            trimmedCustomer,
            selectedDateKey,
            dueDate,
            paymentTerms,
            paymentMode,
            paymentAccount,
            poNumber,
            transportDetails,
            additionalField,
            "",
            true,
            computedSubtotal,
            discountAmount,
            taxAmount,
            additionalCharges,
            computedTotal,
            effectivePaid,
            notes,
            finalLineItems
        )

        if (shareAfterSave) {
            val shareText = buildString {
                appendLine("*${state.effectiveBusinessName}*")
                appendLine("Sale Invoice: $invoiceNumber")
                appendLine("Date: ${VyaparFormatters.formatReadableDate(selectedDateKey, state.settings.dateFormat)}")
                appendLine("Customer: $trimmedCustomer")
                appendLine("-------------------------")
                lineItems.forEach { li ->
                    appendLine("• ${li.itemName} (${VyaparFormatters.formatQty(li.qty)} ${li.unit} x $sym ${VyaparFormatters.formatAmount(li.rate, sym, dec)}) = $sym ${VyaparFormatters.formatAmount(li.lineTotal, sym, dec)}")
                }
                appendLine("-------------------------")
                appendLine("Total Amount: $sym ${VyaparFormatters.formatAmount(computedTotal, sym, dec)}")
                if (isCreditSelected) {
                    appendLine("Status: Credit / Unpaid")
                } else {
                    appendLine("Status: Paid (Cash)")
                }
            }
            shareOnWhatsApp(context, "Sale Invoice $invoiceNumber", shareText)
        }

        if (stayForNew) {
            lineItems.clear()
            selectedParty = null
            customerName = ""
            discountAmount = 0.0
            additionalCharges = 0.0
            taxAmount = 0.0
            notes = ""
            invoiceNumber = state.nextInvoiceNumber(txType)
            scope.launch { snackbarHostState.showSnackbar("Sale saved! Ready for next bill.") }
        } else {
            onDismiss()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        BackHandler(onBack = onDismiss)

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
            containerColor = Color.White,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Surface(
                    color = Color.White,
                    shadowElevation = 0.5.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .heightIn(min = 58.dp)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("sale_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.Black
                                )
                            }

                            Text(
                                text = "Sale",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            // Credit | Cash capsule toggle matching Screenshot_20261218-084249
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFFF3F4F6),
                                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (isCreditSelected) VyaparGreen else Color.Transparent)
                                            .clickable { isCreditSelected = true }
                                            .padding(horizontal = 14.dp, vertical = 6.dp)
                                            .testTag("sale_toggle_credit")
                                    ) {
                                        Text(
                                            text = "Credit",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCreditSelected) Color.White else Color.Black
                                        )
                                    }

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (!isCreditSelected) VyaparGreen else Color.Transparent)
                                            .clickable { isCreditSelected = false }
                                            .padding(horizontal = 14.dp, vertical = 6.dp)
                                            .testTag("sale_toggle_cash")
                                    ) {
                                        Text(
                                            text = "Cash",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (!isCreditSelected) Color.White else Color.Black
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            IconButton(
                                onClick = { showSettingsSheet = true },
                                modifier = Modifier.testTag("sale_settings_gear")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "Invoice Settings",
                                    tint = Color(0xFF4B5563)
                                )
                            }
                        }
                        HorizontalDivider(thickness = 0.8.dp, color = Color(0xFFF0F0F0))
                    }
                }
            },
            bottomBar = {
                // Docked bottom bar matching Screenshot_20261218-084249
                Surface(
                    color = Color.White,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // ₹ currency icon button
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFEAF4FF))
                                .border(1.dp, Color(0xFF90CDF4), RoundedCornerShape(8.dp))
                                .clickable { showChargesDialog = true }
                                .testTag("sale_currency_icon_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, VyaparBlue, CircleShape)
                            ) {
                                Text(
                                    text = if (sym.contains("₹") || sym.equals("rs", true)) "₹" else sym,
                                    color = VyaparBlue,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }

                        // Save & New button
                        Button(
                            onClick = { validateAndSubmit(stayForNew = true) },
                            enabled = !isSaving,
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            ),
                            border = BorderStroke(1.dp, Color(0xFFD1D5DB)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("sale_save_and_new_button")
                        ) {
                            Text("Save & New", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }

                        // Save button
                        Button(
                            onClick = { validateAndSubmit(stayForNew = false) },
                            enabled = !isSaving,
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VyaparBlue,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("sale_save_button")
                        ) {
                            Text("Save", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        // ↗ WhatsApp share button
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                                .border(1.dp, VyaparBlue, RoundedCornerShape(8.dp))
                                .clickable { validateAndSubmit(stayForNew = false, shareAfterSave = true) }
                                .testTag("sale_share_whatsapp_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Redo,
                                contentDescription = "Save and Share on WhatsApp",
                                tint = VyaparBlue,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
            ) {
                // Invoice No. & Date row matching Screenshot_20261218-084249
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showInvoiceNumberDialog = true }
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = "Invoice No.",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = invoiceNumber,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Edit invoice number",
                                tint = Color(0xFF6B7280),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Vertical divider
                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .width(1.dp)
                            .background(Color(0xFFE5E7EB))
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 16.dp)
                            .clickable {
                                val cal = Calendar.getInstance()
                                DatePickerDialog(
                                    context,
                                    { _, year, month, day ->
                                        selectedDateKey = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)
                                    },
                                    cal.get(Calendar.YEAR),
                                    cal.get(Calendar.MONTH),
                                    cal.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            }
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = "Date",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = VyaparFormatters.formatReadableDate(selectedDateKey, state.settings.dateFormat),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Select date",
                                tint = Color(0xFF6B7280),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(thickness = 0.8.dp, color = Color(0xFFF3F4F6))

                Spacer(modifier = Modifier.height(16.dp))

                // Customer * field matching Screenshot_20261218-084249
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = {
                            customerName = it
                            if (selectedParty != null && selectedParty?.name != it) {
                                selectedParty = null
                            }
                        },
                        label = { Text("Customer *", color = VyaparBlue, fontWeight = FontWeight.SemiBold) },
                        placeholder = { Text("e.g. Ahmed Traders / Walk-in", color = Color(0xFF9CA3AF)) },
                        singleLine = true,
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (customerName.isNotBlank()) {
                                    IconButton(onClick = { customerName = ""; selectedParty = null }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                                    }
                                }
                                IconButton(onClick = { showCustomerPicker = true }) {
                                    Icon(Icons.Rounded.Person, contentDescription = "Choose customer", tint = VyaparBlue)
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VyaparBlue,
                            unfocusedBorderColor = VyaparBlue,
                            focusedLabelColor = VyaparBlue
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sale_customer_input")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Added Items Table/List
                if (lineItems.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        lineItems.forEachIndexed { index, item ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        editingLineItemIndex = index
                                        showAddItemDialog = true
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.itemName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black
                                        )
                                        Text(
                                            text = "${VyaparFormatters.formatQty(item.qty)} ${item.unit} × $sym ${VyaparFormatters.formatAmount(item.rate, sym, dec)}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFF4B5563)
                                        )
                                    }

                                    Text(
                                        text = "$sym ${VyaparFormatters.formatAmount(item.lineTotal, sym, dec)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )

                                    Spacer(modifier = Modifier.width(6.dp))

                                    IconButton(
                                        onClick = {
                                            editingLineItemIndex = index
                                            showAddItemDialog = true
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Edit item",
                                            tint = VyaparBlue,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = { lineItems.removeAt(index) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete item",
                                            tint = Color(0xFFDC2626),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Add Items (Optional) Button matching Screenshot_20261218-084249
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Surface(
                        onClick = {
                            editingLineItemIndex = null
                            showAddItemDialog = true
                        },
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, OutlineBorderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("sale_add_items_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddCircle,
                                contentDescription = null,
                                tint = VyaparBlue,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Add Items (Optional)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Total Amount row with dotted line matching Screenshot_20261218-084249
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total Amount",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )

                    Box(
                        contentAlignment = Alignment.CenterEnd,
                        modifier = Modifier
                            .clickable(enabled = lineItems.isEmpty()) { showDirectAmountDialog = true }
                            .drawBehind {
                                val strokeWidth = 1.5.dp.toPx()
                                val y = size.height - strokeWidth / 2
                                drawLine(
                                    color = Color(0xFF9CA3AF),
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = strokeWidth,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                                )
                            }
                            .padding(bottom = 4.dp, start = 8.dp)
                    ) {
                        if (computedTotal > 0.0) {
                            Text(
                                text = "$sym ${VyaparFormatters.formatAmount(computedTotal, sym, dec)}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        } else {
                            Text(
                                text = "$sym                                 ",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }
                }

                // If charges or discount present, show subtle summary
                if (discountAmount > 0.0 || additionalCharges > 0.0 || taxAmount > 0.0) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (discountAmount > 0.0) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Discount", color = Color(0xFF6B7280), style = MaterialTheme.typography.bodyMedium)
                                Text("- $sym ${VyaparFormatters.formatAmount(discountAmount, sym, dec)}", color = Color(0xFFDC2626), fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (additionalCharges > 0.0) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Additional Charges", color = Color(0xFF6B7280), style = MaterialTheme.typography.bodyMedium)
                                Text("+ $sym ${VyaparFormatters.formatAmount(additionalCharges, sym, dec)}", color = Color.Black, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }

    // Screen 2: Add Items to Sale (matching Screenshot_20261218-084252)
    if (showAddItemDialog) {
        val editingItem = editingLineItemIndex?.let { lineItems.getOrNull(it) }
        AddItemToSaleScreen(
            state = state,
            customerName = customerName,
            selectedParty = selectedParty,
            editingItem = editingItem,
            onDismiss = {
                showAddItemDialog = false
                editingLineItemIndex = null
            },
            onSaveItem = { newItem, stayForNew ->
                if (editingLineItemIndex != null && editingLineItemIndex!! in lineItems.indices) {
                    lineItems[editingLineItemIndex!!] = newItem
                } else {
                    lineItems.add(newItem)
                }
                if (!stayForNew) {
                    showAddItemDialog = false
                    editingLineItemIndex = null
                }
            }
        )
    }

    // Customer Selection Bottom Sheet / Dialog
    if (showCustomerPicker) {
        CustomerSelectionDialog(
            parties = state.parties,
            currentName = customerName,
            onDismiss = { showCustomerPicker = false },
            onSelect = { party ->
                selectedParty = party
                customerName = party.name
                showCustomerPicker = false
            }
        )
    }

    // Invoice No. Dialog
    if (showInvoiceNumberDialog) {
        var tempNo by remember { mutableStateOf(invoiceNumber) }
        AlertDialog(
            onDismissRequest = { showInvoiceNumberDialog = false },
            title = { Text("Invoice Number", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = tempNo,
                    onValueChange = { tempNo = it.take(30) },
                    label = { Text("Invoice Number / Prefix") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (tempNo.isNotBlank()) invoiceNumber = tempNo.trim()
                        showInvoiceNumberDialog = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showInvoiceNumberDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Extra Invoice Settings Sheet
    if (showSettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Invoice Options", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = poNumber,
                    onValueChange = { poNumber = it.take(40) },
                    label = { Text("PO Number / Ref") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = paymentTerms,
                    onValueChange = { paymentTerms = it.take(40) },
                    label = { Text("Payment Terms (e.g. Net 15, Immediate)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it.take(16) },
                    label = { Text("Due Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = transportDetails,
                    onValueChange = { transportDetails = it.take(120) },
                    label = { Text("Transport / Bilty / Vehicle") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(200) },
                    label = { Text("Invoice Note") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { showSettingsSheet = false },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Done") }
            }
        }
    }

    // Payment / Charges Dialog (triggered by [ ₹ ])
    if (showChargesDialog) {
        var tempDisc by remember { mutableStateOf(if (discountAmount > 0.0) discountAmount.toString() else "") }
        var tempExtra by remember { mutableStateOf(if (additionalCharges > 0.0) additionalCharges.toString() else "") }
        var tempNotes by remember { mutableStateOf(notes) }
        AlertDialog(
            onDismissRequest = { showChargesDialog = false },
            title = { Text("Discount & Extra Charges", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = tempDisc,
                        onValueChange = { tempDisc = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Discount ($sym)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tempExtra,
                        onValueChange = { tempExtra = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Additional Charges ($sym)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tempNotes,
                        onValueChange = { tempNotes = it.take(150) },
                        label = { Text("Payment Note") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        discountAmount = tempDisc.toDoubleOrNull() ?: 0.0
                        additionalCharges = tempExtra.toDoubleOrNull() ?: 0.0
                        notes = tempNotes
                        showChargesDialog = false
                    }
                ) { Text("Apply") }
            },
            dismissButton = {
                TextButton(onClick = { showChargesDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Direct Total Amount Dialog (for optional items mode)
    if (showDirectAmountDialog) {
        var tempAmt by remember { mutableStateOf(directAmountText) }
        AlertDialog(
            onDismissRequest = { showDirectAmountDialog = false },
            title = { Text("Enter Total Amount", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = tempAmt,
                    onValueChange = { tempAmt = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Total Amount ($sym)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        directAmountText = tempAmt
                        showDirectAmountDialog = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDirectAmountDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// -------------------------------------------------------------
// Screen 2: Add Items to Sale (matching Screenshot_20261218-084252)
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddItemToSaleScreen(
    state: VyaparUiState.Success,
    customerName: String,
    selectedParty: VyaparParty?,
    editingItem: VyaparLineItem?,
    onDismiss: () -> Unit,
    onSaveItem: (item: VyaparLineItem, stayForNew: Boolean) -> Unit
) {
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces
    val extra = state.extra

    var itemName by remember(editingItem) { mutableStateOf(editingItem?.itemName ?: "") }
    var qtyText by remember(editingItem) {
        mutableStateOf(editingItem?.let { VyaparFormatters.formatQty(it.qty) } ?: "1")
    }
    var unitText by remember(editingItem) {
        mutableStateOf(editingItem?.unit ?: extra.defaultItemUnit.ifBlank { "Pcs" })
    }
    var rateText by remember(editingItem) {
        mutableStateOf(editingItem?.let { VyaparFormatters.formatQty(it.rate, dec).replace(",", "") } ?: "")
    }

    var selectedItemId by remember(editingItem) { mutableStateOf(editingItem?.itemId ?: "") }
    var showUnitDropdown by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val commonUnits = listOf("Pcs", "Kg", "Grams", "Ltr", "Mtr", "Box", "Pack", "Dozen", "Bag", "Carton")

    // Autocomplete suggestions from inventory items
    val itemSuggestions = remember(itemName, state.items) {
        val q = itemName.trim()
        if (q.length < 2) emptyList()
        else state.items.filter { it.name.contains(q, ignoreCase = true) }.take(4)
    }

    // LOOK UP PREVIOUS 5 RATES OF THIS SAME ITEM SOLD TO THIS SAME CUSTOMER
    val previousSoldRates = remember(customerName, selectedParty, itemName, state.transactions) {
        val cleanItem = itemName.trim()
        val cleanCustomer = customerName.trim()
        if (cleanItem.isBlank() || cleanCustomer.isBlank()) {
            emptyList()
        } else {
            state.transactions
                .filter { tx ->
                    tx.activeRecord() && tx.resolvedType() == TransactionType.SALE &&
                        (
                            (selectedParty != null && tx.partyId == selectedParty.id) ||
                            tx.partyName.equals(cleanCustomer, ignoreCase = true)
                        )
                }
                .sortedByDescending { it.dateKey }
                .flatMap { tx ->
                    tx.lineItems
                        .filter { li ->
                            (selectedItemId.isNotBlank() && li.itemId == selectedItemId) ||
                            li.itemName.equals(cleanItem, ignoreCase = true)
                        }
                        .map { li ->
                            Pair(
                                VyaparFormatters.formatReadableDate(tx.dateKey, state.settings.dateFormat),
                                li.rate
                            )
                        }
                }
                .take(5)
        }
    }

    fun handleSave(stayForNew: Boolean) {
        val cleanName = itemName.trim()
        if (cleanName.isBlank()) {
            validationError = "Please enter an item name"
            return
        }
        val q = qtyText.toDoubleOrNull() ?: 0.0
        if (q <= 0.0) {
            validationError = "Quantity must be greater than 0"
            return
        }
        val r = rateText.toDoubleOrNull() ?: 0.0
        if (r < 0.0) {
            validationError = "Rate cannot be negative"
            return
        }

        val lineTot = q * r
        val lineItem = VyaparLineItem(
            itemId = selectedItemId,
            itemName = cleanName,
            unit = unitText.ifBlank { "Pcs" },
            qty = q,
            freeQty = 0.0,
            rate = r,
            purchaseCost = 0.0,
            discountPercent = 0.0,
            taxPercent = 0.0,
            lineTotal = lineTot
        )

        onSaveItem(lineItem, stayForNew)

        if (stayForNew) {
            itemName = ""
            qtyText = "1"
            rateText = ""
            selectedItemId = ""
            validationError = null
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        BackHandler(onBack = onDismiss)

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
            containerColor = Color.White,
            topBar = {
                Surface(
                    color = Color.White,
                    shadowElevation = 0.5.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .heightIn(min = 58.dp)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onDismiss) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.Black
                                )
                            }

                            Text(
                                text = "Add Items to Sale",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            IconButton(onClick = {}) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "Item Settings",
                                    tint = Color(0xFF4B5563)
                                )
                            }
                        }
                        HorizontalDivider(thickness = 0.8.dp, color = Color(0xFFF0F0F0))
                    }
                }
            },
            bottomBar = {
                // Docked 50/50 Save & New (white) / Save (red) matching Screenshot_20261218-084252
                Surface(
                    color = Color.White,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { handleSave(stayForNew = true) },
                            shape = RoundedCornerShape(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            ),
                            border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .testTag("add_item_save_and_new")
                        ) {
                            Text(
                                text = "Save & New",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.Black
                            )
                        }

                        Button(
                            onClick = { handleSave(stayForNew = false) },
                            shape = RoundedCornerShape(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VyaparRed,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .testTag("add_item_save")
                        ) {
                            Text(
                                text = "Save",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Item Name field matching Screenshot_20261218-084252
                Column {
                    OutlinedTextField(
                        value = itemName,
                        onValueChange = {
                            itemName = it
                            validationError = null
                        },
                        label = { Text("Item Name", color = VyaparBlue, fontWeight = FontWeight.SemiBold) },
                        placeholder = { Text("e.g. Chocolate Cake", color = Color.Black, fontWeight = FontWeight.Bold) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VyaparBlue,
                            unfocusedBorderColor = VyaparBlue,
                            focusedLabelColor = VyaparBlue
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_item_name_input")
                    )

                    // Autocomplete suggestion chips
                    if (itemSuggestions.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            itemSuggestions.forEach { catItem ->
                                Surface(
                                    onClick = {
                                        itemName = catItem.name
                                        selectedItemId = catItem.id
                                        unitText = catItem.unit
                                        rateText = VyaparFormatters.formatQty(catItem.salePrice, dec).replace(",", "")
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFFF3F4F6),
                                    border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                                ) {
                                    Text(
                                        text = "${catItem.name} ($sym ${VyaparFormatters.formatAmount(catItem.salePrice, sym, dec)})",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Quantity and Unit Row matching Screenshot_20261218-084252
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Quantity", color = Color(0xFF4B5563)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF4B5563),
                            unfocusedBorderColor = Color(0xFF9CA3AF)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_item_qty_input")
                    )

                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = unitText,
                            onValueChange = { unitText = it },
                            label = { Text("Unit", color = Color(0xFF4B5563)) },
                            singleLine = true,
                            trailingIcon = {
                                IconButton(onClick = { showUnitDropdown = true }) {
                                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Units")
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF4B5563),
                                unfocusedBorderColor = Color(0xFF9CA3AF)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("add_item_unit_input")
                        )

                        DropdownMenu(
                            expanded = showUnitDropdown,
                            onDismissRequest = { showUnitDropdown = false }
                        ) {
                            commonUnits.forEach { u ->
                                DropdownMenuItem(
                                    text = { Text(u) },
                                    onClick = {
                                        unitText = u
                                        showUnitDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Rate (Price/Unit) matching Screenshot_20261218-084252
                OutlinedTextField(
                    value = rateText,
                    onValueChange = { rateText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Rate (Price/Unit)", color = Color(0xFF4B5563)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF4B5563),
                        unfocusedBorderColor = Color(0xFF9CA3AF)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_item_rate_input")
                )

                // SPECIAL OPTION: Last 5 rates sold to this customer
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (itemName.isNotBlank() && customerName.isNotBlank()) {
                        if (previousSoldRates.isNotEmpty()) {
                            Surface(
                                color = Color(0xFFF0FDF4),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, Color(0xFF86EFAC)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.History,
                                            contentDescription = null,
                                            tint = Color(0xFF15803D),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Last ${previousSoldRates.size} rates sold to $customerName:",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF15803D)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        previousSoldRates.forEach { (dateStr, prevRate) ->
                                            Surface(
                                                onClick = {
                                                    rateText = VyaparFormatters.formatQty(prevRate, dec).replace(",", "")
                                                },
                                                shape = RoundedCornerShape(6.dp),
                                                color = Color.White,
                                                border = BorderStroke(1.dp, Color(0xFF22C55E)),
                                                modifier = Modifier.heightIn(min = 36.dp)
                                            ) {
                                                Text(
                                                    text = "$dateStr: $sym ${VyaparFormatters.formatAmount(prevRate, sym, dec)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF15803D),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Surface(
                                color = Color(0xFFF9FAFB),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = null,
                                        tint = Color(0xFF9CA3AF),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "No previous rate",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF6B7280)
                                    )
                                }
                            }
                        }
                    } else if (itemName.isNotBlank() && customerName.isBlank()) {
                        Surface(
                            color = Color(0xFFF9FAFB),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = Color(0xFF9CA3AF),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "No previous rate",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF6B7280)
                                )
                            }
                        }
                    }
                }

                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        color = Color(0xFFDC2626),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(modifier = Modifier.height(120.dp))
            }
        }
    }
}

// -------------------------------------------------------------
// Customer Selection Dialog
// -------------------------------------------------------------
@Composable
private fun CustomerSelectionDialog(
    parties: List<VyaparParty>,
    currentName: String,
    onDismiss: () -> Unit,
    onSelect: (VyaparParty) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(parties, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) parties
        else parties.filter { it.name.contains(q, ignoreCase = true) || it.phone.contains(q) }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Select Customer", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search name or phone...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.id }) { party ->
                        Surface(
                            onClick = { onSelect(party) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (party.name.equals(currentName, ignoreCase = true)) Color(0xFFEAF4FF) else Color(0xFFF9FAFB),
                            border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(VyaparBlue.copy(alpha = 0.15f))
                                ) {
                                    Text(
                                        text = party.name.take(1).uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        color = VyaparBlue
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(party.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                    if (party.phone.isNotBlank()) {
                                        Text(party.phone, style = MaterialTheme.typography.bodySmall, color = Color(0xFF6B7280))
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
