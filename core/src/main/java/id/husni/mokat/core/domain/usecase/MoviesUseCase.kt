package id.husni.mokat.core.domain.usecase

import id.husni.mokat.core.domain.model.ActorDetail
import id.husni.mokat.core.domain.model.Genre
import id.husni.mokat.core.domain.model.MediaType
import id.husni.mokat.core.domain.model.MovieCategory
import id.husni.mokat.core.domain.model.MovieDetail
import id.husni.mokat.core.domain.model.MovieFilter
import id.husni.mokat.core.domain.model.Movies
import id.husni.mokat.core.domain.model.PaginatedMovies
import id.husni.mokat.core.source.Resources
import kotlinx.coroutines.flow.Flow

interface MoviesUseCase {
    fun getAllMovies(): Flow<Resources<List<Movies>>>
    fun getCachedHomeMovies(): Flow<List<Movies>>
    fun getFavoriteMovies(): Flow<List<Movies>>
    fun getWatchlistMovies(): Flow<List<Movies>>
    fun isMovieFavorite(movieId: Int, mediaType: MediaType): Flow<Boolean>
    fun isMovieWatchlist(movieId: Int, mediaType: MediaType): Flow<Boolean>
    fun setFavoriteMovies(movies: Movies, state: Boolean)
    fun setWatchlistMovies(movies: Movies, state: Boolean, knownSeasons: Int = 0)
    fun getMediaByCategory(
        mediaType: MediaType,
        category: MovieCategory,
        page: Int
    ): Flow<Resources<PaginatedMovies>>
    fun searchMedia(mediaType: MediaType, query: String, page: Int): Flow<Resources<PaginatedMovies>>
    fun getTrending(mediaType: MediaType): Flow<Resources<List<Movies>>>
    fun getGenres(mediaType: MediaType): Flow<Resources<List<Genre>>>
    fun discoverMedia(
        mediaType: MediaType,
        filter: MovieFilter,
        page: Int
    ): Flow<Resources<PaginatedMovies>>
    fun getMediaDetail(mediaType: MediaType, id: Int): Flow<Resources<MovieDetail>>
    fun getActorDetail(personId: Int): Flow<Resources<ActorDetail>>
}
