package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.DemoWallet
import com.example.data.model.SavingCategory
import com.example.data.model.SavingEntry
import com.example.data.model.SavingFrequency
import com.example.data.model.SavingPlan
import com.example.data.model.SavingStatus
import com.example.data.model.SavingTemplate
import com.example.data.model.safeEnum
import com.example.data.repository.UiState
import com.example.ui.components.ComplianceBanner
import com.example.ui.components.PillTone
import com.example.ui.components.SavingsProjectionChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatInr
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BrandIceBlue
import com.example.ui.theme.BrandPrimaryBlue
import com.example.ui.theme.BrandRoyalBlue
import com.example.ui.theme.SuccessEmerald
import kotlin.math.pow

@Composable
fun SavingsScreen(
    savingPlansState: UiState<List<SavingPlan>>,
    savingEntriesState: UiState<List<SavingEntry>>,
    templatesState: UiState<List<SavingTemplate>>,
    wallet: DemoWallet?,
    onCreatePlan: (String, SavingFrequency, SavingCategory, Double, Double, Boolean) -> Unit,
    onLogContribution: (SavingPlan, Double, String, Boolean) -> Unit,
    onToggleStatus: (SavingPlan, SavingStatus) -> Unit,
    onDeletePlan: (String) -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var activeDepositPlan by remember { mutableStateOf<SavingPlan?>(null) }

    val plans = (savingPlansState as? UiState.Success)?.data.orEmpty()
    val entries = (savingEntriesState as? UiState.Success)?.data.orEmpty()
    val templates = (templatesState as? UiState.Success)?.data.orEmpty().filter { it.active }

    if (showCreateDialog) {
        CreateSavingPlanDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { title, freq, cat, inst, target, reminder ->
                onCreatePlan(title, freq, cat, inst, target, reminder)
                showCreateDialog = false
            }
        )
    }

    activeDepositPlan?.let { plan ->
        LogSavingDialog(
            plan = plan,
            wallet = wallet,
            onDismiss = { activeDepositPlan = null },
            onConfirm = { amt, note, useDemoWallet ->
                onLogContribution(plan, amt, note, useDemoWallet)
                activeDepositPlan = null
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("My Plans") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Calculator & Reports") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("History") })
        }

        when (selectedTab) {
            0 -> PlansTab(
                plans = plans,
                templates = templates,
                onOpenCreate = { showCreateDialog = true },
                onUseTemplate = { tpl ->
                    onCreatePlan(
                        tpl.title,
                        safeEnum(tpl.frequency, SavingFrequency.DAILY),
                        safeEnum(tpl.category, SavingCategory.GENERAL),
                        tpl.suggestedInstallment,
                        tpl.suggestedTarget,
                        true
                    )
                },
                onDeposit = { activeDepositPlan = it },
                onToggleStatus = onToggleStatus,
                onDeletePlan = onDeletePlan
            )
            1 -> CalculatorAndReportsTab(plans = plans, entries = entries)
            2 -> HistoryTab(entries = entries)
        }
    }
}

