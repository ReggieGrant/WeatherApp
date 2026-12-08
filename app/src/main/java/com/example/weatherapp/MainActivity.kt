package com.example.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
// Class 1
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.rememberCoroutineScope
import com.example.weatherapp.network.AppConstants
import com.example.weatherapp.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
// Class 2
import android.util.Log
// Class 3
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Slider
import com.example.weatherapp.data.FeedbackRequest


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState) // call the parent class first - always required

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    WeatherScreen()
                }
            }
        }
    }
}

@Composable
fun WeatherScreen() {
    var city by remember { mutableStateOf("") }
    var cityResult by remember { mutableStateOf("City: --") }
    var tempResult by remember { mutableStateOf("Temperature: --") }
    var descResult by remember { mutableStateOf("Description: --") }
    var windResult by remember { mutableStateOf("Wind Speed: --") }
    var humidityResult by remember { mutableStateOf("Humidity: --") }


    var isLoading by remember { mutableStateOf(false) }
    var rating by remember { mutableStateOf(3) }
    var comment by remember { mutableStateOf("") }
    var feedbackResult by remember { mutableStateOf("") }
    var currentCity by remember { mutableStateOf("") }

    val context = LocalContext.current // what Toast.makeText uses
    val scope = rememberCoroutineScope()



    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextField(
            value = city,
            onValueChange = { city = it },
            label = { Text("Enter a city name") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            enabled = !isLoading,
            onClick = {
                val trimmedCity = city.trim()
                if (trimmedCity.isEmpty()) {
                    Toast.makeText(context, "Please enter a city name", Toast.LENGTH_SHORT).show()
                } else {
                    isLoading = true
                    scope.launch {
                        try {
                            val response = withContext(Dispatchers.IO) {
                                RetrofitClient.weatherApiService.getWeather(
                                    city = trimmedCity,
                                    apiKey = AppConstants.API_KEY,
                                    units = AppConstants.UNITS
                                )
                            }
                            Log.d("WeatherApp", "Request URL: ${response.raw().request.url}")
                            Log.d("WeatherApp", "Response code: ${response.code()}")

                            if (response.isSuccessful) {

                                // ASSIGNMENT 1, part A(about 6 lines)
                                // Open the compartments(name, main, weather, wind) with response.body()
                                // If it isn't null, fill cityResult, tempResult, and descResult
                                val weather = response.body()
                                if (weather != null) {
                                    cityResult = "City: ${weather.name}"
                                    tempResult = "Temperature: ${weather.main.temp}°F"
                                    descResult = "Description: ${weather.weather[0].description}"
                                    currentCity = trimmedCity

                                    windResult = "Wind Speed: ${weather.wind.speed} mph"
                                    humidityResult = "Humidity: ${weather.main.humidity}%"
                                }
                            } else {
                                when (response.code()) {
                                    404 -> Toast.makeText(
                                        context,
                                        "City not found. Check the name and try again.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    // ASSIGNMENT 2
                                    401 -> Toast.makeText(
                                        context,
                                        "Unauthorized. Check your API key.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                Toast.makeText(
                                    context,
                                    "City not found. Check the name and try again.",
                                    Toast.LENGTH_SHORT
                                ).show()
                                // ASSIGNMENT 1, part B (1 line) -- see Hour 3
                                //Toast: "City not found. Check the name and try again."

                            }
                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                "Network error. Check your internet connection.",
                                Toast.LENGTH_SHORT
                            ).show()
                        } finally {
                            isLoading = false
                        }
                    }
                    Toast.makeText(context, "Getting weather for $trimmedCity", Toast.LENGTH_SHORT)
                        .show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            Text(if (isLoading) "Loading..." else "Get Weather")
        }
        Text(cityResult, fontSize = 20.sp, modifier = Modifier.padding(top = 24.dp))
        Text(tempResult, fontSize = 18.sp, modifier = Modifier.padding(top = 8.dp))
        Text(descResult, fontSize = 18.sp, modifier = Modifier.padding(top = 8.dp))
        Text(windResult, fontSize = 18.sp, modifier = Modifier.padding(top = 8.dp))
        Text(humidityResult, fontSize = 18.sp, modifier = Modifier.padding(top = 8.dp))


        HorizontalDivider(modifier = Modifier.padding(top = 24.dp, bottom = 16.dp))
        Text("How do you feel about today's weather", fontSize = 16.sp)
        Slider(
            value = rating.toFloat(),
            onValueChange = { rating = it.toInt() },
            valueRange = 1f..5f,
            steps = 3
        )

        Text("Rating: $rating/5")

        TextField(
            value = comment,
            onValueChange = { comment = it },
            label = { Text("Leave a comment about the weather...") },
            minLines = 3,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )
        Button(
            onClick = {
                if (currentCity.isEmpty()) {
                    Toast.makeText(
                        context,
                        "Please fetch weather for City first",
                        Toast.LENGTH_SHORT
                    ).show()
                } else if (comment.isBlank()) {
                    Toast.makeText(context, "Please enter a comment", Toast.LENGTH_SHORT).show()
                } else {
                    scope.launch {
                        try {
                            val request = FeedbackRequest(currentCity, rating, comment)
                            val response = withContext(Dispatchers.IO) {
                                RetrofitClient.feedbackApiService.submitFeedback(request)
                            }
                            // ASSIGNMENT 3 -- Step 1 goes here
                            // 1. a log.d line for the feedback code (copy a Log.d line from above)
                            Log.d("WeatherApp", "Feedback response code: ${response.code()}")
                            if (response.isSuccessful) {
                                // ASSIGNMENT 3 -- Step 2, 3, and 4 go here
                                // 2. success message, 3. clear the comment field, 4. reset the rating back to 3
                                feedbackResult = "Thank you for your feedback!"
                                comment = ""
                                rating = 3
                            } else{
                                // ASSIGNMENT 3 -- Step 5 goes here
                                // 5. error message
                                feedbackResult = "Error submitting feedback. Please try again."
                            }
                        } catch (e: Exception) {
                            feedbackResult = "Error submitting feedback. Check your internet connection."
                        }
                    }
                    Toast.makeText(context, "Coming Soon- $rating", Toast.LENGTH_SHORT).show()
                }
            }, modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) { Text("Submit Feedback") }
        Text(feedbackResult, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
    }
}
