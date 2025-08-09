package com.example.eclassrecord.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.eclassrecord.repository.StudentRepository
import com.example.eclassrecord.room.*
import com.example.eclassrecord.viewmodel.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


enum class AppScreen {
    MAIN_NAVIGATION,
    SETUP,
    STUDENT_MANAGEMENT,
    SCORE_INPUT,
    GRADE_COMPUTATION,
    REPORTS,
    SETTINGS
}

enum class SetupTab {
    SECTIONS,
    SUBJECTS,
    ASSIGNMENTS
}

@Composable
fun SetupFlowScreen(
    setupViewModel: SetupViewModel,
    onSetupComplete: () -> Unit
) {
    var currentScreen by remember { mutableStateOf(AppScreen.MAIN_NAVIGATION) }

    // Initialize database and repository for all screens
    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)
    val repository = StudentRepository(database.studentDao(), database)

    // Create ViewModels for different features
    val studentFactory = StudentViewModelFactory(repository)
    val studentViewModel: StudentViewModel = viewModel(factory = studentFactory)

    when (currentScreen) {
        AppScreen.MAIN_NAVIGATION -> {
            MainNavigationScreen(
                onSetupClick = { currentScreen = AppScreen.SETUP },
                onStudentManagementClick = { currentScreen = AppScreen.STUDENT_MANAGEMENT },
                onScoreInputClick = { currentScreen = AppScreen.SCORE_INPUT },
                onGradeComputationClick = { currentScreen = AppScreen.GRADE_COMPUTATION },
                onReportsClick = { currentScreen = AppScreen.REPORTS },
                onSettingsClick = { currentScreen = AppScreen.SETTINGS }
            )
        }

        AppScreen.SETUP -> {
            SetupScreen(
                setupViewModel = setupViewModel,
                onBackClick = { currentScreen = AppScreen.MAIN_NAVIGATION },
                onSetupComplete = {
                    currentScreen = AppScreen.MAIN_NAVIGATION
                    onSetupComplete()
                }
            )
        }

        AppScreen.STUDENT_MANAGEMENT -> {
            // Direct call to StudentManagementScreen from separate file
            StudentManagementScreen(
                studentViewModel = studentViewModel,
                onBackClick = { currentScreen = AppScreen.MAIN_NAVIGATION }
            )
        }

        AppScreen.SCORE_INPUT -> {
            ScoreInputScreen(
                repository = repository,
                onBackClick = { currentScreen = AppScreen.MAIN_NAVIGATION }
            )
        }

        AppScreen.GRADE_COMPUTATION -> {
            GradeComputationScreen(
                repository = repository,
                onBackClick = { currentScreen = AppScreen.MAIN_NAVIGATION }
            )
        }

        AppScreen.REPORTS -> {
            ReportsScreen(
                repository = repository,
                onBackClick = { currentScreen = AppScreen.MAIN_NAVIGATION }
            )
        }

        AppScreen.SETTINGS -> {
            SettingsScreen(
                repository = repository,
                onBackClick = { currentScreen = AppScreen.MAIN_NAVIGATION }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(
    setupViewModel: SetupViewModel,
    onBackClick: () -> Unit,
    onSetupComplete: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(SetupTab.SECTIONS) }

    // Initialize repository
    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)
    val repository = StudentRepository(database.studentDao(), database)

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
                text = "Setup",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tab Navigation
        TabRow(selectedTabIndex = selectedTab.ordinal) {
            Tab(
                selected = selectedTab == SetupTab.SECTIONS,
                onClick = { selectedTab = SetupTab.SECTIONS },
                text = { Text("Sections") }
            )
            Tab(
                selected = selectedTab == SetupTab.SUBJECTS,
                onClick = { selectedTab = SetupTab.SUBJECTS },
                text = { Text("Subjects") }
            )
            Tab(
                selected = selectedTab == SetupTab.ASSIGNMENTS,
                onClick = { selectedTab = SetupTab.ASSIGNMENTS },
                text = { Text("Assignments") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tab Content
        when (selectedTab) {
            SetupTab.SECTIONS -> {
                SectionsTab(repository = repository)
            }
            SetupTab.SUBJECTS -> {
                SubjectsTab(repository = repository)
            }
            SetupTab.ASSIGNMENTS -> {
                AssignmentsTab(repository = repository)
            }
        }
    }
}

@Composable
fun SectionsTab(repository: StudentRepository) {
    var sectionName by remember { mutableStateOf("") }
    var sections by remember { mutableStateOf<List<Section>>(emptyList()) }

    LaunchedEffect(Unit) {
        repository.getAllSections().collect { sectionList ->
            sections = sectionList
        }
    }

    Column {
        // Add Section Form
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
                    text = "Add New Section",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = sectionName,
                    onValueChange = { sectionName = it },
                    label = { Text("Section Name (e.g., Grade 8 - Einstein)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        if (sectionName.isNotBlank()) {
                            CoroutineScope(Dispatchers.IO).launch {
                                repository.insertSection(Section(sectionName = sectionName.trim()))
                                sectionName = ""
                            }
                        }
                    },
                    enabled = sectionName.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add Section")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Sections List
        Text(
            text = "Created Sections (${sections.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(sections) { section ->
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
                        Text(
                            text = "📚 ${section.sectionName}",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectsTab(repository: StudentRepository) {
    var subjectName by remember { mutableStateOf("") }
    var subjects by remember { mutableStateOf<List<Subject>>(emptyList()) }

    LaunchedEffect(Unit) {
        repository.getAllSubjects().collect { subjectList ->
            subjects = subjectList
        }
    }

    Column {
        // Add Subject Form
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
                    text = "Add New Subject",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = subjectName,
                    onValueChange = { subjectName = it },
                    label = { Text("Subject Name (e.g., Mathematics, English)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        if (subjectName.isNotBlank()) {
                            CoroutineScope(Dispatchers.IO).launch {
                                repository.insertSubject(Subject(subjectName = subjectName.trim()))
                                subjectName = ""
                            }
                        }
                    },
                    enabled = subjectName.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add Subject")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Subjects List
        Text(
            text = "Created Subjects (${subjects.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(subjects) { subject ->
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
                        Text(
                            text = "📖 ${subject.subjectName}",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentsTab(repository: StudentRepository) {
    var sections by remember { mutableStateOf<List<Section>>(emptyList()) }
    var subjects by remember { mutableStateOf<List<Subject>>(emptyList()) }
    var assignments by remember { mutableStateOf<List<SectionSubjectAssignment>>(emptyList()) }
    var selectedSection by remember { mutableStateOf<Section?>(null) }
    var selectedSubject by remember { mutableStateOf<Subject?>(null) }
    var sectionExpanded by remember { mutableStateOf(false) }
    var subjectExpanded by remember { mutableStateOf(false) }
    var showSuccessMessage by remember { mutableStateOf(false) }

    // Load sections
    LaunchedEffect(Unit) {
        repository.getAllSections().collect { sectionList ->
            sections = sectionList
        }
    }

    // Load subjects
    LaunchedEffect(Unit) {
        repository.getAllSubjects().collect { subjectList ->
            subjects = subjectList
        }
    }

    // Load assignments - This was missing the proper Flow collection!
    LaunchedEffect(Unit) {
        repository.getAllAssignments().collect { assignmentList ->
            assignments = assignmentList
        }
    }

    Column {
        // Assignment Form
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
                    text = "Assign Subject to Section",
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
                        if (sections.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("No sections available", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)) },
                                onClick = { }
                            )
                        } else {
                            sections.forEach { section ->
                                DropdownMenuItem(
                                    text = { Text(section.sectionName) },
                                    onClick = {
                                        selectedSection = section
                                        sectionExpanded = false
                                    }
                                )
                            }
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
                        if (subjects.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("No subjects available", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)) },
                                onClick = { }
                            )
                        } else {
                            subjects.forEach { subject ->
                                DropdownMenuItem(
                                    text = { Text(subject.subjectName) },
                                    onClick = {
                                        selectedSubject = subject
                                        subjectExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Success message
                if (showSuccessMessage) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "✅ Assignment created successfully!",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(3000)
                        showSuccessMessage = false
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }

                Button(
                    onClick = {
                        if (selectedSection != null && selectedSubject != null) {
                            CoroutineScope(Dispatchers.IO).launch {
                                try {
                                    val isAlreadyAssigned = repository.isSubjectAssignedToSection(
                                        selectedSection!!.id, selectedSubject!!.id
                                    )

                                    if (!isAlreadyAssigned) {
                                        repository.assignSubjectToSection(selectedSubject!!.id, selectedSection!!.id)

                                        // Switch to main thread to update UI
                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                            showSuccessMessage = true
                                            selectedSection = null
                                            selectedSubject = null
                                        }
                                    } else {
                                        // Subject already assigned - show message
                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                            // Could show error message here
                                        }
                                    }
                                } catch (e: Exception) {
                                    // Handle error
                                    e.printStackTrace()
                                }
                            }
                        }
                    },
                    enabled = selectedSection != null && selectedSubject != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Assign Subject to Section")
                }

                // Helper text
                if (sections.isEmpty() || subjects.isEmpty()) {
                    Text(
                        text = "💡 Create sections and subjects first before making assignments",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Current Assignments List
        Text(
            text = "Current Assignments (${assignments.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (assignments.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text(
                    text = "📋 No assignments yet. Create sections and subjects, then assign them.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(assignments) { assignment ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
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
                                    text = "📚 ${assignment.sectionName}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "📖 ${assignment.subjectName}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
// Placeholder screens - we'll implement these later
@Composable
fun ScoreInputScreen(
    repository: StudentRepository,
    onBackClick: () -> Unit
) {
    // Import the new complete ScoreInputScreen
    com.example.eclassrecord.ui.screens.ScoreInputScreen(
        repository = repository,
        onBackClick = onBackClick
    )
}

@Composable
fun GradeComputationScreen(
    repository: StudentRepository,
    onBackClick: () -> Unit
) {
    PlaceholderScreen(
        title = "Grade Computation",
        description = "Calculate quarterly and final grades",
        onBackClick = onBackClick
    )
}

@Composable
fun ReportsScreen(
    repository: StudentRepository,
    onBackClick: () -> Unit
) {
    PlaceholderScreen(
        title = "Reports",
        description = "View class summaries and reports",
        onBackClick = onBackClick
    )
}

@Composable
fun SettingsScreen(
    repository: StudentRepository,
    onBackClick: () -> Unit
) {
    PlaceholderScreen(
        title = "Settings",
        description = "App settings and data management",
        onBackClick = onBackClick
    )
}

// Temporary placeholder for screens we haven't built yet
@Composable
fun PlaceholderScreen(
    title: String,
    description: String,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(
            onClick = onBackClick
        ) {
            Text("← Back")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = "🚧 This screen is under construction!",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 24.dp)
        )
    }
}