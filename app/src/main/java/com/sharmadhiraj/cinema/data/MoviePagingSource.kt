package com.sharmadhiraj.cinema.data

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.sharmadhiraj.cinema.model.Movie
import retrofit2.HttpException
import java.io.IOException

class MoviePagingSource(
    private val fetchPage: suspend (page: Int) -> MoviePageDto,
) : PagingSource<Int, Movie>() {

    override fun getRefreshKey(state: PagingState<Int, Movie>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Movie> {
        val page = params.key ?: 1
        return try {
            val response = fetchPage(page)
            LoadResult.Page(
                data = response.results.map { it.toMovie() },
                prevKey = null,
                nextKey = (page + 1).takeIf { page < response.totalPages },
            )
        } catch (error: IOException) {
            LoadResult.Error(error)
        } catch (error: HttpException) {
            LoadResult.Error(error)
        }
    }
}
