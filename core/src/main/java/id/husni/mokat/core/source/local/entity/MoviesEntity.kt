package id.husni.mokat.core.source.local.entity

import android.os.Parcelable
import androidx.annotation.NonNull
import androidx.room.ColumnInfo
import androidx.room.Entity
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "movies", primaryKeys = ["id", "mediaType"])
data class MoviesEntity(
    @NonNull
    @ColumnInfo(name = "id")
    var id: Int,

    @NonNull
    @ColumnInfo(name = "mediaType")
    var mediaType: String = "MOVIE",

    @ColumnInfo(name = "title")
    var title: String,

    @ColumnInfo(name = "release_date")
    var releaseDate: String,

    @ColumnInfo(name = "vote_average")
    var voteAverage: Double,

    @ColumnInfo(name = "overview")
    var overview: String,

    @ColumnInfo(name = "backdrop_path")
    var backdropPath: String,

    @ColumnInfo(name = "poster_path")
    var posterPath: String,

    @ColumnInfo(name = "isFavorite")
    var isFavorite: Boolean = false,

    @ColumnInfo(name = "isCachedHome")
    var isCachedHome: Boolean = false,

    @ColumnInfo(name = "isWatchlist")
    var isWatchlist: Boolean = false,

    @ColumnInfo(name = "lastKnownSeasons")
    var lastKnownSeasons: Int = 0,

    @ColumnInfo(name = "notifiedRelease")
    var notifiedRelease: Boolean = false
) : Parcelable
