package com.denzelsolutions.weather.data

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

import java.util.concurrent.TimeUnit

object Network {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    fun retrofit(baseUrl: String = WeatherApi.BASE_URL): Retrofit {
        val logger = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logger)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    fun weatherApi(baseUrl: String = WeatherApi.BASE_URL): WeatherApi =
        retrofit(baseUrl).create(WeatherApi::class.java)
}
