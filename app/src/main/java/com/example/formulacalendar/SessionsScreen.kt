package com.example.formulacalendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun SessionsScreen(meetingKey: Int, onSessionClick: (Int) -> Unit) {
    var raceName by remember { mutableStateOf("") }
    var sessions by remember { mutableStateOf(emptyList<Session>()) }
    var message by remember { mutableStateOf("Loading...") }

    LaunchedEffect(meetingKey) {
        val result = runCatching { F1Repository.sessions(meetingKey) }
        raceName = runCatching { F1Repository.meeting(meetingKey)?.name }
            .getOrNull()
            .orEmpty()
        sessions = result.getOrDefault(emptyList())
        message = if (result.isSuccess) "" else "Could not load sessions"
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Background)
            .safeDrawingPadding()
            .padding(12.dp)
    ) {
        Text(
            raceName,
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 12.dp)
        )
        Text(
            "Schedule",
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        if (message.isNotEmpty()) Text(message, color = Color.White)

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(sessions) { session ->
                Card(
                    onClick = { onSessionClick(session.key) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardColor, contentColor = Color.White),
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(session.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(sessionTime(session.dateStart), color = Muted)
                    }
                }
            }
        }
    }
}

private fun sessionTime(date: String): String =
    OffsetDateTime.parse(date)
        .atZoneSameInstant(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("EEE d MMM, HH:mm", Locale.ENGLISH))