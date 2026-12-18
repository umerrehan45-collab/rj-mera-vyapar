package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityLogEntry
import com.example.data.AppLanguage
import com.example.data.BusinessSettings
import com.example.data.CompanyTag
import com.example.data.DEFAULT_COMPANY_ID
import com.example.data.FixedAsset
import com.example.data.ImportedItemDraft
import com.example.data.ImportedPartyDraft
import com.example.data.ItemType
import com.example.data.ParsedBackupBundle
import com.example.data.PartyType
import com.example.data.PaymentAccount
import com.example.data.PaymentMode
import com.example.data.STATUS_ACTIVE
import com.example.data.STATUS_TRASHED
import com.example.data.StaffRole
import com.example.data.ThemeColorOption
import com.example.data.ThemeModeOption
import com.example.data.TransactionType
import com.example.data.UserRoleMember
import com.example.data.VyaparCompany
import com.example.data.VyaparExtraConfig
import com.example.data.VyaparFormatters
import com.example.data.VyaparItem
import com.example.data.VyaparLineItem
import com.example.data.VyaparParty
import com.example.data.VyaparRepository
import com.example.data.VyaparTransaction
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class VyaparDestination(val label: String, val urLabel: String) {
    HOME("Home", "ہوم"),
    BUSINESS_DASHBOARD("Business Dashboard", "بزنس ڈیش بورڈ"),
    PARTIES("Parties", "پارٹیاں"),
    ITEMS("Items", "اسٹاک آئٹمز"),
    SALE("Sale List", "سیل لسٹ"),
    PURCHASE("Purchase List", "پرچیز لسٹ"),
    ORDERS_ESTIMATES("Orders & Estimates", "آرڈر اور ایسٹیمیٹ"),
    CHALLAN_RETURNS("Challan & Returns", "چالان اور واپسی"),
    EXPENSES("Expenses & Income", "خرچے اور آمدنی"),
    CASH_BANK("Cash & Bank", "کیش اور بینک"),
    FIXED_ASSETS("Fixed Assets", "فکسڈ اثاثے"),
    STOCK_TRANSFER("Stock Transfer", "اسٹاک ٹرانسفر"),
    COMPANIES("Manage Companies", "کمپنیاں / دکانیں"),
    ONLINE_STORE("My Online Store", "میری آن لائن دکان"),
    SYNC_DESKTOP("Sync & Desktop", "سنک اور ڈیسک ٹاپ"),
    BACKUP_RESTORE("Backup / Restore", "بیک اپ / ری اسٹور"),
    USER_MANAGEMENT("User Management", "یوزر مینجمنٹ"),
    UTILITIES("Utilities", "یوٹیلیٹیز"),
    REPORTS("Reports", "رپورٹس"),
    SETTINGS("Settings", "سیٹنگز");

    fun displayLabel(lang: AppLanguage): String = if (lang == AppLanguage.UR) urLabel else label
}

