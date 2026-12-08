package com.example.weatherapp.network

import com.example.weatherapp.data.FeedbackRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

// A menu which one item: "send feedback"
interface FeedbackApiService {
    @POST("/feedback")
    suspend fun submitFeedback(@Body request: FeedbackRequest): Response<Unit>

}