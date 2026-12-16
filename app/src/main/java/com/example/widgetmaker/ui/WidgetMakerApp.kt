package com.example.widgetmaker.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun WidgetMakerApp() {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
    ) {
        val navController = rememberNavController()
        NavHost(navController = navController, startDestination = "list") {
            composable("list") {
                WidgetListScreen(onOpenEditor = { widgetId ->
                    navController.navigate("editor/$widgetId")
                })
            }
            composable("editor/{widgetId}") { backStackEntry ->
                val widgetId = backStackEntry.arguments
                    ?.getString("widgetId")
                    ?.toIntOrNull()
                    ?: NEW_WIDGET_ID
                EditorScreen(widgetId = widgetId, onDone = { navController.popBackStack() })
            }
        }
    }
}
