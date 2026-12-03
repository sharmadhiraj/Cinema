package com.sharmadhiraj.cinema.di

import android.content.Context
import androidx.room.Room
import com.sharmadhiraj.cinema.BuildConfig
import com.sharmadhiraj.cinema.data.CinemaDatabase
import com.sharmadhiraj.cinema.data.FavoriteDao
import com.sharmadhiraj.cinema.data.MovieRepository
import com.sharmadhiraj.cinema.data.TmdbApi
import com.sharmadhiraj.cinema.data.TmdbMovieRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideTmdbApi(): TmdbApi {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val url = chain.request().url.newBuilder()
                    .addQueryParameter("api_key", BuildConfig.TMDB_API_KEY)
                    .build()
                chain.proceed(chain.request().newBuilder().url(url).build())
            }
            .build()
        val json = Json { ignoreUnknownKeys = true }
        return Retrofit.Builder()
            .baseUrl(TmdbApi.BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(TmdbApi::class.java)
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CinemaDatabase =
        Room.databaseBuilder(context, CinemaDatabase::class.java, "cinema.db").build()

    @Provides
    fun provideFavoriteDao(database: CinemaDatabase): FavoriteDao = database.favoriteDao()
}

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {

    @Binds
    fun bindMovieRepository(repository: TmdbMovieRepository): MovieRepository
}
