package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CashbackOffer
import com.example.data.model.DemoLedgerTx
import com.example.data.model.DemoWallet
import com.example.data.model.PlatformAnnouncement
import com.example.data.model.SavingPlan
import com.example.data.model.SavingStatus
import com.example.data.model.TxDirection
import com.example.data.model.UserNotification
import com.example.data.model.UserProfile
import com.example.data.repository.UiState
import com.example.ui.components.ComplianceBanner
import com.example.ui.components.DailySavingLogoMark
import com.example.ui.components.PillTone
import com.example.ui.components.ReceiptDialog
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatInr
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BrandAzure
import com.example.ui.theme.BrandIceBlue
import com.example.ui.theme.BrandPrimaryBlue
import com.example.ui.theme.BrandRoyalBlue
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessSoft

@Composable
fun HomeDashboardScreen(
    profileState: UiState<UserProfile?>,
    walletState: UiState<DemoWallet?>,
    savingPlansState: UiState<List<SavingPlan>>,
    ledgerState: UiState<List<DemoLedgerTx>>,
    notificationsState: UiState<List<UserNotification>>,
    offersState: UiState<List<CashbackOffer>>,
    announcementsState: UiState<List<PlatformAnnouncement>>,
    onNavigateSavings: () -> Unit,
    onNavigatePaymentsModule: (String) -> Unit,
    onOpenWalletHub: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    var hideBalance by remember { mutableStateOf(false) }
    var selectedReceipt by remember { mutableStateOf<DemoLedgerTx?>(null) }

    val profile = (profileState as? UiState.Success)?.data
    val wallet = (walletState as? UiState.Success)?.data
    val plans = (savingPlansState as? UiState.Success)?.data.orEmpty()
    val ledger = (ledgerState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val offers = (offersState as? UiState.Success)?.data.orEmpty().filter { it.active }
    val announcements = (announcementsState as? UiState.Success)?.data.orEmpty().filter { it.active }

    val unreadCount = notifications.count { !it.readFlag }
    val totalSaved = plans.sumOf { it.savedAmount }
    val activeGoals = plans.count { it.status == SavingStatus.ACTIVE.name }
    val isHindi = profile?.language == "hi"

    selectedReceipt?.let { tx ->
        ReceiptDialog(tx = tx, onDismiss = { selectedReceipt = null })
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Welcome Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DailySavingLogoMark(size = 42.dp)
                    Column {
                        Text(
                            text = if (isHindi) "नमस्ते, ${profile?.fullName ?: "सदस्य"}" else "Welcome, ${profile?.fullName ?: "Daily Saver"}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = profile?.phoneNumber ?: profile?.email ?: "Verified Session",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            StatusPill(
                                label = if (profile?.phoneVerified == true) "OTP Verified" else "Google Verified",
                                tone = PillTone.GREEN
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge { Text(unreadCount.toString()) }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = BrandRoyalBlue)
                        }
                    }
                    IconButton(
                        onClick = onOpenProfile,
                        modifier = Modifier.testTag("home_profile_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(BrandIceBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (profile?.fullName?.firstOrNull() ?: 'D').uppercaseChar().toString(),
                                style = MaterialTheme.typography.titleSmall,
                                color = BrandRoyalBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 2. Demo Wallet Hero Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(BrandRoyalBlue, BrandPrimaryBlue, BrandAzure)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "DEMO WALLET • SANDBOX BALANCE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            IconButton(
                                onClick = { hideBalance = !hideBalance },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (hideBalance) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle balance visibility",
                                    tint = Color.White
                                )
                            }
                        }

                        if (walletState is UiState.Loading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(28.dp))
                        } else {
                            Text(
                                text = if (hideBalance) "₹ ••••••" else formatInr(wallet?.demoBalance ?: 0.0),
                                style = MaterialTheme.typography.displayLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = if (wallet?.walletFrozen == true)
                                "Wallet Frozen • Unfreeze in Wallet Security"
                            else
                                "Non-monetary sandbox credits until RBI PPI & partner bank approval",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onOpenWalletHub,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = BrandRoyalBlue
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("hero_add_demo_money_button")
                            ) {
                                Icon(Icons.Default.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Add Demo Funds", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onNavigatePaymentsModule("my_qr") },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("hero_my_qr_button")
                            ) {
                                Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("My QR", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // 3. Quick Actions Grid (2 rows of 4)
        item {
            SectionHeader(
                title = if (isHindi) "त्वरित सेवाएं" else "Quick Banking & Savings",
                subtitle = "Integration-ready payment rails & daily saving tools"
            )
        }
        item {
            val actions = listOf(
                QuickAction("Send Money", Icons.AutoMirrored.Filled.Send) { onNavigatePaymentsModule("send_money") },
                QuickAction("Receive", Icons.AutoMirrored.Filled.CallReceived) { onNavigatePaymentsModule("receive_money") },
                QuickAction("Scan QR", Icons.Default.QrCodeScanner) { onNavigatePaymentsModule("scan_qr") },
                QuickAction("My QR", Icons.Default.QrCode2) { onNavigatePaymentsModule("my_qr") },
                QuickAction("Add Demo", Icons.Default.AccountBalanceWallet) { onOpenWalletHub() },
                QuickAction("Banks", Icons.Default.AccountBalance) { onNavigatePaymentsModule("link_bank") },
                QuickAction("History", Icons.Default.History) { onOpenWalletHub() },
                QuickAction("Savings", Icons.Default.Savings) { onNavigateSavings() },
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                actions.chunked(4).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { item ->
                            QuickActionTile(
                                label = item.label,
                                icon = item.icon,
                                onClick = item.onClick,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 4. Daily Savings Summary Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Daily Savings Summary",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "$activeGoals active personal saving plans",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(color = SuccessSoft, shape = RoundedCornerShape(12.dp)) {
                            Text(
                                text = formatInr(totalSaved),
                                style = MaterialTheme.typography.titleMedium,
                                color = SuccessEmerald,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    if (plans.isEmpty()) {
                        Text(
                            "Start a ₹50/day, weekly, or monthly personal saving plan to build consistent financial discipline.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        plans.take(2).forEach { plan ->
                            val progress = (plan.savedAmount / plan.targetAmount.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(plan.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${formatInr(plan.savedAmount)} / ${formatInr(plan.targetAmount)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BrandPrimaryBlue
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                                    color = if (progress >= 1f) SuccessEmerald else BrandPrimaryBlue,
                                    trackColor = BrandIceBlue
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Tracker only — separate from bank deposits",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onNavigateSavings,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("home_open_savings_button")
                        ) {
                            Text("Manage Plans")
                        }
                    }
                }
            }
        }

        // 5. Announcements (if any)
        if (announcements.isNotEmpty()) {
            item {
                val ann = announcements.first()
                ComplianceBanner(
                    title = ann.title,
                    message = ann.body,
                    isWarning = ann.severity == "WARNING"
                )
            }
        }

        // 6. Cashback & Promo Offers
        if (offers.isNotEmpty()) {
            item {
                SectionHeader(title = "Cashback & Rewards", subtitle = "Admin-curated sandbox milestones")
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(offers, key = { it.id }) { offer ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = BrandIceBlue),
                            modifier = Modifier.width(240.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.LocalOffer, contentDescription = null, tint = BrandRoyalBlue, modifier = Modifier.size(16.dp))
                                    Text(offer.cashbackText, style = MaterialTheme.typography.labelLarge, color = BrandRoyalBlue, fontWeight = FontWeight.Bold)
                                }
                                Text(offer.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(offer.subtitle, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                StatusPill(label = "CODE: ${offer.couponCode}", tone = PillTone.BLUE)
                            }
                        }
                    }
                }
            }
        }

        // 7. Recent Transaction History
        item {
            SectionHeader(
                title = "Recent Ledger Activity",
                subtitle = "Demo wallet & personal saving entries",
                actionLabel = "View All",
                onAction = onOpenWalletHub
            )
        }
        if (ledger.isEmpty()) {
            item {
                ComplianceBanner(
                    title = "No Ledger Entries Yet",
                    message = "Add demo funds or log a saving plan contribution to generate verifiable sandbox receipts.",
                    isWarning = false
                )
            }
        } else {
            items(ledger.take(5), key = { it.id }) { tx ->
                val isCredit = tx.direction == TxDirection.CREDIT.name
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedReceipt = tx }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(tx.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${tx.referenceCode} • ${formatTimestamp(tx.createdAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${if (isCredit) "+" else "-"}${formatInr(tx.amount)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isCredit) SuccessEmerald else BrandRoyalBlue,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Tap for receipt",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class QuickAction(val label: String, val icon: ImageVector, val onClick: () -> Unit)

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(BrandIceBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = BrandRoyalBlue, modifier = Modifier.size(20.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
