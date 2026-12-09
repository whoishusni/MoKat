package id.husni.mokat.core.source.remote

import id.husni.mokat.core.domain.model.MediaType
import id.husni.mokat.core.domain.model.MovieCategory
import id.husni.mokat.core.domain.model.MovieFilter
import id.husni.mokat.core.source.remote.network.ApiResponse
import id.husni.mokat.core.source.remote.network.ApiService
import id.husni.mokat.core.source.remote.response.ActorDetailResponse
import id.husni.mokat.core.source.remote.response.GenreListResponse
import id.husni.mokat.core.source.remote.response.MovieDetailResponse
import id.husni.mokat.core.source.remote.response.MovieResponse
import id.husni.mokat.core.source.remote.response.MoviesItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class RemoteDataSource(private val apiService: ApiService) {

    companion object {
        private const val API_KEY = "ea01ca5302449a0f3a35a38947ef180f"
        private const val LANGUAGE = "en-US"
    }

    suspend fun getAllMovies(): Flow<ApiResponse<List<MoviesItem>>> = flow {
        try {
            val client = apiService.getAllMovies(API_KEY, LANGUAGE)
            val dataArray = client.results
            if (dataArray.isNotEmpty()) {
                emit(ApiResponse.Success(dataArray))
            } else {
                emit(ApiResponse.Empty)
            }
        } catch (e: Exception) {
            emit(ApiResponse.Error(e.message.toString()))
        }
    }.flowOn(Dispatchers.IO)

    fun getMediaByCategory(
        mediaType: MediaType,
        category: MovieCategory,
        page: Int
    ): Flow<ApiResponse<MovieResponse>> =
        safeApiFlow {
            apiService.getMediaByCategory(mediaType.path, category.pathFor(mediaType), API_KEY, LANGUAGE, page)
        }

    fun searchMedia(
        mediaType: MediaType,
        query: String,
        page: Int
    ): Flow<ApiResponse<MovieResponse>> =
        safeApiFlow { apiService.searchMedia(mediaType.path, API_KEY, LANGUAGE, query, page) }

    fun getTrending(mediaType: MediaType): Flow<ApiResponse<MovieResponse>> =
        safeApiFlow { apiService.getTrending(mediaType.path, API_KEY, LANGUAGE) }

    fun getGenres(mediaType: MediaType): Flow<ApiResponse<GenreListResponse>> =
        safeApiFlow { apiService.getGenres(mediaType.path, API_KEY, LANGUAGE) }

    fun discoverMedia(
        mediaType: MediaType,
        filter: MovieFilter,
        page: Int
    ): Flow<ApiResponse<MovieResponse>> =
        safeApiFlow {
            apiService.discoverMedia(
                mediaType = mediaType.path,
                apiKey = API_KEY,
                language = LANGUAGE,
                page = page,
                sortBy = filter.sortBy.apiValue(mediaType),
                withGenres = filter.genreId?.toString(),
                movieYear = if (mediaType == MediaType.MOVIE) filter.year else null,
                tvYear = if (mediaType == MediaType.TV) filter.year else null
            )
        }

    fun getMediaDetail(mediaType: MediaType, id: Int): Flow<ApiResponse<MovieDetailResponse>> =
        safeApiFlow { apiService.getMediaDetail(mediaType.path, id, API_KEY, LANGUAGE) }

    fun getActorDetail(personId: Int): Flow<ApiResponse<ActorDetailResponse>> =
        safeApiFlow { apiService.getActorDetail(personId, API_KEY, LANGUAGE) }

    private fun <T> safeApiFlow(call: suspend () -> T): Flow<ApiResponse<T>> = flow {
        try {
            emit(ApiResponse.Success(call()))
        } catch (e: Exception) {
            emit(ApiResponse.Error(e.message ?: "Unknown error"))
        }
    }.flowOn(Dispatchers.IO)
}
