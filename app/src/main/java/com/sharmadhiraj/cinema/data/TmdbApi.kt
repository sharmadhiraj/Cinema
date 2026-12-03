package com.sharmadhiraj.cinema.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {

    @GET("movie/{category}")
    suspend fun movies(
        @Path("category") category: String,
        @Query("page") page: Int,
    ): MoviePageDto

    @GET("search/movie")
    suspend fun search(
        @Query("query") query: String,
        @Query("page") page: Int,
    ): MoviePageDto

    @GET("movie/{id}")
    suspend fun detail(
        @Path("id") id: Long,
        @Query("append_to_response") append: String = "credits",
    ): MovieDetailDto

    companion object {
        const val BASE_URL = "https://api.themoviedb.org/3/"
    }
}

fun tmdbImageUrl(path: String?, size: String = "w500"): String? =
    path?.let { "https://image.tmdb.org/t/p/$size$it" }
