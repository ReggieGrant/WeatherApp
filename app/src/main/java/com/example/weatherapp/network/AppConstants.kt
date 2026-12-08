package com.example.weatherapp.network

// "object" = only AppConstants can exist in the whole app.
// We never write AppConstants() -- we just use AppConstants.API_KEY
object AppConstants {

    // The start of every weather address. Must end with "/".
    const val WEATHER_BASE_URL = "https://api.openweathermap.org"

    // Paste your own key between the quotes. Keep the quotes.
    const val API_KEY = "f9a8376a705d65d39f8dbec39facf65f"

    // "metric" = Celsius, "imperial" = Fahrenheit
    const val UNITS = "imperial" // or "metric" for Celsius"

    // YOUR APIDOG:
    const val FEEDBACK_BASE_URL = "https://mock.apidog.com/m1/1427526-1442227-default/"

}