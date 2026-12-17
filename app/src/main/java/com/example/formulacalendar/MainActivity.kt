package com.example.formulacalendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
                        val key = it.arguments?.getInt("meetingKey")
                        // TODO: replace with SessionsScreen
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Sessions for meeting $key")
                        }
                    }
                }
            }
        }
    }
}