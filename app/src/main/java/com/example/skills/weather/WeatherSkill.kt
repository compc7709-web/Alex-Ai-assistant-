package com.example.skills.weather

import com.example.skills.AlexSkill

class WeatherSkill : AlexSkill {
    override val name: String = "getWeather"
    override val description: String = "Get current weather for location"

    override suspend fun execute(args: Map<String, Any>): String {
        val location = args["location"] as? String ?: "Current Location"
        return "Weather in $location: 24°C, Clear skies with a gentle breeze and high visibility."
    }
}
