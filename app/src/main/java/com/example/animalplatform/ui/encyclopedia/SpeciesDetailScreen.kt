package com.example.animalplatform.ui.encyclopedia

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.animalplatform.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeciesDetailScreen(
    speciesId: Long,
    viewModel: SpeciesViewModel,
    onBack: () -> Unit,
    onCollect: () -> Unit,
    onShare: () -> Unit
) {
    val selectedSpecies by viewModel.selectedSpecies.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(speciesId) {
        viewModel.loadSpeciesById(speciesId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(selectedSpecies?.commonName ?: "物种详情") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = onCollect) {
                        Icon(Icons.Default.Favorite, contentDescription = "收藏")
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Default.Share, contentDescription = "分享")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (isLoading && selectedSpecies == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (selectedSpecies == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("未找到物种信息")
            }
        } else {
            val species = selectedSpecies!!
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🐾", fontSize = 80.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                species.commonName,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                species.scientificName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                color = Primary.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    species.conservationLevel.ifEmpty { "未知保护级别" },
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Primary
                                )
                            }
                        }
                    }
                }
                
                item {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("描述", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            species.description.ifEmpty { "暂无详细描述。" },
                            style = MaterialTheme.typography.bodyLarge,
                            lineHeight = 24.sp
                        )
                    }
                }
            }
        }
    }
}

// Keeping these classes to avoid errors in other files if they reference them, 
// though we simplified the screen to use SpeciesEntity
data class SpeciesDetail(
    val id: Long,
    val commonName: String,
    val scientificName: String,
    val emoji: String,
    val imageCredit: String,
    val iucnStatus: String,
    val chinaStatus: String,
    val conservationDescription: String,
    val taxonomy: Taxonomy,
    val morphology: Morphology,
    val ecology: Ecology,
    val distribution: Distribution,
    val similarSpecies: List<SimilarSpecies>,
    val dataSource: String
)

data class Taxonomy(val kingdom: String, val phylum: String, val clazz: String, val order: String, val family: String, val genus: String, val species: String)
data class Morphology(val mainImageEmoji: String, val features: List<String>, val description: String)
data class Ecology(val diet: String, val reproduction: String, val habitat: String, val activity: String)
data class Distribution(val region: String, val description: String)
data class SimilarSpecies(val id: Long, val name: String, val emoji: String, val difference: String)
