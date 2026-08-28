package com.denzelsolutions.weather.testutil

import java.util.Random
import kotlin.math.max
import kotlin.math.min

/**
 * Small stochastic data helpers used in tests.
 *
 * Goal: generate *valid* data (deterministic constraints) with *variety* (random sampling),
 * and be able to bias toward "interesting" regions such as boundary values.
 *
 * This intentionally avoids adding a new property-testing dependency and keeps tests
 * deterministic by taking an explicit RNG/seed.
 */
object StochasticData {

    fun clamp(x: Double, minV: Double, maxV: Double): Double = max(minV, min(maxV, x))

    fun uniform(minV: Double, maxV: Double, rng: Random): Double {
        val r = rng.nextDouble() // [0, 1)
        return minV + (maxV - minV) * r
    }

    fun normal(mean: Double, stdDev: Double, rng: Random): Double =
        mean + stdDev * rng.nextGaussian()

    /**
     * Generate a valid latitude in [-90, 90].
     *
     * We use a stochastic mixture of distributions:
     * - Most samples come from a normal distribution around the equator (typical case),
     * - Some samples are biased toward poles (boundary cases).
     *
     * The deterministic clamp makes the value valid.
     */
    fun latitude(rng: Random): Double {
        val raw = when (rng.nextInt(10)) {
            0 -> normal(mean = 90.0, stdDev = 6.0, rng = rng)   // bias near north pole
            1 -> normal(mean = -90.0, stdDev = 6.0, rng = rng)  // bias near south pole
            else -> normal(mean = 0.0, stdDev = 35.0, rng = rng) // typical mid-latitudes
        }
        return clamp(raw, -90.0, 90.0)
    }

    /**
     * Generate a valid longitude in [-180, 180], also with occasional boundary bias.
     */
    fun longitude(rng: Random): Double {
        val raw = when (rng.nextInt(10)) {
            0 -> normal(mean = 180.0, stdDev = 10.0, rng = rng)
            1 -> normal(mean = -180.0, stdDev = 10.0, rng = rng)
            else -> uniform(minV = -180.0, maxV = 180.0, rng = rng)
        }
        return clamp(raw, -180.0, 180.0)
    }
}

