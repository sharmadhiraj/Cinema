package com.sharmadhiraj.cinema.data

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TmdbDtosTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun mapsMovieDetailWithCreditsAndMissingFields() {
        val dto = json.decodeFromString<MovieDetailDto>(
            """
            {"id": 7, "title": "Heat", "release_date": "1995-12-15", "runtime": 170,
             "genres": [{"id": 1, "name": "Crime"}],
             "credits": {"cast": [{"id": 3, "name": "Al Pacino", "character": "Vincent"}]},
             "unknown": true}
            """.trimIndent(),
        )

        val movie = dto.toMovieDetail()

        assertEquals("1995", movie.year)
        assertEquals(170, movie.runtimeMinutes)
        assertEquals(listOf("Crime"), movie.genres)
        assertEquals("Al Pacino", movie.cast.single().name)
        assertNull(movie.posterPath)
    }

    @Test
    fun buildsImageUrlOnlyWhenPathExists() {
        assertEquals("https://image.tmdb.org/t/p/w500/a.jpg", tmdbImageUrl("/a.jpg"))
        assertNull(tmdbImageUrl(null))
    }
}
