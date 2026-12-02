package com.maxrave.simpmusic.ui.component

import androidx.compose.animation.Animatable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.domain.data.model.lyrics.RomanizationLanguage
import com.maxrave.domain.data.model.metadata.Line
import com.maxrave.domain.data.model.streams.TimeLine
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.repository.LyricsRomanizerRepository
import com.maxrave.simpmusic.expect.ui.isLyricsBlurSupported
import com.maxrave.simpmusic.extension.KeepScreenOn
import com.maxrave.simpmusic.extension.ParsedRichSyncLine
import com.maxrave.simpmusic.extension.animateScrollAndAnchorItemTop
import com.maxrave.simpmusic.extension.animateScrollAndCentralizeItem
import com.maxrave.simpmusic.extension.formatDuration
import com.maxrave.simpmusic.extension.hsvToColor
import com.maxrave.simpmusic.extension.parseRichSyncWords
import com.maxrave.simpmusic.extension.parseTimestampToMilliseconds
import com.maxrave.simpmusic.ui.component.lyrics.ShareLyricsSheet
import com.maxrave.simpmusic.ui.component.lyrics.toShareLyricsLines
import com.maxrave.simpmusic.ui.icon.Info
import com.maxrave.simpmusic.ui.icon.MoreVert
import com.maxrave.simpmusic.ui.icon.QueueMusic
import com.maxrave.simpmusic.ui.icon.Share
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.navigation.destination.list.ArtistDestination
import com.maxrave.simpmusic.ui.screen.player.content.stripRichSyncTimestamps
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.NowPlayingScreenData
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.maxrave.simpmusic.viewModel.UIEvent
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.crossfading
import simpmusic.composeapp.generated.resources.share_lyrics
import simpmusic.composeapp.generated.resources.unavailable

private const val TAG = "LyricsView"

private const val EMP_AMOUNT_REF_MS = 2000f
private const val EMP_BLUR_REF_MS = 3000f
private const val EMP_MIN_DURATION_MS = 1000f
private const val EMP_AMOUNT_GAIN = 0.6f
private const val EMP_BLUR_GAIN = 0.5f
private const val EMP_AMOUNT_CAP = 1.2f
private const val EMP_BLUR_CAP = 0.8f
private const val EMP_LAST_WORD_AMOUNT = 1.6f
private const val EMP_LAST_WORD_BLUR = 1.5f
private const val EMP_SCALE_EM = 0.045f
private const val EMP_RISE_EM = 0.02f
private const val EMP_GLOW_RADIUS_EM = 0.35f
private val FULLSCREEN_LYRICS_GUTTER = 50.dp
private const val FOOTER_ALPHA = 0.45f
private const val SUNG_BASE_GLOW_EM = 0.28f

private val EmpBezIn = CubicBezierEasing(0.2f, 0.4f, 0.58f, 1f)
private val EmpBezOut = CubicBezierEasing(0.3f, 0f, 0.58f, 1f)

private fun empEasing(x: Float): Float =
    if (x < 0.5f) {
        EmpBezIn.transform((x / 0.5f).coerceIn(0f, 1f))
    } else {
        1f - EmpBezOut.transform(((x - 0.5f) / 0.5f).coerceIn(0f, 1f))
    }

private val DimOriginalColor = Color.LightGray.copy(alpha = 0.35f)
private val DimTranslatedColor = Color(0xFF97971A).copy(alpha = 0.3f)
private val DimRomanizedCurrentColor = Color.White.copy(alpha = 0.7f)
private val DimRomanizedColor = Color.LightGray.copy(alpha = 0.3f)
private val DimRichPendingColor = Color.LightGray.copy(alpha = 0.55f)

private data class TimedLineIndex(
    val index: Int,
    val startTimeMs: Long,
)

private fun parseLineStartMs(line: Line, isRichSync: Boolean): Long? {
    val raw = line.startTimeMs.trim()
    val directMs = raw.toLongOrNull()
        ?: raw.toDoubleOrNull()?.let { d -> if (d < 1000.0 && raw.contains('.')) (d * 1000.0).toLong() else d.toLong() }
        ?: parseTimestampToMilliseconds(raw).toLong().takeIf { it > 0L || raw.startsWith("00:00") || raw.startsWith("0:00") }

    if (isRichSync) {
        val parsed = parseRichSyncWords(line.words, line.startTimeMs, line.endTimeMs)
        val firstWordStart = parsed?.words?.firstOrNull()?.startTimeMs
        if (firstWordStart != null && firstWordStart >= 0L) {
            return firstWordStart
        }
    }
    return directMs
}

private fun List<TimedLineIndex>.activeIndexAt(nowMs: Long): Int {
    if (isEmpty() || nowMs < 0L) return -1
    if (nowMs < first().startTimeMs) return -1
    var lo = 0
    var hi = size - 1
    var ans = -1
    while (lo <= hi) {
        val mid = (lo + hi) ushr 1
        if (this[mid].startTimeMs <= nowMs) {
            ans = mid
            lo = mid + 1
        } else {
            hi = mid - 1
        }
    }
    return if (ans >= 0) this[ans].index else -1
}

