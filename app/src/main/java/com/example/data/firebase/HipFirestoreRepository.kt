package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.BillType
import com.example.data.model.Invoice
import com.example.data.model.InvoiceItem
import com.example.data.model.PaymentStatus
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class HipFirestoreRepository(private val db: FirebaseFirestore) {

    // Always bind to the provisioned named database from firebase_applet_config.xml
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeInvoices(): Flow<List<Invoice>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/invoices"
        emitAll(
            db.collection("users").document(uid).collection("invoices")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Invoice::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfileExists(defaultLanguage: AppLanguage): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "shopName" to "",
                    "ownerName" to (auth.currentUser?.displayName.orEmpty().take(100)),
                    "mobile" to "",
                    "address" to "",
                    "gstNumber" to "",
                    "upiId" to "",
                    "defaultBillType" to BillType.ESTIMATE.code,
                    "preferredLanguage" to defaultLanguage.code,
                    "proEnabled" to false,
                    "proPlanId" to "",
                    "proPaymentId" to "",
                    "proValidUntilKey" to "",
                    "lastInvoiceSeq" to 0L,
                    "dailyBillDateKey" to "",
                    "dailyBillsCreated" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveUserProfile(
        shopName: String,
        ownerName: String,
        mobile: String,
        address: String,
        gstNumber: String,
        upiId: String,
        defaultBillType: BillType,
        preferredLanguage: AppLanguage
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path

            val safeShopName = shopName.trim().take(100)
            val safeOwnerName = ownerName.trim().take(100)
            val safeMobile = mobile.trim().take(20)
            val safeAddress = address.trim().take(300)
            val safeGst = gstNumber.trim().uppercase().take(25)
            val safeUpi = upiId.trim().take(100)

            val snap = docRef.get().await()
            if (snap.exists()) {
                val updateMap = mapOf(
                    "shopName" to safeShopName,
                    "ownerName" to safeOwnerName,
                    "mobile" to safeMobile,
                    "address" to safeAddress,
                    "gstNumber" to safeGst,
                    "upiId" to safeUpi,
                    "defaultBillType" to defaultBillType.code,
                    "preferredLanguage" to preferredLanguage.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updateMap).await()
            } else {
                val createMap = mapOf(
                    "userId" to uid,
                    "shopName" to safeShopName,
                    "ownerName" to safeOwnerName,
                    "mobile" to safeMobile,
                    "address" to safeAddress,
                    "gstNumber" to safeGst,
                    "upiId" to safeUpi,
                    "defaultBillType" to defaultBillType.code,
                    "preferredLanguage" to preferredLanguage.code,
                    "proEnabled" to false,
                    "proPlanId" to "",
                    "proPaymentId" to "",
                    "proValidUntilKey" to "",
                    "lastInvoiceSeq" to 0L,
                    "dailyBillDateKey" to "",
                    "dailyBillsCreated" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePreferredLanguage(language: AppLanguage): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "preferredLanguage" to language.code,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ensureUserProfileExists(language).getOrThrow()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun activateRazorpaySubscription(
        planId: String,
        paymentId: String,
        validUntilKey: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                ensureUserProfileExists(AppLanguage.EN).getOrThrow()
            }
            val safePlanId = if (planId in listOf("hip_pro_monthly", "hip_pro_yearly")) {
                planId
            } else {
                "hip_pro_monthly"
            }
            val safePaymentId = paymentId.trim()
                .replace(Regex("[^a-zA-Z0-9_-]"), "")
                .take(80)
            val safeValidUntil = if (Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(validUntilKey)) {
                validUntilKey
            } else {
                ""
            }
            docRef.update(
                mapOf(
                    "proEnabled" to true,
                    "proPlanId" to safePlanId,
                    "proPaymentId" to safePaymentId,
                    "proValidUntilKey" to safeValidUntil,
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

    suspend fun saveInvoice(
        invoice: Invoice,
        nextSequence: Long,
        nextDailyBillsCreated: Long
    ): Result<Invoice> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/invoices"
        return try {
            val uid = requireUserId()
            val userDocRef = db.collection("users").document(uid)
            val invoiceRef = userDocRef.collection("invoices").document()
            docPath = invoiceRef.path

            val safeItems = invoice.items
                .take(50)
                .map { item -> itemToMap(item) }
            require(safeItems.isNotEmpty()) { "Invoice must contain at least one item" }

            val safeGst = if (invoice.gstPercent in listOf(0, 5, 12, 18)) invoice.gstPercent else 0
            val payload = mapOf(
                "userId" to uid,
                "billNumber" to invoice.billNumber.trim().take(40).ifBlank { "HIP-0001" },
                "billType" to BillType.fromCode(invoice.billType).code,
                "customerName" to invoice.customerName.trim().take(120).ifBlank { "Walk-in Customer" },
                "shopName" to invoice.shopName.trim().take(100),
                "shopUpiId" to invoice.shopUpiId.trim().take(100),
                "items" to safeItems,
                "subtotal" to invoice.subtotal.coerceIn(0.0, 1_000_000_000.0),
                "gstPercent" to safeGst,
                "gstAmount" to invoice.gstAmount.coerceIn(0.0, 1_000_000_000.0),
                "discountAmount" to invoice.discountAmount.coerceIn(0.0, 1_000_000_000.0),
                "grandTotal" to invoice.grandTotal.coerceIn(0.0, 1_000_000_000.0),
                "upiUri" to invoice.upiUri.take(500),
                "dateKey" to invoice.dateKey,
                "monthKey" to invoice.monthKey,
                "paymentStatus" to PaymentStatus.fromCode(invoice.paymentStatus).code,
                "notes" to invoice.notes.trim().take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            invoiceRef.set(payload).await()

            // Increment sequence & persistent daily quota counters on user profile (never decremented on delete)
            val userSnap = userDocRef.get().await()
            if (userSnap.exists()) {
                val existingDateKey = userSnap.getString("dailyBillDateKey").orEmpty()
                val existingDailyCount = userSnap.getLong("dailyBillsCreated") ?: 0L
                val safeDailyCount = if (existingDateKey == invoice.dateKey) {
                    maxOf(existingDailyCount + 1L, nextDailyBillsCreated)
                } else {
                    maxOf(1L, nextDailyBillsCreated)
                }.coerceIn(1L, 100_000L)

                userDocRef.update(
                    mapOf(
                        "lastInvoiceSeq" to nextSequence.coerceIn(0L, 10_000_000L),
                        "dailyBillDateKey" to invoice.dateKey,
                        "dailyBillsCreated" to safeDailyCount,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(invoice.copy(id = invoiceRef.id, userId = uid))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun togglePaymentStatus(invoiceId: String, newStatus: PaymentStatus): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/invoices/$invoiceId"
        return try {
            val uid = requireUserId()
            require(invoiceId.isNotBlank()) { "Invoice ID cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("invoices").document(invoiceId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "paymentStatus" to newStatus.code,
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

    suspend fun deleteInvoice(invoiceId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/invoices/$invoiceId"
        return try {
            val uid = requireUserId()
            require(invoiceId.isNotBlank()) { "Invoice ID cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("invoices").document(invoiceId)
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

    private fun itemToMap(item: InvoiceItem): Map<String, Any> = mapOf(
        "name" to item.name.trim().take(80).ifBlank { "Item" },
        "quantity" to item.quantity.coerceAtLeast(0.0),
        "unit" to item.unit.trim().take(16).ifBlank { "pcs" },
        "rate" to item.rate.coerceAtLeast(0.0),
        "amount" to item.amount.coerceAtLeast(0.0)
    )
}
