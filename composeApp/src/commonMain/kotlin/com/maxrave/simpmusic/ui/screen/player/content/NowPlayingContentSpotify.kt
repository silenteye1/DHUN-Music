@file:OptIn(ExperimentalMaterial3Api::class)

package com.maxrave.simpmusic.ui.screen.player.content

import androidx.compose.animation.Animatable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.kmpalette.rememberPaletteState
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.maxrave.common.Config.MAIN_PLAYER
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.mediaservice.handler.RepeatState
import com.maxrave.simpmusic.Platform
import com.maxrave.simpmusic.expect.ui.MediaPlayerView
import com.maxrave.simpmusic.expect.ui.MediaPlayerViewWithSubtitle
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.expect.ui.PlatformCastButton
import com.maxrave.simpmusic.expect.ui.toImageBitmap
import com.maxrave.simpmusic.extension.formatDuration
import com.maxrave.simpmusic.extension.getColorFromPalette
import com.maxrave.simpmusic.extension.getScreenSizeInfo
import com.maxrave.simpmusic.extension.isElementVisible
import com.maxrave.simpmusic.extension.parseTimestampToMilliseconds
import com.maxrave.simpmusic.extension.smoothScrimBrush
import com.maxrave.simpmusic.getPlatform
import com.maxrave.simpmusic.ui.component.AIBadge
import com.maxrave.simpmusic.ui.component.DescriptionView
import com.maxrave.simpmusic.ui.component.ExplicitBadge
import com.maxrave.simpmusic.ui.component.HeartCheckBox
import com.maxrave.simpmusic.ui.component.LyricsView
import com.maxrave.simpmusic.ui.component.PlayPauseButton
import com.maxrave.simpmusic.ui.component.PlayerControlLayout
import com.maxrave.simpmusic.ui.component.frostedGlass
import com.maxrave.simpmusic.ui.component.lyrics.ShareLyricsSheet
import com.maxrave.simpmusic.ui.component.lyrics.toShareLyricsLines
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import com.maxrave.simpmusic.ui.icon.Forward5
import com.maxrave.simpmusic.ui.icon.Fullscreen
import com.maxrave.simpmusic.ui.icon.Info
import com.maxrave.simpmusic.ui.icon.MoreVert
import com.maxrave.simpmusic.ui.icon.PlaylistAdd
import com.maxrave.simpmusic.ui.icon.QueueMusic
import com.maxrave.simpmusic.ui.icon.Replay5
import com.maxrave.simpmusic.ui.icon.Share
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.Subtitles
import com.maxrave.simpmusic.ui.icon.SubtitlesOff
import com.maxrave.simpmusic.ui.icon.ThumbsUpDown
import com.maxrave.simpmusic.ui.screen.player.LocalPlayerBackdrop
import com.maxrave.simpmusic.ui.theme.LocalIsDarkTheme
import com.maxrave.simpmusic.ui.theme.blackMoreOverlay
import com.maxrave.simpmusic.ui.theme.overlay
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.LyricsProvider
import com.maxrave.simpmusic.viewModel.UIEvent
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.rememberHazeState
import kotlin.math.roundToLong
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.artists
import simpmusic.composeapp.generated.resources.crossfading
import simpmusic.composeapp.generated.resources.description
import simpmusic.composeapp.generated.resources.like_and_dislike
import simpmusic.composeapp.generated.resources.line_synced
import simpmusic.composeapp.generated.resources.lyrics
import simpmusic.composeapp.generated.resources.lyrics_provider_betterlyrics
import simpmusic.composeapp.generated.resources.lyrics_provider_lrc
import simpmusic.composeapp.generated.resources.lyrics_provider_simpmusic
import simpmusic.composeapp.generated.resources.lyrics_provider_youtube
import simpmusic.composeapp.generated.resources.now_playing_upper
import simpmusic.composeapp.generated.resources.offline_mode
import simpmusic.composeapp.generated.resources.playing_on_device
import simpmusic.composeapp.generated.resources.published_at
import simpmusic.composeapp.generated.resources.rate_lyrics
import simpmusic.composeapp.generated.resources.rich_synced
import simpmusic.composeapp.generated.resources.share_lyrics
import simpmusic.composeapp.generated.resources.show
import simpmusic.composeapp.generated.resources.spotify_lyrics_provider
import simpmusic.composeapp.generated.resources.unsynced
import simpmusic.composeapp.generated.resources.view_count

private val LiquidGlassRimBrush =
    Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = 0.42f),
            Color.White.copy(alpha = 0.08f),
        ),
    )

private val DefaultGlassShape = RoundedCornerShape(26.dp)
private val CardGlassShape = RoundedCornerShape(20.dp)
private val DesktopCardGlassShape = RoundedCornerShape(22.dp)
private val PillGlassShape = RoundedCornerShape(50)
private val ToolbarGlassShape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)

