package com.sharmadhiraj.cinema.ui.detail

import androidx.paging.PagingData
import app.cash.turbine.test
import com.sharmadhiraj.cinema.data.MovieRepository
import com.sharmadhiraj.cinema.model.Movie
import com.sharmadhiraj.cinema.model.MovieCategory
import com.sharmadhiraj.cinema.model.MovieDetail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun loadsMovieAsNotFavorite() = runTest {
        val viewModel = DetailViewModel(movie.id, FakeRepository(Result.success(movie)))

        viewModel.state.test {
            assertEquals(DetailState.Success(movie, isFavorite = false), expectMostRecentItem())
        }
    }

    @Test
    fun emitsErrorWhenLoadingFails() = runTest {
        val viewModel = DetailViewModel(movie.id, FakeRepository(Result.failure(IOException())))

        viewModel.state.test {
            assertEquals(DetailState.Error, expectMostRecentItem())
        }
    }

    @Test
    fun toggleFavoriteFlipsFavoriteState() = runTest {
        val viewModel = DetailViewModel(movie.id, FakeRepository(Result.success(movie)))

        viewModel.state.test {
            expectMostRecentItem()
            viewModel.toggleFavorite()
            assertTrue((awaitItem() as DetailState.Success).isFavorite)
            viewModel.toggleFavorite()
            assertFalse((awaitItem() as DetailState.Success).isFavorite)
        }
    }

    private val movie = MovieDetail(
        id = 1,
        title = "Arrival",
        posterPath = null,
        backdropPath = null,
        overview = "Aliens land.",
        rating = 7.9,
        year = "2016",
        runtimeMinutes = 116,
        genres = listOf("Drama", "Science Fiction"),
        cast = emptyList(),
    )

    private class FakeRepository(private val detail: Result<MovieDetail>) : MovieRepository {

        private val favorites = MutableStateFlow<List<Movie>>(emptyList())

        override fun movies(category: MovieCategory, query: String): Flow<PagingData<Movie>> = emptyFlow()

        override suspend fun detail(id: Long) = detail

        override fun favorites(): Flow<List<Movie>> = favorites

        override fun isFavorite(id: Long): Flow<Boolean> = favorites.map { list -> list.any { it.id == id } }

        override suspend fun toggleFavorite(movie: Movie) {
            favorites.value =
                if (favorites.value.any { it.id == movie.id }) favorites.value - movie else favorites.value + movie
        }
    }
}
