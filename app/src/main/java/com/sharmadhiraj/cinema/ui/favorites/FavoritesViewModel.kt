package com.sharmadhiraj.cinema.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharmadhiraj.cinema.data.MovieRepository
import com.sharmadhiraj.cinema.model.Movie
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    repository: MovieRepository,
) : ViewModel() {

    val favorites: StateFlow<List<Movie>?> = repository.favorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
