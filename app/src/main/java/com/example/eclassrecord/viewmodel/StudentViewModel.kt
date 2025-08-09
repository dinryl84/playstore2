package com.example.eclassrecord.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eclassrecord.repository.StudentRepository
import com.example.eclassrecord.room.Student
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


class StudentViewModel(private val repository: StudentRepository) : ViewModel() {

    val students: StateFlow<List<Student>> = repository
        .getAllStudents()
        .map { it } // You can sort or filter here
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun addStudent(student: Student) {
        viewModelScope.launch {
            try {
                repository.insert(student)
                println("Student added successfully!") // This will show in Logcat
            } catch (e: Exception) {
                println("FAILED TO ADD STUDENT: ${e.message}") // This will show the error
                e.printStackTrace() // Shows full error details
            }
        }
    }
}
