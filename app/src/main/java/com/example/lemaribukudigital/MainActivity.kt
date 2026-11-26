package com.example.lemaribukudigital

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.lemaribukudigital.ui.navigation.AppNavHost
import com.example.lemaribukudigital.ui.theme.LemariBukuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Edge-to-edge: konten melebar sampai status bar & navigation bar
        enableEdgeToEdge()
        setContent {
            LemariBukuTheme {
                AppNavHost()
            }
        }
    }
}
