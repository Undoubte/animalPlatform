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
 * 分步式物种观察记录录入组件。
 *
 * 设计参考：iNaturalist 的分步表单模式
 * 流程：多媒体 → 分类 → 属性 → 记录
 * 核心特点：分步填写、自动获取元数据、草稿保存、离线优先
 */
package com.example.animalplatform.ui.survey

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.animalplatform.ui.theme.BackgroundLight
import com.example.animalplatform.ui.theme.Primary

/**
 * 录入步骤枚举
 */
enum class WizardStep {
    MEDIA, TAXONOMY, ATTRIBUTES, METADATA
}

/**
 * 观察记录数据类
 */
data class ObservationRecord(
    val images: MutableList<String> = mutableListOf(),
    var commonName: String = "",
    var scientificName: String = "",
    var category: String = "",
    var count: Int = 1,
    var sex: String = "",
    var lifeStage: String = "",
    var behavior: String = "",
    var notes: String = "",
    var latitude: Double? = null,
    var longitude: Double? = null,
    var altitude: Double? = null,
    var timestamp: Long = System.currentTimeMillis(),
    var weather: WeatherData? = null,
    var isComplete: Boolean = false,
    var projectId: String? = null
)

/**
 * 天气数据类
 */
data class WeatherData(
    val temperature: Double? = null,
    val humidity: Double? = null,
    val windSpeed: Double? = null,
    val conditions: String = ""
)

/**
 * 分步式录入向导主组件
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StepWizardScreen(
    initialRecord: ObservationRecord = ObservationRecord(),
    onSaveDraft: (ObservationRecord) -> Unit,
    onSubmit: (ObservationRecord) -> Unit,
    onCancel: () -> Unit
) {
    var currentStep by remember { mutableStateOf(WizardStep.MEDIA) }
    var record by remember { mutableStateOf(initialRecord) }
    var showSaveDraftConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("记录观察") },
                navigationIcon = {
                    IconButton(onClick = { showSaveDraftConfirm = true }) {
                        Icon(Icons.Default.Close, contentDescription = "关闭")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundLight)
            )
        },
        containerColor = BackgroundLight,
        bottomBar = {
            WizardBottomBar(
                currentStep = currentStep,
                isLastStep = currentStep == WizardStep.METADATA,
                onPrevious = {
                    currentStep = when (currentStep) {
                        WizardStep.TAXONOMY -> WizardStep.MEDIA
                        WizardStep.ATTRIBUTES -> WizardStep.TAXONOMY
                        WizardStep.METADATA -> WizardStep.ATTRIBUTES
                        else -> currentStep
                    }
                },
                onNext = {
                    currentStep = when (currentStep) {
                        WizardStep.MEDIA -> WizardStep.TAXONOMY
                        WizardStep.TAXONOMY -> WizardStep.ATTRIBUTES
                        WizardStep.ATTRIBUTES -> WizardStep.METADATA
                        else -> currentStep
                    }
                },
                onSubmit = { onSubmit(record) },
                onSaveDraft = { onSaveDraft(record) },
                canGoNext = true // TODO: 基于当前步骤验证
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            StepIndicator(currentStep = currentStep)
            
            AnimatedContent(targetState = currentStep, label = "step transition") { step ->
                when (step) {
                    WizardStep.MEDIA -> MediaStep(
                        record = record,
                        onUpdateRecord = { record = it }
                    )
                    WizardStep.TAXONOMY -> TaxonomyStep(
                        record = record,
                        onUpdateRecord = { record = it }
                    )
                    WizardStep.ATTRIBUTES -> AttributesStep(
                        record = record,
                        onUpdateRecord = { record = it }
                    )
                    WizardStep.METADATA -> MetadataStep(
                        record = record,
                        onUpdateRecord = { record = it }
                    )
                }
            }
        }
    }

    if (showSaveDraftConfirm) {
        SaveDraftConfirmDialog(
            onConfirm = {
                onSaveDraft(record)
                onCancel()
            },
            onDismiss = { showSaveDraftConfirm = false },
            onDiscard = onCancel
        )
    }
}

/**
 * 步骤指示器
 */
