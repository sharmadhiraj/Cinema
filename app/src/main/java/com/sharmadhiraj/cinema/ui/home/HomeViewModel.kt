package com.sharmadhiraj.cinema.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.sharmadhiraj.cinema.data.MovieRepository
import com.sharmadhiraj.cinema.model.Movie
import com.sharmadhiraj.cinema.model.MovieCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    repository: MovieRepository,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _category = MutableStateFlow(MovieCategory.Popular)
    val category: StateFlow<MovieCategory> = _category.asStateFlow()

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val movies: Flow<PagingData<Movie>> = combine(
        _category,
        _query.debounce { if (it.isEmpty()) 0 else SEARCH_DEBOUNCE_MS },
    ) { category, query -> category to query.trim() }
        .distinctUntilChanged()
        .flatMapLatest { (category, query) -> repository.movies(category, query) }
        .cachedIn(viewModelScope)

    fun onQueryChange(query: String) {
        _query.value = query
    }

    fun onCategoryChange(category: MovieCategory) {
        _category.value = category
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 400L
    }
}
