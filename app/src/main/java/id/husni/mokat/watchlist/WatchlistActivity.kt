package id.husni.mokat.watchlist

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.husni.mokat.R
import id.husni.mokat.core.domain.model.Movies
import id.husni.mokat.core.ui.components.EmptyStateMessage
import id.husni.mokat.core.ui.components.MoviesGrid
import id.husni.mokat.core.ui.theme.MoKatTheme
import id.husni.mokat.core.ui.theme.ObsidianBg
import id.husni.mokat.core.ui.theme.TextPrimary
import id.husni.mokat.detail.DetailActivity
import org.koin.androidx.viewmodel.ext.android.viewModel

class WatchlistActivity : ComponentActivity() {
    private val watchlistViewModel: WatchlistViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            MoKatTheme {
                val movies by watchlistViewModel.watchlistMovies.collectAsStateWithLifecycle()
                WatchlistScreen(
                    movies = movies,
                    onBackClick = { finish() },
                    onMovieClick = { movie ->
                        val intent = Intent(this, DetailActivity::class.java).apply {
                            putExtra(DetailActivity.EXTRA_DATA, movie)
                        }
                        startActivity(intent)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchlistScreen(
    movies: List<Movies>,
    onBackClick: () -> Unit,
    onMovieClick: (Movies) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ObsidianBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.watchlist),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ObsidianBg,
                    titleContentColor = TextPrimary,
                    navigationIconContentColor = TextPrimary
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (movies.isEmpty()) {
                EmptyStateMessage(message = stringResource(R.string.no_data_in_watchlist))
            } else {
                MoviesGrid(
                    movies = movies,
                    onMovieClick = onMovieClick
                )
            }
        }
    }
}
