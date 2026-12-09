package id.husni.mokat.detail

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.husni.mokat.R
import id.husni.mokat.actor.ActorActivity
import id.husni.mokat.core.domain.model.CastMember
import id.husni.mokat.core.domain.model.MovieDetail
import id.husni.mokat.core.domain.model.Movies
import id.husni.mokat.core.source.Resources
import id.husni.mokat.core.ui.components.MovieImage
import id.husni.mokat.core.ui.components.MovieItemCard
import id.husni.mokat.core.ui.theme.CinemaAmber
import id.husni.mokat.core.ui.theme.FavoriteCrimson
import id.husni.mokat.core.ui.theme.MoKatTheme
import id.husni.mokat.core.ui.theme.ObsidianBg
import id.husni.mokat.core.ui.theme.ObsidianBorder
import id.husni.mokat.core.ui.theme.ObsidianSurface
import id.husni.mokat.core.ui.theme.TextBody
import id.husni.mokat.core.ui.theme.TextPrimary
import id.husni.mokat.core.ui.theme.TextSecondary
import id.husni.mokat.watchlist.WatchlistNotificationHelper
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.util.Locale

class DetailActivity : ComponentActivity() {
    companion object {
        const val EXTRA_DATA = "extra_data"
    }

    private val detailMoviesViewModel: DetailMoviesViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        val extraData = IntentCompat.getParcelableExtra(intent, EXTRA_DATA, Movies::class.java)
        setContent {
            MoKatTheme {
                if (extraData != null) {
                    val context = LocalContext.current
                    LaunchedEffect(extraData.id, extraData.mediaType) {
                        detailMoviesViewModel.loadMovieDetail(extraData.id, extraData.mediaType)
                    }
                    val isFavorite by detailMoviesViewModel
                        .observeFavorite(extraData.id, extraData.mediaType)
                        .collectAsStateWithLifecycle(initialValue = extraData.isFavorite)
                    val isWatchlist by detailMoviesViewModel
                        .observeWatchlist(extraData.id, extraData.mediaType)
                        .collectAsStateWithLifecycle(initialValue = extraData.isWatchlist)
                    val detailState by detailMoviesViewModel.movieDetail.collectAsStateWithLifecycle()

                    val notificationPermissionLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestPermission()
                    ) { _ ->
                        WatchlistNotificationHelper.triggerImmediateCheck(context)
                    }

                    DetailScreen(
                        movie = extraData,
                        detailState = detailState,
                        isFavorite = isFavorite,
                        isWatchlist = isWatchlist,
                        onBackClick = { finish() },
                        onToggleFavorite = {
                            detailMoviesViewModel.setFavourite(extraData, !isFavorite)
                        },
                        onToggleWatchlist = {
                            val newState = !isWatchlist
                            val seasons = detailState.data?.numberOfSeasons ?: 0
                            detailMoviesViewModel.setWatchlist(extraData, newState, seasons)
                            if (newState) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    WatchlistNotificationHelper.triggerImmediateCheck(context)
                                }
                                Toast.makeText(
                                    context,
                                    getString(R.string.added_to_watchlist),
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                Toast.makeText(
                                    context,
                                    getString(R.string.removed_from_watchlist),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        onShareClick = {
                            val shareText = "Check out ${extraData.title} (★ ${extraData.voteAverage}) on TMDB: https://www.themoviedb.org/${extraData.mediaType.path}/${extraData.id}"
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            startActivity(Intent.createChooser(sendIntent, getString(R.string.share)))
                        },
                        onCastClick = { member ->
                            val intent = Intent(this, ActorActivity::class.java).apply {
                                putExtra(ActorActivity.EXTRA_PERSON_ID, member.id)
                                putExtra(ActorActivity.EXTRA_PERSON_NAME, member.name)
                                putExtra(ActorActivity.EXTRA_PROFILE_PATH, member.profilePath)
                            }
                            startActivity(intent)
                        },
                        onSimilarMovieClick = { similarMovie ->
                            val intent = Intent(this, DetailActivity::class.java).apply {
                                putExtra(EXTRA_DATA, similarMovie)
                            }
                            startActivity(intent)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DetailScreen(
    movie: Movies,
    detailState: Resources<MovieDetail>,
    isFavorite: Boolean,
    isWatchlist: Boolean,
    onBackClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onShareClick: () -> Unit,
    onCastClick: (CastMember) -> Unit,
    onSimilarMovieClick: (Movies) -> Unit,
    modifier: Modifier = Modifier
) {
    val detail = detailState.data
    var showTrailerDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ObsidianBg
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                MovieImage(
                    path = movie.backdropPath,
                    contentDescription = stringResource(R.string.image),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(290.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(290.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianBg.copy(alpha = 0.45f),
                                    Color.Transparent,
                                    ObsidianBg.copy(alpha = 0.85f),
                                    ObsidianBg
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ObsidianBg.copy(alpha = 0.65f)
                    ) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = TextPrimary
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = ObsidianBg.copy(alpha = 0.65f)
                        ) {
                            IconButton(onClick = onToggleWatchlist) {
                                Icon(
                                    imageVector = if (isWatchlist) Icons.Default.PlaylistAddCheck else Icons.Default.PlaylistAdd,
                                    contentDescription = stringResource(R.string.watchlist),
                                    tint = if (isWatchlist) CinemaAmber else TextPrimary
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = ObsidianBg.copy(alpha = 0.65f)
                        ) {
                            IconButton(onClick = onShareClick) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = stringResource(R.string.share),
                                    tint = TextPrimary
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = ObsidianBg.copy(alpha = 0.65f)
                        ) {
                            IconButton(onClick = onToggleFavorite) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = stringResource(R.string.favorite),
                                    tint = if (isFavorite) FavoriteCrimson else TextPrimary
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 190.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ObsidianBorder),
                        color = ObsidianSurface,
                        modifier = Modifier
                            .width(116.dp)
                            .height(170.dp)
                    ) {
                        MovieImage(
                            path = movie.posterPath,
                            contentDescription = stringResource(R.string.image),
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 16.dp, bottom = 6.dp)
                    ) {
                        Text(
                            text = movie.title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 25.sp,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            color = CinemaAmber,
                            shape = CircleShape
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = ObsidianBg,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = String.format(Locale.US, "%.1f", movie.voteAverage),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ObsidianBg
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val runtimeText = formatRuntime(detail?.runtime)
                        val metaLine = buildString {
                            if (movie.releaseDate.isNotBlank()) append(movie.releaseDate)
                            if (runtimeText != null) {
                                if (isNotEmpty()) append("  •  ")
                                append(runtimeText)
                            }
                        }
                        if (metaLine.isNotEmpty()) {
                            Text(
                                text = metaLine,
                                fontSize = 13.sp,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (detailState is Resources.Loading) {
                LinearProgressIndicator(
                    color = CinemaAmber,
                    trackColor = ObsidianSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                )
            }

            val genres = detail?.genres.orEmpty()
            if (genres.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    items(genres) { genre ->
                        Surface(
                            shape = CircleShape,
                            color = ObsidianSurface,
                            border = BorderStroke(1.dp, ObsidianBorder)
                        ) {
                            Text(
                                text = genre,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { showTrailerDialog = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CinemaAmber,
                    contentColor = ObsidianBg
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.watch_trailer),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = stringResource(R.string.overview),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = movie.overview,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = TextBody
                )
            }

            val cast = detail?.cast.orEmpty()
            if (cast.isNotEmpty()) {
                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    text = stringResource(R.string.cast),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = cast,
                        key = { it.id }
                    ) { member ->
                        CastCard(
                            member = member,
                            onClick = { onCastClick(member) }
                        )
                    }
                }
            }

            val similarMovies = detail?.similarMovies.orEmpty()
            if (similarMovies.isNotEmpty()) {
                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    text = stringResource(R.string.similar_movies),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = similarMovies,
                        key = { "${it.mediaType.name}_${it.id}" }
                    ) { similar ->
                        MovieItemCard(
                            movie = similar,
                            onClick = { onSimilarMovieClick(similar) },
                            modifier = Modifier.width(136.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showTrailerDialog) {
        TrailerPopupDialog(
            title = movie.title,
            trailerKey = detail?.trailerKey,
            onDismiss = { showTrailerDialog = false }
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun TrailerPopupDialog(
    title: String,
    trailerKey: String?,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ObsidianSurface,
            border = BorderStroke(1.dp, ObsidianBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
                ) {
                    Text(
                        text = title,
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = TextPrimary
                        )
                    }
                }

                if (!trailerKey.isNullOrBlank()) {
                    val embedHtml = remember(trailerKey) {
                        """
                        <!DOCTYPE html>
                        <html>
                        <body style="margin:0;padding:0;background-color:#000000;">
                        <iframe width="100%" height="100%"
                            src="https://www.youtube.com/embed/$trailerKey?autoplay=1&playsinline=1"
                            frameborder="0"
                            allow="autoplay; encrypted-media; picture-in-picture"
                            allowfullscreen>
                        </iframe>
                        </body>
                        </html>
                        """.trimIndent()
                    }
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                webChromeClient = WebChromeClient()
                                webViewClient = WebViewClient()
                                loadDataWithBaseURL(
                                    "https://www.youtube.com",
                                    embedHtml,
                                    "text/html",
                                    "utf-8",
                                    null
                                )
                            }
                        },
                        onRelease = { webView ->
                            webView.stopLoading()
                            webView.destroy()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VideocamOff,
                            contentDescription = null,
                            tint = CinemaAmber,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.trailer_not_found),
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CastCard(
    member: CastMember,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = modifier
            .width(114.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            MovieImage(
                path = member.profilePath,
                contentDescription = member.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = member.name,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (member.character.isNotBlank()) {
                Text(
                    text = member.character,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun formatRuntime(runtimeMinutes: Int?): String? {
    if (runtimeMinutes == null || runtimeMinutes <= 0) return null
    val hours = runtimeMinutes / 60
    val minutes = runtimeMinutes % 60
    return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
}

@Preview(showBackground = true, backgroundColor = 0xFF0D0F14)
@Composable
private fun DetailScreenPreview() {
    MoKatTheme {
        DetailScreen(
            movie = Movies(
                id = 1,
                title = "The Last Matinee",
                releaseDate = "2026-12-03",
                voteAverage = 7.4,
                overview = "An aging projectionist and a small-town community rally together to save their beloved local cinema during its final historic screening.",
                backdropPath = "",
                posterPath = "",
                isFavorite = true
            ),
            detailState = Resources.Success(
                MovieDetail(
                    id = 1,
                    runtime = 137,
                    genres = listOf("Comedy", "Drama"),
                    cast = listOf(
                        CastMember(1, "Arthur Vance", "The Projectionist", ""),
                        CastMember(2, "Elena Reyes", "Assistant Manager", "")
                    ),
                    trailerKey = "YoHD9XEInc0"
                )
            ),
            isFavorite = true,
            isWatchlist = true,
            onBackClick = {},
            onToggleFavorite = {},
            onToggleWatchlist = {},
            onShareClick = {},
            onCastClick = {},
            onSimilarMovieClick = {}
        )
    }
}
