package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.common.Config
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.home.Content
import com.maxrave.domain.data.model.home.HomeItem
import com.maxrave.domain.data.model.home.chart.Chart
import com.maxrave.domain.data.model.mood.Mood
import com.maxrave.domain.extension.now
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.mediaservice.handler.PlaylistType
import com.maxrave.domain.mediaservice.handler.QueueData
import com.maxrave.domain.utils.toSongEntity
import com.maxrave.domain.utils.toTrack
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.expect.ui.layerBackdrop
import com.maxrave.simpmusic.expect.ui.rememberBackdrop
import com.maxrave.simpmusic.extension.isScrollingUp
import com.maxrave.simpmusic.ui.component.CenterLoadingBox
import com.maxrave.simpmusic.ui.component.EndOfPage
import com.maxrave.simpmusic.ui.component.HomeItem
import com.maxrave.simpmusic.ui.component.HomeItemArtist
import com.maxrave.simpmusic.ui.component.HomeItemContentPlaylist
import com.maxrave.simpmusic.ui.component.HomeShimmer
import com.maxrave.simpmusic.ui.component.ItemArtistChart
import com.maxrave.simpmusic.ui.component.ListenTogetherIconButton
import com.maxrave.simpmusic.ui.component.MoodMomentAndGenreHomeItem
import com.maxrave.simpmusic.ui.component.NowPlayingBottomSheet
import com.maxrave.simpmusic.ui.component.OfflineErrorState
import com.maxrave.simpmusic.ui.component.QuickPicksItem
import com.maxrave.simpmusic.ui.component.RippleIconButton
import com.maxrave.simpmusic.ui.component.liquidGlass
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import com.maxrave.simpmusic.ui.icon.Close
import com.maxrave.simpmusic.ui.icon.History
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.Search
import com.maxrave.simpmusic.ui.icon.Settings
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.navigation.destination.home.AnalyticsDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.HomeDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.ListenTogetherDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.MoodDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.RecentlySongsDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.SettingsDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.WrappedDestination
import com.maxrave.simpmusic.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.ArtistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PlaylistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PodcastDestination
import com.maxrave.simpmusic.ui.navigation.destination.login.LoginDestination
import com.maxrave.simpmusic.ui.screen.library.LibraryDynamicPlaylistType
import com.maxrave.simpmusic.ui.theme.LocalLiquidGlassEnabled
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.HomeViewModel
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_COMMUTE
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_ENERGIZE
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_FEEL_GOOD
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_FOCUS
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_PARTY
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_PODCASTS
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_RELAX
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_ROMANCE
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_SAD
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_SLEEP
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_WORKOUT
import com.maxrave.simpmusic.viewModel.ListState
import com.maxrave.simpmusic.viewModel.SharedViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.all
import simpmusic.composeapp.generated.resources.app_name
import simpmusic.composeapp.generated.resources.cancel
import simpmusic.composeapp.generated.resources.chart
import simpmusic.composeapp.generated.resources.commute
import simpmusic.composeapp.generated.resources.do_not_show_again
import simpmusic.composeapp.generated.resources.energize
import simpmusic.composeapp.generated.resources.feel_good
import simpmusic.composeapp.generated.resources.focus
import simpmusic.composeapp.generated.resources.go_to_log_in_page
import simpmusic.composeapp.generated.resources.good_afternoon
import simpmusic.composeapp.generated.resources.good_evening
import simpmusic.composeapp.generated.resources.good_morning
import simpmusic.composeapp.generated.resources.good_night
import simpmusic.composeapp.generated.resources.let_s_pick_a_playlist_for_you
import simpmusic.composeapp.generated.resources.let_s_start_with_a_radio
import simpmusic.composeapp.generated.resources.log_in_warning
import simpmusic.composeapp.generated.resources.party
import simpmusic.composeapp.generated.resources.podcasts
import simpmusic.composeapp.generated.resources.quick_picks
import simpmusic.composeapp.generated.resources.relax
import simpmusic.composeapp.generated.resources.romance
import simpmusic.composeapp.generated.resources.sad
import simpmusic.composeapp.generated.resources.sleep
import simpmusic.composeapp.generated.resources.top_artists
import simpmusic.composeapp.generated.resources.warning
import simpmusic.composeapp.generated.resources.welcome_back
import simpmusic.composeapp.generated.resources.what_is_best_choice_today
import simpmusic.composeapp.generated.resources.workout
import java.io.File

private val AnalyticsIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Analytics",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.White)) {
            moveTo(5f, 13f)
            horizontalLineTo(8f)
            verticalLineTo(19f)
            horizontalLineTo(5f)
            close()
            moveTo(10.5f, 5f)
            horizontalLineTo(13.5f)
            verticalLineTo(19f)
            horizontalLineTo(10.5f)
            close()
            moveTo(16f, 9f)
            horizontalLineTo(19f)
            verticalLineTo(19f)
            horizontalLineTo(16f)
            close()
        }
    }.build()
}

private val listOfHomeChip =
    listOf(
        Res.string.all,
        Res.string.podcasts,
        Res.string.relax,
        Res.string.sleep,
        Res.string.energize,
        Res.string.sad,
        Res.string.romance,
        Res.string.feel_good,
        Res.string.workout,
        Res.string.party,
        Res.string.commute,
        Res.string.focus,
    )

private val HomeCardShape = RoundedCornerShape(22.dp)
private val HeaderCapsuleShape = RoundedCornerShape(26.dp)
private val AccountCardShape = RoundedCornerShape(20.dp)
private val ChipPillShape = RoundedCornerShape(50)

private val SelectedChipContainerBrush =
    Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = 0.95f),
            Color(0xFFE2E2E2),
        ),
    )

private val UnselectedChipContainerBrush =
    Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = 0.22f),
            Color.White.copy(alpha = 0.05f),
        ),
    )

