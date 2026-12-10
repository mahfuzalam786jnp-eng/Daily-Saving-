package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HelpCenter
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.CashbackOffer
import com.example.data.model.ComplaintCategory
import com.example.data.model.ComplaintTicket
import com.example.data.model.DemoLedgerTx
import com.example.data.model.DemoWallet
import com.example.data.model.StaticFintechCatalog
import com.example.data.model.TxDirection
import com.example.data.model.UserNotification
import com.example.data.model.UserProfile
import com.example.data.repository.UiState
import com.example.ui.components.ComplianceBanner
import com.example.ui.components.PillTone
import com.example.ui.components.ReceiptDialog
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatInr
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BrandIceBlue
import com.example.ui.theme.BrandPrimaryBlue
import com.example.ui.theme.BrandRoyalBlue
import com.example.ui.theme.SuccessEmerald

@Composable
fun SupportAndWalletScreen(
    initialSubTab: Int,
    profile: UserProfile?,
    wallet: DemoWallet?,
    ledgerState: UiState<List<DemoLedgerTx>>,
    offersState: UiState<List<CashbackOffer>>,
    notificationsState: UiState<List<UserNotification>>,
    complaintsState: UiState<List<ComplaintTicket>>,
    onAddDemoFunds: (DemoWallet, Double, String) -> Unit,
    onToggleFreeze: (Boolean) -> Unit,
    onUpdateLimits: (Double, Double) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onSubmitComplaint: (String, ComplaintCategory, String, String) -> Unit,
) {
    var selectedTab by remember(initialSubTab) { mutableIntStateOf(initialSubTab) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Demo Wallet") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Offers & Refer") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Support & Legal") })
        }

        when (selectedTab) {
            0 -> DemoWalletTab(
                wallet = wallet,
                ledger = (ledgerState as? UiState.Success)?.data.orEmpty(),
                onAddDemoFunds = onAddDemoFunds,
                onToggleFreeze = onToggleFreeze,
                onUpdateLimits = onUpdateLimits
            )
            1 -> OffersAndNotificationsTab(
                profile = profile,
                offers = (offersState as? UiState.Success)?.data.orEmpty().filter { it.active },
                notifications = (notificationsState as? UiState.Success)?.data.orEmpty(),
                onMarkRead = onMarkNotificationRead
            )
            2 -> SupportAndLegalTab(
                profile = profile,
                complaints = (complaintsState as? UiState.Success)?.data.orEmpty(),
                onSubmitComplaint = onSubmitComplaint
            )
        }
    }
}

