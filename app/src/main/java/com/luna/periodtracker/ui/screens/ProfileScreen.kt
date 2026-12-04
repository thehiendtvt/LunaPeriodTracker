package com.luna.periodtracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.luna.periodtracker.viewmodel.MainViewModel

@Composable
fun ProfileScreen(viewModel: MainViewModel) {
    val settings by viewModel.settings.collectAsState()
    var showClearConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Cài đặt & Bảo mật", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        Text("Quyền riêng tư", fontWeight = FontWeight.SemiBold)
        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("• Không yêu cầu đăng nhập")
                Text("• Dữ liệu lưu hoàn toàn trên thiết bị")
                Text("• Không gửi dữ liệu lên máy chủ")
                Text("• Bạn có thể xóa toàn bộ dữ liệu bất cứ lúc nào")
            }
        }

        Spacer(Modifier.height(12.dp))
        Text("Thông báo", fontWeight = FontWeight.SemiBold)
        settings?.let { s ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Bật thông báo")
                Switch(
                    checked = s.notificationsEnabled,
                    onCheckedChange = { enabled ->
                        viewModel.updateSettings { it.copy(notificationsEnabled = enabled) }
                    }
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Nhắc kỳ kinh")
                Switch(
                    checked = s.remindPeriod,
                    onCheckedChange = { v ->
                        viewModel.updateSettings { it.copy(remindPeriod = v) }
                    }
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Nhắc rụng trứng")
                Switch(
                    checked = s.remindOvulation,
                    onCheckedChange = { v ->
                        viewModel.updateSettings { it.copy(remindOvulation = v) }
                    }
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("Dữ liệu", fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = { showClearConfirm = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
        ) {
            Text("Xóa toàn bộ dữ liệu")
        }

        Spacer(Modifier.height(24.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f))
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Cảnh báo y tế", fontWeight = FontWeight.Bold)
                Text(
                    "Nếu bạn bị đau bụng dữ dội, ngất, chảy máu nhiều bất thường, sốt kèm đau vùng chậu, hoặc nghi ngờ mang thai kèm triệu chứng bất thường, hãy đến cơ sở y tế ngay. Ứng dụng không thay thế bác sĩ.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "LUNA v1.0.0 • MVP\nPhát triển cho mục đích theo dõi cá nhân.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Xác nhận xóa dữ liệu") },
            text = { Text("Toàn bộ chu kỳ, triệu chứng và cài đặt sẽ bị xóa vĩnh viễn. Bạn chắc chắn?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllData()
                        showClearConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Xóa") }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Hủy") }
            }
        )
    }
}