@Composable
private fun PlansTab(
    plans: List<SavingPlan>,
    templates: List<SavingTemplate>,
    onOpenCreate: () -> Unit,
    onUseTemplate: (SavingTemplate) -> Unit,
    onDeposit: (SavingPlan) -> Unit,
    onToggleStatus: (SavingPlan, SavingStatus) -> Unit,
    onDeletePlan: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ComplianceBanner(
                title = "Personal Savings Goal Ledger",
                message = "Savings goals help track daily, weekly, and monthly discipline. This tracker is separate from real bank deposits, RDs, or SEBI investment schemes.",
                isWarning = false
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(
                    title = "Your Saving Goals (${plans.size})",
                    subtitle = "Daily, Weekly, Monthly & Custom plans",
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onOpenCreate,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("create_saving_plan_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("New Plan")
                }
            }
        }

        if (templates.isNotEmpty()) {
            item {
                Text(
                    "Featured Templates (Tap to Add)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(templates, key = { it.id }) { tpl ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = BrandIceBlue),
                            modifier = Modifier.width(210.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(tpl.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${formatInr(tpl.suggestedInstallment)} / ${tpl.frequency.lowercase()} • Target ${formatInr(tpl.suggestedTarget)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                OutlinedButton(onClick = { onUseTemplate(tpl) }) {
                                    Text("Start Plan")
                                }
                            }
                        }
                    }
                }
            }
        }

        if (plans.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Savings, contentDescription = null, tint = BrandPrimaryBlue)
                        Text("No Saving Plans Yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Tap 'New Plan' to start a ₹50 daily emergency fund, ₹500 weekly travel jar, or custom monthly goal.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(plans, key = { it.id }) { plan ->
                val progress = (plan.savedAmount / plan.targetAmount.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
                val isCompleted = plan.status == SavingStatus.COMPLETED.name
                val isPaused = plan.status == SavingStatus.PAUSED.name

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(plan.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "${plan.frequency} • ${plan.category} • ${formatInr(plan.installmentAmount)} / cycle",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusPill(
                                label = plan.status,
                                tone = when {
                                    isCompleted -> PillTone.GREEN
                                    isPaused -> PillTone.AMBER
                                    else -> PillTone.BLUE
                                }
                            )
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(50)),
                            color = if (isCompleted) SuccessEmerald else BrandPrimaryBlue,
                            trackColor = BrandIceBlue
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Saved: ${formatInr(plan.savedAmount)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = BrandRoyalBlue,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Target: ${formatInr(plan.targetAmount)} (${(progress * 100).toInt()}%)",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!isCompleted) {
                                Button(
                                    onClick = { onDeposit(plan) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("+ Log Saving")
                                }
                                IconButton(onClick = {
                                    val next = if (isPaused) SavingStatus.ACTIVE else SavingStatus.PAUSED
                                    onToggleStatus(plan, next)
                                }) {
                                    Icon(
                                        imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                        contentDescription = if (isPaused) "Resume plan" else "Pause plan"
                                    )
                                }
                            }
                            IconButton(onClick = { onDeletePlan(plan.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete plan", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculatorAndReportsTab(
    plans: List<SavingPlan>,
    entries: List<SavingEntry>,
) {
    var freq by remember { mutableStateOf(SavingFrequency.DAILY) }
    var amountPerPeriod by remember { mutableFloatStateOf(100f) }
    var months by remember { mutableFloatStateOf(12f) }
    var annualYield by remember { mutableFloatStateOf(6.0f) }

    val periodsPerMonth = when (freq) {
        SavingFrequency.DAILY -> 30.0
        SavingFrequency.WEEKLY -> 4.33
        SavingFrequency.MONTHLY, SavingFrequency.CUSTOM -> 1.0
    }
    val monthlyContribution = amountPerPeriod * periodsPerMonth
    val totalMonths = months.toInt().coerceAtLeast(1)
    val principal = monthlyContribution * totalMonths
    val monthlyRate = (annualYield / 100.0) / 12.0
    val projected = if (monthlyRate <= 0.0) principal
    else monthlyContribution * ((1 + monthlyRate).pow(totalMonths) - 1) / monthlyRate

    val chartBars = listOf(
        "3M" to (monthlyContribution * 3),
        "6M" to (monthlyContribution * 6),
        "1Y" to (monthlyContribution * 12),
        "Target" to projected
    )

    val byCategory = plans.groupBy { it.category }.mapValues { (_, list) -> list.sumOf { it.savedAmount } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Interactive Savings Calculator",
                subtitle = "Plan daily, weekly, or monthly savings projections"
            )
        }
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(SavingFrequency.DAILY, SavingFrequency.WEEKLY, SavingFrequency.MONTHLY).forEach { f ->
                            FilterChip(
                                selected = freq == f,
                                onClick = { freq = f },
                                label = { Text(f.name) }
                            )
                        }
                    }

                    Text("Contribution per ${freq.name.lowercase()}: ${formatInr(amountPerPeriod.toDouble())}", fontWeight = FontWeight.SemiBold)
                    Slider(
                        value = amountPerPeriod,
                        onValueChange = { amountPerPeriod = it },
                        valueRange = 20f..5000f
                    )

                    Text("Duration: ${months.toInt()} months", fontWeight = FontWeight.SemiBold)
                    Slider(
                        value = months,
                        onValueChange = { months = it },
                        valueRange = 1f..60f
                    )

                    Text("Illustrative Annual Rate (Educational): ${String.format("%.1f", annualYield)}%", fontWeight = FontWeight.SemiBold)
                    Slider(
                        value = annualYield,
                        onValueChange = { annualYield = it },
                        valueRange = 0f..12f
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Contributions", style = MaterialTheme.typography.bodySmall)
                            Text(formatInr(principal), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Projected Illustrative Value", style = MaterialTheme.typography.bodySmall)
                            Text(formatInr(projected), style = MaterialTheme.typography.titleLarge, color = SuccessEmerald, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            SavingsProjectionChart(bars = chartBars)
        }

        item {
            SectionHeader(
                title = "Monthly Report & Category Analysis",
                subtitle = "${entries.size} total logged saving deposits"
            )
        }
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (byCategory.isEmpty()) {
                        Text("Create and log saving plans to generate your category breakdown report.")
                    } else {
                        val grandTotal = byCategory.values.sum().coerceAtLeast(1.0)
                        byCategory.forEach { (category, amount) ->
                            val ratio = (amount / grandTotal).toFloat().coerceIn(0f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(category, fontWeight = FontWeight.SemiBold)
                                    Text("${formatInr(amount)} (${(ratio * 100).toInt()}%)")
                                }
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryTab(entries: List<SavingEntry>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader(title = "Saving Contribution History", subtitle = "${entries.size} logged entries")
        }
        if (entries.isEmpty()) {
            item {
                ComplianceBanner(
                    title = "No Saving Logs Yet",
                    message = "Log your first daily, weekly, or monthly deposit from the Plans tab.",
                    isWarning = false
                )
            }
        } else {
            items(entries, key = { it.id }) { entry ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.planTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            if (entry.note.isNotBlank()) {
                                Text(entry.note, style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                formatTimestamp(entry.createdAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "+${formatInr(entry.amount)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = SuccessEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateSavingPlanDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, SavingFrequency, SavingCategory, Double, Double, Boolean) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var freq by remember { mutableStateOf(SavingFrequency.DAILY) }
    var category by remember { mutableStateOf(SavingCategory.EMERGENCY) }
    var installmentStr by remember { mutableStateOf("100") }
    var targetStr by remember { mutableStateOf("3000") }
    var autoReminder by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Saving Plan", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Goal Name") },
                    placeholder = { Text("e.g. Emergency Cushion") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Frequency", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SavingFrequency.entries) { item ->
                        FilterChip(selected = freq == item, onClick = { freq = item }, label = { Text(item.name) })
                    }
                }
                Text("Category", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SavingCategory.entries) { item ->
                        FilterChip(selected = category == item, onClick = { category = item }, label = { Text(item.name) })
                    }
                }
                OutlinedTextField(
                    value = installmentStr,
                    onValueChange = { installmentStr = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Installment Amount (INR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = targetStr,
                    onValueChange = { targetStr = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Target Goal Amount (INR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = autoReminder, onCheckedChange = { autoReminder = it })
                    Text("Enable goal completion alert", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val inst = installmentStr.toDoubleOrNull() ?: 0.0
                    val target = targetStr.toDoubleOrNull() ?: 0.0
                    onConfirm(title, freq, category, inst, target, autoReminder)
                }
            ) { Text("Create Plan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun LogSavingDialog(
    plan: SavingPlan,
    wallet: DemoWallet?,
    onDismiss: () -> Unit,
    onConfirm: (Double, String, Boolean) -> Unit,
) {
    var amountStr by remember { mutableStateOf(plan.installmentAmount.toInt().toString()) }
    var note by remember { mutableStateOf("Scheduled saving log") }
    var useDemoWallet by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Saving: ${plan.title}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Amount (INR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = useDemoWallet, onCheckedChange = { useDemoWallet = it })
                    Text(
                        "Deduct from Demo Sandbox Wallet (${formatInr(wallet?.demoBalance ?: 0.0)})",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onConfirm(amountStr.toDoubleOrNull() ?: 0.0, note, useDemoWallet)
            }) { Text("Save Entry") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
