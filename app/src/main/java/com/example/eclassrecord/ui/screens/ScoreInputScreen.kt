package com.example.eclassrecord.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.eclassrecord.repository.StudentRepository
import com.example.eclassrecord.room.*
import kotlinx.coroutines.launch

enum class ScoreInputTab {
    SELECT_CLASS,
    MANAGE_ASSESSMENTS,
    INPUT_SCORES
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreInputScreen(
    repository: StudentRepository,
    onBackClick: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(ScoreInputTab.SELECT_CLASS) }
    var selectedSection by remember { mutableStateOf<Section?>(null) }
    var selectedSubject by remember { mutableStateOf<Subject?>(null) }
    var selectedQuarter by remember { mutableStateOf(1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header with Back Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onBackClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text("← Back")
            }

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = "Score Input",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tab Navigation
        TabRow(selectedTabIndex = selectedTab.ordinal) {
            Tab(
                selected = selectedTab == ScoreInputTab.SELECT_CLASS,
                onClick = { selectedTab = ScoreInputTab.SELECT_CLASS },
                text = { Text("Select Class") }
            )
            Tab(
                selected = selectedTab == ScoreInputTab.MANAGE_ASSESSMENTS,
                onClick = { selectedTab = ScoreInputTab.MANAGE_ASSESSMENTS },
                text = { Text("Assessments") },
                enabled = selectedSection != null && selectedSubject != null
            )
            Tab(
                selected = selectedTab == ScoreInputTab.INPUT_SCORES,
                onClick = { selectedTab = ScoreInputTab.INPUT_SCORES },
                text = { Text("Input Scores") },
                enabled = selectedSection != null && selectedSubject != null
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tab Content
        when (selectedTab) {
            ScoreInputTab.SELECT_CLASS -> {
                SelectClassTab(
                    repository = repository,
                    selectedSection = selectedSection,
                    selectedSubject = selectedSubject,
                    selectedQuarter = selectedQuarter,
                    onSectionSelected = { selectedSection = it },
                    onSubjectSelected = { selectedSubject = it },
                    onQuarterSelected = { selectedQuarter = it },
                    onContinue = { selectedTab = ScoreInputTab.MANAGE_ASSESSMENTS }
                )
            }
            ScoreInputTab.MANAGE_ASSESSMENTS -> {
                ManageAssessmentsTab(
                    repository = repository,
                    section = selectedSection!!,
                    subject = selectedSubject!!,
                    quarter = selectedQuarter
                )
            }
            ScoreInputTab.INPUT_SCORES -> {
                InputScoresTab(
                    repository = repository,
                    section = selectedSection!!,
                    subject = selectedSubject!!,
                    quarter = selectedQuarter
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectClassTab(
    repository: StudentRepository,
    selectedSection: Section?,
    selectedSubject: Subject?,
    selectedQuarter: Int,
    onSectionSelected: (Section?) -> Unit,
    onSubjectSelected: (Subject?) -> Unit,
    onQuarterSelected: (Int) -> Unit,
    onContinue: () -> Unit
) {
    var sections by remember { mutableStateOf<List<Section>>(emptyList()) }
    var subjects by remember { mutableStateOf<List<Subject>>(emptyList()) }
    var sectionExpanded by remember { mutableStateOf(false) }
    var subjectExpanded by remember { mutableStateOf(false) }
    var quarterExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        repository.getAllSections().collect { sectionList ->
            sections = sectionList
        }
    }

    LaunchedEffect(Unit) {
        repository.getAllSubjects().collect { subjectList ->
            subjects = subjectList
        }
    }

    Column {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Select Class and Quarter",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Section Dropdown
                ExposedDropdownMenuBox(
                    expanded = sectionExpanded,
                    onExpandedChange = { sectionExpanded = !sectionExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedSection?.sectionName ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Section") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sectionExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = sectionExpanded,
                        onDismissRequest = { sectionExpanded = false }
                    ) {
                        sections.forEach { section ->
                            DropdownMenuItem(
                                text = { Text(section.sectionName) },
                                onClick = {
                                    onSectionSelected(section)
                                    sectionExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Subject Dropdown
                ExposedDropdownMenuBox(
                    expanded = subjectExpanded,
                    onExpandedChange = { subjectExpanded = !subjectExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedSubject?.subjectName ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Subject") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = subjectExpanded,
                        onDismissRequest = { subjectExpanded = false }
                    ) {
                        subjects.forEach { subject ->
                            DropdownMenuItem(
                                text = { Text(subject.subjectName) },
                                onClick = {
                                    onSubjectSelected(subject)
                                    subjectExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Quarter Dropdown
                ExposedDropdownMenuBox(
                    expanded = quarterExpanded,
                    onExpandedChange = { quarterExpanded = !quarterExpanded }
                ) {
                    OutlinedTextField(
                        value = "Quarter $selectedQuarter",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Quarter") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = quarterExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = quarterExpanded,
                        onDismissRequest = { quarterExpanded = false }
                    ) {
                        (1..4).forEach { quarter ->
                            DropdownMenuItem(
                                text = { Text("Quarter $quarter") },
                                onClick = {
                                    onQuarterSelected(quarter)
                                    quarterExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onContinue,
                    enabled = selectedSection != null && selectedSubject != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Continue to Assessments")
                }
            }
        }

        if (selectedSection != null && selectedSubject != null) {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Selected Class",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Section: ${selectedSection.sectionName}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Subject: ${selectedSubject.subjectName}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Quarter: $selectedQuarter",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun ManageAssessmentsTab(
    repository: StudentRepository,
    section: Section,
    subject: Subject,
    quarter: Int
) {
    var writtenWorks by remember { mutableStateOf<List<WrittenWork>>(emptyList()) }
    var performanceTasks by remember { mutableStateOf<List<PerformanceTask>>(emptyList()) }
    var exams by remember { mutableStateOf<List<Exam>>(emptyList()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedAssessmentType by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(section.id, subject.id, quarter) {
        // Load assessments for this section, subject, and quarter
        writtenWorks = repository.getWrittenWorksBySection(section.id)
            .filter { it.subjectId == subject.id && it.quarter == quarter }
        performanceTasks = repository.getPerformanceTasksBySectionSubjectAndQuarter(section.id, subject.id, quarter)
        exams = listOfNotNull(repository.getExamBySectionSubjectAndQuarter(section.id, subject.id, quarter))
    }

    Column {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Manage Assessments",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${section.sectionName} - ${subject.subjectName} (Q$quarter)",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            selectedAssessmentType = "WRITTEN_WORK"
                            showAddDialog = true
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Add WW")
                    }
                    Button(
                        onClick = {
                            selectedAssessmentType = "PERFORMANCE_TASK"
                            showAddDialog = true
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Add PT")
                    }
                    Button(
                        onClick = {
                            selectedAssessmentType = "EXAM"
                            showAddDialog = true
                        },
                        modifier = Modifier.weight(1f),
                        enabled = exams.isEmpty() // Only one exam per quarter
                    ) {
                        Text("Add Exam")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Assessment Lists
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Written Works
            if (writtenWorks.isNotEmpty()) {
                item {
                    Text(
                        text = "Written Works (${writtenWorks.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(writtenWorks) { ww ->
                    AssessmentCard(
                        title = ww.title,
                        totalScore = ww.totalScore,
                        type = "WW"
                    )
                }
            }

            // Performance Tasks
            if (performanceTasks.isNotEmpty()) {
                item {
                    Text(
                        text = "Performance Tasks (${performanceTasks.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(performanceTasks) { pt ->
                    AssessmentCard(
                        title = pt.title,
                        totalScore = pt.totalScore,
                        type = "PT"
                    )
                }
            }

            // Exams
            if (exams.isNotEmpty()) {
                item {
                    Text(
                        text = "Exams (${exams.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(exams) { exam ->
                    AssessmentCard(
                        title = exam.title,
                        totalScore = exam.totalScore,
                        type = "EXAM"
                    )
                }
            }

            if (writtenWorks.isEmpty() && performanceTasks.isEmpty() && exams.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Text(
                            text = "📋 No assessments created yet. Use the buttons above to add assessments.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddAssessmentDialog(
            assessmentType = selectedAssessmentType,
            onDismiss = { showAddDialog = false },
            onAdd = { title, totalScore ->
                coroutineScope.launch {
                    when (selectedAssessmentType) {
                        "WRITTEN_WORK" -> {
                            repository.insertWrittenWork(
                                WrittenWork(
                                    sectionId = section.id,
                                    subjectId = subject.id,
                                    title = title,
                                    totalScore = totalScore,
                                    quarter = quarter
                                )
                            )
                            // Refresh list
                            writtenWorks = repository.getWrittenWorksBySection(section.id)
                                .filter { it.subjectId == subject.id && it.quarter == quarter }
                        }
                        "PERFORMANCE_TASK" -> {
                            repository.insertPerformanceTask(
                                PerformanceTask(
                                    sectionId = section.id,
                                    subjectId = subject.id,
                                    title = title,
                                    totalScore = totalScore,
                                    quarter = quarter
                                )
                            )
                            performanceTasks = repository.getPerformanceTasksBySectionSubjectAndQuarter(section.id, subject.id, quarter)
                        }
                        "EXAM" -> {
                            repository.insertExam(
                                Exam(
                                    sectionId = section.id,
                                    subjectId = subject.id,
                                    title = title,
                                    totalScore = totalScore,
                                    quarter = quarter
                                )
                            )
                            exams = listOfNotNull(repository.getExamBySectionSubjectAndQuarter(section.id, subject.id, quarter))
                        }
                    }
                    showAddDialog = false
                }
            }
        )
    }
}

@Composable
fun AssessmentCard(
    title: String,
    totalScore: Int,
    type: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Total Score: $totalScore",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = when (type) {
                        "WW" -> MaterialTheme.colorScheme.primaryContainer
                        "PT" -> MaterialTheme.colorScheme.secondaryContainer
                        else -> MaterialTheme.colorScheme.tertiaryContainer
                    }
                )
            ) {
                Text(
                    text = type,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun AddAssessmentDialog(
    assessmentType: String,
    onDismiss: () -> Unit,
    onAdd: (String, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var totalScore by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Add ${when(assessmentType) {
                "WRITTEN_WORK" -> "Written Work"
                "PERFORMANCE_TASK" -> "Performance Task"
                else -> "Exam"
            }}")
        },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Assessment Title") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = totalScore,
                    onValueChange = { totalScore = it },
                    label = { Text("Total Score") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val score = totalScore.toIntOrNull()
                    if (title.isNotBlank() && score != null && score > 0) {
                        onAdd(title.trim(), score)
                    }
                },
                enabled = title.isNotBlank() && totalScore.toIntOrNull() != null && totalScore.toIntOrNull()!! > 0
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun InputScoresTab(
    repository: StudentRepository,
    section: Section,
    subject: Subject,
    quarter: Int
) {
    var students by remember { mutableStateOf<List<Student>>(emptyList()) }
    var writtenWorks by remember { mutableStateOf<List<WrittenWork>>(emptyList()) }
    var performanceTasks by remember { mutableStateOf<List<PerformanceTask>>(emptyList()) }
    var exams by remember { mutableStateOf<List<Exam>>(emptyList()) }

    LaunchedEffect(section.id, subject.id, quarter) {
        repository.getStudentsBySection(section.id).collect { studentList ->
            students = studentList
        }

        writtenWorks = repository.getWrittenWorksBySection(section.id)
            .filter { it.subjectId == subject.id && it.quarter == quarter }
        performanceTasks = repository.getPerformanceTasksBySectionSubjectAndQuarter(section.id, subject.id, quarter)
        exams = listOfNotNull(repository.getExamBySectionSubjectAndQuarter(section.id, subject.id, quarter))
    }

    val hasAssessments = writtenWorks.isNotEmpty() || performanceTasks.isNotEmpty() || exams.isNotEmpty()

    Column {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Input Scores",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${section.sectionName} - ${subject.subjectName} (Q$quarter)",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Students: ${students.size}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (!hasAssessments) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text(
                    text = "⚠️ No assessments created yet. Go to the 'Assessments' tab to create assessments first.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp),
                    textAlign = TextAlign.Center
                )
            }
        } else if (students.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text(
                    text = "⚠️ No students found in this section. Add students first in the 'Students' feature.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Text(
                text = "Score input interface will be implemented in the next update",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}