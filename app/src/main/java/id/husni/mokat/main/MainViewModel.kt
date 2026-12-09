package id.husni.mokat.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.husni.mokat.core.domain.model.Genre
import id.husni.mokat.core.domain.model.MediaType
import id.husni.mokat.core.domain.model.MovieCategory
import id.husni.mokat.core.domain.model.MovieFilter
import id.husni.mokat.core.domain.model.Movies
import id.husni.mokat.core.domain.usecase.MoviesUseCase
import id.husni.mokat.core.source.Resources
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val mediaType: MediaType = MediaType.MOVIE,
    val selectedCategory: MovieCategory = MovieCategory.POPULAR,
    val searchQuery: String = "",
    val filter: MovieFilter = MovieFilter(),
    val isFilterSheetOpen: Boolean = false,
    val trending: List<Movies> = emptyList(),
    val genres: List<Genre> = emptyList(),
    val movies: List<Movies> = emptyList(),
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null
)

class MainViewModel(private val moviesUseCase: MoviesUseCase) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var trendingJob: Job? = null
    private var genresJob: Job? = null
    private var searchDebounceJob: Job? = null

    init {
        loadTrendingAndGenres(MediaType.MOVIE)
        loadMovies(page = 1)
    }

    fun onMediaTypeSelected(mediaType: MediaType) {
        if (_uiState.value.mediaType == mediaType) return
        _uiState.update {
            it.copy(
                mediaType = mediaType,
                filter = MovieFilter(),
                trending = emptyList(),
                genres = emptyList(),
                movies = emptyList(),
                currentPage = 1,
                totalPages = 1,
                isLoading = true,
                errorMessage = null
            )
        }
        loadTrendingAndGenres(mediaType)
        loadMovies(page = 1)
    }

    fun onCategorySelected(category: MovieCategory) {
        if (_uiState.value.selectedCategory == category &&
            _uiState.value.searchQuery.isBlank() &&
            !_uiState.value.filter.isActive
        ) return

        _uiState.update {
            it.copy(
                selectedCategory = category,
                filter = MovieFilter(),
                movies = emptyList(),
                currentPage = 1,
                totalPages = 1,
                isLoading = true,
                errorMessage = null
            )
        }
        loadMovies(page = 1)
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update {
            it.copy(
                searchQuery = query,
                filter = if (query.isNotBlank()) MovieFilter() else it.filter
            )
        }
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(400L)
            _uiState.update {
                it.copy(
                    movies = emptyList(),
                    currentPage = 1,
                    totalPages = 1,
                    isLoading = true,
                    errorMessage = null
                )
            }
            loadMovies(page = 1)
        }
    }

    fun onOpenFilterSheet() {
        _uiState.update { it.copy(isFilterSheetOpen = true) }
    }

    fun onDismissFilterSheet() {
        _uiState.update { it.copy(isFilterSheetOpen = false) }
    }

    fun onApplyFilter(filter: MovieFilter) {
        searchDebounceJob?.cancel()
        _uiState.update {
            it.copy(
                searchQuery = "",
                filter = filter,
                isFilterSheetOpen = false,
                movies = emptyList(),
                currentPage = 1,
                totalPages = 1,
                isLoading = true,
                errorMessage = null
            )
        }
        loadMovies(page = 1)
    }

    fun refresh() {
        _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
        loadTrendingAndGenres(_uiState.value.mediaType)
        loadMovies(page = 1, isRefresh = true)
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (state.isLoading || state.isRefreshing || state.isLoadingMore) return
        if (state.currentPage >= state.totalPages) return

        _uiState.update { it.copy(isLoadingMore = true, errorMessage = null) }
        loadMovies(page = state.currentPage + 1, isLoadMore = true)
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun loadTrendingAndGenres(mediaType: MediaType) {
        trendingJob?.cancel()
        trendingJob = viewModelScope.launch {
            moviesUseCase.getTrending(mediaType).collect { result ->
                if (result is Resources.Success) {
                    _uiState.update { it.copy(trending = result.data.orEmpty().take(5)) }
                }
            }
        }
        genresJob?.cancel()
        genresJob = viewModelScope.launch {
            moviesUseCase.getGenres(mediaType).collect { result ->
                if (result is Resources.Success) {
                    _uiState.update { it.copy(genres = result.data.orEmpty()) }
                }
            }
        }
    }

    private fun loadMovies(
        page: Int,
        isRefresh: Boolean = false,
        isLoadMore: Boolean = false
    ) {
        if (page == 1) {
            loadJob?.cancel()
        }
        loadJob = viewModelScope.launch {
            val stateSnapshot = _uiState.value
            val query = stateSnapshot.searchQuery.trim()
            val mediaType = stateSnapshot.mediaType
            val filter = stateSnapshot.filter

            val flow = when {
                query.isNotEmpty() -> moviesUseCase.searchMedia(mediaType, query, page)
                filter.isActive -> moviesUseCase.discoverMedia(mediaType, filter, page)
                else -> moviesUseCase.getMediaByCategory(mediaType, stateSnapshot.selectedCategory, page)
            }

            flow.collect { result ->
                when (result) {
                    is Resources.Loading -> {
                        if (!isRefresh && !isLoadMore) {
                            _uiState.update { it.copy(isLoading = true) }
                        }
                    }

                    is Resources.Success -> {
                        val paginated = result.data
                        val incoming = paginated?.movies.orEmpty()
                        _uiState.update { current ->
                            val combined = if (page == 1) {
                                incoming
                            } else {
                                (current.movies + incoming).distinctBy { "${it.mediaType.name}_${it.id}" }
                            }
                            current.copy(
                                movies = combined,
                                currentPage = paginated?.page ?: page,
                                totalPages = paginated?.totalPages ?: page,
                                isLoading = false,
                                isRefreshing = false,
                                isLoadingMore = false,
                                errorMessage = null
                            )
                        }
                    }

                    is Resources.Error -> {
                        val current = _uiState.value
                        val canUseOfflineCache = page == 1 &&
                            !isLoadMore &&
                            query.isEmpty() &&
                            !filter.isActive &&
                            mediaType == MediaType.MOVIE &&
                            current.selectedCategory == MovieCategory.POPULAR &&
                            current.movies.isEmpty()

                        if (canUseOfflineCache) {
                            val cached = moviesUseCase.getCachedHomeMovies().first()
                            if (cached.isNotEmpty()) {
                                _uiState.update {
                                    it.copy(
                                        movies = cached,
                                        currentPage = 1,
                                        totalPages = 1,
                                        isLoading = false,
                                        isRefreshing = false,
                                        isLoadingMore = false,
                                        errorMessage = null
                                    )
                                }
                                return@collect
                            }
                        }

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
                                isLoadingMore = false,
                                errorMessage = result.message ?: "Error"
                            )
                        }
                    }
                }
            }
        }
    }
}
