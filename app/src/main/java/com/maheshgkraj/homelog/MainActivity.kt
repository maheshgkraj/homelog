package com.maheshgkraj.homelog
import android.os.Bundle
import androidx.activity.ComponentActivity; androidx.activity.compose.setContent; androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme; androidx.lifecycle.viewmodel.compose.viewModel
import com.maheshgkraj.homelog.ui.DashboardScreen
class MainActivity : ComponentActivity() { override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); enableEdgeToEdge(); setContent { MaterialTheme { DashboardScreen(viewModel()) } } } }
