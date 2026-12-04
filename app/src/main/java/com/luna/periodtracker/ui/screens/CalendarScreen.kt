package com.luna.periodtracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luna.periodtracker.ui.theme.*
import com.luna.periodtracker.util.CyclePredictor
import com.luna.periodtracker.util.RiskLevel
import com.luna.periodtracker.viewmodel.MainViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarScreen(viewModel: MainViewModel) {
    val prediction by viewModel.prediction.collectAsState()
    val cycles by viewModel.cycles.collectAsState()
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }

    val dayInfo = remember(selectedDate, prediction, cycles) {
        CyclePredictor.getDayInfo(selectedDate, prediction, cycles)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Month header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Tháng trước")
            }
            Text(
                text = currentMonth.month.getDisplayName(TextStyle.FULL, Locale("vi")) + " " + currentMonth.year,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Tháng sau")
            }
        }

        Spacer(Modifier.height(8.dp))

        // Weekday headers
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN").forEach {
                Text(
                    text = it,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Days grid
        val firstDay = currentMonth.atDay(1)
        val daysInMonth = currentMonth.lengthOfMonth()
        val startOffset = (firstDay.dayOfWeek.value - 1) % 7 // Monday = 0
        val days = (1..daysInMonth).map { currentMonth.atDay(it) }
        val cells = List(startOffset) { null } + days

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.height(280.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(cells.size) { index ->
                val date = cells.getOrNull(index)
                if (date == null) {
                    Box(Modifier.size(40.dp))
                } else {
                    val info = CyclePredictor.getDayInfo(date, prediction, cycles)
                    val bg = when {
                        info.isPeriod -> PeriodRed.copy(alpha = 0.7f)
                        info.isOvulationPredicted -> OvulationPurple
                        info.isFertileWindow -> FertileGreen.copy(alpha = 0.6f)
                        info.riskLevel == RiskLevel.LOWER -> LowRiskBlue.copy(alpha = 0.25f)
                        else -> Color.Transparent
                    }
                    val isSelected = date == selectedDate
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) LavenderDark else bg)
                            .clickable { selectedDate = date },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = date.dayOfMonth.toString(),
                            color = if (isSelected) Color.White else Color.Black,
                            fontWeight = if (date == LocalDate.now()) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            LegendItem(PeriodRed, "Kinh nguyệt")
            LegendItem(OvulationPurple, "Rụng trứng")
            LegendItem(FertileGreen, "Khả năng cao")
            LegendItem(LowRiskBlue.copy(alpha = 0.5f), "Ước tính thấp hơn")
        }

        Spacer(Modifier.height(16.dp))

        // Selected day detail
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    selectedDate.format(DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy", Locale("vi"))),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(8.dp))
                Text(dayInfo.phaseDescription, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(dayInfo.explanation, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Độ tin cậy: ${when(dayInfo.confidence) {
                        com.luna.periodtracker.util.ConfidenceLevel.HIGH -> "Cao"
                        com.luna.periodtracker.util.ConfidenceLevel.MEDIUM -> "Trung bình"
                        com.luna.periodtracker.util.ConfidenceLevel.LOW -> "Thấp"
                        else -> "Chưa đủ dữ liệu"
                    }}",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            "⚠️ Không có ngày an toàn tuyệt đối. Phương pháp này không thay thế biện pháp tránh thai đáng tin cậy.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error
        )
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(12.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp)
    }
}
