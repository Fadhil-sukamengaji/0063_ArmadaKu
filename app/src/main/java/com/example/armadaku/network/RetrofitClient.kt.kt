package com.example.armadaku.network

import android.content.Context
import com.example.armadaku.model.RefreshRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object `RetrofitClient.kt` {
    // 10.0.2.2 mengarah ke localhost laptop dari Emulator Android
    private const val BASE_URL = "http://10.0.2.2:3000/api/"

    @Volatile
    private var apiService: ApiService? = null

    fun getApiService(context: Context): ApiService {
        return apiService ?: synchronized(this) {
            val tokenManager = TokenManager(context.applicationContext)
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            val authInterceptor = Interceptor { chain ->
                val token = tokenManager.getAccessTokenSync()
                val reqBuilder = chain.request().newBuilder()
                if (!token.isNullOrBlank()) {
                    reqBuilder.addHeader("Authorization", "Bearer $token")
                }
                chain.proceed(reqBuilder.build())
            }

            val tokenAuthenticator = object : Authenticator {
                override fun authenticate(route: Route?, response: Response): Request? {
                    if (response.request.url.encodedPath.contains("auth/refresh")) return null
                    val refresh = tokenManager.getRefreshTokenSync() ?: return null

                    val refreshRetrofit = Retrofit.Builder()
                        .baseUrl(BASE_URL)
                        .addConverterFactory(GsonConverterFactory.create())
                        .build()
                        .create(ApiService::class.java)

                    val refreshCall = runBlocking {
                        try {
                            refreshRetrofit.refreshToken(RefreshRequest(refresh))
                        } catch (e: Exception) {
                            null
                        }
                    }

                    return if (refreshCall != null && refreshCall.isSuccessful && refreshCall.body()?.data != null) {
                        val newTokens = refreshCall.body()!!.data!!
                        runBlocking {
                            tokenManager.updateTokens(newTokens.accessToken, newTokens.refreshToken)
                        }
                        response.request.newBuilder()
                            .header("Authorization", "Bearer ${newTokens.accessToken}")
                            .build()
                    } else {
                        runBlocking { tokenManager.clearSession() }
                        null
                    }
                }
            }

            val client = OkHttpClient.Builder()
                .addInterceptor(logging)
                .addInterceptor(authInterceptor)
                .authenticator(tokenAuthenticator)
                .build()

            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
                .also { apiService = it }
        }
    }
}