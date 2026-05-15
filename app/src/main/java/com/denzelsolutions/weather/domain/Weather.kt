package com.denzelsolutions.weather.domain

import java.time.LocalDate

data class CurrentWeather(
    val temperatureC: Double,
    val humidityPercent: Int,
    val windKmh: Double,
    val code: WeatherCode,
)

data class DailyForecast(
    val date: LocalDate,
    val minC: Double,
    val maxC: Double,
    val code: WeatherCode,
)

data class WeatherReport(
    val locationLabel: String,
    val current: CurrentWeather,
    val daily: List<DailyForecast>,
)
