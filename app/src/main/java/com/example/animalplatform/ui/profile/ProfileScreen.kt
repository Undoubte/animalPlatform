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
 * 个人中心页面组件，展示用户信息、统计数据和功能菜单。
 *
 * 页面结构：
 * - 顶部导航栏：显示"我的"标题
 * - 用户信息卡片：头像、用户名、用户类型标签、机构（可选）
 * - 统计数据卡片：识别数量、物种数量、收藏数量
 * - 功能菜单：历史记录、设置、退出登录
 */
package com.example.animalplatform.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.animalplatform.ui.theme.*

/**
 * 个人中心页面主组件。
 *
 * @param user 用户信息数据。
 * @param onViewHistory 查看历史记录的回调。
 * @param onSettings 进入设置页面的回调。
 * @param onLogout 退出登录的回调。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    user: UserInfo,
    onViewHistory: () -> Unit,
    onSettings: () -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "我的",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundLight,
                    titleContentColor = OnBackground
                )
            )
        },
        containerColor = BackgroundLight
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                UserProfileCard(user)
            }
            item {
                StatsCard(
                    recognizeCount = 42,
                    speciesCount = 15,
                    collectionCount = 8
                )
            }
            item {
                MenuSection(
                    title = "我的记录",
                    onViewHistory = onViewHistory
                )
            }
            item {
                MenuSection(
                    title = "其他",
                    onSettings = onSettings,
                    onLogout = onLogout
                )
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

/**
 * 用户信息卡片组件，展示头像、用户名、用户类型和机构信息。
 *
 * @param user 用户信息数据。
 */
@Composable
fun UserProfileCard(user: UserInfo) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 用户头像（使用用户名首字母）
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(Primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = user.username.firstOrNull()?.uppercase() ?: "?",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = OnPrimary
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            // 用户名
            Text(
                text = user.username,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = OnBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            
            // 用户类型标签
            Surface(
                color = Primary.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (user.role == "professional") "专业用户" else "普通用户",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = Primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            
            // 机构信息（可选）
            if (user.institution.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = user.institution,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * 统计数据卡片组件，展示识别数量、物种数量和收藏数量。
 *
 * @param recognizeCount 识别次数。
 * @param speciesCount 识别物种数量。
 * @param collectionCount 收藏数量。
 */
@Composable
fun StatsCard(
    recognizeCount: Int,
    speciesCount: Int,
    collectionCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem("识别", recognizeCount)
            // 分隔线
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(48.dp)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f))
            )
            StatItem("物种", speciesCount)
            // 分隔线
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(48.dp)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f))
            )
            StatItem("收藏", collectionCount)
        }
    }
}

/**
 * 单个统计项组件。
 *
 * @param label 统计项标签。
 * @param count 统计数值。
 */
@Composable
fun StatItem(label: String, count: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Primary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 菜单区域组件，包含多个菜单项。
 *
 * @param title 区域标题。
 * @param onViewHistory 查看历史记录的回调（可选）。
 * @param onSettings 进入设置页面的回调（可选）。
 * @param onLogout 退出登录的回调（可选）。
 */
@Composable
fun MenuSection(
    title: String,
    onViewHistory: (() -> Unit)? = null,
    onSettings: (() -> Unit)? = null,
    onLogout: (() -> Unit)? = null
) {
    Column {
        // 区域标题
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = OnBackground,
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
        )
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column {
                if (onViewHistory != null) {
                    MenuItem(
                        icon = "📋",
                        title = "历史记录",
                        subtitle = "查看我的识别历史",
                        onClick = onViewHistory
                    )
                }
                if (onSettings != null) {
                    Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))
                    MenuItem(
                        icon = "⚙️",
                        title = "设置",
                        subtitle = "应用设置与偏好",
                        onClick = onSettings
                    )
                }
                if (onLogout != null) {
                    Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))
                    MenuItem(
                        icon = "🚪",
                        title = "退出登录",
                        subtitle = "安全退出当前账户",
                        onClick = onLogout,
                        isDanger = true
                    )
                }
            }
        }
    }
}

/**
 * 单个菜单项组件。
 *
 * @param icon 菜单项图标（emoji）。
 * @param title 菜单项标题。
 * @param subtitle 菜单项副标题/描述。
 * @param onClick 点击菜单项的回调。
 * @param isDanger 是否为危险操作（如退出登录），危险操作文字为红色。
 */
@Composable
fun MenuItem(
    icon: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    isDanger: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 图标
        Text(
            text = icon,
            fontSize = 28.sp,
            modifier = Modifier.size(40.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        
        // 标题和副标题
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = if (isDanger) MaterialTheme.colorScheme.error else OnBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        // 箭头指示
        Text(
            text = "→",
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 用户信息数据类。
 *
 * @property id 用户唯一标识。
 * @property username 用户名。
 * @property role 用户角色（common: 普通用户, professional: 专业用户）。
 * @property realName 用户真实姓名（可选）。
 * @property institution 用户所属机构（可选）。
 */
data class UserInfo(
    val id: Long,
    val username: String,
    val role: String,
    val realName: String = "",
    val institution: String = ""
)