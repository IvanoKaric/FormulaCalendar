package com.example.formulacalendar

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

private val Red = Color(0xFFE10600)
private val Background = Color(0xFF131318)
private val CardColor = Color(0xFF1D1D26)
private val Muted = Color(0xFF9494A0)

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

    Column(
        Modifier
            .fillMaxSize()
            .background(Background)
            .safeDrawingPadding()
            .padding(12.dp)
    ) {
        Header(season)

        Row(Modifier.padding(vertical = 8.dp).horizontalScroll(rememberScrollState())) {
            for (year in currentYear downTo 2023) {
                val selected = year == season
                TextButton(
                    onClick = { season = year },
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = if (selected) Red else Color.Transparent,
                        contentColor = if (selected) Color.White else Muted
                    )
                ) { Text("$year") }
            }
        }

        if (message.isNotEmpty()) Text(message, color = Color.White)

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(races) { index, race ->
                RaceCard(index + 1, race) { onRaceClick(race.key) }
            }
        }
    }
}

@Composable
private fun Header(season: Int) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.horizontalGradient(listOf(Red, Color(0xFFB80500))))
            .padding(20.dp)
    ) {
        Text("$season SEASON", color = Color.White, style = MaterialTheme.typography.labelLarge)
        Text(
            "Formula 1 Race Calendar",
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            fontStyle = FontStyle.Italic
        )
    }
}

@Composable
private fun RaceCard(round: Int, race: Meeting, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardColor, contentColor = Color.White),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("Round $round", color = Red, style = MaterialTheme.typography.labelLarge)
            Text(race.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(race.circuit, color = Muted, style = MaterialTheme.typography.bodyMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DateRange, null, Modifier.size(16.dp), tint = Red)
                Spacer(Modifier.width(6.dp))
                Text(weekendRange(race), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

private fun weekendRange(race: Meeting): String {
    val zone = ZoneId.systemDefault()
    val format = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)

    fun local(date: String) =
        OffsetDateTime.parse(date).atZoneSameInstant(zone).format(format)

    return "${local(race.dateStart)} – ${local(race.dateEnd)}"
}