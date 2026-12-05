package com.example.desintegrator.data.recognition

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class HttpClientFactory {
    fun create(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(120, TimeUnit.SECONDS)
        .build()
}