private fun buildSyncedTranslatedWordsByLineIndex(
    originalLines: List<Line>,
    translatedLines: List<Line>,
    isRichSync: Boolean,
    thresholdMs: Long = 1200L,
): Map<Int, String> {
    if (originalLines.isEmpty() || translatedLines.isEmpty()) return emptyMap()

    val sortedTranslated =
        translatedLines
            .mapNotNull { line ->
                val ts = parseLineStartMs(line, false) ?: return@mapNotNull null
                ts to line.words
            }.sortedBy { it.first }

    if (sortedTranslated.isEmpty()) return emptyMap()

    data class OriginalEntry(val index: Int, val ts: Long)

    val sortedOriginal =
        originalLines
            .mapIndexedNotNull { index, line ->
                val ts = parseLineStartMs(line, isRichSync) ?: return@mapIndexedNotNull null
                OriginalEntry(index, ts)
            }.sortedBy { it.ts }

    if (sortedOriginal.isEmpty()) return emptyMap()

    val result = HashMap<Int, String>(sortedOriginal.size)
    var j = 0
    for (orig in sortedOriginal) {
        while (j + 1 < sortedTranslated.size && sortedTranslated[j + 1].first <= orig.ts) {
            j++
        }
        val candA = sortedTranslated[j]
        val diffA = abs(candA.first - orig.ts)
        var bestWords = candA.second
        var bestDiff = diffA
        if (j + 1 < sortedTranslated.size) {
            val candB = sortedTranslated[j + 1]
            val diffB = abs(candB.first - orig.ts)
            if (diffB < bestDiff) {
                bestWords = candB.second
                bestDiff = diffB
            }
        }
        if (bestDiff < thresholdMs) {
            result[orig.index] = bestWords
        }
    }
    return result
}

