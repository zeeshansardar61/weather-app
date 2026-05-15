package com.denzelsolutions.weather.domain

enum class WeatherCode(val description: String, val emoji: String) {
    CLEAR("Clear sky", "☀️"),
    MAINLY_CLEAR("Mainly clear", "🌤️"),
    PARTLY_CLOUDY("Partly cloudy", "⛅"),
    OVERCAST("Overcast", "☁️"),
    FOG("Fog", "🌫️"),
    DRIZZLE("Drizzle", "🌦️"),
    RAIN("Rain", "🌧️"),
    SNOW("Snow", "🌨️"),
    SHOWERS("Showers", "🌦️"),
    THUNDERSTORM("Thunderstorm", "⛈️"),
    UNKNOWN("Unknown", "❓");

    companion object {
        fun fromWmoCode(raw: Int): WeatherCode = when (raw) {
            0 -> CLEAR
            1 -> MAINLY_CLEAR
            2 -> PARTLY_CLOUDY
            3 -> OVERCAST
            45, 48 -> FOG
            51, 53, 55, 56, 57 -> DRIZZLE
            61, 63, 65, 66, 67 -> RAIN
            71, 73, 75, 77 -> SNOW
            80, 81, 82, 85, 86 -> SHOWERS
            95, 96, 99 -> THUNDERSTORM
            else -> UNKNOWN
        }
    }
}
