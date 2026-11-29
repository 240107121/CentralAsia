package com.centralasia.app.data.remote

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Builds the shared OkHttp client and one Retrofit instance per base URL. */
object NetworkModule {

    private const val USER_AGENT = "CentralAsiaApp/1.0 (Android; course project)"

    private val userAgentInterceptor = Interceptor { chain ->
        chain.proceed(chain.request().newBuilder().header("User-Agent", USER_AGENT).build())
    }

    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(userAgentInterceptor)
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private fun retrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val weatherApi: WeatherApi by lazy {
        retrofit("https://api.open-meteo.com/").create(WeatherApi::class.java)
    }

    val exchangeRateApi: ExchangeRateApi by lazy {
        retrofit("https://open.er-api.com/").create(ExchangeRateApi::class.java)
    }

    val worldBankApi: WorldBankApi by lazy {
        retrofit("https://api.worldbank.org/").create(WorldBankApi::class.java)
    }
}
