package com.sharmadhiraj.cinema.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.sharmadhiraj.cinema.R
import com.sharmadhiraj.cinema.model.Movie
import com.sharmadhiraj.cinema.model.MovieCategory
import com.sharmadhiraj.cinema.ui.components.LoadingIndicator
import com.sharmadhiraj.cinema.ui.components.MovieCard
import com.sharmadhiraj.cinema.ui.components.StatusMessage

@Composable
fun HomeScreen(
    onMovieClick: (Long) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val category by viewModel.category.collectAsStateWithLifecycle()
    val movies = viewModel.movies.collectAsLazyPagingItems()

    Scaffold(
        topBar = { SearchField(query, viewModel::onQueryChange) },
    ) { padding ->
        Column(Modifier.padding(padding)) {
            if (query.isBlank()) {
                CategoryTabs(category, viewModel::onCategoryChange)
            }
            MovieGrid(movies, onMovieClick)
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = { Text(stringResource(R.string.search_hint)) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.clear_search))
                }
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

@Composable
private fun CategoryTabs(selected: MovieCategory, onSelect: (MovieCategory) -> Unit) {
    PrimaryTabRow(selectedTabIndex = selected.ordinal) {
        MovieCategory.entries.forEach { category ->
            Tab(
                selected = category == selected,
                onClick = { onSelect(category) },
                text = { Text(stringResource(category.labelRes)) },
            )
        }
    }
}

@Composable
private fun MovieGrid(movies: LazyPagingItems<Movie>, onMovieClick: (Long) -> Unit) {
    val refresh = movies.loadState.refresh
    val append = movies.loadState.append
    when {
        refresh is LoadState.Loading && movies.itemCount == 0 -> LoadingIndicator()
        refresh is LoadState.Error -> StatusMessage(stringResource(R.string.error_loading), onRetry = movies::retry)
        refresh is LoadState.NotLoading && movies.itemCount == 0 -> StatusMessage(stringResource(R.string.no_results))
        else -> LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 120.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(movies.itemCount) { index ->
                movies[index]?.let { movie -> MovieCard(movie, onClick = { onMovieClick(movie.id) }) }
            }
            if (append !is LoadState.NotLoading) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        if (append is LoadState.Error) {
                            Button(onClick = movies::retry) { Text(stringResource(R.string.retry)) }
                        } else {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }
    }
}

private val MovieCategory.labelRes: Int
    get() = when (this) {
        MovieCategory.Popular -> R.string.category_popular
        MovieCategory.TopRated -> R.string.category_top_rated
    }
