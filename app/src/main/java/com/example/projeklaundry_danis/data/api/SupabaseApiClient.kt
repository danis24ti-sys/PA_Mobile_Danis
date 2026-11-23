package com.example.projeklaundry_danis.data.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object SupabaseApiClient {
    private const val BASE_URL = "https://jtftaeytpgdmfqyuhmua.supabase.co/rest/v1/"
    private const val API_KEY = "sb_publishable_klDPw4wM89mIE8bPXI-ypw_fOuigz7c"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val originalRequest = chain.request()
            val requestBuilder = originalRequest.newBuilder()
                .header("apikey", API_KEY)
                .header("Authorization", "Bearer $API_KEY")

            when (originalRequest.method.uppercase()) {
                "GET", "DELETE" -> requestBuilder.header("Accept-Profile", "mobile")
                "POST", "PUT", "PATCH" -> requestBuilder.header("Content-Profile", "mobile")
            }

            chain.proceed(requestBuilder.build())
        }
        .addInterceptor(loggingInterceptor)
        .build()

    val service: SupabaseApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseApiService::class.java)
    }
}
