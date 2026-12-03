package com.sharmadhiraj.cinema.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.sharmadhiraj.cinema.model.Movie
import com.sharmadhiraj.cinema.ui.components.MovieCard
import com.sharmadhiraj.cinema.ui.theme.CinemaTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MovieCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val movie = Movie(id = 1, title = "Arrival", posterPath = null, rating = 7.9)

    @Test
    fun showsTitleAndRating() {
        composeRule.setContent { CinemaTheme { MovieCard(movie, onClick = {}) } }

        composeRule.onNodeWithText("Arrival").assertIsDisplayed()
        composeRule.onNodeWithText("7.9").assertIsDisplayed()
    }

    @Test
    fun invokesCallbackOnClick() {
        var clicked = false
        composeRule.setContent { CinemaTheme { MovieCard(movie, onClick = { clicked = true }) } }

        composeRule.onNodeWithText("Arrival").performClick()

        assertTrue(clicked)
    }
}
