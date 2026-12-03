package com.example.aiscamcalldetector.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.aiscamcalldetector.domain.ml.RiskLabel
import com.example.aiscamcalldetector.ui.MainViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TestingScreen(
    viewModel: MainViewModel,
    onStartSpeechRecognition: () -> Unit
) {
    val inputText by viewModel.testInputText.collectAsState()
    val isListening by viewModel.isListening.collectAsState()
    val result by viewModel.analysisResult.collectAsState()

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.tertiaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Psychology,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Kiểm thử AI Hội thoại",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Mô phỏng & phân tích rủi ro kịch bản hội thoại tiếng Việt",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Preset Script Selectors
        Text(
            text = "Điền kịch bản mẫu",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ElevatedButton(
                onClick = { viewModel.fillSampleScript(1) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "1. Giả danh công an đe dọa (Scam)", fontSize = 13.sp)
            }
            ElevatedButton(
                onClick = { viewModel.fillSampleScript(2) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "2. Xin OTP Ngân hàng (Scam)", fontSize = 13.sp)
            }
            ElevatedButton(
                onClick = { viewModel.fillSampleScript(3) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "3. Shipper giao hàng (Bình thường - Hard Negative)", fontSize = 13.sp)
            }
        }

        // Conversation Input Text Area
        OutlinedTextField(
            value = inputText,
            onValueChange = { viewModel.setTestInputText(it) },
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            label = { Text("Nội dung cuộc gọi thử nghiệm (Tiếng Việt)") },
            placeholder = { Text("Nhập hoặc nói kịch bản cuộc gọi tại đây...") },
            trailingIcon = {
                if (inputText.isNotEmpty()) {
                    IconButton(onClick = { viewModel.setTestInputText("") }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Xóa")
                    }
                }
            },
            shape = RoundedCornerShape(12.dp)
        )

        // Action Buttons Row: Mic & Analyze
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onStartSpeechRecognition,
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(if (isListening) Color(0xFFFFCDD2) else MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                    contentDescription = "Thu âm",
                    tint = if (isListening) Color.Red else MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Button(
                onClick = { viewModel.analyzeTestInput() },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(imageVector = Icons.Default.Analytics, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Phân tích Rủi ro AI", fontWeight = FontWeight.Bold)
            }
        }

        // Analysis Result Card
        AnimatedVisibility(
            visible = result != null,
            enter = fadeIn() + slideInVertically()
        ) {
            result?.let { res ->
                val cardBgColor = when (res.riskLabel) {
                    RiskLabel.SCAM -> Color(0xFFFFEBEE)
                    RiskLabel.SUSPICIOUS -> Color(0xFFFFF8E1)
                    RiskLabel.NON_SCAM -> Color(0xFFE8F5E9)
                }
                val labelColor = when (res.riskLabel) {
                    RiskLabel.SCAM -> Color(0xFFC62828)
                    RiskLabel.SUSPICIOUS -> Color(0xFFF57F17)
                    RiskLabel.NON_SCAM -> Color(0xFF2E7D32)
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBgColor)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Header Result Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = labelColor
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = res.riskLabel.displayName.uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = labelColor
                                )
                            }
                            Text(
                                text = "${(res.riskScore * 100).toInt()}% Rủi ro",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = labelColor
                            )
                        }

                        // Missing Audio Note if present
                        res.note?.let { noteText ->
                            Text(
                                text = "⚠️ $noteText",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.DarkGray
                            )
                        }

                        // Detected Behaviors Chips
                        if (res.detectedBehaviors.isNotEmpty()) {
                            Text(
                                text = "Hành vi lừa đảo nhận diện (${res.detectedBehaviors.size}):",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                res.detectedBehaviors.forEach { behavior ->
                                    AssistChip(
                                        onClick = { },
                                        label = { Text(text = behavior.labelName, fontSize = 12.sp) },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = labelColor.copy(alpha = 0.15f),
                                            labelColor = labelColor
                                        )
                                    )
                                }
                            }
                        }

                        // Evidence Phrases Chips
                        if (res.evidence.isNotEmpty()) {
                            Text(
                                text = "Từ khóa / Bằng chứng trích xuất:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                res.evidence.forEach { ev ->
                                    AssistChip(
                                        onClick = { },
                                        label = { Text(text = "\"$ev\"", fontSize = 12.sp) },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = Color.White,
                                            labelColor = Color.Black
                                        )
                                    )
                                }
                            }
                        }

                        // Risk Fusion Score Breakdown
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(text = "Phân rã điểm Risk Fusion:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "Metadata (w1=30%): ${(res.metadataScore * 100).toInt()}%", fontSize = 11.sp)
                                    Text(text = "Nội dung (w2=45%): ${(res.contentScore * 100).toInt()}%", fontSize = 11.sp)
                                    Text(text = "Hành vi (w3=25%): ${(res.behaviorScore * 100).toInt()}%", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
