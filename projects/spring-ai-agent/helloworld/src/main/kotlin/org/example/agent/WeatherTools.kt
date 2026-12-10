package org.example.agent

import org.springframework.ai.tool.annotation.Tool
import org.springframework.ai.tool.annotation.ToolParam
import org.springframework.stereotype.Component

@Component
class WeatherTools {

    @Tool(description = "Get the current weather in a city")
    fun currentWeather(@ToolParam(description = "Name of the city, for example Paris") city: String): String =
        when (city.substringBefore(',').trim().lowercase()) {
            "paris" -> "Light rain, 14°C, 80% chance of rain"
            "lisbon" -> "Sunny, 24°C, 5% chance of rain"
            "oslo" -> "Overcast, 3°C, 40% chance of rain"
            else -> "Partly cloudy, 18°C, 20% chance of rain"
        }
}
