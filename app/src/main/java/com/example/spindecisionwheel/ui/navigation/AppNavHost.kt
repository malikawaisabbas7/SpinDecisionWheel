package com.example.spindecisionwheel.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.spindecisionwheel.ui.editor.WheelEditorScreen
import com.example.spindecisionwheel.ui.home.HomeScreen
import com.example.spindecisionwheel.ui.wheel.WheelScreen
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppNavHost() {
    val nav = rememberNavController()
    val wheelArg = navArgument("wheelId") { type = NavType.StringType }
    NavHost(navController = nav, startDestination = "home") {
        composable("home") {
            HomeScreen(koinViewModel(), open = { nav.navigate("wheel/$it") },
                create = { nav.navigate("create") }, edit = { nav.navigate("edit/$it") })
        }
        composable("feedback") {
            // A task restored from an older APK can still contain this destination.
            LaunchedEffect(nav) { nav.popBackStack() }
        }
        composable("wheel/{wheelId}", arguments = listOf(wheelArg)) {
            WheelScreen(koinViewModel(), back = { nav.popBackStack() },
                edit = { nav.navigate("edit/$it") })
        }
        composable("create") {
            WheelEditorScreen(koinViewModel(), back = { nav.popBackStack() }, saved = { result ->
                if (result.open) {
                    nav.navigate("wheel/${result.id}") { popUpTo("create") { inclusive = true } }
                } else {
                    nav.popBackStack()
                }
            })
        }
        composable("edit/{wheelId}", arguments = listOf(wheelArg)) {
            WheelEditorScreen(koinViewModel(), back = { nav.popBackStack() }, saved = { nav.popBackStack() })
        }
    }
}
