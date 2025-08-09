package com.example.eclassrecord.ui.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.eclassrecord.room.Section
import com.example.eclassrecord.room.Student
import com.example.eclassrecord.viewmodel.StudentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentScreen(viewModel: StudentViewModel, sections: List<Section>) {
    val students by viewModel.students.collectAsState()
    var studentName by remember { mutableStateOf("") }
    var lrn by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var selectedSection by remember { mutableStateOf<Section?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var genderExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(16.dp)) {

        // Student Name Field
        OutlinedTextField(
            value = studentName,
            onValueChange = { studentName = it },
            label = { Text("Student Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // LRN Field
        OutlinedTextField(
            value = lrn,
            onValueChange = { lrn = it },
            label = { Text("LRN (Learner Reference Number)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Gender Dropdown
        ExposedDropdownMenuBox(
            expanded = genderExpanded,
            onExpandedChange = { genderExpanded = !genderExpanded }
        ) {
            OutlinedTextField(
                value = gender,
                onValueChange = {},
                readOnly = true,
                label = { Text("Gender") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = genderExpanded,
                onDismissRequest = { genderExpanded = false }
            ) {
                listOf("Male", "Female").forEach { genderOption ->
                    DropdownMenuItem(
                        text = { Text(genderOption) },
                        onClick = {
                            gender = genderOption
                            genderExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Section Dropdown (USER-FRIENDLY!)
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedSection?.sectionName ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Select Section") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                sections.forEach { section ->
                    DropdownMenuItem(
                        text = { Text(section.sectionName) },
                        onClick = {
                            selectedSection = section
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Add Student Button
        Button(
            onClick = {
                if (studentName.isNotBlank() && lrn.isNotBlank() && selectedSection != null) {
                    viewModel.addStudent(
                        Student(
                            studentName = studentName,
                            lrn = lrn,
                            gender = gender,
                            sectionId = selectedSection!!.id
                        )
                    )
                    // Clear fields after adding
                    studentName = ""
                    lrn = ""
                    gender = ""
                    selectedSection = null
                }
            },
            enabled = studentName.isNotBlank() && lrn.isNotBlank() && selectedSection != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Student")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Students List
        LazyColumn {
            items(students) { student ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = student.studentName,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "LRN: ${student.lrn}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Gender: ${student.gender}",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        // Show section NAME instead of ID
                        val sectionName = sections.find { it.id == student.sectionId }?.sectionName ?: "Unknown Section"
                        Text(
                            text = "Section: $sectionName",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}