package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.auth.IndianPhoneValidator
import com.example.data.model.AccountStatus
import com.example.data.model.AnnouncementSeverity
import com.example.data.model.AuditLog
import com.example.data.model.CashbackOffer
import com.example.data.model.ComplaintStatus
import com.example.data.model.ComplaintTicket
import com.example.data.model.DemoLedgerTx
import com.example.data.model.PlatformAnnouncement
import com.example.data.model.SavingCategory
import com.example.data.model.SavingFrequency
import com.example.data.model.SavingTemplate
import com.example.data.model.TxStatus
import com.example.data.model.UserProfile
import com.example.data.repository.UiState
import com.example.ui.components.ComplianceBanner
import com.example.ui.components.PillTone
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatInr
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BrandIceBlue
import com.example.ui.theme.BrandPrimaryBlue
import com.example.ui.theme.BrandRoyalBlue
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.SuccessEmerald

@Composable
fun ProfileAndAdminScreen(
    profile: UserProfile?,
    isAdmin: Boolean,
    adminUsersState: UiState<List<UserProfile>>,
    adminLedgerState: UiState<List<DemoLedgerTx>>,
    adminComplaintsState: UiState<List<ComplaintTicket>>,
    offersState: UiState<List<CashbackOffer>>,
    announcementsState: UiState<List<PlatformAnnouncement>>,
    templatesState: UiState<List<SavingTemplate>>,
    auditLogsState: UiState<List<AuditLog>>,
    onUpdateProfile: (String, String?, Boolean, String, Boolean, Boolean) -> Unit,
    onSignOut: () -> Unit,
    onAdminUpdateUserStatus: (String, AccountStatus) -> Unit,
    onAdminUpdateLedgerStatus: (String, TxStatus) -> Unit,
    onAdminUpdateComplaint: (String, ComplaintStatus, String) -> Unit,
    onAdminCreateOffer: (String, String, String, String, Double) -> Unit,
    onAdminDeleteOffer: (String) -> Unit,
    onAdminCreateAnnouncement: (String, String, AnnouncementSeverity) -> Unit,
    onAdminCreateTemplate: (String, SavingFrequency, Double, Double, SavingCategory) -> Unit,
) {
    var showAdminDashboard by remember { mutableStateOf(false) }

    if (showAdminDashboard && isAdmin) {
        BackHandler { showAdminDashboard = false }
        AdminDashboardPanel(
            users = (adminUsersState as? UiState.Success)?.data.orEmpty(),
            ledger = (adminLedgerState as? UiState.Success)?.data.orEmpty(),
            complaints = (adminComplaintsState as? UiState.Success)?.data.orEmpty(),
            offers = (offersState as? UiState.Success)?.data.orEmpty(),
            announcements = (announcementsState as? UiState.Success)?.data.orEmpty(),
            templates = (templatesState as? UiState.Success)?.data.orEmpty(),
            auditLogs = (auditLogsState as? UiState.Success)?.data.orEmpty(),
            onExitAdmin = { showAdminDashboard = false },
            onUpdateUserStatus = onAdminUpdateUserStatus,
            onUpdateLedgerStatus = onAdminUpdateLedgerStatus,
            onUpdateComplaint = onAdminUpdateComplaint,
            onCreateOffer = onAdminCreateOffer,
            onDeleteOffer = onAdminDeleteOffer,
            onCreateAnnouncement = onAdminCreateAnnouncement,
            onCreateTemplate = onAdminCreateTemplate
        )
        return
    }

    var avatarUri by remember { mutableStateOf<Uri?>(null) }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) avatarUri = uri
    }

    var fullName by remember(profile?.fullName) { mutableStateOf(profile?.fullName ?: "") }
    var phoneDigits by remember(profile?.phoneNumber) {
        mutableStateOf(profile?.phoneNumber?.takeLast(10) ?: "")
    }
    var language by remember(profile?.language) { mutableStateOf(profile?.language ?: "en") }
    var notificationsEnabled by remember(profile?.notificationsEnabled) {
        mutableStateOf(profile?.notificationsEnabled ?: true)
    }
    var biometricEnabled by remember(profile?.biometricLockEnabled) {
        mutableStateOf(profile?.biometricLockEnabled ?: false)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header & Zero-Permission Photo Picker
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(BrandIceBlue)
                            .clickable {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (avatarUri != null) {
                            AsyncImage(
                                model = avatarUri,
                                contentDescription = "Profile photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Pick photo", tint = BrandRoyalBlue)
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(profile?.fullName ?: "Daily Saver", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(profile?.upiHandlePreview ?: "pending@dailysaving", style = MaterialTheme.typography.bodySmall, color = BrandPrimaryBlue)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(
                                label = profile?.accountStatus ?: "ACTIVE",
                                tone = if (profile?.accountStatus == "ACTIVE") PillTone.GREEN else PillTone.RED
                            )
                            if (isAdmin) {
                                StatusPill(label = "ADMIN VERIFIED", tone = PillTone.BLUE)
                            }
                        }
                    }
                }
            }
        }

        // Account & Settings Editor
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Account & Security Settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phoneDigits,
                        onValueChange = { phoneDigits = it.filter(Char::isDigit).take(10) },
                        label = { Text("Indian Mobile Number (+91)") },
                        prefix = { Text("+91 ", fontWeight = FontWeight.Bold) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Language:", style = MaterialTheme.typography.labelLarge)
                        FilterChip(selected = language == "en", onClick = { language = "en" }, label = { Text("English") })
                        FilterChip(selected = language == "hi", onClick = { language = "hi" }, label = { Text("हिन्दी") })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Goal & Security Notifications", fontWeight = FontWeight.SemiBold)
                            Text("Alert when saving targets complete", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = notificationsEnabled, onCheckedChange = { notificationsEnabled = it })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("App Lock Preference", fontWeight = FontWeight.SemiBold)
                            Text("Require device verification on sensitive actions", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = biometricEnabled, onCheckedChange = { biometricEnabled = it })
                    }
                    Button(
                        onClick = {
                            val normalized = IndianPhoneValidator.normalizeTenDigits(phoneDigits)
                            val validPhone = if (IndianPhoneValidator.isValidIndianMobile(normalized))
                                IndianPhoneValidator.formatE164(normalized) else null
                            onUpdateProfile(
                                fullName,
                                validPhone,
                                profile?.phoneVerified == true || validPhone != null,
                                language,
                                notificationsEnabled,
                                biometricEnabled
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("save_profile_button")
                    ) { Text("Save Profile & Preferences") }
                }
            }
        }

        // Security Guarantee
        item {
            ComplianceBanner(
                title = "Data & Credential Protection",
                message = "Daily Saving never stores UPI PINs, OTP codes, or banking passwords. Admin access is strictly validated server-side via Firestore Security Rules.",
                isWarning = false
            )
        }

        // Admin Portal Entry (Visible only when server-side admin role verified)
        if (isAdmin) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandRoyalBlue)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Authorized Admin Console", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Manage users, ledger, complaints, offers, templates & audit logs", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                        }
                        Button(
                            onClick = { showAdminDashboard = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = BrandRoyalBlue),
                            modifier = Modifier.testTag("open_admin_dashboard_button")
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Open", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Secure Logout
        item {
            OutlinedButton(
                onClick = onSignOut,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorCrimson),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("logout_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
                Spacer(Modifier.width(8.dp))
                Text("Secure Logout", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AdminDashboardPanel(
    users: List<UserProfile>,
    ledger: List<DemoLedgerTx>,
    complaints: List<ComplaintTicket>,
    offers: List<CashbackOffer>,
    announcements: List<PlatformAnnouncement>,
    templates: List<SavingTemplate>,
    auditLogs: List<AuditLog>,
    onExitAdmin: () -> Unit,
    onUpdateUserStatus: (String, AccountStatus) -> Unit,
    onUpdateLedgerStatus: (String, TxStatus) -> Unit,
    onUpdateComplaint: (String, ComplaintStatus, String) -> Unit,
    onCreateOffer: (String, String, String, String, Double) -> Unit,
    onDeleteOffer: (String) -> Unit,
    onCreateAnnouncement: (String, String, AnnouncementSeverity) -> Unit,
    onCreateTemplate: (String, SavingFrequency, Double, Double, SavingCategory) -> Unit,
) {
    var adminTab by remember { mutableIntStateOf(0) }
    var userQuery by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = BrandRoyalBlue) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onExitAdmin) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Text("Admin Operations Console", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                }
                StatusPill(label = "RBAC ACTIVE", tone = PillTone.GREEN)
            }
        }

        ScrollableTabRow(selectedTabIndex = adminTab, edgePadding = 12.dp) {
            listOf("Analytics", "Users", "Ledger", "Complaints", "Offers & Notices", "Templates", "Audit Logs")
                .forEachIndexed { idx, title ->
                    Tab(selected = adminTab == idx, onClick = { adminTab = idx }, text = { Text(title) })
                }
        }

        when (adminTab) {
            0 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SectionHeader(title = "Platform Analytics", subtitle = "Real-time Firestore metrics")
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminKpiCard("Total Users", users.size.toString(), Modifier.weight(1f))
                        AdminKpiCard("Open Tickets", complaints.count { it.status != "RESOLVED" }.toString(), Modifier.weight(1f))
                    }
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminKpiCard("Demo Volume", formatInr(ledger.sumOf { it.amount }), Modifier.weight(1f))
                        AdminKpiCard("Active Offers", offers.count { it.active }.toString(), Modifier.weight(1f))
                    }
                }
                item {
                    AdminKpiCard("Recorded Audit Actions", auditLogs.size.toString(), Modifier.fillMaxWidth())
                }
            }

            1 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = userQuery,
                        onValueChange = { userQuery = it },
                        label = { Text("Search users by name, phone, or UID") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                val filtered = users.filter {
                    userQuery.isBlank() ||
                        it.fullName.contains(userQuery, ignoreCase = true) ||
                        (it.phoneNumber ?: "").contains(userQuery, ignoreCase = true) ||
                        it.userId.contains(userQuery, ignoreCase = true)
                }
                items(filtered, key = { it.userId }) { u ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(u.fullName, fontWeight = FontWeight.Bold)
                                StatusPill(label = u.accountStatus, tone = if (u.accountStatus == "ACTIVE") PillTone.GREEN else PillTone.RED)
                            }
                            Text("${u.phoneNumber ?: u.email ?: u.userId} • ${u.upiHandlePreview}", style = MaterialTheme.typography.bodySmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(AccountStatus.entries) { st ->
                                    FilterChip(
                                        selected = u.accountStatus == st.name,
                                        onClick = { onUpdateUserStatus(u.userId, st) },
                                        label = { Text(st.name) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            2 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { SectionHeader(title = "Transaction & Payment Monitoring", subtitle = "${ledger.size} ledger events") }
                items(ledger, key = { it.id }) { tx ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${tx.title} (${formatInr(tx.amount)})", fontWeight = FontWeight.Bold)
                                StatusPill(label = tx.status, tone = PillTone.BLUE)
                            }
                            Text("User: ${tx.userId.take(12)} • Ref: ${tx.referenceCode}", style = MaterialTheme.typography.bodySmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(TxStatus.entries) { st ->
                                    FilterChip(
                                        selected = tx.status == st.name,
                                        onClick = { onUpdateLedgerStatus(tx.id, st) },
                                        label = { Text(st.name) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            3 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { SectionHeader(title = "Complaints Management (${complaints.size})") }
                items(complaints, key = { it.id }) { cmp ->
                    var note by remember(cmp.id) { mutableStateOf(cmp.adminNote ?: "") }
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(cmp.subject, fontWeight = FontWeight.Bold)
                                StatusPill(label = cmp.status, tone = PillTone.AMBER)
                            }
                            Text(cmp.description, style = MaterialTheme.typography.bodySmall)
                            OutlinedTextField(
                                value = note,
                                onValueChange = { note = it },
                                label = { Text("Resolution Note") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(ComplaintStatus.entries) { st ->
                                    FilterChip(
                                        selected = cmp.status == st.name,
                                        onClick = { onUpdateComplaint(cmp.id, st, note) },
                                        label = { Text(st.name) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            4 -> {
                var oTitle by remember { mutableStateOf("") }
                var oSub by remember { mutableStateOf("") }
                var oCode by remember { mutableStateOf("") }
                var oCashback by remember { mutableStateOf("5% Demo Bonus") }
                var nTitle by remember { mutableStateOf("") }
                var nBody by remember { mutableStateOf("") }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Publish Cashback Offer", fontWeight = FontWeight.Bold)
                                OutlinedTextField(oTitle, { oTitle = it }, label = { Text("Offer Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(oSub, { oSub = it }, label = { Text("Subtitle") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(oCode, { oCode = it.uppercase() }, label = { Text("Coupon Code") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(oCashback, { oCashback = it }, label = { Text("Reward Text") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Button(onClick = {
                                    onCreateOffer(oTitle, oSub, oCode, oCashback, 100.0)
                                    oTitle = ""; oSub = ""; oCode = ""
                                }) { Text("Publish Offer") }
                            }
                        }
                    }
                    items(offers, key = { it.id }) { offer ->
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text("${offer.title} (${offer.couponCode})", fontWeight = FontWeight.Bold)
                                    Text(offer.cashbackText, style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { onDeleteOffer(offer.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete offer", tint = ErrorCrimson)
                                }
                            }
                        }
                    }
                    item {
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Publish Platform Notification", fontWeight = FontWeight.Bold)
                                OutlinedTextField(nTitle, { nTitle = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(nBody, { nBody = it }, label = { Text("Message") }, modifier = Modifier.fillMaxWidth())
                                Button(onClick = {
                                    onCreateAnnouncement(nTitle, nBody, AnnouncementSeverity.INFO)
                                    nTitle = ""; nBody = ""
                                }) { Text("Broadcast Notice (${announcements.size})") }
                            }
                        }
                    }
                }
            }

            5 -> {
                var tTitle by remember { mutableStateOf("") }
                var tInst by remember { mutableStateOf("100") }
                var tTarget by remember { mutableStateOf("3000") }
                var tFreq by remember { mutableStateOf(SavingFrequency.DAILY) }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Create Featured Saving Template", fontWeight = FontWeight.Bold)
                                OutlinedTextField(tTitle, { tTitle = it }, label = { Text("Template Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(SavingFrequency.DAILY, SavingFrequency.WEEKLY, SavingFrequency.MONTHLY).forEach { f ->
                                        FilterChip(selected = tFreq == f, onClick = { tFreq = f }, label = { Text(f.name) })
                                    }
                                }
                                OutlinedTextField(tInst, { tInst = it.filter(Char::isDigit) }, label = { Text("Suggested Installment") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(tTarget, { tTarget = it.filter(Char::isDigit) }, label = { Text("Suggested Target") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Button(onClick = {
                                    onCreateTemplate(
                                        tTitle, tFreq, tInst.toDoubleOrNull() ?: 100.0, tTarget.toDoubleOrNull() ?: 3000.0, SavingCategory.GENERAL
                                    )
                                    tTitle = ""
                                }) { Text("Publish Template (${templates.size})") }
                            }
                        }
                    }
                }
            }

            6 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { SectionHeader(title = "Immutable Audit Logs (${auditLogs.size})") }
                items(auditLogs, key = { it.id }) { log ->
                    Card(shape = RoundedCornerShape(14.dp)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(log.action, fontWeight = FontWeight.Bold, color = BrandRoyalBlue)
                            Text("${log.targetPath} • ${log.details}", style = MaterialTheme.typography.bodySmall)
                            Text("${log.actorEmail} • ${formatTimestamp(log.createdAt)}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BrandIceBlue)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = BrandRoyalBlue)
            Text(value, style = MaterialTheme.typography.headlineMedium, color = BrandRoyalBlue, fontWeight = FontWeight.Bold)
        }
    }
}
