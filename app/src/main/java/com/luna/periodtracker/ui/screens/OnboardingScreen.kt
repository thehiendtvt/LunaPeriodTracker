package com.luna.periodtracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    onComplete: (avgCycle: Int, avgPeriod: Int, lastStart: String) -> Unit
) {
    var step by remember { mutableStateOf(0) }
    var avgCycle by remember { mutableStateOf(28) }
    var avgPeriod by remember { mutableStateOf(5) }
    var lastStart by remember { mutableStateOf(LocalDate.now().minusDays(5)) }
    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Chào mừng đến với LUNA",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Theo dõi chu kỳ thông minh & riêng tư",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(32.dp))

            when (step) {
                0 -> {
                    Text("Bước 1/3: Độ dài chu kỳ trung bình của bạn?", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(16.dp))
                    Text("$avgCycle ngày", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Slider(
                        value = avgCycle.toFloat(),
                        onValueChange = { avgCycle = it.toInt() },
                        valueRange = 21f..45f,
                        steps = 23
                    )
                    Text("Thường từ 21–35 ngày. Bạn có thể chỉnh sau.", style = MaterialTheme.typography.bodySmall)
                }
                1 -> {
                    Text("Bước 2/3: Số ngày hành kinh trung bình?", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(16.dp))
                    Text("$avgPeriod ngày", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Slider(
                        value = avgPeriod.toFloat(),
                        onValueChange = { avgPeriod = it.toInt() },
                        valueRange = 2f..10f,
                        steps = 7
                    )
                }
                2 -> {
                    Text("Bước 3/3: Ngày bắt đầu kỳ kinh gần nhất?", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(16.dp))
                    Text(lastStart.format(dateFormatter), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { lastStart = lastStart.minusDays(1) }) {
                            Text("-1 ngày")
                        }
                        OutlinedButton(onClick = { lastStart = lastStart.plusDays(1) }) {
                            Text("+1 ngày")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = { lastStart = LocalDate.now() }) {
                        Text("Hôm nay")
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    if (step < 2) step++ else onComplete(avgCycle, avgPeriod, lastStart.toString())
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(if (step < 2) "Tiếp tục" else "Bắt đầu sử dụng")
            }

            if (step > 0) {
                TextButton(onClick = { step-- }) {
                    Text("Quay lại")
                }
            }

            Spacer(Modifier.height(24.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Text(
                    text = "Dữ liệu của bạn được lưu hoàn toàn trên thiết bị. Không cần đăng nhập, không gửi lên máy chủ.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
