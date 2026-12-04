package com.luna.periodtracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.luna.periodtracker.util.ConfidenceLevel
import com.luna.periodtracker.viewmodel.MainViewModel

@Composable
fun StatsScreen(viewModel: MainViewModel) {
    val prediction by viewModel.prediction.collectAsState()
    val cycles by viewModel.cycles.collectAsState()
    val symptoms by viewModel.symptoms.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Thống kê chu kỳ", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        StatCard("Độ dài chu kỳ trung bình", "${prediction.averageCycleLength} ngày")
        StatCard("Số ngày hành kinh trung bình", "${prediction.averagePeriodLength} ngày")
        StatCard(
            "Mức độ ổn định",
            when (prediction.confidence) {
                ConfidenceLevel.HIGH -> "Ổn định (độ lệch thấp)"
                ConfidenceLevel.MEDIUM -> "Trung bình"
                ConfidenceLevel.LOW -> "Không đều (độ lệch cao)"
                else -> "Chưa đủ dữ liệu"
            }
        )
        StatCard("Số chu kỳ đã ghi", "${cycles.size}")
        StatCard("Số triệu chứng đã ghi", "${symptoms.size}")

        if (prediction.ovulationDate != null) {
            StatCard("Ngày rụng trứng dự kiến gần nhất", prediction.ovulationDate.toString())
        }

        Spacer(Modifier.height(16.dp))
        Text("Lịch sử chu kỳ gần đây", fontWeight = FontWeight.SemiBold)
        cycles.take(6).forEach { c ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    "Bắt đầu ${c.startDate}" + (c.cycleLength?.let { " • $it ngày" } ?: ""),
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Text(
                "Báo cáo này chỉ mang tính tham khảo. Bạn có thể chia sẻ lịch sử chu kỳ và triệu chứng với bác sĩ khi cần.",
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun StatCard(title: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}
