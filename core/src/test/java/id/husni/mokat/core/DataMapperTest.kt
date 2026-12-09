package id.husni.mokat.core

import id.husni.mokat.core.domain.model.MediaType
import id.husni.mokat.core.source.remote.response.ActorDetailResponse
import id.husni.mokat.core.source.remote.response.CastItem
import id.husni.mokat.core.source.remote.response.CreditsResponse
import id.husni.mokat.core.source.remote.response.GenreItem
import id.husni.mokat.core.source.remote.response.MovieCreditsResponse
import id.husni.mokat.core.source.remote.response.MovieDetailResponse
import id.husni.mokat.core.source.remote.response.MovieResponse
import id.husni.mokat.core.source.remote.response.MoviesItem
import id.husni.mokat.core.source.remote.response.VideoItem
import id.husni.mokat.core.source.remote.response.VideosResponse
import id.husni.mokat.core.utils.DataMapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DataMapperTest {

    @Test
    fun `mapResponseToDomain handles nullable fields safely`() {
        val items = listOf(
            MoviesItem(
                id = 42,
                title = null,
                overview = null,
                releaseDate = null,
                voteAverage = 7.5,
                backdropPath = null,
                posterPath = null
            )
        )

        val mapped = DataMapper.mapResponseToDomain(items)
        assertEquals(1, mapped.size)
        assertEquals(42, mapped[0].id)
        assertEquals("", mapped[0].title)
        assertEquals("", mapped[0].overview)
        assertEquals("", mapped[0].releaseDate)
        assertEquals("", mapped[0].backdropPath)
        assertEquals("", mapped[0].posterPath)
    }

    @Test
    fun `mapDetailResponseToDomain extracts genres runtime cast and youtube trailer`() {
        val response = MovieDetailResponse(
            id = 100,
            runtime = 148,
            genres = listOf(GenreItem(1, "Action"), GenreItem(2, "Sci-Fi")),
            credits = CreditsResponse(
                cast = listOf(
                    CastItem(id = 10, name = "Actor A", character = "Hero", profilePath = "/a.jpg")
                )
            ),
            videos = VideosResponse(
                results = listOf(
                    VideoItem(key = "vimeo123", site = "Vimeo", type = "Trailer"),
                    VideoItem(key = "ytTeaser", site = "YouTube", type = "Teaser"),
                    VideoItem(key = "ytTrailer", site = "YouTube", type = "Trailer")
                )
            )
        )

        val detail = DataMapper.mapDetailResponseToDomain(response)
        assertEquals(148, detail.runtime)
        assertEquals(listOf("Action", "Sci-Fi"), detail.genres)
        assertEquals(1, detail.cast.size)
        assertEquals("Actor A", detail.cast[0].name)
        assertEquals("Hero", detail.cast[0].character)
        assertEquals("ytTrailer", detail.trailerKey)
    }

    @Test
    fun `mapDetailResponseToDomain falls back to YouTube teaser when no trailer`() {
        val response = MovieDetailResponse(
            id = 101,
            runtime = null,
            videos = VideosResponse(
                results = listOf(
                    VideoItem(key = "ytTeaser", site = "YouTube", type = "Teaser")
                )
            )
        )

        val detail = DataMapper.mapDetailResponseToDomain(response)
        assertNull(detail.runtime)
        assertEquals("ytTeaser", detail.trailerKey)
    }

    @Test
    fun `mapDetailResponseToDomain maps similar movies`() {
        val response = MovieDetailResponse(
            id = 102,
            similar = MovieResponse(
                results = listOf(
                    MoviesItem(id = 201, title = "Similar One", voteAverage = 7.1)
                )
            )
        )

        val detail = DataMapper.mapDetailResponseToDomain(response)
        assertEquals(1, detail.similarMovies.size)
        assertEquals(201, detail.similarMovies[0].id)
        assertEquals("Similar One", detail.similarMovies[0].title)
    }

    @Test
    fun `mapActorResponseToDomain deduplicates and sorts filmography`() {
        val response = ActorDetailResponse(
            id = 55,
            name = "Actor X",
            biography = "Bio",
            birthday = "",
            placeOfBirth = "Jakarta",
            knownForDepartment = "Acting",
            profilePath = "/p.jpg",
            combinedCredits = MovieCreditsResponse(
                cast = listOf(
                    MoviesItem(id = 1, title = "Low Rated", voteAverage = 5.0, mediaType = "movie"),
                    MoviesItem(id = 2, name = "High Rated TV", voteAverage = 8.9, mediaType = "tv"),
                    MoviesItem(id = 1, title = "Duplicate", voteAverage = 5.0, mediaType = "movie")
                )
            )
        )

        val actor = DataMapper.mapActorResponseToDomain(response)
        assertEquals("Actor X", actor.name)
        assertNull(actor.birthday)
        assertEquals("Jakarta", actor.placeOfBirth)
        assertEquals(2, actor.movies.size)
        assertEquals(2, actor.movies[0].id)
        assertEquals(MediaType.TV, actor.movies[0].mediaType)
        assertEquals("High Rated TV", actor.movies[0].title)
        assertEquals(1, actor.movies[1].id)
        assertEquals(MediaType.MOVIE, actor.movies[1].mediaType)
    }
}
