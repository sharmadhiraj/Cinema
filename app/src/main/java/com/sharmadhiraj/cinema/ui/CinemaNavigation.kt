package com.sharmadhiraj.cinema.ui

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import com.sharmadhiraj.cinema.R
import com.sharmadhiraj.cinema.ui.detail.DetailScreen
import com.sharmadhiraj.cinema.ui.favorites.FavoritesScreen
import com.sharmadhiraj.cinema.ui.home.HomeScreen
import kotlinx.serialization.Serializable

@Serializable
private data object Home : NavKey

@Serializable
private data object Favorites : NavKey

@Serializable
private data class Detail(val movieId: Long) : NavKey

private enum class Tab(val key: NavKey, val labelRes: Int, val icon: ImageVector) {
    Movies(Home, R.string.tab_home, Icons.Default.Home),
    Saved(Favorites, R.string.tab_favorites, Icons.Default.Favorite),
}

@Composable
fun CinemaNavigation() {
    val backStack = rememberNavBackStack(Home)
    val current = backStack.lastOrNull()

    Scaffold(
        bottomBar = {
            if (Tab.entries.any { it.key == current }) {
                NavigationBar {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = tab.key == current,
                            onClick = { backStack.select(tab.key) },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(stringResource(tab.labelRes)) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavDisplay(
            backStack = backStack,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
            onBack = { backStack.removeAt(backStack.lastIndex) },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entry<Home> { HomeScreen(onMovieClick = { backStack.add(Detail(it)) }) }
                entry<Favorites> { FavoritesScreen(onMovieClick = { backStack.add(Detail(it)) }) }
                entry<Detail> { key ->
                    DetailScreen(key.movieId, onBack = { backStack.removeAt(backStack.lastIndex) })
                }
            },
        )
    }
}

private fun NavBackStack<NavKey>.select(key: NavKey) {
    when {
        key == Home -> while (size > 1) removeAt(lastIndex)
        lastOrNull() != key -> add(key)
    }
}