private val SelectedChipBorderBrush =
    Brush.verticalGradient(
        listOf(Color.White, Color(0xFFD4D4D4)),
    )

private val UnselectedChipBorderBrush =
    Brush.verticalGradient(
        listOf(Color.White.copy(alpha = 0.50f), Color.White.copy(alpha = 0.10f)),
    )

private fun shouldShowAnnualWrappedPopup(): Boolean {
    val today = now().date
    // Show Annual Dhun Wrapped popup ONLY in December (month 12)
    if (today.monthNumber != 12) return false
    val markerFile = File(System.getProperty("java.io.tmpdir"), "dhun_annual_wrapped_seen_${today.year}.flag")
    return !markerFile.exists()
}

private fun markAnnualWrappedPopupSeen() {
    val today = now().date
    val markerFile = File(System.getProperty("java.io.tmpdir"), "dhun_annual_wrapped_seen_${today.year}.flag")
    runCatching {
        if (!markerFile.exists()) {
            markerFile.createNewFile()
        }
    }
}

@Composable
fun DynamicAmbientBackground(
    modifier: Modifier = Modifier,
    primaryColor: Color = MaterialTheme.colorScheme.primary,
    secondaryColor: Color = MaterialTheme.colorScheme.tertiary,
) {
    val animatedPrimary by animateColorAsState(
        targetValue = primaryColor,
        animationSpec = tween(1200),
        label = "PrimaryAmbient",
    )
    val animatedSecondary by animateColorAsState(
        targetValue = secondaryColor,
        animationSpec = tween(1200),
        label = "SecondaryAmbient",
    )

    val verticalGradient = remember(animatedPrimary, animatedSecondary) {
        Brush.verticalGradient(
            colors = listOf(
                animatedPrimary.copy(alpha = 0.35f),
                Color(0xFF070B12),
                animatedSecondary.copy(alpha = 0.28f),
                Color(0xFF04060A),
            ),
        )
    }

    val diagonalGradient = remember(animatedPrimary, animatedSecondary) {
        Brush.linearGradient(
            colors = listOf(
                animatedSecondary.copy(alpha = 0.25f),
                Color.Transparent,
                animatedPrimary.copy(alpha = 0.20f),
            ),
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(verticalGradient),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(diagonalGradient),
        )
    }
}

@Composable
fun Modifier.homeCleanLiquidGlass(
    backdrop: PlatformBackdrop,
    shape: Shape = HomeCardShape,
): Modifier {
    if (!LocalLiquidGlassEnabled.current) {
        return this
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.8f))
    }
    val layer = rememberGraphicsLayer()
    val borderBrush = remember {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.40f),
                Color.White.copy(alpha = 0.08f),
            ),
        )
    }
    return this
        .graphicsLayer {
            this.shape = shape
            clip = true
        }
        .clip(shape)
        .liquidGlass(backdrop, layer, 0.5f, shape)
        .border(
            width = 1.dp,
            brush = borderBrush,
            shape = shape,
        )
}

