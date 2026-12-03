package com.sharmadhiraj.cinema.model

data class MovieDetail(
    val id: Long,
    val title: String,
    val posterPath: String?,
    val backdropPath: String?,
    val overview: String,
    val rating: Double,
    val year: String,
    val runtimeMinutes: Int?,
    val genres: List<String>,
    val cast: List<CastMember>,
) {
    fun toMovie() = Movie(id, title, posterPath, rating)
}

data class CastMember(
    val id: Long,
    val name: String,
    val character: String,
    val photoPath: String?,
)
