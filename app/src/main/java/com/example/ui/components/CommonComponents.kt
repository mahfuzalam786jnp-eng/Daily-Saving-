package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.DemoLedgerTx
import com.example.data.model.TxDirection
import com.example.ui.theme.BrandAzure
import com.example.ui.theme.BrandIceBlue
import com.example.ui.theme.BrandPrimaryBlue
import com.example.ui.theme.BrandRoyalBlue
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorSoft
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningSoft
import com.google.firebase.Timestamp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.abs

fun formatInr(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    formatter.maximumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
    return formatter.format(amount)
}

fun formatTimestamp(ts: Timestamp?): String {
    val date = (ts ?: Timestamp.now()).toDate()
    val fmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale("en", "IN"))
    return fmt.format(date)
}

@Composable
fun DailySavingLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    inverted: Boolean = false,
) {
    val bgBrush = if (inverted) {
        Brush.linearGradient(listOf(Color.White, BrandIceBlue))
    } else {
        Brush.linearGradient(listOf(BrandRoyalBlue, BrandAzure))
    }
    val fgColor = if (inverted) BrandRoyalBlue else Color.White

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(bgBrush),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.62f)) {
            val w = this.size.width
            val h = this.size.height
            // Geometric Shield
            val shield = Path().apply {
                moveTo(w * 0.5f, h * 0.06f)
                lineTo(w * 0.90f, h * 0.22f)
                lineTo(w * 0.86f, h * 0.60f)
                quadraticTo(w * 0.82f, h * 0.84f, w * 0.50f, h * 0.96f)
                quadraticTo(w * 0.18f, h * 0.84f, w * 0.14f, h * 0.60f)
                lineTo(w * 0.10f, h * 0.22f)
                close()
            }
            drawPath(shield, color = fgColor, style = Stroke(width = w * 0.10f))
            // Upward savings arc + coin dot
            drawLine(
                color = fgColor,
                start = Offset(w * 0.30f, h * 0.60f),
                end = Offset(w * 0.50f, h * 0.40f),
                strokeWidth = w * 0.10f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = fgColor,
                start = Offset(w * 0.50f, h * 0.40f),
                end = Offset(w * 0.72f, h * 0.26f),
                strokeWidth = w * 0.10f,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = fgColor,
                radius = w * 0.10f,
                center = Offset(w * 0.72f, h * 0.26f)
            )
        }
    }
}

@Composable
fun ComplianceBanner(
    title: String,
    message: String,
    isWarning: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val bg = if (isWarning) WarningSoft else BrandIceBlue
    val border = if (isWarning) WarningAmber.copy(alpha = 0.35f) else BrandPrimaryBlue.copy(alpha = 0.25f)
    val accent = if (isWarning) WarningAmber else BrandPrimaryBlue
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, border, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (isWarning) Icons.Default.Warning else Icons.Default.Shield,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    tone: PillTone = PillTone.BLUE,
    modifier: Modifier = Modifier,
) {
    val (bg, fg) = when (tone) {
        PillTone.BLUE -> BrandIceBlue to BrandRoyalBlue
        PillTone.GREEN -> SuccessSoft to SuccessEmerald
        PillTone.AMBER -> WarningSoft to WarningAmber
        PillTone.RED -> ErrorSoft to ErrorCrimson
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

enum class PillTone { BLUE, GREEN, AMBER, RED }

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun QrCodeMatrixCanvas(
    payload: String,
    modifier: Modifier = Modifier,
) {
    val gridSize = 21
    val hashSeed = payload.hashCode()
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(2.dp, BrandIceBlue, RoundedCornerShape(18.dp))
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(168.dp)) {
            val cell = size.width / gridSize
            fun drawFinder(topLeftCol: Int, topLeftRow: Int) {
                for (r in 0 until 7) {
                    for (c in 0 until 7) {
                        val isBorder = r == 0 || r == 6 || c == 0 || c == 6
                        val isCenter = r in 2..4 && c in 2..4
                        if (isBorder || isCenter) {
                            drawRect(
                                color = BrandRoyalBlue,
                                topLeft = Offset((topLeftCol + c) * cell, (topLeftRow + r) * cell),
                                size = Size(cell * 0.96f, cell * 0.96f)
                            )
                        }
                    }
                }
            }
            drawFinder(0, 0)
            drawFinder(gridSize - 7, 0)
            drawFinder(0, gridSize - 7)

            for (r in 0 until gridSize) {
                for (c in 0 until gridSize) {
                    val inFinder = (r < 8 && c < 8) || (r < 8 && c >= gridSize - 8) || (r >= gridSize - 8 && c < 8)
                    if (!inFinder) {
                        val bit = abs((hashSeed * 31 + r * 17 + c * 13 + (payload.getOrNull((r + c) % payload.length.coerceAtLeast(1))?.code ?: 7))) % 3 == 0
                        if (bit) {
                            drawRoundRect(
                                color = Color(0xFF0F172A),
                                topLeft = Offset(c * cell, r * cell),
                                size = Size(cell * 0.88f, cell * 0.88f),
                                cornerRadius = CornerRadius(cell * 0.18f, cell * 0.18f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SavingsProjectionChart(
    bars: List<Pair<String, Double>>,
    modifier: Modifier = Modifier,
) {
    val maxVal = (bars.maxOfOrNull { it.second } ?: 1.0).coerceAtLeast(1.0)
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                val count = bars.size.coerceAtLeast(1)
                val slotWidth = size.width / count
                val barWidth = (slotWidth * 0.52f).coerceAtMost(42.dp.toPx())
                bars.forEachIndexed { idx, (_, value) ->
                    val ratio = (value / maxVal).toFloat().coerceIn(0.05f, 1f)
                    val barHeight = size.height * 0.88f * ratio
                    val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                    val y = size.height - barHeight
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(BrandAzure, BrandRoyalBlue)),
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                bars.forEach { (label, value) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = formatInr(value),
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandPrimaryBlue,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReceiptDialog(
    tx: DemoLedgerTx,
    onDismiss: () -> Unit,
) {
    val isCredit = tx.direction == TxDirection.CREDIT.name
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isCredit) SuccessSoft else BrandIceBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Receipt",
                    tint = if (isCredit) SuccessEmerald else BrandPrimaryBlue
                )
            }
        },
        title = {
            Text("Demo Transaction Receipt", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${if (isCredit) "+" else "-"}${formatInr(tx.amount)}",
                    style = MaterialTheme.typography.displayMedium,
                    color = if (isCredit) SuccessEmerald else BrandRoyalBlue,
                    fontWeight = FontWeight.Bold
                )
                StatusPill(
                    label = "${tx.mode.replace("_", " ")} • ${tx.status.replace("_", " ")}",
                    tone = PillTone.AMBER
                )
                HorizontalDivider()
                ReceiptRow("Title", tx.title)
                ReceiptRow("Reference", tx.referenceCode)
                ReceiptRow("Counterparty", tx.counterparty)
                ReceiptRow("Category", tx.category.replace("_", " "))
                ReceiptRow("Timestamp", formatTimestamp(tx.createdAt))
                Surface(
                    color = BrandIceBlue,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = BrandRoyalBlue, modifier = Modifier.size(16.dp))
                        Text(
                            "Sandbox ledger receipt only. Not a regulated NPCI/RBI settlement instrument.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandRoyalBlue
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
}
