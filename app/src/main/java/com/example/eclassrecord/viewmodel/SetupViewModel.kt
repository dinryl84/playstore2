package com.example.eclassrecord.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.eclassrecord.repository.StudentRepository
import com.example.eclassrecord.room.Section
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SetupViewModel(private val repository: StudentRepository) : ViewModel() {

    private val _setupState = MutableStateFlow(SetupState.CHECKING)
    val setupState: StateFlow<SetupState> = _setupState

    private val _sections = MutableStateFlow<List<Section>>(emptyList())
    val sections: StateFlow<List<Section>> = _sections

    init {
        checkSetupStatus()
    }

    private fun checkSetupStatus() {
        viewModelScope.launch {
            try {
                val existingSections = repository.getAllSections().first()
                _sections.value = existingSections

                _setupState.value = if (existingSections.isEmpty()) {
                    SetupState.NEEDS_SECTIONS
                } else {
                    SetupState.COMPLETE
                }
            } catch (e: Exception) {
                _setupState.value = SetupState.ERROR
            }
        }
    }

    fun addSection(sectionName: String) {
        if (sectionName.isBlank()) return

        viewModelScope.launch {
            try {
                val section = Section(sectionName = sectionName.trim())
                repository.insertSection(section)
                checkSetupStatus() // Refresh the state
            } catch (e: Exception) {
                _setupState.value = SetupState.ERROR
            }
        }
    }

    fun completeSetup() {
        _setupState.value = SetupState.COMPLETE
    }
}

enum class SetupState {
    CHECKING,
    NEEDS_SECTIONS,
    COMPLETE,
    ERROR
}

class SetupViewModelFactory(private val repository: StudentRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SetupViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SetupViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}