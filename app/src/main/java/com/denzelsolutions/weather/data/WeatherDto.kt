package com.denzelsolutions.weather.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ForecastDto(
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val current: CurrentDto,
    val daily: DailyDto,
)

@Serializable
data class CurrentDto(
    @SerialName("temperature_2m") val temperatureC: Double,
    @SerialName("relative_humidity_2m") val humidity: Int,
    @SerialName("wind_speed_10m") val windKmh: Double,
    @SerialName("weather_code") val code: Int,
)

@Serializable
data class DailyDto(
    val time: List<String>,
    @SerialName("temperature_2m_min") val minC: List<Double>,
    @SerialName("temperature_2m_max") val maxC: List<Double>,
    @SerialName("weather_code") val code: List<Int>,
)
