package com.example.ui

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.BusinessSettings
import com.example.data.ThemeColorOption
import com.example.data.ThemeModeOption
import com.example.data.VyaparExtraConfig
import com.example.data.VyaparFormatters
import com.example.ui.theme.PayRed

private enum class VyaparSettingsSection(
    val title: String,
    val urTitle: String,
    val icon: ImageVector,
    val showNewBadge: Boolean,
    val keywords: String
) {
    GENERAL(
        title = "General",
        urTitle = "جنرل سیٹنگز",
        icon = Icons.Outlined.Settings,
        showNewBadge = true,
        keywords = "general language urdu english country pakistan currency pkr rs decimal date format dd-mm-yyyy theme color dark light passcode fingerprint pin business profile multifirm bank account iban jazzcash raast stock transfer backup"
    ),
    TRANSACTION(
        title = "Transaction",
        urTitle = "لین دین سیٹنگز",
        icon = Icons.Rounded.CurrencyExchange,
        showNewBadge = true,
        keywords = "transaction cash sale billing name po details time barcode scan discount profit prefix invoice estimate challan sale order credit note preview share pdf whatsapp additional fields transport"
    ),
    INVOICE_PRINT(
        title = "Invoice Print",
        urTitle = "انوائس پرنٹ",
        icon = Icons.Outlined.Print,
        showNewBadge = false,
        keywords = "invoice print regular thermal a4 a5 80mm 58mm themes colors text size page size repeat header company name logo address email phone tin extra spaces original duplicate transaction names min rows item table total quantity decimal received balance current balance tax details amount grouping words indian international you saved footer description thank you message terms signature payment mode acknowledgement"
    ),
    TAXES(
        title = "Taxes",
        urTitle = "ٹیکس / GST",
        icon = Icons.Rounded.Percent,
        showNewBadge = false,
        keywords = "taxes gst gstin ntn strn default tax rate percentage inclusive item wise transaction wise"
    ),
    USER_MANAGEMENT(
        title = "User Management",
        urTitle = "یوزر مینجمنٹ",
        icon = Icons.Outlined.Groups,
        showNewBadge = false,
        keywords = "user management staff roles admin manager operator viewer permissions"
    ),
    PAYMENT_REMINDER(
        title = "Payment Reminder",
        urTitle = "پیمنٹ ریمائنڈر",
        icon = Icons.Outlined.NotificationsActive,
        showNewBadge = false,
        keywords = "payment reminder due date days before notification whatsapp message link payments"
    ),
    PARTY(
        title = "Party",
        urTitle = "پارٹی سیٹنگز",
        icon = Icons.Outlined.People,
        showNewBadge = false,
        keywords = "party tin grouping additional fields shipping address invite loyalty points"
    ),
    ITEM(
        title = "Item",
        urTitle = "آئٹم سیٹنگز",
        icon = Icons.Outlined.Category,
        showNewBadge = false,
        keywords = "item stock maintenance manufacturing bom units default unit category party wise rate wholesale price item wise discount update sale price description"
    )
}

