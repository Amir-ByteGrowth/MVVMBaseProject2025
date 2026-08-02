package com.example.baseproject2025.core.di

import com.example.baseproject2025.BuildConfig
import com.example.baseproject2025.constants.AppConstants
import com.example.baseproject2025.core.session.AuthInterceptor
import com.example.baseproject2025.core.session.TokenAuthenticator
import com.example.baseproject2025.core.session.TokenStorage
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
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {


    @Provides
    fun provideGson(): Gson = GsonBuilder().create()

    // ------------------------------------------------------------------------
    // Auth OkHttpClient
    // Used ONLY for Login / Refresh / Logout APIs
    // No Authenticator
    // No AuthInterceptor
    // ------------------------------------------------------------------------



    @Provides
    @Singleton
    @AuthOkHttp
    fun provideAuthOkHttpClient(): OkHttpClient {

        return OkHttpClient.Builder()
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(
                        HttpLoggingInterceptor().apply {
                            level = HttpLoggingInterceptor.Level.BODY
                        }
                    )
                }
            }
            .build()
    }

    // ------------------------------------------------------------------------
    // Auth Retrofit
    // ------------------------------------------------------------------------

    @Provides
    @Singleton
    @AuthRetrofit
    fun provideAuthRetrofit(
        gson: Gson,
        @AuthOkHttp okHttpClient: OkHttpClient
    ): Retrofit {

        return Retrofit.Builder()
            .baseUrl(AppConstants.ApiConfiguration.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    // ------------------------------------------------------------------------
    // Auth API
    // ------------------------------------------------------------------------

    @Provides
    @Singleton
    fun provideAuthApiService(
        @AuthRetrofit retrofit: Retrofit
    ): AuthApiService =
        retrofit.create(AuthApiService::class.java)

    // ------------------------------------------------------------------------
    // Token Authenticator
    // ------------------------------------------------------------------------

    @Provides
    @Singleton
    fun provideTokenAuthenticator(
        tokenStorage: TokenStorage,
        authApiService: AuthApiService
    ): TokenAuthenticator =
        TokenAuthenticator(
            tokenStorage,
            authApiService
        )

    // ------------------------------------------------------------------------
    // Main OkHttpClient
    // Used for ALL authenticated APIs
    // ------------------------------------------------------------------------

    @Provides
    @Singleton
    @MainOkHttp
    fun provideMainOkHttpClient(
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator
    ): OkHttpClient {

        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(
                        HttpLoggingInterceptor().apply {
                            level = HttpLoggingInterceptor.Level.BODY
                        }
                    )
                }
            }
            .build()
    }

    // ------------------------------------------------------------------------
    // Main Retrofit
    // ------------------------------------------------------------------------

    @Provides
    @Singleton
    @MainRetrofit
    fun provideMainRetrofit(
        gson: Gson,
        @MainOkHttp okHttpClient: OkHttpClient
    ): Retrofit {

        return Retrofit.Builder()
            .baseUrl(AppConstants.ApiConfiguration.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    // ------------------------------------------------------------------------
    // Main API
    // ------------------------------------------------------------------------

    @Provides
    @Singleton
    fun provideApiService(
        @MainRetrofit retrofit: Retrofit
    ): ApiService =
        retrofit.create(ApiService::class.java)
}