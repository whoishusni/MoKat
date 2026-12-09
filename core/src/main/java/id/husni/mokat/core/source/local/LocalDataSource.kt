package id.husni.mokat.core.source.local

import id.husni.mokat.core.domain.model.MediaType
import id.husni.mokat.core.source.local.entity.MoviesEntity
import id.husni.mokat.core.source.local.room.MoviesDao
import kotlinx.coroutines.flow.Flow

class LocalDataSource(private val moviesDao: MoviesDao) {

    fun getAllMovies(): Flow<List<MoviesEntity>> = moviesDao.getAllMovies()

    fun getCachedHomeMovies(): Flow<List<MoviesEntity>> = moviesDao.getCachedHomeMovies()

    fun getFavorite(): Flow<List<MoviesEntity>> = moviesDao.getFavorite()

    fun getWatchlist(): Flow<List<MoviesEntity>> = moviesDao.getWatchlist()

    fun isMovieFavorite(movieId: Int, mediaType: MediaType): Flow<Boolean> =
        moviesDao.isMovieFavorite(movieId, mediaType.name)

    fun isMovieWatchlist(movieId: Int, mediaType: MediaType): Flow<Boolean> =
        moviesDao.isMovieWatchlist(movieId, mediaType.name)

    suspend fun insertMovies(movies: List<MoviesEntity>) = moviesDao.insertMovies(movies)

    /**
     * Replaces cached home movie items while preserving favorite and watchlist state on existing rows.
     */
    suspend fun replaceCachedHomeMovies(movies: List<MoviesEntity>) {
        moviesDao.clearCachedHomeNonSaved()
        val entities = movies.map { entity ->
            val existing = moviesDao.getById(entity.id, entity.mediaType)
            entity.copy(
                isFavorite = existing?.isFavorite ?: false,
                isWatchlist = existing?.isWatchlist ?: false,
                lastKnownSeasons = existing?.lastKnownSeasons ?: 0,
                notifiedRelease = existing?.notifiedRelease ?: false,
                isCachedHome = true
            )
        }
        moviesDao.insertMovies(entities)
    }

    fun setFavorite(moviesEntity: MoviesEntity, newState: Boolean) {
        val existing = moviesDao.getById(moviesEntity.id, moviesEntity.mediaType)
        moviesDao.upsertMovie(
            moviesEntity.copy(
                isFavorite = newState,
                isCachedHome = existing?.isCachedHome ?: false,
                isWatchlist = existing?.isWatchlist ?: false,
                lastKnownSeasons = existing?.lastKnownSeasons ?: 0,
                notifiedRelease = existing?.notifiedRelease ?: false
            )
        )
    }

    fun setWatchlist(moviesEntity: MoviesEntity, newState: Boolean, knownSeasons: Int = 0) {
        val existing = moviesDao.getById(moviesEntity.id, moviesEntity.mediaType)
        moviesDao.upsertMovie(
            moviesEntity.copy(
                isWatchlist = newState,
                isFavorite = existing?.isFavorite ?: moviesEntity.isFavorite,
                isCachedHome = existing?.isCachedHome ?: false,
                lastKnownSeasons = if (knownSeasons > 0) knownSeasons else (existing?.lastKnownSeasons ?: 0),
                notifiedRelease = if (newState) (existing?.notifiedRelease ?: false) else false
            )
        )
    }
}
