package com.example.spindecisionwheel

import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import com.example.spindecisionwheel.ui.navigation.AppNavHost
import com.example.spindecisionwheel.ui.theme.SpinDecisionWheelTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val systemBackground = ContextCompat.getColor(this, R.color.midnight_background)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(systemBackground),
            navigationBarStyle = SystemBarStyle.dark(systemBackground),
        )
        setContent {
            SpinDecisionWheelTheme {
                AppNavHost()
            }
        }
    }
}
