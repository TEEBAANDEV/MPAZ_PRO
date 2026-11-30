package com.example.mpaz_pro.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    const val BASE_URL_NUBE_AWS = "http://34.193.30.37:8080"
    private const val BASE_URL_GATEWAY = "$BASE_URL_NUBE_AWS/"
    private const val BASE_URL_API_EXTERNA = "https://dummyjson.com/"

    fun resolverUrlArchivo(rutaRelativa: String): String {
        return "$BASE_URL_NUBE_AWS$rutaRelativa"
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpMicroservicios = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val original = chain.request()
            val builder = original.newBuilder()
            TokenManager.jwtToken?.let { token ->
                builder.addHeader("Authorization", "Bearer $token")
            }
            chain.proceed(builder.build())
        }
        .addInterceptor(loggingInterceptor)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val okHttpExterno = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    val authApi: AuthApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_GATEWAY)
            .client(okHttpMicroservicios)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthApiService::class.java)
    }

    val curricularApi: CurricularApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_GATEWAY)
            .client(okHttpMicroservicios)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CurricularApiService::class.java)
    }

    val evaluacionesApi: EvaluacionesApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_GATEWAY)
            .client(okHttpMicroservicios)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EvaluacionesApiService::class.java)
    }

    val externalApi: ExternalApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_API_EXTERNA)
            .client(okHttpExterno)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExternalApiService::class.java)
    }
}
