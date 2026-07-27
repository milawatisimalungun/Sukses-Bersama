package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.MainScreen
import com.example.ui.theme.SuksesBersamaTheme
import com.example.ui.viewmodel.KoperasiViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: KoperasiViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SuksesBersamaTheme {
                MainScreen(viewModel = viewModel)
            }
        }
    }
}

