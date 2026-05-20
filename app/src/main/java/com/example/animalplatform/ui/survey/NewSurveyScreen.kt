package com.example.animalplatform.ui.survey

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewSurveyScreen(
    onCategorySelected: (String) -> Unit
) {
    val categories = listOf(
        "INSECT" to "昆虫",
        "BIRD" to "鸟类",
        "AMPHIBIAN" to "两栖动物",
        "REPTILE" to "爬行动物",
        "MAMMAL" to "哺乳动物"
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("选择动物类别") }) }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(categories) { (code, name) ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clickable { onCategorySelected(code) },
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Text(
                        text = name,
                        modifier = Modifier.padding(20.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}