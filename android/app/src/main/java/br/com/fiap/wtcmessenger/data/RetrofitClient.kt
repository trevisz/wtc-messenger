package br.com.fiap.wtcmessenger.data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "http://10.0.2.2:8080/"

    private val client = OkHttpClient.Builder().addInterceptor { chain ->
        val originalRequest = chain.request()
        val tokenSalvo = br.com.fiap.wtcmessenger.data.SessionManager.token

        val newRequest = if (!tokenSalvo.isNullOrBlank()) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $tokenSalvo")
                .build()
        } else {
            originalRequest
        }


        android.util.Log.d("WTC_API_URL", "Enviando para: ${newRequest.url}")
        android.util.Log.d("WTC_API_HEADER", "Header Authorization enviado: ${newRequest.header("Authorization")}")

        chain.proceed(newRequest)
    }.build()

    val apiService: br.com.fiap.wtcmessenger.data.network.WtcApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(br.com.fiap.wtcmessenger.data.network.WtcApiService::class.java)
    }
}