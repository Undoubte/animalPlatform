package com.example.animalplatform.ui.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("设置") }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            Column(modifier = Modifier.padding(8.dp)) {
                ListItem(
                    headlineContent = { Text("隐私设置") },
                    leadingContent = { Text("🔒") },
                    modifier = Modifier.clickable { }
                )
                ListItem(
                    headlineContent = { Text("数据管理") },
                    leadingContent = { Text("📊") },
                    modifier = Modifier.clickable { }
                )
                ListItem(
                    headlineContent = { Text("关于我们") },
                    leadingContent = { Text("ℹ️") },
                    modifier = Modifier.clickable { }
                )
            }
            Divider()
            Column(modifier = Modifier.padding(8.dp)) {
                ListItem(
                    headlineContent = { Text("版本信息") },
                    supportingContent = { Text("v1.0.0") },
                    leadingContent = { Text("📱") }
                )
            }
        }
    }
}