package com.denzelsolutions.weather.data

import com.denzelsolutions.weather.domain.CurrentWeather
import com.denzelsolutions.weather.domain.DailyForecast
import com.denzelsolutions.weather.domain.WeatherCode
import com.denzelsolutions.weather.domain.WeatherReport
import java.time.LocalDate

interface WeatherRepository {
    suspend fun forecastFor(latitude: Double, longitude: Double): WeatherReport
}

class WeatherRepositoryImpl(
    private val api: WeatherApi,
) : WeatherRepository {

    override suspend fun forecastFor(latitude: Double, longitude: Double): WeatherReport {
        val dto = api.forecast(latitude, longitude)
        return dto.toDomain()
    }
}

internal fun ForecastDto.toDomain(): WeatherReport {
    val days = daily.time.indices.map { i ->
        DailyForecast(
            date = LocalDate.parse(daily.time[i]),
            minC = daily.minC[i],
            maxC = daily.maxC[i],
            code = WeatherCode.fromWmoCode(daily.code[i]),
        )
    }
    return WeatherReport(
        locationLabel = "%.2f, %.2f".format(latitude, longitude),
        current = CurrentWeather(
            temperatureC = current.temperatureC,
            humidityPercent = current.humidity,
            windKmh = current.windKmh,
            code = WeatherCode.fromWmoCode(current.code),
        ),
        daily = days,
    )
}
