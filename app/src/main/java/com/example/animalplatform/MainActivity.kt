package com.example.animalplatform

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.example.animalplatform.data.local.AppDatabase
import com.example.animalplatform.data.local.DataImporter
import com.example.animalplatform.data.local.entity.SpeciesEntity
import com.example.animalplatform.data.local.entity.SpeciesRecordEntity
import com.example.animalplatform.data.local.entity.UserEntity
import com.example.animalplatform.data.remote.SpeciesApiService
import com.example.animalplatform.data.repository.AuditRepository
import com.example.animalplatform.data.repository.AuthRepository
import com.example.animalplatform.data.repository.SpeciesRepository
import com.example.animalplatform.data.repository.SurveyRepository
import com.example.animalplatform.ui.navigation.AppNavigation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "animal-platform-db"
        ).fallbackToDestructiveMigration().build()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://jsonplaceholder.typicode.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        
        val apiService = retrofit.create(SpeciesApiService::class.java)
        
        val surveyRepository = SurveyRepository()
        val speciesRepository = SpeciesRepository(database.speciesDao(), apiService)
        val auditRepository = AuditRepository(database.speciesRecordDao(), database.auditLogDao(), database.speciesDao())
        val authRepository = AuthRepository(database.userDao())

        lifecycleScope.launch {
            // Seed Admin User
            val adminUser = database.userDao().getUserByUsername("admin")
            if (adminUser == null) {
                database.userDao().insertUser(
                    UserEntity(
                        id = 1,
                        username = "admin",
                        passwordHash = "123456",
                        email = "admin@animalplatform.com",
                        role = "auditor",
                        realName = "系统管理员"
                    )
                )
            }
            
            // Seed a normal user for testing
            val normalUser = database.userDao().getUserByUsername("user")
            if (normalUser == null) {
                database.userDao().insertUser(
                    UserEntity(
                        username = "user",
                        passwordHash = "123456",
                        email = "user@example.com",
                        role = "common",
                        realName = "普通用户"
                    )
                )
            }

            // Seed Species from Local Assets
            val currentSpeciesCount = database.speciesDao().searchSpecies("").size
            if (currentSpeciesCount <= 1) {
                withContext(Dispatchers.IO) {
                    val importedSpecies = DataImporter.importSpeciesFromJson(
                        applicationContext, 
                        "initial_species.json"
                    )
                    importedSpecies.forEach { species ->
                        database.speciesDao().insertSpecies(species)
                    }
                }
            }
            
            // Seed a pending record for audit demonstration
            val recordCount = database.speciesRecordDao().getAllSpeciesRecords().size
            if (recordCount == 0) {
                database.speciesRecordDao().insertSpeciesRecord(
                    SpeciesRecordEntity(
                        commonName = "扬子鳄",
                        scientificName = "Alligator sinensis",
                        count = 2,
                        microHabitat = "湿地",
                        auditStatus = "pending"
                    )
                )
            }
        }

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppNavigation(
                        surveyRepository = surveyRepository,
                        speciesRepository = speciesRepository,
                        auditRepository = auditRepository,
                        authRepository = authRepository
                    )
                }
            }
        }
    }
}
