package id.husni.mokat.core.domain.usecase

import id.husni.mokat.core.domain.model.ActorDetail
import id.husni.mokat.core.domain.model.Genre
import id.husni.mokat.core.domain.model.MediaType
import id.husni.mokat.core.domain.model.MovieCategory
import id.husni.mokat.core.domain.model.MovieDetail
import id.husni.mokat.core.domain.model.MovieFilter
import id.husni.mokat.core.domain.model.Movies
import id.husni.mokat.core.domain.model.PaginatedMovies
import id.husni.mokat.core.domain.repository.IMoviesRepository
import id.husni.mokat.core.source.Resources
import kotlinx.coroutines.flow.Flow

class MoviesInteractor(private val moviesRepository: IMoviesRepository) : MoviesUseCase {
    override fun getAllMovies(): Flow<Resources<List<Movies>>> =
        moviesRepository.getAllMovies()

    override fun getCachedHomeMovies(): Flow<List<Movies>> =
        moviesRepository.getCachedHomeMovies()

    override fun getFavoriteMovies(): Flow<List<Movies>> =
        moviesRepository.getFavouriteMovies()

    override fun getWatchlistMovies(): Flow<List<Movies>> =
        moviesRepository.getWatchlistMovies()

    override fun isMovieFavorite(movieId: Int, mediaType: MediaType): Flow<Boolean> =
        moviesRepository.isMovieFavorite(movieId, mediaType)

    override fun isMovieWatchlist(movieId: Int, mediaType: MediaType): Flow<Boolean> =
        moviesRepository.isMovieWatchlist(movieId, mediaType)

    override fun setFavoriteMovies(movies: Movies, state: Boolean) =
        moviesRepository.setFavouriteMovies(movies, state)

    override fun setWatchlistMovies(movies: Movies, state: Boolean, knownSeasons: Int) =
        moviesRepository.setWatchlistMovies(movies, state, knownSeasons)

    override fun getMediaByCategory(
        mediaType: MediaType,
        category: MovieCategory,
        page: Int
    ): Flow<Resources<PaginatedMovies>> =
        moviesRepository.getMediaByCategory(mediaType, category, page)

    override fun searchMedia(
        mediaType: MediaType,
        query: String,
        page: Int
    ): Flow<Resources<PaginatedMovies>> = moviesRepository.searchMedia(mediaType, query, page)

    override fun getTrending(mediaType: MediaType): Flow<Resources<List<Movies>>> =
        moviesRepository.getTrending(mediaType)

    override fun getGenres(mediaType: MediaType): Flow<Resources<List<Genre>>> =
        moviesRepository.getGenres(mediaType)

    override fun discoverMedia(
        mediaType: MediaType,
        filter: MovieFilter,
        page: Int
    ): Flow<Resources<PaginatedMovies>> =
        moviesRepository.discoverMedia(mediaType, filter, page)

    override fun getMediaDetail(mediaType: MediaType, id: Int): Flow<Resources<MovieDetail>> =
        moviesRepository.getMediaDetail(mediaType, id)

    override fun getActorDetail(personId: Int): Flow<Resources<ActorDetail>> =
        moviesRepository.getActorDetail(personId)
}
