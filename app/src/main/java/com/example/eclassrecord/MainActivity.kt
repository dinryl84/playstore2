package com.example.eclassrecord

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.eclassrecord.repository.StudentRepository
import com.example.eclassrecord.room.AppDatabase
import com.example.eclassrecord.ui.screens.SetupFlowScreen
import com.example.eclassrecord.ui.theme.EclassrecordTheme
import com.example.eclassrecord.viewmodel.SetupViewModel
import com.example.eclassrecord.viewmodel.SetupViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Step 1: Initialize database
        val database = AppDatabase.getDatabase(applicationContext)

        // Step 2: Create repository
        val repository = StudentRepository(database.studentDao(), database)

        // Step 3: Create setup factory
        val setupFactory = SetupViewModelFactory(repository)

        setContent {
            EclassrecordTheme {
                // Step 4: Get setup viewModel
                val setupViewModel: SetupViewModel = viewModel(factory = setupFactory)

                // Step 5: Show setup flow (this will handle everything)
                SetupFlowScreen(
                    setupViewModel = setupViewModel,
                    onSetupComplete = {
                        // This callback is called when setup is complete
                        // The SetupFlowScreen handles showing the main app
                    }
                )
            }
        }
    }
}