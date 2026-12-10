package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.FinancialEducationLesson
import com.example.data.model.IntegrationModuleSpec
import com.example.data.model.StaticFintechCatalog
import com.example.data.model.UserProfile
import com.example.ui.components.ComplianceBanner
import com.example.ui.components.PillTone
import com.example.ui.components.QrCodeMatrixCanvas
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.BrandIceBlue
import com.example.ui.theme.BrandPrimaryBlue
import com.example.ui.theme.BrandRoyalBlue
import com.example.ui.theme.SuccessEmerald

@Composable
fun PaymentsAndBillsScreen(
    profile: UserProfile?,
    preselectedModuleId: String?,
    onClearPreselected: () -> Unit,
    onOpenWalletHistory: () -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var activeModule by remember { mutableStateOf<IntegrationModuleSpec?>(null) }
    var activeLesson by remember { mutableStateOf<FinancialEducationLesson?>(null) }

    LaunchedEffect(preselectedModuleId) {
        if (!preselectedModuleId.isNullOrBlank()) {
            val all = StaticFintechCatalog.upiModules +
                StaticFintechCatalog.bbpsModules +
                StaticFintechCatalog.regulatedServices
            activeModule = all.firstOrNull { it.id == preselectedModuleId }
            onClearPreselected()
        }
    }

    activeModule?.let { spec ->
        IntegrationModuleDialog(
            spec = spec,
            profile = profile,
            onDismiss = { activeModule = null }
        )
    }

    activeLesson?.let { lesson ->
        AlertDialog(
            onDismissRequest = { activeLesson = null },
            icon = { Icon(Icons.Default.School, contentDescription = null, tint = BrandPrimaryBlue) },
            title = { Text(lesson.title, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(label = "${lesson.tag} • ${lesson.duration}", tone = PillTone.BLUE)
                    Text(lesson.summary, style = MaterialTheme.typography.bodyMedium)
                    lesson.keyTakeaways.forEach { bullet ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessEmerald, modifier = Modifier.size(16.dp))
                            Text(bullet, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { activeLesson = null }) { Text("Done") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("UPI & Banks") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Bills & BBPS") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Services & Edu") })
        }

        when (selectedTab) {
            0 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    ComplianceBanner(
                        title = "UPI & Banking Integration-Ready Rail",
                        message = "All UPI modules below are prepared for NPCI PSP & sponsor bank integration. Live money transfers remain disabled until regulatory certification. Never stores UPI PINs.",
                        isWarning = true
                    )
                }
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = BrandIceBlue),
                        modifier = Modifier.fillMaxWidth().clickable { onOpenWalletHistory() }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("UPI & Demo Ledger Receipts", style = MaterialTheme.typography.titleSmall, color = BrandRoyalBlue, fontWeight = FontWeight.Bold)
                                Text("View sandbox transaction history, receipts & refund tracker", style = MaterialTheme.typography.bodySmall)
                            }
                            StatusPill(label = "OPEN LEDGER", tone = PillTone.BLUE)
                        }
                    }
                }
                items(StaticFintechCatalog.upiModules, key = { it.id }) { mod ->
                    ModuleCard(
                        spec = mod,
                        badge = if (mod.id == "my_qr" || mod.id == "scan_qr") "PREVIEW READY" else "PSP PENDING",
                        tone = if (mod.id == "my_qr" || mod.id == "scan_qr") PillTone.BLUE else PillTone.AMBER,
                        icon = if (mod.id.contains("qr")) Icons.Default.QrCode2 else if (mod.id.contains("bank")) Icons.Default.AccountBalance else Icons.Default.Payments,
                        onClick = { activeModule = mod }
                    )
                }
            }

            1 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    ComplianceBanner(
                        title = "Bharat BillPay (BBPS) Integration-Ready",
                        message = "Validate subscriber/consumer IDs and preview biller categories. Live bill fetch and payment execution activate once authorized BBPS partner credentials are configured.",
                        isWarning = true
                    )
                }
                items(StaticFintechCatalog.bbpsModules, key = { it.id }) { mod ->
                    ModuleCard(
                        spec = mod,
                        badge = "BBPS PARTNER PENDING",
                        tone = PillTone.AMBER,
                        icon = Icons.Default.Bolt,
                        onClick = { activeModule = mod }
                    )
                }
            }

            2 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    ComplianceBanner(
                        title = "Regulated Financial Products (Informational Only)",
                        message = "Digital Gold, Insurance, Loans, Mutual Funds, Share Market, and Credit Score remain disabled until appropriate RBI/SEBI/IRDAI partner approvals.",
                        isWarning = true
                    )
                }
                items(StaticFintechCatalog.regulatedServices, key = { it.id }) { mod ->
                    ModuleCard(
                        spec = mod,
                        badge = "INFORMATIONAL",
                        tone = PillTone.AMBER,
                        icon = Icons.Default.CreditCard,
                        onClick = { activeModule = mod }
                    )
                }
                item {
                    Spacer(Modifier.height(4.dp))
                    SectionHeader(
                        title = "Financial Education Library",
                        subtitle = "Interactive personal finance literacy guides"
                    )
                }
                items(StaticFintechCatalog.educationLessons, key = { it.id }) { lesson ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().clickable { activeLesson = lesson }
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(label = lesson.tag, tone = PillTone.GREEN)
                                Text(lesson.duration, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(lesson.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(lesson.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModuleCard(
    spec: IntegrationModuleSpec,
    badge: String,
    tone: PillTone,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = BrandIceBlue,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(44.dp)
            ) {
                Icon(icon, contentDescription = spec.title, tint = BrandRoyalBlue, modifier = Modifier.padding(10.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(spec.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(spec.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            StatusPill(label = badge, tone = tone)
        }
    }
}

@Composable
private fun IntegrationModuleDialog(
    spec: IntegrationModuleSpec,
    profile: UserProfile?,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var inputVal by remember { mutableStateOf("") }
    var parsedSummary by remember { mutableStateOf<String?>(null) }

    val handle = profile?.upiHandlePreview?.ifBlank { "member@dailysaving.pending" } ?: "member@dailysaving.pending"
    val userName = profile?.fullName?.ifBlank { "Daily Saver" } ?: "Daily Saver"
    val upiUri = buildString {
        append("upi://pay?pa=").append(Uri.encode(handle))
        append("&pn=").append(Uri.encode(userName))
        append("&cu=INR")
        val amt = inputVal.toDoubleOrNull()
        if (amt != null && amt > 0) append("&am=").append(amt)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(spec.title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StatusPill(label = spec.integrationPartner, tone = PillTone.BLUE)

                if (spec.id == "my_qr") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QrCodeMatrixCanvas(payload = upiUri)
                        Text(handle, style = MaterialTheme.typography.labelLarge, color = BrandRoyalBlue, fontWeight = FontWeight.Bold)
                        OutlinedButton(onClick = {
                            clipboard.setText(AnnotatedString(handle))
                            Toast.makeText(context, "UPI handle copied", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copy Handle Preview")
                        }
                    }
                }

                OutlinedTextField(
                    value = inputVal,
                    onValueChange = { inputVal = it },
                    label = { Text(spec.inputLabel) },
                    placeholder = { Text(spec.inputHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (spec.id == "scan_qr") {
                    Button(
                        onClick = {
                            val parsed = runCatching { Uri.parse(inputVal.trim()) }.getOrNull()
                            if (parsed != null && parsed.scheme == "upi") {
                                val pa = parsed.getQueryParameter("pa") ?: "Missing VPA"
                                val pn = parsed.getQueryParameter("pn") ?: "Unknown Payee"
                                val am = parsed.getQueryParameter("am") ?: "Open Amount"
                                parsedSummary = "Payee: $pn\nUPI ID: $pa\nAmount: ₹$am\nStatus: Validated locally (live debit disabled)"
                            } else {
                                parsedSummary = "Invalid UPI QR URI. Expected format starting with upi://pay?pa=..."
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Inspect UPI QR Payload")
                    }
                    parsedSummary?.let { summary ->
                        Surface(color = BrandIceBlue, shape = RoundedCornerShape(10.dp)) {
                            Text(summary, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                        }
                    }
                }

                Surface(
                    color = BrandIceBlue,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = BrandRoyalBlue, modifier = Modifier.size(16.dp))
                        Text(
                            spec.regulatoryRequirement,
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandRoyalBlue
                        )
                    }
                }

                Button(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Live Execution Disabled (Auth Pending)")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
