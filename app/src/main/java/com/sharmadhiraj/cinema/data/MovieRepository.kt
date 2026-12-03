package com.sharmadhiraj.cinema.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.sharmadhiraj.cinema.model.Movie
import com.sharmadhiraj.cinema.model.MovieCategory
import com.sharmadhiraj.cinema.model.MovieDetail
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

interface MovieRepository {
    fun movies(category: MovieCategory, query: String): Flow<PagingData<Movie>>
    suspend fun detail(id: Long): Result<MovieDetail>
    fun favorites(): Flow<List<Movie>>
    fun isFavorite(id: Long): Flow<Boolean>
    suspend fun toggleFavorite(movie: Movie)
}

class TmdbMovieRepository @Inject constructor(
    private val api: TmdbApi,
    private val favoriteDao: FavoriteDao,
) : MovieRepository {

    override fun movies(category: MovieCategory, query: String): Flow<PagingData<Movie>> =
        Pager(PagingConfig(pageSize = PAGE_SIZE)) {
            MoviePagingSource { page ->
                if (query.isBlank()) api.movies(category.path, page) else api.search(query, page)
            }
        }.flow

    override suspend fun detail(id: Long): Result<MovieDetail> =
        runCatching { api.detail(id).toMovieDetail() }

    override fun favorites(): Flow<List<Movie>> = favoriteDao.observeAll()

    override fun isFavorite(id: Long): Flow<Boolean> = favoriteDao.observeIsFavorite(id)

    override suspend fun toggleFavorite(movie: Movie) {
        if (favoriteDao.observeIsFavorite(movie.id).first()) {
            favoriteDao.delete(movie.id)
        } else {
            favoriteDao.insert(movie)
        }
    }

    private companion object {
        const val PAGE_SIZE = 20
    }
}
