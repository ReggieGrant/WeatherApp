package com.example.weatherapp.data

data class WeatherResponse(
    val name: String,  // City name, e.g., "New York"
    val main: Main, // a smaller object containing temperature, humidity, etc.
    val weather: List<Weather>, // a list of weather conditions
    val wind: Wind // a smaller object containing wind speed, direction, etc.
)

data class Main(
    val temp: Double, // Temperature, Celsius or Fahrenheit
    val humidity: Int // Humidity in percentage
)

data class Weather(
    val description: String // Description of the weather condition
)

data class Wind(
    val speed: Double // Wind speed in meters per second
)