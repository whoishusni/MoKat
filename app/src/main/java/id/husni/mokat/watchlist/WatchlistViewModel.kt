package id.husni.mokat.watchlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.husni.mokat.core.domain.model.Movies
import id.husni.mokat.core.domain.usecase.MoviesUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class WatchlistViewModel(moviesUseCase: MoviesUseCase) : ViewModel() {
    val watchlistMovies: StateFlow<List<Movies>> = moviesUseCase.getWatchlistMovies()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
}
