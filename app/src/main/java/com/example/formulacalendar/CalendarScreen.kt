package com.example.formulacalendar

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun CalendarScreen(onRaceClick: (Int) -> Unit) {
    val currentYear = java.time.Year.now().value
    var season by rememberSaveable { mutableIntStateOf(currentYear) }
    var races by remember { mutableStateOf(emptyList<Meeting>()) }
    var message by remember { mutableStateOf("") }

    LaunchedEffect(season) {
        races = emptyList()
        message = "Loading..."
        val result = runCatching { F1Repository.meetings(season) }
        races = result.getOrDefault(emptyList())
        message = if (result.isSuccess) "" else "Could not load races"
    }

    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.safeDrawingPadding().padding(horizontal = 16.dp)) {
            Text(
                text = "$season Formula 1 Race Calendar",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(vertical = 16.dp)
            )
            Row(Modifier.horizontalScroll(rememberScrollState())) {
                for (year in currentYear downTo 2023) {
                    TextButton(onClick = { season = year }) {
                        Text(if (year == season) "[$year]" else "$year")
                    }
                }
            }

            Text(message)

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(races) { index, race ->
                    Card(onClick = { onRaceClick(race.key) }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Round ${index + 1}", style = MaterialTheme.typography.labelMedium)
                            Text(race.name, style = MaterialTheme.typography.titleMedium)
                            Text(race.circuit, style = MaterialTheme.typography.bodyMedium)
                            Text(weekendRange(race))
                        }
                    }
                }
            }
        }
    }
}

fun weekendRange(race: Meeting): String {
    val zone = ZoneId.systemDefault()
    val format = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)

    fun local(date: String) =
        OffsetDateTime.parse(date).atZoneSameInstant(zone).format(format)

    return "${local(race.dateStart)} – ${local(race.dateEnd)}"
}