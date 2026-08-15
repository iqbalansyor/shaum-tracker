package com.iqbalansyori.shaum

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import com.iqbalansyori.shaum.presentation.theme.ShaumColors
import com.iqbalansyori.shaum.presentation.theme.ShaumTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShaumTheme {
                Surface(color = ShaumColors.Background) {}
            }
        }
    }
}