sealed interface VyaparUiState {
    data object Loading : VyaparUiState
    data class Success(
        val allCompanies: List<VyaparCompany>,
        val allParties: List<VyaparParty>,
        val allItems: List<VyaparItem>,
        val allTransactions: List<VyaparTransaction>,
        val allFixedAssets: List<FixedAsset>,
        val allUserRoles: List<UserRoleMember>,
        val activityLogs: List<ActivityLogEntry>,
        val settings: BusinessSettings
    ) : VyaparUiState {

        val activeCompanyId: String
            get() = settings.activeCompanyId.ifBlank { DEFAULT_COMPANY_ID }

        val activeCompany: VyaparCompany?
            get() = allCompanies.firstOrNull { it.id == activeCompanyId }

        val effectiveBusinessName: String
            get() = activeCompany?.name?.ifBlank { settings.businessName } ?: settings.businessName

        val extra: VyaparExtraConfig
            get() = settings.extraConfig()

        val lang: AppLanguage
            get() = settings.resolvedLanguage()

        val strings: AppStrings
            get() = stringsFor(lang)

        // Company-scoped active records (legacy empty companyId falls into DEFAULT_COMPANY_ID)
        private fun matchesCompany(cid: String): Boolean {
            val normalized = cid.ifBlank { DEFAULT_COMPANY_ID }
            return normalized == activeCompanyId
        }

        val parties: List<VyaparParty>
            get() = allParties.filter { it.activeRecord() && matchesCompany(it.companyId) }

        val items: List<VyaparItem>
            get() = allItems.filter { it.activeRecord() && matchesCompany(it.companyId) }

        val transactions: List<VyaparTransaction>
            get() = allTransactions.filter { it.activeRecord() && matchesCompany(it.companyId) }

        val fixedAssets: List<FixedAsset>
            get() = allFixedAssets.filter { it.activeRecord() && matchesCompany(it.companyId) }

        val userRoles: List<UserRoleMember>
            get() = allUserRoles.filter { matchesCompany(it.companyId) }

        val trashedParties: List<VyaparParty>
            get() = allParties.filter { !it.activeRecord() && matchesCompany(it.companyId) }

        val trashedItems: List<VyaparItem>
            get() = allItems.filter { !it.activeRecord() && matchesCompany(it.companyId) }

        val trashedTransactions: List<VyaparTransaction>
            get() = allTransactions.filter { !it.activeRecord() && matchesCompany(it.companyId) }

        val totalToReceive: Double
            get() = parties.filter { it.balance > 0.0 }.sumOf { it.balance }

        val totalToPay: Double
            get() = parties.filter { it.balance < 0.0 }.sumOf { -it.balance }

        val monthSaleTotal: Double
            get() {
                val month = VyaparFormatters.currentMonthPrefix()
                return transactions
                    .filter { it.resolvedType() == TransactionType.SALE && it.dateKey.startsWith(month) }
                    .sumOf { it.totalAmount }
            }

        val totalSaleAll: Double
            get() = transactions.filter { it.resolvedType() == TransactionType.SALE }.sumOf { it.totalAmount }

        val totalPurchaseAll: Double
            get() = transactions.filter { it.resolvedType() == TransactionType.PURCHASE }.sumOf { it.totalAmount }

        val totalExpenseAll: Double
            get() = transactions.filter { it.resolvedType() == TransactionType.EXPENSE }.sumOf { it.totalAmount }

        val totalOtherIncomeAll: Double
            get() = transactions.filter { it.resolvedType() == TransactionType.OTHER_INCOME }.sumOf { it.totalAmount }

        val netProfitAll: Double
            get() = totalSaleAll + totalOtherIncomeAll - totalPurchaseAll - totalExpenseAll

        val totalStockValue: Double
            get() = items.sumOf { it.stockValue() }

        val totalFixedAssetValue: Double
            get() = fixedAssets.sumOf { it.currentValue() }

        val lowStockItems: List<VyaparItem>
            get() = items.filter { it.lowStockAlertTriggered() }

        val cashInHand: Double
            get() = transactions
                .filter { it.resolvedPaymentAccount() == PaymentAccount.CASH && it.resolvedType() != TransactionType.BANK_ADJUST }
                .sumOf { cashSignedAmount(it) }

        val bankBalance: Double
            get() = transactions
                .filter { it.resolvedPaymentAccount() == PaymentAccount.BANK || it.resolvedType() == TransactionType.BANK_ADJUST }
                .sumOf { cashSignedAmount(it) }

        private fun cashSignedAmount(tx: VyaparTransaction): Double = when (tx.resolvedType()) {
            TransactionType.SALE -> tx.paidAmount
            TransactionType.PAYMENT_IN -> tx.totalAmount
            TransactionType.OTHER_INCOME -> tx.totalAmount
            TransactionType.PURCHASE -> -tx.paidAmount
            TransactionType.PAYMENT_OUT -> -tx.totalAmount
            TransactionType.EXPENSE -> -tx.totalAmount
            TransactionType.SALE_RETURN -> -tx.paidAmount
            TransactionType.PURCHASE_RETURN -> tx.paidAmount
            TransactionType.CASH_ADJUST -> tx.totalAmount
            TransactionType.BANK_ADJUST -> tx.totalAmount
            else -> 0.0
        }

        fun nextInvoiceNumber(txType: TransactionType): String {
            val e = extra
            val prefix = when (txType) {
                TransactionType.SALE -> settings.invoicePrefix
                TransactionType.PURCHASE -> e.purchasePrefix
                TransactionType.SALE_ORDER -> e.saleOrderPrefix
                TransactionType.PURCHASE_ORDER -> e.purchaseOrderPrefix
                TransactionType.ESTIMATE -> e.estimatePrefix
                TransactionType.DELIVERY_CHALLAN -> e.challanPrefix
                TransactionType.SALE_RETURN -> e.creditNotePrefix
                TransactionType.PAYMENT_IN -> e.paymentInPrefix
                else -> txType.prefix
            }
            val count = transactions.count { it.resolvedType() == txType } + 1
            return "$prefix$count"
        }
    }

