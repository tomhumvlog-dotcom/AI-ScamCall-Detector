package com.example.aiscamcalldetector.ui.screens

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aiscamcalldetector.data.local.CallHistoryEntity
import com.example.aiscamcalldetector.data.local.ScamBlacklistEntity
import com.example.aiscamcalldetector.ui.MainViewModel

@Composable
fun HistoryScreen(viewModel: MainViewModel) {
    val historyList by viewModel.allHistory.collectAsState()
    val blacklist by viewModel.allBlacklist.collectAsState()

    var selectedTabIndex by remember { mutableStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedHistoryItem by remember { mutableStateOf<CallHistoryEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Lịch sử & Cảnh báo",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Quản lý dữ liệu quét cuộc gọi và Blacklist cục bộ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Tabs Switcher
            TabRow(selectedTabIndex = selectedTabIndex) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Lịch sử quét (${historyList.size})") }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Blacklist (${blacklist.size})") }
                )
            }

            // Tab Contents
            if (selectedTabIndex == 0) {
                if (historyList.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Chưa có lịch sử quét cuộc gọi", color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(historyList) { item ->
                            HistoryCard(item = item, onClick = { selectedHistoryItem = item })
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(blacklist) { entity ->
                        BlacklistCard(entity = entity)
                    }
                }
            }
        }

        // Floating Action Button to Add New Blacklist Number
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Thêm số lừa đảo")
        }

        // Add Blacklist Dialog
        if (showAddDialog) {
            AddBlacklistDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { phone, reason ->
                    viewModel.addNewScamNumber(phone, reason)
                    showAddDialog = false
                }
            )
        }

        // Detail Dialog for History Item
        selectedHistoryItem?.let { history ->
            HistoryDetailDialog(
                item = history,
                onDismiss = { selectedHistoryItem = null }
            )
        }
    }
}

@Composable
fun HistoryCard(item: CallHistoryEntity, onClick: () -> Unit) {
    val isScam = item.riskLabel == "Scam" || item.riskScore >= 0.6f
    val isSuspicious = item.riskLabel == "SUSPICIOUS" || item.riskScore in 0.3f..0.59f
    val badgeBg = when {
        isScam -> Color(0xFFFFEBEE)
        isSuspicious -> Color(0xFFFFF8E1)
        else -> Color(0xFFE8F5E9)
    }
    val badgeText = when {
        isScam -> "Lừa đảo"
        isSuspicious -> "Nghi ngờ"
        else -> "An toàn"
    }
    val badgeColor = when {
        isScam -> Color(0xFFC62828)
        isSuspicious -> Color(0xFFE65100)
        else -> Color(0xFF2E7D32)
    }

    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val formattedDate = dateFormat.format(Date(item.timestamp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (item.isTest) Icons.Default.History else Icons.Default.Phone,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.phoneNumber, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(
                    text = "${item.callerName ?: "Cuộc gọi đến"} • $formattedDate",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                if (item.detectedBehaviors.isNotBlank()) {
                    Text(
                        text = "Hành vi: ${item.detectedBehaviors}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Badge(containerColor = badgeBg, contentColor = badgeColor) {
                Text(
                    text = "$badgeText (${(item.riskScore * 100).toInt()}%)",
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun BlacklistCard(entity: ScamBlacklistEntity) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val formattedDate = dateFormat.format(Date(entity.addedDate))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Block,
                contentDescription = null,
                tint = Color(0xFFC62828)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = entity.phoneNumber, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFC62828))
                Text(text = entity.reason, fontSize = 13.sp, color = Color.DarkGray)
                Text(text = "Ngày thêm: $formattedDate", fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun AddBlacklistDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit
) {
    var phone by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Báo cáo số điện thoại lừa đảo") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Số điện thoại (+84...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Lý do cảnh báo / Kịch bản lừa đảo") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(phone, reason) },
                enabled = phone.isNotBlank()
            ) {
                Text("Thêm vào Blacklist")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

@Composable
fun HistoryDetailDialog(
    item: CallHistoryEntity,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Chi tiết quét: ${item.phoneNumber}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Điểm rủi ro: ${(item.riskScore * 100).toInt()}% (${item.riskLabel})", fontWeight = FontWeight.Bold)
                if (item.detectedBehaviors.isNotBlank()) {
                    Text(text = "Nhãn hành vi: ${item.detectedBehaviors}", fontSize = 13.sp)
                }
                if (item.evidence.isNotBlank()) {
                    Text(text = "Bằng chứng/Từ khóa: ${item.evidence}", fontSize = 13.sp)
                }
                item.content?.let { c ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Nội dung hội thoại kiểm thử:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Text(
                            text = c,
                            modifier = Modifier.padding(8.dp),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng")
            }
        }
    )
}