@Composable
fun Modifier.playerLiquidGlass(
    backdrop: PlatformBackdrop?,
    shape: Shape = DefaultGlassShape,
    hazeState: HazeState? = null,
    isLiquidGlassEnabled: Boolean = true,
): Modifier {
    if (backdrop != null && isLiquidGlassEnabled) {
        val isDark = LocalIsDarkTheme.current
        val surfaceColor = remember(isDark) {
            (if (isDark) Color.Black else Color.White).copy(alpha = 0.22f)
        }
        return this
            .clip(shape)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { shape },
                highlight = { Highlight.Plain },
                effects = {
                    vibrancy()
                    colorControls(
                        brightness = 0.05f,
                        contrast = 1.05f,
                        saturation = 1.3f,
                    )
                    blur(10.dp.toPx())
                    lens(10.dp.toPx(), 20.dp.toPx(), false)
                },
                onDrawSurface = {
                    drawRect(surfaceColor)
                },
            )
            .border(
                width = 1.dp,
                brush = LiquidGlassRimBrush,
                shape = shape,
            )
    }

    if (hazeState != null) {
        return this.frostedGlass(
            hazeState = hazeState,
            shape = shape,
            isDarkTheme = true,
            isLiquidGlassEnabled = isLiquidGlassEnabled,
        )
    }

    return this
        .clip(shape)
        .background(Color.Black.copy(alpha = 0.45f))
        .border(1.dp, Color.White.copy(alpha = 0.15f), shape)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NowPlayingContentSpotify(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
    dataStoreManager: DataStoreManager = koinInject(),
) {
    val isLiquidGlassEnabled by remember {
        dataStoreManager.enableLiquidGlass.map { it == DataStoreManager.TRUE }
    }.collectAsStateWithLifecycle(initialValue = true)
    val hazeState = rememberHazeState(blurEnabled = isLiquidGlassEnabled)
    val playerBackdrop = LocalPlayerBackdrop.current
    val platformContext = LocalPlatformContext.current

    val screenInfo = getScreenSizeInfo()
    val localDensity = LocalDensity.current
    val uriHandler = LocalUriHandler.current

    val isRepeatOne = state.controllerState.repeatState is RepeatState.One
    var showShareLyricsSheet by rememberSaveable { mutableStateOf(false) }

    var topAppBarHeightDp by rememberSaveable { mutableIntStateOf(0) }
    var middleLayoutHeightDp by rememberSaveable { mutableIntStateOf(0) }
    var infoLayoutHeightDp by rememberSaveable { mutableIntStateOf(0) }
    var middleLayoutPaddingDp by rememberSaveable { mutableIntStateOf(0) }
    val minimumPaddingDp by rememberSaveable { mutableIntStateOf(20) }

    val speedScope = rememberCoroutineScope()
    var is2xActive by remember { mutableStateOf(false) }
    var normalSpeed by remember { mutableFloatStateOf(1f) }

    val isDesktop = remember { getPlatform() == Platform.Desktop }

    val currentTrack = state.artworkQueue.getOrNull(state.currentOrderIndex)
    val isPodcastTrack =
        remember(
            state.screenData.playlistName,
            state.screenData.nowPlayingTitle,
            currentTrack?.videoType,
            currentTrack?.durationSeconds,
        ) {
            val durationSec = currentTrack?.durationSeconds ?: 0
            currentTrack?.videoType?.contains("PODCAST", ignoreCase = true) == true ||
                currentTrack?.videoType?.contains("EPISODE", ignoreCase = true) == true ||
                state.screenData.playlistName.contains("podcast", ignoreCase = true) ||
                state.screenData.playlistName.contains("episode", ignoreCase = true) ||
                state.screenData.nowPlayingTitle.contains("podcast", ignoreCase = true) ||
                state.screenData.nowPlayingTitle.contains("episode", ignoreCase = true) ||
                state.screenData.nowPlayingTitle.contains("ep.", ignoreCase = true) ||
                durationSec >= 1800
        }

    LaunchedEffect(isPodcastTrack, state.shouldShowVideo) {
        if (!isPodcastTrack && state.shouldShowVideo) {
            actions.onToggleVideoMode(false)
        }
    }

    LaunchedEffect(
        topAppBarHeightDp,
        screenInfo,
        infoLayoutHeightDp,
        middleLayoutHeightDp,
        minimumPaddingDp,
    ) {
        if (topAppBarHeightDp > 0 && middleLayoutHeightDp > 0 && infoLayoutHeightDp > 0 && screenInfo.hDP > 0) {
            val result = (screenInfo.hDP - topAppBarHeightDp - middleLayoutHeightDp - infoLayoutHeightDp - minimumPaddingDp) / 2
            middleLayoutPaddingDp = if (result > minimumPaddingDp) result else minimumPaddingDp
        }
    }

    var showHideFullscreenOverlay by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(key1 = showHideFullscreenOverlay) {
        if (showHideFullscreenOverlay) {
            delay(3000)
            showHideFullscreenOverlay = false
        }
    }

    // =========================================================================
    // DESKTOP WIDESCREEN TWO-COLUMN LAYOUT
    // =========================================================================
    if (isDesktop) {
        val rightColumnScrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            CenterAlignedTopAppBar(
                modifier = Modifier.fillMaxWidth(),
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = stringResource(Res.string.now_playing_upper),
                            style = typo().labelSmall.copy(fontSize = 11.sp, letterSpacing = 1.2.sp),
                            color = Color.White.copy(alpha = 0.7f),
                        )
                        Text(
                            text = state.screenData.playlistName,
                            style = typo().titleSmall.copy(fontSize = 14.sp),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier
                                .widthIn(max = 500.dp)
                                .basicMarquee(
                                    iterations = Int.MAX_VALUE,
                                    animationMode = MarqueeAnimationMode.Immediately,
                                ),
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { actions.onDismiss() }) {
                        Icon(
                            imageVector = state.dismissIcon,
                            contentDescription = "Back",
                            tint = Color.White,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { actions.onShowMoreSheet() }) {
                        Icon(
                            imageVector = SimpIcons.MoreVert,
                            contentDescription = "More",
                            tint = Color.White,
                        )
                    }
                },
            )

            if (isPodcastTrack) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    SongVideoSwitchPill(
                        isVideoSelected = state.shouldShowVideo,
                        backdrop = playerBackdrop,
                        hazeState = hazeState,
                        isLiquidGlassEnabled = isLiquidGlassEnabled,
                        onSelectMode = { actions.onToggleVideoMode(it) },
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.45f)
                        .fillMaxHeight()
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    var artworkUrl by remember(state.screenData.thumbnailURL) {
                        mutableStateOf(state.screenData.thumbnailURL)
                    }
                    val showVideoPlayer = isPodcastTrack && state.shouldShowVideo
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .widthIn(max = 310.dp)
                            .fillMaxWidth(0.75f)
                            .aspectRatio(if (!showVideoPlayer) 1f else 16f / 9f)
                            .shadow(
                                elevation = 24.dp,
                                shape = CardGlassShape,
                                spotColor = state.spotShadowColor.copy(alpha = 0.75f),
                                ambientColor = Color.Black.copy(alpha = 0.4f),
                            )
                            .clip(CardGlassShape),
                    ) {
                        if (showVideoPlayer) {
                            MediaPlayerViewWithSubtitle(
                                playerName = MAIN_PLAYER,
                                modifier = Modifier.fillMaxSize(),
                                shouldShowSubtitle = true,
                                shouldPip = false,
                                shouldScaleDownSubtitle = true,
                                timelineState = state.timelineState,
                                lyricsData = state.screenData.lyricsData?.lyrics,
                                translatedLyricsData = state.screenData.lyricsData?.translatedLyrics?.first,
                                isInPipMode = state.isInPipMode,
                                mainTextStyle = typo().bodyLarge,
                                translatedTextStyle = typo().bodyMedium,
                            )
                        } else {
                            AsyncImage(
                                model = remember(artworkUrl) {
                                    ImageRequest
                                        .Builder(platformContext)
                                        .data(artworkUrl)
                                        .size(640, 640)
                                        .memoryCachePolicy(CachePolicy.ENABLED)
                                        .diskCacheKey(artworkUrl + "BIGGER")
                                        .crossfade(false)
                                        .build()
                                },
                                contentDescription = state.screenData.nowPlayingTitle,
                                onSuccess = {
                                    actions.onArtworkBitmap(it.result.image.toImageBitmap())
                                },
                                onError = {
                                    val fallback = artworkUrl?.replace("maxresdefault", "hqdefault")
                                    if (fallback != null && fallback != artworkUrl) artworkUrl = fallback
                                },
                                contentScale = ContentScale.Crop,
                                placeholder = rememberHolderPainter(),
                                error = rememberHolderPainter(),
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    NowPlayingTrackInfoRow(
                        state = state,
                        actions = actions,
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth()
                            .playerLiquidGlass(
                                backdrop = playerBackdrop,
                                shape = DefaultGlassShape,
                                hazeState = hazeState,
                                isLiquidGlassEnabled = isLiquidGlassEnabled,
                            )
                            .padding(top = 10.dp, bottom = 12.dp),
                    ) {
                        Column {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(24.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                        if (state.timelineState.loading) {
                                            LinearProgressIndicator(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(8.dp)),
                                                color = Color.White.copy(alpha = 0.5f),
                                                trackColor = Color.White.copy(alpha = 0.12f),
                                                strokeCap = StrokeCap.Round,
                                            )
                                        } else {
                                            LinearProgressIndicator(
                                                progress = { state.timelineState.bufferedPercent.toFloat() / 100f },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(8.dp)),
                                                color = Color.White.copy(alpha = 0.45f),
                                                trackColor = Color.White.copy(alpha = 0.12f),
                                                strokeCap = StrokeCap.Round,
                                                drawStopIndicator = {},
                                            )
                                        }
                                    }
                                }
                                CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                    Slider(
                                        value = state.sliderValue / 100f,
                                        onValueChangeFinished = { actions.onSliderChangeFinished() },
                                        onValueChange = { actions.onSliderChange(it * 100f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 3.dp)
                                            .align(Alignment.TopCenter),
                                        track = { sliderState ->
                                            SliderDefaults.Track(
                                                modifier = Modifier.height(4.dp),
                                                enabled = true,
                                                sliderState = sliderState,
                                                colors = SliderDefaults.colors().copy(
                                                    thumbColor = state.sliderTrackColor,
                                                    activeTrackColor = state.sliderTrackColor,
                                                    inactiveTrackColor = Color.Transparent,
                                                ),
                                                thumbTrackGapSize = 0.dp,
                                                drawTick = { _, _ -> },
                                                drawStopIndicator = null,
                                            )
                                        },
                                        thumb = {
                                            SliderDefaults.Thumb(
                                                modifier = Modifier
                                                    .height(18.dp)
                                                    .width(8.dp)
                                                    .padding(vertical = 4.dp),
                                                thumbSize = DpSize(8.dp, 8.dp),
                                                interactionSource = remember { MutableInteractionSource() },
                                                colors = SliderDefaults.colors().copy(
                                                    thumbColor = state.sliderTrackColor,
                                                    activeTrackColor = state.sliderTrackColor,
                                                    inactiveTrackColor = Color.Transparent,
                                                ),
                                                enabled = true,
                                            )
                                        },
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                            ) {
                                Text(
                                    text = formatDuration((state.timelineState.total * (state.sliderValue / 100f)).roundToLong()),
                                    style = typo().bodySmall.copy(fontSize = 11.sp),
                                    color = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Left,
                                )
                                Text(
                                    text = formatDuration(state.timelineState.total),
                                    style = typo().bodySmall.copy(fontSize = 11.sp),
                                    color = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Right,
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            PlayerControlLayout(state.controllerState) {
                                actions.onUIEvent(it)
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    IconButton(
                                        modifier = Modifier.size(26.dp).clip(CircleShape),
                                        onClick = { actions.onShowInfo() },
                                    ) {
                                        Icon(
                                            imageVector = SimpIcons.Info,
                                            tint = Color.White.copy(alpha = 0.85f),
                                            contentDescription = "Info",
                                        )
                                    }
                                    PlatformCastButton(
                                        modifier = Modifier.size(26.dp),
                                        tint = if (state.castState.isRemote) Color.Cyan else Color.White.copy(alpha = 0.85f),
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    IconButton(
                                        modifier = Modifier.size(26.dp).clip(CircleShape),
                                        onClick = { actions.onShowAddToPlaylist() },
                                    ) {
                                        Icon(
                                            imageVector = SimpIcons.PlaylistAdd,
                                            tint = Color.White.copy(alpha = 0.85f),
                                            contentDescription = "Add to Playlist",
                                        )
                                    }
                                    IconButton(
                                        modifier = Modifier.size(26.dp).clip(CircleShape),
                                        onClick = { actions.onShowQueue() },
                                    ) {
                                        Icon(
                                            imageVector = SimpIcons.QueueMusic,
                                            tint = Color.White.copy(alpha = 0.85f),
                                            contentDescription = "Queue",
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(0.55f)
                        .fillMaxHeight()
                        .verticalScroll(rightColumnScrollState)
                        .padding(end = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (state.screenData.lyricsData != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .playerLiquidGlass(
                                    backdrop = playerBackdrop,
                                    shape = DesktopCardGlassShape,
                                    hazeState = hazeState,
                                    isLiquidGlassEnabled = isLiquidGlassEnabled,
                                ),
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = stringResource(Res.string.lyrics),
                                        style = typo().titleSmall,
                                        color = Color.White,
                                    )
                                    if (state.screenData.lyricsData?.translatedLyrics?.second == LyricsProvider.AI) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        AIBadge()
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    if (state.screenData.lyricsData.canVote()) {
                                        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                            IconButton(onClick = { actions.onShowVoteDialog() }) {
                                                Icon(
                                                    imageVector = SimpIcons.ThumbsUpDown,
                                                    contentDescription = stringResource(Res.string.rate_lyrics),
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                        IconButton(onClick = { showShareLyricsSheet = true }) {
                                            Icon(
                                                imageVector = SimpIcons.Share,
                                                contentDescription = stringResource(Res.string.share_lyrics),
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                        TextButton(
                                            onClick = { actions.onShowFullscreenLyrics() },
                                            contentPadding = PaddingValues(0.dp),
                                            modifier = Modifier.height(20.dp).wrapContentWidth(),
                                        ) {
                                            Text(text = stringResource(Res.string.show), color = Color.White)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(420.dp),
                                ) {
                                    state.screenData.lyricsData?.let {
                                        LyricsView(
                                            lyricsData = it,
                                            timeLine = state.timelineFlow,
                                            onLineClick = { f ->
                                                actions.onUIEvent(UIEvent.UpdateProgress(f))
                                            },
                                        )
                                    }
                                }
                                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = when (state.screenData.lyricsData?.lyrics?.syncType) {
                                            "LINE_SYNCED" -> stringResource(Res.string.line_synced)
                                            "RICH_SYNCED" -> stringResource(Res.string.rich_synced)
                                            else -> stringResource(Res.string.unsynced)
                                        },
                                        style = typo().bodySmall,
                                        color = Color.White.copy(alpha = 0.6f),
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                                    )
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                                .playerLiquidGlass(
                                    backdrop = playerBackdrop,
                                    shape = DesktopCardGlassShape,
                                    hazeState = hazeState,
                                    isLiquidGlassEnabled = isLiquidGlassEnabled,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "No lyrics available for this track",
                                style = typo().bodyMedium,
                                color = Color.White.copy(alpha = 0.5f),
                            )
                        }
                    }

                    if (state.screenData.songInfoData != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .playerLiquidGlass(
                                    backdrop = playerBackdrop,
                                    shape = CardGlassShape,
                                    hazeState = hazeState,
                                    isLiquidGlassEnabled = isLiquidGlassEnabled,
                                )
                                .clickable { actions.onNavigateToArtist() },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                val thumb = state.screenData.songInfoData?.authorThumbnail
                                AsyncImage(
                                    model = remember(thumb) {
                                        ImageRequest
                                            .Builder(platformContext)
                                            .data(thumb)
                                            .size(200, 200)
                                            .diskCachePolicy(CachePolicy.ENABLED)
                                            .diskCacheKey(thumb)
                                            .crossfade(false)
                                            .build()
                                    },
                                    placeholder = rememberHolderPainter(isVideo = true),
                                    error = rememberHolderPainter(isVideo = true),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(Res.string.artists),
                                        style = typo().labelSmall,
                                        color = Color.White.copy(alpha = 0.65f),
                                    )
                                    Text(
                                        text = state.screenData.songInfoData?.author ?: "",
                                        style = typo().titleMedium,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = state.screenData.songInfoData?.subscribers ?: "",
                                        style = typo().bodySmall,
                                        color = Color.White.copy(alpha = 0.7f),
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .playerLiquidGlass(
                                    backdrop = playerBackdrop,
                                    shape = CardGlassShape,
                                    hazeState = hazeState,
                                    isLiquidGlassEnabled = isLiquidGlassEnabled,
                                ),
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(18.dp)
                                    .fillMaxWidth(),
                            ) {
                                Text(
                                    text = stringResource(Res.string.published_at, state.screenData.songInfoData?.uploadDate ?: ""),
                                    style = typo().labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = stringResource(
                                        Res.string.view_count,
                                        "%,d".format(state.screenData.songInfoData?.viewCount),
                                    ),
                                    style = typo().labelMedium,
                                    color = Color.White,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                DescriptionView(
                                    text = state.screenData.songInfoData?.description ?: "",
                                    onTimeClicked = { raw ->
                                        val timestamp = parseTimestampToMilliseconds(raw)
                                        if (timestamp != 0.0 && timestamp < state.timelineState.total) {
                                            actions.onUIEvent(
                                                UIEvent.UpdateProgress(
                                                    ((timestamp * 100) / state.timelineState.total).toFloat(),
                                                ),
                                            )
                                        }
                                    },
                                    onURLClicked = { url ->
                                        uriHandler.openUri(url)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        state.screenData.lyricsData?.let { lyricsData ->
            if (showShareLyricsSheet) {
                ShareLyricsSheet(
                    lines = lyricsData.toShareLyricsLines(),
                    songTitle = state.screenData.nowPlayingTitle,
                    artistName = state.screenData.artistName,
                    artwork = state.screenData.bitmap,
                    seedColor = state.startColor.value,
                    initialLineIndex = state.currentLyricLineIndex,
                    onDismiss = { showShareLyricsSheet = false },
                )
            }
        }
        return
    }

    // =========================================================================
    // ANDROID MOBILE VERTICAL LAYOUT
    // =========================================================================
    Box {
        Column(
            Modifier
                .verticalScroll(
                    state.mainScrollState,
                    enabled = state.isExpanded,
                )
                .background(Color.Transparent),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                HorizontalPager(
                    state = state.artworkPagerState,
                    modifier =
                        Modifier
                            .height(screenInfo.hDP.dp)
                            .fillMaxWidth(),
                    beyondViewportPageCount = 1,
                    userScrollEnabled = !isRepeatOne && state.artworkQueue.isNotEmpty() && !is2xActive,
                    key = { idx ->
                        val vid = state.artworkQueue.getOrNull(idx)?.videoId.orEmpty()
                        "artwork_${vid}_$idx"
                    },
                ) { page ->
                    val pageTrack = state.artworkQueue.getOrNull(page)
                    val isCurrentArtworkPage = page == state.currentOrderIndex
                    val showVideoPlayer = isPodcastTrack && state.shouldShowVideo
                    val pageHasCanvas = isCurrentArtworkPage && state.screenData.canvasData != null && !showVideoPlayer

                    val pagePaletteState = rememberPaletteState()
                    val pageStartColor =
                        remember(pageTrack?.videoId) {
                            Animatable(Color.Transparent)
                        }
                    LaunchedEffect(pagePaletteState, pageTrack?.videoId) {
                        snapshotFlow { pagePaletteState.palette }
                            .distinctUntilChanged()
                            .collectLatest { palette ->
                                pageStartColor.animateTo(
                                    palette.getColorFromPalette(),
                                )
                            }
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .clipToBounds()
                                .clickable(
                                    enabled = pageHasCanvas,
                                    onClick = {
                                        if (state.mainScrollState.value == 0) {
                                            actions.onToggleControls()
                                        }
                                    },
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() },
                                ),
                    ) {
                        if (pageHasCanvas) {
                            Crossfade(targetState = state.screenData.canvasData?.isVideo) { isVideo ->
                                if (isVideo == true) {
                                    state.screenData.canvasData?.url?.let { url ->
                                        MediaPlayerView(
                                            url = url,
                                            modifier =
                                                Modifier
                                                    .fillMaxHeight()
                                                    .wrapContentWidth(unbounded = true, align = Alignment.CenterHorizontally)
                                                    .align(Alignment.Center),
                                        )
                                    }
                                } else if (isVideo == false) {
                                    val canvasUrl = state.screenData.canvasData?.url
                                    AsyncImage(
                                        model = remember(canvasUrl) {
                                            ImageRequest
                                                .Builder(platformContext)
                                                .data(canvasUrl)
                                                .diskCachePolicy(CachePolicy.ENABLED)
                                                .diskCacheKey(canvasUrl)
                                                .crossfade(350)
                                                .build()
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                            Crossfade(
                                targetState = state.showControlLayout,
                                modifier =
                                    Modifier
                                        .fillMaxSize()
                                        .align(Alignment.BottomCenter),
                            ) { focused ->
                                if (focused) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .fillMaxSize()
                                                .background(
                                                    smoothScrimBrush(
                                                        from = overlay,
                                                        to = Color.Black.copy(alpha = 0.5f),
                                                        startFraction = 0.2f,
                                                    ),
                                                ),
                                    )
                                } else {
                                    Box(
                                        modifier =
                                            Modifier
                                                .fillMaxSize()
                                                .background(
                                                    smoothScrimBrush(
                                                        from = Color.Transparent,
                                                        to = Color.Black.copy(alpha = 0.6f),
                                                        startFraction = 0.88f,
                                                        endFraction = 0.98f,
                                                    ),
                                                ),
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.fillMaxSize()) {
                            Spacer(modifier = Modifier.height(topAppBarHeightDp.dp))
                            Spacer(
                                modifier =
                                    Modifier
                                        .animateContentSize()
                                        .height(middleLayoutPaddingDp.dp)
                                        .fillMaxWidth(),
                            )

                            var showSeekBackwardBadge by remember { mutableStateOf(false) }
                            var showSeekForwardBadge by remember { mutableStateOf(false) }

                            LaunchedEffect(showSeekBackwardBadge) {
                                if (showSeekBackwardBadge) {
                                    delay(650)
                                    showSeekBackwardBadge = false
                                }
                            }

                            LaunchedEffect(showSeekForwardBadge) {
                                if (showSeekForwardBadge) {
                                    delay(650)
                                    showSeekForwardBadge = false
                                }
                            }

                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp)
                                        .alpha(if (pageHasCanvas) 0f else 1f)
                                        .aspectRatio(1f),
                            ) {
                                if (isCurrentArtworkPage) {
                                    var artworkUrl by remember(state.screenData.thumbnailURL) {
                                        mutableStateOf(state.screenData.thumbnailURL)
                                    }
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier =
                                            Modifier
                                                .align(Alignment.Center)
                                                .background(Color.Transparent)
                                                .shadow(
                                                    elevation = 20.dp,
                                                    shape = RoundedCornerShape(16.dp),
                                                    spotColor = state.spotShadowColor.copy(alpha = 0.75f),
                                                    ambientColor = Color.Black.copy(alpha = 0.35f),
                                                ),
                                    ) {
                                        AsyncImage(
                                            model = remember(artworkUrl) {
                                                ImageRequest
                                                    .Builder(platformContext)
                                                    .data(artworkUrl)
                                                    .size(640, 640)
                                                    .memoryCachePolicy(CachePolicy.ENABLED)
                                                    .diskCacheKey(artworkUrl + "BIGGER")
                                                    .crossfade(250)
                                                    .build()
                                            },
                                            contentDescription = "",
                                            onSuccess = {
                                                actions.onArtworkBitmap(
                                                    it.result.image.toImageBitmap(),
                                                )
                                            },
                                            onError = {
                                                val fallback = artworkUrl?.replace("maxresdefault", "hqdefault")
                                                if (fallback != null && fallback != artworkUrl) artworkUrl = fallback
                                            },
                                            contentScale = ContentScale.Crop,
                                            placeholder = rememberHolderPainter(),
                                            error = rememberHolderPainter(),
                                            modifier =
                                                Modifier
                                                    .align(Alignment.Center)
                                                    .fillMaxWidth()
                                                    .aspectRatio(
                                                        if (!showVideoPlayer) 1f else 16f / 9,
                                                    ).clip(
                                                        RoundedCornerShape(16.dp),
                                                    ).alpha(
                                                        if (!showVideoPlayer) 1f else 0f,
                                                    ),
                                        )

                                        Row(
                                            modifier =
                                                Modifier
                                                    .matchParentSize()
                                                    .clip(RoundedCornerShape(16.dp)),
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier =
                                                    Modifier
                                                        .fillMaxHeight()
                                                        .weight(1f)
                                                        .pointerInput(Unit) {
                                                            detectTapGestures(
                                                                onDoubleTap = {
                                                                    actions.onUIEvent(UIEvent.Backward)
                                                                    showSeekBackwardBadge = true
                                                                },
                                                                onPress = {
                                                                    var isLongPressHandled = false
                                                                    val holdJob = speedScope.launch {
                                                                        delay(320)
                                                                        isLongPressHandled = true
                                                                        normalSpeed = dataStoreManager.playbackSpeed.first()
                                                                        dataStoreManager.setPlaybackSpeed(2.0f)
                                                                        is2xActive = true
                                                                    }
                                                                    try {
                                                                        tryAwaitRelease()
                                                                    } finally {
                                                                        holdJob.cancel()
                                                                        if (isLongPressHandled) {
                                                                            dataStoreManager.setPlaybackSpeed(normalSpeed)
                                                                            is2xActive = false
                                                                        }
                                                                    }
                                                                },
                                                            )
                                                        },
                                            ) {
                                                androidx.compose.animation.AnimatedVisibility(
                                                    visible = showSeekBackwardBadge,
                                                    enter = fadeIn(tween(150)),
                                                    exit = fadeOut(tween(250)),
                                                ) {
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier =
                                                            Modifier
                                                                .size(72.dp)
                                                                .background(
                                                                    Color.Black.copy(alpha = 0.65f),
                                                                    CircleShape,
                                                                ),
                                                    ) {
                                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                            Icon(
                                                                imageVector = SimpIcons.Replay5,
                                                                contentDescription = "Rewind",
                                                                tint = Color.White,
                                                                modifier = Modifier.size(28.dp),
                                                            )
                                                            Text(
                                                                text = "10s",
                                                                style = typo().labelSmall,
                                                                color = Color.White,
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier =
                                                    Modifier
                                                        .fillMaxHeight()
                                                        .weight(1f)
                                                        .pointerInput(Unit) {
                                                            detectTapGestures(
                                                                onDoubleTap = {
                                                                    actions.onUIEvent(UIEvent.Forward)
                                                                    showSeekForwardBadge = true
                                                                },
                                                                onPress = {
                                                                    var isLongPressHandled = false
                                                                    val holdJob = speedScope.launch {
                                                                        delay(320)
                                                                        isLongPressHandled = true
                                                                        normalSpeed = dataStoreManager.playbackSpeed.first()
                                                                        dataStoreManager.setPlaybackSpeed(2.0f)
                                                                        is2xActive = true
                                                                    }
                                                                    try {
                                                                        tryAwaitRelease()
                                                                    } finally {
                                                                        holdJob.cancel()
                                                                        if (isLongPressHandled) {
                                                                            dataStoreManager.setPlaybackSpeed(normalSpeed)
                                                                            is2xActive = false
                                                                        }
                                                                    }
                                                                },
                                                            )
                                                        },
                                            ) {
                                                androidx.compose.animation.AnimatedVisibility(
                                                    visible = showSeekForwardBadge,
                                                    enter = fadeIn(tween(150)),
                                                    exit = fadeOut(tween(250)),
                                                ) {
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier =
                                                            Modifier
                                                                .size(72.dp)
                                                                .background(
                                                                    Color.Black.copy(alpha = 0.65f),
                                                                    CircleShape,
                                                                ),
                                                    ) {
                                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                            Icon(
                                                                imageVector = SimpIcons.Forward5,
                                                                contentDescription = "Forward",
                                                                tint = Color.White,
                                                                modifier = Modifier.size(28.dp),
                                                            )
                                                            Text(
                                                                text = "10s",
                                                                style = typo().labelSmall,
                                                                color = Color.White,
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        androidx.compose.animation.AnimatedVisibility(
                                            visible = is2xActive,
                                            enter = fadeIn(tween(160)) + slideInVertically(initialOffsetY = { -it / 2 }),
                                            exit = fadeOut(tween(200)) + slideOutVertically(targetOffsetY = { -it / 2 }),
                                            modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp),
                                        ) {
                                            Box(
                                                modifier =
                                                    Modifier
                                                        .clip(PillGlassShape)
                                                        .background(Color.Black.copy(alpha = 0.72f))
                                                        .border(
                                                            width = 1.dp,
                                                            color = Color.White.copy(alpha = 0.28f),
                                                            shape = PillGlassShape,
                                                        )
                                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                            ) {
                                                Text(
                                                    text = "▶▶ 2X Speed",
                                                    style = typo().labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                                    color = Color.White,
                                                    letterSpacing = 0.8.sp,
                                                )
                                            }
                                        }
                                    }

                                    androidx.compose.animation.AnimatedVisibility(
                                        visible = showVideoPlayer,
                                        modifier = Modifier.align(Alignment.Center),
                                    ) {
                                        var internalShowSubtitle by rememberSaveable {
                                            mutableStateOf(true)
                                        }
                                        Box(
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(16f / 9)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(Color.Black),
                                        ) {
                                            Box(Modifier.fillMaxSize()) {
                                                MediaPlayerViewWithSubtitle(
                                                    playerName = MAIN_PLAYER,
                                                    modifier = Modifier.align(Alignment.Center),
                                                    shouldShowSubtitle = internalShowSubtitle,
                                                    shouldPip = false,
                                                    shouldScaleDownSubtitle = true,
                                                    timelineState = state.timelineState,
                                                    lyricsData = state.screenData.lyricsData?.lyrics,
                                                    translatedLyricsData = state.screenData.lyricsData?.translatedLyrics?.first,
                                                    isInPipMode = state.isInPipMode,
                                                    mainTextStyle = typo().bodyLarge,
                                                    translatedTextStyle = typo().bodyMedium,
                                                )
                                            }
                                            Box(
                                                modifier =
                                                    Modifier
                                                        .fillMaxSize()
                                                        .clickable(
                                                            onClick = { showHideFullscreenOverlay = !showHideFullscreenOverlay },
                                                            indication = null,
                                                            interactionSource = remember { MutableInteractionSource() },
                                                        ),
                                            ) {
                                                Crossfade(targetState = showHideFullscreenOverlay) {
                                                    if (it) {
                                                        Box(
                                                            modifier =
                                                                Modifier
                                                                    .fillMaxSize()
                                                                    .background(
                                                                        smoothScrimBrush(
                                                                            from = blackMoreOverlay,
                                                                            to = overlay.copy(alpha = 0f),
                                                                            startFraction = 0.03f,
                                                                            endFraction = 0.8f,
                                                                        ),
                                                                    ),
                                                        ) {
                                                            IconButton(
                                                                onClick = {
                                                                    actions.onEnterFullscreenVideo()
                                                                },
                                                                Modifier.align(Alignment.TopEnd),
                                                            ) {
                                                                Icon(
                                                                    imageVector = SimpIcons.Fullscreen,
                                                                    contentDescription = "",
                                                                    tint = Color.White,
                                                                )
                                                            }
                                                            Row(
                                                                Modifier
                                                                    .align(Alignment.Center)
                                                                    .fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceEvenly,
                                                            ) {
                                                                FilledTonalIconButton(
                                                                    colors =
                                                                        IconButtonDefaults.iconButtonColors().copy(
                                                                            containerColor = Color.Transparent,
                                                                        ),
                                                                    modifier =
                                                                        Modifier
                                                                            .size(48.dp)
                                                                            .aspectRatio(1f)
                                                                            .clip(CircleShape),
                                                                    onClick = {
                                                                        actions.onUIEvent(UIEvent.Backward)
                                                                    },
                                                                ) {
                                                                    Icon(
                                                                        imageVector = SimpIcons.Replay5,
                                                                        tint = Color.White,
                                                                        contentDescription = "",
                                                                        modifier =
                                                                            Modifier
                                                                                .size(36.dp)
                                                                                .alpha(0.8f),
                                                                    )
                                                                }
                                                                FilledTonalIconButton(
                                                                    colors =
                                                                        IconButtonDefaults.iconButtonColors().copy(
                                                                            containerColor = Color.Transparent,
                                                                        ),
                                                                    modifier =
                                                                        Modifier
                                                                            .size(48.dp)
                                                                            .aspectRatio(1f)
                                                                            .clip(CircleShape),
                                                                    onClick = {
                                                                        actions.onUIEvent(UIEvent.Forward)
                                                                    },
                                                                ) {
                                                                    Icon(
                                                                        imageVector = SimpIcons.Forward5,
                                                                        tint = Color.White,
                                                                        contentDescription = "",
                                                                        modifier =
                                                                            Modifier
                                                                                .size(36.dp)
                                                                                .alpha(0.8f),
                                                                    )
                                                                }
                                                            }
                                                            if (state.screenData.lyricsData != null) {
                                                                IconButton(
                                                                    onClick = {
                                                                        internalShowSubtitle = !internalShowSubtitle
                                                                    },
                                                                    Modifier.align(Alignment.BottomEnd),
                                                                ) {
                                                                    Icon(
                                                                        imageVector =
                                                                            if (internalShowSubtitle) {
                                                                                SimpIcons.SubtitlesOff
                                                                            } else {
                                                                                SimpIcons.Subtitles
                                                                            },
                                                                        contentDescription = "",
                                                                        tint = Color.White,
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else if (pageTrack != null) {
                                    val staticThumb = remember(pageTrack) {
                                        pageTrack.thumbnails
                                            ?.maxByOrNull { (it.width ?: 0) * (it.height ?: 0) }
                                            ?.url
                                    }
                                    val palettePageScope = rememberCoroutineScope()
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier =
                                            Modifier
                                                .align(Alignment.Center)
                                                .background(Color.Transparent)
                                                .shadow(
                                                    elevation = 16.dp,
                                                    shape = RoundedCornerShape(16.dp),
                                                    spotColor = Color.Black.copy(alpha = 0.5f),
                                                    ambientColor = Color.Transparent,
                                                ),
                                    ) {
                                        AsyncImage(
                                            model = remember(staticThumb) {
                                                ImageRequest
                                                    .Builder(platformContext)
                                                    .data(staticThumb)
                                                    .size(560, 560)
                                                    .memoryCachePolicy(CachePolicy.ENABLED)
                                                    .diskCacheKey(staticThumb)
                                                    .crossfade(250)
                                                    .build()
                                            },
                                            contentDescription = pageTrack.title,
                                            contentScale = ContentScale.Crop,
                                            placeholder = rememberHolderPainter(),
                                            error = rememberHolderPainter(),
                                            onSuccess = { imgState ->
                                                palettePageScope.launch {
                                                    pagePaletteState.generate(
                                                        imgState.result.image.toImageBitmap(),
                                                    )
                                                }
                                            },
                                            modifier =
                                                Modifier
                                                    .align(Alignment.Center)
                                                    .fillMaxWidth()
                                                    .aspectRatio(1f)
                                                    .clip(RoundedCornerShape(16.dp)),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                CenterAlignedTopAppBar(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .onGloballyPositioned {
                                val h = with(localDensity) { it.size.height.toDp().value.toInt() }
                                if (topAppBarHeightDp != h) topAppBarHeightDp = h
                            }.padding(
                                top = with(localDensity) { WindowInsets.statusBars.getTop(localDensity).toDp() },
                            ),
                    colors =
                        TopAppBarDefaults.topAppBarColors().copy(
                            containerColor = Color.Transparent,
                        ),
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = stringResource(Res.string.now_playing_upper),
                                style = typo().labelSmall.copy(fontSize = 11.sp, letterSpacing = 1.2.sp),
                                color = Color.White.copy(alpha = 0.7f),
                            )
                            Text(
                                text = state.screenData.playlistName,
                                style = typo().titleSmall.copy(fontSize = 14.sp),
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .wrapContentHeight(align = Alignment.CenterVertically)
                                        .basicMarquee(
                                            iterations = Int.MAX_VALUE,
                                            animationMode = MarqueeAnimationMode.Immediately,
                                        ),
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            actions.onDismiss()
                        }) {
                            Icon(
                                imageVector = state.dismissIcon,
                                contentDescription = "",
                                tint = Color.White,
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            actions.onShowMoreSheet()
                        }) {
                            Icon(
                                imageVector = SimpIcons.MoreVert,
                                contentDescription = "",
                                tint = Color.White,
                            )
                        }
                    },
                )

                Column {
                    Spacer(modifier = Modifier.height(topAppBarHeightDp.dp))
                    Box {
                        Column(Modifier.fillMaxWidth()) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier =
                                    Modifier
                                        .animateContentSize()
                                        .height(middleLayoutPaddingDp.dp)
                                        .fillMaxWidth(),
                            ) {
                                if (isPodcastTrack) {
                                    SongVideoSwitchPill(
                                        isVideoSelected = state.shouldShowVideo,
                                        backdrop = playerBackdrop,
                                        hazeState = hazeState,
                                        isLiquidGlassEnabled = isLiquidGlassEnabled,
                                        onSelectMode = { actions.onToggleVideoMode(it) },
                                    )
                                }
                            }

                            Spacer(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp)
                                        .onGloballyPositioned { coords ->
                                            val h = with(localDensity) { coords.size.height.toDp().value.toInt() }
                                            if (middleLayoutHeightDp != h) middleLayoutHeightDp = h
                                        }.aspectRatio(1f),
                            )

                            // --- LYRICS CAPSULE WITH LIQUID GLASS ---
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier =
                                    Modifier
                                        .animateContentSize()
                                        .height(middleLayoutPaddingDp.dp)
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp),
                            ) {
                                val originalLyrics = state.screenData.lyricsData?.lyrics
                                val translatedLyrics = state.screenData.lyricsData?.translatedLyrics?.first

                                val currentLyricLineText = remember(
                                    originalLyrics,
                                    translatedLyrics,
                                    state.screenData.canvasData,
                                    state.currentLyricLineIndex,
                                ) {
                                    val hasSyncedLyrics =
                                        originalLyrics != null &&
                                            originalLyrics.syncType != null &&
                                            originalLyrics.syncType != "UNSYNCED" &&
                                            originalLyrics.lines != null

                                    if (!hasSyncedLyrics ||
                                        state.screenData.canvasData != null ||
                                        state.currentLyricLineIndex < 0
                                    ) {
                                        ""
                                    } else {
                                        val translatedLine =
                                            translatedLyrics
                                                ?.lines
                                                ?.getOrNull(state.currentLyricLineIndex)
                                                ?.words
                                                ?.stripRichSyncTimestamps()

                                        val originalLine =
                                            originalLyrics
                                                ?.lines
                                                ?.getOrNull(state.currentLyricLineIndex)
                                                ?.words
                                                ?.stripRichSyncTimestamps()

                                        if (!translatedLine.isNullOrBlank()) {
                                            translatedLine
                                        } else {
                                            originalLine.orEmpty()
                                        }
                                    }
                                }

                                Crossfade(
                                    targetState = currentLyricLineText,
                                    animationSpec = tween(durationMillis = 250),
                                    label = "inlineLyricLine",
                                ) { lineText ->
                                    if (lineText.isNotBlank()) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .playerLiquidGlass(
                                                        backdrop = playerBackdrop,
                                                        shape = PillGlassShape,
                                                        hazeState = hazeState,
                                                        isLiquidGlassEnabled = isLiquidGlassEnabled,
                                                    )
                                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                        ) {
                                            Text(
                                                text = lineText,
                                                style = typo().labelSmall.copy(fontSize = 12.sp),
                                                color = Color.White.copy(alpha = 0.95f),
                                                maxLines = 1,
                                                modifier =
                                                    Modifier
                                                        .basicMarquee(
                                                            iterations = Int.MAX_VALUE,
                                                            animationMode = MarqueeAnimationMode.Immediately,
                                                        ),
                                            )
                                        }
                                    }
                                }
                            }

                            Box {
                                Column(
                                    Modifier
                                        .graphicsLayer { alpha = state.controlLayoutAlpha }
                                        .onGloballyPositioned {
                                            val h = with(localDensity) { it.size.height.toDp().value.toInt() }
                                            if (infoLayoutHeightDp != h) infoLayoutHeightDp = h
                                        },
                                ) {
                                    NowPlayingTrackInfoRow(
                                        state = state,
                                        actions = actions,
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Box(
                                        modifier =
                                            Modifier
                                                .padding(horizontal = 16.dp)
                                                .fillMaxWidth()
                                                .playerLiquidGlass(
                                                    backdrop = playerBackdrop,
                                                    shape = DefaultGlassShape,
                                                    hazeState = hazeState,
                                                    isLiquidGlassEnabled = isLiquidGlassEnabled,
                                                )
                                                .padding(top = 10.dp, bottom = 12.dp),
                                    ) {
                                        Column {
                                            Box(
                                                Modifier
                                                    .padding(horizontal = 16.dp)
                                                    .isElementVisible {
                                                        actions.onToolbarVisibilityChange(!it && state.isExpanded && state.mainScrollState.value > 0)
                                                    },
                                            ) {
                                                Box(
                                                    modifier =
                                                        Modifier
                                                            .fillMaxWidth()
                                                            .height(24.dp),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Crossfade(state.timelineState.loading) {
                                                        if (it) {
                                                            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                                                LinearProgressIndicator(
                                                                    modifier =
                                                                        Modifier
                                                                            .fillMaxWidth()
                                                                            .height(4.dp)
                                                                            .clip(RoundedCornerShape(8.dp)),
                                                                    color = Color.White.copy(alpha = 0.5f),
                                                                    trackColor = Color.White.copy(alpha = 0.12f),
                                                                    strokeCap = StrokeCap.Round,
                                                                )
                                                            }
                                                        } else {
                                                            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                                                LinearProgressIndicator(
                                                                    progress = { state.timelineState.bufferedPercent.toFloat() / 100 },
                                                                    modifier =
                                                                        Modifier
                                                                            .fillMaxWidth()
                                                                            .height(4.dp)
                                                                            .clip(RoundedCornerShape(8.dp)),
                                                                    color = Color.White.copy(alpha = 0.45f),
                                                                    trackColor = Color.White.copy(alpha = 0.12f),
                                                                    strokeCap = StrokeCap.Round,
                                                                    drawStopIndicator = {},
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                                CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                                    Slider(
                                                        value = state.sliderValue / 100f,
                                                        onValueChangeFinished = { actions.onSliderChangeFinished() },
                                                        onValueChange = { actions.onSliderChange(it * 100f) },
                                                        modifier =
                                                            Modifier
                                                                .fillMaxWidth()
                                                                .padding(top = 3.dp)
                                                                .align(Alignment.TopCenter),
                                                        track = { sliderState ->
                                                            SliderDefaults.Track(
                                                                modifier = Modifier.height(4.dp),
                                                                enabled = true,
                                                                sliderState = sliderState,
                                                                colors =
                                                                    SliderDefaults.colors().copy(
                                                                        thumbColor = state.sliderTrackColor,
                                                                        activeTrackColor = state.sliderTrackColor,
                                                                        inactiveTrackColor = Color.Transparent,
                                                                    ),
                                                                thumbTrackGapSize = 0.dp,
                                                                drawTick = { _, _ -> },
                                                                drawStopIndicator = null,
                                                            )
                                                        },
                                                        thumb = {
                                                            SliderDefaults.Thumb(
                                                                modifier =
                                                                    Modifier
                                                                        .height(18.dp)
                                                                        .width(8.dp)
                                                                        .padding(vertical = 4.dp),
                                                                thumbSize = DpSize(8.dp, 8.dp),
                                                                interactionSource = remember { MutableInteractionSource() },
                                                                colors =
                                                                    SliderDefaults.colors().copy(
                                                                        thumbColor = state.sliderTrackColor,
                                                                        activeTrackColor = state.sliderTrackColor,
                                                                        inactiveTrackColor = Color.Transparent,
                                                                    ),
                                                                enabled = true,
                                                            )
                                                        },
                                                    )
                                                }
                                            }

                                            Row(
                                                Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp),
                                            ) {
                                                Text(
                                                    text = formatDuration((state.timelineState.total * (state.sliderValue / 100f)).roundToLong()),
                                                    style = typo().bodySmall.copy(fontSize = 11.sp),
                                                    color = Color.White.copy(alpha = 0.7f),
                                                    modifier = Modifier.weight(1f),
                                                    textAlign = TextAlign.Left,
                                                )
                                                AnimatedVisibility(
                                                    enter = fadeIn(),
                                                    exit = fadeOut(),
                                                    visible = state.timelineState.isCrossfading,
                                                ) {
                                                    val sweepTransition = rememberInfiniteTransition(label = "nowPlayingCrossfadeSweep")
                                                    val crossfadeSweep by sweepTransition.animateFloat(
                                                        initialValue = 0f,
                                                        targetValue = 1f,
                                                        animationSpec =
                                                            infiniteRepeatable(
                                                                animation = tween(3200, easing = LinearEasing),
                                                                repeatMode = RepeatMode.Restart,
                                                            ),
                                                        label = "nowPlayingSweepHead",
                                                    )
                                                    val shimmerSpan = 140f
                                                    val shimmerHead = crossfadeSweep * (shimmerSpan * 3f) - shimmerSpan
                                                    val labelColor = typo().bodyMedium.color
                                                    Text(
                                                        text = stringResource(Res.string.crossfading),
                                                        style =
                                                            typo().bodyMedium.copy(
                                                                brush =
                                                                    Brush.horizontalGradient(
                                                                        0f to labelColor.copy(alpha = 0.45f),
                                                                        0.5f to Color.White,
                                                                        1f to labelColor.copy(alpha = 0.45f),
                                                                        startX = shimmerHead,
                                                                        endX = shimmerHead + shimmerSpan,
                                                                        tileMode = TileMode.Clamp,
                                                                    ),
                                                            ),
                                                        modifier = Modifier.weight(1f),
                                                        textAlign = TextAlign.Center,
                                                    )
                                                }
                                                Text(
                                                    text = formatDuration(state.timelineState.total),
                                                    style = typo().bodySmall.copy(fontSize = 11.sp),
                                                    color = Color.White.copy(alpha = 0.7f),
                                                    modifier = Modifier.weight(1f),
                                                    textAlign = TextAlign.Right,
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(2.dp))

                                            PlayerControlLayout(
                                                state.controllerState,
                                            ) {
                                                actions.onUIEvent(it)
                                            }

                                            Spacer(modifier = Modifier.height(8.dp))

                                            Row(
                                                modifier =
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 16.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Row(
                                                    modifier = Modifier.weight(1f, fill = false),
                                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    IconButton(
                                                        modifier =
                                                            Modifier
                                                                .size(26.dp)
                                                                .aspectRatio(1f)
                                                                .clip(CircleShape),
                                                        onClick = { actions.onShowInfo() },
                                                    ) {
                                                        Icon(
                                                            imageVector = SimpIcons.Info,
                                                            tint = Color.White.copy(alpha = 0.85f),
                                                            contentDescription = "",
                                                        )
                                                    }
                                                    PlatformCastButton(
                                                        modifier = Modifier.size(26.dp),
                                                        tint = if (state.castState.isRemote) Color.Cyan else Color.White.copy(alpha = 0.85f),
                                                    )
                                                    AnimatedVisibility(visible = state.castState.isRemote) {
                                                        Text(
                                                            text =
                                                                stringResource(
                                                                    Res.string.playing_on_device,
                                                                    state.castState.deviceName ?: "Cast",
                                                                ),
                                                            style = typo().bodySmall,
                                                            color = Color.Cyan,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    }
                                                }

                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    IconButton(
                                                        modifier =
                                                            Modifier
                                                                .size(26.dp)
                                                                .aspectRatio(1f)
                                                                .clip(CircleShape),
                                                        onClick = { actions.onShowAddToPlaylist() },
                                                    ) {
                                                        Icon(
                                                            imageVector = SimpIcons.PlaylistAdd,
                                                            tint = Color.White.copy(alpha = 0.85f),
                                                            contentDescription = "Add to Playlist",
                                                        )
                                                    }

                                                    IconButton(
                                                        modifier =
                                                            Modifier
                                                                .size(26.dp)
                                                                .aspectRatio(1f)
                                                                .clip(CircleShape),
                                                        onClick = { actions.onShowQueue() },
                                                    ) {
                                                        Icon(
                                                            imageVector = SimpIcons.QueueMusic,
                                                            tint = Color.White.copy(alpha = 0.85f),
                                                            contentDescription = "",
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(
                                        modifier = Modifier.height(
                                            with(localDensity) {
                                                WindowInsets.navigationBars.getBottom(localDensity).toDp() + 8.dp
                                            },
                                        ),
                                    )
                                }

                                this@Column.AnimatedVisibility(
                                    visible = !state.showControlLayout,
                                    enter = fadeIn(),
                                    exit = fadeOut(),
                                ) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .height(infoLayoutHeightDp.dp)
                                                .fillMaxWidth()
                                                .clickable(
                                                    onClick = {
                                                        if (state.mainScrollState.value == 0) {
                                                            actions.onToggleControls()
                                                        }
                                                    },
                                                    indication = null,
                                                    interactionSource = remember { MutableInteractionSource() },
                                                ),
                                        contentAlignment = Alignment.BottomStart,
                                    ) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        smoothScrimBrush(
                                                            from = Color.Transparent,
                                                            to = Color.Black.copy(alpha = 0.70f),
                                                        ),
                                                    ),
                                        )

                                        Column(
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .animateContentSize(),
                                        ) {
                                            this@Column.AnimatedVisibility(
                                                visible = state.currentLyricLineIndex > -1,
                                                enter = fadeIn() + expandVertically(),
                                                exit = fadeOut() + shrinkVertically(),
                                            ) {
                                                val lineText =
                                                    state.screenData.lyricsData
                                                        ?.lyrics
                                                        ?.lines
                                                        ?.getOrNull(state.currentLyricLineIndex)
                                                        ?.words
                                                        ?.stripRichSyncTimestamps()
                                                if (!lineText.isNullOrBlank()) {
                                                    Column(modifier = Modifier.fillMaxWidth()) {
                                                        Text(
                                                            modifier =
                                                                Modifier
                                                                    .fillMaxWidth()
                                                                    .padding(horizontal = 20.dp)
                                                                    .padding(bottom = 4.dp)
                                                                    .basicMarquee(
                                                                        iterations = Int.MAX_VALUE,
                                                                        animationMode = MarqueeAnimationMode.Immediately,
                                                                    ),
                                                            text = lineText,
                                                            style = typo().bodyMedium,
                                                            color = Color.White,
                                                            maxLines = 1,
                                                        )
                                                        val translatedLineText =
                                                            state.screenData.lyricsData
                                                                ?.translatedLyrics
                                                                ?.first
                                                                ?.lines
                                                                ?.getOrNull(state.currentLyricLineIndex)
                                                                ?.words
                                                                ?.stripRichSyncTimestamps()
                                                        if (!translatedLineText.isNullOrBlank()) {
                                                            Text(
                                                                modifier =
                                                                    Modifier
                                                                        .fillMaxWidth()
                                                                        .padding(horizontal = 20.dp)
                                                                        .padding(bottom = 8.dp)
                                                                        .basicMarquee(
                                                                            iterations = Int.MAX_VALUE,
                                                                            animationMode = MarqueeAnimationMode.Immediately,
                                                                        ),
                                                                text = translatedLineText,
                                                                style = typo().bodyMedium,
                                                                color = Color.Yellow,
                                                                maxLines = 1,
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            NowPlayingTrackInfoRow(
                                                state = state,
                                                actions = actions,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Column(Modifier.padding(horizontal = 20.dp)) {
                        AnimatedVisibility(
                            visible = state.screenData.lyricsData != null,
                            modifier = Modifier.padding(top = 16.dp),
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .playerLiquidGlass(
                                            backdrop = playerBackdrop,
                                            shape = CardGlassShape,
                                            hazeState = hazeState,
                                            isLiquidGlassEnabled = isLiquidGlassEnabled,
                                        ),
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = stringResource(Res.string.lyrics),
                                            style = typo().labelMedium,
                                            color = Color.White,
                                        )
                                        if (state.screenData.lyricsData?.translatedLyrics?.second == LyricsProvider.AI) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            AIBadge()
                                        }
                                        Spacer(modifier = Modifier.weight(1f))
                                        if (state.screenData.lyricsData.canVote()) {
                                            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                                IconButton(
                                                    onClick = { actions.onShowVoteDialog() },
                                                ) {
                                                    Icon(
                                                        imageVector = SimpIcons.ThumbsUpDown,
                                                        contentDescription = stringResource(Res.string.rate_lyrics),
                                                        tint = Color.White,
                                                        modifier = Modifier.size(16.dp),
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }
                                        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                            IconButton(
                                                onClick = { showShareLyricsSheet = true },
                                            ) {
                                                Icon(
                                                    imageVector = SimpIcons.Share,
                                                    contentDescription = stringResource(Res.string.share_lyrics),
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                            TextButton(
                                                onClick = { actions.onShowFullscreenLyrics() },
                                                contentPadding = PaddingValues(0.dp),
                                                modifier =
                                                    Modifier
                                                        .height(20.dp)
                                                        .wrapContentWidth(),
                                            ) {
                                                Text(text = stringResource(Res.string.show), color = Color.White)
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Box(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .height(300.dp),
                                    ) {
                                        state.screenData.lyricsData?.let {
                                            LyricsView(
                                                lyricsData = it,
                                                timeLine = state.timelineFlow,
                                                onLineClick = { f ->
                                                    actions.onUIEvent(UIEvent.UpdateProgress(f))
                                                },
                                            )
                                        }
                                    }

                                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                                        Text(
                                            text =
                                                when (state.screenData.lyricsData?.lyrics?.syncType) {
                                                    "LINE_SYNCED" -> stringResource(Res.string.line_synced)
                                                    "RICH_SYNCED" -> stringResource(Res.string.rich_synced)
                                                    else -> stringResource(Res.string.unsynced)
                                                },
                                            style = typo().bodySmall,
                                            textAlign = TextAlign.End,
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 10.dp),
                                        )
                                        Text(
                                            text =
                                                when (state.screenData.lyricsData?.lyricsProvider) {
                                                    LyricsProvider.SIMPMUSIC -> stringResource(Res.string.lyrics_provider_simpmusic)
                                                    LyricsProvider.LRCLIB -> stringResource(Res.string.lyrics_provider_lrc)
                                                    LyricsProvider.YOUTUBE -> stringResource(Res.string.lyrics_provider_youtube)
                                                    LyricsProvider.SPOTIFY -> stringResource(Res.string.spotify_lyrics_provider)
                                                    LyricsProvider.OFFLINE -> stringResource(Res.string.offline_mode)
                                                    LyricsProvider.BETTER_LYRICS -> stringResource(Res.string.lyrics_provider_betterlyrics)
                                                    else -> ""
                                                },
                                            style = typo().bodySmall,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        AnimatedVisibility(visible = state.screenData.songInfoData != null) {
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .playerLiquidGlass(
                                            backdrop = playerBackdrop,
                                            shape = CardGlassShape,
                                            hazeState = hazeState,
                                            isLiquidGlassEnabled = isLiquidGlassEnabled,
                                        )
                                        .clickable { actions.onNavigateToArtist() },
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .height(250.dp),
                                    ) {
                                        val thumb = state.screenData.songInfoData?.authorThumbnail
                                        AsyncImage(
                                            model = remember(thumb) {
                                                ImageRequest
                                                    .Builder(platformContext)
                                                    .data(thumb)
                                                    .size(560, 560)
                                                    .diskCachePolicy(CachePolicy.ENABLED)
                                                    .diskCacheKey(thumb)
                                                    .crossfade(350)
                                                    .build()
                                            },
                                            placeholder = rememberHolderPainter(isVideo = true),
                                            error = rememberHolderPainter(isVideo = true),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Box(
                                            modifier =
                                                Modifier
                                                    .matchParentSize()
                                                    .background(
                                                        smoothScrimBrush(
                                                            from = Color.Black.copy(alpha = 0.6f),
                                                            to = Color.Black.copy(alpha = 0f),
                                                            endFraction = 0.4f,
                                                        ),
                                                    ),
                                        )
                                        Text(
                                            text = stringResource(Res.string.artists),
                                            style = typo().labelMedium,
                                            color = Color.White,
                                            modifier =
                                                Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(15.dp),
                                        )
                                    }
                                    Column(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 15.dp, vertical = 12.dp),
                                    ) {
                                        Text(
                                            text = state.screenData.songInfoData?.author ?: "",
                                            style = typo().titleMedium,
                                            color = Color.White,
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = state.screenData.songInfoData?.subscribers ?: "",
                                            style = typo().bodySmall,
                                            color = Color.White.copy(alpha = 0.7f),
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        AnimatedVisibility(visible = state.screenData.songInfoData != null) {
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .playerLiquidGlass(
                                            backdrop = playerBackdrop,
                                            shape = CardGlassShape,
                                            hazeState = hazeState,
                                            isLiquidGlassEnabled = isLiquidGlassEnabled,
                                        ),
                            ) {
                                Column(
                                    Modifier
                                        .padding(18.dp)
                                        .fillMaxWidth(),
                                ) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(Res.string.published_at, state.screenData.songInfoData?.uploadDate ?: ""),
                                        style = typo().labelSmall,
                                        color = Color.White.copy(alpha = 0.85f),
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text =
                                            stringResource(
                                                Res.string.view_count,
                                                "%,d".format(state.screenData.songInfoData?.viewCount),
                                            ),
                                        style = typo().labelMedium,
                                        color = Color.White,
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text =
                                            stringResource(
                                                Res.string.like_and_dislike,
                                                state.screenData.songInfoData?.like ?: 0,
                                                state.screenData.songInfoData?.dislike ?: 0,
                                            ),
                                        style = typo().bodyMedium,
                                        color = Color.White,
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = stringResource(Res.string.description),
                                        style = typo().labelSmall,
                                        color = Color.White.copy(alpha = 0.85f),
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    DescriptionView(
                                        text = state.screenData.songInfoData?.description ?: "",
                                        onTimeClicked = { raw ->
                                            val timestamp = parseTimestampToMilliseconds(raw)
                                            if (timestamp != 0.0 && timestamp < state.timelineState.total) {
                                                actions.onUIEvent(
                                                    UIEvent.UpdateProgress(
                                                        ((timestamp * 100) / state.timelineState.total).toFloat(),
                                                    ),
                                                )
                                            }
                                        },
                                        onURLClicked = { url ->
                                            uriHandler.openUri(url)
                                        },
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Spacer(
                            modifier =
                                Modifier.height(
                                    with(localDensity) { WindowInsets.systemBars.getBottom(localDensity).toDp() },
                                ),
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = state.shouldShowToolbar && state.isExpanded,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically(),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .playerLiquidGlass(
                            backdrop = playerBackdrop,
                            shape = ToolbarGlassShape,
                            hazeState = hazeState,
                            isLiquidGlassEnabled = isLiquidGlassEnabled,
                        ),
            ) {
                Box(
                    modifier =
                        Modifier.padding(
                            top = with(localDensity) { WindowInsets.statusBars.getTop(localDensity).toDp() },
                        ),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier =
                            Modifier
                                .padding(
                                    vertical = 8.dp,
                                    horizontal = 15.dp,
                                ).fillMaxWidth(),
                    ) {
                        Spacer(modifier = Modifier.size(8.dp))
                        Box(modifier = Modifier.weight(1F)) {
                            Column(Modifier.wrapContentHeight()) {
                                Text(
                                    text = state.screenData.nowPlayingTitle,
                                    style = typo().bodyMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .wrapContentHeight(align = Alignment.CenterVertically)
                                            .basicMarquee(
                                                iterations = Int.MAX_VALUE,
                                                animationMode = MarqueeAnimationMode.Immediately,
                                            ),
                                )
                                LazyRow(verticalAlignment = Alignment.CenterVertically) {
                                    item {
                                        AnimatedVisibility(visible = state.screenData.isExplicit) {
                                            ExplicitBadge(
                                                modifier =
                                                    Modifier
                                                        .size(20.dp)
                                                        .padding(end = 4.dp)
                                                        .weight(1f),
                                            )
                                        }
                                    }
                                    item(key = state.screenData.artistName) {
                                        Text(
                                            text = state.screenData.artistName,
                                            style = typo().bodySmall,
                                            color = Color.White.copy(alpha = 0.8f),
                                            maxLines = 1,
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .wrapContentHeight(align = Alignment.CenterVertically)
                                                    .basicMarquee(
                                                        iterations = Int.MAX_VALUE,
                                                        animationMode = MarqueeAnimationMode.Immediately,
                                                    )
                                                    .clickable { actions.onNavigateToArtist() },
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(15.dp))
                        HeartCheckBox(
                            checked = if (state.isUserLoggedIn) state.likeStatus else state.controllerState.isLiked,
                            size = 30,
                        ) {
                            if (state.isUserLoggedIn) {
                                actions.onAddToYouTubeLiked()
                            } else {
                                actions.onUIEvent(UIEvent.ToggleLike)
                            }
                        }
                        Spacer(modifier = Modifier.width(15.dp))
                        Crossfade(targetState = state.timelineState.loading, label = "") {
                            if (it) {
                                Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = Color.LightGray,
                                        strokeWidth = 3.dp,
                                    )
                                }
                            } else {
                                PlayPauseButton(isPlaying = state.controllerState.isPlaying, modifier = Modifier.size(48.dp)) {
                                    actions.onUIEvent(UIEvent.PlayPause)
                                }
                            }
                        }
                    }
                    Box(
                        modifier =
                            Modifier
                                .wrapContentSize(Alignment.Center)
                                .align(Alignment.BottomCenter),
                    ) {
                        LinearProgressIndicator(
                            progress = { state.timelineState.current.toFloat() / state.timelineState.total },
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(1.5.dp)
                                    .background(
                                        color = Color.Transparent,
                                        shape = RoundedCornerShape(4.dp),
                                    ),
                            color = Color.White,
                            trackColor = Color.Gray.copy(alpha = 0.4f),
                            strokeCap = StrokeCap.Round,
                            drawStopIndicator = {},
                        )
                    }
                }
            }
        }
    }

    state.screenData.lyricsData?.let { lyricsData ->
        if (showShareLyricsSheet) {
            ShareLyricsSheet(
                lines = lyricsData.toShareLyricsLines(),
                songTitle = state.screenData.nowPlayingTitle,
                artistName = state.screenData.artistName,
                artwork = state.screenData.bitmap,
                seedColor = state.startColor.value,
                initialLineIndex = state.currentLyricLineIndex,
                onDismiss = { showShareLyricsSheet = false },
            )
        }
    }
}

@Composable
private fun SongVideoSwitchPill(
    isVideoSelected: Boolean,
    backdrop: PlatformBackdrop?,
    hazeState: HazeState?,
    isLiquidGlassEnabled: Boolean,
    onSelectMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .playerLiquidGlass(
                    backdrop = backdrop,
                    shape = PillGlassShape,
                    hazeState = hazeState,
                    isLiquidGlassEnabled = isLiquidGlassEnabled,
                )
                .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val modes = remember { listOf("Song" to false, "Video" to true) }
        modes.forEach { (label, isVideoMode) ->
            val selected = isVideoSelected == isVideoMode
            Box(
                modifier =
                    Modifier
                        .clip(PillGlassShape)
                        .background(
                            if (selected) Color.White else Color.Transparent,
                        )
                        .clickable {
                            if (!selected) {
                                onSelectMode(isVideoMode)
                            }
                        }
                        .padding(horizontal = 18.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style =
                        typo().labelSmall.copy(
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                    color = if (selected) Color.Black else Color.White.copy(alpha = 0.85f),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NowPlayingTrackInfoRow(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
) {
    val platformContext = LocalPlatformContext.current
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedVisibility(state.screenData.canvasData != null) {
            val thumbUrl = state.screenData.thumbnailURL
            AsyncImage(
                model = remember(thumbUrl) {
                    ImageRequest
                        .Builder(platformContext)
                        .data(thumbUrl)
                        .size(160, 160)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .diskCacheKey(thumbUrl + "MINI")
                        .crossfade(true)
                        .build()
                },
                placeholder = rememberHolderPainter(),
                error = rememberHolderPainter(),
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier =
                    Modifier
                        .heightIn(0.dp, 55.dp)
                        .width(55.dp)
                        .padding(end = 12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .align(Alignment.CenterVertically),
            )
        }

        Column(Modifier.weight(1f)) {
            Text(
                text = state.screenData.nowPlayingTitle,
                style = typo().titleMedium.copy(fontSize = 18.sp),
                maxLines = 1,
                color = Color.White,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(align = Alignment.CenterVertically)
                        .basicMarquee(
                            iterations = Int.MAX_VALUE,
                            animationMode = MarqueeAnimationMode.Immediately,
                        ),
            )
            Spacer(modifier = Modifier.height(3.dp))
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                item(state.screenData.isExplicit) {
                    AnimatedVisibility(visible = state.screenData.isExplicit) {
                        ExplicitBadge(
                            modifier =
                                Modifier
                                    .size(20.dp)
                                    .padding(end = 4.dp)
                                    .weight(1f),
                        )
                    }
                }
                item(state.screenData.artistName) {
                    Text(
                        text = state.screenData.artistName,
                        style = typo().bodyMedium.copy(fontSize = 14.sp),
                        color = Color.White.copy(alpha = 0.75f),
                        maxLines = 1,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .wrapContentHeight(align = Alignment.CenterVertically)
                                .basicMarquee(
                                    iterations = Int.MAX_VALUE,
                                    animationMode = MarqueeAnimationMode.Immediately,
                                )
                                .clickable { actions.onNavigateToArtist() },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.size(16.dp))

        HeartCheckBox(
            checked = if (state.isUserLoggedIn) state.likeStatus else state.controllerState.isLiked,
            size = 32,
        ) {
            if (state.isUserLoggedIn) {
                actions.onAddToYouTubeLiked()
            } else {
                actions.onUIEvent(UIEvent.ToggleLike)
            }
        }
    }
}