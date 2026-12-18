package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONObject
import kotlin.math.abs

class VyaparRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid ?: "local_vyapar_user_id"
    }

    private fun logFlowError(error: Throwable, uid: String, path: String): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
    }

    // --- Real-time Streams ---

    fun observeCompanies(): Flow<List<VyaparCompany>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/companies"
        emitAll(
            db.collection("users").document(uid).collection("companies")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        VyaparCompany::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    android.util.Log.w("VyaparRepository", "observeCompanies: ${error.message}")
                    emit(emptyList())
                }
        )
    }

    fun observeParties(): Flow<List<VyaparParty>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/parties"
        emitAll(
            db.collection("users").document(uid).collection("parties")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        VyaparParty::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.name.lowercase() }
                }
                .catch { error ->
                    android.util.Log.w("VyaparRepository", "observeParties: ${error.message}")
                    emit(emptyList())
                }
        )
    }

    fun observeItems(): Flow<List<VyaparItem>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/items"
        emitAll(
            db.collection("users").document(uid).collection("items")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        VyaparItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.name.lowercase() }
                }
                .catch { error ->
                    android.util.Log.w("VyaparRepository", "observeItems: ${error.message}")
                    emit(emptyList())
                }
        )
    }

    fun observeTransactions(): Flow<List<VyaparTransaction>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/transactions"
        emitAll(
            db.collection("users").document(uid).collection("transactions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        VyaparTransaction::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<VyaparTransaction> { it.dateKey }
                            .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                    )
                }
                .catch { error ->
                    android.util.Log.w("VyaparRepository", "observeTransactions: ${error.message}")
                    emit(emptyList())
                }
        )
    }

    fun observeFixedAssets(): Flow<List<FixedAsset>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/fixed_assets"
        emitAll(
            db.collection("users").document(uid).collection("fixed_assets")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FixedAsset::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.name.lowercase() }
                }
                .catch { error ->
                    android.util.Log.w("VyaparRepository", "observeFixedAssets: ${error.message}")
                    emit(emptyList())
                }
        )
    }

    fun observeUserRoles(): Flow<List<UserRoleMember>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/user_roles"
        emitAll(
            db.collection("users").document(uid).collection("user_roles")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UserRoleMember::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.memberName.lowercase() }
                }
                .catch { error ->
                    android.util.Log.w("VyaparRepository", "observeUserRoles: ${error.message}")
                    emit(emptyList())
                }
        )
    }

    fun observeActivityLogs(): Flow<List<ActivityLogEntry>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/activity_logs"
        emitAll(
            db.collection("users").document(uid).collection("activity_logs")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ActivityLogEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                        .take(100)
                }
                .catch { error ->
                    android.util.Log.w("VyaparRepository", "observeActivityLogs: ${error.message}")
                    emit(emptyList())
                }
        )
    }

    fun observeBusinessSettings(): Flow<BusinessSettings> = flow {
        val uid = requireUserId()
        val path = "users/$uid/settings/$SETTINGS_DOC_ID"
        emitAll(
            db.collection("users").document(uid).collection("settings").document(SETTINGS_DOC_ID)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            BusinessSettings::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: BusinessSettings(userId = uid)
                    } else {
                        BusinessSettings(userId = uid)
                    }
                }
                .catch { error ->
                    android.util.Log.w("VyaparRepository", "observeBusinessSettings: ${error.message}")
                    emit(BusinessSettings(userId = uid))
                }
        )
    }

    private fun appendActivityLogToBatch(
        batch: com.google.firebase.firestore.WriteBatch,
        uid: String,
        companyId: String,
        actionTitle: String,
        details: String
    ) {
        val logRef = db.collection("users").document(uid).collection("activity_logs").document()
        batch.set(
            logRef,
            mapOf(
                "userId" to uid,
                "companyId" to companyId.ifBlank { DEFAULT_COMPANY_ID }.take(128),
                "actorName" to (auth.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "Owner").take(80),
                "actionTitle" to actionTitle.trim().ifEmpty { "Action" }.take(100),
                "details" to details.trim().take(250),
                "dateKey" to VyaparFormatters.todayDateKey(),
                "timeText" to VyaparFormatters.currentTimeText(),
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
    }

    // --- Companies CRUD ---

    suspend fun saveCompany(
        companyId: String?,
        name: String,
        phone: String,
        email: String,
        gstin: String,
        address: String,
        companyTag: CompanyTag
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/companies/${companyId ?: "new"}"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(80)
            require(cleanName.isNotEmpty()) { "Company name is required" }

            val col = db.collection("users").document(uid).collection("companies")
            val docRef = if (companyId.isNullOrBlank()) col.document() else col.document(companyId)
            docPath = docRef.path

            val exists = if (companyId.isNullOrBlank()) false else docRef.get().await().exists()
            val batch = db.batch()
            if (!exists) {
                batch.set(
                    docRef,
                    mapOf(
                        "userId" to uid,
                        "name" to cleanName,
                        "phone" to phone.trim().take(24),
                        "email" to email.trim().take(80),
                        "gstin" to gstin.trim().take(24),
                        "address" to address.trim().take(200),
                        "companyTag" to companyTag.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                appendActivityLogToBatch(batch, uid, docRef.id, "Created company $cleanName", companyTag.label)
            } else {
                batch.update(
                    docRef,
                    mapOf(
                        "name" to cleanName,
                        "phone" to phone.trim().take(24),
                        "email" to email.trim().take(80),
                        "gstin" to gstin.trim().take(24),
                        "address" to address.trim().take(200),
                        "companyTag" to companyTag.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                appendActivityLogToBatch(batch, uid, docRef.id, "Updated company $cleanName", companyTag.label)
            }
            batch.commit().await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- Party CRUD + Recycle Bin ---

    suspend fun saveParty(
        companyId: String,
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
        loyaltyPoints: Double
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/parties/${partyId ?: "new"}"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(80)
            require(cleanName.isNotEmpty()) { "Party name is required" }
            val cid = companyId.ifBlank { DEFAULT_COMPANY_ID }.take(128)

            val col = db.collection("users").document(uid).collection("parties")
            val batch = db.batch()
            if (partyId.isNullOrBlank()) {
                val docRef = col.document()
                docPath = docRef.path
                batch.set(
                    docRef,
                    mapOf(
                        "userId" to uid,
                        "companyId" to cid,
                        "name" to cleanName,
                        "phone" to phone.trim().take(24),
                        "email" to email.trim().take(80),
                        "gstin" to gstin.trim().take(24),
                        "tinNumber" to tinNumber.trim().take(24),
                        "partyGroup" to partyGroup.trim().take(40),
                        "address" to address.trim().take(200),
                        "shippingAddress" to shippingAddress.trim().take(200),
                        "customField" to customField.trim().take(120),
                        "partyType" to partyType.name,
                        "balance" to balance.coerceIn(-1_000_000_000.0, 1_000_000_000.0),
                        "loyaltyPoints" to loyaltyPoints.coerceIn(0.0, 10_000_000.0),
                        "recordStatus" to STATUS_ACTIVE,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                appendActivityLogToBatch(batch, uid, cid, "Added party $cleanName", partyType.label)
            } else {
                val docRef = col.document(partyId)
                docPath = docRef.path
                batch.update(
                    docRef,
                    mapOf(
                        "companyId" to cid,
                        "name" to cleanName,
                        "phone" to phone.trim().take(24),
                        "email" to email.trim().take(80),
                        "gstin" to gstin.trim().take(24),
                        "tinNumber" to tinNumber.trim().take(24),
                        "partyGroup" to partyGroup.trim().take(40),
                        "address" to address.trim().take(200),
                        "shippingAddress" to shippingAddress.trim().take(200),
                        "customField" to customField.trim().take(120),
                        "partyType" to partyType.name,
                        "balance" to balance.coerceIn(-1_000_000_000.0, 1_000_000_000.0),
                        "loyaltyPoints" to loyaltyPoints.coerceIn(0.0, 10_000_000.0),
                        "recordStatus" to STATUS_ACTIVE,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                appendActivityLogToBatch(batch, uid, cid, "Updated party $cleanName", partyType.label)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setPartyStatus(partyId: String, status: String, companyId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/parties/$partyId"
        return try {
            val uid = requireUserId()
            require(partyId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("parties").document(partyId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "companyId" to companyId.ifBlank { DEFAULT_COMPANY_ID }.take(128),
                    "recordStatus" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePartyPermanently(partyId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/parties/$partyId"
        return try {
            val uid = requireUserId()
            require(partyId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("parties").document(partyId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Item / Stock CRUD + Recycle Bin + Stock Transfer ---

    suspend fun saveItem(
        companyId: String,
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
        customField: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/items/${itemId ?: "new"}"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(100)
            require(cleanName.isNotEmpty()) { "Item name is required" }
            val cleanUnit = unit.trim().ifEmpty { "Pcs" }.take(20)
            val cid = companyId.ifBlank { DEFAULT_COMPANY_ID }.take(128)

            val col = db.collection("users").document(uid).collection("items")
            val batch = db.batch()
            if (itemId.isNullOrBlank()) {
                val docRef = col.document()
                docPath = docRef.path
                batch.set(
                    docRef,
                    mapOf(
                        "userId" to uid,
                        "companyId" to cid,
                        "name" to cleanName,
                        "itemType" to itemType.name,
                        "category" to category.trim().take(40),
                        "unit" to cleanUnit,
                        "hsnCode" to hsnCode.trim().take(20),
                        "barcode" to barcode.trim().take(48),
                        "salePrice" to salePrice.coerceIn(0.0, 100_000_000.0),
                        "wholesalePrice" to wholesalePrice.coerceIn(0.0, 100_000_000.0),
                        "purchasePrice" to purchasePrice.coerceIn(0.0, 100_000_000.0),
                        "taxPercent" to taxPercent.coerceIn(0.0, 100.0),
                        "stockQty" to stockQty.coerceIn(-10_000_000.0, 100_000_000.0),
                        "minStockAlert" to minStockAlert.coerceIn(0.0, 10_000_000.0),
                        "partyRatesSummary" to partyRatesSummary.trim().take(300),
                        "description" to description.trim().take(250),
                        "manufacturingNotes" to manufacturingNotes.trim().take(250),
                        "customField" to customField.trim().take(120),
                        "recordStatus" to STATUS_ACTIVE,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                appendActivityLogToBatch(batch, uid, cid, "Added item $cleanName", "Qty: $stockQty $cleanUnit")
            } else {
                val docRef = col.document(itemId)
                docPath = docRef.path
                batch.update(
                    docRef,
                    mapOf(
                        "companyId" to cid,
                        "name" to cleanName,
                        "itemType" to itemType.name,
                        "category" to category.trim().take(40),
                        "unit" to cleanUnit,
                        "hsnCode" to hsnCode.trim().take(20),
                        "barcode" to barcode.trim().take(48),
                        "salePrice" to salePrice.coerceIn(0.0, 100_000_000.0),
                        "wholesalePrice" to wholesalePrice.coerceIn(0.0, 100_000_000.0),
                        "purchasePrice" to purchasePrice.coerceIn(0.0, 100_000_000.0),
                        "taxPercent" to taxPercent.coerceIn(0.0, 100.0),
                        "stockQty" to stockQty.coerceIn(-10_000_000.0, 100_000_000.0),
                        "minStockAlert" to minStockAlert.coerceIn(0.0, 10_000_000.0),
                        "partyRatesSummary" to partyRatesSummary.trim().take(300),
                        "description" to description.trim().take(250),
                        "manufacturingNotes" to manufacturingNotes.trim().take(250),
                        "customField" to customField.trim().take(120),
                        "recordStatus" to STATUS_ACTIVE,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                appendActivityLogToBatch(batch, uid, cid, "Updated item $cleanName", "Sale: $salePrice")
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adjustItemStock(itemId: String, deltaQty: Double): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/items/$itemId"
        return try {
            val uid = requireUserId()
            require(itemId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("items").document(itemId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "stockQty" to FieldValue.increment(deltaQty),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setItemStatus(itemId: String, status: String, companyId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/items/$itemId"
        return try {
            val uid = requireUserId()
            require(itemId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("items").document(itemId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "companyId" to companyId.ifBlank { DEFAULT_COMPANY_ID }.take(128),
                    "recordStatus" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteItemPermanently(itemId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/items/$itemId"
        return try {
            val uid = requireUserId()
            require(itemId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("items").document(itemId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun transferStockBetweenStores(
        sourceCompanyId: String,
        targetCompanyId: String,
        targetCompanyName: String,
        sourceItem: VyaparItem,
        existingTargetItem: VyaparItem?,
        transferQty: Double,
        notes: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/items/${sourceItem.id}"
        return try {
            val uid = requireUserId()
            require(transferQty > 0.0) { "Transfer quantity must be positive" }
            require(sourceCompanyId != targetCompanyId) { "Select a different target store" }
            val userRoot = db.collection("users").document(uid)
            val batch = db.batch()

            // Deduct from source
            val srcRef = userRoot.collection("items").document(sourceItem.id)
            docPath = srcRef.path
            batch.update(
                srcRef,
                mapOf(
                    "stockQty" to FieldValue.increment(-transferQty),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            // Add or create in target store
            if (existingTargetItem != null) {
                val tgtRef = userRoot.collection("items").document(existingTargetItem.id)
                batch.update(
                    tgtRef,
                    mapOf(
                        "stockQty" to FieldValue.increment(transferQty),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                val tgtRef = userRoot.collection("items").document()
                batch.set(
                    tgtRef,
                    mapOf(
                        "userId" to uid,
                        "companyId" to targetCompanyId,
                        "name" to sourceItem.name,
                        "itemType" to sourceItem.itemType,
                        "category" to sourceItem.category,
                        "unit" to sourceItem.unit,
                        "hsnCode" to sourceItem.hsnCode,
                        "barcode" to sourceItem.barcode,
                        "salePrice" to sourceItem.salePrice,
                        "wholesalePrice" to sourceItem.wholesalePrice,
                        "purchasePrice" to sourceItem.purchasePrice,
                        "taxPercent" to sourceItem.taxPercent,
                        "stockQty" to transferQty,
                        "minStockAlert" to sourceItem.minStockAlert,
                        "partyRatesSummary" to sourceItem.partyRatesSummary,
                        "description" to sourceItem.description,
                        "manufacturingNotes" to sourceItem.manufacturingNotes,
                        "customField" to sourceItem.customField,
                        "recordStatus" to STATUS_ACTIVE,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            // Record STOCK_TRANSFER transaction
            val txRef = userRoot.collection("transactions").document()
            val value = transferQty * sourceItem.purchasePrice
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "companyId" to sourceCompanyId,
                    "txType" to TransactionType.STOCK_TRANSFER.name,
                    "invoiceNumber" to "TRN-${System.currentTimeMillis() % 10000}",
                    "partyId" to targetCompanyId,
                    "partyName" to "To: $targetCompanyName".take(80),
                    "dateKey" to VyaparFormatters.todayDateKey(),
                    "dueDate" to "",
                    "paymentTerms" to "",
                    "txTime" to VyaparFormatters.currentTimeText(),
                    "paymentMode" to PaymentMode.CASH.name,
                    "paymentAccount" to PaymentAccount.CASH.name,
                    "poNumber" to "",
                    "transportDetails" to "",
                    "additionalField" to "",
                    "linkedTxId" to "",
                    "printAmountOnChallan" to true,
                    "subtotal" to value,
                    "discountAmount" to 0.0,
                    "taxAmount" to 0.0,
                    "additionalCharges" to 0.0,
                    "totalAmount" to value,
                    "paidAmount" to value,
                    "balanceAmount" to 0.0,
                    "notes" to notes.ifBlank { "Transferred ${VyaparFormatters.formatQty(transferQty)} ${sourceItem.unit} of ${sourceItem.name}" }.take(250),
                    "lineItems" to listOf(
                        VyaparLineItem(
                            itemId = sourceItem.id,
                            itemName = sourceItem.name,
                            unit = sourceItem.unit,
                            qty = transferQty,
                            rate = sourceItem.purchasePrice,
                            lineTotal = value
                        ).toMap()
                    ),
                    "recordStatus" to STATUS_ACTIVE,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            appendActivityLogToBatch(
                batch,
                uid,
                sourceCompanyId,
                "Stock Transfer: ${sourceItem.name}",
                "Qty $transferQty -> $targetCompanyName"
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- Atomic Transactions + Conversion + Recycle Bin ---

    suspend fun createTransaction(
        companyId: String,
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
        updateItemSalePrice: Boolean = false,
        awardLoyaltyPoints: Boolean = false
    ): Result<VyaparTransaction> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/transactions"
        return try {
            val uid = requireUserId()
            val cid = companyId.ifBlank { DEFAULT_COMPANY_ID }.take(128)
            val cleanPartyName = partyName.trim().ifEmpty { "Cash Party" }.take(80)
            require(DAY_KEY_REGEX.matches(dateKey)) { "Invalid date format" }
            require(totalAmount >= 0.0) { "Total amount cannot be negative" }
            val boundedItems = lineItems.take(50)
            val balanceAmount = (totalAmount - paidAmount).coerceAtLeast(0.0)

            val userRoot = db.collection("users").document(uid)
            val txRef = userRoot.collection("transactions").document()
            docPath = txRef.path

            val nowTimeText = VyaparFormatters.currentTimeText()
            val cleanInv = invoiceNumber.trim().take(32)
            val cleanPartyId = partyId.trim().take(128)
            val cleanDueDate = dueDate.trim().take(16)
            val cleanTerms = paymentTerms.trim().take(40)
            val cleanPo = poNumber.trim().take(40)
            val cleanTransport = transportDetails.trim().take(160)
            val cleanAddField = additionalField.trim().take(120)
            val cleanLinkedId = linkedTxId.trim().take(128)
            val cleanNotes = notes.trim().take(250)
            val cleanSubtotal = subtotal.coerceAtLeast(0.0)
            val cleanDiscount = discountAmount.coerceAtLeast(0.0)
            val cleanTax = taxAmount.coerceAtLeast(0.0)
            val cleanCharges = additionalCharges.coerceAtLeast(0.0)
            val cleanTotal = totalAmount.coerceAtLeast(0.0)
            val cleanPaid = paidAmount.coerceAtLeast(0.0)

            val batch = db.batch()
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "companyId" to cid,
                    "txType" to txType.name,
                    "invoiceNumber" to cleanInv,
                    "partyId" to cleanPartyId,
                    "partyName" to cleanPartyName,
                    "dateKey" to dateKey,
                    "dueDate" to cleanDueDate,
                    "paymentTerms" to cleanTerms,
                    "txTime" to nowTimeText,
                    "paymentMode" to paymentMode.name,
                    "paymentAccount" to paymentAccount.name,
                    "poNumber" to cleanPo,
                    "transportDetails" to cleanTransport,
                    "additionalField" to cleanAddField,
                    "linkedTxId" to cleanLinkedId,
                    "printAmountOnChallan" to printAmountOnChallan,
                    "subtotal" to cleanSubtotal,
                    "discountAmount" to cleanDiscount,
                    "taxAmount" to cleanTax,
                    "additionalCharges" to cleanCharges,
                    "totalAmount" to cleanTotal,
                    "paidAmount" to cleanPaid,
                    "balanceAmount" to balanceAmount,
                    "notes" to cleanNotes,
                    "lineItems" to boundedItems.map { it.toMap() },
                    "recordStatus" to STATUS_ACTIVE,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            // Update Party balance + loyalty points
            if (partyId.isNotBlank()) {
                val partyBalanceDelta = partyBalanceDeltaFor(txType, totalAmount, balanceAmount)
                val loyaltyDelta = if (awardLoyaltyPoints && txType == TransactionType.SALE) {
                    (totalAmount / 100.0).coerceAtLeast(0.0)
                } else 0.0
                if (abs(partyBalanceDelta) > 0.001 || loyaltyDelta > 0.01) {
                    val partyRef = userRoot.collection("parties").document(partyId)
                    val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
                    if (abs(partyBalanceDelta) > 0.001) {
                        updates["balance"] = FieldValue.increment(partyBalanceDelta)
                    }
                    if (loyaltyDelta > 0.01) {
                        updates["loyaltyPoints"] = FieldValue.increment(loyaltyDelta)
                    }
                    batch.update(partyRef, updates)
                }
            }

            // Link Payment to Invoice if linkedTxId points to an unpaid bill
            if (linkedTxId.isNotBlank() && (txType == TransactionType.PAYMENT_IN || txType == TransactionType.PAYMENT_OUT)) {
                val linkedRef = userRoot.collection("transactions").document(linkedTxId)
                val linkedSnap = linkedRef.get().await()
                if (linkedSnap.exists()) {
                    val oldPaid = (linkedSnap.getDouble("paidAmount") ?: 0.0)
                    val oldTotal = (linkedSnap.getDouble("totalAmount") ?: 0.0)
                    val newPaid = (oldPaid + totalAmount).coerceAtMost(oldTotal)
                    val newBal = (oldTotal - newPaid).coerceAtLeast(0.0)
                    batch.update(
                        linkedRef,
                        mapOf(
                            "paidAmount" to newPaid,
                            "balanceAmount" to newBal,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            // Update Item stock atomically (including Sale Return & Purchase Return!)
            val stockMultiplier = stockDirectionFor(txType)
            if (stockMultiplier != 0.0) {
                val qtyByItemId = boundedItems
                    .filter { it.itemId.isNotBlank() && (it.qty + it.freeQty) > 0.0 }
                    .groupBy { it.itemId }
                qtyByItemId.forEach { (itemId, entries) ->
                    val totalQty = entries.sumOf { it.qty + it.freeQty }
                    val itemRef = userRoot.collection("items").document(itemId)
                    val itemUpdates = mutableMapOf<String, Any>(
                        "stockQty" to FieldValue.increment(totalQty * stockMultiplier),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (updateItemSalePrice && txType == TransactionType.SALE) {
                        val lastRate = entries.last().rate
                        if (lastRate > 0.0) {
                            itemUpdates["salePrice"] = lastRate
                        }
                    }
                    batch.update(itemRef, itemUpdates)
                }
            }

            appendActivityLogToBatch(
                batch,
                uid,
                cid,
                "Created ${txType.label} $invoiceNumber",
                "$cleanPartyName • ${VyaparFormatters.formatAmount(totalAmount)}"
            )
            batch.commit().await()
            Result.success(
                VyaparTransaction(
                    id = txRef.id,
                    userId = uid,
                    companyId = cid,
                    txType = txType.name,
                    invoiceNumber = cleanInv,
                    partyId = cleanPartyId,
                    partyName = cleanPartyName,
                    dateKey = dateKey,
                    dueDate = cleanDueDate,
                    paymentTerms = cleanTerms,
                    txTime = nowTimeText,
                    paymentMode = paymentMode.name,
                    paymentAccount = paymentAccount.name,
                    poNumber = cleanPo,
                    transportDetails = cleanTransport,
                    additionalField = cleanAddField,
                    linkedTxId = cleanLinkedId,
                    printAmountOnChallan = printAmountOnChallan,
                    subtotal = cleanSubtotal,
                    discountAmount = cleanDiscount,
                    taxAmount = cleanTax,
                    additionalCharges = cleanCharges,
                    totalAmount = cleanTotal,
                    paidAmount = cleanPaid,
                    balanceAmount = balanceAmount,
                    notes = cleanNotes,
                    lineItems = boundedItems,
                    recordStatus = STATUS_ACTIVE
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setTransactionTrashStatus(tx: VyaparTransaction, toTrash: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/transactions/${tx.id}"
        return try {
            val uid = requireUserId()
            require(tx.id.isNotBlank())
            val userRoot = db.collection("users").document(uid)
            val txRef = userRoot.collection("transactions").document(tx.id)
            docPath = txRef.path

            val txType = tx.resolvedType()
            val sign = if (toTrash) -1.0 else 1.0
            val partyDelta = sign * partyBalanceDeltaFor(txType, tx.totalAmount, tx.balanceAmount)
            val stockMultiplier = sign * stockDirectionFor(txType)

            val batch = db.batch()
            batch.update(
                txRef,
                mapOf(
                    "companyId" to tx.companyId.ifBlank { DEFAULT_COMPANY_ID }.take(128),
                    "recordStatus" to if (toTrash) STATUS_TRASHED else STATUS_ACTIVE,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (tx.partyId.isNotBlank() && abs(partyDelta) > 0.001) {
                val partyRef = userRoot.collection("parties").document(tx.partyId)
                if (partyRef.get().await().exists()) {
                    batch.update(
                        partyRef,
                        mapOf(
                            "balance" to FieldValue.increment(partyDelta),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            if (stockMultiplier != 0.0) {
                val qtyByItemId = tx.lineItems
                    .filter { it.itemId.isNotBlank() && (it.qty + it.freeQty) > 0.0 }
                    .groupBy { it.itemId }
                    .mapValues { (_, items) -> items.sumOf { it.qty + it.freeQty } }
                for ((itemId, totalQty) in qtyByItemId) {
                    val itemRef = userRoot.collection("items").document(itemId)
                    if (itemRef.get().await().exists()) {
                        batch.update(
                            itemRef,
                            mapOf(
                                "stockQty" to FieldValue.increment(totalQty * stockMultiplier),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
            }

            appendActivityLogToBatch(
                batch,
                uid,
                tx.companyId,
                if (toTrash) "Moved to Recycle Bin: ${tx.invoiceNumber}" else "Restored: ${tx.invoiceNumber}",
                tx.partyName
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTransactionPermanently(txId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/transactions/$txId"
        return try {
            val uid = requireUserId()
            require(txId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("transactions").document(txId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun stockDirectionFor(txType: TransactionType): Double = when (txType) {
        TransactionType.SALE, TransactionType.PURCHASE_RETURN -> -1.0
        TransactionType.PURCHASE, TransactionType.SALE_RETURN -> 1.0
        else -> 0.0
    }

    private fun partyBalanceDeltaFor(
        txType: TransactionType,
        totalAmount: Double,
        balanceAmount: Double
    ): Double = when (txType) {
        TransactionType.SALE -> balanceAmount
        TransactionType.PURCHASE -> -balanceAmount
        TransactionType.PAYMENT_IN -> -totalAmount
        TransactionType.PAYMENT_OUT -> totalAmount
        TransactionType.SALE_RETURN -> -balanceAmount
        TransactionType.PURCHASE_RETURN -> balanceAmount
        else -> 0.0
    }

    // --- Fixed Assets (FA) ---

    suspend fun saveFixedAsset(
        companyId: String,
        assetId: String?,
        name: String,
        category: String,
        purchaseDate: String,
        purchaseValue: Double,
        depreciationPercent: Double,
        notes: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/fixed_assets/${assetId ?: "new"}"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(80)
            require(cleanName.isNotEmpty()) { "Asset name is required" }
            val cid = companyId.ifBlank { DEFAULT_COMPANY_ID }.take(128)
            val col = db.collection("users").document(uid).collection("fixed_assets")
            if (assetId.isNullOrBlank()) {
                val ref = col.document()
                docPath = ref.path
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "companyId" to cid,
                        "name" to cleanName,
                        "category" to category.trim().take(40),
                        "purchaseDate" to purchaseDate.trim().take(16),
                        "purchaseValue" to purchaseValue.coerceIn(0.0, 1_000_000_000.0),
                        "depreciationPercent" to depreciationPercent.coerceIn(0.0, 100.0),
                        "notes" to notes.trim().take(200),
                        "recordStatus" to STATUS_ACTIVE,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val ref = col.document(assetId)
                docPath = ref.path
                ref.update(
                    mapOf(
                        "companyId" to cid,
                        "name" to cleanName,
                        "category" to category.trim().take(40),
                        "purchaseDate" to purchaseDate.trim().take(16),
                        "purchaseValue" to purchaseValue.coerceIn(0.0, 1_000_000_000.0),
                        "depreciationPercent" to depreciationPercent.coerceIn(0.0, 100.0),
                        "notes" to notes.trim().take(200),
                        "recordStatus" to STATUS_ACTIVE,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setFixedAssetStatus(assetId: String, status: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/fixed_assets/$assetId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("fixed_assets").document(assetId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "recordStatus" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- User Management (Roles & Permissions) ---

    suspend fun saveUserRole(
        companyId: String,
        memberId: String?,
        memberName: String,
        role: StaffRole,
        canViewReports: Boolean,
        canEditTransactions: Boolean,
        canDeleteTransactions: Boolean,
        canManageSettings: Boolean,
        activeStatus: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/user_roles/${memberId ?: "new"}"
        return try {
            val uid = requireUserId()
            val cleanName = memberName.trim().take(80)
            require(cleanName.isNotEmpty()) { "Staff name is required" }
            val cid = companyId.ifBlank { DEFAULT_COMPANY_ID }.take(128)
            val col = db.collection("users").document(uid).collection("user_roles")
            val batch = db.batch()
            if (memberId.isNullOrBlank()) {
                val ref = col.document()
                docPath = ref.path
                batch.set(
                    ref,
                    mapOf(
                        "userId" to uid,
                        "companyId" to cid,
                        "memberName" to cleanName,
                        "role" to role.name,
                        "canViewReports" to canViewReports,
                        "canEditTransactions" to canEditTransactions,
                        "canDeleteTransactions" to canDeleteTransactions,
                        "canManageSettings" to canManageSettings,
                        "activeStatus" to activeStatus,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                appendActivityLogToBatch(batch, uid, cid, "Added user $cleanName", role.label)
            } else {
                val ref = col.document(memberId)
                docPath = ref.path
                batch.update(
                    ref,
                    mapOf(
                        "companyId" to cid,
                        "memberName" to cleanName,
                        "role" to role.name,
                        "canViewReports" to canViewReports,
                        "canEditTransactions" to canEditTransactions,
                        "canDeleteTransactions" to canDeleteTransactions,
                        "canManageSettings" to canManageSettings,
                        "activeStatus" to activeStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                appendActivityLogToBatch(batch, uid, cid, "Updated user $cleanName", role.label)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteUserRole(memberId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/user_roles/$memberId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("user_roles").document(memberId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Batch Imports & Backup Restore ---

    suspend fun importItemsBatch(companyId: String, drafts: List<ImportedItemDraft>, sourceLabel: String): Result<Int> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/items"
        return try {
            val uid = requireUserId()
            val cid = companyId.ifBlank { DEFAULT_COMPANY_ID }.take(128)
            val col = db.collection("users").document(uid).collection("items")
            val limited = drafts.take(200)
            if (limited.isEmpty()) return Result.success(0)
            val batch = db.batch()
            limited.forEach { d ->
                val ref = col.document()
                docPath = ref.path
                batch.set(
                    ref,
                    mapOf(
                        "userId" to uid,
                        "companyId" to cid,
                        "name" to d.name.trim().take(100),
                        "itemType" to ItemType.PRODUCT.name,
                        "category" to d.category.trim().take(40),
                        "unit" to d.unit.trim().ifEmpty { "Pcs" }.take(20),
                        "hsnCode" to d.hsnCode.trim().take(20),
                        "barcode" to d.barcode.trim().take(48),
                        "salePrice" to d.salePrice.coerceIn(0.0, 100_000_000.0),
                        "wholesalePrice" to 0.0,
                        "purchasePrice" to d.purchasePrice.coerceIn(0.0, 100_000_000.0),
                        "taxPercent" to d.taxPercent.coerceIn(0.0, 100.0),
                        "stockQty" to d.stockQty.coerceIn(-10_000_000.0, 100_000_000.0),
                        "minStockAlert" to 5.0,
                        "partyRatesSummary" to "",
                        "description" to "Imported from $sourceLabel".take(250),
                        "manufacturingNotes" to "",
                        "customField" to "",
                        "recordStatus" to STATUS_ACTIVE,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            appendActivityLogToBatch(batch, uid, cid, "Imported ${limited.size} items", "Source: $sourceLabel")
            batch.commit().await()
            Result.success(limited.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun importPartiesBatch(companyId: String, drafts: List<ImportedPartyDraft>): Result<Int> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/parties"
        return try {
            val uid = requireUserId()
            val cid = companyId.ifBlank { DEFAULT_COMPANY_ID }.take(128)
            val col = db.collection("users").document(uid).collection("parties")
            val limited = drafts.take(200)
            if (limited.isEmpty()) return Result.success(0)
            val batch = db.batch()
            limited.forEach { p ->
                val ref = col.document()
                docPath = ref.path
                batch.set(
                    ref,
                    mapOf(
                        "userId" to uid,
                        "companyId" to cid,
                        "name" to p.name.trim().take(80),
                        "phone" to p.phone.trim().take(24),
                        "email" to p.email.trim().take(80),
                        "gstin" to p.gstin.trim().take(24),
                        "tinNumber" to "",
                        "partyGroup" to "",
                        "address" to p.address.trim().take(200),
                        "shippingAddress" to "",
                        "customField" to "",
                        "partyType" to p.partyType.name,
                        "balance" to p.balance.coerceIn(-1_000_000_000.0, 1_000_000_000.0),
                        "loyaltyPoints" to 0.0,
                        "recordStatus" to STATUS_ACTIVE,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            appendActivityLogToBatch(batch, uid, cid, "Imported ${limited.size} parties", "CSV/JSON Import")
            batch.commit().await()
            Result.success(limited.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun restoreFromBackupJson(companyId: String, jsonText: String): Result<String> {
        return try {
            val bundle = VyaparDataTools.parseBackupJson(jsonText)
            restoreFromParsedBackup(companyId, bundle)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restoreFromParsedBackup(companyId: String, bundle: ParsedBackupBundle): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cid = companyId.ifBlank { DEFAULT_COMPANY_ID }.take(128)
            val userRoot = db.collection("users").document(uid)
            docPath = userRoot.path

            val partiesToSave = bundle.parties.take(150)
            val itemsToSave = bundle.items.take(150)
            val txToSave = bundle.transactions.take(150)

            var batch = db.batch()
            var opsInBatch = 0
            suspend fun flushIfNeeded() {
                if (opsInBatch >= 400) {
                    batch.commit().await()
                    batch = db.batch()
                    opsInBatch = 0
                }
            }

            var count = 0
            partiesToSave.forEach { p ->
                val cleanName = p.name.trim()
                if (cleanName.isNotEmpty()) {
                    val ref = userRoot.collection("parties").document()
                    batch.set(
                        ref,
                        mapOf(
                            "userId" to uid,
                            "companyId" to cid,
                            "name" to cleanName.take(80),
                            "phone" to p.phone.trim().take(24),
                            "email" to p.email.trim().take(80),
                            "gstin" to p.gstin.trim().take(24),
                            "tinNumber" to "",
                            "partyGroup" to "",
                            "address" to p.address.trim().take(200),
                            "shippingAddress" to "",
                            "customField" to "",
                            "partyType" to p.partyType.name,
                            "balance" to p.balance.coerceIn(-1_000_000_000.0, 1_000_000_000.0),
                            "loyaltyPoints" to 0.0,
                            "recordStatus" to STATUS_ACTIVE,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    count++
                    opsInBatch++
                    flushIfNeeded()
                }
            }

            itemsToSave.forEach { item ->
                val cleanName = item.name.trim()
                if (cleanName.isNotEmpty()) {
                    val ref = userRoot.collection("items").document()
                    batch.set(
                        ref,
                        mapOf(
                            "userId" to uid,
                            "companyId" to cid,
                            "name" to cleanName.take(100),
                            "itemType" to ItemType.PRODUCT.name,
                            "category" to item.category.trim().take(40),
                            "unit" to item.unit.trim().ifEmpty { "Pcs" }.take(20),
                            "hsnCode" to item.hsnCode.trim().take(20),
                            "barcode" to item.barcode.trim().take(48),
                            "salePrice" to item.salePrice.coerceIn(0.0, 100_000_000.0),
                            "wholesalePrice" to 0.0,
                            "purchasePrice" to item.purchasePrice.coerceIn(0.0, 100_000_000.0),
                            "taxPercent" to item.taxPercent.coerceIn(0.0, 100.0),
                            "stockQty" to item.stockQty.coerceIn(-10_000_000.0, 100_000_000.0),
                            "minStockAlert" to 5.0,
                            "partyRatesSummary" to "",
                            "description" to "Restored from ${bundle.sourceFormat}".take(250),
                            "manufacturingNotes" to "",
                            "customField" to "",
                            "recordStatus" to STATUS_ACTIVE,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    count++
                    opsInBatch++
                    flushIfNeeded()
                }
            }

            txToSave.forEach { t ->
                val cleanDate = if (DAY_KEY_REGEX.matches(t.dateKey)) t.dateKey else VyaparFormatters.todayDateKey()
                val ref = userRoot.collection("transactions").document()
                batch.set(
                    ref,
                    mapOf(
                        "userId" to uid,
                        "companyId" to cid,
                        "txType" to t.txType.name,
                        "invoiceNumber" to t.invoiceNumber.trim().take(32),
                        "partyId" to "",
                        "partyName" to t.partyName.trim().ifEmpty { "Cash Party" }.take(80),
                        "dateKey" to cleanDate,
                        "dueDate" to "",
                        "paymentTerms" to "",
                        "txTime" to VyaparFormatters.currentTimeText(),
                        "paymentMode" to t.paymentMode.name,
                        "paymentAccount" to t.paymentAccount.name,
                        "poNumber" to "",
                        "transportDetails" to "",
                        "additionalField" to "",
                        "linkedTxId" to "",
                        "printAmountOnChallan" to true,
                        "subtotal" to t.totalAmount.coerceAtLeast(0.0),
                        "discountAmount" to 0.0,
                        "taxAmount" to 0.0,
                        "additionalCharges" to 0.0,
                        "totalAmount" to t.totalAmount.coerceAtLeast(0.0),
                        "paidAmount" to t.paidAmount.coerceIn(0.0, t.totalAmount.coerceAtLeast(0.0)),
                        "balanceAmount" to t.balanceAmount.coerceAtLeast(0.0),
                        "notes" to t.notes.trim().take(250),
                        "lineItems" to emptyList<Map<String, Any>>(),
                        "recordStatus" to STATUS_ACTIVE,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
                opsInBatch++
                flushIfNeeded()
            }

            appendActivityLogToBatch(batch, uid, cid, "Restored ${bundle.sourceFormat}", "$count records restored")
            batch.commit().await()
            Result.success("Restored $count records from ${bundle.sourceFormat}")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- Settings CRUD ---

    suspend fun saveBusinessSettings(settings: BusinessSettings): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/settings/$SETTINGS_DOC_ID"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users")
                .document(uid)
                .collection("settings")
                .document(SETTINGS_DOC_ID)
            docPath = docRef.path

            val cleanName = settings.businessName.trim().ifEmpty { "RJ Mera Vyapar" }.take(80)
            val cleanSymbol = settings.currencySymbol.trim().ifEmpty { "Rs" }.take(8)
            val cleanPrefix = settings.invoicePrefix.trim().ifEmpty { "INV-" }.take(12)
            val cleanActiveCompany = settings.activeCompanyId.trim().ifEmpty { DEFAULT_COMPANY_ID }.take(128)
            val cleanConfig = settings.configJson.ifBlank { VyaparExtraConfig().toJsonString() }.take(8000)

            val exists = docRef.get().await().exists()
            if (!exists) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "activeCompanyId" to cleanActiveCompany,
                        "businessName" to cleanName,
                        "ownerName" to settings.ownerName.trim().take(80),
                        "phone" to settings.phone.trim().take(24),
                        "email" to settings.email.trim().take(80),
                        "gstin" to settings.gstin.trim().take(24),
                        "address" to settings.address.trim().take(200),
                        "bankName" to settings.bankName.trim().take(60),
                        "bankAccountNumber" to settings.bankAccountNumber.trim().take(40),
                        "ifscCode" to settings.ifscCode.trim().take(20),
                        "upiId" to settings.upiId.trim().take(80),
                        "appLanguage" to settings.resolvedLanguage().code,
                        "currencySymbol" to cleanSymbol,
                        "decimalPlaces" to settings.decimalPlaces.coerceIn(0, 4),
                        "dateFormat" to settings.dateFormat.ifBlank { "dd/MM/yyyy" }.take(20),
                        "unsavedWarning" to settings.unsavedWarning,
                        "themeColor" to settings.resolvedThemeColor().name,
                        "themeMode" to settings.resolvedThemeMode().name,
                        "passcodeEnabled" to settings.passcodeEnabled,
                        "passcodePin" to settings.passcodePin.trim().take(8),
                        "passcodeForEditDelete" to settings.passcodeForEditDelete,
                        "taxEnabled" to settings.taxEnabled,
                        "invoicePrefix" to cleanPrefix,
                        "configJson" to cleanConfig,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "activeCompanyId" to cleanActiveCompany,
                        "businessName" to cleanName,
                        "ownerName" to settings.ownerName.trim().take(80),
                        "phone" to settings.phone.trim().take(24),
                        "email" to settings.email.trim().take(80),
                        "gstin" to settings.gstin.trim().take(24),
                        "address" to settings.address.trim().take(200),
                        "bankName" to settings.bankName.trim().take(60),
                        "bankAccountNumber" to settings.bankAccountNumber.trim().take(40),
                        "ifscCode" to settings.ifscCode.trim().take(20),
                        "upiId" to settings.upiId.trim().take(80),
                        "appLanguage" to settings.resolvedLanguage().code,
                        "currencySymbol" to cleanSymbol,
                        "decimalPlaces" to settings.decimalPlaces.coerceIn(0, 4),
                        "dateFormat" to settings.dateFormat.ifBlank { "dd/MM/yyyy" }.take(20),
                        "unsavedWarning" to settings.unsavedWarning,
                        "themeColor" to settings.resolvedThemeColor().name,
                        "themeMode" to settings.resolvedThemeMode().name,
                        "passcodeEnabled" to settings.passcodeEnabled,
                        "passcodePin" to settings.passcodePin.trim().take(8),
                        "passcodeForEditDelete" to settings.passcodeForEditDelete,
                        "taxEnabled" to settings.taxEnabled,
                        "invoicePrefix" to cleanPrefix,
                        "configJson" to cleanConfig,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        const val SETTINGS_DOC_ID = "business"
        private val DAY_KEY_REGEX = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")
    }
}
