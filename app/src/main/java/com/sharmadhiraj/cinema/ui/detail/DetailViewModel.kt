package com.sharmadhiraj.cinema.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharmadhiraj.cinema.data.MovieRepository
import com.sharmadhiraj.cinema.model.MovieDetail
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface DetailState {
    data object Loading : DetailState
    data object Error : DetailState
    data class Success(val movie: MovieDetail, val isFavorite: Boolean) : DetailState
}

@HiltViewModel(assistedFactory = DetailViewModel.Factory::class)
class DetailViewModel @AssistedInject constructor(
    @Assisted private val movieId: Long,
    private val repository: MovieRepository,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(movieId: Long): DetailViewModel
    }

    private val reloadCount = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<DetailState> = reloadCount
        .flatMapLatest { load() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailState.Loading)

    fun retry() {
        reloadCount.update { it + 1 }
    }

    fun toggleFavorite() {
        val success = state.value as? DetailState.Success ?: return
        viewModelScope.launch { repository.toggleFavorite(success.movie.toMovie()) }
    }

    private fun load(): Flow<DetailState> = flow {
        emit(DetailState.Loading)
        repository.detail(movieId).fold(
            onSuccess = { movie ->
                emitAll(repository.isFavorite(movieId).map { DetailState.Success(movie, it) })
            },
            onFailure = { emit(DetailState.Error) },
        )
    }
}
