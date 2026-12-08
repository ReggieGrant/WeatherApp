package com.example.weatherapp.data
// the lunchbox we SEND, GSON turns it into JSON for the request
data class FeedbackRequest(
    val city: String, // city we search
    val rating: Int, // 1-5
    val comment: String // feedback
)
