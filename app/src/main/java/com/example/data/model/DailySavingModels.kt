package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AccountStatus { ACTIVE, SUSPENDED, RESTRICTED }
enum class SavingFrequency { DAILY, WEEKLY, MONTHLY, CUSTOM }
enum class SavingCategory { EMERGENCY, EDUCATION, TRAVEL, GADGET, FESTIVAL, GENERAL }
enum class SavingStatus { ACTIVE, PAUSED, COMPLETED }
enum class TxCategory { DEMO_TOPUP, SAVING_TRANSFER, DEMO_REQUEST, REFUND_TRACKER }
enum class TxDirection { CREDIT, DEBIT }
enum class TxStatus { DEMO_COMPLETED, PENDING_PARTNER, REFUND_INITIATED, REFUNDED }
enum class TxMode { DEMO_WALLET, SAVING_VAULT }
enum class NotificationType { GOAL, SECURITY, OFFER, SYSTEM }
enum class ComplaintCategory { WALLET_DEMO, SAVINGS_PLAN, UPI_INQUIRY, ACCOUNT_SECURITY, OTHER }
enum class ComplaintStatus { OPEN, IN_REVIEW, RESOLVED }
enum class AnnouncementSeverity { INFO, WARNING, PROMO }

inline fun <reified T : Enum<T>> safeEnum(raw: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name == raw } ?: default

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val phoneNumber: String? = null,
    val phoneVerified: Boolean = false,
    val email: String? = null,
    val upiHandlePreview: String = "",
    val accountStatus: String = AccountStatus.ACTIVE.name,
    val language: String = "en",
    val notificationsEnabled: Boolean = true,
    val biometricLockEnabled: Boolean = false,
    val referralCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DemoWallet(
    @DocumentId val id: String = "",
    val userId: String = "",
    val demoBalance: Double = 0.0,
    val dailyDemoLimit: Double = 10000.0,
    val monthlyDemoLimit: Double = 100000.0,
    val totalDemoAdded: Double = 0.0,
    val totalDemoSpent: Double = 0.0,
    val walletFrozen: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DemoLedgerTx(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = TxCategory.DEMO_TOPUP.name,
    val amount: Double = 0.0,
    val direction: String = TxDirection.CREDIT.name,
    val status: String = TxStatus.DEMO_COMPLETED.name,
    val referenceCode: String = "",
    val counterparty: String = "",
    val mode: String = TxMode.DEMO_WALLET.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SavingPlan(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val frequency: String = SavingFrequency.DAILY.name,
    val category: String = SavingCategory.GENERAL.name,
    val installmentAmount: Double = 100.0,
    val targetAmount: Double = 3000.0,
    val savedAmount: Double = 0.0,
    val status: String = SavingStatus.ACTIVE.name,
    val autoReminder: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SavingEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val planId: String = "",
    val planTitle: String = "",
    val amount: Double = 0.0,
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class UserNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = NotificationType.SYSTEM.name,
    val readFlag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ComplaintTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userPhone: String = "",
    val category: String = ComplaintCategory.OTHER.name,
    val subject: String = "",
    val description: String = "",
    val status: String = ComplaintStatus.OPEN.name,
    val adminNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CashbackOffer(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val couponCode: String = "",
    val cashbackText: String = "",
    val minAmount: Double = 0.0,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PlatformAnnouncement(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val severity: String = AnnouncementSeverity.INFO.name,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SavingTemplate(
    @DocumentId val id: String = "",
    val title: String = "",
    val frequency: String = SavingFrequency.DAILY.name,
    val suggestedInstallment: Double = 100.0,
    val suggestedTarget: Double = 3000.0,
    val category: String = SavingCategory.GENERAL.name,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    val action: String = "",
    val targetPath: String = "",
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

data class IntegrationModuleSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val integrationPartner: String,
    val regulatoryRequirement: String,
    val inputLabel: String,
    val inputHint: String,
)

data class FinancialEducationLesson(
    val id: String,
    val title: String,
    val duration: String,
    val tag: String,
    val summary: String,
    val keyTakeaways: List<String>,
)

data class FaqItem(
    val question: String,
    val answer: String,
)
