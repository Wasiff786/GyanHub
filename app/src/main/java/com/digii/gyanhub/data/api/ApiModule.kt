package com.digii.gyanhub.data.api

import com.digii.gyanhub.data.repository.AITutorRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiModule {
    private const val BASE_URL = "https://openrouter.ai/"
    private const val API_KEY = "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"
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    private val openRouterApi: OpenRouterApi = retrofit.create(OpenRouterApi::class.java)
    
    val aiTutorRepository: AITutorRepository = AITutorRepository(openRouterApi, API_KEY)
}