@Composable
fun StepIndicator(currentStep: WizardStep) {
    val steps = WizardStep.values()
    val labels = listOf("多媒体", "分类", "属性", "记录")

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            steps.forEachIndexed { index, step ->
                StepDot(
                    isActive = step == currentStep,
                    isCompleted = steps.indexOf(currentStep) > index
                )
                if (index < steps.lastIndex) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEachIndexed { index, label ->
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (steps.indexOf(currentStep) >= index)
                        Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(if (index == 0 || index == labels.lastIndex) 60.dp else 50.dp),
                    textAlign = if (index == 0) androidx.compose.ui.text.style.TextAlign.Start
                        else if (index == labels.lastIndex) androidx.compose.ui.text.style.TextAlign.End
                        else androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

/**
 * 步骤圆点
 */
@Composable
fun StepDot(isActive: Boolean, isCompleted: Boolean) {
    val color = when {
        isActive -> Primary
        isCompleted -> Primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
    }

    Surface(
        color = if (isActive || isCompleted) color else Color.Transparent,
        shape = CircleShape,
        border = if (!isActive && !isCompleted) BorderStroke(2.dp, color) else null,
        modifier = Modifier.size(24.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (isCompleted) {
                Icon(Icons.Default.Check, contentDescription = "已完成", tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
    }
}

/**
 * 步骤1: 多媒体录入
 */
@Composable
fun MediaStep(record: ObservationRecord, onUpdateRecord: (ObservationRecord) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "添加媒体资料",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clickable { /* 拍照或选择图片 */ },
            border = BorderStroke(2.dp, Primary.copy(alpha = 0.3f)),
            colors = CardDefaults.cardColors(containerColor = Primary.copy(alpha = 0.05f))
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.AddPhotoAlternate,
                    contentDescription = "添加图片",
                    tint = Primary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("点击拍照或选择图片", style = MaterialTheme.typography.bodyMedium)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = { /* 拍照 */ },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("拍照")
            }
            OutlinedButton(
                onClick = { /* 从相册选择 */ },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("相册")
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Mic, contentDescription = "录音", tint = Primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("语音备注", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                        Text(
                            "按住录制，方便在户外快速记录",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { /* 录音功能 */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Mic, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("按住录音")
                }
            }
        }
    }
}

/**
 * 步骤2: 分类鉴定
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaxonomyStep(record: ObservationRecord, onUpdateRecord: (ObservationRecord) -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    val categories = listOf("昆虫" to "INSECT", "鸟类" to "BIRD", "两栖" to "AMPHIBIAN", "爬行" to "REPTILE", "哺乳" to "MAMMAL")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "物种鉴定",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("搜索物种（中文名/学名）") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = record.commonName,
            onValueChange = { onUpdateRecord(record.copy(commonName = it)) },
            label = { Text("中文名") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = record.scientificName,
            onValueChange = { onUpdateRecord(record.copy(scientificName = it)) },
            label = { Text("学名") },
            modifier = Modifier.fillMaxWidth()
        )

        Text("选择类群", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach { (name, code) ->
                FilterChip(
                    selected = record.category == code,
                    onClick = { onUpdateRecord(record.copy(category = code)) },
                    label = { Text(name) },
                    leadingIcon = if (record.category == code) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    } else null
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f))
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.HelpOutline, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("不确定物种？", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                    Text(
                        "可以暂时留空，保存为待鉴定记录，后续补充",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * 步骤3: 属性信息
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttributesStep(record: ObservationRecord, onUpdateRecord: (ObservationRecord) -> Unit) {
    val sexOptions = listOf("雄性", "雌性", "未知", "混合")
    val stageOptions = listOf("成体", "亚成体", "幼体", "卵", "未知")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "观察属性",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = record.count.toString(),
            onValueChange = { onUpdateRecord(record.copy(count = it.toIntOrNull() ?: 1)) },
            label = { Text("数量") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Text("性别", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            sexOptions.forEach { option ->
                FilterChip(
                    selected = record.sex == option,
                    onClick = { onUpdateRecord(record.copy(sex = option)) },
                    label = { Text(option) }
                )
            }
        }

        Text("生活史阶段", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            stageOptions.forEach { option ->
                FilterChip(
                    selected = record.lifeStage == option,
                    onClick = { onUpdateRecord(record.copy(lifeStage = option)) },
                    label = { Text(option) }
                )
            }
        }

        OutlinedTextField(
            value = record.behavior,
            onValueChange = { onUpdateRecord(record.copy(behavior = it)) },
            label = { Text("行为描述") },
            placeholder = { Text("觅食、鸣叫、休息...") },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = record.notes,
            onValueChange = { onUpdateRecord(record.copy(notes = it)) },
            label = { Text("备注") },
            placeholder = { Text("其他需要记录的信息...") },
            maxLines = 4,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * 步骤4: 元数据（时间、地点、天气）
 */
@Composable
fun MetadataStep(record: ObservationRecord, onUpdateRecord: (ObservationRecord) -> Unit) {
    var isMarkedComplete by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "时间与地点",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = Primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("位置信息", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                        Text(
                            if (record.latitude != null) "${"%.4f".format(record.latitude)}, ${"%.4f".format(record.longitude)}"
                            else "从GPS自动获取",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.Default.Refresh, contentDescription = "重新获取", tint = Primary)
                }
                if (record.altitude != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "海拔: ${record.altitude} m",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = Primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("时间", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                        Text(
                            "自动设置为当前时间",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Cloud, contentDescription = null, tint = Primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("天气信息", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                        Text(
                            "自动获取天气数据",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = isMarkedComplete,
                onCheckedChange = { isMarkedComplete = it }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("标记为记录完整", style = MaterialTheme.typography.bodyMedium)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (isMarkedComplete)
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                else
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.05f)
            )
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (isMarkedComplete) Icons.Default.CheckCircle else Icons.Default.Info,
                    contentDescription = null,
                    tint = if (isMarkedComplete) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    if (isMarkedComplete) "记录完整，准备提交！" else "允许提交不完整记录，后续可补充",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * 向导底部栏
 */
@Composable
fun WizardBottomBar(
    currentStep: WizardStep,
    isLastStep: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSubmit: () -> Unit,
    onSaveDraft: () -> Unit,
    canGoNext: Boolean
) {
    Surface(
        tonalElevation = 8.dp,
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (currentStep != WizardStep.MEDIA) {
                OutlinedButton(
                    onClick = onPrevious,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("上一步")
                }
            } else {
                OutlinedButton(
                    onClick = onSaveDraft,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("保存草稿")
                }
            }

            if (isLastStep) {
                Button(
                    onClick = onSubmit,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary)
                ) {
                    Text("提交记录")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            } else {
                Button(
                    onClick = onNext,
                    modifier = Modifier.weight(1f),
                    enabled = canGoNext,
                    colors = ButtonDefaults.buttonColors(containerColor = Primary)
                ) {
                    Text("下一步")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

/**
 * 保存草稿确认对话框
 */
@Composable
fun SaveDraftConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    onDiscard: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("离开编辑") },
        text = { Text("是否保存当前进度为草稿？") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("保存草稿")
            }
        },
        dismissButton = {
            TextButton(onClick = onDiscard) {
                Text("不保存")
            }
        }
    )
}
