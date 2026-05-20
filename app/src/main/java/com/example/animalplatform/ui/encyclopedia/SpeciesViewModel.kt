package com.example.animalplatform.ui.encyclopedia

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animalplatform.data.local.entity.SpeciesEntity
import com.example.animalplatform.data.repository.SpeciesRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SpeciesViewModel(private val repository: SpeciesRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _speciesList = MutableStateFlow<List<SpeciesEntity>>(emptyList())
    
    val filteredSpecies: StateFlow<List<SpeciesEntity>> = combine(_speciesList, _searchQuery) { list, query ->
        if (query.isEmpty()) {
            list
        } else {
            list.filter { 
                it.commonName.contains(query, ignoreCase = true) || 
                it.scientificName.contains(query, ignoreCase = true) 
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _selectedSpecies = MutableStateFlow<SpeciesEntity?>(null)
    val selectedSpecies: StateFlow<SpeciesEntity?> = _selectedSpecies.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadSpecies()
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun loadSpecies() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getAllSpecies()
                .catch { /* handle error */ }
                .collect { list ->
                    // Auto refresh from remote if local is empty
                    if (list.isEmpty()) {
                        repository.refreshSpecies()
                    }
                    _speciesList.value = list
                    _isLoading.value = false
                }
        }
    }

    fun loadSpeciesById(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            val species = repository.getSpeciesById(id)
            _selectedSpecies.value = species
            _isLoading.value = false
        }
    }
}
