package id.husni.mokat.core.domain.model

enum class MediaType(val path: String, val label: String) {
    MOVIE("movie", "Movies"),
    TV("tv", "TV Shows")
}

enum class MovieCategory(
    private val moviePath: String,
    private val movieLabel: String,
    private val tvPath: String,
    private val tvLabel: String
) {
    POPULAR("popular", "Popular", "popular", "Popular"),
    NOW_PLAYING("now_playing", "Now Playing", "airing_today", "Airing Today"),
    TOP_RATED("top_rated", "Top Rated", "top_rated", "Top Rated"),
    UPCOMING("upcoming", "Upcoming", "on_the_air", "On The Air");

    fun pathFor(mediaType: MediaType): String =
        if (mediaType == MediaType.MOVIE) moviePath else tvPath

    fun labelFor(mediaType: MediaType): String =
        if (mediaType == MediaType.MOVIE) movieLabel else tvLabel
}

data class Genre(
    val id: Int,
    val name: String
)

enum class SortOption(val label: String) {
    POPULARITY("Popularity"),
    RATING("Highest Rated"),
    NEWEST("Newest");

    fun apiValue(mediaType: MediaType): String = when (this) {
        POPULARITY -> "popularity.desc"
        RATING -> "vote_average.desc"
        NEWEST -> if (mediaType == MediaType.MOVIE) "primary_release_date.desc" else "first_air_date.desc"
    }
}

data class MovieFilter(
    val sortBy: SortOption = SortOption.POPULARITY,
    val genreId: Int? = null,
    val year: Int? = null
) {
    val isActive: Boolean
        get() = sortBy != SortOption.POPULARITY || genreId != null || year != null
}

data class PaginatedMovies(
    val page: Int,
    val totalPages: Int,
    val movies: List<Movies>
)

data class CastMember(
    val id: Int,
    val name: String,
    val character: String,
    val profilePath: String
)

data class MovieDetail(
    val id: Int,
    val runtime: Int?,
    val genres: List<String>,
    val cast: List<CastMember>,
    val trailerKey: String?,
    val similarMovies: List<Movies> = emptyList(),
    val numberOfSeasons: Int? = null
)

data class ActorDetail(
    val id: Int,
    val name: String,
    val biography: String,
    val birthday: String?,
    val placeOfBirth: String?,
    val knownForDepartment: String?,
    val profilePath: String,
    val movies: List<Movies>
)
