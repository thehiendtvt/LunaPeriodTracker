package com.luna.periodtracker.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luna.periodtracker.ui.theme.*
import com.luna.periodtracker.util.ConfidenceLevel
import com.luna.periodtracker.util.CyclePhase
import com.luna.periodtracker.viewmodel.MainViewModel
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateToJournal: () -> Unit
) {
    val prediction by viewModel.prediction.collectAsState()
    val cycles by viewModel.cycles.collectAsState()
    val dateFmt = DateTimeFormatter.ofPattern("dd/MM")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Xin chào 👋",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "LUNA theo dõi chu kỳ của bạn",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        // Cycle progress circle
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(180.dp)) {
                    val progress = if (prediction.currentCycleDay != null && prediction.averageCycleLength > 0) {
                        (prediction.currentCycleDay!!.toFloat() / prediction.averageCycleLength).coerceIn(0f, 1f)
                    } else 0f
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 16.dp.toPx()
                        drawArc(
                            color = Lavender.copy(alpha = 0.2f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(stroke, cap = StrokeCap.Round),
                            size = Size(size.width - stroke, size.height - stroke),
                            topLeft = Offset(stroke / 2, stroke / 2)
                        )
                        drawArc(
                            color = LavenderDark,
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(stroke, cap = StrokeCap.Round),
                            size = Size(size.width - stroke, size.height - stroke),
                            topLeft = Offset(stroke / 2, stroke / 2)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = prediction.currentCycleDay?.toString() ?: "–",
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Bold,
                            color = LavenderDark
                        )
                        Text("ngày chu kỳ", style = MaterialTheme.typography.bodySmall)
                    }
                }

                Spacer(Modifier.height(12.dp))

                val phaseText = when (prediction.phase) {
                    CyclePhase.MENSTRUATION -> "Đang hành kinh"
                    CyclePhase.FOLLICULAR -> "Giai đoạn nang noãn"
                    CyclePhase.OVULATION -> "Gần/đang rụng trứng"
                    CyclePhase.LUTEAL -> "Giai đoạn hoàng thể"
                    else -> "Chưa xác định"
                }
                Text(phaseText, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    InfoChip(
                        label = "Kỳ kinh tới",
                        value = prediction.daysUntilNextPeriod?.let { if (it >= 0) "$it ngày" else "Đã qua" } ?: "–"
                    )
                    InfoChip(
                        label = "Rụng trứng",
                        value = prediction.ovulationDate?.format(dateFmt) ?: "–"
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Fertile window
        if (prediction.fertileStart != null && prediction.fertileEnd != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = FertileGreen.copy(alpha = 0.15f))
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Khoảng thời gian khả năng thụ thai cao hơn", fontWeight = FontWeight.SemiBold)
                    Text(
                        "${prediction.fertileStart!!.format(dateFmt)} – ${prediction.fertileEnd!!.format(dateFmt)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF2E7D32)
                    )
                    Text(
                        "Dự đoán dựa trên lịch sử chu kỳ. Không phải biện pháp tránh thai đáng tin cậy.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Confidence
        val confColor = when (prediction.confidence) {
            ConfidenceLevel.HIGH -> FertileGreen
            ConfidenceLevel.MEDIUM -> Color(0xFFFFB74D)
            else -> PeriodRed
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = confColor, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(prediction.message, style = MaterialTheme.typography.bodySmall, color = confColor)
        }

        Spacer(Modifier.height(20.dp))

        // Quick actions
        Text("Ghi nhận nhanh", fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onNavigateToJournal,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.EditNote, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Nhật ký")
            }
            OutlinedButton(
                onClick = onNavigateToJournal,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Triệu chứng")
            }
        }

        Spacer(Modifier.height(20.dp))

        // Disclaimer
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "⚠️ Không có ngày nào là an toàn tuyệt đối. Phương pháp tính ngày không nên dùng đơn độc để tránh thai. Luôn cân nhắc dùng bao cao su hoặc biện pháp đáng tin cậy khác.",
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun InfoChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}
