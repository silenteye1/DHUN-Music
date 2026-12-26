package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.maxrave.simpmusic.ui.component.CenterLoadingBox
import com.maxrave.simpmusic.ui.component.EndOfPage
import com.maxrave.simpmusic.ui.component.MoodAndGenresContentItem
import com.maxrave.simpmusic.ui.component.NormalAppBar
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.MoodViewModel
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import java.io.File

private val MoodCardShape = RoundedCornerShape(22.dp)
private val MoodHeaderCapsuleShape = RoundedCornerShape(26.dp)

@Composable
fun MoodScreen(
    navController: NavController,
    viewModel: MoodViewModel = koinViewModel(),
    dataStoreManager: DataStoreManager = koinInject(),
    params: String?,
) {
    val moodData by viewModel.moodsMomentObject.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val customBackgroundUri by dataStoreManager.customBackgroundUri.collectAsStateWithLifecycle(initialValue = null)

    val backdrop = rememberBackdrop(Color.Transparent)
    var topAppBarHeightPx by rememberSaveable { mutableIntStateOf(0) }
    val localDensity = LocalDensity.current

    LaunchedEffect(key1 = params) {
        if (params != null) {
            viewModel.getMood(params)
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

        // ==================== 2. SCROLLABLE GLASS CONTENT ====================
        AnimatedVisibility(visible = !loading) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
            ) {
                item(key = "mood_top_spacer") {
                    Spacer(
                        modifier =
                            Modifier
                                .statusBarsPadding()
                                .height(
                                    if (topAppBarHeightPx > 0) {
                                        with(localDensity) { topAppBarHeightPx.toDp() + 14.dp }
                                    } else {
                                        84.dp
                                    },
                                ),
                    )
                }
                items(moodData?.items ?: emptyList()) { item ->
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .homeCleanLiquidGlass(
                                    backdrop = backdrop,
                                    shape = MoodCardShape,
                                ).padding(vertical = 10.dp),
                    ) {
                        MoodAndGenresContentItem(
                            data = item,
                            navController = navController,
                        )
                    }
                }
                item {
                    EndOfPage()
                }
            }
        }

        AnimatedVisibility(visible = loading) {
            CenterLoadingBox(
                modifier = Modifier.fillMaxSize(),
            )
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
                            shape = MoodHeaderCapsuleShape,
                        ),
            ) {
                NormalAppBar(
                    title = {
                        Text(
                            text = moodData?.header ?: "",
                            style = typo().labelMedium,
                            color = Color.White,
                        )
                    },
                    leftIcon = {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(
                                SimpIcons.ArrowBackIosNew,
                                contentDescription = "Back",
                                tint = Color.White,
                            )
                        }
                    },
                )
            }
        }
    }
}
