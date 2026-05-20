package com.example.animalplatform.ui.recognition

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecognitionResultScreen(
    commonName: String,
    scientificName: String,
    confidence: Float,
    onSaveRecord: () -> Unit,
    onRetry: () -> Unit,
    onViewEncyclopedia: () -> Unit,
    userRole: String = "common",
    onReportNewSpecies: () -> Unit = {}
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("识别结果") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("识别物种：$commonName", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("学名：$scientificName", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("置信度：${String.format("%.2f%%", confidence * 100)}")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.Center) {
                Button(
                    onClick = onSaveRecord,
                    modifier = Modifier.padding(8.dp)
                ) {
                    Text("保存记录")
                }
                Button(
                    onClick = onViewEncyclopedia,
                    modifier = Modifier.padding(8.dp)
                ) {
                    Text("查看百科")
                }
            }
            
            // 专业用户专属功能：报告疑似新物种
            if (userRole == "professional") {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onReportNewSpecies,
                    modifier = Modifier.padding(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    )
                ) {
                    Text("🦋 报告疑似新物种")
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onRetry,
                modifier = Modifier.padding(8.dp)
            ) {
                Text("重新识别")
            }
        }
    }
}