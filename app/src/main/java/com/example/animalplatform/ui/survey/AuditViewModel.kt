package com.example.animalplatform.ui.survey

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animalplatform.data.local.entity.SpeciesRecordEntity
import com.example.animalplatform.data.repository.AuditRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuditViewModel(private val repository: AuditRepository) : ViewModel() {

    private val _pendingRecords = MutableStateFlow<List<SpeciesRecordEntity>>(emptyList())
    val pendingRecords: StateFlow<List<SpeciesRecordEntity>> = _pendingRecords.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _auditSuccess = MutableStateFlow(false)
    val auditSuccess: StateFlow<Boolean> = _auditSuccess.asStateFlow()

    init {
        loadPendingRecords()
    }

    fun loadPendingRecords() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getPendingRecords().collect {
                _pendingRecords.value = it
                _isLoading.value = false
            }
        }
    }

    fun submitAudit(recordId: Long, auditorId: Long, isApproved: Boolean, feedback: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.auditRecord(recordId, auditorId, isApproved, feedback)
            _auditSuccess.value = true
            _isLoading.value = false
        }
    }
    
    fun resetAuditSuccess() {
        _auditSuccess.value = false
    }
}
