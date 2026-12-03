package com.sharmadhiraj.cinema.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.sharmadhiraj.cinema.R
import com.sharmadhiraj.cinema.data.tmdbImageUrl
import com.sharmadhiraj.cinema.model.CastMember
import com.sharmadhiraj.cinema.model.MovieDetail
import com.sharmadhiraj.cinema.ui.components.LoadingIndicator
import com.sharmadhiraj.cinema.ui.components.Rating
import com.sharmadhiraj.cinema.ui.components.StatusMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    movieId: Long,
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel<DetailViewModel, DetailViewModel.Factory>(
        creationCallback = { it.create(movieId) },
    ),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    (state as? DetailState.Success)?.let {
                        FavoriteButton(it.isFavorite, viewModel::toggleFavorite)
                    }
                },
            )
        },
    ) { padding ->
        val content = Modifier.padding(padding)
        when (val current = state) {
            DetailState.Loading -> LoadingIndicator(content)
            DetailState.Error -> StatusMessage(stringResource(R.string.error_loading), content, viewModel::retry)
            is DetailState.Success -> MovieContent(current.movie, content)
        }
    }
}

@Composable
private fun FavoriteButton(isFavorite: Boolean, onToggle: () -> Unit) {
    IconButton(onClick = onToggle) {
        Icon(
            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = stringResource(if (isFavorite) R.string.remove_favorite else R.string.add_favorite),
            tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MovieContent(movie: MovieDetail, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AsyncImage(
            model = tmdbImageUrl(movie.backdropPath ?: movie.posterPath, size = "w780"),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
        )
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(movie.title, style = MaterialTheme.typography.headlineMedium)
            MetaRow(movie)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                movie.genres.forEach { AssistChip(onClick = {}, label = { Text(it) }) }
            }
            Text(movie.overview, style = MaterialTheme.typography.bodyLarge)
        }
        if (movie.cast.isNotEmpty()) {
            CastRow(movie.cast)
        }
    }
}

@Composable
private fun MetaRow(movie: MovieDetail) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Rating(movie.rating)
        if (movie.year.isNotEmpty()) Text(movie.year, style = MaterialTheme.typography.bodySmall)
        movie.runtimeMinutes?.let {
            Text(
                text = stringResource(R.string.runtime_format, it / 60, it % 60),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun CastRow(cast: List<CastMember>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.cast),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(cast, key = { it.id }) { member ->
                Column(Modifier.width(80.dp), horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                    AsyncImage(
                        model = tmdbImageUrl(member.photoPath, size = "w185"),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(72.dp).clip(CircleShape),
                    )
                    Text(
                        text = member.name,
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
