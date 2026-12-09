package id.husni.mokat.main

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.husni.mokat.R
import id.husni.mokat.core.domain.model.Genre
import id.husni.mokat.core.domain.model.MediaType
import id.husni.mokat.core.domain.model.MovieCategory
import id.husni.mokat.core.domain.model.MovieFilter
import id.husni.mokat.core.domain.model.Movies
import id.husni.mokat.core.domain.model.SortOption
import id.husni.mokat.core.ui.components.EmptyStateMessage
import id.husni.mokat.core.ui.components.MovieImage
import id.husni.mokat.core.ui.components.MoviesGrid
import id.husni.mokat.core.ui.theme.CinemaAmber
import id.husni.mokat.core.ui.theme.MoKatTheme
import id.husni.mokat.core.ui.theme.ObsidianBg
import id.husni.mokat.core.ui.theme.ObsidianBorder
import id.husni.mokat.core.ui.theme.ObsidianSurface
import id.husni.mokat.core.ui.theme.TextPrimary
import id.husni.mokat.core.ui.theme.TextSecondary
import id.husni.mokat.detail.DetailActivity
import id.husni.mokat.watchlist.WatchlistActivity
import kotlinx.coroutines.delay
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            MoKatTheme {
                val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
                MainScreen(
                    uiState = uiState,
                    onMediaTypeSelected = mainViewModel::onMediaTypeSelected,
                    onSearchQueryChange = mainViewModel::onSearchQueryChanged,
                    onCategorySelected = mainViewModel::onCategorySelected,
                    onOpenFilter = mainViewModel::onOpenFilterSheet,
                    onDismissFilter = mainViewModel::onDismissFilterSheet,
                    onApplyFilter = mainViewModel::onApplyFilter,
                    onRefresh = mainViewModel::refresh,
                    onLoadMore = mainViewModel::loadNextPage,
                    onErrorShown = mainViewModel::clearError,
                    onMovieClick = { movie ->
                        val intent = Intent(this, DetailActivity::class.java).apply {
                            putExtra(DetailActivity.EXTRA_DATA, movie)
                        }
                        startActivity(intent)
                    },
                    onFavoriteClick = {
                        val uri = Uri.parse("mokat://favorite")
                        startActivity(Intent(Intent.ACTION_VIEW, uri))
                    },
                    onWatchlistClick = {
                        startActivity(Intent(this, WatchlistActivity::class.java))
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    uiState: MainUiState,
    onMediaTypeSelected: (MediaType) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (MovieCategory) -> Unit,
    onOpenFilter: () -> Unit,
    onDismissFilter: () -> Unit,
    onApplyFilter: (MovieFilter) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onErrorShown: () -> Unit,
    onMovieClick: (Movies) -> Unit,
    onFavoriteClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val fallbackError = stringResource(R.string.wrong)
    val gridState = rememberLazyGridState()
    val pullToRefreshState = rememberPullToRefreshState()

    val shouldLoadMore by remember {
        derivedStateOf {
            val totalItems = gridState.layoutInfo.totalItemsCount
            val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems > 0 && lastVisible >= totalItems - 4
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            onLoadMore()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        if (uiState.errorMessage != null) {
            Toast.makeText(context, fallbackError, Toast.LENGTH_SHORT).show()
            onErrorShown()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ObsidianBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ObsidianBg,
                    titleContentColor = TextPrimary,
                    actionIconContentColor = TextPrimary
                ),
                actions = {
                    MediaTypeToggle(
                        selected = uiState.mediaType,
                        onSelect = onMediaTypeSelected
                    )
                    IconButton(onClick = onWatchlistClick) {
                        Icon(
                            imageVector = Icons.Default.PlaylistAddCheck,
                            contentDescription = stringResource(R.string.watchlist)
                        )
                    }
                    IconButton(onClick = onFavoriteClick) {
                        Icon(
                            imageVector = Icons.Default.BookmarkBorder,
                            contentDescription = stringResource(R.string.favorite)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_movies),
                            color = TextSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = TextSecondary
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = null,
                                    tint = TextSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ObsidianSurface,
                        unfocusedContainerColor = ObsidianSurface,
                        focusedBorderColor = CinemaAmber,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = CinemaAmber
                    ),
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (uiState.filter.isActive) CinemaAmber else ObsidianSurface,
                    border = BorderStroke(
                        1.dp,
                        if (uiState.filter.isActive) CinemaAmber else ObsidianBorder
                    ),
                    modifier = Modifier.size(52.dp)
                ) {
                    IconButton(onClick = onOpenFilter) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = stringResource(R.string.filter),
                            tint = if (uiState.filter.isActive) ObsidianBg else TextPrimary
                        )
                    }
                }
            }

            if (uiState.searchQuery.isBlank() && !uiState.filter.isActive) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                ) {
                    items(MovieCategory.entries) { category ->
                        val selected = uiState.selectedCategory == category
                        FilterChip(
                            selected = selected,
                            onClick = { onCategorySelected(category) },
                            shape = CircleShape,
                            label = {
                                Text(
                                    text = category.labelFor(uiState.mediaType),
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ObsidianSurface,
                                labelColor = TextSecondary,
                                selectedContainerColor = CinemaAmber,
                                selectedLabelColor = ObsidianBg
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = ObsidianBorder,
                                selectedBorderColor = CinemaAmber,
                                borderWidth = 1.dp,
                                selectedBorderWidth = 0.dp
                            )
                        )
                    }
                }
            }

            PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                state = pullToRefreshState,
                indicator = {
                    PullToRefreshDefaults.Indicator(
                        state = pullToRefreshState,
                        isRefreshing = uiState.isRefreshing,
                        containerColor = ObsidianSurface,
                        color = CinemaAmber,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    uiState.isLoading && uiState.movies.isEmpty() -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            CircularProgressIndicator(
                                color = CinemaAmber,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }

                    uiState.movies.isEmpty() -> {
                        val emptyText = if (uiState.searchQuery.isNotBlank() || uiState.filter.isActive) {
                            stringResource(R.string.no_movies_found)
                        } else {
                            stringResource(R.string.check_internet)
                        }
                        EmptyStateMessage(message = emptyText)
                    }

                    else -> {
                        val showTrending = uiState.trending.isNotEmpty() &&
                            uiState.searchQuery.isBlank() &&
                            !uiState.filter.isActive
                        MoviesGrid(
                            movies = uiState.movies,
                            onMovieClick = onMovieClick,
                            gridState = gridState,
                            isLoadingMore = uiState.isLoadingMore,
                            headerContent = if (showTrending) {
                                {
                                    TrendingHeroPager(
                                        trending = uiState.trending,
                                        onItemClick = onMovieClick
                                    )
                                }
                            } else {
                                null
                            }
                        )
                    }
                }
            }
        }
    }

    if (uiState.isFilterSheetOpen) {
        FilterBottomSheet(
            currentFilter = uiState.filter,
            genres = uiState.genres,
            onDismiss = onDismissFilter,
            onApply = onApplyFilter
        )
    }
}

