package com.luna.periodtracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.luna.periodtracker.data.db.CycleEntity
import com.luna.periodtracker.data.db.SymptomEntity
import com.luna.periodtracker.viewmodel.MainViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(viewModel: MainViewModel) {
    val cycles by viewModel.cycles.collectAsState()
    val symptoms by viewModel.symptoms.collectAsState()
    var showAddPeriod by remember { mutableStateOf(false) }
    var showAddSymptom by remember { mutableStateOf(false) }
    var tab by remember { mutableStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Kỳ kinh") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Triệu chứng") })
        }

        when (tab) {
            0 -> {
                Column(Modifier.fillMaxSize().padding(16.dp)) {
                    Button(
                        onClick = { showAddPeriod = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Ghi nhận kỳ kinh mới")
                    }
                    Spacer(Modifier.height(12.dp))
                    LazyColumn {
                        items(cycles) { cycle ->
                            CycleItem(cycle, onDelete = { viewModel.deleteCycle(cycle) })
                        }
                    }
                }
            }
            1 -> {
                Column(Modifier.fillMaxSize().padding(16.dp)) {
                    Button(
                        onClick = { showAddSymptom = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Thêm triệu chứng")
                    }
                    Spacer(Modifier.height(12.dp))
                    LazyColumn {
                        items(symptoms) { s ->
                            SymptomItem(s, onDelete = { viewModel.deleteSymptom(s) })
                        }
                    }
                }
            }
        }
    }

    if (showAddPeriod) {
        AddPeriodDialog(
            onDismiss = { showAddPeriod = false },
            onSave = { start, end, flow ->
                viewModel.addCycle(start, end, flow)
                showAddPeriod = false
            }
        )
    }
    if (showAddSymptom) {
        AddSymptomDialog(
            onDismiss = { showAddSymptom = false },
            onSave = { date, type, severity, desc ->
                viewModel.addSymptom(date, type, severity, desc)
                showAddSymptom = false
            }
        )
    }
}

@Composable
private fun CycleItem(cycle: CycleEntity, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Bắt đầu: ${cycle.startDate}", fontWeight = FontWeight.SemiBold)
                if (cycle.endDate != null) Text("Kết thúc: ${cycle.endDate}")
                Text("Lượng: ${when(cycle.flowLevel) {
                    "light" -> "Ít"
                    "heavy" -> "Nhiều"
                    else -> "Trung bình"
                }}")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Xóa", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun SymptomItem(s: SymptomEntity, onDelete: () -> Unit) {
    val typeName = symptomTypeName(s.type)
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("$typeName • ${s.date}", fontWeight = FontWeight.SemiBold)
                Text("Mức độ: ${when(s.severity) {
                    "mild" -> "Nhẹ"
                    "severe" -> "Nặng"
                    else -> "Trung bình"
                }}")
                if (s.description.isNotBlank()) Text(s.description, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Xóa", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

private fun symptomTypeName(type: String): String = when (type) {
    "pain_abdomen" -> "Đau bụng dưới"
    "backache" -> "Đau lưng"
    "breast_pain" -> "Đau ngực"
    "headache" -> "Đau đầu"
    "dizziness" -> "Chóng mặt"
    "nausea" -> "Buồn nôn"
    "fatigue" -> "Mệt mỏi"
    "discharge" -> "Khí hư bất thường"
    "itch" -> "Ngứa / khó chịu"
    "spotting" -> "Ra máu ngoài kỳ"
    "heavy_bleeding" -> "Chảy máu nhiều"
    else -> "Khác"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddPeriodDialog(
    onDismiss: () -> Unit,
    onSave: (start: String, end: String?, flow: String) -> Unit
) {
    var start by remember { mutableStateOf(LocalDate.now().toString()) }
    var end by remember { mutableStateOf("") }
    var flow by remember { mutableStateOf("medium") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ghi nhận kỳ kinh") },
        text = {
            Column {
                OutlinedTextField(
                    value = start,
                    onValueChange = { start = it },
                    label = { Text("Ngày bắt đầu (yyyy-MM-dd)") },
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = end,
                    onValueChange = { end = it },
                    label = { Text("Ngày kết thúc (để trống nếu chưa hết)") },
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                Text("Lượng kinh:")
                listOf("light" to "Ít", "medium" to "Trung bình", "heavy" to "Nhiều").forEach { (v, l) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = flow == v, onClick = { flow = v })
                        Text(l)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(start, end.ifBlank { null }, flow)
            }) { Text("Lưu") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSymptomDialog(
    onDismiss: () -> Unit,
    onSave: (date: String, type: String, severity: String, desc: String) -> Unit
) {
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var type by remember { mutableStateOf("pain_abdomen") }
    var severity by remember { mutableStateOf("mild") }
    var desc by remember { mutableStateOf("") }

    val types = listOf(
        "pain_abdomen" to "Đau bụng dưới",
        "backache" to "Đau lưng",
        "breast_pain" to "Đau ngực",
        "headache" to "Đau đầu",
        "dizziness" to "Chóng mặt",
        "nausea" to "Buồn nôn",
        "fatigue" to "Mệt mỏi",
        "discharge" to "Khí hư bất thường",
        "itch" to "Ngứa / khó chịu",
        "spotting" to "Ra máu ngoài kỳ",
        "heavy_bleeding" to "Chảy máu nhiều",
        "other" to "Khác"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm triệu chứng") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Ngày (yyyy-MM-dd)") },
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                Text("Loại triệu chứng:")
                types.forEach { (v, l) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = type == v, onClick = { type = v })
                        Text(l, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Mức độ:")
                listOf("mild" to "Nhẹ", "moderate" to "Trung bình", "severe" to "Nặng").forEach { (v, l) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = severity == v, onClick = { severity = v })
                        Text(l)
                    }
                }
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Mô tả thêm") }
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(date, type, severity, desc) }) { Text("Lưu") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}