@Composable
fun SettingsScreen(
    settings: BusinessSettings,
    isSaving: Boolean,
    onQuickThemeChange: (ThemeColorOption, ThemeModeOption) -> Unit,
    onSwitchLanguage: (AppLanguage) -> Unit,
    onSaveSettings: (BusinessSettings) -> Unit,
    onOpenUserManagement: () -> Unit,
    onOpenBackupRestore: () -> Unit,
    onOpenStockTransfer: () -> Unit,
    onBack: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSection by remember { mutableStateOf<VyaparSettingsSection?>(null) }
    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    var businessName by remember(settings.businessName) { mutableStateOf(settings.businessName) }
    var ownerName by remember(settings.ownerName) { mutableStateOf(settings.ownerName) }
    var phone by remember(settings.phone) { mutableStateOf(settings.phone) }
    var email by remember(settings.email) { mutableStateOf(settings.email) }
    var gstin by remember(settings.gstin) { mutableStateOf(settings.gstin) }
    var address by remember(settings.address) { mutableStateOf(settings.address) }
    var bankName by remember(settings.bankName) { mutableStateOf(settings.bankName) }
    var bankAcc by remember(settings.bankAccountNumber) { mutableStateOf(settings.bankAccountNumber) }
    var ifsc by remember(settings.ifscCode) { mutableStateOf(settings.ifscCode) }
    var upiId by remember(settings.upiId) { mutableStateOf(settings.upiId) }

    var currencySymbol by remember(settings.currencySymbol) { mutableStateOf(settings.currencySymbol) }
    var decimalPlaces by remember(settings.decimalPlaces) { mutableIntStateOf(settings.decimalPlaces) }
    var dateFormat by remember(settings.dateFormat) { mutableStateOf(settings.dateFormat) }
    var unsavedWarning by remember(settings.unsavedWarning) { mutableStateOf(settings.unsavedWarning) }
    var passcodeEnabled by remember(settings.passcodeEnabled) { mutableStateOf(settings.passcodeEnabled) }
    var passcodePin by remember(settings.passcodePin) { mutableStateOf(settings.passcodePin) }
    var passcodeEditDelete by remember(settings.passcodeForEditDelete) { mutableStateOf(settings.passcodeForEditDelete) }
    var taxEnabled by remember(settings.taxEnabled) { mutableStateOf(settings.taxEnabled) }
    var invoicePrefix by remember(settings.invoicePrefix) { mutableStateOf(settings.invoicePrefix) }
    var extra by remember(settings.configJson) { mutableStateOf(VyaparExtraConfig.fromJson(settings.configJson)) }
    var defaultTaxRateText by remember(settings.configJson) {
        mutableStateOf(
            VyaparFormatters.formatQty(VyaparExtraConfig.fromJson(settings.configJson).defaultTaxRate, 1)
                .replace(",", "")
        )
    }

    // Dialog states for Vyapar-style General & Invoice Print rows
    var showThemeDialog by remember { mutableStateOf(false) }
    var showPasscodeDialog by remember { mutableStateOf(false) }
    var showMultifirmDialog by remember { mutableStateOf(false) }
    var infoMessage by remember { mutableStateOf<Pair<String, String>?>(null) }

    var printerTab by remember(extra.printStyle) { mutableStateOf(extra.printStyle) }
    var showPrintThemeDialog by remember { mutableStateOf(false) }
    var showCompanyHeaderDialog by remember { mutableStateOf(false) }
    var showTxNamesDialog by remember { mutableStateOf(false) }
    var showItemTableDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showSignatureDialog by remember { mutableStateOf(false) }
    var showSampleInvoiceDialog by remember { mutableStateOf(false) }

    val activeColor = settings.resolvedThemeColor()
    val activeMode = settings.resolvedThemeMode()
    val activeLang = settings.resolvedLanguage()

    BackHandler(enabled = activeSection != null || searchOpen) {
        if (searchOpen) {
            searchOpen = false
            searchQuery = ""
        } else {
            activeSection = null
        }
    }

    fun buildUpdatedSettings(
        overrideCurrency: String = currencySymbol,
        overrideDecimals: Int = decimalPlaces,
        overrideDateFormat: String = dateFormat,
        overrideUnsavedWarning: Boolean = unsavedWarning,
        overridePasscodeEnabled: Boolean = passcodeEnabled,
        overridePasscodePin: String = passcodePin,
        overridePasscodeEditDelete: Boolean = passcodeEditDelete,
        overrideExtra: VyaparExtraConfig = extra
    ): BusinessSettings {
        val syncedExtra = overrideExtra.copy(
            defaultTaxRate = defaultTaxRateText.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: overrideExtra.defaultTaxRate
        )
        return settings.copy(
            businessName = businessName.ifBlank { "RJ Mera Vyapar" },
            ownerName = ownerName,
            phone = phone,
            email = email,
            gstin = gstin,
            address = address,
            bankName = bankName,
            bankAccountNumber = bankAcc,
            ifscCode = ifsc,
            upiId = upiId,
            currencySymbol = overrideCurrency.ifBlank { "Rs" },
            decimalPlaces = overrideDecimals.coerceIn(0, 4),
            dateFormat = overrideDateFormat.ifBlank { "dd-MM-yyyy" },
            unsavedWarning = overrideUnsavedWarning,
            passcodeEnabled = overridePasscodeEnabled && overridePasscodePin.length >= 4,
            passcodePin = overridePasscodePin,
            passcodeForEditDelete = overridePasscodeEditDelete,
            taxEnabled = taxEnabled,
            invoicePrefix = invoicePrefix.ifBlank { "INV-" },
            configJson = syncedExtra.toJsonString()
        )
    }

    fun commitAll() {
        onSaveSettings(buildUpdatedSettings())
    }

    val visibleSections = remember(searchQuery, activeLang) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            VyaparSettingsSection.entries
        } else {
            VyaparSettingsSection.entries.filter { sec ->
                sec.title.contains(q, ignoreCase = true) ||
                    sec.urTitle.contains(q, ignoreCase = true) ||
                    sec.keywords.contains(q, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // Vyapar-style clean white top bar: [<-]  Settings / Section Title  [Search]
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            when {
                                searchOpen -> {
                                    searchOpen = false
                                    searchQuery = ""
                                }
                                activeSection != null -> {
                                    activeSection = null
                                    searchQuery = ""
                                }
                                else -> onBack()
                            }
                        },
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (searchOpen) {
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search settings...") },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_search_input")
                        )
                        IconButton(
                            onClick = {
                                if (searchQuery.isNotEmpty()) {
                                    searchQuery = ""
                                } else {
                                    searchOpen = false
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    } else {
                        val headerTitle = activeSection?.let {
                            if (activeLang == AppLanguage.UR) it.urTitle else it.title
                        } ?: stringsFor(activeLang).settings
                        Text(
                            text = headerTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 6.dp)
                        )
                        if (activeSection == VyaparSettingsSection.INVOICE_PRINT) {
                            IconButton(
                                onClick = { showSampleInvoiceDialog = true },
                                modifier = Modifier.testTag("invoice_print_preview_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Print,
                                    contentDescription = "Preview invoice layout",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = { searchOpen = true },
                            modifier = Modifier.testTag("settings_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search settings",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            }
        }

        if (activeSection == null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(
                    items = visibleSections,
                    key = { it.name }
                ) { section ->
                    SettingsMenuRow(
                        section = section,
                        lang = activeLang,
                        onClick = {
                            if (section == VyaparSettingsSection.USER_MANAGEMENT) {
                                onOpenUserManagement()
                            } else {
                                searchOpen = false
                                searchQuery = ""
                                activeSection = section
                            }
                        }
                    )
                    HorizontalDivider(
                        thickness = 0.8.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    )
                }

                if (visibleSections.isEmpty()) {
                    item(key = "no_settings_match") {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp)
                        ) {
                            Text(
                                text = "No matching settings found",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else if (activeSection == VyaparSettingsSection.GENERAL) {
            val q = searchQuery.trim()
            fun matchesGeneral(vararg terms: String): Boolean =
                q.isEmpty() || terms.any { it.contains(q, ignoreCase = true) }

            val showAppSection = matchesGeneral("Application", "Language", "Currency", "Decimal", "Date", "Warning", "Theme", "Home", "Display", "Classic", "Dashboard")
            val showSecuritySection = matchesGeneral("Security", "Passcode", "FingerPrint", "PIN")
            val showMultifirmSection = matchesGeneral("Multifirm", "Multiform", "Company", "Business", "Bank", "Profile", "Country", "Pakistan")
            val showStockTransferSection = matchesGeneral("Stock Transfer", "Store management", "Stores")
            val showBackupSection = matchesGeneral("Backup", "Restore")
            val showMoreTxSection = matchesGeneral("More Transactions", "Estimate", "Quotation", "Proforma", "Other Income", "Order", "Fixed Assets", "Challan", "Goods Return", "Print Amount")

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                if (showAppSection) {
                    item(key = "sec_application") {
                        VyaparSectionHeader("Application")
                    }

                    if (matchesGeneral("App Language", "English", "Urdu")) {
                        item(key = "gen_language") {
                            VyaparDropdownRow(
                                label = "App Language",
                                currentValue = if (activeLang == AppLanguage.UR) "اردو" else "English",
                                options = AppLanguage.entries.map { it.label to it },
                                onSelected = { lang -> onSwitchLanguage(lang) }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }

                    if (matchesGeneral("Business Currency", "Rs", "PKR")) {
                        item(key = "gen_currency") {
                            VyaparDropdownRow(
                                label = "Business Currency",
                                currentValue = currencySymbol,
                                options = listOf("Rs", "PKR", "₹", "$", "€", "£", "AED").map { it to it },
                                infoTitle = "Business Currency",
                                infoDescription = "Choose the currency symbol displayed across invoices, reports, and dashboard totals.",
                                onInfoClick = { title, desc -> infoMessage = title to desc },
                                onSelected = { sym ->
                                    currencySymbol = sym
                                    onSaveSettings(buildUpdatedSettings(overrideCurrency = sym))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }

                    if (matchesGeneral("Decimal Places")) {
                        item(key = "gen_decimals") {
                            VyaparStepperRow(
                                label = "Decimal Places",
                                value = decimalPlaces,
                                infoTitle = "Decimal Places",
                                infoDescription = "Number of digits shown after the decimal point on amounts (0 to 3).",
                                onInfoClick = { title, desc -> infoMessage = title to desc },
                                onDecrement = {
                                    val next = (decimalPlaces - 1).coerceAtLeast(0)
                                    decimalPlaces = next
                                    onSaveSettings(buildUpdatedSettings(overrideDecimals = next))
                                },
                                onIncrement = {
                                    val next = (decimalPlaces + 1).coerceAtMost(3)
                                    decimalPlaces = next
                                    onSaveSettings(buildUpdatedSettings(overrideDecimals = next))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }

                    if (matchesGeneral("Date Format", "dd/MM/yyyy", "dd-MM-yyyy")) {
                        item(key = "gen_date_format") {
                            VyaparDropdownRow(
                                label = "Date Format",
                                currentValue = dateFormat,
                                options = listOf("dd/MM/yyyy", "dd-MM-yyyy", "dd MMM yyyy", "MM/dd/yyyy", "yyyy-MM-dd").map { it to it },
                                onSelected = { fmt ->
                                    dateFormat = fmt
                                    onSaveSettings(buildUpdatedSettings(overrideDateFormat = fmt))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }

                    if (matchesGeneral("Show warning for unsaved changes")) {
                        item(key = "gen_unsaved_warning") {
                            VyaparSwitchListRow(
                                label = "Show warning for unsaved changes",
                                checked = unsavedWarning,
                                onCheckedChange = { checked ->
                                    unsavedWarning = checked
                                    onSaveSettings(buildUpdatedSettings(overrideUnsavedWarning = checked))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }

                    if (matchesGeneral("Change RJ Vyapar Theme", "Theme", "Standard")) {
                        item(key = "gen_theme") {
                            val themeLabel = when (activeColor) {
                                ThemeColorOption.VYAPAR_RED -> "Standard"
                                else -> activeColor.label
                            }
                            VyaparClickableValueRow(
                                label = "Change RJ Vyapar Theme",
                                valueText = themeLabel,
                                showDropdownArrow = true,
                                infoTitle = "App Theme",
                                infoDescription = "Customize RJ Mera Vyapar's accent color, Light/Dark mode, and Home display layout.",
                                onInfoClick = { title, desc -> infoMessage = title to desc },
                                onClick = { showThemeDialog = true }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }

                    if (matchesGeneral("Home Display", "Home Screen", "Sky", "Classic", "Dashboard", "Theme", "Layout")) {
                        item(key = "gen_home_display") {
                            val resolvedHome = extra.resolvedHomeStyle()
                            val displayLabel = when (resolvedHome) {
                                "DASHBOARD" -> "Business Dashboard"
                                "CLASSIC" -> "Classic White"
                                else -> "Sky Blue (Ledger)"
                            }
                            VyaparDropdownRow(
                                label = "Home Display",
                                currentValue = displayLabel,
                                options = listOf(
                                    "Sky Blue (To Receive / Pay)" to "SKY_LEDGER",
                                    "Classic White (Parties / Tx / Items)" to "CLASSIC",
                                    "Business Dashboard" to "DASHBOARD"
                                ),
                                infoTitle = "Home Display Theme",
                                infoDescription = "Switch between Sky Blue (with To Receive / To Pay summary cards), Classic White, and Business Dashboard.",
                                onInfoClick = { title, desc -> infoMessage = title to desc },
                                onSelected = { style ->
                                    val nextExtra = extra.copy(
                                        homeDisplayStyle = style,
                                        homeDisplaySetByUser = true
                                    )
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                        }
                    }
                }

                if (showSecuritySection) {
                    item(key = "sec_security") {
                        VyaparSectionHeader("Security")
                    }
                    item(key = "gen_passcode") {
                        VyaparSwitchListRow(
                            label = "Passcode/FingerPrint(if present)",
                            checked = passcodeEnabled,
                            infoTitle = "Security Lock",
                            infoDescription = "Protect your accounts with a 4-6 digit PIN passcode on app launch and optionally on edit/delete.",
                            onInfoClick = { title, desc -> infoMessage = title to desc },
                            onRowClick = { showPasscodeDialog = true },
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    showPasscodeDialog = true
                                } else {
                                    passcodeEnabled = false
                                    onSaveSettings(buildUpdatedSettings(overridePasscodeEnabled = false))
                                }
                            }
                        )
                    }
                }

                if (showMultifirmSection) {
                    item(key = "sec_multifirm") {
                        VyaparSectionHeader("Multifirm")
                    }
                    item(key = "gen_multifirm") {
                        VyaparChevronRow(
                            label = "Multifirm Settings",
                            infoTitle = "Multifirm & Business Profile",
                            infoDescription = "Enable multiple firms/companies, set your firm prefix, business profile, country, and bank/Raast details.",
                            onInfoClick = { title, desc -> infoMessage = title to desc },
                            onClick = { showMultifirmDialog = true }
                        )
                    }
                }

                if (showStockTransferSection) {
                    item(key = "sec_stock_transfer") {
                        VyaparSectionHeader("Stock Transfer Between Stores")
                    }
                    item(key = "gen_stock_transfer") {
                        VyaparSwitchListRow(
                            label = "Store management & Stock transfer",
                            checked = extra.storeTransferEnabled,
                            infoTitle = "Store Management & Stock Transfer",
                            infoDescription = "Manage multiple stores/godowns and transfer stock between locations.",
                            onInfoClick = { title, desc -> infoMessage = title to desc },
                            onCheckedChange = { checked ->
                                val nextExtra = extra.copy(storeTransferEnabled = checked)
                                extra = nextExtra
                                onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                            }
                        )
                    }
                }

                if (showBackupSection) {
                    item(key = "sec_backup") {
                        VyaparSectionHeader("Backup")
                    }
                    item(key = "gen_backup") {
                        VyaparChevronRow(
                            label = "Backup Settings",
                            infoTitle = "Backup & Restore",
                            infoDescription = "Configure auto backup, export JSON backups, or restore Vyapar .vyp / ZIP backups.",
                            onInfoClick = { title, desc -> infoMessage = title to desc },
                            onClick = onOpenBackupRestore
                        )
                    }
                }

                if (showMoreTxSection) {
                    item(key = "sec_more_tx") {
                        VyaparSectionHeader("More Transactions")
                    }
                    item(key = "gen_more_tx_rows") {
                        Column {
                            if (matchesGeneral("More Transactions", "Estimate", "Quotation", "Proforma")) {
                                VyaparSwitchListRow(
                                    label = "Estimate/Quotation(Proforma Invoice)",
                                    checked = extra.estimateEnabled,
                                    infoTitle = "Estimate / Quotation",
                                    infoDescription = "Enable creating estimates and proforma quotations before converting to sale invoices.",
                                    onInfoClick = { t, d -> infoMessage = t to d },
                                    onCheckedChange = { checked ->
                                        val nextExtra = extra.copy(estimateEnabled = checked)
                                        extra = nextExtra
                                        onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                    }
                                )
                                HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            }
                            if (matchesGeneral("More Transactions", "Other Income")) {
                                VyaparSwitchListRow(
                                    label = "Other Income",
                                    checked = extra.otherIncomeEnabled,
                                    infoTitle = "Other Income",
                                    infoDescription = "Record non-sales income such as rent, commission, or interest.",
                                    onInfoClick = { t, d -> infoMessage = t to d },
                                    onCheckedChange = { checked ->
                                        val nextExtra = extra.copy(otherIncomeEnabled = checked)
                                        extra = nextExtra
                                        onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                    }
                                )
                                HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            }
                            if (matchesGeneral("More Transactions", "Sale/Purchase Order", "Order")) {
                                VyaparSwitchListRow(
                                    label = "Sale/Purchase Order",
                                    checked = extra.salePurchaseOrderEnabled,
                                    infoTitle = "Sale & Purchase Orders",
                                    infoDescription = "Create sale orders and purchase orders before generating final invoices.",
                                    onInfoClick = { t, d -> infoMessage = t to d },
                                    onCheckedChange = { checked ->
                                        val nextExtra = extra.copy(salePurchaseOrderEnabled = checked)
                                        extra = nextExtra
                                        onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                    }
                                )
                                HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            }
                            if (matchesGeneral("More Transactions", "Fixed Assets", "FA")) {
                                VyaparSwitchListRow(
                                    label = "Fixed Assets (FA)",
                                    checked = extra.fixedAssetsEnabled,
                                    infoTitle = "Fixed Assets (FA)",
                                    infoDescription = "Track shop equipment, furniture, vehicles, and depreciation.",
                                    onInfoClick = { t, d -> infoMessage = t to d },
                                    onCheckedChange = { checked ->
                                        val nextExtra = extra.copy(fixedAssetsEnabled = checked)
                                        extra = nextExtra
                                        onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                    }
                                )
                                HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            }
                            if (matchesGeneral("More Transactions", "Delivery Challan")) {
                                VyaparSwitchListRow(
                                    label = "Delivery Challan",
                                    checked = extra.deliveryChallanEnabled,
                                    infoTitle = "Delivery Challan",
                                    infoDescription = "Generate delivery challans when dispatching goods to customers.",
                                    onInfoClick = { t, d -> infoMessage = t to d },
                                    onCheckedChange = { checked ->
                                        val nextExtra = extra.copy(deliveryChallanEnabled = checked)
                                        extra = nextExtra
                                        onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                    }
                                )
                                HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            }
                            if (matchesGeneral("More Transactions", "Goods Return", "Delivery Challan")) {
                                VyaparSwitchListRow(
                                    label = "Goods Return on Delivery Challan",
                                    checked = extra.goodsReturnOnChallanEnabled,
                                    infoTitle = "Goods Return on Delivery Challan",
                                    infoDescription = "Record returned stock items against delivery challans.",
                                    onInfoClick = { t, d -> infoMessage = t to d },
                                    onCheckedChange = { checked ->
                                        val nextExtra = extra.copy(goodsReturnOnChallanEnabled = checked)
                                        extra = nextExtra
                                        onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                    }
                                )
                                HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            }
                            if (matchesGeneral("More Transactions", "Print Amount on Challan")) {
                                VyaparSwitchListRow(
                                    label = "Print Amount on Challan",
                                    checked = extra.printAmountOnChallan,
                                    infoTitle = "Print Amount on Challan",
                                    infoDescription = "Show item prices and totals when printing or sharing Delivery Challans.",
                                    onInfoClick = { t, d -> infoMessage = t to d },
                                    onCheckedChange = { checked ->
                                        val nextExtra = extra.copy(printAmountOnChallan = checked)
                                        extra = nextExtra
                                        onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                    }
                                )
                            }
                        }
                    }
                }

            }
        } else if (activeSection == VyaparSettingsSection.INVOICE_PRINT) {
            val q = searchQuery.trim()
            fun matchesPrint(vararg terms: String): Boolean =
                q.isEmpty() || terms.any { it.contains(q, ignoreCase = true) }

            val showThemesSec = matchesPrint("Themes", "Theme", "Colors", "Print text size", "Page size")
            val showHeaderSec = matchesPrint(
                "Print Company Info", "Header", "repeat header", "Company Name",
                "Company logo", "Address", "Email", "Phone", "TIN", "Extra spaces",
                "Original", "Duplicate", "Transaction Names"
            )
            val showTotalsSec = matchesPrint(
                "Totals", "Taxes", "Min. No. of rows", "Item Table", "Total Item Quantity",
                "Decimal", "Received amount", "Balance amount", "Current Balance",
                "Tax details", "Amount Grouping", "Amount in words", "You Saved"
            )
            val showFooterSec = matchesPrint(
                "Footer", "Print description", "Terms", "Signature", "Payment mode", "Acknowledgement"
            )

            val segmentedColor = MaterialTheme.colorScheme.primary
            val pageSizeDisplay = when (extra.printPageSize) {
                "A5" -> "A5 (148 × 210 mm)"
                "LETTER" -> "Letter (216 × 279 mm)"
                "THERMAL_80MM" -> "Thermal 80mm"
                "THERMAL_58MM" -> "Thermal 58mm"
                else -> "A4 (210 × 297 mm)"
            }
            val pageSizeOptions = if (printerTab == "THERMAL") {
                listOf(
                    "Thermal 80mm" to "THERMAL_80MM",
                    "Thermal 58mm" to "THERMAL_58MM",
                    "A4 (210 × 297 mm)" to "A4"
                )
            } else {
                listOf(
                    "A4 (210 × 297 mm)" to "A4",
                    "A5 (148 × 210 mm)" to "A5",
                    "Letter (216 × 279 mm)" to "LETTER"
                )
            }
            val textSizeLabel = when (extra.printTextSize) {
                "SMALL" -> "Small"
                "MEDIUM" -> "Medium"
                else -> "Large"
            }
            val companySizeLabel = when (extra.printCompanyNameSize) {
                "SMALL" -> "Small"
                "MEDIUM" -> "Medium"
                else -> "Large"
            }
            val wordsFormatLabel = when {
                !extra.printShowAmountWords || extra.printWordsFormat == "OFF" -> "None / Off"
                extra.printWordsFormat == "INTERNATIONAL" -> "International\nEg 10,000,000"
                else -> "Indian\nEg 1,00,00,000"
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
                    .testTag("invoice_print_list"),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                if (q.isEmpty()) {
                    item(key = "print_segmented_tabs") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.dp, segmentedColor, RoundedCornerShape(8.dp))
                            ) {
                                listOf("REGULAR" to "Regular", "THERMAL" to "Thermal").forEach { (key, title) ->
                                    val selected = printerTab == key
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .background(if (selected) segmentedColor else MaterialTheme.colorScheme.surface)
                                            .clickable {
                                                printerTab = key
                                                val suggestedPage = if (key == "THERMAL" && !extra.printPageSize.startsWith("THERMAL")) {
                                                    "THERMAL_80MM"
                                                } else if (key == "REGULAR" && extra.printPageSize.startsWith("THERMAL")) {
                                                    "A4"
                                                } else {
                                                    extra.printPageSize
                                                }
                                                val nextExtra = extra.copy(printPageSize = suggestedPage)
                                                extra = nextExtra
                                                onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                            }
                                            .testTag("printer_tab_${key.lowercase()}")
                                    ) {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "print_default_printer_switch") {
                        val isDefault = extra.printStyle == printerTab
                        VyaparSwitchListRow(
                            label = if (printerTab == "THERMAL") "Make Thermal Printer Default" else "Make Regular Printer Default",
                            checked = isDefault,
                            onCheckedChange = { checked ->
                                val nextDefault = if (checked) {
                                    printerTab
                                } else if (printerTab == "REGULAR") {
                                    "THERMAL"
                                } else {
                                    "REGULAR"
                                }
                                val nextExtra = extra.copy(printStyle = nextDefault)
                                extra = nextExtra
                                onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                            }
                        )
                    }
                }

                if (showThemesSec) {
                    item(key = "print_sec_themes") {
                        VyaparSectionHeader("Themes")
                    }
                    if (matchesPrint("Themes", "Change Theme and Colors", "Theme", "Colors")) {
                        item(key = "print_theme_colors") {
                            VyaparChevronRow(
                                label = "Change Theme and Colors",
                                infoTitle = "Invoice Print Theme & Colors",
                                infoDescription = "Choose the accent color style used on printed invoices and PDF headers.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onClick = { showPrintThemeDialog = true }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Themes", "Print text size")) {
                        item(key = "print_text_size") {
                            VyaparDropdownRow(
                                label = "Print text size",
                                currentValue = textSizeLabel,
                                options = listOf("Small" to "SMALL", "Medium" to "MEDIUM", "Large" to "LARGE"),
                                infoTitle = "Print Text Size",
                                infoDescription = "Adjust the body font size of printed bills and exported PDFs.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onSelected = { size ->
                                    val nextExtra = extra.copy(printTextSize = size)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Themes", "Page size")) {
                        item(key = "print_page_size") {
                            VyaparDropdownRow(
                                label = "Page size",
                                currentValue = pageSizeDisplay,
                                options = pageSizeOptions,
                                infoTitle = "Page Size",
                                infoDescription = "Select the paper dimensions used for printing invoices and exporting PDFs.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onSelected = { ps ->
                                    val nextExtra = extra.copy(printPageSize = ps)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                        }
                    }
                }

                if (showHeaderSec) {
                    item(key = "print_sec_header") {
                        VyaparSectionHeader(
                            title = "Print Company Info/Header",
                            trailingAction = {
                                IconButton(
                                    onClick = { showCompanyHeaderDialog = true },
                                    modifier = Modifier.testTag("edit_company_header_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit Company Header Info",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        )
                    }

                    if (matchesPrint("Print Company Info", "Header", "Print repeat header in all pages")) {
                        item(key = "print_repeat_header") {
                            VyaparSwitchListRow(
                                label = "Print repeat header in all pages",
                                checked = extra.printRepeatHeader,
                                infoTitle = "Repeat Header on All Pages",
                                infoDescription = "Repeat your company header on each page when an invoice spans multiple pages.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onCheckedChange = { checked ->
                                    val nextExtra = extra.copy(printRepeatHeader = checked)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Print Company Info", "Header", "Print Company Name")) {
                        item(key = "print_company_name") {
                            VyaparSwitchListRow(
                                label = "Print Company Name",
                                checked = extra.printCompanyName,
                                infoTitle = "Print Company Name",
                                infoDescription = "Display your business name at the top of printed invoices.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onCheckedChange = { checked ->
                                    val nextExtra = extra.copy(printCompanyName = checked)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Print Company Info", "Header", "Company Name Text Size")) {
                        item(key = "print_company_name_size") {
                            VyaparDropdownRow(
                                label = "Company Name Text Size",
                                currentValue = companySizeLabel,
                                options = listOf("Small" to "SMALL", "Medium" to "MEDIUM", "Large" to "LARGE"),
                                infoTitle = "Company Name Text Size",
                                infoDescription = "Choose how prominent your shop or company title appears on printed bills.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onSelected = { size ->
                                    val nextExtra = extra.copy(printCompanyNameSize = size)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Print Company Info", "Header", "Company logo")) {
                        item(key = "print_company_logo") {
                            VyaparSwitchListRow(
                                label = "Company logo",
                                checked = extra.printShowLogo,
                                infoTitle = "Company Logo",
                                infoDescription = "Show your business monogram/logo badge in the invoice header.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onCheckedChange = { checked ->
                                    val nextExtra = extra.copy(printShowLogo = checked)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Print Company Info", "Header", "Address")) {
                        item(key = "print_address") {
                            VyaparSwitchListRow(
                                label = "Address",
                                checked = extra.printShowAddress,
                                infoTitle = "Company Address",
                                infoDescription = "Show your shop or office address under the company header.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onCheckedChange = { checked ->
                                    val nextExtra = extra.copy(printShowAddress = checked)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Print Company Info", "Header", "Email")) {
                        item(key = "print_email") {
                            VyaparSwitchListRow(
                                label = "Email",
                                checked = extra.printShowEmail,
                                infoTitle = "Company Email",
                                infoDescription = "Include your business email address on printed bills.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onCheckedChange = { checked ->
                                    val nextExtra = extra.copy(printShowEmail = checked)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Print Company Info", "Header", "Phone number")) {
                        item(key = "print_phone") {
                            VyaparSwitchListRow(
                                label = "Phone number",
                                checked = extra.printShowPhone,
                                infoTitle = "Phone Number",
                                infoDescription = "Include your business phone number on printed invoices.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onCheckedChange = { checked ->
                                    val nextExtra = extra.copy(printShowPhone = checked)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Print Company Info", "Header", "TIN on Sale")) {
                        item(key = "print_tin_on_sale") {
                            VyaparSwitchListRow(
                                label = "TIN on Sale",
                                checked = extra.printTinOnSale,
                                infoTitle = "TIN / GST on Sale",
                                infoDescription = "Print your Tax Identification / GST number on Sale invoices.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onCheckedChange = { checked ->
                                    val nextExtra = extra.copy(printTinOnSale = checked)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Print Company Info", "Header", "Extra spaces on top of PDF")) {
                        item(key = "print_extra_top_spaces") {
                            VyaparStepperRow(
                                label = "Extra spaces on top of PDF",
                                value = extra.printExtraTopSpaces,
                                infoTitle = "Extra Spaces on Top of PDF",
                                infoDescription = "Add blank margin lines at the top when printing on pre-printed letterheads (0 to 10).",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onDecrement = {
                                    val nextExtra = extra.copy(printExtraTopSpaces = (extra.printExtraTopSpaces - 1).coerceAtLeast(0))
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                },
                                onIncrement = {
                                    val nextExtra = extra.copy(printExtraTopSpaces = (extra.printExtraTopSpaces + 1).coerceAtMost(10))
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Print Company Info", "Header", "Print Original/Duplicate")) {
                        item(key = "print_original_duplicate") {
                            VyaparSwitchListRow(
                                label = "Print Original/Duplicate",
                                checked = extra.printOriginalDuplicate,
                                infoTitle = "Print Original / Duplicate Label",
                                infoDescription = "Print 'ORIGINAL FOR RECIPIENT' badge on generated invoices.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onCheckedChange = { checked ->
                                    val nextExtra = extra.copy(printOriginalDuplicate = checked)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Print Company Info", "Header", "Change Transaction Names")) {
                        item(key = "print_change_tx_names") {
                            VyaparChevronRow(
                                label = "Change Transaction Names",
                                infoTitle = "Change Transaction Names",
                                infoDescription = "Customize headings printed for Sale Invoice, Estimate, and Delivery Challan.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onClick = { showTxNamesDialog = true }
                            )
                        }
                    }
                }

                if (showTotalsSec) {
                    item(key = "print_sec_totals") {
                        VyaparSectionHeader("Totals & Taxes")
                    }
                    if (matchesPrint("Totals", "Taxes", "Min. No. of rows in Item Table")) {
                        item(key = "print_min_table_rows") {
                            VyaparStepperRow(
                                label = "Min. No. of rows in Item Table",
                                value = extra.printMinTableRows,
                                infoTitle = "Minimum Rows in Item Table",
                                infoDescription = "Pad short invoices with empty table rows up to this minimum count (0 to 20).",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onDecrement = {
                                    val nextExtra = extra.copy(printMinTableRows = (extra.printMinTableRows - 1).coerceAtLeast(0))
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                },
                                onIncrement = {
                                    val nextExtra = extra.copy(printMinTableRows = (extra.printMinTableRows + 1).coerceAtMost(20))
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Totals", "Taxes", "Item Table Customization")) {
                        item(key = "print_item_table_custom") {
                            VyaparChevronRow(
                                label = "Item Table Customization",
                                infoTitle = "Item Table Customization",
                                infoDescription = "Choose which columns (Quantity, Rate, Discount, Tax) appear inside the invoice item table.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onClick = { showItemTableDialog = true }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Totals", "Taxes", "Total Item Quantity")) {
                        item(key = "print_total_item_qty") {
                            VyaparSwitchListRow(
                                label = "Total Item Quantity",
                                checked = extra.printTotalItemQty,
                                infoTitle = "Total Item Quantity",
                                infoDescription = "Display the total sum of item quantities below the item list.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onCheckedChange = { checked ->
                                    val nextExtra = extra.copy(printTotalItemQty = checked)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Totals", "Taxes", "Amount with Decimal")) {
                        item(key = "print_amount_decimal") {
                            VyaparSwitchListRow(
                                label = "Amount with Decimal(eg 0.00)",
                                checked = extra.printShowDecimal,
                                infoTitle = "Amount with Decimal",
                                infoDescription = "Print decimal digits on item rates and invoice totals.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onCheckedChange = { checked ->
                                    val nextExtra = extra.copy(printShowDecimal = checked)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Totals", "Taxes", "Received amount")) {
                        item(key = "print_received_amount") {
                            VyaparSwitchListRow(
                                label = "Received amount",
                                checked = extra.printShowReceived,
                                infoTitle = "Received Amount",
                                infoDescription = "Show paid/received amount row in the invoice total summary.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onCheckedChange = { checked ->
                                    val nextExtra = extra.copy(printShowReceived = checked)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Totals", "Taxes", "Balance amount")) {
                        item(key = "print_balance_amount") {
                            VyaparSwitchListRow(
                                label = "Balance amount",
                                checked = extra.printShowBalance,
                                infoTitle = "Balance Amount",
                                infoDescription = "Show remaining balance due for the invoice.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onCheckedChange = { checked ->
                                    val nextExtra = extra.copy(printShowBalance = checked)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Totals", "Taxes", "Print Current Balance of Party")) {
                        item(key = "print_party_current_balance") {
                            VyaparSwitchListRow(
                                label = "Print Current Balance of Party",
                                checked = extra.printPartyCurrentBalance,
                                infoTitle = "Print Current Balance of Party",
                                infoDescription = "Print the customer's overall running balance on the invoice.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onCheckedChange = { checked ->
                                    val nextExtra = extra.copy(printPartyCurrentBalance = checked)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Totals", "Taxes", "Tax details")) {
                        item(key = "print_tax_details") {
                            VyaparSwitchListRow(
                                label = "Tax details",
                                checked = extra.printShowTaxDetails,
                                infoTitle = "Tax Details",
                                infoDescription = "Include GST/Tax breakdown rows on printed bills.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onCheckedChange = { checked ->
                                    val nextExtra = extra.copy(printShowTaxDetails = checked)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Totals", "Taxes", "Amount Grouping")) {
                        item(key = "print_amount_grouping") {
                            VyaparSwitchListRow(
                                label = "Amount Grouping",
                                checked = extra.printAmountGrouping,
                                infoTitle = "Amount Grouping",
                                infoDescription = "Format large numbers with comma separators (e.g., 10,000.00).",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onCheckedChange = { checked ->
                                    val nextExtra = extra.copy(printAmountGrouping = checked)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Totals", "Taxes", "Amount in words format")) {
                        item(key = "print_words_format") {
                            VyaparDropdownRow(
                                label = "Amount in words format",
                                currentValue = wordsFormatLabel,
                                options = listOf(
                                    "Indian (Eg 1,00,00,000)" to "INDIAN",
                                    "International (Eg 10,000,000)" to "INTERNATIONAL",
                                    "None / Off" to "OFF"
                                ),
                                infoTitle = "Amount in Words Format",
                                infoDescription = "Choose Lakh/Crore (Indian) or Million/Billion (International) numbering when printing total amount in words.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onSelected = { fmt ->
                                    val nextExtra = extra.copy(
                                        printWordsFormat = fmt,
                                        printShowAmountWords = fmt != "OFF"
                                    )
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Totals", "Taxes", "You Saved")) {
                        item(key = "print_you_saved") {
                            VyaparSwitchListRow(
                                label = "You Saved",
                                checked = extra.printShowYouSaved,
                                infoTitle = "You Saved",
                                infoDescription = "Highlight total customer savings from discounts on the bill.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onCheckedChange = { checked ->
                                    val nextExtra = extra.copy(printShowYouSaved = checked)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                        }
                    }
                }

                if (showFooterSec) {
                    item(key = "print_sec_footer") {
                        VyaparSectionHeader("Footer")
                    }
                    if (matchesPrint("Footer", "Print description")) {
                        item(key = "print_footer_description") {
                            VyaparSwitchListRow(
                                label = "Print description",
                                checked = extra.printShowDescription,
                                infoTitle = "Print Description",
                                infoDescription = "Print footer description note at the bottom of invoices. Tap row to edit text.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onRowClick = { showTermsDialog = true },
                                onCheckedChange = { checked ->
                                    val nextExtra = extra.copy(printShowDescription = checked)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Footer", "Terms and conditions")) {
                        item(key = "print_terms_conditions") {
                            VyaparChevronRow(
                                label = "Terms and conditions",
                                infoTitle = "Terms & Conditions",
                                infoDescription = "Set terms & conditions, footer description, and thank-you message shown on invoices.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onClick = { showTermsDialog = true }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Footer", "Print Signature Text")) {
                        item(key = "print_signature_toggle") {
                            VyaparSwitchListRow(
                                label = "Print Signature Text",
                                checked = extra.printShowSignature,
                                infoTitle = "Print Signature Text",
                                infoDescription = "Include an authorized signatory block at the bottom right of invoices.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onCheckedChange = { checked ->
                                    val nextExtra = extra.copy(printShowSignature = checked)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Footer", "Set Custom Signature Text")) {
                        item(key = "print_custom_signature") {
                            VyaparChevronRow(
                                label = "Set Custom Signature Text",
                                infoTitle = "Set Custom Signature Text",
                                infoDescription = "Customize the label printed under the signature line (e.g., Authorized Signatory).",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onClick = { showSignatureDialog = true }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Footer", "Payment mode")) {
                        item(key = "print_payment_mode") {
                            VyaparSwitchListRow(
                                label = "Payment mode",
                                checked = extra.printShowPaymentMode,
                                infoTitle = "Payment Mode",
                                infoDescription = "Print the payment method (Cash, Bank/Online, Card, Cheque, Credit) on the invoice.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onCheckedChange = { checked ->
                                    val nextExtra = extra.copy(printShowPaymentMode = checked)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                    if (matchesPrint("Footer", "Print Acknowledgement")) {
                        item(key = "print_acknowledgement") {
                            VyaparSwitchListRow(
                                label = "Print Acknowledgement",
                                checked = extra.printAcknowledgement,
                                infoTitle = "Print Acknowledgement",
                                infoDescription = "Add a receiver acknowledgement signature strip at the bottom of printed invoices.",
                                onInfoClick = { t, d -> infoMessage = t to d },
                                onCheckedChange = { checked ->
                                    val nextExtra = extra.copy(printAcknowledgement = checked)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                }
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeSection) {
                    VyaparSettingsSection.TRANSACTION -> {
                        item(key = "tx_settings_card") {
                            SettingsCard(title = "Transaction Settings") {
                                SettingSwitchRow("Cash Sale by Default", extra.cashSaleDefault) { extra = extra.copy(cashSaleDefault = it) }
                                SettingSwitchRow("Billing Name of Parties", extra.billingNameOfParties) { extra = extra.copy(billingNameOfParties = it) }
                                SettingSwitchRow("PO Details on Invoice", extra.poDetailsEnabled) { extra = extra.copy(poDetailsEnabled = it) }
                                SettingSwitchRow("Add Time on Transactions", extra.addTimeOnTxn) { extra = extra.copy(addTimeOnTxn = it) }
                                SettingSwitchRow("Display Purchase Price", extra.displayPurchasePrice) { extra = extra.copy(displayPurchasePrice = it) }
                                SettingSwitchRow("Free Item Quantity", extra.freeItemQtyEnabled) { extra = extra.copy(freeItemQtyEnabled = it) }
                                SettingSwitchRow("Item Count Column", extra.itemCountEnabled) { extra = extra.copy(itemCountEnabled = it) }
                                SettingSwitchRow("Barcode Scanning / Lookup", extra.barcodeScanEnabled) { extra = extra.copy(barcodeScanEnabled = it) }
                                SettingSwitchRow("Transaction-wise Discount", extra.txWiseDiscountEnabled) { extra = extra.copy(txWiseDiscountEnabled = it) }
                            }
                        }

                        item(key = "more_tx_card") {
                            SettingsCard(title = "More Transaction Features & Prefixes") {
                                Text("Share Transaction As", style = MaterialTheme.typography.labelLarge)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("ASK" to "Ask me Everytime", "PDF" to "PDF", "TEXT" to "WhatsApp Text").forEach { (k, lbl) ->
                                        FilterChip(
                                            selected = extra.shareTransactionAs == k,
                                            onClick = { extra = extra.copy(shareTransactionAs = k) },
                                            label = { Text(lbl) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                                SettingSwitchRow("Discount during Payment", extra.discountDuringPayment) { extra = extra.copy(discountDuringPayment = it) }
                                SettingSwitchRow("Enable Invoice Preview", extra.invoicePreviewEnabled) { extra = extra.copy(invoicePreviewEnabled = it) }
                                SettingSwitchRow("Additional Fields", extra.additionalFieldsEnabled) { extra = extra.copy(additionalFieldsEnabled = it) }
                                SettingSwitchRow("Transportation Details", extra.transportDetailsEnabled) { extra = extra.copy(transportDetailsEnabled = it) }
                                SettingSwitchRow("Additional Charges", extra.additionalChargesEnabled) { extra = extra.copy(additionalChargesEnabled = it) }
                                SettingSwitchRow("Show Profit while making Sale Invoice", extra.showProfitOnSale) { extra = extra.copy(showProfitOnSale = it) }

                                Spacer(Modifier.height(4.dp))
                                Text("Transaction Prefixes", style = MaterialTheme.typography.titleSmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = invoicePrefix, onValueChange = { invoicePrefix = it.take(12) }, label = { Text("Sale") }, singleLine = true, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = extra.purchasePrefix, onValueChange = { extra = extra.copy(purchasePrefix = it.take(12)) }, label = { Text("Purchase") }, singleLine = true, modifier = Modifier.weight(1f))
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = extra.estimatePrefix, onValueChange = { extra = extra.copy(estimatePrefix = it.take(12)) }, label = { Text("Estimate") }, singleLine = true, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = extra.challanPrefix, onValueChange = { extra = extra.copy(challanPrefix = it.take(12)) }, label = { Text("Challan") }, singleLine = true, modifier = Modifier.weight(1f))
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = extra.saleOrderPrefix, onValueChange = { extra = extra.copy(saleOrderPrefix = it.take(12)) }, label = { Text("Sale Order") }, singleLine = true, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = extra.creditNotePrefix, onValueChange = { extra = extra.copy(creditNotePrefix = it.take(12)) }, label = { Text("Credit Note") }, singleLine = true, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    VyaparSettingsSection.TAXES -> {
                        item(key = "taxes_card") {
                            SettingsCard(title = "Taxes & GST / NTN Configuration") {
                                SettingSwitchRow("Enable GST / Tax on Bills", taxEnabled) { taxEnabled = it }
                                OutlinedTextField(
                                    value = gstin,
                                    onValueChange = { gstin = it.take(24) },
                                    label = { Text("GST / GSTIN Number") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = extra.ntnNumber,
                                        onValueChange = { extra = extra.copy(ntnNumber = it.take(24)) },
                                        label = { Text("NTN / STRN") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = defaultTaxRateText,
                                        onValueChange = { v ->
                                            defaultTaxRateText = v.filter { it.isDigit() || it == '.' }.take(6)
                                            defaultTaxRateText.toDoubleOrNull()?.let { parsed ->
                                                extra = extra.copy(defaultTaxRate = parsed.coerceIn(0.0, 100.0))
                                            }
                                        },
                                        label = { Text("Default Tax (%)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.weight(0.9f)
                                    )
                                }
                                SettingSwitchRow("Tax Inclusive by Default", extra.inclusiveTaxDefault) { extra = extra.copy(inclusiveTaxDefault = it) }
                                SettingSwitchRow("Transaction-wise Tax", extra.txWiseTaxEnabled) { extra = extra.copy(txWiseTaxEnabled = it) }
                                SettingSwitchRow("Item-wise Tax", extra.itemWiseTaxEnabled) { extra = extra.copy(itemWiseTaxEnabled = it) }
                            }
                        }
                    }

                    VyaparSettingsSection.PAYMENT_REMINDER -> {
                        item(key = "payment_reminder_card") {
                            SettingsCard(title = "Payment Reminder Settings") {
                                SettingSwitchRow("Enable Payment Reminders", extra.paymentReminderEnabled) {
                                    extra = extra.copy(paymentReminderEnabled = it)
                                }
                                SettingSwitchRow("Due Dates & Payment Terms", extra.dueDatesEnabled) {
                                    extra = extra.copy(dueDatesEnabled = it)
                                }
                                SettingSwitchRow("Link Payments to Invoices", extra.linkPaymentsEnabled) {
                                    extra = extra.copy(linkPaymentsEnabled = it)
                                }
                                Text("Remind Before Due Date", style = MaterialTheme.typography.labelLarge)
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(0 to "On Due Date", 1 to "1 Day Before", 3 to "3 Days Before", 7 to "7 Days Before").forEach { (days, lbl) ->
                                        FilterChip(
                                            selected = extra.paymentReminderDaysBefore == days,
                                            onClick = { extra = extra.copy(paymentReminderDaysBefore = days) },
                                            label = { Text(lbl) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = extra.paymentReminderMessage,
                                    onValueChange = { extra = extra.copy(paymentReminderMessage = it.take(200)) },
                                    label = { Text("WhatsApp Reminder Message") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    VyaparSettingsSection.PARTY -> {
                        item(key = "party_settings_card") {
                            SettingsCard(title = "Party Settings") {
                                SettingSwitchRow("TIN Number", extra.partyTinEnabled) { extra = extra.copy(partyTinEnabled = it) }
                                SettingSwitchRow("Party Grouping", extra.partyGroupingEnabled) { extra = extra.copy(partyGroupingEnabled = it) }
                                SettingSwitchRow("Party Additional Fields", extra.partyAdditionalFieldsEnabled) { extra = extra.copy(partyAdditionalFieldsEnabled = it) }
                                SettingSwitchRow("Party Shipping Address", extra.partyShippingEnabled) { extra = extra.copy(partyShippingEnabled = it) }
                                SettingSwitchRow("Invite parties to add themselves", extra.invitePartiesEnabled) { extra = extra.copy(invitePartiesEnabled = it) }
                                SettingSwitchRow("Loyalty Points", extra.loyaltyPointsEnabled) { extra = extra.copy(loyaltyPointsEnabled = it) }
                            }
                        }
                    }

                    VyaparSettingsSection.ITEM -> {
                        item(key = "item_settings_card") {
                            SettingsCard(title = "Item Settings") {
                                SettingSwitchRow("Stock Maintenance", extra.stockMaintenanceEnabled) { extra = extra.copy(stockMaintenanceEnabled = it) }
                                SettingSwitchRow("Manufacturing Notes / BOM", extra.manufacturingEnabled) { extra = extra.copy(manufacturingEnabled = it) }
                                SettingSwitchRow("Item Units", extra.itemUnitsEnabled) { extra = extra.copy(itemUnitsEnabled = it) }
                                OutlinedTextField(
                                    value = extra.defaultItemUnit,
                                    onValueChange = { extra = extra.copy(defaultItemUnit = it.take(16)) },
                                    label = { Text("Default Unit (e.g. Pcs, Kg)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                SettingSwitchRow("Item Category", extra.itemCategoryEnabled) { extra = extra.copy(itemCategoryEnabled = it) }
                                SettingSwitchRow("Party-wise Item Rate", extra.partyWiseRateEnabled) { extra = extra.copy(partyWiseRateEnabled = it) }
                                SettingSwitchRow("Wholesale Price", extra.wholesalePriceEnabled) { extra = extra.copy(wholesalePriceEnabled = it) }
                                SettingSwitchRow("Item-wise Tax", extra.itemWiseTaxEnabled) { extra = extra.copy(itemWiseTaxEnabled = it) }
                                SettingSwitchRow("Item-wise Discount", extra.itemWiseDiscountEnabled) { extra = extra.copy(itemWiseDiscountEnabled = it) }
                                SettingSwitchRow("Update Sale Price from TXN", extra.updateSalePriceFromTxn) { extra = extra.copy(updateSalePriceFromTxn = it) }
                                SettingSwitchRow("Additional Item Fields", extra.itemAdditionalFieldsEnabled) { extra = extra.copy(itemAdditionalFieldsEnabled = it) }
                                SettingSwitchRow("Item Description", extra.itemDescriptionEnabled) { extra = extra.copy(itemDescriptionEnabled = it) }
                            }
                        }
                    }

                    VyaparSettingsSection.GENERAL, VyaparSettingsSection.INVOICE_PRINT, VyaparSettingsSection.USER_MANAGEMENT, null -> Unit
                }

                item(key = "settings_save_row") {
                    Button(
                        onClick = { commitAll() },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("save_settings_button")
                    ) {
                        Text(if (isSaving) "Saving..." else "Save All Settings", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Dialog 1: Theme Picker Dialog
    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("Change RJ Vyapar Theme") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        ThemeColorOption.entries.forEach { option ->
                            val selected = activeColor == option
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onQuickThemeChange(option, activeMode) }
                                    .padding(6.dp)
                                    .testTag("theme_color_${option.name.lowercase()}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color(option.hexPreview))
                                        .then(
                                            if (selected) {
                                                Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                            } else {
                                                Modifier
                                            }
                                        )
                                ) {
                                    if (selected) {
                                        Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (option == ThemeColorOption.VYAPAR_RED) "Standard" else option.label.split(" ").first(),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeModeOption.entries.forEach { mode ->
                            FilterChip(
                                selected = activeMode == mode,
                                onClick = { onQuickThemeChange(activeColor, mode) },
                                label = { Text(mode.label) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    Text("Home Display Theme", style = MaterialTheme.typography.labelLarge)
                    val resolvedHomeStyle = extra.resolvedHomeStyle()
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "SKY_LEDGER" to "Sky Blue",
                            "CLASSIC" to "Classic White",
                            "DASHBOARD" to "Dashboard"
                        ).forEach { (styleKey, styleLabel) ->
                            FilterChip(
                                selected = resolvedHomeStyle == styleKey,
                                onClick = {
                                    val nextExtra = extra.copy(
                                        homeDisplayStyle = styleKey,
                                        homeDisplaySetByUser = true
                                    )
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                },
                                label = { Text(styleLabel) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("home_display_${styleKey.lowercase()}")
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) { Text("Done") }
            }
        )
    }

    // Dialog 2: Passcode / Security Dialog
    if (showPasscodeDialog) {
        var tempPin by remember(passcodePin) { mutableStateOf(passcodePin) }
        var tempEditDelete by remember(passcodeEditDelete) { mutableStateOf(passcodeEditDelete) }
        AlertDialog(
            onDismissRequest = { showPasscodeDialog = false },
            title = { Text("Passcode Lock Setup") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = tempPin,
                        onValueChange = { tempPin = it.filter { c -> c.isDigit() }.take(6) },
                        label = { Text("4-6 Digit PIN Passcode") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    SettingSwitchRow("Passcode required for Edit / Delete", tempEditDelete) {
                        tempEditDelete = it
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = tempPin.length >= 4,
                    onClick = {
                        passcodePin = tempPin
                        passcodeEditDelete = tempEditDelete
                        passcodeEnabled = true
                        onSaveSettings(
                            buildUpdatedSettings(
                                overridePasscodeEnabled = true,
                                overridePasscodePin = tempPin,
                                overridePasscodeEditDelete = tempEditDelete
                            )
                        )
                        showPasscodeDialog = false
                    }
                ) { Text("Save PIN") }
            },
            dismissButton = {
                TextButton(onClick = { showPasscodeDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Dialog 3: Multifirm, Business Profile & Bank Settings Dialog
    if (showMultifirmDialog) {
        AlertDialog(
            onDismissRequest = { showMultifirmDialog = false },
            title = { Text("Multifirm & Business Details") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SettingSwitchRow("Multiform / Multi-Firm Mode", extra.multiformEnabled) {
                        extra = extra.copy(multiformEnabled = it)
                    }
                    Text("Country / Region", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Pakistan", "India", "UAE", "Other").forEach { c ->
                            FilterChip(
                                selected = extra.country.equals(c, ignoreCase = true),
                                onClick = { extra = extra.copy(country = c) },
                                label = { Text(c) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    OutlinedTextField(value = extra.firmPrefix, onValueChange = { extra = extra.copy(firmPrefix = it.take(40)) }, label = { Text("Firm Prefix") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = businessName, onValueChange = { businessName = it.take(80) }, label = { Text("Business Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = ownerName, onValueChange = { ownerName = it.take(80) }, label = { Text("Owner Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it.take(24) }, label = { Text("Phone") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = email, onValueChange = { email = it.take(80) }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it.take(200) }, label = { Text("Shop Address") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bankName, onValueChange = { bankName = it.take(60) }, label = { Text("Bank Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bankAcc, onValueChange = { bankAcc = it.take(40) }, label = { Text("Account Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = ifsc, onValueChange = { ifsc = it.take(20) }, label = { Text("IFSC / IBAN Code") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = upiId, onValueChange = { upiId = it.take(80) }, label = { Text("UPI / Raast / JazzCash ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        commitAll()
                        showMultifirmDialog = false
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showMultifirmDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Dialog 4: Setting Info Tooltip Dialog
    infoMessage?.let { (title, desc) ->
        AlertDialog(
            onDismissRequest = { infoMessage = null },
            title = { Text(title) },
            text = { Text(desc) },
            confirmButton = {
                TextButton(onClick = { infoMessage = null }) { Text("OK") }
            }
        )
    }

    // Dialog 5: Invoice Print Theme & Colors
    if (showPrintThemeDialog) {
        val printThemes = listOf(
            Triple("CLASSIC_TEAL", "Classic Teal", 0xFF0E7490L),
            Triple("VYAPAR_RED", "Vyapar Red", 0xFFD32F2FL),
            Triple("ROYAL_BLUE", "Royal Blue", 0xFF1565C0L),
            Triple("EMERALD", "Emerald Green", 0xFF0F6B4EL),
            Triple("SLATE", "Slate Executive", 0xFF334155L)
        )
        AlertDialog(
            onDismissRequest = { showPrintThemeDialog = false },
            title = { Text("Change Theme and Colors") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    printThemes.forEach { (key, title, colorHex) ->
                        val selected = extra.printThemeColor == key
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    val nextExtra = extra.copy(printThemeColor = key)
                                    extra = nextExtra
                                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                                    showPrintThemeDialog = false
                                }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(colorHex))
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            if (selected) {
                                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrintThemeDialog = false }) { Text("Close") }
            }
        )
    }

    // Dialog 6: Company Info / Header Editor
    if (showCompanyHeaderDialog) {
        AlertDialog(
            onDismissRequest = { showCompanyHeaderDialog = false },
            title = { Text("Company Info / Header") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = businessName, onValueChange = { businessName = it.take(80) }, label = { Text("Company Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it.take(200) }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it.take(24) }, label = { Text("Phone Number") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = email, onValueChange = { email = it.take(80) }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = gstin, onValueChange = { gstin = it.take(24) }, label = { Text("GST / TIN Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    commitAll()
                    showCompanyHeaderDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showCompanyHeaderDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Dialog 7: Change Transaction Names
    if (showTxNamesDialog) {
        var saleTitle by remember(extra.printSaleTitle) { mutableStateOf(extra.printSaleTitle) }
        var estTitle by remember(extra.printEstimateTitle) { mutableStateOf(extra.printEstimateTitle) }
        var challanTitle by remember(extra.printChallanTitle) { mutableStateOf(extra.printChallanTitle) }
        AlertDialog(
            onDismissRequest = { showTxNamesDialog = false },
            title = { Text("Change Transaction Names") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = saleTitle, onValueChange = { saleTitle = it.take(40) }, label = { Text("Sale Invoice Heading") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = estTitle, onValueChange = { estTitle = it.take(40) }, label = { Text("Estimate / Quotation Heading") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = challanTitle, onValueChange = { challanTitle = it.take(40) }, label = { Text("Delivery Challan Heading") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    val nextExtra = extra.copy(
                        printSaleTitle = saleTitle.ifBlank { "Sale Invoice" },
                        printEstimateTitle = estTitle.ifBlank { "Estimate / Quotation" },
                        printChallanTitle = challanTitle.ifBlank { "Delivery Challan" }
                    )
                    extra = nextExtra
                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                    showTxNamesDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showTxNamesDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Dialog 8: Item Table Customization
    if (showItemTableDialog) {
        AlertDialog(
            onDismissRequest = { showItemTableDialog = false },
            title = { Text("Item Table Customization") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SettingSwitchRow("Quantity Column", extra.printColQty) {
                        val nextExtra = extra.copy(printColQty = it)
                        extra = nextExtra
                        onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                    }
                    SettingSwitchRow("Rate / Unit Price Column", extra.printColRate) {
                        val nextExtra = extra.copy(printColRate = it)
                        extra = nextExtra
                        onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                    }
                    SettingSwitchRow("Discount Column", extra.printColDiscount) {
                        val nextExtra = extra.copy(printColDiscount = it)
                        extra = nextExtra
                        onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                    }
                    SettingSwitchRow("Tax Column", extra.printColTax) {
                        val nextExtra = extra.copy(printColTax = it)
                        extra = nextExtra
                        onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showItemTableDialog = false }) { Text("Done") }
            }
        )
    }

    // Dialog 9: Terms, Description & Thank You Message
    if (showTermsDialog) {
        var tempDesc by remember(extra.printDescription) { mutableStateOf(extra.printDescription) }
        var tempTerms by remember(extra.printTerms) { mutableStateOf(extra.printTerms) }
        var tempThankYou by remember(extra.thankYouMessage) { mutableStateOf(extra.thankYouMessage) }
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = { Text("Terms & Description") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = tempTerms, onValueChange = { tempTerms = it.take(250) }, label = { Text("Terms & Conditions") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tempDesc, onValueChange = { tempDesc = it.take(200) }, label = { Text("Footer Description") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tempThankYou, onValueChange = { tempThankYou = it.take(120) }, label = { Text("Thank You Message") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    val nextExtra = extra.copy(
                        printDescription = tempDesc,
                        printTerms = tempTerms,
                        thankYouMessage = tempThankYou
                    )
                    extra = nextExtra
                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                    showTermsDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showTermsDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Dialog 10: Set Custom Signature Text
    if (showSignatureDialog) {
        var tempSig by remember(extra.printSignatureText) { mutableStateOf(extra.printSignatureText) }
        AlertDialog(
            onDismissRequest = { showSignatureDialog = false },
            title = { Text("Set Custom Signature Text") },
            text = {
                OutlinedTextField(
                    value = tempSig,
                    onValueChange = { tempSig = it.take(60) },
                    label = { Text("Signature Text") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val nextExtra = extra.copy(printSignatureText = tempSig.ifBlank { "Authorized Signatory" })
                    extra = nextExtra
                    onSaveSettings(buildUpdatedSettings(overrideExtra = nextExtra))
                    showSignatureDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSignatureDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Dialog 11: Sample Invoice Preview
    if (showSampleInvoiceDialog) {
        val sampleTx = remember(settings) {
            com.example.data.VyaparTransaction(
                invoiceNumber = "INV-101",
                partyName = "Sample Customer",
                dateKey = VyaparFormatters.todayDateKey(),
                subtotal = 1500.0,
                discountAmount = 100.0,
                taxAmount = 252.0,
                totalAmount = 1652.0,
                paidAmount = 1000.0,
                balanceAmount = 652.0,
                lineItems = listOf(
                    com.example.data.VyaparLineItem(
                        itemName = "Sample Product",
                        qty = 2.0,
                        unit = "Pcs",
                        rate = 750.0,
                        lineTotal = 1500.0
                    )
                )
            )
        }
        InvoicePrintPreviewDialog(
            tx = sampleTx,
            settings = buildUpdatedSettings(),
            onDismiss = { showSampleInvoiceDialog = false }
        )
    }
}

@Composable
private fun VyaparSectionHeader(
    title: String,
    trailingAction: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
            .padding(start = 18.dp, end = 6.dp, top = if (trailingAction == null) 10.dp else 2.dp, bottom = if (trailingAction == null) 10.dp else 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        trailingAction?.invoke()
    }
}

@Composable
private fun SettingLabelWithInfo(
    label: String,
    infoTitle: String? = null,
    infoDescription: String? = null,
    onInfoClick: ((String, String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (infoTitle != null && infoDescription != null && onInfoClick != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onInfoClick(infoTitle, infoDescription) }
                    .padding(horizontal = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "$label info",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun <T> VyaparDropdownRow(
    label: String,
    currentValue: String,
    options: List<Pair<String, T>>,
    infoTitle: String? = null,
    infoDescription: String? = null,
    onInfoClick: ((String, String) -> Unit)? = null,
    onSelected: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
                .heightIn(min = 56.dp)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingLabelWithInfo(
                label = label,
                infoTitle = infoTitle,
                infoDescription = infoDescription,
                onInfoClick = onInfoClick,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = currentValue,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.ArrowDropDown,
                contentDescription = "Select $label",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { (title, value) ->
                DropdownMenuItem(
                    text = { Text(title) },
                    onClick = {
                        expanded = false
                        onSelected(value)
                    }
                )
            }
        }
    }
}

@Composable
private fun VyaparStepperRow(
    label: String,
    value: Int,
    infoTitle: String? = null,
    infoDescription: String? = null,
    onInfoClick: ((String, String) -> Unit)? = null,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingLabelWithInfo(
            label = label,
            infoTitle = infoTitle,
            infoDescription = infoDescription,
            onInfoClick = onInfoClick,
            modifier = Modifier.weight(1f)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDecrement) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = "Decrease $label",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "$value",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textDecoration = TextDecoration.Underline,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
            IconButton(onClick = onIncrement) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Increase $label",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun VyaparSwitchListRow(
    label: String,
    checked: Boolean,
    infoTitle: String? = null,
    infoDescription: String? = null,
    onInfoClick: ((String, String) -> Unit)? = null,
    onRowClick: (() -> Unit)? = null,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onRowClick != null) Modifier.clickable(onClick = onRowClick) else Modifier)
            .heightIn(min = 56.dp)
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingLabelWithInfo(
            label = label,
            infoTitle = infoTitle,
            infoDescription = infoDescription,
            onInfoClick = onInfoClick,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun VyaparClickableValueRow(
    label: String,
    valueText: String,
    showDropdownArrow: Boolean,
    infoTitle: String? = null,
    infoDescription: String? = null,
    onInfoClick: ((String, String) -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingLabelWithInfo(
            label = label,
            infoTitle = infoTitle,
            infoDescription = infoDescription,
            onInfoClick = onInfoClick,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = valueText,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (showDropdownArrow) {
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.ArrowDropDown,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun VyaparChevronRow(
    label: String,
    infoTitle: String? = null,
    infoDescription: String? = null,
    onInfoClick: ((String, String) -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingLabelWithInfo(
            label = label,
            infoTitle = infoTitle,
            infoDescription = infoDescription,
            onInfoClick = onInfoClick,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun SettingsMenuRow(
    section: VyaparSettingsSection,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    val label = if (lang == AppLanguage.UR) section.urTitle else section.title
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 60.dp)
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag("settings_row_${section.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = section.icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(18.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (section.showNewBadge) {
            Spacer(modifier = Modifier.width(10.dp))
            Surface(
                color = PayRed,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = "NEW",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
