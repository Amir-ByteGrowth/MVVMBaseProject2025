package com.example.baseproject2025.core.di

import com.example.baseproject2025.BuildConfig
import com.example.baseproject2025.constants.AppConstants
import com.example.baseproject2025.core.session.AuthInterceptor
import com.example.baseproject2025.core.session.TokenAuthenticator
import com.example.baseproject2025.data.remote.ApiService
import com.example.baseproject2025.data.remote.AuthApiService
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val CONNECT_TIMEOUT = 30L
    private const val READ_TIMEOUT = 30L
    private const val WRITE_TIMEOUT = 30L
    private const val CALL_TIMEOUT = 30L


    // -------------------------------------------------------------------------
    // Gson
    // -------------------------------------------------------------------------

    @Provides
    @Singleton
    fun provideGson(): Gson =
        GsonBuilder().create()

    // -------------------------------------------------------------------------
    // Logging Interceptor
    // -------------------------------------------------------------------------

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
//            redactHeader("Authorization") for sensitive headers enable this
//            redactHeader("Cookie") for sensitive session
        }

    // -------------------------------------------------------------------------
    // Common OkHttp Builder
    // -------------------------------------------------------------------------

    private fun createBaseClient(
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient.Builder {

        return OkHttpClient.Builder()
            .connectTimeout(CONNECT_TIMEOUT, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(WRITE_TIMEOUT, TimeUnit.SECONDS)
            .callTimeout(CALL_TIMEOUT, TimeUnit.SECONDS)
//            .retryOnConnectionFailure(true)
            .addNetworkInterceptor(loggingInterceptor)
    }

    // -------------------------------------------------------------------------
    // Auth OkHttp
    // Used ONLY for Login / Refresh / Logout
    // -------------------------------------------------------------------------

    @Provides
    @Singleton
    @AuthOkHttp
    fun provideAuthOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {

        return createBaseClient(loggingInterceptor)
            .build()
    }

    // -------------------------------------------------------------------------
    // Main OkHttp
    // Used for all authenticated APIs
    // -------------------------------------------------------------------------

    @Provides
    @Singleton
    @MainOkHttp
    fun provideMainOkHttpClient(
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator,
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {

        return createBaseClient(loggingInterceptor)
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .build()
    }

    // -------------------------------------------------------------------------
    // Common Retrofit Builder
    // -------------------------------------------------------------------------

    private fun createRetrofit(
        gson: Gson,
        okHttpClient: OkHttpClient
    ): Retrofit {

        return Retrofit.Builder()
            .baseUrl(AppConstants.ApiConfiguration.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    // -------------------------------------------------------------------------
    // Auth Retrofit
    // -------------------------------------------------------------------------

    @Provides
    @Singleton
    @AuthRetrofit
    fun provideAuthRetrofit(
        gson: Gson,
        @AuthOkHttp okHttpClient: OkHttpClient
    ): Retrofit =
        createRetrofit(gson, okHttpClient)

    // -------------------------------------------------------------------------
    // Main Retrofit
    // -------------------------------------------------------------------------

    @Provides
    @Singleton
    @MainRetrofit
    fun provideMainRetrofit(
        gson: Gson,
        @MainOkHttp okHttpClient: OkHttpClient
    ): Retrofit =
        createRetrofit(gson, okHttpClient)

    // -------------------------------------------------------------------------
    // Services
    // -------------------------------------------------------------------------

    @Provides
    @Singleton
    fun provideAuthApiService(
        @AuthRetrofit retrofit: Retrofit
    ): AuthApiService =
        retrofit.create(AuthApiService::class.java)

    @Provides
    @Singleton
    fun provideApiService(
        @MainRetrofit retrofit: Retrofit
    ): ApiService =
        retrofit.create(ApiService::class.java)

}