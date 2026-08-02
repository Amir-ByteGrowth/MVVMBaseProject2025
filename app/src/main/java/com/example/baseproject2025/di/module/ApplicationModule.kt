package com.example.baseproject2025.di.module

import android.content.Context


import com.example.baseproject2025.constants.AppConstants
import com.example.baseproject2025.data.local.db.AppDao
import com.example.baseproject2025.data.local.db.AppDatabase
import com.example.baseproject2025.data.remote.ApiService
import com.example.baseproject2025.data.remote.reporitory.MainRepository

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton
import com.example.baseproject2025.BuildConfig

@Module
@InstallIn(SingletonComponent ::class)
class ApplicationModule {




//    @Singleton
//    @Provides
//    fun provideRepository(apiService: ApiService,
//                          localDataSource: AppDao
//    ) =
//        MainRepository(apiService, localDataSource)

}