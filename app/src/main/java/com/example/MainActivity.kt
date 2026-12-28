package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MarchApp
import com.example.ui.theme.MarchTacticoTheme
import com.example.viewmodel.MarchViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val marchViewModel: MarchViewModel = viewModel()
            val prefs by marchViewModel.preferences.collectAsStateWithLifecycle()
            MarchTacticoTheme(darkTheme = prefs.darkMode) {
                MarchApp(viewModel = marchViewModel)
            }
        }
    }
}
