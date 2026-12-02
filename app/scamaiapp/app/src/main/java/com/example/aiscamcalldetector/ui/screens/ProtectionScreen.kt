package com.example.aiscamcalldetector.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PhoneCallback
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aiscamcalldetector.ui.MainViewModel

@Composable
fun ProtectionScreen(
    viewModel: MainViewModel,
    onRequestScreeningRole: () -> Unit,
    onRequestAudioPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit
) {
    val totalScanned by viewModel.totalScannedCalls.collectAsState()
    val totalScam by viewModel.totalScamDetected.collectAsState()
    val isRoleGranted by viewModel.isScreeningRoleGranted.collectAsState()
    val isAudioGranted by viewModel.isAudioPermissionGranted.collectAsState()

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "AI ScamCall Detector",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Bảo vệ cuộc gọi Tiếng Việt Offline",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Status Banner Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isRoleGranted) Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isRoleGranted) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (isRoleGranted) Color(0xFF2E7D32) else Color(0xFFE65100),
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = if (isRoleGranted) "Hệ thống đang bảo vệ" else "Chưa kích hoạt Sàng lọc",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = if (isRoleGranted) Color(0xFF1B5E20) else Color(0xFFE65100)
                    )
                    Text(
                        text = if (isRoleGranted) "Cuộc gọi đến sẽ được tra cứu blacklist cục bộ tự động" else "Cần cấp quyền Role Call Screening để tự động phát hiện cuộc gọi lừa đảo",
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }

        // Statistics Summary Section
        Text(
            text = "Thống kê hoạt động",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "$totalScanned",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(text = "Đã quét", fontSize = 13.sp)
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "$totalScam",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFC62828)
                    )
                    Text(text = "Cảnh báo Lừa đảo", fontSize = 13.sp, color = Color(0xFFC62828))
                }
            }
        }

        // Permission Setup Section
        Text(
            text = "Thiết lập Quyền hệ thống",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Call Screening Role
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.PhoneCallback,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Sàng lọc cuộc gọi (CallScreening)", fontWeight = FontWeight.SemiBold)
                        Text(text = "Tra cứu số gọi đến tức thì < 5s", fontSize = 12.sp, color = Color.Gray)
                    }
                    if (isRoleGranted) {
                        Text(text = "Đã bật", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                    } else {
                        Button(
                            onClick = onRequestScreeningRole,
                            contentPadding = ButtonDefaults.ContentPadding
                        ) {
                            Text(text = "Kích hoạt", fontSize = 12.sp)
                        }
                    }
                }

                // Audio Record Permission
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Microphone (Dùng kiểm thử)", fontWeight = FontWeight.SemiBold)
                        Text(text = "Chuyển giọng nói tiếng Việt thành văn bản", fontSize = 12.sp, color = Color.Gray)
                    }
                    if (isAudioGranted) {
                        Text(text = "Đã cấp", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                    } else {
                        OutlinedButton(onClick = onRequestAudioPermission) {
                            Text(text = "Cấp quyền", fontSize = 12.sp)
                        }
                    }
                }

                // Notification Permission
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Thông báo cảnh báo", fontWeight = FontWeight.SemiBold)
                        Text(text = "Bắn High-Priority Notification khi có số nguy hiểm", fontSize = 12.sp, color = Color.Gray)
                    }
                    OutlinedButton(onClick = onRequestNotificationPermission) {
                        Text(text = "Bật TB", fontSize = 12.sp)
                    }
                }
            }
        }

        // Android Policy Compliance Info Box
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "🔒 Tuân thủ Chính sách Android 11+",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Ứng dụng tuyệt đối KHÔNG sử dụng hack/bypass thu âm cuộc gọi 2 chiều và KHÔNG lạm dụng AccessibilityService. Hệ thống sử dụng CallScreeningService chính chủ của Android để sàng lọc số điện thoại và thuật toán suy luận Offline an toàn.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
