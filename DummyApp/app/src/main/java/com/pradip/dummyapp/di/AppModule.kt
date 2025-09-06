        package com.pradip.dummyapp.di

        import android.content.Context
        import com.google.gson.Gson
        import com.pradip.dummyapp.data.ApiService
        import com.pradip.dummyapp.data.SampleRepositoryImpl
        import com.pradip.dummyapp.domain.SampleRepository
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
        import kotlin.jvm.java

        @Module
        @InstallIn(SingletonComponent::class)
        object AppModule {

            @Provides
            @Singleton
            fun provideGson(): Gson {
                return Gson()
            }

            @Provides
            @Singleton
            fun provideMockInterceptor(@ApplicationContext context: Context, gson: Gson): MockInterceptor { // Add gson
                return MockInterceptor(context, gson)
            }

// without paging
//            @Provides
//            @Singleton
//            fun provideMockInterceptor(@ApplicationContext context: Context): MockInterceptor {
//                return MockInterceptor(context)
//            }

            @Provides
            @Singleton
            fun provideOkHttpClient(mockInterceptor: MockInterceptor): OkHttpClient {
                val loggingInterceptor = HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY // Log request and response bodies
                }
                return OkHttpClient.Builder()
                    .addInterceptor(loggingInterceptor)
                    .addInterceptor(mockInterceptor) // Add mock interceptor here
                    .build()
            }

            @Provides
            @Singleton
            fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
                return Retrofit.Builder()
                    .baseUrl("https://api.example.com/") // Base URL (can be a placeholder)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
            }

            @Provides
            @Singleton
            fun provideApiService(retrofit: Retrofit): ApiService {
                return retrofit.create(ApiService::class.java)
            }

            @Provides
            @Singleton
            fun provideSampleRepository(apiService: ApiService): SampleRepository {
                return SampleRepositoryImpl(apiService)
            }
        }