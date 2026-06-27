package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.BlinkRepository
import com.example.ui.BlinkApp
import com.example.ui.BlinkViewModel
import com.example.ui.BlinkViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Initialize database and repository
    val database = AppDatabase.getDatabase(this)
    val repository = BlinkRepository(database.blinkDao())

    setContent {
      MyApplicationTheme {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background
        ) {
          // Initialize ViewModel using Factory
          val viewModel: BlinkViewModel = viewModel(
            factory = BlinkViewModelFactory(repository)
          )
          BlinkApp(viewModel = viewModel)
        }
      }
    }
  }
}
