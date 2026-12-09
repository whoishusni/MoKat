package id.husni.mokat.core.source.remote.response

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class MovieResponse(
    @field:SerializedName("page")
    val page: Int = 1,

    @field:SerializedName("total_pages")
    val totalPages: Int = 1,

    @field:SerializedName("results")
    val results: List<MoviesItem> = emptyList()
) : Parcelable

@Parcelize
data class MoviesItem(
    @field:SerializedName("backdrop_path")
    val backdropPath: String? = null,

    @field:SerializedName("overview")
    val overview: String? = null,

    @field:SerializedName("release_date")
    val releaseDate: String? = null,

    @field:SerializedName("first_air_date")
    val firstAirDate: String? = null,

    @field:SerializedName("vote_average")
    val voteAverage: Double = 0.0,

    @field:SerializedName("id")
    val id: Int,

    @field:SerializedName("title")
    val title: String? = null,

    @field:SerializedName("name")
    val name: String? = null,

    @field:SerializedName("poster_path")
    val posterPath: String? = null,

    @field:SerializedName("media_type")
    val mediaType: String? = null
) : Parcelable

data class MovieDetailResponse(
    @field:SerializedName("id")
    val id: Int,

    @field:SerializedName("runtime")
    val runtime: Int? = null,

    @field:SerializedName("episode_run_time")
    val episodeRunTime: List<Int> = emptyList(),

    @field:SerializedName("number_of_seasons")
    val numberOfSeasons: Int? = null,

    @field:SerializedName("genres")
    val genres: List<GenreItem> = emptyList(),

    @field:SerializedName("credits")
    val credits: CreditsResponse? = null,

    @field:SerializedName("videos")
    val videos: VideosResponse? = null,

    @field:SerializedName("similar")
    val similar: MovieResponse? = null
)

data class GenreListResponse(
    @field:SerializedName("genres")
    val genres: List<GenreItem> = emptyList()
)

data class GenreItem(
    @field:SerializedName("id")
    val id: Int,

    @field:SerializedName("name")
    val name: String
)

data class CreditsResponse(
    @field:SerializedName("cast")
    val cast: List<CastItem> = emptyList()
)

data class CastItem(
    @field:SerializedName("id")
    val id: Int,

    @field:SerializedName("name")
    val name: String? = null,

    @field:SerializedName("character")
    val character: String? = null,

    @field:SerializedName("profile_path")
    val profilePath: String? = null
)

data class VideosResponse(
    @field:SerializedName("results")
    val results: List<VideoItem> = emptyList()
)

data class VideoItem(
    @field:SerializedName("key")
    val key: String? = null,

    @field:SerializedName("site")
    val site: String? = null,

    @field:SerializedName("type")
    val type: String? = null
)

data class ActorDetailResponse(
    @field:SerializedName("id")
    val id: Int,

    @field:SerializedName("name")
    val name: String? = null,

    @field:SerializedName("biography")
    val biography: String? = null,

    @field:SerializedName("birthday")
    val birthday: String? = null,

    @field:SerializedName("place_of_birth")
    val placeOfBirth: String? = null,

    @field:SerializedName("known_for_department")
    val knownForDepartment: String? = null,

    @field:SerializedName("profile_path")
    val profilePath: String? = null,

    @field:SerializedName("combined_credits")
    val combinedCredits: MovieCreditsResponse? = null
)

data class MovieCreditsResponse(
    @field:SerializedName("cast")
    val cast: List<MoviesItem> = emptyList()
)
