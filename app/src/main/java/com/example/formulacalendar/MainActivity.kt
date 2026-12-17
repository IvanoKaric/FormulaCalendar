package com.example.formulacalendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
                val nav = rememberNavController()
                NavHost(nav, startDestination = "calendar") {
                    composable("calendar") {
                        CalendarScreen(onRaceClick = { nav.navigate("sessions/$it") })
                    }
                    composable(
                        "sessions/{meetingKey}",
                        arguments = listOf(navArgument("meetingKey") { type = NavType.IntType })
                    ) {
                        SessionsScreen(
                            meetingKey = it.arguments!!.getInt("meetingKey"),
                            onSessionClick = { key -> nav.navigate("results/$key") }
                        )
                    }
                    composable("results/{sessionKey}") {
                        // TODO: replace with ResultsScreen
                        Surface { Text("Results for session ${it.arguments?.getString("sessionKey")}") }
                    }
                }
            }
        }
    }
}