@Composable
private fun DemoWalletTab(
    wallet: DemoWallet?,
    ledger: List<DemoLedgerTx>,
    onAddDemoFunds: (DemoWallet, Double, String) -> Unit,
    onToggleFreeze: (Boolean) -> Unit,
    onUpdateLimits: (Double, Double) -> Unit,
) {
    var addAmountStr by remember { mutableStateOf("500") }
    var showLimitsDialog by remember { mutableStateOf(false) }
    var selectedReceipt by remember { mutableStateOf<DemoLedgerTx?>(null) }

    selectedReceipt?.let { ReceiptDialog(tx = it, onDismiss = { selectedReceipt = null }) }

    if (showLimitsDialog && wallet != null) {
        var dailyStr by remember { mutableStateOf(wallet.dailyDemoLimit.toInt().toString()) }
        var monthlyStr by remember { mutableStateOf(wallet.monthlyDemoLimit.toInt().toString()) }
        AlertDialog(
            onDismissRequest = { showLimitsDialog = false },
            title = { Text("Demo Wallet Limits", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = dailyStr,
                        onValueChange = { dailyStr = it.filter(Char::isDigit) },
                        label = { Text("Daily Demo Limit (₹100–₹2,00,000)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = monthlyStr,
                        onValueChange = { monthlyStr = it.filter(Char::isDigit) },
                        label = { Text("Monthly Demo Limit (₹1,000–₹10,00,000)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateLimits(dailyStr.toDoubleOrNull() ?: 10000.0, monthlyStr.toDoubleOrNull() ?: 100000.0)
                    showLimitsDialog = false
                }) { Text("Save Limits") }
            },
            dismissButton = { TextButton(onClick = { showLimitsDialog = false }) { Text("Cancel") } }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ComplianceBanner(
                title = "Demo Sandbox Wallet Only",
                message = "Balances and top-ups here are non-monetary sandbox credits until RBI PPI authorization and compliant partner bank escrow arrangements are active.",
                isWarning = true
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Demo Balance", style = MaterialTheme.typography.bodySmall)
                            Text(
                                formatInr(wallet?.demoBalance ?: 0.0),
                                style = MaterialTheme.typography.displayMedium,
                                color = BrandRoyalBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        StatusPill(
                            label = if (wallet?.walletFrozen == true) "FROZEN" else "SANDBOX ACTIVE",
                            tone = if (wallet?.walletFrozen == true) PillTone.RED else PillTone.GREEN
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(500, 1000, 2500).forEach { preset ->
                            FilterChip(
                                selected = addAmountStr == preset.toString(),
                                onClick = { addAmountStr = preset.toString() },
                                label = { Text("+₹$preset") }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = addAmountStr,
                            onValueChange = { addAmountStr = it.filter(Char::isDigit) },
                            label = { Text("Demo Credit (INR)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val w = wallet ?: return@Button
                                val amt = addAmountStr.toDoubleOrNull() ?: 0.0
                                onAddDemoFunds(w, amt, "Demo Sandbox Top-Up")
                            },
                            enabled = wallet != null,
                            modifier = Modifier.height(52.dp).testTag("wallet_add_demo_button")
                        ) {
                            Text("Add Demo")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Freeze Demo Wallet", fontWeight = FontWeight.SemiBold)
                            Text("Instantly lock sandbox debits", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = wallet?.walletFrozen == true,
                            onCheckedChange = onToggleFreeze
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Limits: ${formatInr(wallet?.dailyDemoLimit ?: 10000.0)}/day • ${formatInr(wallet?.monthlyDemoLimit ?: 100000.0)}/mo",
                            style = MaterialTheme.typography.bodySmall
                        )
                        TextButton(onClick = { showLimitsDialog = true }) { Text("Adjust") }
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Wallet Transactions & Refund Tracker", subtitle = "${ledger.size} audit entries")
        }
        items(ledger, key = { it.id }) { tx ->
            val isCredit = tx.direction == TxDirection.CREDIT.name
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth().clickable { selectedReceipt = tx }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tx.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${tx.referenceCode} • ${tx.status.replace("_", " ")}", style = MaterialTheme.typography.bodySmall)
                        Text(formatTimestamp(tx.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        "${if (isCredit) "+" else "-"}${formatInr(tx.amount)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isCredit) SuccessEmerald else BrandRoyalBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun OffersAndNotificationsTab(
    profile: UserProfile?,
    offers: List<CashbackOffer>,
    notifications: List<UserNotification>,
    onMarkRead: (String) -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var couponInput by remember { mutableStateOf("") }
    var couponFeedback by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Refer & Earn
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BrandIceBlue)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = BrandRoyalBlue)
                        Text("Refer & Earn Rewards", style = MaterialTheme.typography.titleMedium, color = BrandRoyalBlue, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "Invite friends to build daily saving goals together. Share your verified referral code:",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(label = profile?.referralCode ?: "DS0000", tone = PillTone.BLUE)
                        OutlinedButton(onClick = {
                            clipboard.setText(AnnotatedString(profile?.referralCode ?: "DS0000"))
                            Toast.makeText(context, "Referral code copied", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copy Code")
                        }
                    }
                }
            }
        }

        // Coupon Validator
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Check Promotional Coupon", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = couponInput,
                            onValueChange = { couponInput = it.uppercase() },
                            label = { Text("Coupon Code") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = {
                            val match = offers.firstOrNull { it.couponCode.equals(couponInput.trim(), ignoreCase = true) }
                            couponFeedback = if (match != null) {
                                "Valid Coupon: ${match.title} (${match.cashbackText}, Min ${formatInr(match.minAmount)})"
                            } else {
                                "Coupon code not found in active offers."
                            }
                        }) { Text("Check") }
                    }
                    couponFeedback?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = BrandPrimaryBlue)
                    }
                }
            }
        }

        item { SectionHeader(title = "Active Cashback Offers (${offers.size})") }
        if (offers.isEmpty()) {
            item {
                Text("No active promotional offers published by Admin yet.", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            items(offers, key = { it.id }) { offer ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(offer.title, fontWeight = FontWeight.Bold)
                            Text(offer.subtitle, style = MaterialTheme.typography.bodySmall)
                            Text("Min goal: ${formatInr(offer.minAmount)}", style = MaterialTheme.typography.labelSmall)
                        }
                        StatusPill(label = offer.couponCode, tone = PillTone.GREEN)
                    }
                }
            }
        }

        item { SectionHeader(title = "Notifications (${notifications.size})") }
        items(notifications, key = { it.id }) { notif ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (notif.readFlag) MaterialTheme.colorScheme.surface else BrandIceBlue
                ),
                modifier = Modifier.fillMaxWidth().clickable { if (!notif.readFlag) onMarkRead(notif.id) }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = if (notif.readFlag) Icons.Default.MarkEmailRead else Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = BrandPrimaryBlue
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(notif.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(notif.message, style = MaterialTheme.typography.bodySmall)
                        Text(formatTimestamp(notif.createdAt), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun SupportAndLegalTab(
    profile: UserProfile?,
    complaints: List<ComplaintTicket>,
    onSubmitComplaint: (String, ComplaintCategory, String, String) -> Unit,
) {
    var category by remember { mutableStateOf(ComplaintCategory.WALLET_DEMO) }
    var subject by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var expandedFaqIndex by remember { mutableIntStateOf(-1) }
    var legalDialogTitle by remember { mutableStateOf<String?>(null) }

    legalDialogTitle?.let { title ->
        AlertDialog(
            onDismissRequest = { legalDialogTitle = null },
            icon = { Icon(Icons.Default.Gavel, contentDescription = null, tint = BrandPrimaryBlue) },
            title = { Text(title, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (title == "Privacy Policy") {
                        "Daily Saving collects only essential profile details (verified +91 phone number or account UID, name, saving plan records, and demo ledger audit records). We NEVER store UPI PINs, OTP codes, CVVs, or banking passwords. Access to your data is strictly isolated via Firebase Security Rules."
                    } else {
                        "Daily Saving Terms: The Wallet module operates strictly as a non-monetary Demo Sandbox until RBI PPI authorization and sponsor bank integrations are active. Daily/Weekly/Monthly Saving Plans are personal tracking tools and are not bank deposits, RDs, or SEBI-regulated investment products."
                    },
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = { TextButton(onClick = { legalDialogTitle = null }) { Text("Close") } }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Submit Complaint / Dispute
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.SupportAgent, contentDescription = null, tint = BrandPrimaryBlue)
                        Text("Complaints & Disputes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ComplaintCategory.entries) { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat.name.replace("_", " ")) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Subject") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Describe your issue") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onSubmitComplaint(profile?.phoneNumber ?: "Not Linked", category, subject, description)
                            subject = ""
                            description = ""
                        },
                        modifier = Modifier.fillMaxWidth().testTag("submit_complaint_button")
                    ) { Text("Submit Support Ticket") }
                }
            }
        }

        if (complaints.isNotEmpty()) {
            item { SectionHeader(title = "Your Support Tickets (${complaints.size})") }
            items(complaints, key = { it.id }) { cmp ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(cmp.subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            StatusPill(
                                label = cmp.status,
                                tone = when (cmp.status) {
                                    "RESOLVED" -> PillTone.GREEN
                                    "IN_REVIEW" -> PillTone.BLUE
                                    else -> PillTone.AMBER
                                }
                            )
                        }
                        Text(cmp.description, style = MaterialTheme.typography.bodySmall)
                        if (!cmp.adminNote.isNullOrBlank()) {
                            Text("Admin Resolution: ${cmp.adminNote}", style = MaterialTheme.typography.bodySmall, color = BrandPrimaryBlue, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // FAQs
        item { SectionHeader(title = "Help Center & FAQs") }
        items(StaticFintechCatalog.faqs.indices.toList()) { idx ->
            val faq = StaticFintechCatalog.faqs[idx]
            val expanded = expandedFaqIndex == idx
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth().clickable { expandedFaqIndex = if (expanded) -1 else idx }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(faq.question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                    }
                    if (expanded) {
                        Spacer(Modifier.height(6.dp))
                        Text(faq.answer, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Contact Us & Legal
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrandIceBlue)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Contact & Legal Compliance", style = MaterialTheme.typography.titleSmall, color = BrandRoyalBlue, fontWeight = FontWeight.Bold)
                    Text("Grievance Desk: support@dailysaving.in • Mon–Sat 9 AM–7 PM IST", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { legalDialogTitle = "Privacy Policy" }, modifier = Modifier.weight(1f)) {
                            Text("Privacy Policy")
                        }
                        OutlinedButton(onClick = { legalDialogTitle = "Terms & Conditions" }, modifier = Modifier.weight(1f)) {
                            Text("Terms of Use")
                        }
                    }
                }
            }
        }
    }
}
