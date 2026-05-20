package com.example.animalplatform.ui.survey

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurveyListScreen(
    viewModel: SurveyViewModel,
    onNewSurvey: () -> Unit
) {
    val state by viewModel.surveyListState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadList()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("物种记录列表") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNewSurvey) {
                Text("+")
            }
        }
    ) { padding ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (state.speciesRecords.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("暂无记录，点击 + 开始")
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding), contentPadding = PaddingValues(16.dp)) {
                items(state.speciesRecords) { record ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${record.commonName} (${record.scientificName})", style = MaterialTheme.typography.titleSmall)
                            Text("类别: ${record.category}  数量: ${record.count}")
                        }
                    }
                }
            }
        }
    }
}