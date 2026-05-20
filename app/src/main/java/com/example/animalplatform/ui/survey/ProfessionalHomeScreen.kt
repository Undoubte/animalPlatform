/*
 * Copyright (C) 2024 AnimalPlatform
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
/**
 * 专业用户首页，提供快速录入、调查管理和记录同步功能。
 *
 * 设计参考：iNaturalist、eBird、Merlin
 * 核心功能：无网快速记录、调查项目管理、草稿箱、一键同步
 */
package com.example.animalplatform.ui.survey

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.animalplatform.ui.theme.BackgroundLight
import com.example.animalplatform.ui.theme.Primary

/**
 * 记录状态枚举
 */
enum class RecordStatus {
    SYNCED, OFFLINE, DRAFT, NEEDS_ID, INCOMPLETE
}

/**
 * 记录数据类
 */
data class RecordItem(
    val id: String,
    val name: String,
    val timeAgo: String,
    val status: RecordStatus,
    val isDraft: Boolean = false
)

/**
 * 调查项目数据类
 */
data class SurveyProject(
    val id: String,
    val name: String,
    val recordCount: Int,
    val draftCount: Int
)

/**
 * 专业用户首页组件
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfessionalHomeScreen(
    onQuickRecord: () -> Unit,
    onCreateSurvey: () -> Unit,
    onViewRecord: (String) -> Unit,
    onViewSurvey: (String) -> Unit,
    onSyncAll: () -> Unit
) {
    val currentProject = remember { mutableStateOf(SurveyProject("1", "云南高黎贡山样线1", 12, 2)) }
    val recentRecords = remember {
        listOf(
            RecordItem("1", "凤头蜂鹰", "10分钟前", RecordStatus.SYNCED),
            RecordItem("2", "大紫胸鹦鹉", "1小时前", RecordStatus.OFFLINE),
            RecordItem("3", "云豹", "昨天", RecordStatus.DRAFT, isDraft = true),
            RecordItem("4", "未知鸟类", "2天前", RecordStatus.NEEDS_ID, isDraft = true)
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("万灵专业版", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundLight
                ),
                actions = {
                    IconButton(onClick = { /* 打开设置菜单 */ }) {
                        Icon(Icons.Default.Menu, contentDescription = "菜单")
                    }
                }
            )
        },
        containerColor = BackgroundLight,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onQuickRecord,
                containerColor = Primary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = "快速记录")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 状态指示器区域
            item {
                StatusIndicatorRow(gpsAccuracy = "良好", batteryLevel = "85%")
            }

            // 当前调查项目
            item {
                CurrentSurveyCard(
                    project = currentProject.value,
                    onChangeProject = { /* 切换项目 */ },
                    onViewSurvey = { onViewSurvey(currentProject.value.id) }
                )
            }

            // 快速操作卡片
            item {
                QuickActionCard(
                    onQuickRecord = onQuickRecord,
                    onCreateSurvey = onCreateSurvey
                )
            }

            // 草稿箱
            item {
                DraftBoxCard(
                    draftCount = recentRecords.count { it.isDraft },
                    onViewDrafts = { /* 打开草稿箱 */ }
                )
            }

            // 近期记录
            item {
                RecentRecordsSection(
                    records = recentRecords,
                    onViewRecord = onViewRecord,
                    onSyncAll = onSyncAll
                )
            }
        }
    }
}

/**
 * GPS精度和电量状态行
 */
@Composable
fun StatusIndicatorRow(gpsAccuracy: String, batteryLevel: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            color = Primary.copy(alpha = 0.1f),
            shape = CircleShape
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.MyLocation,
                    contentDescription = "GPS",
                    tint = Primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("GPS: $gpsAccuracy", color = Primary, fontSize = 12.sp)
            }
        }

        Surface(
            color = Primary.copy(alpha = 0.1f),
            shape = CircleShape
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.BatteryChargingFull,
                    contentDescription = "电量",
                    tint = Primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("电量: $batteryLevel", color = Primary, fontSize = 12.sp)
            }
        }
    }
}

/**
 * 当前调查项目卡片
 */
@Composable
fun CurrentSurveyCard(
    project: SurveyProject,
    onChangeProject: () -> Unit,
    onViewSurvey: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Primary.copy(alpha = 0.08f)
        ),
        border = BorderStroke(1.dp, Primary.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "当前调查",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onChangeProject) {
                    Text("切换", color = Primary)
                }
            }

            Text(
                project.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${project.recordCount} 条记录", style = MaterialTheme.typography.bodySmall)
                Text("${project.draftCount} 草稿", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

/**
 * 快速操作卡片
 */
@Composable
fun QuickActionCard(
    onQuickRecord: () -> Unit,
    onCreateSurvey: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        QuickActionButton(
            icon = Icons.Default.CameraAlt,
            label = "快速记录",
            onClick = onQuickRecord,
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            icon = Icons.Default.ListAlt,
            label = "新建调查",
            onClick = onCreateSurvey,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * 快速操作按钮
 */
@Composable
fun QuickActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = Primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(label, style = MaterialTheme.typography.titleSmall)
        }
    }
}

/**
 * 草稿箱卡片
 */
@Composable
fun DraftBoxCard(draftCount: Int, onViewDrafts: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onViewDrafts),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.1f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Drafts,
                contentDescription = "草稿箱",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "草稿箱",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    "$draftCount 条待处理记录",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = "查看",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 近期记录区域
 */
@Composable
fun RecentRecordsSection(
    records: List<RecordItem>,
    onViewRecord: (String) -> Unit,
    onSyncAll: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "近期记录",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onSyncAll) {
                Text("一键同步", color = Primary)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            records.forEach { record ->
                RecordListItem(
                    record = record,
                    onClick = { onViewRecord(record.id) }
                )
            }
        }
    }
}

/**
 * 记录列表项
 */
@Composable
fun RecordListItem(record: RecordItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (record.isDraft) MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                    else Primary.copy(alpha = 0.1f),
                shape = CircleShape
            ) {
                Icon(
                    if (record.isDraft) Icons.Default.EditNote else Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = if (record.isDraft) MaterialTheme.colorScheme.error else Primary,
                    modifier = Modifier.padding(10.dp).size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    record.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    record.timeAgo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            StatusBadge(status = record.status)
        }
    }
}

/**
 * 状态徽章
 */
@Composable
fun StatusBadge(status: RecordStatus) {
    val (color, label) = when (status) {
        RecordStatus.SYNCED -> MaterialTheme.colorScheme.primary to "已同步"
        RecordStatus.OFFLINE -> MaterialTheme.colorScheme.secondary to "离线"
        RecordStatus.DRAFT -> MaterialTheme.colorScheme.error to "草稿"
        RecordStatus.NEEDS_ID -> MaterialTheme.colorScheme.tertiary to "待鉴定"
        RecordStatus.INCOMPLETE -> MaterialTheme.colorScheme.error to "字段不完整"
    }

    Surface(
        color = color.copy(alpha = 0.1f),
        shape = CircleShape
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
