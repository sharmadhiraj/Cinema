package com.sharmadhiraj.cinema.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class Movie(
    @PrimaryKey val id: Long,
    val title: String,
    val posterPath: String?,
    val rating: Double,
)

enum class MovieCategory(val path: String) {
    Popular("popular"),
    TopRated("top_rated"),
}
