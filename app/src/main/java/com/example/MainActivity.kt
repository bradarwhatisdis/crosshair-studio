package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.ui.screens.MainDashboard
import com.example.ui.screens.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initializing the Android ViewModel with standard native providers
        val viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        
        // Request edge-to-edge drawing
        enableEdgeToEdge()
        
        setContent {
            MainDashboard(viewModel = viewModel)
        }
    }
}
