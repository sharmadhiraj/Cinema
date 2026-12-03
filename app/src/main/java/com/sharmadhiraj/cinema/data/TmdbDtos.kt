package com.sharmadhiraj.cinema.data

import com.sharmadhiraj.cinema.model.CastMember
import com.sharmadhiraj.cinema.model.Movie
import com.sharmadhiraj.cinema.model.MovieDetail
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MoviePageDto(
    val results: List<MovieDto>,
    @SerialName("total_pages") val totalPages: Int,
)

@Serializable
data class MovieDto(
    val id: Long,
    val title: String,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("vote_average") val rating: Double = 0.0,
) {
    fun toMovie() = Movie(id, title, posterPath, rating)
}

@Serializable
data class MovieDetailDto(
    val id: Long,
    val title: String,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    val overview: String = "",
    @SerialName("vote_average") val rating: Double = 0.0,
    @SerialName("release_date") val releaseDate: String = "",
    val runtime: Int? = null,
    val genres: List<GenreDto> = emptyList(),
    val credits: CreditsDto = CreditsDto(),
) {
    fun toMovieDetail() = MovieDetail(
        id = id,
        title = title,
        posterPath = posterPath,
        backdropPath = backdropPath,
        overview = overview,
        rating = rating,
        year = releaseDate.take(4),
        runtimeMinutes = runtime?.takeIf { it > 0 },
        genres = genres.map { it.name },
        cast = credits.cast.take(MAX_CAST).map { it.toCastMember() },
    )
}

private const val MAX_CAST = 15

@Serializable
data class GenreDto(val name: String)

@Serializable
data class CreditsDto(val cast: List<CastDto> = emptyList())

@Serializable
data class CastDto(
    val id: Long,
    val name: String,
    val character: String = "",
    @SerialName("profile_path") val profilePath: String? = null,
) {
    fun toCastMember() = CastMember(id, name, character, profilePath)
}
