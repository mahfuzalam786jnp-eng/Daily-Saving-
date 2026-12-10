package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AccountStatus
import com.example.data.model.AnnouncementSeverity
import com.example.data.model.AuditLog
import com.example.data.model.CashbackOffer
import com.example.data.model.ComplaintCategory
import com.example.data.model.ComplaintStatus
import com.example.data.model.ComplaintTicket
import com.example.data.model.DemoLedgerTx
import com.example.data.model.DemoWallet
import com.example.data.model.PlatformAnnouncement
import com.example.data.model.SavingCategory
import com.example.data.model.SavingEntry
import com.example.data.model.SavingFrequency
import com.example.data.model.SavingPlan
import com.example.data.model.SavingStatus
import com.example.data.model.SavingTemplate
import com.example.data.model.TxStatus
import com.example.data.model.UserNotification
import com.example.data.model.UserProfile
import com.example.data.repository.DailySavingRepository
import com.example.data.repository.UiState
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DailySavingViewModel(
    private val repository: DailySavingRepository,
    private val currentUserId: String,
    private val currentUser: FirebaseUser,
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _actionMessage = MutableStateFlow<Pair<String, Boolean>?>(null) // message to isError
    val actionMessage: StateFlow<Pair<String, Boolean>?> = _actionMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserBootstrapped(currentUser)
            val adminVerified = repository.checkIsAdmin(
                uid = currentUserId,
                email = currentUser.email,
                isEmailVerified = currentUser.isEmailVerified
            )
            _isAdmin.value = adminVerified
        }
    }

    fun clearMessage() {
        _actionMessage.value = null
    }

    private fun <T> Flow<T>.toUiState(tag: String, errorLabel: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "$tag error", rootError)
                emit(UiState.Error(rootError.message ?: errorLabel))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(currentUserId)
            .toUiState("Profile", "Unable to load profile")

    val walletState: StateFlow<UiState<DemoWallet?>> =
        repository.observeWallet(currentUserId)
            .toUiState("Wallet", "Unable to load demo wallet")

    val savingPlansState: StateFlow<UiState<List<SavingPlan>>> =
        repository.observeSavingPlans(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("SavingPlans", "Unable to load saving plans")

    val savingEntriesState: StateFlow<UiState<List<SavingEntry>>> =
        repository.observeSavingEntries(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("SavingEntries", "Unable to load saving history")

    val demoLedgerState: StateFlow<UiState<List<DemoLedgerTx>>> =
        repository.observeDemoLedger(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("DemoLedger", "Unable to load transactions")

    val notificationsState: StateFlow<UiState<List<UserNotification>>> =
        repository.observeNotifications(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("Notifications", "Unable to load notifications")

    val userComplaintsState: StateFlow<UiState<List<ComplaintTicket>>> =
        repository.observeUserComplaints(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("UserComplaints", "Unable to load complaints")

    val offersState: StateFlow<UiState<List<CashbackOffer>>> =
        repository.observeOffers(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("Offers", "Unable to load offers")

    val announcementsState: StateFlow<UiState<List<PlatformAnnouncement>>> =
        repository.observeAnnouncements(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("Announcements", "Unable to load announcements")

    val savingTemplatesState: StateFlow<UiState<List<SavingTemplate>>> =
        repository.observeSavingTemplates(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("Templates", "Unable to load plan templates")

    // Admin Streams — gated strictly on _isAdmin
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val adminUsersState: StateFlow<UiState<List<UserProfile>>> =
        _isAdmin.flatMapLatest { admin ->
            if (!admin) flowOf(emptyList()) else repository.observeAllUsersAdmin()
        }.map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("AdminUsers", "Admin users unavailable")

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val adminLedgerState: StateFlow<UiState<List<DemoLedgerTx>>> =
        _isAdmin.flatMapLatest { admin ->
            if (!admin) flowOf(emptyList()) else repository.observeAllLedgerAdmin()
        }.map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("AdminLedger", "Admin ledger unavailable")

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val adminComplaintsState: StateFlow<UiState<List<ComplaintTicket>>> =
        _isAdmin.flatMapLatest { admin ->
            if (!admin) flowOf(emptyList()) else repository.observeAllComplaintsAdmin()
        }.map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("AdminComplaints", "Admin complaints unavailable")

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val adminAuditLogsState: StateFlow<UiState<List<AuditLog>>> =
        _isAdmin.flatMapLatest { admin ->
            if (!admin) flowOf(emptyList()) else repository.observeAuditLogsAdmin()
        }.map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("AdminAuditLogs", "Audit logs unavailable")

    // --- Actions ---

    private fun runMutation(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = block()
            _isBusy.value = false
            result.onSuccess {
                _actionMessage.value = successMessage to false
            }.onFailure { err ->
                _actionMessage.value = (err.localizedMessage ?: "Operation failed") to true
            }
        }
    }

    fun addDemoFunds(wallet: DemoWallet, amount: Double, sourceLabel: String) =
        runMutation("Added ₹${amount.toInt()} to Demo Sandbox Wallet") {
            repository.addDemoFunds(currentUserId, wallet, amount, sourceLabel)
        }

    fun toggleWalletFreeze(frozen: Boolean) =
        runMutation(if (frozen) "Demo wallet frozen" else "Demo wallet unfrozen") {
            repository.toggleWalletFreeze(currentUserId, frozen)
        }

    fun updateWalletLimits(daily: Double, monthly: Double) =
        runMutation("Demo wallet limits updated") {
            repository.updateWalletLimits(currentUserId, daily, monthly)
        }

    fun createSavingPlan(
        title: String,
        frequency: SavingFrequency,
        category: SavingCategory,
        installmentAmount: Double,
        targetAmount: Double,
        autoReminder: Boolean,
    ) = runMutation("Saving plan '$title' created") {
        repository.createSavingPlan(
            currentUserId, title, frequency, category, installmentAmount, targetAmount, autoReminder
        )
    }

    fun logSavingContribution(
        plan: SavingPlan,
        amount: Double,
        note: String,
        wallet: DemoWallet?,
        useDemoWallet: Boolean,
    ) = runMutation("Logged ₹${amount.toInt()} toward ${plan.title}") {
        repository.logSavingContribution(currentUserId, plan, amount, note, wallet, useDemoWallet)
    }

    fun toggleSavingPlanStatus(plan: SavingPlan, newStatus: SavingStatus) =
        runMutation("Plan status updated to ${newStatus.name}") {
            repository.toggleSavingPlanStatus(currentUserId, plan, newStatus)
        }

    fun deleteSavingPlan(planId: String) =
        runMutation("Saving plan removed") {
            repository.deleteSavingPlan(currentUserId, planId)
        }

    fun markNotificationRead(notifId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(currentUserId, notifId)
        }
    }

    fun updateProfile(
        fullName: String,
        phoneNumber: String?,
        phoneVerified: Boolean,
        language: String,
        notificationsEnabled: Boolean,
        biometricLockEnabled: Boolean,
    ) = runMutation("Profile & preferences saved") {
        repository.updateProfile(
            currentUserId, fullName, phoneNumber, phoneVerified, language, notificationsEnabled, biometricLockEnabled
        )
    }

    fun submitComplaint(
        userPhone: String,
        category: ComplaintCategory,
        subject: String,
        description: String,
    ) = runMutation("Support ticket submitted") {
        repository.submitComplaint(currentUserId, userPhone, category, subject, description)
    }

    // --- Admin Actions ---

    fun adminUpdateUserStatus(targetUid: String, status: AccountStatus) =
        runMutation("User account status set to ${status.name}") {
            repository.adminUpdateUserStatus(targetUid, status)
        }

    fun adminUpdateLedgerStatus(txId: String, status: TxStatus) =
        runMutation("Transaction status updated to ${status.name}") {
            repository.adminUpdateLedgerStatus(txId, status)
        }

    fun adminUpdateComplaint(complaintId: String, status: ComplaintStatus, adminNote: String) =
        runMutation("Ticket updated to ${status.name}") {
            repository.adminUpdateComplaint(complaintId, status, adminNote)
        }

    fun adminCreateOffer(title: String, subtitle: String, couponCode: String, cashbackText: String, minAmount: Double) =
        runMutation("Cashback offer published") {
            repository.adminCreateOffer(title, subtitle, couponCode, cashbackText, minAmount)
        }

    fun adminDeleteOffer(offerId: String) =
        runMutation("Offer deleted") {
            repository.adminDeleteOffer(offerId)
        }

    fun adminCreateAnnouncement(title: String, body: String, severity: AnnouncementSeverity) =
        runMutation("Announcement published") {
            repository.adminCreateAnnouncement(title, body, severity)
        }

    fun adminCreateSavingTemplate(
        title: String,
        frequency: SavingFrequency,
        installment: Double,
        target: Double,
        category: SavingCategory,
    ) = runMutation("Saving plan template published") {
        repository.adminCreateSavingTemplate(title, frequency, installment, target, category)
    }

    private companion object {
        const val TAG = "DailySavingVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