@Composable
private fun MediaTypeToggle(
    selected: MediaType,
    onSelect: (MediaType) -> Unit
) {
    Surface(
        shape = CircleShape,
        color = ObsidianSurface,
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.padding(end = 4.dp)
    ) {
        Row(modifier = Modifier.padding(2.dp)) {
            MediaType.entries.forEach { type ->
                val isSelected = selected == type
                Surface(
                    shape = CircleShape,
                    color = if (isSelected) CinemaAmber else Color.Transparent,
                    modifier = Modifier.clickable { onSelect(type) }
                ) {
                    Text(
                        text = type.label,
                        color = if (isSelected) ObsidianBg else TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TrendingHeroPager(
    trending: List<Movies>,
    onItemClick: (Movies) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { trending.size })

    LaunchedEffect(pagerState, trending.size) {
        if (trending.size <= 1) return@LaunchedEffect
        while (true) {
            delay(1_500L)
            if (!pagerState.isScrollInProgress) {
                val nextPage = (pagerState.currentPage + 1) % trending.size
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val item = trending[page]
            Card(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ObsidianBorder),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clickable { onItemClick(item) }
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    MovieImage(
                        path = item.backdropPath.ifBlank { item.posterPath },
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )
                    Surface(
                        color = CinemaAmber,
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.trending),
                            color = ObsidianBg,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Text(
                            text = item.title,
                            color = TextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = CinemaAmber,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = String.format(Locale.US, "%.1f", item.voteAverage),
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            repeat(trending.size) { index ->
                val active = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(width = if (active) 16.dp else 6.dp, height = 6.dp)
                        .background(
                            color = if (active) CinemaAmber else ObsidianBorder,
                            shape = CircleShape
                        )
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FilterBottomSheet(
    currentFilter: MovieFilter,
    genres: List<Genre>,
    onDismiss: () -> Unit,
    onApply: (MovieFilter) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var sortBy by remember(currentFilter) { mutableStateOf(currentFilter.sortBy) }
    var selectedGenreId by remember(currentFilter) { mutableStateOf(currentFilter.genreId) }
    var selectedYear by remember(currentFilter) { mutableStateOf(currentFilter.year) }
    val years = remember { listOf(2026, 2025, 2024, 2023, 2022) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = stringResource(R.string.filter),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.sort_by),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SortOption.entries.forEach { option ->
                    val selected = sortBy == option
                    FilterChip(
                        selected = selected,
                        onClick = { sortBy = option },
                        shape = CircleShape,
                        label = { Text(option.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ObsidianBg,
                            labelColor = TextSecondary,
                            selectedContainerColor = CinemaAmber,
                            selectedLabelColor = ObsidianBg
                        )
                    )
                }
            }

            if (genres.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.genre),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = selectedGenreId == null,
                        onClick = { selectedGenreId = null },
                        shape = CircleShape,
                        label = { Text(stringResource(R.string.all)) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ObsidianBg,
                            labelColor = TextSecondary,
                            selectedContainerColor = CinemaAmber,
                            selectedLabelColor = ObsidianBg
                        )
                    )
                    genres.forEach { genre ->
                        val selected = selectedGenreId == genre.id
                        FilterChip(
                            selected = selected,
                            onClick = { selectedGenreId = if (selected) null else genre.id },
                            shape = CircleShape,
                            label = { Text(genre.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ObsidianBg,
                                labelColor = TextSecondary,
                                selectedContainerColor = CinemaAmber,
                                selectedLabelColor = ObsidianBg
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.year),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FilterChip(
                    selected = selectedYear == null,
                    onClick = { selectedYear = null },
                    shape = CircleShape,
                    label = { Text(stringResource(R.string.all)) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = ObsidianBg,
                        labelColor = TextSecondary,
                        selectedContainerColor = CinemaAmber,
                        selectedLabelColor = ObsidianBg
                    )
                )
                years.forEach { yr ->
                    val selected = selectedYear == yr
                    FilterChip(
                        selected = selected,
                        onClick = { selectedYear = if (selected) null else yr },
                        shape = CircleShape,
                        label = { Text(yr.toString()) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ObsidianBg,
                            labelColor = TextSecondary,
                            selectedContainerColor = CinemaAmber,
                            selectedLabelColor = ObsidianBg
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                OutlinedButton(
                    onClick = { onApply(MovieFilter()) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(text = stringResource(R.string.reset), color = TextPrimary)
                }
                Button(
                    onClick = {
                        onApply(
                            MovieFilter(
                                sortBy = sortBy,
                                genreId = selectedGenreId,
                                year = selectedYear
                            )
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CinemaAmber,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(
                        text = stringResource(R.string.apply),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D0F14)
@Composable
private fun MainScreenPreview() {
    MoKatTheme {
        MainScreen(
            uiState = MainUiState(
                isLoading = false,
                movies = listOf(
                    Movies(
                        id = 1,
                        title = "Solaris Dawn",
                        releaseDate = "2026-07-16",
                        voteAverage = 8.1,
                        overview = "A deep-space odyssey.",
                        backdropPath = "",
                        posterPath = "",
                        isFavorite = false
                    ),
                    Movies(
                        id = 2,
                        title = "Neon Echo",
                        releaseDate = "2026-11-07",
                        voteAverage = 7.4,
                        overview = "Cyberpunk mystery.",
                        backdropPath = "",
                        posterPath = "",
                        isFavorite = true
                    )
                )
            ),
            onMediaTypeSelected = {},
            onSearchQueryChange = {},
            onCategorySelected = {},
            onOpenFilter = {},
            onDismissFilter = {},
            onApplyFilter = {},
            onRefresh = {},
            onLoadMore = {},
            onErrorShown = {},
            onMovieClick = {},
            onFavoriteClick = {},
            onWatchlistClick = {}
        )
    }
}
