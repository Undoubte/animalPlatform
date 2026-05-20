package com.example.animalplatform.ui.survey

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animalplatform.data.local.entity.SpeciesRecordEntity
import com.example.animalplatform.data.remote.FieldConfig
import com.example.animalplatform.data.repository.SurveyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class SurveyListState(
    val surveys: List<com.example.animalplatform.data.local.entity.SurveyRecordEntity> = emptyList(),
    val speciesRecords: List<SpeciesRecordEntity> = emptyList(),
    val isLoading: Boolean = false
)

data class DynamicFormState(
    val fields: List<FieldConfig> = emptyList(),
    val fieldValues: Map<String, String> = emptyMap(),
    val isLoading: Boolean = false,
    val saved: Boolean = false
)

class SurveyViewModel(
    private val repository: SurveyRepository
) : ViewModel() {

    private val _surveyListState = MutableStateFlow(SurveyListState())
    val surveyListState: StateFlow<SurveyListState> = _surveyListState

    private val _formState = MutableStateFlow(DynamicFormState())
    val formState: StateFlow<DynamicFormState> = _formState

    fun loadList() {
        viewModelScope.launch {
            _surveyListState.value = _surveyListState.value.copy(isLoading = true)
            val surveys = repository.getAllSurveys()
            val records = repository.getAllSpeciesRecords()
            _surveyListState.value = SurveyListState(
                surveys = surveys,
                speciesRecords = records,
                isLoading = false
            )
        }
    }

    fun loadTemplate(category: String) {
        viewModelScope.launch {
            _formState.value = _formState.value.copy(isLoading = true)
            val fields = repository.getTemplate(category)
            _formState.value = DynamicFormState(
                fields = fields,
                fieldValues = fields.associate { it.fieldId to "" },
                isLoading = false
            )
        }
    }

    fun updateFieldValue(fieldId: String, value: String) {
        val current = _formState.value.fieldValues.toMutableMap()
        current[fieldId] = value
        _formState.value = _formState.value.copy(fieldValues = current)
    }

    fun submitSpeciesRecord(
        category: String,
        commonName: String,
        scientificName: String,
        count: Int,
        microHabitat: String
    ) {
        viewModelScope.launch {
            val record = SpeciesRecordEntity(
                surveyId = null,
                category = category,
                commonName = commonName,
                scientificName = scientificName,
                count = count,
                microHabitat = microHabitat
            )
            repository.saveSpeciesRecord(record, _formState.value.fieldValues)
            _formState.value = _formState.value.copy(saved = true)
            loadList()
        }
    }
}