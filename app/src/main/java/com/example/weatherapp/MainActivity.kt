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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
// Class 3
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import com.example.weatherapp.data.FeedbackRequest


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState) // call the parent class first - always required
        RetrofitClient.init(this)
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
    var recentSearches by remember { mutableStateOf(listOf<String>()) }
    var feedbackLoading by remember { mutableStateOf(false) }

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
                                    recentSearches =
                                        (listOf(weather.name) + recentSearches.filter { it != weather.name }).take(
                                            5
                                        )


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

        if (recentSearches.isNotEmpty()) {
            Text("Recent Searches", fontSize = 14.sp, modifier = Modifier.padding(top = 16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(top = 4.dp)
            ) {
                recentSearches.forEach { recentCity ->
                    AssistChip(
                        onClick = { city = recentCity },
                        label = { Text(recentCity) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }
        }

        OutlinedButton(
            onClick = {
                RetrofitClient.clearCache()
                Toast.makeText(context, "Cache cleared", Toast.LENGTH_SHORT).show()
            }, modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) { Text("Clear Cache") }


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
            enabled = !feedbackLoading,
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

                    // ASSIGNMENT 4
                    // Steps to complete
                    // 1. Declare "var feedbackLoading by remember { mutableStateOf(false) }"
                    // near the top of weatherScreen(), next to the other state variables
                    // 2. Set feedbackLoading = true right before the feedback scope.launch { }
                    // 3. Set feedbackLoading = false inside a finally { } wrapped around the
                    // feedback try/catch -- same shape as Get Weather's finally block
                    // 4. On the Submit Feedback Button: add enabled = !feedbackLoading,
                    // and swap its Text to "Submitting..." if feedbackLoading is true
                    feedbackLoading = true
                    scope.launch {
                        try {
                            val request = FeedbackRequest(currentCity, rating, comment)
                            val response = withContext(Dispatchers.IO) {
                                RetrofitClient.feedbackApiService.submitFeedback(request)
                            }
                            Log.d("WeatherApp", "Feedback response code: ${response.code()}")
                            if (response.isSuccessful) {
                                feedbackResult = "Thank you for your feedback!"
                                comment = ""
                                rating = 3
                            } else {
                                feedbackResult = "Error submitting feedback. Please try again."
                            }
                        } catch (e: Exception) {
                            feedbackResult = "Error submitting feedback. Check your internet connection."
                        } finally {
                            feedbackLoading = false
                        }
                    }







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
                            } else {
                                // ASSIGNMENT 3 -- Step 5 goes here
                                // 5. error message
                                feedbackResult = "Error submitting feedback. Please try again."
                            }
                        } catch (e: Exception) {
                            feedbackResult =
                                "Error submitting feedback. Check your internet connection."
                        }
                    }
                    Toast.makeText(context, "Coming Soon- $rating", Toast.LENGTH_SHORT).show()
                }
            }, modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) { Text(if (feedbackLoading) "Submitting..." else "Submit Feedback") }
        Text(feedbackResult, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
    }
}
