package com.example.weatherapp.network

import android.content.Context
import okhttp3.Cache
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

// Tries a request up to 3 times when the network fails
class RetryInterceptor(private val maxRetries: Int = 3) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        var lastException: IOException? = null
        repeat(maxRetries) {
            try {
                return chain.proceed(chain.request())
            } catch (e: IOException) {
                lastException = e // remember the last exception
            }
        }
        throw lastException ?: IOException("Request failed after $maxRetries tries")
    }
}


object RetrofitClient {

    private lateinit var appContext: Context
    private lateinit var cache: Cache


    // Call once from the main activity to set the application context
    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun clearCache() {
        if (::cache.isInitialized) {
            cache.evictAll()
        }
    }

    // by lazy = the value gets computed only upon first access.
    val weatherApiService: WeatherApiService by lazy {
        val cacheDir = File(appContext.cacheDir, "http_cache")
        val cache = Cache(cacheDir, 5L * 1024 * 1024) // 5 MB cache size
        val okHttpClient = OkHttpClient.Builder()
            .cache(cache)
            .addNetworkInterceptor { chain ->
                chain.proceed(chain.request()).newBuilder()
                    .header("Cache-Control", "public, max-age=300")
                    .build()
            }
            .addInterceptor(RetryInterceptor(maxRetries = 3))
            .connectTimeout(30, TimeUnit.SECONDS) // max time to establish the TCP connection
            .readTimeout(30, TimeUnit.SECONDS) // max time to read the data
            .build()



        Retrofit.Builder()
            .baseUrl(AppConstants.WEATHER_BASE_URL) // where the server is
            .client(okHttpClient) // pass our custom OkHttpClient to retrofit (was auto before)
            .addConverterFactory(GsonConverterFactory.create()) // JSON -> Kotlin objects
            .build() // finalize the creation
            .create(WeatherApiService::class.java) // make the Retrofit magic happen
    }

    val feedbackApiService: FeedbackApiService by lazy {
        // No cache here: a POST answer should not be cached
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(RetryInterceptor(maxRetries = 3))
            .connectTimeout(30, TimeUnit.SECONDS) // max time to establish the TCP connection
            .readTimeout(30, TimeUnit.SECONDS) // max time to read the data
            .build()

        Retrofit.Builder()
            .baseUrl(AppConstants.FEEDBACK_BASE_URL) // where the server is
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create()) // JSON -> Kotlin objects
            .build() // finalize the creation
            .create(FeedbackApiService::class.java) // make the Retrofit magic happen

    }
}
