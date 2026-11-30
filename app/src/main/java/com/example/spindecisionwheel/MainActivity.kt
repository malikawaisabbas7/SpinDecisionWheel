package com.example.spindecisionwheel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import com.example.spindecisionwheel.ui.navigation.AppNavHost
import com.example.spindecisionwheel.ui.theme.SpinDecisionWheelTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(0),
            navigationBarStyle = SystemBarStyle.dark(0x80121321.toInt()),
        )
        setContent {
            SpinDecisionWheelTheme {
                AppNavHost()
            }
        }
    }
}
