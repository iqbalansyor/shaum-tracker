package com.iqbalansyori.shaum

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.iqbalansyori.shaum.presentation.navigation.ShaumNavHost
import com.iqbalansyori.shaum.presentation.theme.ShaumTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShaumTheme {
                val navController = rememberNavController()
                ShaumNavHost(navController = navController)
            }
        }
    }
}
