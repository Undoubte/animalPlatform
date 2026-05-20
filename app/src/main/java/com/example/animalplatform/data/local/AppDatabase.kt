package com.example.animalplatform.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.animalplatform.data.local.entity.*

@Database(
    entities = [
        UserEntity::class,
        SurveyRecordEntity::class,
        SpeciesRecordEntity::class,
        SpeciesEntity::class,
        TaxonomCategoryEntity::class,
        FeatureFieldEntity::class,
        SpeciesFeatureValueEntity::class,
        AttachmentEntity::class,
        EncyclopediaEntity::class,
        RecognitionHistoryEntity::class,
        AuditLogEntity::class,
        CommunityPostEntity::class,
        CollectionEntity::class,
        SensitiveSpeciesEntity::class,
        TemplateEntity::class,
        FeatureValueEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun surveyRecordDao(): SurveyRecordDao
    abstract fun speciesRecordDao(): SpeciesRecordDao
    abstract fun speciesDao(): SpeciesDao
    abstract fun taxonomCategoryDao(): TaxonomCategoryDao
    abstract fun featureFieldDao(): FeatureFieldDao
    abstract fun speciesFeatureValueDao(): SpeciesFeatureValueDao
    abstract fun attachmentDao(): AttachmentDao
    abstract fun encyclopediaDao(): EncyclopediaDao
    abstract fun recognitionHistoryDao(): RecognitionHistoryDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun communityPostDao(): CommunityPostDao
    abstract fun collectionDao(): CollectionDao
    abstract fun sensitiveSpeciesDao(): SensitiveSpeciesDao
    abstract fun templateDao(): TemplateDao
    abstract fun featureValueDao(): FeatureValueDao
}