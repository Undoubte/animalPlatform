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
 * 物种百科主页面组件，提供分类浏览和搜索功能。
 *
 * 页面结构：
 * - 顶部导航栏：显示"物种百科"标题
 * - 搜索栏：支持搜索物种名称
 * - 分类卡片列表：展示哺乳动物、鸟类、爬行动物等分类
 */
package com.example.animalplatform.ui.encyclopedia

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.animalplatform.ui.theme.*

/**
 * 物种百科主页面组件。
 *
 * @param categories 分类列表数据。
 * @param onCategorySelected 点击分类时的回调，传入分类ID。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EncyclopediaScreen(
    categories: List<CategoryItem>,
    onCategorySelected: (categoryId: Long) -> Unit
) {
    var searchQuery by remember { mutableStateOf(TextFieldValue("")) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "物种百科",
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
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onSearch = { /* 处理搜索 */ },
                    placeholder = "搜索物种名称..."
                )
            }

            item {
                Text(
                    "分类浏览",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(categories) { category ->
                CategoryCard(
                    category = category,
                    onClick = { onCategorySelected(category.id) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

/**
 * 搜索栏组件。
 *
 * @param query 当前搜索关键词。
 * @param onQueryChange 搜索关键词变化时的回调。
 * @param onSearch 执行搜索时的回调。
 * @param placeholder 占位提示文本。
 */
@Composable
fun SearchBar(
    query: TextFieldValue,
    onQueryChange: (TextFieldValue) -> Unit,
    onSearch: () -> Unit,
    placeholder: String
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        placeholder = {
            Text(
                placeholder,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = "搜索", tint = Primary)
        },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = Color.White,
            focusedContainerColor = Color.White,
            unfocusedBorderColor = Primary.copy(alpha = 0.3f),
            focusedBorderColor = Primary
        ),
        shape = RoundedCornerShape(16.dp)
    )
}

/**
 * 分类卡片组件，展示单个分类项。
 *
 * @param category 分类数据。
 * @param onClick 点击卡片时的回调。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryCard(
    category: CategoryItem,
    onClick: () -> Unit
) {
    val emoji = getCategoryEmoji(category.name)

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 分类图标区域
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 32.sp)
            }

            Spacer(modifier = Modifier.width(16.dp))

            // 分类名称和描述
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    category.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                if (category.description.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        category.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 箭头指示
            Text(
                "→",
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 根据分类名称获取对应的emoji图标。
 *
 * @param categoryName 分类名称。
 * @return 对应的emoji字符串。
 */
fun getCategoryEmoji(categoryName: String): String {
    return when (categoryName) {
        "哺乳动物" -> "🦁"
        "鸟类" -> "🦜"
        "爬行动物" -> "🐍"
        "两栖动物" -> "🐸"
        "鱼类" -> "🐟"
        "昆虫" -> "🦋"
        else -> "🌍"
    }
}

/**
 * 分类数据类。
 *
 * @property id 分类唯一标识。
 * @property name 分类名称。
 * @property description 分类描述（可选）。
 */
data class CategoryItem(
    val id: Long,
    val name: String,
    val description: String = ""
)