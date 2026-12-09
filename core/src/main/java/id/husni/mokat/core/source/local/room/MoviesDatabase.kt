package id.husni.mokat.core.source.local.room

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import id.husni.mokat.core.source.local.entity.MoviesEntity

@Database(entities = [MoviesEntity::class], version = 4, exportSchema = false)
abstract class MoviesDatabase : RoomDatabase() {
    abstract fun moviesDao(): MoviesDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE movies ADD COLUMN isCachedHome INTEGER NOT NULL DEFAULT 1")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS movies_new (
                        id INTEGER NOT NULL,
                        mediaType TEXT NOT NULL DEFAULT 'MOVIE',
                        title TEXT NOT NULL,
                        release_date TEXT NOT NULL,
                        vote_average REAL NOT NULL,
                        overview TEXT NOT NULL,
                        backdrop_path TEXT NOT NULL,
                        poster_path TEXT NOT NULL,
                        isFavorite INTEGER NOT NULL,
                        isCachedHome INTEGER NOT NULL,
                        PRIMARY KEY(id, mediaType)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO movies_new (id, mediaType, title, release_date, vote_average, overview, backdrop_path, poster_path, isFavorite, isCachedHome)
                    SELECT id, 'MOVIE', title, release_date, vote_average, overview, backdrop_path, poster_path, isFavorite, isCachedHome FROM movies
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE movies")
                db.execSQL("ALTER TABLE movies_new RENAME TO movies")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE movies ADD COLUMN isWatchlist INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE movies ADD COLUMN lastKnownSeasons INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE movies ADD COLUMN notifiedRelease INTEGER NOT NULL DEFAULT 0")
            }
        }
    }
}
