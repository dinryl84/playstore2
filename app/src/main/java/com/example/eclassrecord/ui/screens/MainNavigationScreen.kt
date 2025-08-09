package com.example.eclassrecord.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color

data class NavigationItem(
    val title: String,
    val description: String,
    val icon: String,
    val color: Color,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNavigationScreen(
    onSetupClick: () -> Unit,
    onStudentManagementClick: () -> Unit,
    onScoreInputClick: () -> Unit,
    onGradeComputationClick: () -> Unit,
    onReportsClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val navigationItems = listOf(
        NavigationItem(
            title = "Setup",
            description = "Create sections, subjects, and assign them",
            icon = "⚙️",
            color = MaterialTheme.colorScheme.primaryContainer
        ) { onSetupClick() },

        NavigationItem(
            title = "Students",
            description = "Add and manage students in sections",
            icon = "👥",
            color = MaterialTheme.colorScheme.secondaryContainer
        ) { onStudentManagementClick() },

        NavigationItem(
            title = "Score Input",
            description = "Input scores for WW, PT, and Exams",
            icon = "📝",
            color = MaterialTheme.colorScheme.tertiaryContainer
        ) { onScoreInputClick() },

        NavigationItem(
            title = "Grade Computation",
            description = "Calculate quarterly and final grades",
            icon = "🧮",
            color = MaterialTheme.colorScheme.errorContainer
        ) { onGradeComputationClick() },

        NavigationItem(
            title = "Reports",
            description = "View class summaries and student reports",
            icon = "📊",
            color = MaterialTheme.colorScheme.surfaceVariant
        ) { onReportsClick() },

        NavigationItem(
            title = "Settings",
            description = "App settings and data management",
            icon = "⚙️",
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
        ) { onSettingsClick() }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // App Title
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "📚",
                    style = MaterialTheme.typography.displayLarge
                )
                Text(
                    text = "eClass Record",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "DepEd Grading System",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Navigation Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(navigationItems) { item ->
                NavigationCard(item = item)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationCard(item: NavigationItem) {
    Card(
        onClick = item.onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        colors = CardDefaults.cardColors(
            containerColor = item.color
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = item.icon,
                style = MaterialTheme.typography.displayMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}