@OptIn(ExperimentalMaterial3Api::class)
@ExperimentalFoundationApi
@Composable
fun HomeScreen(
    onScrolling: (onTop: Boolean) -> Unit = {},
    viewModel: HomeViewModel = koinViewModel(),
    dataStoreManager: DataStoreManager = koinInject(),
    sharedViewModel: SharedViewModel = koinInject(),
    navController: NavController,
) {
    val customBackgroundUri by dataStoreManager.customBackgroundUri.collectAsStateWithLifecycle(initialValue = null)

    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberLazyListState()
    val isScrollingUp by scrollState.isScrollingUp()
    val latestIsScrollingUp by rememberUpdatedState(isScrollingUp)
    val accountInfo by viewModel.accountInfo.collectAsStateWithLifecycle()
    val homeData by viewModel.homeItemList.collectAsStateWithLifecycle()
    val newRelease by viewModel.newRelease.collectAsStateWithLifecycle()
    val moodMomentAndGenre by viewModel.exploreMoodItem.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val reloadDestination by sharedViewModel.reloadDestination.collectAsStateWithLifecycle()
    val pullToRefreshState = rememberPullToRefreshState()
    var isRefreshing by remember { mutableStateOf(false) }
    var autoRetryCount by rememberSaveable { mutableIntStateOf(0) }
    var showOfflineError by remember { mutableStateOf(false) }
    val chipRowState = rememberScrollState()
    val params by viewModel.params.collectAsStateWithLifecycle()
    val homeListState by viewModel.homeListState.collectAsStateWithLifecycle()
    val continuation by viewModel.continuation.collectAsStateWithLifecycle()

    LaunchedEffect(loading, homeData.isEmpty()) {
        if (!loading && homeData.isEmpty()) {
            if (autoRetryCount < 2) {
                showOfflineError = false
                delay(1500L)
                autoRetryCount++
                viewModel.getHomeItemList(params)
            } else {
                showOfflineError = true
            }
        } else if (homeData.isNotEmpty()) {
            autoRetryCount = 0
            showOfflineError = false
        }
    }

    // Podcast Channels state
    val podcastChannels by viewModel.podcastChannels.collectAsStateWithLifecycle()
    val podcastChannelsLoading by viewModel.podcastChannelsLoading.collectAsStateWithLifecycle()
    val podcastChannelQuery by viewModel.podcastChannelQuery.collectAsStateWithLifecycle()
    val allPodcastChannels by viewModel.allPodcastChannels.collectAsStateWithLifecycle()
    val allPodcastChannelsLoading by viewModel.allPodcastChannelsLoading.collectAsStateWithLifecycle()

    val shouldShowLogInAlert by viewModel.showLogInAlert.collectAsStateWithLifecycle()
    var topAppBarHeightPx by rememberSaveable { mutableIntStateOf(0) }
    val localDensity = LocalDensity.current

    val backdrop = rememberBackdrop(Color.Transparent)

    var showAnnualWrappedPopup by rememberSaveable {
        mutableStateOf(shouldShowAnnualWrappedPopup())
    }

    val accountShow by remember(homeData, accountInfo) {
        derivedStateOf {
            accountInfo != null && homeData.none { it.subtitle == accountInfo?.first }
        }
    }

    val quickPicksTitle = stringResource(Res.string.quick_picks)

    LaunchedEffect(scrollState) {
        snapshotFlow {
            val idx = scrollState.firstVisibleItemIndex
            if (idx <= 1) true else latestIsScrollingUp
        }
            .distinctUntilChanged()
            .collect { showBar ->
                onScrolling.invoke(showBar)
            }
    }

    val onRefresh: () -> Unit = {
        isRefreshing = true
        autoRetryCount = 0
        showOfflineError = false
        viewModel.getHomeItemList(params)
        if (params == HOME_PARAMS_PODCASTS) {
            viewModel.searchPodcastChannels(podcastChannelQuery)
        }
    }
    LaunchedEffect(key1 = reloadDestination) {
        if (reloadDestination == HomeDestination::class) {
            if (scrollState.firstVisibleItemIndex > 1) {
                scrollState.animateScrollToItem(0)
                sharedViewModel.reloadDestinationDone()
            } else {
                onRefresh.invoke()
            }
        }
    }
    LaunchedEffect(key1 = loading) {
        if (!loading) {
            isRefreshing = false
            sharedViewModel.reloadDestinationDone()
            coroutineScope.launch {
                pullToRefreshState.animateToHidden()
            }
        }
    }

    val shouldStartPaginate by remember {
        derivedStateOf {
            homeListState != ListState.PAGINATION_EXHAUST &&
                (
                    scrollState.layoutInfo.visibleItemsInfo
                        .lastOrNull()
                        ?.index ?: -9
                    ) >= (scrollState.layoutInfo.totalItemsCount - 2)
        }
    }

    LaunchedEffect(key1 = shouldStartPaginate) {
        if (shouldStartPaginate && homeListState == ListState.IDLE) {
            viewModel.getContinueHomeItem(continuation)
        }
    }

    if (showAnnualWrappedPopup) {
        val currentDate = remember { now().date }
        Dialog(
            onDismissRequest = {
                markAnnualWrappedPopupSeen()
                showAnnualWrappedPopup = false
            },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF1A2234).copy(alpha = 0.96f),
                                Color(0xFF0C101A).copy(alpha = 0.98f),
                            ),
                        ),
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.38f),
                                Color.White.copy(alpha = 0.10f),
                            ),
                        ),
                        shape = RoundedCornerShape(26.dp),
                    )
                    .padding(24.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(ChipPillShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "Annual Recap • ${currentDate.year}",
                            style = typo().labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                            color = Color.White.copy(alpha = 0.9f),
                        )
                    }

                    Text(
                        text = "Dhun Wrapped ${currentDate.year} is Here!",
                        style = typo().titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )

                    Text(
                        text = "Your entire ${currentDate.year} in music—top songs, favorite artists, listening hours, and sound personality.",
                        style = typo().bodyMedium,
                        color = Color.White.copy(alpha = 0.75f),
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = {
                            markAnnualWrappedPopupSeen()
                            showAnnualWrappedPopup = false
                            navController.navigate(WrappedDestination)
                        },
                        shape = ChipPillShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Icon(
                            imageVector = SimpIcons.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Watch ${currentDate.year} Wrapped",
                            style = typo().titleSmall.copy(fontWeight = FontWeight.Bold),
                        )
                    }

                    TextButton(
                        onClick = {
                            markAnnualWrappedPopupSeen()
                            showAnnualWrappedPopup = false
                        },
                    ) {
                        Text(
                            text = "Maybe Later",
                            style = typo().labelMedium,
                            color = Color.White.copy(alpha = 0.65f),
                        )
                    }
                }
            }
        }
    }

    if (shouldShowLogInAlert) {
        var doNotShowAgain by rememberSaveable { mutableStateOf(false) }
        AlertDialog(
            title = { Text(stringResource(Res.string.warning)) },
            text = {
                Column {
                    Text(text = stringResource(Res.string.log_in_warning))
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { doNotShowAgain = !doNotShowAgain }
                            .fillMaxWidth(),
                    ) {
                        Checkbox(
                            checked = doNotShowAgain,
                            onCheckedChange = { doNotShowAgain = it },
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(stringResource(Res.string.do_not_show_again))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.doneShowLogInAlert(doNotShowAgain)
                    navController.navigate(LoginDestination)
                }) {
                    Text(stringResource(Res.string.go_to_log_in_page))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.doneShowLogInAlert(doNotShowAgain)
                }) {
                    Text(stringResource(Res.string.cancel))
                }
            },
            onDismissRequest = { viewModel.doneShowLogInAlert() },
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF030508)),
    ) {
        // ==================== 1. LIVE BACKDROP SOURCE CANVAS ====================
        key(customBackgroundUri) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop),
            ) {
                val context = LocalPlatformContext.current

                val wallpaperFile = remember(customBackgroundUri) {
                    customBackgroundUri?.takeIf { it.isNotEmpty() }?.let { path ->
                        val f = File(path)
                        if (f.exists()) f else null
                    }
                }

                if (wallpaperFile != null) {
                    val lastModified = remember(wallpaperFile) { wallpaperFile.lastModified() }
                    AsyncImage(
                        model = remember(customBackgroundUri, lastModified) {
                            ImageRequest.Builder(context)
                                .data(wallpaperFile)
                                .memoryCacheKey("${customBackgroundUri}_$lastModified")
                                .diskCacheKey("${customBackgroundUri}_$lastModified")
                                .memoryCachePolicy(CachePolicy.WRITE_ONLY)
                                .crossfade(true)
                                .build()
                        },
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    DynamicAmbientBackground(
                        modifier = Modifier.fillMaxSize(),
                        primaryColor = MaterialTheme.colorScheme.primary,
                        secondaryColor = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }
        }

        // ==================== 2. SIBLING SCROLLABLE CONTENT ====================
        PullToRefreshBox(
            modifier = Modifier.fillMaxSize(),
            state = pullToRefreshState,
            onRefresh = onRefresh,
            isRefreshing = isRefreshing,
            indicator = {},
        ) {
            Crossfade(targetState = loading, label = "Home Shimmer") { loadingState ->
                if (!loadingState) {
                    if (homeData.isEmpty()) {
                        if (showOfflineError) {
                            OfflineErrorState(
                                onRetry = {
                                    autoRetryCount = 0
                                    showOfflineError = false
                                    onRefresh()
                                },
                                onOpenDownloaded = {
                                    navController.navigate(
                                        LibraryDynamicPlaylistDestination(
                                            type = LibraryDynamicPlaylistType.Downloaded.toStringParams(),
                                        ),
                                    )
                                },
                            )
                        } else {
                            // Auto-retry chal raha hai — tab tak shimmer dikhao, false error nahi
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                            ) {
                                Spacer(
                                    Modifier.height(
                                        if (topAppBarHeightPx > 0) {
                                            with(localDensity) { topAppBarHeightPx.toDp() + 14.dp }
                                        } else {
                                            165.dp
                                        },
                                    ),
                                )
                                HomeSectionCard(backdrop = backdrop) {
                                    HomeShimmer()
                                }
                            }
                        }
                        return@Crossfade
                    }

                    LazyColumn(
                        state = scrollState,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 140.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        item(key = "top_spacer", contentType = "spacer") {
                            Spacer(
                                modifier = Modifier
                                    .statusBarsPadding()
                                    .height(
                                        if (topAppBarHeightPx > 0) {
                                            with(localDensity) { topAppBarHeightPx.toDp() + 14.dp }
                                        } else {
                                            165.dp
                                        },
                                    ),
                            )
                        }

                        itemsIndexed(
                            items = homeData,
                            key = { index, item -> "home_${index}_${item.title}" },
                            contentType = { _, item ->
                                if (item.title == quickPicksTitle) "quick_picks" else "home_section"
                            },
                        ) { index, item ->
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp),
                            ) {
                                if (index == 0 && accountShow) {
                                    AccountLayout(
                                        accountName = accountInfo?.first ?: "",
                                        url = accountInfo?.second ?: "",
                                        backdrop = backdrop,
                                    )
                                    Spacer(Modifier.height(14.dp))
                                }
                                if (item.title == quickPicksTitle) {
                                    val normalizedQuickPicks = remember(item) {
                                        item.copy(
                                            contents = item.contents.mapNotNull { ct ->
                                                ct?.copy(
                                                    artists = ct.artists?.let { art ->
                                                        if (art.size > 1) art.dropLast(1) else art
                                                    },
                                                )
                                            },
                                        )
                                    }
                                    QuickPicks(
                                        homeItem = normalizedQuickPicks,
                                        navController = navController,
                                        viewModel = viewModel,
                                        backdrop = backdrop,
                                    )
                                } else {
                                    HomeSectionCard(backdrop = backdrop) {
                                        HomeItem(
                                            navController = navController,
                                            data = item,
                                        )
                                    }
                                }

                                if (params == HOME_PARAMS_PODCASTS && index == 0) {
                                    Spacer(Modifier.height(16.dp))
                                    PodcastChannelsSection(
                                        backdrop = backdrop,
                                        channels = podcastChannels,
                                        isLoading = podcastChannelsLoading,
                                        query = podcastChannelQuery,
                                        onQueryChange = { viewModel.searchPodcastChannels(it) },
                                        allChannels = allPodcastChannels,
                                        isAllLoading = allPodcastChannelsLoading,
                                        onOpenAll = { viewModel.loadAllPodcastChannels() },
                                        onSearchInsideAll = { viewModel.searchInsideAllChannels(it) },
                                        onChannelClick = { channelId ->
                                            if (channelId.startsWith("MPSP")) {
                                                navController.navigate(
                                                    PodcastDestination(podcastId = channelId),
                                                )
                                            } else {
                                                navController.navigate(
                                                    ArtistDestination(channelId = channelId),
                                                )
                                            }
                                        },
                                    )
                                }
                            }
                        }
                        item(key = "pagination_loader", contentType = "loader") {
                            AnimatedVisibility(
                                homeListState == ListState.PAGINATING,
                                enter = expandVertically(),
                                exit = fadeOut() + shrinkVertically(),
                            ) {
                                CenterLoadingBox(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp),
                                )
                            }
                        }
                        if (homeListState == ListState.PAGINATION_EXHAUST) {
                            itemsIndexed(
                                items = newRelease,
                                key = { idx, item -> "new_release_${idx}_${item.title}" },
                                contentType = { _, _ -> "home_section" },
                            ) { _, releaseItem ->
                                Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                                    HomeSectionCard(backdrop = backdrop) {
                                        HomeItem(navController = navController, data = releaseItem)
                                    }
                                }
                            }
                            item(key = "mood_section", contentType = "mood_section") {
                                moodMomentAndGenre?.let {
                                    Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                                        HomeSectionCard(backdrop = backdrop) {
                                            MoodMomentAndGenre(mood = it, navController = navController)
                                        }
                                    }
                                }
                            }
                        }
                        item(key = "end_of_page", contentType = "footer") { EndOfPage() }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                    ) {
                        Spacer(
                            Modifier.height(
                                if (topAppBarHeightPx > 0) {
                                    with(localDensity) { topAppBarHeightPx.toDp() + 14.dp }
                                } else {
                                    165.dp
                                },
                            ),
                        )
                        HomeSectionCard(backdrop = backdrop) {
                            HomeShimmer()
                        }
                    }
                }
            }
        }

        // ==================== 3. FLOATING TOP LIQUID GLASS BAR ====================
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .zIndex(100f)
                .onGloballyPositioned { coordinates ->
                    val h = coordinates.size.height
                    if (topAppBarHeightPx != h) {
                        topAppBarHeightPx = h
                    }
                },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .homeCleanLiquidGlass(
                        backdrop = backdrop,
                        shape = HeaderCapsuleShape,
                    ),
            ) {
                HomeTopAppBar(navController)

                Row(
                    modifier = Modifier
                        .horizontalScroll(chipRowState)
                        .padding(bottom = 12.dp, start = 14.dp, end = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOfHomeChip.forEach { id ->
                        val isSelected = when (params) {
                            HOME_PARAMS_PODCASTS -> id == Res.string.podcasts
                            HOME_PARAMS_RELAX -> id == Res.string.relax
                            HOME_PARAMS_SLEEP -> id == Res.string.sleep
                            HOME_PARAMS_ENERGIZE -> id == Res.string.energize
                            HOME_PARAMS_SAD -> id == Res.string.sad
                            HOME_PARAMS_ROMANCE -> id == Res.string.romance
                            HOME_PARAMS_FEEL_GOOD -> id == Res.string.feel_good
                            HOME_PARAMS_WORKOUT -> id == Res.string.workout
                            HOME_PARAMS_PARTY -> id == Res.string.party
                            HOME_PARAMS_COMMUTE -> id == Res.string.commute
                            HOME_PARAMS_FOCUS -> id == Res.string.focus
                            else -> id == Res.string.all
                        }
                        iOSGlassChip(
                            text = stringResource(id),
                            isSelected = isSelected,
                        ) {
                            when (id) {
                                Res.string.all -> viewModel.setParams(null)
                                Res.string.podcasts -> viewModel.setParams(HOME_PARAMS_PODCASTS)
                                Res.string.relax -> viewModel.setParams(HOME_PARAMS_RELAX)
                                Res.string.sleep -> viewModel.setParams(HOME_PARAMS_SLEEP)
                                Res.string.energize -> viewModel.setParams(HOME_PARAMS_ENERGIZE)
                                Res.string.sad -> viewModel.setParams(HOME_PARAMS_SAD)
                                Res.string.romance -> viewModel.setParams(HOME_PARAMS_ROMANCE)
                                Res.string.feel_good -> viewModel.setParams(HOME_PARAMS_FEEL_GOOD)
                                Res.string.workout -> viewModel.setParams(HOME_PARAMS_WORKOUT)
                                Res.string.party -> viewModel.setParams(HOME_PARAMS_PARTY)
                                Res.string.commute -> viewModel.setParams(HOME_PARAMS_COMMUTE)
                                Res.string.focus -> viewModel.setParams(HOME_PARAMS_FOCUS)
                            }
                        }
                    }
                }
            }
        }

        if (isRefreshing) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = with(localDensity) { topAppBarHeightPx.toDp() + 18.dp })
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(6.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    strokeWidth = 2.5.dp,
                    color = Color.White,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PodcastChannelsSection(
    backdrop: PlatformBackdrop,
    channels: List<Content>,
    isLoading: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    allChannels: List<Content>,
    isAllLoading: Boolean,
    onOpenAll: () -> Unit,
    onSearchInsideAll: (String) -> Unit,
    onChannelClick: (String) -> Unit,
) {
    var showAllChannelsDialog by rememberSaveable { mutableStateOf(false) }
    var allFilterQuery by rememberSaveable { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()
    val platformContext = LocalPlatformContext.current

    LaunchedEffect(allFilterQuery, showAllChannelsDialog) {
        if (showAllChannelsDialog && allFilterQuery.trim().length >= 2) {
            delay(350)
            onSearchInsideAll(allFilterQuery)
        }
    }

    val sourceForAll = remember(allChannels, channels, allFilterQuery) {
        val base = allChannels.ifEmpty { channels }
        val filtered =
            if (allFilterQuery.isBlank()) {
                base
            } else {
                base.filter { it.title.contains(allFilterQuery.trim(), ignoreCase = true) }
            }
        filtered.sortedBy { it.title.trim().lowercase() }
    }

    val groupedByLetter = remember(sourceForAll) {
        sourceForAll.groupBy { item ->
            val firstChar = item.title.trim().firstOrNull()?.uppercaseChar()
            if (firstChar != null && firstChar in 'A'..'Z') firstChar.toString() else "#"
        }
    }

    val alphabetLetters = remember {
        (('A'..'Z').map { it.toString() }) + "#"
    }

    val letterToIndexMap = remember(groupedByLetter) {
        val map = mutableMapOf<String, Int>()
        var currentIndex = 0
        groupedByLetter.forEach { (letter, list) ->
            map[letter] = currentIndex
            currentIndex += 1 + list.size
        }
        map
    }

    if (showAllChannelsDialog) {
        val allListState = rememberLazyListState()
        var activeLetter by remember { mutableStateOf<String?>(null) }

        Dialog(onDismissRequest = { showAllChannelsDialog = false }) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(580.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.verticalGradient(
                                colors =
                                    listOf(
                                        Color(0xFF1A2234).copy(alpha = 0.98f),
                                        Color(0xFF0B0F19).copy(alpha = 0.99f),
                                    ),
                            ),
                        )
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(24.dp),
                        )
                        .padding(start = 16.dp, end = 8.dp, top = 16.dp, bottom = 16.dp),
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = "All Podcast Channels",
                                style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "${sourceForAll.size} channels (A–Z)",
                                    style = typo().labelSmall,
                                    color = Color.White.copy(alpha = 0.65f),
                                )
                                if (isAllLoading) {
                                    CircularProgressIndicator(
                                        strokeWidth = 1.5.dp,
                                        color = Color.White,
                                        modifier = Modifier.size(12.dp),
                                    )
                                }
                            }
                        }
                        Box(
                            modifier =
                                Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .clickable { showAllChannelsDialog = false },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = SimpIcons.Close,
                                contentDescription = "Close",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(end = 8.dp)
                                .height(38.dp)
                                .clip(ChipPillShape)
                                .background(Color.White.copy(alpha = 0.10f))
                                .border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = 0.20f),
                                    shape = ChipPillShape,
                                )
                                .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = SimpIcons.Search,
                            contentDescription = "Filter channels",
                            tint = Color.White.copy(alpha = 0.65f),
                            modifier = Modifier.size(16.dp),
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            if (allFilterQuery.isEmpty()) {
                                Text(
                                    text = "Filter or find any channel...",
                                    style = typo().bodySmall,
                                    color = Color.White.copy(alpha = 0.50f),
                                    maxLines = 1,
                                )
                            }
                            BasicTextField(
                                value = allFilterQuery,
                                onValueChange = { allFilterQuery = it },
                                singleLine = true,
                                textStyle = typo().bodySmall.copy(color = Color.White),
                                cursorBrush = SolidColor(Color.White),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (allFilterQuery.isNotEmpty()) {
                            Icon(
                                imageVector = SimpIcons.Close,
                                contentDescription = "Clear",
                                tint = Color.White.copy(alpha = 0.75f),
                                modifier =
                                    Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .clickable { allFilterQuery = "" },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (sourceForAll.isEmpty() && isAllLoading) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = Color.White,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                    } else if (sourceForAll.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "No podcast channels found",
                                style = typo().bodySmall,
                                color = Color.White.copy(alpha = 0.65f),
                            )
                        }
                    } else {
                        Row(modifier = Modifier.fillMaxSize()) {
                            LazyColumn(
                                state = allListState,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                contentPadding = PaddingValues(bottom = 12.dp),
                            ) {
                                groupedByLetter.forEach { (letter, groupChannels) ->
                                    stickyHeader(key = "header_$letter") {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color(0xFF141B2B).copy(alpha = 0.96f))
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                        ) {
                                            Text(
                                                text = letter,
                                                style = typo().labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                    }

                                    items(
                                        items = groupChannels,
                                        key = { (it.browseId ?: "") + it.title },
                                        contentType = { "channel_row" },
                                    ) { channel ->
                                        val thumbUrl = channel.thumbnails.lastOrNull()?.url
                                        Row(
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(Color.White.copy(alpha = 0.08f))
                                                    .clickable {
                                                        val channelId = channel.browseId
                                                        if (!channelId.isNullOrBlank()) {
                                                            showAllChannelsDialog = false
                                                            onChannelClick(channelId)
                                                        }
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            AsyncImage(
                                                model = remember(thumbUrl) {
                                                    ImageRequest.Builder(platformContext)
                                                        .data(thumbUrl)
                                                        .size(120, 120)
                                                        .diskCachePolicy(CachePolicy.ENABLED)
                                                        .crossfade(true)
                                                        .build()
                                                },
                                                placeholder = rememberHolderPainter(),
                                                error = rememberHolderPainter(),
                                                contentDescription = channel.title,
                                                contentScale = ContentScale.Crop,
                                                modifier =
                                                    Modifier
                                                        .size(40.dp)
                                                        .clip(CircleShape),
                                            )
                                            Text(
                                                text = channel.title,
                                                style = typo().bodyMedium.copy(fontWeight = FontWeight.Medium),
                                                color = Color.White,
                                                maxLines = 1,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            var barHeightPx by remember { mutableIntStateOf(0) }
                            Column(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(22.dp)
                                    .clip(ChipPillShape)
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .padding(vertical = 4.dp)
                                    .onGloballyPositioned { barHeightPx = it.size.height }
                                    .pointerInput(alphabetLetters, letterToIndexMap) {
                                        detectVerticalDragGestures(
                                            onDragEnd = { activeLetter = null },
                                            onDragCancel = { activeLetter = null },
                                        ) { change, _ ->
                                            if (barHeightPx > 0) {
                                                val fraction = (change.position.y / barHeightPx).coerceIn(0f, 0.999f)
                                                val idx = (fraction * alphabetLetters.size).toInt()
                                                val chosen = alphabetLetters[idx]
                                                activeLetter = chosen
                                                val targetIdx = letterToIndexMap[chosen]
                                                if (targetIdx != null) {
                                                    coroutineScope.launch {
                                                        allListState.scrollToItem(targetIdx)
                                                    }
                                                }
                                            }
                                        }
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                alphabetLetters.forEach { letter ->
                                    val hasItems = letterToIndexMap.containsKey(letter)
                                    val isCurrent = activeLetter == letter
                                    Text(
                                        text = letter,
                                        style = typo().labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = if (isCurrent || hasItems) FontWeight.Bold else FontWeight.Normal,
                                        ),
                                        color = when {
                                            isCurrent -> MaterialTheme.colorScheme.primary
                                            hasItems -> Color.White
                                            else -> Color.White.copy(alpha = 0.30f)
                                        },
                                        modifier = Modifier.clickable(enabled = hasItems) {
                                            val targetIdx = letterToIndexMap[letter]
                                            if (targetIdx != null) {
                                                coroutineScope.launch {
                                                    allListState.animateScrollToItem(targetIdx)
                                                }
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    HomeSectionCard(backdrop = backdrop) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Podcast Channels",
                    style = typo().headlineMedium,
                    color = Color.White,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )

                Box(
                    modifier =
                        Modifier
                            .clip(ChipPillShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.30f),
                                shape = ChipPillShape,
                            )
                            .clickable {
                                allFilterQuery = ""
                                onOpenAll()
                                showAllChannelsDialog = true
                            }
                            .padding(horizontal = 14.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "All",
                        style = typo().labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                    )
                }
            }

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .height(42.dp)
                        .clip(ChipPillShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.22f),
                            shape = ChipPillShape,
                        )
                        .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = SimpIcons.Search,
                    contentDescription = "Search channels",
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp),
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search podcast channels on YouTube...",
                            style = typo().bodySmall,
                            color = Color.White.copy(alpha = 0.55f),
                            maxLines = 1,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = typo().bodySmall.copy(color = Color.White),
                        cursorBrush = SolidColor(Color.White),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (query.isNotEmpty()) {
                    Icon(
                        imageVector = SimpIcons.Close,
                        contentDescription = "Clear",
                        tint = Color.White.copy(alpha = 0.75f),
                        modifier =
                            Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .clickable { onQueryChange("") },
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                isLoading -> {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = Color.White,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }

                channels.isEmpty() -> {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No podcast channels found",
                            style = typo().bodySmall,
                            color = Color.White.copy(alpha = 0.65f),
                        )
                    }
                }

                else -> {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        items(
                            items = channels,
                            key = { (it.browseId ?: "") + it.title },
                            contentType = { "channel_card" },
                        ) { channel ->
                            HomeItemArtist(
                                forceDark = true,
                                data = channel,
                                onClick = {
                                    val channelId = channel.browseId
                                    if (!channelId.isNullOrBlank()) {
                                        onChannelClick(channelId)
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeSectionCard(
    backdrop: PlatformBackdrop,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .homeCleanLiquidGlass(
                backdrop = backdrop,
                shape = HomeCardShape,
            )
            .padding(vertical = 12.dp),
        content = content,
    )
}

@Composable
fun iOSGlassChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val containerBrush = if (isSelected) SelectedChipContainerBrush else UnselectedChipContainerBrush
    val borderBrush = if (isSelected) SelectedChipBorderBrush else UnselectedChipBorderBrush
    val contentColor = if (isSelected) Color.Black else Color.White

    Box(
        modifier = Modifier
            .clip(ChipPillShape)
            .background(brush = containerBrush)
            .border(
                width = 1.dp,
                brush = borderBrush,
                shape = ChipPillShape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = typo().labelSmall.copy(fontSize = 12.sp),
            color = contentColor,
            maxLines = 1,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopAppBar(navController: NavController) {
    val hour = remember {
        now().time.hour
    }
    TopAppBar(
        windowInsets = WindowInsets(0, 0, 0, 0),
        title = {
            Column {
                Text(
                    text = stringResource(Res.string.app_name),
                    style = typo().titleMedium,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 2.dp),
                )
                Text(
                    text = when (hour) {
                        in 6..12 -> stringResource(Res.string.good_morning)
                        in 13..17 -> stringResource(Res.string.good_afternoon)
                        in 18..23 -> stringResource(Res.string.good_evening)
                        else -> stringResource(Res.string.good_night)
                    },
                    style = typo().bodySmall,
                    color = Color.White.copy(alpha = 0.75f),
                )
            }
        },
        actions = {
            RippleIconButton(imageVector = AnalyticsIcon, tint = Color.White) {
                navController.navigate(AnalyticsDestination)
            }
            RippleIconButton(imageVector = SimpIcons.History, tint = Color.White) {
                navController.navigate(RecentlySongsDestination)
            }
            ListenTogetherIconButton { navController.navigate(ListenTogetherDestination) }
            RippleIconButton(imageVector = SimpIcons.Settings, tint = Color.White) {
                navController.navigate(SettingsDestination)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
        ),
    )
}

@Composable
fun AccountLayout(
    accountName: String,
    url: String,
    backdrop: PlatformBackdrop,
) {
    val platformContext = LocalPlatformContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .homeCleanLiquidGlass(
                backdrop = backdrop,
                shape = AccountCardShape,
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Text(
            text = stringResource(Res.string.welcome_back),
            style = typo().bodyMedium,
            color = Color.White.copy(alpha = 0.70f),
            modifier = Modifier.padding(bottom = 3.dp),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = remember(url) {
                    ImageRequest.Builder(platformContext)
                        .data(url)
                        .size(120, 120)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .diskCacheKey(url)
                        .crossfade(true)
                        .build()
                },
                placeholder = rememberHolderPainter(),
                error = rememberHolderPainter(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape),
            )
            Text(
                text = accountName,
                style = typo().headlineMedium,
                color = Color.White,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
}

@ExperimentalFoundationApi
@Composable
fun QuickPicks(
    homeItem: HomeItem,
    navController: NavController,
    viewModel: HomeViewModel = koinViewModel(),
    backdrop: PlatformBackdrop,
) {
    val lazyListState = rememberLazyGridState()
    val snapperFlingBehavior = rememberSnapFlingBehavior(SnapLayoutInfoProvider(lazyGridState = lazyListState, snapPosition = SnapPosition.Start))
    var widthDp by remember { mutableStateOf(0.dp) }
    var bottomSheetShow by remember { mutableStateOf(false) }
    var track by remember { mutableStateOf<Track?>(null) }
    val localDensity = LocalDensity.current

    if (bottomSheetShow) {
        NowPlayingBottomSheet(
            onDismiss = { bottomSheetShow = false },
            song = track?.toSongEntity(),
            navController = navController,
        )
    }

    Column(
        Modifier
            .fillMaxWidth()
            .homeCleanLiquidGlass(
                backdrop = backdrop,
                shape = HomeCardShape,
            )
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .onGloballyPositioned { coordinates ->
                val newWidth = with(localDensity) { coordinates.size.width.toDp() }
                if (widthDp != newWidth) {
                    widthDp = newWidth
                }
            },
    ) {
        Text(
            text = stringResource(Res.string.let_s_start_with_a_radio),
            style = typo().bodySmall,
            color = Color.White.copy(alpha = 0.70f),
        )
        Text(
            text = stringResource(Res.string.quick_picks),
            style = typo().headlineMedium,
            color = Color.White,
            maxLines = 1,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
        )
        Spacer(modifier = Modifier.height(6.dp))
        LazyHorizontalGrid(
            rows = GridCells.Fixed(4),
            modifier = Modifier.height(256.dp),
            state = lazyListState,
            flingBehavior = snapperFlingBehavior,
        ) {
            itemsIndexed(
                items = homeItem.contents,
                key = { idx, item -> "qp_${item?.videoId ?: item?.title}_$idx" },
                contentType = { _, _ -> "quick_pick_item" },
            ) { _, content ->
                if (content != null) {
                    QuickPicksItem(
                        onClick = {
                            val firstQueue: Track = content.toTrack()
                            viewModel.setQueueData(
                                QueueData.Data(
                                    listTracks = arrayListOf(firstQueue),
                                    firstPlayedTrack = firstQueue,
                                    playlistId = "RDAMVM${content.videoId}",
                                    playlistName = "\"${content.title}\" Radio",
                                    playlistType = PlaylistType.RADIO,
                                    continuation = null,
                                ),
                            )
                            viewModel.loadMediaItem(firstQueue, type = Config.SONG_CLICK)
                        },
                        onLongClick = {
                            track = content.toTrack()
                            bottomSheetShow = true
                        },
                        data = content,
                        widthDp = widthDp,
                    )
                }
            }
        }
    }
}

@Composable
fun MoodMomentAndGenre(
    mood: Mood,
    navController: NavController,
) {
    Column(Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
        Text(
            text = stringResource(Res.string.let_s_pick_a_playlist_for_you),
            style = typo().bodyMedium,
            color = Color.White.copy(alpha = 0.70f),
        )
        mood.sections.forEach { section ->
            val gridState = rememberLazyGridState()
            val flingBehavior = rememberSnapFlingBehavior(SnapLayoutInfoProvider(lazyGridState = gridState))
            Text(
                text = section.title,
                style = typo().headlineMedium,
                color = Color.White,
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
            )
            LazyHorizontalGrid(
                rows = GridCells.Fixed(3),
                modifier = Modifier.height(210.dp),
                state = gridState,
                flingBehavior = flingBehavior,
            ) {
                itemsIndexed(
                    items = section.items,
                    key = { idx, item -> "mood_${item.params}_$idx" },
                    contentType = { _, _ -> "mood_item" },
                ) { _, item ->
                    MoodMomentAndGenreHomeItem(
                        title = item.title,
                        stripeColor = item.stripeColor,
                    ) {
                        navController.navigate(MoodDestination(item.params))
                    }
                }
            }
        }
    }
}

@Composable
fun ChartTitle() {
    Column {
        Text(
            text = stringResource(Res.string.what_is_best_choice_today),
            style = typo().bodyMedium,
            color = Color.White.copy(alpha = 0.70f),
        )
        Text(
            text = stringResource(Res.string.chart),
            style = typo().headlineMedium,
            color = Color.White,
            maxLines = 1,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp),
        )
    }
}

@Composable
fun ChartData(
    chart: Chart,
    navController: NavController,
) {
    var gridWidthDp by remember { mutableStateOf(0.dp) }
    val localDensity = LocalDensity.current

    val lazyListState2 = rememberLazyGridState()
    val snapperFlingBehavior2 = rememberSnapFlingBehavior(SnapLayoutInfoProvider(lazyGridState = lazyListState2))

    Column(
        Modifier.onGloballyPositioned { coordinates ->
            val newWidth = with(localDensity) { coordinates.size.width.toDp() }
            if (gridWidthDp != newWidth) {
                gridWidthDp = newWidth
            }
        },
    ) {
        chart.listChartItem.forEach { item ->
            Text(
                text = item.title,
                style = typo().headlineMedium,
                color = Color.White,
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
            )
            val lazyListState = rememberLazyListState()
            val snapperFlingBehavior = rememberSnapFlingBehavior(SnapLayoutInfoProvider(lazyListState = lazyListState))
            LazyRow(
                state = lazyListState,
                flingBehavior = snapperFlingBehavior,
            ) {
                items(
                    count = item.playlists.size,
                    key = { index ->
                        val data = item.playlists[index]
                        "chart_pl_${data.id}_${data.title}_$index"
                    },
                    contentType = { "chart_playlist" },
                ) {
                    HomeItemContentPlaylist(
                        onClick = {
                            navController.navigate(
                                PlaylistDestination(
                                    playlistId = item.playlists[it].id,
                                    isYourYouTubePlaylist = false,
                                ),
                            )
                        },
                        data = item.playlists[it],
                    )
                }
            }
        }
        Text(
            text = stringResource(Res.string.top_artists),
            style = typo().headlineMedium,
            color = Color.White,
            maxLines = 1,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
        )
        LazyHorizontalGrid(
            rows = GridCells.Fixed(3),
            modifier = Modifier.height(240.dp),
            state = lazyListState2,
            flingBehavior = snapperFlingBehavior2,
        ) {
            items(
                count = chart.artists.itemArtists.size,
                key = { index ->
                    val item = chart.artists.itemArtists[index]
                    "chart_artist_${item.browseId}_${item.title}_$index"
                },
                contentType = { "chart_artist" },
            ) {
                val data = chart.artists.itemArtists[it]
                ItemArtistChart(
                    onClick = {
                        navController.navigate(ArtistDestination(channelId = data.browseId))
                    },
                    data = data,
                    widthDp = gridWidthDp,
                )
            }
        }
    }
}