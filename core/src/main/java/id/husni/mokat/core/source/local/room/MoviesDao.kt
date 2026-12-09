package id.husni.mokat.core.source.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import id.husni.mokat.core.source.local.entity.MoviesEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MoviesDao {

    @Query("SELECT * FROM movies")
    fun getAllMovies(): Flow<List<MoviesEntity>>

    @Query("SELECT * FROM movies WHERE isCachedHome = 1")
    fun getCachedHomeMovies(): Flow<List<MoviesEntity>>

    @Query("SELECT * FROM movies WHERE isFavorite = 1")
    fun getFavorite(): Flow<List<MoviesEntity>>

    @Query("SELECT * FROM movies WHERE isWatchlist = 1")
    fun getWatchlist(): Flow<List<MoviesEntity>>

    @Query("SELECT * FROM movies WHERE isWatchlist = 1")
    suspend fun getWatchlistSnapshot(): List<MoviesEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM movies WHERE id = :movieId AND mediaType = :mediaType AND isFavorite = 1)")
    fun isMovieFavorite(movieId: Int, mediaType: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM movies WHERE id = :movieId AND mediaType = :mediaType AND isWatchlist = 1)")
    fun isMovieWatchlist(movieId: Int, mediaType: String): Flow<Boolean>

    @Query("SELECT * FROM movies WHERE id = :movieId AND mediaType = :mediaType LIMIT 1")
    fun getById(movieId: Int, mediaType: String): MoviesEntity?

    @Query("DELETE FROM movies WHERE isCachedHome = 1 AND isFavorite = 0 AND isWatchlist = 0")
    suspend fun clearCachedHomeNonSaved()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovies(movies: List<MoviesEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertMovie(movie: MoviesEntity)

    @Update
    fun updateMovies(moviesEntity: MoviesEntity)
}
