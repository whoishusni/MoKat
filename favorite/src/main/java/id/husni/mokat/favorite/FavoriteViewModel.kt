package id.husni.mokat.favorite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.husni.mokat.core.domain.model.Movies
import id.husni.mokat.core.domain.usecase.MoviesUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class FavoriteViewModel(moviesUseCase: MoviesUseCase) : ViewModel() {
    val getAllFavorite: StateFlow<List<Movies>> = moviesUseCase.getFavoriteMovies()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
}
