package com.example.weatherapp.network

import com.example.weatherapp.data.WeatherResponse
import retrofit2.Response // the envelope: status code + data
import retrofit2.http.GET // the sticky note: what kind of request it is
import retrofit2.http.Query // the sticky note: what kind of request it is


// interface = a menu. It lists WHAT we can ask for, but not HOW to get it.
// Retrofit writes the HOW for us.
interface WeatherApiService {
    @GET("/data/2.5/weather")
    suspend fun getWeather(
        @Query("q") city: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String
    ): Response<WeatherResponse>

}