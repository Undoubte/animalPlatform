package com.example.animalplatform.ui.survey

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.animalplatform.data.remote.FieldConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DynamicFormScreen(
    category: String,
    viewModel: SurveyViewModel,
    onSaved: () -> Unit
) {
    val state by viewModel.formState.collectAsState()

    var commonName by remember { mutableStateOf("") }
    var scientificName by remember { mutableStateOf("") }
    var count by remember { mutableStateOf("1") }
    var microHabitat by remember { mutableStateOf("") }

    LaunchedEffect(category) {
        viewModel.loadTemplate(category)
    }

    LaunchedEffect(state.saved) {
        if (state.saved) {
            onSaved()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("录入 $category") }) }
    ) { padding ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { OutlinedTextField(value = commonName, onValueChange = { commonName = it }, label = { Text("中文名") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = scientificName, onValueChange = { scientificName = it }, label = { Text("学名") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = count, onValueChange = { count = it }, label = { Text("数量") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = microHabitat, onValueChange = { microHabitat = it }, label = { Text("微生境") }, modifier = Modifier.fillMaxWidth()) }

                items(state.fields) { field ->
                    DynamicField(
                        field = field,
                        value = state.fieldValues[field.fieldId] ?: "",
                        onValueChange = { viewModel.updateFieldValue(field.fieldId, it) }
                    )
                }

                item {
                    Button(
                        onClick = {
                            viewModel.submitSpeciesRecord(
                                category = category,
                                commonName = commonName,
                                scientificName = scientificName,
                                count = count.toIntOrNull() ?: 1,
                                microHabitat = microHabitat
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("保存记录")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DynamicField(
    field: FieldConfig,
    value: String,
    onValueChange: (String) -> Unit
) {
    when (field.type) {
        "TEXT", "NUMERIC" -> {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = { Text(field.label) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        "SINGLE_SELECT" -> {
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                OutlinedTextField(
                    value = value,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(field.label) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    field.options?.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                onValueChange(option)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
        else -> {
            OutlinedTextField(value = value, onValueChange = onValueChange, label = { Text(field.label) }, modifier = Modifier.fillMaxWidth())
        }
    }
}