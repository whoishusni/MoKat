package id.husni.mokat.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.husni.mokat.core.domain.model.MediaType
import id.husni.mokat.core.domain.model.MovieDetail
import id.husni.mokat.core.domain.model.Movies
import id.husni.mokat.core.domain.usecase.MoviesUseCase
import id.husni.mokat.core.source.Resources
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailMoviesViewModel(private val moviesUseCase: MoviesUseCase) : ViewModel() {

    private val _movieDetail = MutableStateFlow<Resources<MovieDetail>>(Resources.Loading())
    val movieDetail: StateFlow<Resources<MovieDetail>> = _movieDetail.asStateFlow()

    private var loadedKey: String? = null

    fun observeFavorite(movieId: Int, mediaType: MediaType): Flow<Boolean> =
        moviesUseCase.isMovieFavorite(movieId, mediaType)

    fun observeWatchlist(movieId: Int, mediaType: MediaType): Flow<Boolean> =
        moviesUseCase.isMovieWatchlist(movieId, mediaType)

    fun loadMovieDetail(movieId: Int, mediaType: MediaType) {
        val key = "${mediaType.name}_$movieId"
        if (loadedKey == key) return
        loadedKey = key
        viewModelScope.launch {
            moviesUseCase.getMediaDetail(mediaType, movieId).collect { result ->
                _movieDetail.value = result
            }
        }
    }

    fun setFavourite(movies: Movies, newStatus: Boolean) =
        moviesUseCase.setFavoriteMovies(movies, newStatus)

    fun setWatchlist(movies: Movies, newStatus: Boolean, knownSeasons: Int = 0) =
        moviesUseCase.setWatchlistMovies(movies, newStatus, knownSeasons)
}
