package com.example.flyfrontend.di

import android.content.Context
import com.example.flyfrontend.auth.OkHttpAuthInterceptor
import com.example.flyfrontend.auth.TokenManager
import com.example.flyfrontend.network.api.AuthApi
import com.example.flyfrontend.network.api.BookingApi
import com.example.flyfrontend.network.api.FlightApi
import com.example.flyfrontend.repository.BookingRepository
import com.example.flyfrontend.repository.FlightRepository
import com.example.flyfrontend.repository.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val DEFAULT_BASE_URL = "https://bbaa7g7bvp31j98k6d7r.containers.yandexcloud.net/"
//    private const val DEFAULT_BASE_URL = "http://10.0.2.2:8080"

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }


    @Provides
    @Singleton
    fun provideOkHttpClient(tokenManager: TokenManager): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }


        return OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(OkHttpAuthInterceptor(tokenManager))
            .addInterceptor(logging)
            .build()
    }


    @Provides
    @Singleton
    fun provideHttpClient(okHttpClient: OkHttpClient, json: Json): HttpClient {
        return HttpClient(OkHttp) {
            engine {
                preconfigured = okHttpClient
            }
            install(ContentNegotiation) {
                json(json)
            }
            install(Logging) {
                logger = Logger.SIMPLE
                level = LogLevel.INFO
            }
            install(HttpTimeout) {
                requestTimeoutMillis = 30_000
                connectTimeoutMillis = 30_000
                socketTimeoutMillis = 30_000
            }
        }
    }


    @Provides
    @Singleton
    fun provideTokenManager(@ApplicationContext appContext: Context): TokenManager = TokenManager(appContext)


    @Provides
    @Singleton
    fun provideAuthApi(client: HttpClient): AuthApi = AuthApi(client, DEFAULT_BASE_URL)

    @Provides
    @Singleton
    fun provideFlightApi(client: HttpClient): FlightApi = FlightApi(client, DEFAULT_BASE_URL)

    @Provides
    @Singleton
    fun provideFlightRepository(api: FlightApi): FlightRepository = FlightRepository(api)

    @Provides
    @Singleton
    fun provideUserRepository(authApi: AuthApi, tokenManager: TokenManager): UserRepository =
        UserRepository(authApi, tokenManager)

    @Provides
    @Singleton
    fun provideBookingApi(client: HttpClient): BookingApi = BookingApi(client, DEFAULT_BASE_URL)

    @Provides
    @Singleton
    fun provideBookingRepository(api: BookingApi): BookingRepository = BookingRepository(api)
}