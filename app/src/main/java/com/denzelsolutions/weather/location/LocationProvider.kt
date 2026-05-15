package com.denzelsolutions.weather.location

data class Coordinates(val latitude: Double, val longitude: Double) {
    init {
        require(latitude in -90.0..90.0) { "latitude out of range: $latitude" }
        require(longitude in -180.0..180.0) { "longitude out of range: $longitude" }
    }
}

/**
 * Abstraction over the device's location source. Making this an interface
 * keeps platform APIs out of the ViewModel and lets unit tests inject any
 * coordinates they need (including failure cases).
 */
interface LocationProvider {
    suspend fun currentLocation(): Coordinates
}

class LocationUnavailableException(message: String) : Exception(message)
