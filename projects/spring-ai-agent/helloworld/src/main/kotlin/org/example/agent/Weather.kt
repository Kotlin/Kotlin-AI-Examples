package org.example.agent

data class Forecast(
    val city: String,
    val temperatureCelsius: Int,
    val conditions: String,
    val chanceOfRainPercent: Int,
)

data class Advice(
    val forecast: Forecast,
    val umbrella: Boolean,
    val clothing: String,
)

fun adviceFor(forecast: Forecast): Advice = Advice(
    forecast = forecast,
    umbrella = forecast.chanceOfRainPercent >= 50,
    clothing = when {
        forecast.temperatureCelsius < 10 -> "a warm coat"
        forecast.temperatureCelsius < 18 -> "a light jacket"
        else -> "a T-shirt"
    },
)
