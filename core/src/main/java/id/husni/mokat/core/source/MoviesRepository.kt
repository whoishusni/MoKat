package id.husni.mokat.core.source

import id.husni.mokat.core.domain.model.ActorDetail
import id.husni.mokat.core.domain.model.Genre
import id.husni.mokat.core.domain.model.MediaType
import id.husni.mokat.core.domain.model.MovieCategory
import id.husni.mokat.core.domain.model.MovieDetail
import id.husni.mokat.core.domain.model.MovieFilter
import id.husni.mokat.core.domain.model.Movies
import id.husni.mokat.core.domain.model.PaginatedMovies
import id.husni.mokat.core.domain.repository.IMoviesRepository
import id.husni.mokat.core.source.local.LocalDataSource
import id.husni.mokat.core.source.remote.RemoteDataSource
import id.husni.mokat.core.source.remote.network.ApiResponse
import id.husni.mokat.core.source.remote.response.MovieResponse
import id.husni.mokat.core.source.remote.response.MoviesItem
import id.husni.mokat.core.utils.AppExecutors
import id.husni.mokat.core.utils.DataMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class MoviesRepository(
    private val remoteDataSource: RemoteDataSource,
    private val localDataSource: LocalDataSource,
    private val appExecutors: AppExecutors
) : IMoviesRepository {

    override fun getAllMovies(): Flow<Resources<List<Movies>>> =
        object : NetworkBoundResource<List<Movies>, List<MoviesItem>>() {
            override fun loadFromDB(): Flow<List<Movies>> {
                return localDataSource.getAllMovies().map { DataMapper.mapEntitiesToDomain(it) }
            }

            override fun shouldFetch(data: List<Movies>?): Boolean =
                data == null || data.isEmpty()

            override suspend fun createCall(): Flow<ApiResponse<List<MoviesItem>>> =
                remoteDataSource.getAllMovies()

            override suspend fun saveCallResult(data: List<MoviesItem>) {
                val movieList = DataMapper.mapResponseToEntities(data, isCachedHome = true)
                localDataSource.insertMovies(movieList)
            }
        }.asFlow()

    override fun getCachedHomeMovies(): Flow<List<Movies>> =
        localDataSource.getCachedHomeMovies().map { DataMapper.mapEntitiesToDomain(it) }

    override fun getFavouriteMovies(): Flow<List<Movies>> =
        localDataSource.getFavorite().map { DataMapper.mapEntitiesToDomain(it) }

    override fun getWatchlistMovies(): Flow<List<Movies>> =
        localDataSource.getWatchlist().map { DataMapper.mapEntitiesToDomain(it) }

    override fun isMovieFavorite(movieId: Int, mediaType: MediaType): Flow<Boolean> =
        localDataSource.isMovieFavorite(movieId, mediaType)

    override fun isMovieWatchlist(movieId: Int, mediaType: MediaType): Flow<Boolean> =
        localDataSource.isMovieWatchlist(movieId, mediaType)

    override fun setFavouriteMovies(movies: Movies, newState: Boolean) {
        val moviesEntity = DataMapper.mapDomainToEntity(movies)
        appExecutors.diskIO().execute { localDataSource.setFavorite(moviesEntity, newState) }
    }

    override fun setWatchlistMovies(movies: Movies, newState: Boolean, knownSeasons: Int) {
        val moviesEntity = DataMapper.mapDomainToEntity(movies)
        appExecutors.diskIO().execute { localDataSource.setWatchlist(moviesEntity, newState, knownSeasons) }
    }

    override fun getMediaByCategory(
        mediaType: MediaType,
        category: MovieCategory,
        page: Int
    ): Flow<Resources<PaginatedMovies>> = flow {
        emit(Resources.Loading())
        when (val response = remoteDataSource.getMediaByCategory(mediaType, category, page).first()) {
            is ApiResponse.Success -> {
                val data = response.data
                if (mediaType == MediaType.MOVIE && category == MovieCategory.POPULAR && page == 1 && data.results.isNotEmpty()) {
                    localDataSource.replaceCachedHomeMovies(
                        DataMapper.mapResponseToEntities(data.results, isCachedHome = true)
                    )
                }
                emit(Resources.Success(mapPaginatedResponse(data, mediaType)))
            }

            is ApiResponse.Empty -> {
                emit(Resources.Success(PaginatedMovies(page = page, totalPages = page, movies = emptyList())))
            }

            is ApiResponse.Error -> {
                emit(Resources.Error(response.message))
            }
        }
    }

    override fun searchMedia(
        mediaType: MediaType,
        query: String,
        page: Int
    ): Flow<Resources<PaginatedMovies>> = flow {
        emit(Resources.Loading())
        when (val response = remoteDataSource.searchMedia(mediaType, query, page).first()) {
            is ApiResponse.Success -> {
                emit(Resources.Success(mapPaginatedResponse(response.data, mediaType)))
            }

            is ApiResponse.Empty -> {
                emit(Resources.Success(PaginatedMovies(page = page, totalPages = page, movies = emptyList())))
            }

            is ApiResponse.Error -> {
                emit(Resources.Error(response.message))
            }
        }
    }

    override fun getTrending(mediaType: MediaType): Flow<Resources<List<Movies>>> = flow {
        emit(Resources.Loading())
        when (val response = remoteDataSource.getTrending(mediaType).first()) {
            is ApiResponse.Success -> {
                emit(Resources.Success(DataMapper.mapResponseToDomain(response.data.results, mediaType)))
            }

            is ApiResponse.Empty -> {
                emit(Resources.Success(emptyList()))
            }

            is ApiResponse.Error -> {
                emit(Resources.Error(response.message))
            }
        }
    }

    override fun getGenres(mediaType: MediaType): Flow<Resources<List<Genre>>> = flow {
        emit(Resources.Loading())
        when (val response = remoteDataSource.getGenres(mediaType).first()) {
            is ApiResponse.Success -> {
                emit(Resources.Success(DataMapper.mapGenresToDomain(response.data.genres)))
            }

            is ApiResponse.Empty -> {
                emit(Resources.Success(emptyList()))
            }

            is ApiResponse.Error -> {
                emit(Resources.Error(response.message))
            }
        }
    }

    override fun discoverMedia(
        mediaType: MediaType,
        filter: MovieFilter,
        page: Int
    ): Flow<Resources<PaginatedMovies>> = flow {
        emit(Resources.Loading())
        when (val response = remoteDataSource.discoverMedia(mediaType, filter, page).first()) {
            is ApiResponse.Success -> {
                emit(Resources.Success(mapPaginatedResponse(response.data, mediaType)))
            }

            is ApiResponse.Empty -> {
                emit(Resources.Success(PaginatedMovies(page = page, totalPages = page, movies = emptyList())))
            }

            is ApiResponse.Error -> {
                emit(Resources.Error(response.message))
            }
        }
    }

    override fun getMediaDetail(mediaType: MediaType, id: Int): Flow<Resources<MovieDetail>> = flow {
        emit(Resources.Loading())
        when (val response = remoteDataSource.getMediaDetail(mediaType, id).first()) {
            is ApiResponse.Success -> {
                emit(Resources.Success(DataMapper.mapDetailResponseToDomain(response.data, mediaType)))
            }

            is ApiResponse.Empty -> {
                emit(Resources.Error("Media detail not found"))
            }

            is ApiResponse.Error -> {
                emit(Resources.Error(response.message))
            }
        }
    }

    override fun getActorDetail(personId: Int): Flow<Resources<ActorDetail>> = flow {
        emit(Resources.Loading())
        when (val response = remoteDataSource.getActorDetail(personId).first()) {
            is ApiResponse.Success -> {
                emit(Resources.Success(DataMapper.mapActorResponseToDomain(response.data)))
            }

            is ApiResponse.Empty -> {
                emit(Resources.Error("Actor detail not found"))
            }

            is ApiResponse.Error -> {
                emit(Resources.Error(response.message))
            }
        }
    }

    private fun mapPaginatedResponse(response: MovieResponse, mediaType: MediaType): PaginatedMovies =
        PaginatedMovies(
            page = response.page,
            totalPages = response.totalPages,
            movies = DataMapper.mapResponseToDomain(response.results, mediaType)
        )
}
