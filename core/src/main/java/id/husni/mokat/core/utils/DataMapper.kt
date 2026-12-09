package id.husni.mokat.core.utils

import id.husni.mokat.core.domain.model.ActorDetail
import id.husni.mokat.core.domain.model.CastMember
import id.husni.mokat.core.domain.model.Genre
import id.husni.mokat.core.domain.model.MediaType
import id.husni.mokat.core.domain.model.MovieDetail
import id.husni.mokat.core.domain.model.Movies
import id.husni.mokat.core.source.local.entity.MoviesEntity
import id.husni.mokat.core.source.remote.response.ActorDetailResponse
import id.husni.mokat.core.source.remote.response.GenreItem
import id.husni.mokat.core.source.remote.response.MovieDetailResponse
import id.husni.mokat.core.source.remote.response.MoviesItem

object DataMapper {
    fun mapResponseToEntities(
        input: List<MoviesItem>,
        isCachedHome: Boolean = false
    ): List<MoviesEntity> = input.map {
        MoviesEntity(
            id = it.id,
            mediaType = MediaType.MOVIE.name,
            title = it.title ?: it.name.orEmpty(),
            releaseDate = it.releaseDate ?: it.firstAirDate.orEmpty(),
            voteAverage = it.voteAverage,
            overview = it.overview.orEmpty(),
            backdropPath = it.backdropPath.orEmpty(),
            posterPath = it.posterPath.orEmpty(),
            isFavorite = false,
            isCachedHome = isCachedHome
        )
    }

    fun mapResponseToDomain(
        input: List<MoviesItem>,
        defaultMediaType: MediaType = MediaType.MOVIE
    ): List<Movies> =
        input.map {
            val resolvedType = when {
                it.mediaType.equals("tv", ignoreCase = true) -> MediaType.TV
                it.mediaType.equals("movie", ignoreCase = true) -> MediaType.MOVIE
                else -> defaultMediaType
            }
            Movies(
                id = it.id,
                title = it.title ?: it.name.orEmpty(),
                releaseDate = it.releaseDate ?: it.firstAirDate.orEmpty(),
                voteAverage = it.voteAverage,
                overview = it.overview.orEmpty(),
                backdropPath = it.backdropPath.orEmpty(),
                posterPath = it.posterPath.orEmpty(),
                isFavorite = false,
                mediaType = resolvedType
            )
        }

    fun mapEntitiesToDomain(input: List<MoviesEntity>): List<Movies> =
        input.map {
            val resolvedType = if (it.mediaType == MediaType.TV.name) MediaType.TV else MediaType.MOVIE
            Movies(
                id = it.id,
                title = it.title,
                releaseDate = it.releaseDate,
                voteAverage = it.voteAverage,
                overview = it.overview,
                backdropPath = it.backdropPath,
                posterPath = it.posterPath,
                isFavorite = it.isFavorite,
                mediaType = resolvedType,
                isWatchlist = it.isWatchlist
            )
        }

    fun mapDomainToEntity(input: Movies) = MoviesEntity(
        id = input.id,
        mediaType = input.mediaType.name,
        title = input.title,
        releaseDate = input.releaseDate,
        voteAverage = input.voteAverage,
        overview = input.overview,
        backdropPath = input.backdropPath,
        posterPath = input.posterPath,
        isFavorite = input.isFavorite
    )

    fun mapGenresToDomain(input: List<GenreItem>): List<Genre> =
        input.map { Genre(id = it.id, name = it.name) }

    fun mapDetailResponseToDomain(
        input: MovieDetailResponse,
        mediaType: MediaType = MediaType.MOVIE
    ): MovieDetail {
        val genres = input.genres.map { it.name }
        val cast = input.credits?.cast.orEmpty().map {
            CastMember(
                id = it.id,
                name = it.name.orEmpty(),
                character = it.character.orEmpty(),
                profilePath = it.profilePath.orEmpty()
            )
        }
        val videos = input.videos?.results.orEmpty()
        val trailerKey = videos
            .firstOrNull { it.site.equals("YouTube", ignoreCase = true) && it.type.equals("Trailer", ignoreCase = true) }
            ?.key
            ?: videos.firstOrNull { it.site.equals("YouTube", ignoreCase = true) && it.type.equals("Teaser", ignoreCase = true) }
                ?.key
        val similarMovies = mapResponseToDomain(input.similar?.results.orEmpty(), mediaType)
        val runtime = input.runtime ?: input.episodeRunTime.firstOrNull()

        return MovieDetail(
            id = input.id,
            runtime = runtime,
            genres = genres,
            cast = cast,
            trailerKey = trailerKey,
            similarMovies = similarMovies,
            numberOfSeasons = input.numberOfSeasons
        )
    }

    fun mapActorResponseToDomain(input: ActorDetailResponse): ActorDetail {
        val movies = mapResponseToDomain(input.combinedCredits?.cast.orEmpty())
            .filter { it.title.isNotBlank() }
            .distinctBy { "${it.mediaType.name}_${it.id}" }
            .sortedByDescending { it.voteAverage }
        return ActorDetail(
            id = input.id,
            name = input.name.orEmpty(),
            biography = input.biography.orEmpty(),
            birthday = input.birthday?.takeIf { it.isNotBlank() },
            placeOfBirth = input.placeOfBirth?.takeIf { it.isNotBlank() },
            knownForDepartment = input.knownForDepartment?.takeIf { it.isNotBlank() },
            profilePath = input.profilePath.orEmpty(),
            movies = movies
        )
    }
}
