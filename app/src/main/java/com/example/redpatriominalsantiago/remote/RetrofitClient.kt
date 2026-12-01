package com.example.redpatriominalsantiago.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// CREA RETROFIT UNA SOLA VEZ PARA TODA LA APP (IGUAL QUE LA BASE DE DATOS)
object RetrofitClient {

    // 10.0.2.2 es la direccion del computador vista desde el emulador
    // en un telefono real se cambia por la IP del computador, ej: http://192.168.1.10:8080/api/v1/
    private const val BASE_URL = "http://10.0.2.2:8080/api/v1/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // convierte JSON <-> clases de Kotlin
            .build()
            .create(ApiService::class.java)
    }
}
