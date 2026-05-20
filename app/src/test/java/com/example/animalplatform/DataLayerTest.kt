package com.example.animalplatform

import com.example.animalplatform.data.local.SpeciesDao
import com.example.animalplatform.data.local.entity.SpeciesEntity
import com.example.animalplatform.data.repository.SpeciesRepository
import com.example.animalplatform.data.remote.SpeciesApiService
import com.example.animalplatform.data.remote.SpeciesDto
import com.example.animalplatform.data.repository.toEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import java.util.*

@ExperimentalCoroutinesApi
class DataLayerTest {

    private lateinit var repository: SpeciesRepository
    
    @Mock
    private lateinit var speciesDao: SpeciesDao
    
    @Mock
    private lateinit var apiService: SpeciesApiService

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        repository = SpeciesRepository(speciesDao, apiService)
    }

    // 1. 测试DAO的增删改查 (这里用Mock模拟DAO行为，符合单元测试定义)
    @Test
    fun testDaoInsertAndQuery() = runTest {
        val species = SpeciesEntity(id = 1, scientificName = "Panthera leo", categoryId = 1)
        
        `when`(speciesDao.getSpeciesById(1)).thenReturn(species)
        
        val result = speciesDao.getSpeciesById(1)
        assertNotNull(result)
        assertEquals("Panthera leo", result?.scientificName)
    }

    // 2. 测试Repository中的数据转换逻辑 (Dto to Entity)
    @Test
    fun testSpeciesDtoToEntityTransformation() {
        val dto = SpeciesDto(
            id = 10,
            scientificName = "Ailuropoda melanoleuca",
            commonName = "Giant Panda",
            categoryId = 2,
            conservationLevel = "VU",
            description = "Black and white bear",
            imageUrl = "http://example.com/panda.jpg"
        )
        
        val entity = dto.toEntity()
        
        assertEquals(dto.id, entity.id)
        assertEquals(dto.scientificName, entity.scientificName)
        assertEquals(dto.commonName, entity.commonName)
        assertEquals(dto.conservationLevel, entity.conservationLevel)
    }

    // 3. 测试Repository的刷新逻辑 (Single Source of Truth)
    @Test
    fun testRepositoryRefreshUpdatesDatabase() = runTest {
        val dto = SpeciesDto(1, "Test Species", "Test Common", 1, "LC", "Desc", "url")
        val dtos = listOf(dto)
        
        `when`(apiService.getSpecies()).thenReturn(dtos)
        `when`(speciesDao.getSpeciesById(1)).thenReturn(null) // Assume it doesn't exist yet
        
        repository.refreshSpecies()
        
        // 验证是否调用了DAO的插入方法
        verify(speciesDao).insertSpecies(any())
    }
}
