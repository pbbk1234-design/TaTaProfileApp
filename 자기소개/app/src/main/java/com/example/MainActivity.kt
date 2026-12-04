package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.ProfileRepository
import com.example.ui.SelfIntroRoute
import com.example.ui.SelfIntroViewModel
import com.example.ui.SelfIntroViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Room 데이터베이스와 Repository를 초기화합니다.
    val database = AppDatabase.getDatabase(applicationContext)
    val repository = ProfileRepository(database.profileDao())
    val factory = SelfIntroViewModelFactory(repository)

    setContent {
      MyApplicationTheme {
        val viewModel: SelfIntroViewModel = viewModel(factory = factory)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          contentWindowInsets = WindowInsets.safeDrawing,
        ) { innerPadding ->
          SelfIntroRoute(
            uiState = uiState,
            onSelectProfile = viewModel::selectProfile,
            onSaveNewProfile = viewModel::saveNewProfile,
            onUpdateProfile = viewModel::updateProfile,
            onDeleteProfile = viewModel::deleteProfile,
            onRestoreDefault = viewModel::restoreDefaultProfile,
            modifier = Modifier.padding(innerPadding),
          )
        }
      }
    }
  }
}
