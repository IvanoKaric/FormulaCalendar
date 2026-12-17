package com.example.formulacalendar

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

@Serializable
data class Meeting(
    @SerialName("meeting_key") val key: Int,
    @SerialName("meeting_name") val name: String,
    @SerialName("country_name") val country: String? = null,
    val location: String? = null,
    @SerialName("circuit_short_name") val circuit: String = "",
    @SerialName("date_start") val dateStart: String,
    @SerialName("date_end") val dateEnd: String,
    @SerialName("gmt_offset") val gmtOffset: String,
    @SerialName("is_cancelled") val isCancelled: Boolean = false
)

@Serializable
data class Session(
    @SerialName("session_key") val key: Int,
    @SerialName("session_name") val name: String,
    @SerialName("date_start") val dateStart: String,
    @SerialName("is_cancelled") val isCancelled: Boolean = false
)

interface OpenF1Api {
    @GET("meetings")
    suspend fun meetings(@Query("year") year: Int): List<Meeting>
    @GET("meetings")
    suspend fun meetingByKey(@Query("meeting_key") meetingKey: Int): List<Meeting>
    @GET("sessions")
    suspend fun sessions(@Query("meeting_key") meetingKey: Int): List<Session>
}

object F1Repository {
    private val json = Json { ignoreUnknownKeys = true }

    private val api = Retrofit.Builder()
        .baseUrl("https://api.openf1.org/v1/")
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(OpenF1Api::class.java)

    private val cache = mutableMapOf<Int, List<Meeting>>()

    suspend fun meetings(year: Int): List<Meeting> =
        cache[year] ?: api.meetings(year)
            .filterNot { it.name.contains("Testing", ignoreCase = true) }
            .filterNot { it.isCancelled }
            .sortedBy { it.dateStart }
            .also { cache[year] = it }

    suspend fun meeting(meetingKey: Int): Meeting? =
        cache.values.flatten().find { it.key == meetingKey }
            ?: api.meetingByKey(meetingKey).firstOrNull()

    private val sessionCache = mutableMapOf<Int, List<Session>>()

    suspend fun sessions(meetingKey: Int): List<Session> =
        sessionCache[meetingKey] ?: api.sessions(meetingKey)
            .filterNot { it.isCancelled }
            .sortedBy { it.dateStart }
            .also { sessionCache[meetingKey] = it }
}