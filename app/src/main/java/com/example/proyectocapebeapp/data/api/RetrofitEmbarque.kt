
package com.example.proyectocapebeapp.data.api

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitEmbarque {

    private const val BASE_URL = "https://capebe-operaciones.onrender.com/"

    private val cliente = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor { cadena ->
            val token = SesionSupabase.tokenVigente()
            val peticion = cadena.request().newBuilder()

            if (token != null) {
                peticion.header("Authorization", "Bearer $token")
            }

            cadena.proceed(peticion.build())
        }
        .build()

    val api: EmbarqueApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EmbarqueApi::class.java)
    }
}
