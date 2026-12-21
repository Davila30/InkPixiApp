package com.example.inkpiki.core.di


import com.example.inkpiki.artDetails.data.ArtworkApiService
import com.example.inkpiki.features.auth.data.AuthRemoteDatasource
import com.example.inkpiki.features.auth.data.InkPixiAuthApi
import com.example.inkpiki.features.auth.data.UserSession
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class NetworkModule {

    @Provides
    @Singleton
    fun provideHttpClient(remote: AuthRemoteDatasource): OkHttpClient {
        var currentUser: UserSession? = null
        CoroutineScope(Dispatchers.Default).launch {
            remote.user.collect { result ->
                currentUser = result.getOrNull()
            }
        }

        return OkHttpClient.Builder().addInterceptor { chain ->
            val token = currentUser?.token
            if (token != null) {
                val newRequest = chain.request().newBuilder()
                    .addHeader("Authorization", "Bearer $token")
                    .build()
                chain.proceed(newRequest)
            } else {
                chain.proceed(chain.request())
            }
        }.build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl("http://localhost:3000/") // Todavía no tenéis publicada la API?
            .client(client)
            .build()
    }

    @Provides
    @Singleton
    fun provideInkPixiAuthApi(retrofit: Retrofit): InkPixiAuthApi {
        return retrofit.create<InkPixiAuthApi>()
    }

    @Provides
    @Singleton
    // Hilt crea el servicio de obras con el Retrofit de arriba
    fun provideArtworkApiService(retrofit: Retrofit): ArtworkApiService {
        return retrofit.create<ArtworkApiService>()
    }
}