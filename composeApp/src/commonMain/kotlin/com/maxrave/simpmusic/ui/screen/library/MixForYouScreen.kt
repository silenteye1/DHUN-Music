package com.maxrave.simpmusic.ui.screen.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.simpmusic.expect.ui.layerBackdrop
import com.maxrave.simpmusic.expect.ui.rememberBackdrop
import com.maxrave.simpmusic.ui.component.GridLibraryPlaylist
import com.maxrave.simpmusic.ui.screen.home.DynamicAmbientBackground
import com.maxrave.simpmusic.ui.screen.home.homeCleanLiquidGlass
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.LibraryViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.mix_for_you
import simpmusic.composeapp.generated.resources.no_mixes_found
import java.io.File

private val MixHeaderCapsuleShape = RoundedCornerShape(26.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MixForYouScreen(
    innerPadding: PaddingValues,
    viewModel: LibraryViewModel = koinViewModel(),
    dataStoreManager: DataStoreManager = koinInject(),
    navController: NavController,
    onScrolling: (onTop: Boolean) -> Unit = {},
) {
    val density = LocalDensity.current
    val mixForYou by viewModel.youTubeMixForYou.collectAsStateWithLifecycle()
    val customBackgroundUri by dataStoreManager.customBackgroundUri.collectAsStateWithLifecycle(initialValue = null)
    val gridState = rememberLazyGridState()
    val backdrop = rememberBackdrop(Color.Transparent)
    var topAppBarHeightPx by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        if (mixForYou.data.isNullOrEmpty()) {
            viewModel.getYouTubeMixedForYou()
        }
    }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color(0xFF030508)),
    ) {
        // ==================== 1. LIVE BACKDROP SOURCE CANVAS ====================
        key(customBackgroundUri) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .layerBackdrop(backdrop),
            ) {
                val context = LocalPlatformContext.current
                val wallpaperFile =
                    remember(customBackgroundUri) {
                        customBackgroundUri?.takeIf { it.isNotEmpty() }?.let { path ->
                            val f = File(path)
                            if (f.exists()) f else null
                        }
                    }

                if (wallpaperFile != null) {
                    val lastModified = remember(wallpaperFile) { wallpaperFile.lastModified() }
                    AsyncImage(
                        model =
                            remember(customBackgroundUri, lastModified) {
                                ImageRequest
                                    .Builder(context)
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

        // ==================== 2. SCROLLABLE LIQUID GLASS GRID CARDS ====================
        val topPadding =
            if (topAppBarHeightPx > 0) {
                with(density) { topAppBarHeightPx.toDp() + 14.dp }
            } else {
                innerPadding.calculateTopPadding() + 84.dp
            }

        GridLibraryPlaylist(
            navController = navController,
            contentPadding =
                PaddingValues(
                    top = topPadding,
                    start = 6.dp,
                    end = 6.dp,
                    bottom = innerPadding.calculateBottomPadding() + 100.dp,
                ),
            data = mixForYou,
            emptyText = Res.string.no_mixes_found,
            state = gridState,
            backdrop = backdrop,
            onScrolling = onScrolling,
        ) {
            viewModel.getYouTubeMixedForYou()
        }

        // ==================== 3. FLOATING TOP LIQUID GLASS BAR ====================
        Box(
            modifier =
                Modifier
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
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .homeCleanLiquidGlass(
                            backdrop = backdrop,
                            shape = MixHeaderCapsuleShape,
                        ),
            ) {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Text(
                            text = stringResource(Res.string.mix_for_you),
                            style = typo().titleMedium,
                            color = Color.White,
                        )
                    },
                    colors =
                        TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                        ),
                )
            }
        }
    }
}
