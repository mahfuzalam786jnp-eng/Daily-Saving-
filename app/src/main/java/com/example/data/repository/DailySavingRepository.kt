package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.AccountStatus
import com.example.data.model.AnnouncementSeverity
import com.example.data.model.AuditLog
import com.example.data.model.CashbackOffer
import com.example.data.model.ComplaintCategory
import com.example.data.model.ComplaintStatus
import com.example.data.model.ComplaintTicket
import com.example.data.model.DemoLedgerTx
import com.example.data.model.DemoWallet
import com.example.data.model.NotificationType
import com.example.data.model.PlatformAnnouncement
import com.example.data.model.SavingCategory
import com.example.data.model.SavingEntry
import com.example.data.model.SavingFrequency
import com.example.data.model.SavingPlan
import com.example.data.model.SavingStatus
import com.example.data.model.SavingTemplate
import com.example.data.model.TxCategory
import com.example.data.model.TxDirection
import com.example.data.model.TxMode
import com.example.data.model.TxStatus
import com.example.data.model.UserNotification
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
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
import java.util.UUID

class DailySavingRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "User must be signed in before accessing Daily Saving data." }
        return uid
    }

    private fun <T> Flow<T>.logFirestoreErrors(uid: String, op: OperationType, path: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exceptionToLog, op, path)
            }
            throw error
        }

    suspend fun ensureUserBootstrapped(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val profilePath = "users/$uid"
        val walletPath = "users/$uid/wallet/main"
        return try {
            val profileRef = db.collection("users").document(uid)
            val profileSnap = profileRef.get().await()
            if (!profileSnap.exists()) {
                val phone = user.phoneNumber?.takeIf { it.isNotBlank() }
                val handleBase = phone?.takeLast(10)
                    ?: user.email?.substringBefore("@")?.filter { it.isLetterOrDigit() }?.take(16)
                    ?: uid.take(10)
                val defaultName = user.displayName?.takeIf { it.isNotBlank() }
                    ?: if (phone != null) "Member ${phone.takeLast(4)}" else "Daily Saver"
                val referral = "DS${uid.take(6).uppercase()}"
                val profilePayload = mapOf(
                    "userId" to uid,
                    "fullName" to defaultName.take(80),
                    "phoneNumber" to phone,
                    "phoneVerified" to (phone != null),
                    "email" to user.email?.takeIf { it.isNotBlank() },
                    "upiHandlePreview" to "${handleBase.lowercase()}@dailysaving.pending",
                    "accountStatus" to AccountStatus.ACTIVE.name,
                    "language" to "en",
                    "notificationsEnabled" to true,
                    "biometricLockEnabled" to false,
                    "referralCode" to referral,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null } as Map<String, Any>
                profileRef.set(profilePayload).await()

                val welcomeNotifId = "welcome_${uid.take(12)}"
                val notifPayload = mapOf(
                    "userId" to uid,
                    "title" to "Welcome to Daily Saving",
                    "message" to "Your personal savings vault and demo sandbox wallet are ready. Regulated UPI & bill payments await authorized partner activation.",
                    "type" to NotificationType.SYSTEM.name,
                    "readFlag" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                db.collection("users").document(uid).collection("notifications")
                    .document(welcomeNotifId).set(notifPayload).await()
            }

            val walletRef = db.collection("users").document(uid).collection("wallet").document("main")
            val walletSnap = walletRef.get().await()
            if (!walletSnap.exists()) {
                val walletPayload = mapOf(
                    "userId" to uid,
                    "demoBalance" to 1000.0,
                    "dailyDemoLimit" to 10000.0,
                    "monthlyDemoLimit" to 100000.0,
                    "totalDemoAdded" to 1000.0,
                    "totalDemoSpent" to 0.0,
                    "walletFrozen" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                walletRef.set(walletPayload).await()

                val seedTxId = "tx_seed_${uid.take(12)}"
                val ledgerPayload = mapOf(
                    "userId" to uid,
                    "title" to "Starter Demo Sandbox Balance",
                    "category" to TxCategory.DEMO_TOPUP.name,
                    "amount" to 1000.0,
                    "direction" to TxDirection.CREDIT.name,
                    "status" to TxStatus.DEMO_COMPLETED.name,
                    "referenceCode" to "DSDEMO${uid.take(6).uppercase()}",
                    "counterparty" to "Daily Saving Sandbox",
                    "mode" to TxMode.DEMO_WALLET.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                db.collection("demo_ledger").document(seedTxId).set(ledgerPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "$profilePath | $walletPath")
            Result.failure(e)
        }
    }

    suspend fun checkIsAdmin(uid: String, email: String?, isEmailVerified: Boolean): Boolean {
        if (isEmailVerified && email == BOOTSTRAP_ADMIN_EMAIL) return true
        return try {
            val snap = db.collection("admins").document(uid).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    fun observeWallet(userId: String): Flow<DemoWallet?> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/wallet/main"
        emitAll(
            db.collection("users").document(uid).collection("wallet").document("main")
                .snapshots()
                .map { snap -> snap.toObject(DemoWallet::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    fun observeSavingPlans(userId: String): Flow<List<SavingPlan>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/saving_plans"
        emitAll(
            db.collection("users").document(uid).collection("saving_plans")
                .snapshots()
                .map { snap -> snap.toObjects(SavingPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeSavingEntries(userId: String): Flow<List<SavingEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/saving_entries"
        emitAll(
            db.collection("users").document(uid).collection("saving_entries")
                .snapshots()
                .map { snap -> snap.toObjects(SavingEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeDemoLedger(userId: String): Flow<List<DemoLedgerTx>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "demo_ledger"
        emitAll(
            db.collection("demo_ledger")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap -> snap.toObjects(DemoLedgerTx::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeNotifications(userId: String): Flow<List<UserNotification>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .snapshots()
                .map { snap -> snap.toObjects(UserNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeUserComplaints(userId: String): Flow<List<ComplaintTicket>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "complaints"
        emitAll(
            db.collection("complaints")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap -> snap.toObjects(ComplaintTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeOffers(userId: String): Flow<List<CashbackOffer>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("offers")
                .snapshots()
                .map { snap -> snap.toObjects(CashbackOffer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, "offers")
        )
    }

    fun observeAnnouncements(userId: String): Flow<List<PlatformAnnouncement>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("announcements")
                .snapshots()
                .map { snap -> snap.toObjects(PlatformAnnouncement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, "announcements")
        )
    }

    fun observeSavingTemplates(userId: String): Flow<List<SavingTemplate>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("saving_templates")
                .snapshots()
                .map { snap -> snap.toObjects(SavingTemplate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, "saving_templates")
        )
    }

    // --- User Mutations ---

    suspend fun updateProfile(
        userId: String,
        fullName: String,
        phoneNumber: String?,
        phoneVerified: Boolean,
        language: String,
        notificationsEnabled: Boolean,
        biometricLockEnabled: Boolean,
    ): Result<Unit> {
        val cleanName = fullName.trim()
        if (cleanName.isEmpty() || cleanName.length > 80) {
            return Result.failure(IllegalArgumentException("Name must be 1 to 80 characters"))
        }
        val lang = if (language == "hi") "hi" else "en"
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val updates = mutableMapOf<String, Any>(
                "fullName" to cleanName,
                "phoneVerified" to phoneVerified,
                "language" to lang,
                "notificationsEnabled" to notificationsEnabled,
                "biometricLockEnabled" to biometricLockEnabled,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (!phoneNumber.isNullOrBlank()) {
                updates["phoneNumber"] = phoneNumber.take(20)
                updates["upiHandlePreview"] = "${phoneNumber.takeLast(10)}@dailysaving.pending"
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addDemoFunds(userId: String, currentWallet: DemoWallet, amount: Double, sourceLabel: String): Result<Unit> {
        if (currentWallet.walletFrozen) {
            return Result.failure(IllegalStateException("Demo wallet is currently frozen. Unfreeze it in Wallet Security first."))
        }
        if (amount <= 0 || amount > currentWallet.dailyDemoLimit) {
            return Result.failure(IllegalArgumentException("Demo top-up must be between ₹1 and ₹${currentWallet.dailyDemoLimit.toInt()}."))
        }
        val newBalance = currentWallet.demoBalance + amount
        if (newBalance > 1_000_000.0) {
            return Result.failure(IllegalArgumentException("Demo sandbox balance cannot exceed ₹10,00,000."))
        }
        val walletPath = "users/$userId/wallet/main"
        val txId = "tx_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val batch = db.batch()
            val walletRef = db.collection("users").document(uid).collection("wallet").document("main")
            batch.update(
                walletRef,
                mapOf(
                    "demoBalance" to newBalance,
                    "totalDemoAdded" to (currentWallet.totalDemoAdded + amount),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            val ledgerRef = db.collection("demo_ledger").document(txId)
            batch.set(
                ledgerRef,
                mapOf(
                    "userId" to uid,
                    "title" to "Demo Sandbox Top-Up",
                    "category" to TxCategory.DEMO_TOPUP.name,
                    "amount" to amount,
                    "direction" to TxDirection.CREDIT.name,
                    "status" to TxStatus.DEMO_COMPLETED.name,
                    "referenceCode" to "DSADD${txId.takeLast(6).uppercase()}",
                    "counterparty" to sourceLabel.take(80).ifBlank { "Sandbox Test Source" },
                    "mode" to TxMode.DEMO_WALLET.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, walletPath)
            Result.failure(e)
        }
    }

    suspend fun toggleWalletFreeze(userId: String, frozen: Boolean): Result<Unit> {
        val path = "users/$userId/wallet/main"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).collection("wallet").document("main")
                .update(
                    mapOf(
                        "walletFrozen" to frozen,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateWalletLimits(userId: String, dailyLimit: Double, monthlyLimit: Double): Result<Unit> {
        if (dailyLimit !in 100.0..200000.0 || monthlyLimit !in 1000.0..1000000.0 || monthlyLimit < dailyLimit) {
            return Result.failure(IllegalArgumentException("Enter valid daily (₹100–₹2,00,000) and monthly limits."))
        }
        val path = "users/$userId/wallet/main"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).collection("wallet").document("main")
                .update(
                    mapOf(
                        "dailyDemoLimit" to dailyLimit,
                        "monthlyDemoLimit" to monthlyLimit,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createSavingPlan(
        userId: String,
        title: String,
        frequency: SavingFrequency,
        category: SavingCategory,
        installmentAmount: Double,
        targetAmount: Double,
        autoReminder: Boolean,
    ): Result<Unit> {
        val cleanTitle = title.trim()
        if (cleanTitle.length !in 2..80) {
            return Result.failure(IllegalArgumentException("Goal title must be 2 to 80 characters."))
        }
        if (installmentAmount <= 0 || installmentAmount > 500000 || targetAmount <= 0 || targetAmount > 10000000) {
            return Result.failure(IllegalArgumentException("Please enter valid installment and target amounts."))
        }
        val planId = "plan_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "users/$userId/saving_plans/$planId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "frequency" to frequency.name,
                "category" to category.name,
                "installmentAmount" to installmentAmount,
                "targetAmount" to targetAmount,
                "savedAmount" to 0.0,
                "status" to SavingStatus.ACTIVE.name,
                "autoReminder" to autoReminder,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("users").document(uid).collection("saving_plans").document(planId)
                .set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun logSavingContribution(
        userId: String,
        plan: SavingPlan,
        amount: Double,
        note: String,
        wallet: DemoWallet?,
        useDemoWallet: Boolean,
    ): Result<Unit> {
        if (plan.status == SavingStatus.COMPLETED.name) {
            return Result.failure(IllegalStateException("This saving goal is already completed."))
        }
        if (amount <= 0 || amount > 500000) {
            return Result.failure(IllegalArgumentException("Contribution must be between ₹1 and ₹5,00,000."))
        }
        if (useDemoWallet) {
            if (wallet == null || wallet.walletFrozen) {
                return Result.failure(IllegalStateException("Demo wallet is unavailable or frozen."))
            }
            if (wallet.demoBalance < amount) {
                return Result.failure(IllegalStateException("Insufficient Demo Wallet balance. Add demo credits or log as an offline saving entry."))
            }
        }
        val newSaved = (plan.savedAmount + amount).coerceAtMost(10000000.0)
        val completedNow = newSaved >= plan.targetAmount
        val newStatus = if (completedNow) SavingStatus.COMPLETED.name else SavingStatus.ACTIVE.name
        val entryId = "entry_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val txId = "tx_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val notifId = "goal_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val path = "users/$userId/saving_plans/${plan.id}"

        return try {
            val uid = requireUserId()
            check(uid == userId)
            val batch = db.batch()
            val planRef = db.collection("users").document(uid).collection("saving_plans").document(plan.id)
            batch.update(
                planRef,
                mapOf(
                    "savedAmount" to newSaved,
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            val entryRef = db.collection("users").document(uid).collection("saving_entries").document(entryId)
            batch.set(
                entryRef,
                mapOf(
                    "userId" to uid,
                    "planId" to plan.id,
                    "planTitle" to plan.title.take(80),
                    "amount" to amount,
                    "note" to note.trim().take(160),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            if (useDemoWallet && wallet != null) {
                val walletRef = db.collection("users").document(uid).collection("wallet").document("main")
                batch.update(
                    walletRef,
                    mapOf(
                        "demoBalance" to (wallet.demoBalance - amount),
                        "totalDemoSpent" to (wallet.totalDemoSpent + amount),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                val ledgerRef = db.collection("demo_ledger").document(txId)
                batch.set(
                    ledgerRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "Saving Log: ${plan.title}".take(100),
                        "category" to TxCategory.SAVING_TRANSFER.name,
                        "amount" to amount,
                        "direction" to TxDirection.DEBIT.name,
                        "status" to TxStatus.DEMO_COMPLETED.name,
                        "referenceCode" to "DSSAV${txId.takeLast(6).uppercase()}",
                        "counterparty" to plan.title.take(80),
                        "mode" to TxMode.SAVING_VAULT.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            if (completedNow) {
                val notifRef = db.collection("users").document(uid).collection("notifications").document(notifId)
                batch.set(
                    notifRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "Goal Completed: ${plan.title}".take(100),
                        "message" to "Congratulations! You reached your ₹${plan.targetAmount.toInt()} target in Daily Saving.",
                        "type" to NotificationType.GOAL.name,
                        "readFlag" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSavingPlanStatus(userId: String, plan: SavingPlan, newStatus: SavingStatus): Result<Unit> {
        if (plan.status == SavingStatus.COMPLETED.name) {
            return Result.failure(IllegalStateException("Completed goals are locked."))
        }
        val path = "users/$userId/saving_plans/${plan.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).collection("saving_plans").document(plan.id)
                .update(
                    mapOf(
                        "status" to newStatus.name,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSavingPlan(userId: String, planId: String): Result<Unit> {
        val path = "users/$userId/saving_plans/$planId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).collection("saving_plans").document(planId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(userId: String, notifId: String): Result<Unit> {
        val path = "users/$userId/notifications/$notifId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).collection("notifications").document(notifId)
                .update(
                    mapOf(
                        "readFlag" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitComplaint(
        userId: String,
        userPhone: String,
        category: ComplaintCategory,
        subject: String,
        description: String,
    ): Result<Unit> {
        val cleanSubject = subject.trim()
        val cleanDesc = description.trim()
        if (cleanSubject.length !in 3..120 || cleanDesc.length !in 5..800) {
            return Result.failure(IllegalArgumentException("Subject (3-120 chars) and description (5-800 chars) are required."))
        }
        val cmpId = "cmp_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "complaints/$cmpId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("complaints").document(cmpId).set(
                mapOf(
                    "userId" to uid,
                    "userPhone" to userPhone.take(24),
                    "category" to category.name,
                    "subject" to cleanSubject,
                    "description" to cleanDesc,
                    "status" to ComplaintStatus.OPEN.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Admin Operations (Server-Rule Protected) ---

    fun observeAllUsersAdmin(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users")
                .snapshots()
                .map { it.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, "users")
        )
    }

    fun observeAllLedgerAdmin(): Flow<List<DemoLedgerTx>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("demo_ledger")
                .snapshots()
                .map { it.toObjects(DemoLedgerTx::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, "demo_ledger")
        )
    }

    fun observeAllComplaintsAdmin(): Flow<List<ComplaintTicket>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("complaints")
                .snapshots()
                .map { it.toObjects(ComplaintTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, "complaints")
        )
    }

    fun observeAuditLogsAdmin(): Flow<List<AuditLog>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("audit_logs")
                .snapshots()
                .map { it.toObjects(AuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, "audit_logs")
        )
    }

    private suspend fun writeAuditLog(action: String, targetPath: String, details: String) {
        val user = auth.currentUser ?: return
        val logId = "log_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        db.collection("audit_logs").document(logId).set(
            mapOf(
                "actorUid" to user.uid,
                "actorEmail" to (user.email ?: user.phoneNumber ?: "admin").take(120),
                "action" to action.take(80),
                "targetPath" to targetPath.take(160),
                "details" to details.take(400),
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    suspend fun adminUpdateUserStatus(targetUid: String, status: AccountStatus): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            requireUserId()
            db.collection("users").document(targetUid).update(
                mapOf(
                    "accountStatus" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAuditLog("USER_STATUS_UPDATE", path, "Set status to ${status.name}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateLedgerStatus(txId: String, status: TxStatus): Result<Unit> {
        val path = "demo_ledger/$txId"
        return try {
            requireUserId()
            db.collection("demo_ledger").document(txId).update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAuditLog("TX_STATUS_UPDATE", path, "Set ledger status to ${status.name}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateComplaint(complaintId: String, status: ComplaintStatus, adminNote: String): Result<Unit> {
        val path = "complaints/$complaintId"
        return try {
            requireUserId()
            db.collection("complaints").document(complaintId).update(
                mapOf(
                    "status" to status.name,
                    "adminNote" to adminNote.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAuditLog("COMPLAINT_UPDATE", path, "Updated complaint to ${status.name}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminCreateOffer(
        title: String,
        subtitle: String,
        couponCode: String,
        cashbackText: String,
        minAmount: Double,
    ): Result<Unit> {
        val offerId = "offer_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        val path = "offers/$offerId"
        return try {
            requireUserId()
            db.collection("offers").document(offerId).set(
                mapOf(
                    "title" to title.trim().take(80),
                    "subtitle" to subtitle.trim().take(160),
                    "couponCode" to couponCode.trim().uppercase().take(24),
                    "cashbackText" to cashbackText.trim().take(40),
                    "minAmount" to minAmount.coerceIn(0.0, 100000.0),
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAuditLog("CREATE_OFFER", path, "Created coupon ${couponCode.trim().uppercase()}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteOffer(offerId: String): Result<Unit> {
        val path = "offers/$offerId"
        return try {
            requireUserId()
            db.collection("offers").document(offerId).delete().await()
            writeAuditLog("DELETE_OFFER", path, "Removed offer $offerId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminCreateAnnouncement(title: String, body: String, severity: AnnouncementSeverity): Result<Unit> {
        val annId = "ann_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        val path = "announcements/$annId"
        return try {
            requireUserId()
            db.collection("announcements").document(annId).set(
                mapOf(
                    "title" to title.trim().take(100),
                    "body" to body.trim().take(300),
                    "severity" to severity.name,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAuditLog("CREATE_ANNOUNCEMENT", path, "Published announcement: ${title.trim()}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminCreateSavingTemplate(
        title: String,
        frequency: SavingFrequency,
        installment: Double,
        target: Double,
        category: SavingCategory,
    ): Result<Unit> {
        val tplId = "tpl_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        val path = "saving_templates/$tplId"
        return try {
            requireUserId()
            db.collection("saving_templates").document(tplId).set(
                mapOf(
                    "title" to title.trim().take(80),
                    "frequency" to if (frequency == SavingFrequency.CUSTOM) SavingFrequency.DAILY.name else frequency.name,
                    "suggestedInstallment" to installment.coerceIn(1.0, 100000.0),
                    "suggestedTarget" to target.coerceIn(1.0, 5000000.0),
                    "category" to category.name,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAuditLog("CREATE_SAVING_TEMPLATE", path, "Created template ${title.trim()}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    companion object {
        const val BOOTSTRAP_ADMIN_EMAIL = "mahfuzalam786jnp@gmail.com"
    }
}