    data class Error(val message: String) : VyaparUiState
}

data class VyaparControlsState(
    val activeDestination: VyaparDestination = VyaparDestination.HOME,
    val selectedPartyForDetail: VyaparParty? = null,
    val isSaving: Boolean = false,
    val isAppUnlocked: Boolean = false,
    val snackbarMessage: String? = null
)

class VyaparViewModel(
    private val repository: VyaparRepository,
    val currentUserId: String
) : ViewModel() {

    private val coreStream = combine(
        repository.observeCompanies(),
        repository.observeParties(),
        repository.observeItems(),
        repository.observeTransactions(),
        repository.observeBusinessSettings()
    ) { companies, parties, items, transactions, settings ->
        CoreBundle(companies, parties, items, transactions, settings)
    }

    private val secondaryStream = combine(
        repository.observeFixedAssets(),
        repository.observeUserRoles(),
        repository.observeActivityLogs()
    ) { assets, roles, logs ->
        SecondaryBundle(assets, roles, logs)
    }

    val uiState: StateFlow<VyaparUiState> = combine(coreStream, secondaryStream) { core, sec ->
        VyaparUiState.Success(
            allCompanies = core.companies,
            allParties = core.parties,
            allItems = core.items,
            allTransactions = core.transactions,
            allFixedAssets = sec.assets,
            allUserRoles = sec.roles,
            activityLogs = sec.logs,
            settings = core.settings
        ) as VyaparUiState
    }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing Vyapar streams for $currentUserId: ${rootError.message}", rootError)
            emit(
                VyaparUiState.Success(
                    allCompanies = emptyList(),
                    allParties = emptyList(),
                    allItems = emptyList(),
                    allTransactions = emptyList(),
                    allFixedAssets = emptyList(),
                    allUserRoles = emptyList(),
                    activityLogs = emptyList(),
                    settings = BusinessSettings(userId = currentUserId)
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = VyaparUiState.Loading
        )

    private val _controls = MutableStateFlow(VyaparControlsState())
    val controls: StateFlow<VyaparControlsState> = _controls.asStateFlow()

    fun unlockApp() {
        _controls.update { it.copy(isAppUnlocked = true) }
    }

    fun navigateTo(destination: VyaparDestination) {
        _controls.update {
            it.copy(
                activeDestination = destination,
                selectedPartyForDetail = null
            )
        }
    }

    fun openPartyDetail(party: VyaparParty?) {
        _controls.update { it.copy(selectedPartyForDetail = party) }
    }

    fun clearSnackbar() {
        _controls.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(message: String) {
        _controls.update { it.copy(snackbarMessage = message) }
    }

    private fun currentSuccess(): VyaparUiState.Success? = uiState.value as? VyaparUiState.Success

    private fun activeCompanyId(): String = currentSuccess()?.activeCompanyId ?: DEFAULT_COMPANY_ID

    // --- Companies ---

    fun saveCompany(
        companyId: String?,
        name: String,
        phone: String,
        email: String,
        gstin: String,
        address: String,
        companyTag: CompanyTag,
        switchImmediately: Boolean = true,
        onComplete: () -> Unit = {}
    ) {
        launchSave("Company saved") {
            repository.saveCompany(companyId, name, phone, email, gstin, address, companyTag).map { newId ->
                if (switchImmediately) {
                    val cur = currentSuccess()?.settings ?: BusinessSettings(userId = currentUserId)
                    repository.saveBusinessSettings(cur.copy(activeCompanyId = newId, businessName = name.trim()))
                }
                onComplete()
            }
        }
    }

    fun switchCompany(company: VyaparCompany) {
        val cur = currentSuccess()?.settings ?: BusinessSettings(userId = currentUserId)
        saveBusinessSettings(
            settings = cur.copy(
                activeCompanyId = company.id,
                businessName = company.name
            ),
            successMsg = "Switched to ${company.name}"
        )
    }

    // --- Parties ---

    fun saveParty(
        partyId: String?,
        name: String,
        phone: String,
        email: String,
        gstin: String,
        tinNumber: String,
        partyGroup: String,
        address: String,
        shippingAddress: String,
        customField: String,
        partyType: PartyType,
        balance: Double,
        loyaltyPoints: Double,
        onComplete: () -> Unit = {}
    ) {
        launchSave("Party saved") {
            repository.saveParty(
                activeCompanyId(), partyId, name, phone, email, gstin,
                tinNumber, partyGroup, address, shippingAddress, customField,
                partyType, balance, loyaltyPoints
            ).also { if (it.isSuccess) onComplete() }
        }
    }

    fun trashParty(partyId: String) {
        launchSave("Party moved to Recycle Bin") {
            repository.setPartyStatus(partyId, STATUS_TRASHED, activeCompanyId()).also {
                if (it.isSuccess) _controls.update { c -> c.copy(selectedPartyForDetail = null) }
            }
        }
    }

    fun restoreParty(partyId: String) {
        launchSave("Party restored") {
            repository.setPartyStatus(partyId, STATUS_ACTIVE, activeCompanyId())
        }
    }

    fun deletePartyPermanently(partyId: String) {
        launchSave("Party permanently deleted") {
            repository.deletePartyPermanently(partyId)
        }
    }

    // --- Items ---

    fun saveItem(
        itemId: String?,
        name: String,
        itemType: ItemType,
        category: String,
        unit: String,
        hsnCode: String,
        barcode: String,
        salePrice: Double,
        wholesalePrice: Double,
        purchasePrice: Double,
        taxPercent: Double,
        stockQty: Double,
        minStockAlert: Double,
        partyRatesSummary: String,
        description: String,
        manufacturingNotes: String,
        customField: String,
        onComplete: () -> Unit = {}
    ) {
        launchSave("Item saved") {
            repository.saveItem(
                activeCompanyId(), itemId, name, itemType, category, unit, hsnCode, barcode,
                salePrice, wholesalePrice, purchasePrice, taxPercent, stockQty, minStockAlert,
                partyRatesSummary, description, manufacturingNotes, customField
            ).also { if (it.isSuccess) onComplete() }
        }
    }

    fun adjustItemStock(itemId: String, deltaQty: Double) {
        launchSave("Stock updated") { repository.adjustItemStock(itemId, deltaQty) }
    }

    fun trashItem(itemId: String) {
        launchSave("Item moved to Recycle Bin") {
            repository.setItemStatus(itemId, STATUS_TRASHED, activeCompanyId())
        }
    }

    fun restoreItem(itemId: String) {
        launchSave("Item restored") {
            repository.setItemStatus(itemId, STATUS_ACTIVE, activeCompanyId())
        }
    }

    fun deleteItemPermanently(itemId: String) {
        launchSave("Item permanently deleted") {
            repository.deleteItemPermanently(itemId)
        }
    }

    fun transferStock(
        targetCompany: VyaparCompany,
        sourceItem: VyaparItem,
        transferQty: Double,
        notes: String,
        onComplete: () -> Unit = {}
    ) {
        val successState = currentSuccess() ?: return
        val existingTarget = successState.allItems.firstOrNull {
            it.activeRecord() &&
                it.companyId == targetCompany.id &&
                it.name.equals(sourceItem.name, ignoreCase = true)
        }
        launchSave("Stock transferred to ${targetCompany.name}") {
            repository.transferStockBetweenStores(
                sourceCompanyId = activeCompanyId(),
                targetCompanyId = targetCompany.id,
                targetCompanyName = targetCompany.name,
                sourceItem = sourceItem,
                existingTargetItem = existingTarget,
                transferQty = transferQty,
                notes = notes
            ).also { if (it.isSuccess) onComplete() }
        }
    }

    // --- Transactions ---

    fun createTransaction(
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
        lineItems: List<VyaparLineItem>,
        onComplete: (VyaparTransaction?) -> Unit = {}
    ) {
        val extra = currentSuccess()?.extra ?: VyaparExtraConfig()
        launchSave("${txType.label} saved") {
            repository.createTransaction(
                companyId = activeCompanyId(),
                txType = txType,
                invoiceNumber = invoiceNumber,
                partyId = partyId,
                partyName = partyName,
                dateKey = dateKey,
                dueDate = dueDate,
                paymentTerms = paymentTerms,
                paymentMode = paymentMode,
                paymentAccount = paymentAccount,
                poNumber = poNumber,
                transportDetails = transportDetails,
                additionalField = additionalField,
                linkedTxId = linkedTxId,
                printAmountOnChallan = printAmountOnChallan,
                subtotal = subtotal,
                discountAmount = discountAmount,
                taxAmount = taxAmount,
                additionalCharges = additionalCharges,
                totalAmount = totalAmount,
                paidAmount = paidAmount,
                notes = notes,
                lineItems = lineItems,
                updateItemSalePrice = extra.updateSalePriceFromTxn,
                awardLoyaltyPoints = extra.loyaltyPointsEnabled
            ).map { createdTx ->
                onComplete(createdTx)
            }
        }
    }

    fun convertToFinalInvoice(sourceTx: VyaparTransaction) {
        val targetType = if (sourceTx.resolvedType() == TransactionType.PURCHASE_ORDER) {
            TransactionType.PURCHASE
        } else {
            TransactionType.SALE
        }
        val nextNo = currentSuccess()?.nextInvoiceNumber(targetType) ?: "${targetType.prefix}1"
        createTransaction(
            txType = targetType,
            invoiceNumber = nextNo,
            partyId = sourceTx.partyId,
            partyName = sourceTx.partyName,
            dateKey = VyaparFormatters.todayDateKey(),
            dueDate = sourceTx.dueDate,
            paymentTerms = sourceTx.paymentTerms,
            paymentMode = sourceTx.resolvedPaymentMode(),
            paymentAccount = sourceTx.resolvedPaymentAccount(),
            poNumber = sourceTx.invoiceNumber,
            transportDetails = sourceTx.transportDetails,
            additionalField = sourceTx.additionalField,
            linkedTxId = sourceTx.id,
            printAmountOnChallan = true,
            subtotal = sourceTx.subtotal,
            discountAmount = sourceTx.discountAmount,
            taxAmount = sourceTx.taxAmount,
            additionalCharges = sourceTx.additionalCharges,
            totalAmount = sourceTx.totalAmount,
            paidAmount = if (sourceTx.paidAmount > 0) sourceTx.paidAmount else sourceTx.totalAmount,
            notes = "Converted from ${sourceTx.resolvedType().label} #${sourceTx.invoiceNumber}",
            lineItems = sourceTx.lineItems
        )
    }

    fun trashTransaction(tx: VyaparTransaction) {
        launchSave("${tx.resolvedType().shortLabel} moved to Recycle Bin") {
            repository.setTransactionTrashStatus(tx, toTrash = true)
        }
    }

    fun restoreTransaction(tx: VyaparTransaction) {
        launchSave("${tx.resolvedType().shortLabel} restored") {
            repository.setTransactionTrashStatus(tx, toTrash = false)
        }
    }

    fun deleteTransactionPermanently(txId: String) {
        launchSave("Entry permanently deleted") {
            repository.deleteTransactionPermanently(txId)
        }
    }

    // --- Fixed Assets ---

    fun saveFixedAsset(
        assetId: String?,
        name: String,
        category: String,
        purchaseDate: String,
        purchaseValue: Double,
        depreciationPercent: Double,
        notes: String,
        onComplete: () -> Unit = {}
    ) {
        launchSave("Fixed asset saved") {
            repository.saveFixedAsset(
                activeCompanyId(), assetId, name, category, purchaseDate, purchaseValue, depreciationPercent, notes
            ).also { if (it.isSuccess) onComplete() }
        }
    }

    fun deleteFixedAsset(assetId: String) {
        launchSave("Asset removed") { repository.setFixedAssetStatus(assetId, STATUS_TRASHED) }
    }

    // --- User Management ---

    fun saveUserRole(
        memberId: String?,
        memberName: String,
        role: StaffRole,
        canViewReports: Boolean,
        canEditTransactions: Boolean,
        canDeleteTransactions: Boolean,
        canManageSettings: Boolean,
        activeStatus: String,
        onComplete: () -> Unit = {}
    ) {
        launchSave("User permission saved") {
            repository.saveUserRole(
                activeCompanyId(), memberId, memberName, role,
                canViewReports, canEditTransactions, canDeleteTransactions, canManageSettings, activeStatus
            ).also { if (it.isSuccess) onComplete() }
        }
    }

    fun deleteUserRole(memberId: String) {
        launchSave("User removed") { repository.deleteUserRole(memberId) }
    }

    // --- Imports, Backup & Settings ---

    fun importItems(drafts: List<ImportedItemDraft>, sourceLabel: String, onComplete: () -> Unit = {}) {
        launchSave("Items imported from $sourceLabel") {
            repository.importItemsBatch(activeCompanyId(), drafts, sourceLabel).map {
                onComplete()
            }
        }
    }

    fun importParties(drafts: List<ImportedPartyDraft>, onComplete: () -> Unit = {}) {
        launchSave("Parties imported") {
            repository.importPartiesBatch(activeCompanyId(), drafts).map {
                onComplete()
            }
        }
    }

    fun restoreBackup(jsonText: String, onComplete: () -> Unit = {}) {
        launchSave("Backup restored successfully") {
            repository.restoreFromBackupJson(activeCompanyId(), jsonText).map {
                onComplete()
            }
        }
    }

    fun restoreParsedBackup(bundle: ParsedBackupBundle, onComplete: () -> Unit = {}) {
        launchSave("Restored ${bundle.totalCount} records (${bundle.sourceFormat})") {
            repository.restoreFromParsedBackup(activeCompanyId(), bundle).map {
                onComplete()
            }
        }
    }

    fun markBackupCompleted() {
        val cur = currentSuccess()?.settings ?: BusinessSettings(userId = currentUserId)
        val updatedExtra = cur.extraConfig().copy(
            lastBackupText = "${VyaparFormatters.todayDateKey()} ${VyaparFormatters.currentTimeText()}"
        )
        saveBusinessSettings(
            settings = cur.copy(configJson = updatedExtra.toJsonString()),
            successMsg = "Cloud backup updated"
        )
    }

    fun saveBusinessSettings(
        settings: BusinessSettings,
        successMsg: String = "Settings saved",
        onComplete: () -> Unit = {}
    ) {
        launchSave(successMsg) {
            repository.saveBusinessSettings(settings).also { if (it.isSuccess) onComplete() }
        }
    }

    fun quickUpdateTheme(themeColor: ThemeColorOption, themeMode: ThemeModeOption) {
        val current = currentSuccess()?.settings ?: BusinessSettings(userId = currentUserId)
        saveBusinessSettings(
            settings = current.copy(themeColor = themeColor.name, themeMode = themeMode.name),
            successMsg = "Theme updated"
        )
    }

    fun switchLanguage(language: AppLanguage) {
        val current = currentSuccess()?.settings ?: BusinessSettings(userId = currentUserId)
        saveBusinessSettings(
            settings = current.copy(appLanguage = language.code),
            successMsg = if (language == AppLanguage.UR) "زبان اردو میں تبدیل ہو گئی" else "Language changed to English"
        )
    }

    private fun launchSave(successMessage: String, block: suspend () -> Result<Unit>) {
        if (_controls.value.isSaving) return
        _controls.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val result = block()
            result.fold(
                onSuccess = {
                    _controls.update { it.copy(isSaving = false, snackbarMessage = successMessage) }
                },
                onFailure = { error ->
                    _controls.update {
                        it.copy(
                            isSaving = false,
                            snackbarMessage = error.localizedMessage ?: "Operation failed"
                        )
                    }
                }
            )
        }
    }

    private data class CoreBundle(
        val companies: List<VyaparCompany>,
        val parties: List<VyaparParty>,
        val items: List<VyaparItem>,
        val transactions: List<VyaparTransaction>,
        val settings: BusinessSettings
    )

    private data class SecondaryBundle(
        val assets: List<FixedAsset>,
        val roles: List<UserRoleMember>,
        val logs: List<ActivityLogEntry>
    )

    private companion object {
        const val TAG = "VyaparVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
