package com.denzelsolutions.weather.data

import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {

    @GET("v1/forecast")
    suspend fun forecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = DEFAULT_CURRENT,
        @Query("daily") daily: String = DEFAULT_DAILY,
        @Query("forecast_days") forecastDays: Int = 4,
        @Query("timezone") timezone: String = "auto",
    ): ForecastDto

    companion object {
        const val BASE_URL = "https://api.open-meteo.com/"
        const val DEFAULT_CURRENT = "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m"
        const val DEFAULT_DAILY = "weather_code,temperature_2m_max,temperature_2m_min"
    }
}
