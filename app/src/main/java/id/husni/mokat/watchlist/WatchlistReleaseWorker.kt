package id.husni.mokat.watchlist

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import id.husni.mokat.R
import id.husni.mokat.core.domain.model.MediaType
import id.husni.mokat.core.source.local.room.MoviesDao
import id.husni.mokat.core.source.remote.RemoteDataSource
import id.husni.mokat.core.source.remote.network.ApiResponse
import id.husni.mokat.core.utils.DataMapper
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WatchlistReleaseWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params), KoinComponent {

    private val moviesDao: MoviesDao by inject()
    private val remoteDataSource: RemoteDataSource by inject()

    override suspend fun doWork(): Result {
        val watchlist = moviesDao.getWatchlistSnapshot()
        if (watchlist.isEmpty()) return Result.success()

        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        for (entity in watchlist) {
            if (entity.mediaType == MediaType.MOVIE.name) {
                val releaseDate = entity.releaseDate
                if (!entity.notifiedRelease && releaseDate.isNotBlank() && releaseDate <= today) {
                    val domain = DataMapper.mapEntitiesToDomain(listOf(entity)).first()
                    WatchlistNotificationHelper.showReleaseNotification(
                        context = applicationContext,
                        movie = domain,
                        message = applicationContext.getString(R.string.notif_movie_released, entity.title)
                    )
                    moviesDao.upsertMovie(entity.copy(notifiedRelease = true))
                }
            } else {
                val response = remoteDataSource.getMediaDetail(MediaType.TV, entity.id).first()
                if (response is ApiResponse.Success) {
                    val seasons = response.data.numberOfSeasons ?: 0
                    if (entity.lastKnownSeasons == 0 && seasons > 0) {
                        moviesDao.upsertMovie(entity.copy(lastKnownSeasons = seasons))
                    } else if (seasons > entity.lastKnownSeasons) {
                        val domain = DataMapper.mapEntitiesToDomain(listOf(entity)).first()
                        WatchlistNotificationHelper.showReleaseNotification(
                            context = applicationContext,
                            movie = domain,
                            message = applicationContext.getString(
                                R.string.notif_tv_new_season,
                                entity.title,
                                seasons
                            )
                        )
                        moviesDao.upsertMovie(entity.copy(lastKnownSeasons = seasons))
                    }
                }
            }
        }
        return Result.success()
    }
}
