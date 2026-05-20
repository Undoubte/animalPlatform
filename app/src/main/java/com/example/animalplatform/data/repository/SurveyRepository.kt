package com.example.animalplatform.data.repository

import com.example.animalplatform.data.local.entity.*
import com.example.animalplatform.data.remote.FieldConfig
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class SurveyRepository {
    private val surveyRecords = mutableListOf<SurveyRecordEntity>()
    private val speciesRecords = mutableListOf<SpeciesRecordEntity>()
    private val templates = mutableMapOf<String, String>()
    private val species = mutableListOf<SpeciesEntity>()
    private val categories = mutableListOf<TaxonomCategoryEntity>()
    private val posts = mutableListOf<CommunityPostEntity>()
    private val collections = mutableListOf<CollectionEntity>()
    
    private val surveyRecordsFlow = MutableStateFlow<List<SurveyRecordEntity>>(emptyList())
    private val speciesRecordsFlow = MutableStateFlow<List<SpeciesRecordEntity>>(emptyList())
    private val speciesFlow = MutableStateFlow<List<SpeciesEntity>>(emptyList())
    private val categoriesFlow = MutableStateFlow<List<TaxonomCategoryEntity>>(emptyList())
    private val postsFlow = MutableStateFlow<List<CommunityPostEntity>>(emptyList())
    private val collectionsFlow = MutableStateFlow<List<CollectionEntity>>(emptyList())

    suspend fun getTemplate(category: String): List<FieldConfig> {
        val cached = templates[category]
        if (cached != null) {
            return parseTemplateJson(cached)
        }
        val mockFields = getMockTemplate(category)
        val json = Gson().toJson(mockFields)
        templates[category] = json
        return mockFields
    }

    suspend fun getAllSurveys(): List<SurveyRecordEntity> = surveyRecords.toList()

    fun getAllSurveysFlow(): Flow<List<SurveyRecordEntity>> = surveyRecordsFlow

    suspend fun insertSurvey(survey: SurveyRecordEntity): Long {
        val newId = (surveyRecords.maxByOrNull { it.id }?.id ?: 0) + 1
        val newSurvey = survey.copy(id = newId)
        surveyRecords.add(newSurvey)
        surveyRecordsFlow.value = surveyRecords.toList()
        return newId
    }

    suspend fun getAllSpeciesRecords(): List<SpeciesRecordEntity> = speciesRecords.toList()

    fun getAllSpeciesRecordsFlow(): Flow<List<SpeciesRecordEntity>> = speciesRecordsFlow

    suspend fun insertSpeciesRecord(record: SpeciesRecordEntity): Long {
        val newId = (speciesRecords.maxByOrNull { it.id }?.id ?: 0) + 1
        val newRecord = record.copy(id = newId)
        speciesRecords.add(newRecord)
        speciesRecordsFlow.value = speciesRecords.toList()
        return newId
    }

    suspend fun getSpeciesById(id: Long): SpeciesEntity? = species.find { it.id == id }

    fun getAllSpeciesFlow(): Flow<List<SpeciesEntity>> = speciesFlow

    fun getSpeciesByCategoryFlow(categoryId: Long): Flow<List<SpeciesEntity>> {
        return MutableStateFlow(species.filter { it.categoryId == categoryId })
    }

    suspend fun saveSpeciesRecord(record: SpeciesRecordEntity, featureValues: Map<String, String>) {
        val recordId = insertSpeciesRecord(record)
    }

    fun getRootCategoriesFlow(): Flow<List<TaxonomCategoryEntity>> = categoriesFlow

    suspend fun getChildCategories(parentId: Long): List<TaxonomCategoryEntity> {
        return categories.filter { it.parentId == parentId }
    }

    fun getFieldsByCategoryFlow(categoryId: Long): Flow<List<FeatureFieldEntity>> {
        return MutableStateFlow(emptyList())
    }

    fun getAllPostsFlow(): Flow<List<CommunityPostEntity>> = postsFlow

    suspend fun insertPost(post: CommunityPostEntity): Long {
        val newId = (posts.maxByOrNull { it.id }?.id ?: 0) + 1
        val newPost = post.copy(id = newId)
        posts.add(newPost)
        postsFlow.value = posts.toList()
        return newId
    }

    fun getUserByUsername(username: String): Flow<UserEntity?> {
        return MutableStateFlow(null)
    }

    suspend fun insertUser(user: UserEntity): Long {
        return 1
    }

    fun getCollectionsByUserFlow(userId: Long): Flow<List<CollectionEntity>> = collectionsFlow

    suspend fun insertCollection(collection: CollectionEntity): Long {
        val newId = (collections.maxByOrNull { it.id }?.id ?: 0) + 1
        val newCollection = collection.copy(id = newId)
        collections.add(newCollection)
        collectionsFlow.value = collections.toList()
        return newId
    }

    suspend fun deleteCollection(collection: CollectionEntity) {
        collections.removeIf { it.id == collection.id }
        collectionsFlow.value = collections.toList()
    }

    fun getAttachmentsByTargetFlow(targetType: String, targetId: Long): Flow<List<AttachmentEntity>> {
        return MutableStateFlow(emptyList())
    }

    suspend fun insertAttachment(attachment: AttachmentEntity): Long {
        return 1
    }

    private fun getMockTemplate(category: String): List<FieldConfig> {
        return when (category) {
            "INSECT" -> listOf(
                FieldConfig("body_length", "体长(mm)", "NUMERIC", true),
                FieldConfig("body_color", "体色", "TEXT"),
                FieldConfig("mouthpart_type", "口器类型", "SINGLE_SELECT", true,
                    listOf("咀嚼式","刺吸式","虹吸式","舐吸式")),
                FieldConfig("antenna_type", "触角类型", "SINGLE_SELECT", false,
                    listOf("丝状","棒状","鳃状","膝状")),
                FieldConfig("wing_type", "翅类型", "TEXT"),
                FieldConfig("notes", "备注", "TEXT")
            )
            "BIRD" -> listOf(
                FieldConfig("body_length", "体长(cm)", "NUMERIC", true),
                FieldConfig("wingspan", "翼展(cm)", "NUMERIC"),
                FieldConfig("beak_type", "喙型", "SINGLE_SELECT", true,
                    listOf("钩状","锥形","扁平","管状")),
                FieldConfig("feather_color", "羽色描述", "TEXT"),
                FieldConfig("toe_type", "趾型", "SINGLE_SELECT", false,
                    listOf("常态足","对趾足","并趾足","前趾足"))
            )
            else -> listOf(
                FieldConfig("common_name", "通用名称", "TEXT", true),
                FieldConfig("notes", "备注", "TEXT")
            )
        }
    }

    private fun parseTemplateJson(json: String): List<FieldConfig> {
        val type = object : TypeToken<List<FieldConfig>>() {}.type
        return Gson().fromJson(json, type)
    }
}