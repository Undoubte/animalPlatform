package com.example.animalplatform.ui.survey

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuditDetailScreen(
    recordId: Long,
    auditorId: Long,
    viewModel: AuditViewModel,
    onBack: () -> Unit
) {
    val pendingRecords by viewModel.pendingRecords.collectAsState()
    val record = pendingRecords.find { it.id == recordId }
    val auditSuccess by viewModel.auditSuccess.collectAsState()
    
    var feedback by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var isApproving by remember { mutableStateOf(true) }

    LaunchedEffect(auditSuccess) {
        if (auditSuccess) {
            viewModel.resetAuditSuccess()
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("审核详情") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        if (record == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("未找到该记录")
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text("基本信息", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                
                InfoRow("中文名", record.commonName)
                InfoRow("学名", record.scientificName)
                InfoRow("数量", record.count.toString())
                InfoRow("微生境", record.microHabitat)
                InfoRow("提交者ID", record.userId.toString())
                
                Spacer(modifier = Modifier.height(24.dp))
                Text("审核意见", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = feedback,
                    onValueChange = { feedback = it },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    placeholder = { Text("请输入审核备注...") }
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = { 
                            isApproving = false
                            showDialog = true
                        },
                        modifier = Modifier.weight(1.0f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("驳回")
                    }
                    Button(
                        onClick = { 
                            isApproving = true
                            showDialog = true
                        },
                        modifier = Modifier.weight(1.0f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                    ) {
                        Text("通过")
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (isApproving) "确认通过？" else "确认驳回？") },
            text = { Text(if (isApproving) "通过后，该记录将对所有用户公开。" else "驳回后，该记录将返回给提交者修改。") },
            confirmButton = {
                TextButton(onClick = {
                    showDialog = false
                    viewModel.submitAudit(recordId, auditorId, isApproving, feedback)
                }) {
                    Text("确认")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "$label: ",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(80.dp)
        )
        Text(
            value.ifEmpty { "无" },
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}