@Composable
fun LyricsView(
    lyricsData: NowPlayingScreenData.LyricsData,
    timeLine: StateFlow<TimeLine>,
    onLineClick: (Float) -> Unit,
    modifier: Modifier = Modifier,
    showScrollShadows: Boolean = false,
    backgroundColor: Color = Color(0xFF242424),
    footerContent: (@Composable () -> Unit)? = null,
    dataStoreManager: DataStoreManager = koinInject(),
    romanizer: LyricsRomanizerRepository = koinInject(),
) {
    val listState = rememberLazyListState()
    val isDragging by listState.interactionSource.collectIsDraggedAsState()
    val current by timeLine.collectAsStateWithLifecycle()

    val lyricsStyle by dataStoreManager.lyricsStyle.collectAsStateWithLifecycle(DataStoreManager.LYRICS_STYLE_CLASSIC)
    val appleStyle = lyricsStyle == DataStoreManager.LYRICS_STYLE_APPLE_MUSIC && isLyricsBlurSupported()

    val romanizationStored by dataStoreManager.romanizationLanguages.collectAsStateWithLifecycle("")
    val romanizationLanguages =
        remember(romanizationStored) { RomanizationLanguage.parse(romanizationStored) }

    val exposedRowPx =
        with(LocalDensity.current) {
            AppleMusicLyricLineHeight.toPx() + AppleMusicLyricGap.toPx()
        }

    val isRichSync = lyricsData.lyrics.syncType == "RICH_SYNCED"

    val timedLineIndexes =
        remember(lyricsData.lyrics.lines, isRichSync) {
            val timed =
                lyricsData.lyrics.lines
                    .orEmpty()
                    .mapIndexedNotNull { index, line ->
                        val parsed = parseLineStartMs(line, isRichSync)
                        parsed?.let { TimedLineIndex(index, it) }
                    }
            if (timed.distinctBy { it.startTimeMs }.size <= 1) {
                emptyList()
            } else {
                timed.sortedBy { it.startTimeMs }
            }
        }

    val currentLineIndex by remember(timedLineIndexes, current.current) {
        derivedStateOf {
            val now = current.current
            if (now < 0L) -1 else timedLineIndexes.activeIndexAt(now)
        }
    }

    val allLinesCurrent = timedLineIndexes.isEmpty()

    val syncedTranslatedWordsByLineIndex =
        remember(
            lyricsData.lyrics.lines,
            lyricsData.translatedLyrics?.first?.lines,
            isRichSync,
        ) {
            buildSyncedTranslatedWordsByLineIndex(
                originalLines = lyricsData.lyrics.lines.orEmpty(),
                translatedLines = lyricsData.translatedLyrics?.first?.lines.orEmpty(),
                isRichSync = isRichSync,
                thresholdMs = 1200L,
            )
        }

    LaunchedEffect(currentLineIndex, lyricsData.lyrics.syncType, appleStyle, isDragging) {
        if (!isDragging && currentLineIndex > -1 &&
            (lyricsData.lyrics.syncType == "LINE_SYNCED" || lyricsData.lyrics.syncType == "RICH_SYNCED")
        ) {
            if (appleStyle) {
                listState.animateScrollAndAnchorItemTop(currentLineIndex, -exposedRowPx)
            } else {
                listState.animateScrollAndCentralizeItem(currentLineIndex)
            }
        }
    }

    BoxWithConstraints(modifier = modifier) {
        val tailPadding = if (appleStyle) maxHeight * 0.72f else 0.dp
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = tailPadding),
        ) {
            items(lyricsData.lyrics.lines?.size ?: 0) { index ->
                val line = lyricsData.lyrics.lines?.getOrNull(index)
                val translatedWords =
                    if (lyricsData.lyrics.syncType == "LINE_SYNCED" || lyricsData.lyrics.syncType == "RICH_SYNCED") {
                        syncedTranslatedWordsByLineIndex[index]
                    } else {
                        lyricsData.translatedLyrics
                            ?.first
                            ?.lines
                            ?.getOrNull(index)
                            ?.words
                    }

                line?.words?.let { words ->
                    val distanceFromCurrent = if (currentLineIndex < 0) 0 else index - currentLineIndex

                    val romanizedWords =
                        if (romanizationLanguages.isEmpty()) {
                            null
                        } else {
                            remember(words, romanizationLanguages) {
                                val source =
                                    if (lyricsData.lyrics.syncType == "RICH_SYNCED") words.stripRichSyncTimestamps() else words
                                romanizer.romanize(source, romanizationLanguages)
                            }
                        }

                    val triggerSeek: () -> Unit = {
                        val parsedMs = parseLineStartMs(line, isRichSync) ?: 0L
                        if (timeLine.value.total > 0L && parsedMs >= 0L) {
                            val progress = (parsedMs.toFloat() * 100f / timeLine.value.total.toFloat()).coerceIn(0f, 100f)
                            onLineClick(progress)
                        }
                    }

                    val isSeekable = lyricsData.lyrics.syncType == "LINE_SYNCED" || lyricsData.lyrics.syncType == "RICH_SYNCED"

                    val renderLine: @Composable () -> Unit = {
                        when {
                            lyricsData.lyrics.syncType == "RICH_SYNCED" -> {
                                val parsedLine =
                                    remember(words, line.startTimeMs, line.endTimeMs) {
                                        parseRichSyncWords(words, line.startTimeMs, line.endTimeMs)
                                    }

                                if (parsedLine != null) {
                                    RichSyncLyricsLineItem(
                                        parsedLine = parsedLine,
                                        translatedWords = translatedWords,
                                        romanizedWords = romanizedWords,
                                        currentTimeMs = current.current,
                                        isCurrent = index == currentLineIndex,
                                        customFontSize = if (appleStyle) AppleMusicLyricFontSize else null,
                                        glow = if (appleStyle && index == currentLineIndex) AppleMusicActiveLineGlow else null,
                                        pendingColorOverride = if (appleStyle) AppleMusicPendingWordColor else null,
                                        translatedColorOverride = if (appleStyle) AppleMusicTranslatedColor else null,
                                        translatedStyleOverride =
                                            if (appleStyle) {
                                                typo().bodyMedium.copy(
                                                    fontSize = AppleMusicSubLineFontSize,
                                                    lineHeight = AppleMusicSubLineHeight,
                                                )
                                            } else {
                                                null
                                            },
                                        customPadding = if (appleStyle) AppleMusicLyricGap else 12.dp,
                                        wrappedLineSpacing = if (appleStyle) AppleMusicWrappedLineSpacing else 0.dp,
                                        modifier =
                                            if (appleStyle) {
                                                Modifier
                                            } else {
                                                Modifier.clickable(enabled = isSeekable) {
                                                    triggerSeek()
                                                }
                                            },
                                    )
                                } else if (appleStyle) {
                                    AppleMusicLyricsLineItem(
                                        originalWords = words,
                                        translatedWords = translatedWords,
                                        isCurrent = index == currentLineIndex || allLinesCurrent,
                                        romanizedWords = romanizedWords,
                                    )
                                } else {
                                    LyricsLineItem(
                                        originalWords = words,
                                        translatedWords = translatedWords,
                                        isBold = index <= currentLineIndex,
                                        isCurrent = index == currentLineIndex,
                                        romanizedWords = romanizedWords,
                                        modifier =
                                            Modifier.clickable(enabled = isSeekable) {
                                                triggerSeek()
                                            },
                                    )
                                }
                            }

                            appleStyle -> {
                                AppleMusicLyricsLineItem(
                                    originalWords = words,
                                    translatedWords = translatedWords,
                                    romanizedWords = romanizedWords,
                                    isCurrent = index == currentLineIndex || allLinesCurrent,
                                )
                            }

                            else -> {
                                LyricsLineItem(
                                    originalWords = words,
                                    translatedWords = translatedWords,
                                    romanizedWords = romanizedWords,
                                    isBold = index <= currentLineIndex || lyricsData.lyrics.syncType != "LINE_SYNCED",
                                    isCurrent = index == currentLineIndex || lyricsData.lyrics.syncType != "LINE_SYNCED",
                                    modifier =
                                        Modifier.clickable(enabled = isSeekable) {
                                            triggerSeek()
                                        },
                                )
                            }
                        }
                    }

                    if (appleStyle) {
                        val lineInteraction = remember { MutableInteractionSource() }
                        val linePressed by lineInteraction.collectIsPressedAsState()
                        Column(
                            modifier =
                                Modifier
                                    .background(
                                        color = if (linePressed) AppleMusicLyricPressedBackground else Color.Transparent,
                                        shape = RoundedCornerShape(AppleMusicLyricCornerRadius),
                                    ).clickable(
                                        interactionSource = lineInteraction,
                                        indication = null,
                                        enabled = isSeekable,
                                    ) {
                                        triggerSeek()
                                    },
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .appleMusicLyricFocus(
                                            distanceFromCurrent,
                                            blurEnabled = !isDragging,
                                            hasActiveLine = currentLineIndex >= 0,
                                            allLinesCurrent = allLinesCurrent,
                                        ),
                            ) {
                                Box(modifier = Modifier.padding(horizontal = AppleMusicLyricPaddingX)) {
                                    renderLine()
                                }
                            }
                        }
                    } else {
                        renderLine()
                    }
                }
            }
            footerContent?.let { footer ->
                item {
                    if (appleStyle) {
                        Box(
                            modifier =
                                Modifier
                                    .padding(horizontal = AppleMusicLyricPaddingX)
                                    .alpha(FOOTER_ALPHA),
                        ) {
                            footer()
                        }
                    } else {
                        footer()
                    }
                }
            }
        }
    }
}

