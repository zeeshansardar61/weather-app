package com.denzelsolutions.weather.domain

import kotlin.math.roundToInt

/**
 * Pure formatting helpers. Kept side-effect free so they can be exhaustively
 * unit-tested and used as mutation-testing / property-testing targets.
 */
object TemperatureFormatter {

    fun celsiusToFahrenheit(celsius: Double): Double = celsius * 9.0 / 5.0 + 32.0

    fun formatCelsius(value: Double): String = "${value.roundToInt()}°C"

    fun formatRange(min: Double, max: Double): String {
        require(min <= max) { "min ($min) must be <= max ($max)" }
        return "${min.roundToInt()}° / ${max.roundToInt()}°"
    }

    fun feelsLike(temperatureC: Double, windKmh: Double, humidityPercent: Int): Double {
        val windFactor = (windKmh.coerceIn(0.0, 80.0)) / 80.0
        val humidityFactor = (humidityPercent.coerceIn(0, 100)) / 100.0
        val windPenalty = windFactor * 4.0
        val humidityBonus = humidityFactor * 2.0
        return temperatureC - windPenalty + humidityBonus
    }
}
