package id.husni.mokat.actor

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.husni.mokat.R
import id.husni.mokat.core.domain.model.ActorDetail
import id.husni.mokat.core.domain.model.Movies
import id.husni.mokat.core.source.Resources
import id.husni.mokat.core.ui.components.MovieImage
import id.husni.mokat.core.ui.components.MovieItemCard
import id.husni.mokat.core.ui.theme.CinemaAmber
import id.husni.mokat.core.ui.theme.MoKatTheme
import id.husni.mokat.core.ui.theme.ObsidianBg
import id.husni.mokat.core.ui.theme.ObsidianBorder
import id.husni.mokat.core.ui.theme.ObsidianSurface
import id.husni.mokat.core.ui.theme.TextBody
import id.husni.mokat.core.ui.theme.TextPrimary
import id.husni.mokat.core.ui.theme.TextSecondary
import id.husni.mokat.detail.DetailActivity
import org.koin.androidx.viewmodel.ext.android.viewModel

class ActorActivity : ComponentActivity() {
    companion object {
        const val EXTRA_PERSON_ID = "extra_person_id"
        const val EXTRA_PERSON_NAME = "extra_person_name"
        const val EXTRA_PROFILE_PATH = "extra_profile_path"
    }

    private val actorViewModel: ActorViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        val personId = intent.getIntExtra(EXTRA_PERSON_ID, 0)
        val initialName = intent.getStringExtra(EXTRA_PERSON_NAME).orEmpty()
        val initialProfilePath = intent.getStringExtra(EXTRA_PROFILE_PATH).orEmpty()

        setContent {
            MoKatTheme {
                LaunchedEffect(personId) {
                    if (personId > 0) actorViewModel.loadActor(personId)
                }
                val actorState by actorViewModel.actorDetail.collectAsStateWithLifecycle()

                ActorScreen(
                    initialName = initialName,
                    initialProfilePath = initialProfilePath,
                    actorState = actorState,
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
fun ActorScreen(
    initialName: String,
    initialProfilePath: String,
    actorState: Resources<ActorDetail>,
    onBackClick: () -> Unit,
    onMovieClick: (Movies) -> Unit,
    modifier: Modifier = Modifier
) {
    val actor = actorState.data
    val displayName = actor?.name?.takeIf { it.isNotBlank() } ?: initialName
    val displayProfile = actor?.profilePath?.takeIf { it.isNotBlank() } ?: initialProfilePath
    var isBioExpanded by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ObsidianBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = displayName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
        ) {
            if (actorState is Resources.Loading) {
                LinearProgressIndicator(
                    color = CinemaAmber,
                    trackColor = ObsidianSurface,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ObsidianBorder),
                    color = ObsidianSurface,
                    modifier = Modifier
                        .width(110.dp)
                        .height(150.dp)
                ) {
                    MovieImage(
                        path = displayProfile,
                        contentDescription = displayName,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp)
                ) {
                    Text(
                        text = displayName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    val department = actor?.knownForDepartment
                    if (!department.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = CinemaAmber,
                            shape = CircleShape
                        ) {
                            Text(
                                text = department,
                                color = ObsidianBg,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    val birthday = actor?.birthday
                    if (!birthday.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = birthday,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }

                    val birthplace = actor?.placeOfBirth
                    if (!birthplace.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = birthplace,
                            fontSize = 13.sp,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = stringResource(R.string.biography),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                val bio = actor?.biography?.takeIf { it.isNotBlank() }
                    ?: stringResource(R.string.no_biography)
                Text(
                    text = bio,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = TextBody,
                    maxLines = if (isBioExpanded) Int.MAX_VALUE else 5,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable { isBioExpanded = !isBioExpanded }
                )
            }

            val movies = actor?.movies.orEmpty()
            if (movies.isNotEmpty()) {
                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    text = stringResource(R.string.known_for),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(bottom = 24.dp)
                ) {
                    items(
                        items = movies,
                        key = { it.id }
                    ) { movie ->
                        MovieItemCard(
                            movie = movie,
                            onClick = { onMovieClick(movie) },
                            modifier = Modifier.width(142.dp)
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D0F14)
@Composable
private fun ActorScreenPreview() {
    MoKatTheme {
        ActorScreen(
            initialName = "Arthur Vance",
            initialProfilePath = "",
            actorState = Resources.Success(
                ActorDetail(
                    id = 1,
                    name = "Arthur Vance",
                    biography = "Veteran stage and screen actor known for dramatic roles across independent cinema.",
                    birthday = "1964-05-12",
                    placeOfBirth = "Chicago, Illinois, USA",
                    knownForDepartment = "Acting",
                    profilePath = "",
                    movies = listOf(
                        Movies(1, "The Last Matinee", "2026-12-03", 7.4, "", "", "", false)
                    )
                )
            ),
            onBackClick = {},
            onMovieClick = {}
        )
    }
}