@Composable
fun LyricsLineItem(
    originalWords: String,
    translatedWords: String?,
    isBold: Boolean,
    isCurrent: Boolean = false,
    romanizedWords: String? = null,
    modifier: Modifier = Modifier,
) {
    Crossfade(targetState = isBold) {
        if (it) {
            Column(modifier = modifier) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = originalWords,
                    style = typo().headlineLarge,
                    color = if (isCurrent) Color.White else DimOriginalColor,
                )
                if (romanizedWords != null) {
                    Text(
                        text = romanizedWords,
                        style = typo().bodyMedium,
                        color = if (isCurrent) DimRomanizedCurrentColor else DimRomanizedColor,
                    )
                }
                if (translatedWords != null) {
                    Text(
                        text = translatedWords,
                        style = typo().bodyMedium,
                        color = if (isCurrent) Color.Yellow else DimTranslatedColor,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        } else {
            Column(modifier = modifier) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = originalWords,
                    style = typo().headlineMedium,
                    color = DimOriginalColor,
                )
                if (romanizedWords != null) {
                    Text(
                        text = romanizedWords,
                        style = typo().bodyMedium,
                        color = DimRomanizedColor,
                    )
                }
                if (translatedWords != null) {
                    Text(
                        text = translatedWords,
                        style = typo().bodyMedium,
                        color = DimTranslatedColor,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RichSyncLyricsLineItem(
    parsedLine: ParsedRichSyncLine,
    translatedWords: String?,
    romanizedWords: String? = null,
    currentTimeMs: Long,
    isCurrent: Boolean,
    customFontSize: TextUnit? = null,
    customPadding: Dp = 12.dp,
    glow: Shadow? = null,
    pendingColorOverride: Color? = null,
    translatedColorOverride: Color? = null,
    translatedStyleOverride: TextStyle? = null,
    wrappedLineSpacing: Dp = 0.dp,
    modifier: Modifier = Modifier,
) {
    val currentWordIndex by remember(currentTimeMs, parsedLine.words) {
        derivedStateOf {
            if (!isCurrent) return@derivedStateOf -1
            parsedLine.words.indexOfLast { it.startTimeMs <= currentTimeMs }
        }
    }

    Column(modifier = modifier) {
        Spacer(modifier = Modifier.height(customPadding))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalArrangement =
                if (wrappedLineSpacing > 0.dp) Arrangement.spacedBy(wrappedLineSpacing) else Arrangement.Center,
        ) {
            parsedLine.words.forEachIndexed { index, wordTiming ->
                val wordEndTimeMs =
                    if (index < parsedLine.words.size - 1) {
                        parsedLine.words[index + 1].startTimeMs
                    } else if (parsedLine.lineEndTimeMs == Long.MAX_VALUE || parsedLine.lineEndTimeMs <= wordTiming.startTimeMs) {
                        if (index > 0 && parsedLine.words[index - 1].startTimeMs < wordTiming.startTimeMs) {
                            val prevWordDuration = wordTiming.startTimeMs - parsedLine.words[index - 1].startTimeMs
                            wordTiming.startTimeMs + prevWordDuration
                        } else {
                            wordTiming.startTimeMs + 500L
                        }
                    } else {
                        parsedLine.lineEndTimeMs
                    }

                AnimatedWord(
                    word = wordTiming.text,
                    wordStartTimeMs = wordTiming.startTimeMs,
                    wordEndTimeMs = wordEndTimeMs,
                    currentTimeMs = currentTimeMs,
                    isActive = isCurrent && index == currentWordIndex,
                    isPast = isCurrent && index < currentWordIndex,
                    isCurrent = isCurrent,
                    customFontSize = customFontSize,
                    glow = glow,
                    isLastWord = index == parsedLine.words.lastIndex,
                    pendingColorOverride = pendingColorOverride,
                )
            }
        }

        if (romanizedWords != null) {
            Text(
                text = romanizedWords,
                style = translatedStyleOverride ?: typo().bodyMedium,
                color = if (isCurrent) DimRomanizedCurrentColor else DimRomanizedColor,
            )
        }

        if (translatedWords != null) {
            Text(
                text = translatedWords,
                style = translatedStyleOverride ?: typo().bodyMedium,
                color = translatedColorOverride ?: if (isCurrent) Color.Yellow else DimTranslatedColor,
            )
        }

        Spacer(modifier = Modifier.height(customPadding))
    }
}

@Composable
private fun AnimatedWord(
    word: String,
    wordStartTimeMs: Long,
    wordEndTimeMs: Long,
    currentTimeMs: Long,
    isActive: Boolean,
    isPast: Boolean,
    isCurrent: Boolean,
    customFontSize: TextUnit? = null,
    glow: Shadow? = null,
    isLastWord: Boolean = false,
    pendingColorOverride: Color? = null,
) {
    val style = typo().headlineLarge.copy(
        fontSize = customFontSize ?: typo().headlineLarge.fontSize,
        lineHeight = AppleMusicLyricLineHeight,
    )

    val restingColor = pendingColorOverride ?: DimRichPendingColor

    if (!isCurrent) {
        Text(text = word, style = style, color = restingColor)
        return
    }

    val wordDurationMs = (wordEndTimeMs - wordStartTimeMs).coerceAtLeast(60L)
    val wordProgress = when {
        isPast -> 1f
        isActive -> ((currentTimeMs - wordStartTimeMs).toFloat() / wordDurationMs.toFloat()).coerceIn(0f, 1f)
        else -> 0f
    }

    val emphasisDurationMs = max(EMP_MIN_DURATION_MS, wordDurationMs.toFloat())
    val amount = if (glow == null) {
        0f
    } else {
        val raw = emphasisDurationMs / EMP_AMOUNT_REF_MS
        val shaped = if (raw > 1f) sqrt(raw) else raw * raw * raw
        min(EMP_AMOUNT_CAP, shaped * EMP_AMOUNT_GAIN * (if (isLastWord) EMP_LAST_WORD_AMOUNT else 1f))
    }
    val blurAmount = if (glow == null) {
        0f
    } else {
        val raw = emphasisDurationMs / EMP_BLUR_REF_MS
        val shaped = if (raw > 1f) sqrt(raw) else raw * raw * raw
        min(EMP_BLUR_CAP, shaped * EMP_BLUR_GAIN * (if (isLastWord) EMP_LAST_WORD_BLUR else 1f))
    }

    val eased = if (amount <= 0f && blurAmount <= 0f) 0f else empEasing(wordProgress)
    val fontPx = with(LocalDensity.current) { style.fontSize.toPx() }

    val activeGlow = if (glow != null && isActive && eased > 0.05f) {
        Shadow(
            color = Color.White.copy(alpha = (eased * 0.95f).coerceIn(0f, 1f)),
            offset = Offset.Zero,
            blurRadius = EMP_GLOW_RADIUS_EM * fontPx * (1f + blurAmount * 0.5f),
        )
    } else null

    Box(
        modifier = Modifier
            .graphicsLayer {
                val scale = 1f + (if (isActive) eased * EMP_SCALE_EM * amount else 0f)
                scaleX = scale
                scaleY = scale
                translationY = if (isActive) -eased * EMP_RISE_EM * amount * fontPx else 0f
            },
    ) {
        Text(
            text = word,
            style = style,
            color = restingColor,
        )

        if (wordProgress > 0f) {
            Box(
                modifier = Modifier
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                    .drawWithContent {
                        drawContent()
                        val wipeX = size.width * wordProgress
                        val feather = 18.dp.toPx().coerceAtMost(size.width * 0.35f)
                        drawRect(
                            brush = Brush.horizontalGradient(
                                0.0f to Color.Black,
                                ((wipeX - feather) / size.width).coerceIn(0f, 1f) to Color.Black,
                                (wipeX / size.width).coerceIn(0f, 1f) to Color.Transparent,
                            ),
                            blendMode = BlendMode.DstIn,
                        )
                    },
            ) {
                Text(
                    text = word,
                    style = style.copy(
                        shadow = activeGlow ?: Shadow(
                            color = Color.White.copy(alpha = 0.5f),
                            offset = Offset.Zero,
                            blurRadius = SUNG_BASE_GLOW_EM * fontPx,
                        ),
                    ),
                    color = Color.White,
                )
            }
        }
    }
}

@ExperimentalMaterial3Api
@ExperimentalFoundationApi
@Composable
fun FullscreenLyricsSheet(
    sharedViewModel: SharedViewModel,
    navController: NavController,
    color: Color = Color(0xFF242424),
    onDismiss: () -> Unit,
) {
    val fullscreenLyricsStyle by sharedViewModel
        .getLyricsStyle()
        .collectAsStateWithLifecycle(DataStoreManager.LYRICS_STYLE_CLASSIC)
    val fullscreenAppleLyrics =
        fullscreenLyricsStyle == DataStoreManager.LYRICS_STYLE_APPLE_MUSIC && isLyricsBlurSupported()
    val screenDataState by sharedViewModel.nowPlayingScreenData.collectAsStateWithLifecycle()
    val timelineState by sharedViewModel.timeline.collectAsStateWithLifecycle()
    val controllerState by sharedViewModel.controllerState.collectAsStateWithLifecycle()
    val lyricsOffsetMs by sharedViewModel.lyricsSyncOffsetMs.collectAsStateWithLifecycle()

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val localDensity = LocalDensity.current
    val windowInsets = WindowInsets.systemBars

    var sliderValue by rememberSaveable { mutableFloatStateOf(0f) }
    var showControlButtons by rememberSaveable { mutableStateOf(true) }
    var showNowPlayingSheet by rememberSaveable { mutableStateOf(false) }

    val startColor = remember { Animatable(color) }
    val midColor1 = remember { Animatable(color.copy(alpha = 0.95f)) }
    val midColor2 = remember { Animatable(color.copy(alpha = 0.85f)) }
    val endColor = remember { Animatable(Color.Black) }

    val gradientTransition = rememberInfiniteTransition(label = "lyricsGradient")
    val animatedAngle by gradientTransition.animateFloat(
        initialValue = -45f,
        targetValue = 45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "lyricsGradientAngle",
    )
    val animatedOffsetX by gradientTransition.animateFloat(
        initialValue = -1500f,
        targetValue = 1500f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "lyricsGradientOffsetX",
    )
    val animatedOffsetY by gradientTransition.animateFloat(
        initialValue = -1000f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "lyricsGradientOffsetY",
    )

    LaunchedEffect(color) {
        launch {
            startColor.animateTo(
                targetValue = color,
                animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            )
        }
        launch {
            midColor1.animateTo(
                targetValue = color.copy(alpha = 0.95f),
                animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            )
        }
        launch {
            midColor2.animateTo(
                targetValue = color.copy(alpha = 0.85f),
                animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            )
        }
        launch {
            endColor.animateTo(
                targetValue = Color.Black,
                animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            )
        }
    }

    LaunchedEffect(key1 = showControlButtons) {
        if (showControlButtons) {
            delay(4000)
            showControlButtons = false
        }
    }

    LaunchedEffect(key1 = timelineState) {
        sliderValue = if (timelineState.total > 0L) {
            timelineState.current.toFloat() * 100 / timelineState.total.toFloat()
        } else {
            0f
        }
    }

    if (screenDataState.lyricsData != null) {
        KeepScreenOn()
    }

    var showQueueBottomSheet by rememberSaveable { mutableStateOf(false) }
    var showInfoBottomSheet by rememberSaveable { mutableStateOf(false) }
    var showShareLyricsSheet by rememberSaveable { mutableStateOf(false) }

    val isRichSync = screenDataState.lyricsData?.lyrics?.syncType == "RICH_SYNCED"
    val shareTimedLineIndexes = remember(screenDataState.lyricsData?.lyrics?.lines, isRichSync) {
        screenDataState.lyricsData
            ?.lyrics
            ?.lines
            .orEmpty()
            .mapIndexedNotNull { index, line ->
                val parsed = parseLineStartMs(line, isRichSync)
                parsed?.let { TimedLineIndex(index, it) }
            }.sortedBy { it.startTimeMs }
    }

    ModalBottomSheet(
        onDismissRequest = { onDismiss() },
        containerColor = Color.Black,
        contentColor = Color.Transparent,
        dragHandle = {},
        scrimColor = Color.Black.copy(alpha = .5f),
        sheetState = sheetState,
        modifier = Modifier
            .fillMaxHeight()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
            ) {
                showControlButtons = true
            },
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        shape = RectangleShape,
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "crossfadeRainbow")
        val rainbowHue by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "rainbowHue",
        )
        val rainbowColor = hsvToColor(rainbowHue, 1f, 1f)
        val sliderTrackColor by animateColorAsState(
            targetValue = if (timelineState.isCrossfading) rainbowColor else Color.White,
            animationSpec = tween(300),
            label = "sliderCrossfadeColor",
        )
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                startColor.value,
                                midColor1.value,
                                midColor2.value,
                                endColor.value.copy(alpha = 0.9f),
                                endColor.value,
                            ),
                            start = Offset(
                                x = animatedOffsetX + (cos(animatedAngle * PI.toFloat() / 180f) * 800f),
                                y = animatedOffsetY + (sin(animatedAngle * PI.toFloat() / 180f) * 800f),
                            ),
                            end = Offset(
                                x = animatedOffsetX + 2500f + (cos((animatedAngle + 180f) * PI.toFloat() / 180f) * 800f),
                                y = animatedOffsetY + 2500f + (sin((animatedAngle + 180f) * PI.toFloat() / 180f) * 800f),
                            ),
                        ),
                    ),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        bottom = with(localDensity) { windowInsets.getBottom(localDensity).toDp() },
                        top = with(localDensity) { windowInsets.getTop(localDensity).toDp() },
                    ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 36.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalPlatformContext.current)
                            .data(screenDataState.thumbnailURL)
                            .crossfade(300)
                            .diskCachePolicy(CachePolicy.ENABLED)
                            .diskCacheKey(screenDataState.thumbnailURL)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(45.dp)
                            .clip(RoundedCornerShape(8.dp)),
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = screenDataState.nowPlayingTitle,
                            style = typo().labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            modifier = Modifier
                                .basicMarquee(
                                    iterations = Int.MAX_VALUE,
                                    animationMode = MarqueeAnimationMode.Immediately,
                                ).focusable(),
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable {
                                coroutineScope.launch {
                                    val song = sharedViewModel.nowPlayingState.value?.songEntity
                                    (song?.artistId?.firstOrNull()?.takeIf { it.isNotEmpty() }
                                        ?: screenDataState.songInfoData?.authorId)?.let { channelId ->
                                        sheetState.hide()
                                        onDismiss()
                                        navController.navigate(ArtistDestination(channelId = channelId))
                                    }
                                }
                            },
                        ) {
                            if (screenDataState.isExplicit) {
                                ExplicitBadge(modifier = Modifier.size(16.dp).padding(end = 4.dp))
                            }
                            Text(
                                text = screenDataState.artistName,
                                style = typo().bodySmall,
                                color = Color.White.copy(alpha = 0.7f),
                                maxLines = 1,
                                modifier = Modifier
                                    .basicMarquee(
                                        iterations = Int.MAX_VALUE,
                                        animationMode = MarqueeAnimationMode.Immediately,
                                    ).focusable(),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    HeartCheckBox(
                        checked = controllerState.isLiked,
                        size = 28,
                    ) {
                        sharedViewModel.onUIEvent(UIEvent.ToggleLike)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    if (screenDataState.lyricsData != null) {
                        IconButton(onClick = { showShareLyricsSheet = true }) {
                            Icon(
                                imageVector = SimpIcons.Share,
                                contentDescription = stringResource(Res.string.share_lyrics),
                                tint = Color.White,
                            )
                        }
                    }

                    IconButton(onClick = { showNowPlayingSheet = true }) {
                        Icon(imageVector = SimpIcons.MoreVert, contentDescription = "", tint = Color.White)
                    }
                }

                // Per-Song Sync Fine-Tune Pill (-0.5s / Reset / +0.5s)
                if (screenDataState.lyricsData != null &&
                    (screenDataState.lyricsData?.lyrics?.syncType == "LINE_SYNCED" ||
                        screenDataState.lyricsData?.lyrics?.syncType == "RICH_SYNCED")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 36.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.14f))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "-0.5s",
                                style = typo().labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        showControlButtons = true
                                        sharedViewModel.adjustLyricsSyncOffset(-500L)
                                    }
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                            )
                            val offsetSecText = String.format(Locale.US, "%+.1fs", lyricsOffsetMs / 1000.0)
                            Text(
                                text = if (lyricsOffsetMs == 0L) "Sync 0.0s" else "Sync $offsetSecText",
                                style = typo().labelSmall.copy(fontSize = 11.sp),
                                color = if (lyricsOffsetMs == 0L) Color.White.copy(alpha = 0.75f) else Color.Yellow,
                                modifier = Modifier
                                    .clickable {
                                        showControlButtons = true
                                        sharedViewModel.resetLyricsSyncOffset()
                                    }
                                    .padding(horizontal = 2.dp, vertical = 2.dp),
                            )
                            Text(
                                text = "+0.5s",
                                style = typo().labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        showControlButtons = true
                                        sharedViewModel.adjustLyricsSyncOffset(500L)
                                    }
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(
                            horizontal = if (fullscreenAppleLyrics) {
                                FULLSCREEN_LYRICS_GUTTER - AppleMusicLyricPaddingX
                            } else {
                                FULLSCREEN_LYRICS_GUTTER
                            },
                        ),
                ) {
                    Crossfade(
                        targetState = screenDataState.lyricsData != null,
                        modifier = Modifier.fillMaxSize(),
                    ) { hasLyrics ->
                        if (hasLyrics) {
                            screenDataState.lyricsData?.let { lyrics ->
                                LyricsView(
                                    lyricsData = lyrics,
                                    timeLine = sharedViewModel.timeline,
                                    onLineClick = { f ->
                                        sharedViewModel.onUIEvent(UIEvent.UpdateProgress(f))
                                    },
                                    modifier = Modifier.fillMaxSize(),
                                    showScrollShadows = true,
                                    backgroundColor = startColor.value,
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(Res.string.unavailable),
                                    style = typo().bodyMedium,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }

                Column {
                    Box(modifier = Modifier.padding(top = 15.dp).padding(horizontal = 40.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Crossfade(timelineState.loading) { isLoading ->
                                if (isLoading) {
                                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                        LinearProgressIndicator(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(4.dp)
                                                .padding(horizontal = 3.dp)
                                                .clip(RoundedCornerShape(8.dp)),
                                            color = Color.Gray,
                                            trackColor = Color.DarkGray,
                                            strokeCap = StrokeCap.Round,
                                        )
                                    }
                                } else {
                                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                        LinearProgressIndicator(
                                            progress = { timelineState.bufferedPercent.toFloat() / 100 },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(4.dp)
                                                .padding(horizontal = 3.dp)
                                                .clip(RoundedCornerShape(8.dp)),
                                            color = Color.Gray,
                                            trackColor = Color.DarkGray,
                                            strokeCap = StrokeCap.Round,
                                            drawStopIndicator = {},
                                        )
                                    }
                                }
                            }
                        }
                        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                            Slider(
                                value = sliderValue / 100f,
                                onValueChange = {
                                    sharedViewModel.onUIEvent(UIEvent.UpdateProgress(it * 100f))
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 3.dp)
                                    .align(Alignment.TopCenter),
                                track = { sliderState ->
                                    SliderDefaults.Track(
                                        modifier = Modifier.height(5.dp),
                                        enabled = true,
                                        sliderState = sliderState,
                                        colors = SliderDefaults.colors().copy(
                                            thumbColor = sliderTrackColor,
                                            activeTrackColor = sliderTrackColor,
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
                                            thumbColor = Color.White,
                                            activeTrackColor = Color.White,
                                            inactiveTrackColor = Color.Transparent,
                                        ),
                                        enabled = true,
                                    )
                                },
                            )
                        }
                    }
                    LazyColumn {
                        item {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 40.dp),
                            ) {
                                Text(
                                    text = formatDuration(timelineState.current),
                                    style = typo().bodyMedium,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Left,
                                )
                                AnimatedVisibility(
                                    enter = fadeIn(),
                                    exit = fadeOut(),
                                    visible = timelineState.isCrossfading,
                                ) {
                                    Text(
                                        text = stringResource(Res.string.crossfading),
                                        style = typo().bodyMedium,
                                        modifier = Modifier.weight(1f),
                                        textAlign = TextAlign.Center,
                                    )
                                }
                                Text(
                                    text = formatDuration(timelineState.total),
                                    style = typo().bodyMedium,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Right,
                                )
                            }

                            Spacer(modifier = Modifier.fillMaxWidth().height(5.dp))
                        }

                        item {
                            AnimatedVisibility(
                                visible = showControlButtons,
                                enter = expandVertically(tween(300)),
                                exit = shrinkVertically(tween(300)),
                            ) {
                                PlayerControlLayout(controllerState) {
                                    sharedViewModel.onUIEvent(it)
                                }
                            }
                            AnimatedVisibility(
                                visible = showControlButtons,
                                enter = expandVertically(tween(300)),
                                exit = shrinkVertically(tween(300)),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .height(32.dp)
                                        .fillMaxWidth()
                                        .padding(horizontal = 40.dp),
                                ) {
                                    IconButton(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .aspectRatio(1f)
                                            .align(Alignment.CenterStart)
                                            .clip(CircleShape),
                                        onClick = {
                                            showInfoBottomSheet = true
                                            showControlButtons = true
                                        },
                                    ) {
                                        Icon(imageVector = SimpIcons.Info, tint = Color.White, contentDescription = "")
                                    }
                                    Row(Modifier.align(Alignment.CenterEnd)) {
                                        Spacer(modifier = Modifier.size(8.dp))
                                        IconButton(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .aspectRatio(1f)
                                                .clip(CircleShape),
                                            onClick = {
                                                showQueueBottomSheet = true
                                                showControlButtons = true
                                            },
                                        ) {
                                            Icon(
                                                imageVector = SimpIcons.QueueMusic,
                                                tint = Color.White,
                                                contentDescription = "",
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(20.dp))
                            }
                        }
                    }
                }

                if (!showControlButtons) {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
    if (showQueueBottomSheet) {
        QueueBottomSheet(onDismiss = { showQueueBottomSheet = false })
    }
    if (showInfoBottomSheet) {
        InfoPlayerBottomSheet(onDismiss = { showInfoBottomSheet = false })
    }
    if (showNowPlayingSheet) {
        NowPlayingBottomSheet(
            onDismiss = { showNowPlayingSheet = false },
            navController = navController,
            onNavigateToOtherScreen = { onDismiss() },
            song = null,
            setSleepTimerEnable = true,
            changeMainLyricsProviderEnable = true,
        )
    }

    screenDataState.lyricsData?.let { lyricsData ->
        if (showShareLyricsSheet) {
            ShareLyricsSheet(
                lines = lyricsData.toShareLyricsLines(),
                songTitle = screenDataState.nowPlayingTitle,
                artistName = screenDataState.artistName,
                artwork = screenDataState.bitmap,
                seedColor = color,
                initialLineIndex = shareTimedLineIndexes.activeIndexAt(timelineState.current),
                onDismiss = { showShareLyricsSheet = false },
            )
        }
    }
}