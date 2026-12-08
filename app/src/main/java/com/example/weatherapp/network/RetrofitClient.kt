package com.example.weatherapp.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


object RetrofitClient {
    // by lazy = the value gets computed only upon first access.
    val weatherApiService: WeatherApiService by lazy {
        Retrofit.Builder()
            .baseUrl(AppConstants.WEATHER_BASE_URL) // where the server is
            .addConverterFactory(GsonConverterFactory.create()) // JSON -> Kotlin objects
            .build() // finalize the creation
            .create(WeatherApiService::class.java) // make the Retrofit magic happen
    }

    val feedbackApiService: FeedbackApiService by lazy {
        Retrofit.Builder()
            .baseUrl(AppConstants.FEEDBACK_BASE_URL) // where the server is
            .addConverterFactory(GsonConverterFactory.create()) // JSON -> Kotlin objects
            .build() // finalize the creation
            .create(FeedbackApiService::class.java) // make the Retrofit magic happen

    }
}
