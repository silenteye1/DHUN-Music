package com.maxrave.simpmusic.viewModel

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.viewModelScope
import com.maxrave.common.Config.ALBUM_CLICK
import com.maxrave.common.Config.DOWNLOAD_CACHE
import com.maxrave.common.Config.PLAYLIST_CLICK
import com.maxrave.common.Config.RECOVER_TRACK_QUEUE
import com.maxrave.common.Config.SHARE
import com.maxrave.common.Config.SONG_CLICK
import com.maxrave.common.Config.VIDEO_CLICK
import com.maxrave.common.SELECTED_LANGUAGE
import com.maxrave.common.STATUS_DONE
import com.maxrave.domain.data.entities.AlbumEntity
import com.maxrave.domain.data.entities.DownloadState
import com.maxrave.domain.data.entities.LocalPlaylistEntity
import com.maxrave.domain.data.entities.LyricsEntity
import com.maxrave.domain.data.entities.NewFormatEntity
import com.maxrave.domain.data.entities.PlaylistEntity
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.data.entities.SongInfoEntity
import com.maxrave.domain.data.entities.TranslatedLyricsEntity
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.canvas.CanvasResult
import com.maxrave.domain.data.model.download.DownloadProgress
import com.maxrave.domain.data.model.intent.GenericIntent
import com.maxrave.domain.data.model.lyrics.RomanizationLanguage
import com.maxrave.domain.data.model.metadata.Lyrics
import com.maxrave.domain.data.model.streams.TimeLine
import com.maxrave.domain.data.model.update.UpdateData
import com.maxrave.domain.data.player.GenericCastState
import com.maxrave.domain.extension.decodeHtmlEntities
import com.maxrave.domain.extension.toGenericMediaItem
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.manager.DataStoreManager.Values.TRUE
import com.maxrave.domain.mediaservice.handler.ControlState
import com.maxrave.domain.mediaservice.handler.DownloadHandler
import com.maxrave.domain.mediaservice.handler.NowPlayingTrackState
import com.maxrave.domain.mediaservice.handler.PlayerEvent
import com.maxrave.domain.mediaservice.handler.PlaylistType
import com.maxrave.domain.mediaservice.handler.QueueData
import com.maxrave.domain.mediaservice.handler.RepeatState
import com.maxrave.domain.mediaservice.handler.SimpleMediaState
import com.maxrave.domain.mediaservice.handler.SleepTimerState
import com.maxrave.domain.repository.AlbumRepository
import com.maxrave.domain.repository.CacheRepository
import com.maxrave.domain.repository.LocalPlaylistRepository
import com.maxrave.domain.repository.LyricsCanvasRepository
import com.maxrave.domain.repository.PlaylistRepository
import com.maxrave.domain.repository.SearchRepository
import com.maxrave.domain.repository.SongRepository
import com.maxrave.domain.repository.StreamRepository
import com.maxrave.domain.repository.UpdateRepository
import com.maxrave.domain.utils.Resource
import com.maxrave.domain.utils.toLyrics
import com.maxrave.domain.utils.toSongEntity
import com.maxrave.domain.utils.toTrack
import com.maxrave.logger.LogLevel
import com.maxrave.logger.Logger
import com.maxrave.simpmusic.expect.getDownloadFolderPath
import com.maxrave.simpmusic.expect.ui.toByteArray
import com.maxrave.simpmusic.utils.SpotifyHelper
import com.maxrave.simpmusic.utils.VersionManager
import com.maxrave.simpmusic.viewModel.base.BaseViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.cancellable
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.getString
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.simpmusic.lastfm.completeLogin
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.added_to_queue
import simpmusic.composeapp.generated.resources.added_to_youtube_liked
import simpmusic.composeapp.generated.resources.error
import simpmusic.composeapp.generated.resources.lastfm_login_failed
import simpmusic.composeapp.generated.resources.login_success
import simpmusic.composeapp.generated.resources.play_next
import simpmusic.composeapp.generated.resources.removed_from_youtube_liked
import simpmusic.composeapp.generated.resources.shared
import simpmusic.composeapp.generated.resources.updated
import simpmusic.composeapp.generated.resources.vote_submitted
import java.io.FileOutputStream
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.reflect.KClass

const val FOOTGUNS_STAR_KEY = "footguns_starred"
private const val NULL_SENTINEL = "__NULL_VALUE__"

@OptIn(ExperimentalCoroutinesApi::class)
class SharedViewModel(
    private val dataStoreManager: DataStoreManager,
    private val streamRepository: StreamRepository,
    private val updateRepository: UpdateRepository,
    private val songRepository: SongRepository,
    private val albumRepository: AlbumRepository,
    private val localPlaylistRepository: LocalPlaylistRepository,
    private val playlistRepository: PlaylistRepository,
    private val lyricsCanvasRepository: LyricsCanvasRepository,
    private val cacheRepository: CacheRepository,
) : BaseViewModel(), KoinComponent {

    private val searchRepository: SearchRepository by inject()

    var isFirstLiked: Boolean = false
    var isFirstMiniplayer: Boolean = false
    var isFirstSuggestions: Boolean = false
    var showedUpdateDialog: Boolean = false

    @Volatile
    private var cachedAutoCheckUpdate: Boolean = false

    @Volatile
    private var cachedKillServiceOnExit: Boolean = false

    @Volatile
    private var cachedIsUserLoggedIn: Boolean = false

    @Volatile
    private var cachedCombineFavoriteAndYTLiked: Boolean = false

    private val stringCache = ConcurrentHashMap<String, String>()

    private val _isCheckingUpdate = MutableStateFlow(false)
    val isCheckingUpdate: StateFlow<Boolean> = _isCheckingUpdate

    private var _liked: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val liked: SharedFlow<Boolean> = _liked.asSharedFlow()

    var isServiceRunning: Boolean = false

    private var _sleepTimerState = MutableStateFlow(SleepTimerState(false, 0))
    val sleepTimerState: StateFlow<SleepTimerState> = _sleepTimerState

    private var regionCode: String? = null
    private var language: String? = null

    private var _format: MutableStateFlow<NewFormatEntity?> = MutableStateFlow(null)
    val format: SharedFlow<NewFormatEntity?> = _format.asSharedFlow()

    private val _extractSource: MutableStateFlow<String?> = MutableStateFlow(null)
    val extractSource: StateFlow<String?> = _extractSource.asStateFlow()

    private var _canvas: MutableStateFlow<CanvasResult?> = MutableStateFlow(null)
    val canvas: StateFlow<CanvasResult?> = _canvas

    private var canvasJob: Job? = null

    private val _intent: MutableStateFlow<GenericIntent?> = MutableStateFlow(null)
    val intent: StateFlow<GenericIntent?> = _intent

    private val _showNotificationPermissionDialog = MutableStateFlow(false)
    val showNotificationPermissionDialog: StateFlow<Boolean> = _showNotificationPermissionDialog

    private var getFormatFlowJob: Job? = null

    var playlistId: MutableStateFlow<String?> = MutableStateFlow(null)

    var isFullScreen: Boolean = false

    private var _nowPlayingState = MutableStateFlow<NowPlayingTrackState?>(null)
    val nowPlayingState: StateFlow<NowPlayingTrackState?> = _nowPlayingState

    fun getQueueDataState() = mediaPlayerHandler.queueData

    val castState: StateFlow<GenericCastState> get() = mediaPlayerHandler.castState

    private var _controllerState =
        MutableStateFlow<ControlState>(
            ControlState(
                isPlaying = false,
                isShuffle = false,
                repeatState = RepeatState.None,
                isLiked = false,
                isNextAvailable = false,
                isPreviousAvailable = false,
                isCrossfading = false,
                volume = 1f,
            ),
        )
    val controllerState: StateFlow<ControlState> = _controllerState
    private val _getVideo: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val getVideo: StateFlow<Boolean> = _getVideo

    @Volatile
    private var pendingResumePositionMs: Long? = null

    @Volatile
    private var isCurrentTrackPodcast: Boolean = false

    @Volatile
    private var lastSavedPodcastWriteMs: Long = 0L

    @Volatile
    private var shouldAutoStartAfterPodcastSeek: Boolean = false

    @Volatile
    private var confirmedStreamDurationMs: Long = -1L

    @Volatile
    private var lastFetchedLyricsDurationSec: Int = -1

    @Volatile
    private var lastFetchedLyricsVideoId: String? = null

    @Volatile
    private var rawBaseLyrics: Lyrics? = null

    @Volatile
    private var rawBaseTranslatedLyrics: Pair<Lyrics, LyricsProvider>? = null

    private val _lyricsSyncOffsetMs = MutableStateFlow(0L)
    val lyricsSyncOffsetMs: StateFlow<Long> = _lyricsSyncOffsetMs.asStateFlow()

    private var lyricsFetchJob: Job? = null

    private var podcastResumeJob: Job? = null

    private var _timeline =
        MutableStateFlow<TimeLine>(
            TimeLine(
                current = -1L,
                total = -1L,
                bufferedPercent = 0,
                loading = true,
            ),
        )
    val timeline: StateFlow<TimeLine> = _timeline

    private var _nowPlayingScreenData =
        MutableStateFlow<NowPlayingScreenData>(
            NowPlayingScreenData.initial(),
        )
    val nowPlayingScreenData: StateFlow<NowPlayingScreenData> = _nowPlayingScreenData

    private var _likeStatus = MutableStateFlow<Boolean>(false)
    val likeStatus: StateFlow<Boolean> = _likeStatus

    private val _lastPlayerViewTab = MutableStateFlow<String?>(null)
    val lastPlayerViewTab: StateFlow<String?> = _lastPlayerViewTab

    fun setLastPlayerViewTab(tabName: String) {
        _lastPlayerViewTab.value = tabName
    }

    fun adjustLyricsSyncOffset(deltaMs: Long) {
        val videoId = _nowPlayingState.value?.songEntity?.videoId ?: return
        val newOffset = (_lyricsSyncOffsetMs.value + deltaMs).coerceIn(-30000L, 30000L)
        _lyricsSyncOffsetMs.value = newOffset
        viewModelScope.launch(Dispatchers.IO) {
            dataStoreManager.putString("lyrics_offset_$videoId", newOffset.toString())
        }
        reapplyCurrentLyricsOffset()
    }

    fun resetLyricsSyncOffset() {
        val videoId = _nowPlayingState.value?.songEntity?.videoId ?: return
        _lyricsSyncOffsetMs.value = 0L
        viewModelScope.launch(Dispatchers.IO) {
            dataStoreManager.putString("lyrics_offset_$videoId", "0")
        }
        reapplyCurrentLyricsOffset()
    }

    private fun String.shiftRichSyncTags(shiftMs: Long): String {
        if (shiftMs == 0L) return this
        val tagRegex = Regex("<(\\d{1,2}):(\\d{2})\\.(\\d{1,3})>")
        return tagRegex.replace(this) { match ->
            val min = match.groupValues[1].toLongOrNull() ?: 0L
            val sec = match.groupValues[2].toLongOrNull() ?: 0L
            val fracStr = match.groupValues[3]
            val millis = when (fracStr.length) {
                1 -> (fracStr.toLongOrNull() ?: 0L) * 100L
                2 -> (fracStr.toLongOrNull() ?: 0L) * 10L
                else -> fracStr.take(3).toLongOrNull() ?: 0L
            }
            val total = (min * 60_000L + sec * 1000L + millis + shiftMs).coerceAtLeast(0L)
            val newMin = total / 60_000L
            val newSec = (total % 60_000L) / 1000L
            val newCentis = (total % 1000L) / 10L
            String.format(Locale.US, "<%02d:%02d.%02d>", newMin, newSec, newCentis)
        }
    }

    private fun Lyrics.applyManualOffset(offsetMs: Long): Lyrics {
        if (offsetMs == 0L || syncType == "UNSYNCED" || syncType == null) return this
        val currentLines = lines ?: return this
        val shifted = currentLines.map { line ->
            val start = line.startTimeMs.toLongOrNull() ?: 0L
            val end = line.endTimeMs.toLongOrNull() ?: 0L
            val shiftedWords = if (syncType == "RICH_SYNCED") {
                line.words.shiftRichSyncTags(offsetMs)
            } else {
                line.words
            }
            line.copy(
                words = shiftedWords,
                startTimeMs = (start + offsetMs).coerceAtLeast(0L).toString(),
                endTimeMs = if (end > 0L) (end + offsetMs).coerceAtLeast(0L).toString() else line.endTimeMs,
            )
        }
        return copy(lines = shifted)
    }

    private fun reapplyCurrentLyricsOffset() {
        val base = rawBaseLyrics ?: return
        val offset = _lyricsSyncOffsetMs.value
        val shiftedMain = base.applyManualOffset(offset)
        val shiftedTrans = rawBaseTranslatedLyrics?.let { (tLyrics, tProvider) ->
            tLyrics.applyManualOffset(offset) to tProvider
        }
        _nowPlayingScreenData.update { screen ->
            val existing = screen.lyricsData ?: return@update screen
            screen.copy(
                lyricsData = existing.copy(
                    lyrics = shiftedMain,
                    translatedLyrics = shiftedTrans ?: existing.translatedLyrics,
                ),
            )
        }
    }

    private fun isPodcastTrackInfo(track: Track, playlistName: String = ""): Boolean {
        val durationSec = track.durationSeconds ?: 0
        return track.videoType?.contains("PODCAST", ignoreCase = true) == true ||
            track.videoType?.contains("EPISODE", ignoreCase = true) == true ||
            playlistName.contains("podcast", ignoreCase = true) ||
            playlistName.contains("episode", ignoreCase = true) ||
            track.title.contains("podcast", ignoreCase = true) ||
            track.title.contains("episode", ignoreCase = true) ||
            track.title.contains("ep.", ignoreCase = true) ||
            durationSec >= 1800
    }

    private fun isPodcastTrack(state: NowPlayingTrackState): Boolean {
        val song = state.songEntity
        val track = state.track
        val playlistName = mediaPlayerHandler.queueData.value?.data?.playlistName.orEmpty()
        val durationSec = song?.durationSeconds ?: track?.durationSeconds ?: 0
        return track?.videoType?.contains("PODCAST", ignoreCase = true) == true ||
            track?.videoType?.contains("EPISODE", ignoreCase = true) == true ||
            playlistName.contains("podcast", ignoreCase = true) ||
            playlistName.contains("episode", ignoreCase = true) ||
            song?.title?.contains("podcast", ignoreCase = true) == true ||
            song?.title?.contains("episode", ignoreCase = true) == true ||
            song?.title?.contains("ep.", ignoreCase = true) == true ||
            durationSec >= 1800
    }

    private fun persistPodcastProgress(videoId: String, positionMs: Long, totalMs: Long) {
        if (videoId.isBlank()) return
        val now = System.currentTimeMillis()
        if (totalMs > 0L && positionMs >= (totalMs * 0.95).toLong()) {
            lastSavedPodcastWriteMs = now
            viewModelScope.launch(Dispatchers.IO) {
                dataStoreManager.putString("podcast_pos_$videoId", "0")
            }
            return
        }
        if (positionMs < 3000L) return
        if (now - lastSavedPodcastWriteMs < 2000L) return
        lastSavedPodcastWriteMs = now
        viewModelScope.launch(Dispatchers.IO) {
            dataStoreManager.putString("podcast_pos_$videoId", positionMs.toString())
        }
    }

    private fun schedulePodcastAutoResume(state: NowPlayingTrackState) {
        podcastResumeJob?.cancel()
        val videoId = state.songEntity?.videoId ?: state.mediaItem.mediaId
        if (videoId.isBlank()) return

        podcastResumeJob = viewModelScope.launch {
            val savedMs = withContext(Dispatchers.IO) {
                dataStoreManager.getString("podcast_pos_$videoId").firstOrNull()?.toLongOrNull() ?: 0L
            }
            if (savedMs <= 3000L) {
                shouldAutoStartAfterPodcastSeek = false
                return@launch
            }

            pendingResumePositionMs = savedMs
            _timeline.update { it.copy(current = savedMs, loading = true) }

            withTimeoutOrNull(12000L) {
                mediaPlayerHandler.simpleMediaState.first { mediaState ->
                    (mediaState is SimpleMediaState.Ready && mediaState.duration > 0L) ||
                        (mediaState is SimpleMediaState.Progress && mediaState.progress > 0L)
                }
            }

            delay(150)

            var attempts = 0
            while (attempts < 10) {
                val activeTotalMs = mediaPlayerHandler.getPlayerDuration().takeIf { it > 0L }
                    ?: _timeline.value.total.takeIf { it > 0L }
                    ?: ((state.songEntity?.durationSeconds ?: 0) * 1000L)

                if (activeTotalMs > 0L && savedMs < activeTotalMs - 3000L) {
                    val percent = ((savedMs.toFloat() / activeTotalMs.toFloat()) * 100f).coerceIn(0f, 99.5f)
                    withContext(Dispatchers.Main) {
                        mediaPlayerHandler.onPlayerEvent(PlayerEvent.UpdateProgress(percent))
                    }
                } else if (activeTotalMs > 0L) {
                    break
                }

                delay(300)
                val currentPlayerPos = mediaPlayerHandler.getProgress()
                if (currentPlayerPos >= (savedMs - 3000L).coerceAtLeast(0L)) {
                    break
                }
                attempts++
            }

            pendingResumePositionMs = null
            val finalPos = mediaPlayerHandler.getProgress().takeIf { p -> p > 0L } ?: savedMs
            _timeline.update {
                it.copy(
                    current = finalPos,
                    loading = false,
                )
            }

            if (shouldAutoStartAfterPodcastSeek && !_controllerState.value.isPlaying) {
                shouldAutoStartAfterPodcastSeek = false
                withContext(Dispatchers.Main) {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.PlayPause)
                }
            } else {
                shouldAutoStartAfterPodcastSeek = false
            }
        }
    }

    fun toggleVideoMode(enableVideo: Boolean) {
        viewModelScope.launch {
            val allowVideo = isCurrentTrackPodcast && enableVideo
            val currentWatchVideo = dataStoreManager.watchVideoInsteadOfPlayingAudio.first() == TRUE
            if (currentWatchVideo == allowVideo && _getVideo.value == allowVideo) {
                return@launch
            }

            val savedPositionMs = maxOf(
                mediaPlayerHandler.getProgress(),
                _timeline.value.current,
            ).coerceAtLeast(0L)
            val savedTotalMs = _timeline.value.total
            val wasPlaying = _controllerState.value.isPlaying

            dataStoreManager.setWatchVideoInsteadOfPlayingAudio(allowVideo)
            _getVideo.value = allowVideo
            delay(120)

            if (!isCurrentTrackPodcast) {
                _nowPlayingScreenData.update { it.copy(isVideo = false) }
                return@launch
            }

            if (savedPositionMs > 1000L) {
                pendingResumePositionMs = savedPositionMs
                _timeline.update {
                    it.copy(
                        current = savedPositionMs,
                        loading = true,
                    )
                }
            }

            val currentTrack = _nowPlayingState.value?.track
                ?: _nowPlayingState.value?.songEntity?.toTrack()
                ?: run {
                    pendingResumePositionMs = null
                    return@launch
                }

            val currentIndex = mediaPlayerHandler.currentOrderIndex()
            withContext(Dispatchers.Main) {
                if (currentIndex >= 0) {
                    mediaPlayerHandler.playMediaItemInMediaSource(currentIndex)
                } else {
                    mediaPlayerHandler.clearMediaItems()
                    mediaPlayerHandler.addMediaItem(
                        currentTrack.toGenericMediaItem(),
                        playWhenReady = wasPlaying,
                    )
                }
            }

            _nowPlayingScreenData.update {
                it.copy(isVideo = allowVideo)
            }

            if (savedPositionMs > 1000L) {
                withTimeoutOrNull(10000L) {
                    mediaPlayerHandler.simpleMediaState.first { state ->
                        state is SimpleMediaState.Ready || state is SimpleMediaState.Progress
                    }
                }

                var attempts = 0
                while (attempts < 8) {
                    val activeTotalMs = mediaPlayerHandler.getPlayerDuration().takeIf { it > 0L }
                        ?: savedTotalMs.takeIf { it > 0L }
                        ?: ((currentTrack.durationSeconds ?: 0) * 1000L)

                    if (activeTotalMs > 0L) {
                        val percent = ((savedPositionMs.toFloat() / activeTotalMs.toFloat()) * 100f).coerceIn(0f, 99.5f)
                        withContext(Dispatchers.Main) {
                            mediaPlayerHandler.onPlayerEvent(PlayerEvent.UpdateProgress(percent))
                        }
                    }

                    delay(350)
                    val currentPlayerPos = mediaPlayerHandler.getProgress()
                    if (currentPlayerPos >= (savedPositionMs - 3000L).coerceAtLeast(0L)) {
                        break
                    }
                    attempts++
                }
            }

            pendingResumePositionMs = null
            val updatedTotalMs = mediaPlayerHandler.getPlayerDuration().takeIf { d -> d > 0L }
                ?: savedTotalMs.takeIf { it > 0L }
                ?: ((currentTrack.durationSeconds ?: 0) * 1000L)

            _timeline.update {
                it.copy(
                    current = mediaPlayerHandler.getProgress().takeIf { p -> p > 0L } ?: savedPositionMs,
                    total = updatedTotalMs.takeIf { t -> t > 0L } ?: it.total,
                    loading = false,
                )
            }
        }
    }

    val openAppTime: StateFlow<Int> = dataStoreManager.openAppTime.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)
    private val _shareSavedLyrics: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val shareSavedLyrics: StateFlow<Boolean> get() = _shareSavedLyrics

    init {
        viewModelScope.launch(Dispatchers.IO) {
            isFirstMiniplayer = dataStoreManager.getString("miniplayer_guide").firstOrNull() != STATUS_DONE
            isFirstSuggestions = dataStoreManager.getString("suggest_guide").firstOrNull() != STATUS_DONE
            isFirstLiked = dataStoreManager.getString("liked_guide").firstOrNull() != STATUS_DONE
            val notifPref = dataStoreManager.getString("notification_permission_do_not_ask").firstOrNull()
            stringCache["notification_permission_do_not_ask"] = notifPref ?: NULL_SENTINEL
        }

        viewModelScope.launch(Dispatchers.IO) {
            dataStoreManager.autoCheckForUpdates.distinctUntilChanged().collectLatest {
                cachedAutoCheckUpdate = it == TRUE
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            dataStoreManager.killServiceOnExit.distinctUntilChanged().collectLatest {
                cachedKillServiceOnExit = it == TRUE
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            dataStoreManager.cookie.distinctUntilChanged().collectLatest {
                cachedIsUserLoggedIn = it.isNotEmpty()
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            dataStoreManager.combineLocalAndYouTubeLiked.distinctUntilChanged().collectLatest {
                cachedCombineFavoriteAndYTLiked = it == TRUE
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            dataStoreManager.location.distinctUntilChanged().collectLatest {
                regionCode = it
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            dataStoreManager.getString(SELECTED_LANGUAGE).distinctUntilChanged().collectLatest {
                language = it
            }
        }

        viewModelScope.launch {
            log("SharedViewModel init")
            if (dataStoreManager.appVersion.first() != VersionManager.getVersionName()) {
                dataStoreManager.resetOpenAppTime()
                dataStoreManager.putString(FOOTGUNS_STAR_KEY, "false")
                dataStoreManager.setAppVersion(
                    VersionManager.getVersionName(),
                )
            }
            dataStoreManager.openApp()
            val timeLineJob =
                launch {
                    nowPlayingState
                        .filterNotNull()
                        .distinctUntilChangedBy { it.songEntity?.videoId }
                        .collectLatest { nowPlaying ->
                            val song = nowPlaying.songEntity ?: return@collectLatest
                            val liveSec = (mediaPlayerHandler.getPlayerDuration() / 1000).toInt()
                            val durationSec = liveSec.takeIf { it > 0 } ?: song.durationSeconds

                            if (!isPodcastTrack(nowPlaying) && nowPlayingScreenData.value.canvasData == null) {
                                getCanvas(nowPlaying.mediaItem.mediaId, durationSec)
                            }
                            if (nowPlayingScreenData.value.lyricsData == null) {
                                getLyricsFromFormat(false, song, durationSec)
                            }
                        }
                }
            val checkGetVideoJob =
                launch {
                    dataStoreManager.watchVideoInsteadOfPlayingAudio.collectLatest {
                        _getVideo.value = (it == TRUE) && isCurrentTrackPodcast
                    }
                }
            val lyricsProviderJob =
                launch {
                    dataStoreManager.lyricsProvider.distinctUntilChanged().collectLatest {
                        setLyricsProvider()
                    }
                }
            val shareSavedLyricsJob =
                launch {
                    dataStoreManager.helpBuildLyricsDatabase.distinctUntilChanged().collectLatest {
                        _shareSavedLyrics.value = it == TRUE
                    }
                }
            timeLineJob.join()
            checkGetVideoJob.join()
            lyricsProviderJob.join()
            shareSavedLyricsJob.join()
        }

        viewModelScope.launch {
            mediaPlayerHandler.nowPlayingState
                .distinctUntilChangedBy {
                    it.songEntity?.videoId
                }.collectLatest { state ->
                    canvasJob?.cancel()
                    lyricsFetchJob?.cancel()
                    confirmedStreamDurationMs = -1L
                    lastFetchedLyricsDurationSec = -1
                    lastFetchedLyricsVideoId = null
                    rawBaseLyrics = null
                    rawBaseTranslatedLyrics = null
                    _nowPlayingState.value = state

                    val vid = state.songEntity?.videoId.orEmpty()
                    val savedOffset = if (vid.isNotBlank()) {
                        withContext(Dispatchers.IO) {
                            dataStoreManager.getString("lyrics_offset_$vid").firstOrNull()?.toLongOrNull() ?: 0L
                        }
                    } else {
                        0L
                    }
                    _lyricsSyncOffsetMs.value = savedOffset

                    val podcast = isPodcastTrack(state)
                    isCurrentTrackPodcast = podcast
                    lastSavedPodcastWriteMs = 0L

                    if (!podcast) {
                        if (_getVideo.value || dataStoreManager.watchVideoInsteadOfPlayingAudio.first() == TRUE) {
                            dataStoreManager.setWatchVideoInsteadOfPlayingAudio(false)
                        }
                        _getVideo.value = false
                    }

                    val metadataDurationMs = (state.songEntity?.durationSeconds ?: 0).toLong() * 1000L
                    val seededTotal =
                        metadataDurationMs.takeIf { it > 0L }
                            ?: mediaPlayerHandler.getPlayerDuration().takeIf { it > 0L }
                            ?: -1L
                    _timeline.update { it.copy(total = seededTotal) }
                    state.songEntity?.let { track ->
                        _nowPlayingScreenData.value =
                            NowPlayingScreenData(
                                nowPlayingTitle = track.title,
                                artistName =
                                    track
                                        .artistName
                                        ?.joinToString(", ") ?: "",
                                isVideo = podcast,
                                thumbnailURL = null,
                                canvasData = null,
                                lyricsData = null,
                                songInfoData = null,
                                playlistName =
                                    mediaPlayerHandler.queueData.value
                                        ?.data
                                        ?.playlistName ?: "",
                            )
                    }
                    state.mediaItem.let { now ->
                        _canvas.value = null
                        getLikeStatus(now.mediaId)
                        getSongInfo(now.mediaId)
                        getFormat(now.mediaId)
                        _nowPlayingScreenData.update {
                            it.copy(
                                thumbnailURL = now.metadata.artworkUri,
                                isVideo = podcast,
                            )
                        }
                    }

                    if (podcast) {
                        schedulePodcastAutoResume(state)
                    } else {
                        podcastResumeJob?.cancel()
                        shouldAutoStartAfterPodcastSeek = false
                    }

                    state.songEntity?.let { song ->
                        _liked.value = song.liked == true
                        _nowPlayingScreenData.update {
                            it.copy(
                                isExplicit = song.isExplicit,
                            )
                        }
                    }
                }
        }
        viewModelScope.launch {
            val job1 =
                launch {
                    mediaPlayerHandler.simpleMediaState.collect { mediaState ->
                        val lockedPos = pendingResumePositionMs
                        when (mediaState) {
                            is SimpleMediaState.Buffering -> {
                                _timeline.update {
                                    it.copy(
                                        current = lockedPos ?: it.current,
                                        loading = true,
                                    )
                                }
                            }

                            SimpleMediaState.Initial -> {
                                _timeline.update {
                                    it.copy(
                                        current = lockedPos ?: it.current,
                                        loading = true,
                                    )
                                }
                            }

                            SimpleMediaState.Ended -> {
                                if (isCurrentTrackPodcast) {
                                    val endedId = _nowPlayingState.value?.songEntity?.videoId
                                        ?: _nowPlayingState.value?.mediaItem?.mediaId
                                    if (!endedId.isNullOrBlank()) {
                                        viewModelScope.launch(Dispatchers.IO) {
                                            dataStoreManager.putString("podcast_pos_$endedId", "0")
                                        }
                                    }
                                }
                                if (lockedPos == null) {
                                    _timeline.update {
                                        it.copy(
                                            current = it.total.coerceAtLeast(0L),
                                            bufferedPercent = 0,
                                            loading = false,
                                        )
                                    }
                                }
                            }

                            is SimpleMediaState.Progress -> {
                                if (lockedPos != null) {
                                    if (mediaState.progress >= (lockedPos - 2500L).coerceAtLeast(0L)) {
                                        pendingResumePositionMs = null
                                    } else {
                                        return@collect
                                    }
                                }
                                if (isCurrentTrackPodcast && pendingResumePositionMs == null && mediaState.progress > 3000L) {
                                    val activeId = _nowPlayingState.value?.songEntity?.videoId
                                        ?: _nowPlayingState.value?.mediaItem?.mediaId
                                    if (!activeId.isNullOrBlank()) {
                                        persistPodcastProgress(
                                            videoId = activeId,
                                            positionMs = mediaState.progress,
                                            totalMs = _timeline.value.total,
                                        )
                                    }
                                }
                                if (mediaState.progress >= 0L && mediaState.progress != _timeline.value.current) {
                                    val liveDuration = mediaPlayerHandler.getPlayerDuration().takeIf { d -> d > 0L }
                                    if (liveDuration != null && liveDuration != confirmedStreamDurationMs) {
                                        confirmedStreamDurationMs = liveDuration
                                        verifyLyricsMatchStreamDuration(liveDuration)
                                    }
                                    if (_timeline.value.total > 0L) {
                                        _timeline.update {
                                            it.copy(
                                                total = liveDuration ?: it.total,
                                                current = mediaState.progress,
                                                loading = false,
                                            )
                                        }
                                    } else {
                                        _timeline.update {
                                            it.copy(
                                                current = mediaState.progress,
                                                loading = true,
                                                total = liveDuration ?: it.total,
                                            )
                                        }
                                    }
                                }
                            }

                            is SimpleMediaState.Loading -> {
                                _timeline.update {
                                    it.copy(
                                        current = lockedPos ?: it.current,
                                        bufferedPercent = mediaState.bufferedPercentage,
                                        total = mediaState.duration,
                                        loading = true,
                                    )
                                }
                            }

                            is SimpleMediaState.Ready -> {
                                val readyDuration = mediaState.duration.takeIf { d -> d > 0L }
                                    ?: mediaPlayerHandler.getPlayerDuration().takeIf { d -> d > 0L }
                                    ?: _timeline.value.total
                                _timeline.update {
                                    it.copy(
                                        current = lockedPos ?: mediaPlayerHandler.getProgress(),
                                        loading = lockedPos != null,
                                        total = readyDuration,
                                    )
                                }
                                if (readyDuration > 0L) {
                                    confirmedStreamDurationMs = readyDuration
                                    verifyLyricsMatchStreamDuration(readyDuration)
                                }
                            }
                        }
                    }
                }
            val controllerJob =
                launch {
                    mediaPlayerHandler.controlState.collectLatest {
                        _controllerState.value = it
                        _timeline.update { timeline ->
                            timeline.copy(isCrossfading = it.isCrossfading)
                        }
                    }
                }
            val sleepTimerJob =
                launch {
                    mediaPlayerHandler.sleepTimerState.collectLatest {
                        _sleepTimerState.value = it
                    }
                }
            val playlistNameJob =
                launch {
                    mediaPlayerHandler.queueData.collectLatest {
                        _nowPlayingScreenData.update {
                            it.copy(playlistName = it.playlistName)
                        }
                    }
                }
            job1.join()
            controllerJob.join()
            sleepTimerJob.join()
            playlistNameJob.join()
        }
        checkAllDownloadingSongs()
        checkAllDownloadingPlaylists()
        checkAllDownloadingLocalPlaylists()
    }

    fun setIntent(intent: GenericIntent?) {
        _intent.value = intent

        val rawData = intent?.data?.toString()
        if (!rawData.isNullOrEmpty()) {
            val spotifyUrl = SpotifyHelper.extractUrl(rawData) ?: if (SpotifyHelper.isSpotifyUrl(rawData)) rawData else null
            if (spotifyUrl != null) {
                handleSpotifyLink(spotifyUrl)
            }
        }
    }

    private fun handleSpotifyLink(spotifyUrl: String) {
        viewModelScope.launch {
            if (SpotifyHelper.isPlaylistUrl(spotifyUrl)) {
                makeToast("Loading Spotify Playlist...")
                val trackQueries = SpotifyHelper.getTracksFromSpotifyPlaylist(spotifyUrl)
                if (trackQueries.isNotEmpty()) {
                    makeToast("Found ${trackQueries.size} tracks. Adding to queue...")

                    var isFirstSongPlayed = false

                    for (query in trackQueries) {
                        try {
                            val res = searchRepository.getSearchDataSong(query).firstOrNull()
                            if (res is Resource.Success) {
                                val item = res.data?.firstOrNull()?.toTrack()
                                if (item != null) {
                                    if (!isFirstSongPlayed) {
                                        isFirstSongPlayed = true
                                        mediaPlayerHandler.setQueueData(
                                            QueueData.Data(
                                                listTracks = arrayListOf(item),
                                                firstPlayedTrack = item,
                                                playlistId = "SPOTIFY_${System.currentTimeMillis()}",
                                                playlistName = "Spotify Playlist",
                                                playlistType = PlaylistType.PLAYLIST,
                                                continuation = null,
                                            ),
                                        )
                                        loadMediaItemFromTrack(item, PLAYLIST_CLICK)
                                    } else {
                                        mediaPlayerHandler.loadMoreCatalog(arrayListOf(item))
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                    makeToast("Spotify queue loaded!")
                } else {
                    makeToast("Could not load playlist tracks")
                }
            } else {
                makeToast("Detecting Spotify track...")
                val query = SpotifyHelper.getSearchQueryFromSpotifyUrl(spotifyUrl)
                if (!query.isNullOrBlank()) {
                    makeToast("Playing: $query")
                    searchRepository.getSearchDataSong(query).collectLatest { res ->
                        if (res is Resource.Success) {
                            val firstTrack = res.data?.firstOrNull()?.toTrack()
                            if (firstTrack != null) {
                                mediaPlayerHandler.setQueueData(
                                    QueueData.Data(
                                        listTracks = arrayListOf(firstTrack),
                                        firstPlayedTrack = firstTrack,
                                        playlistId = "SPOTIFY_TRACK_${firstTrack.videoId}",
                                        playlistName = "Spotify Track",
                                        playlistType = PlaylistType.PLAYLIST,
                                        continuation = null,
                                    ),
                                )
                                loadMediaItemFromTrack(firstTrack, PLAYLIST_CLICK)
                            } else {
                                makeToast("No matching track found")
                            }
                        } else if (res is Resource.Error) {
                            makeToast("Search error: ${res.message}")
                        }
                    }
                } else {
                    makeToast("Could not load Spotify metadata")
                }
            }
        }
    }

    fun completeLastfmLogin(token: String) {
        if (token.isEmpty()) return
        viewModelScope.launch {
            val session = completeLogin(token)
            if (session != null) {
                dataStoreManager.setLastfmSession(
                    sessionKey = session.sessionKey,
                    username = session.username,
                )
                makeToast(getString(Res.string.login_success))
            } else {
                makeToast(getString(Res.string.lastfm_login_failed))
            }
        }
    }

    fun showNotificationPermissionDialog() {
        _showNotificationPermissionDialog.value = true
    }

    fun dismissNotificationPermissionDialog(doNotShowAgain: Boolean) {
        _showNotificationPermissionDialog.value = false
        if (doNotShowAgain) {
            putString("notification_permission_do_not_ask", "true")
        }
    }

    private fun getLikeStatus(videoId: String?) {
        viewModelScope.launch {
            if (videoId != null) {
                _likeStatus.value = false
                songRepository.getLikeStatus(videoId).collectLatest { status ->
                    _likeStatus.value = status
                }
            }
        }
    }

    private fun getCanvas(
        videoId: String,
        duration: Int,
    ) {
        viewModelScope.launch {
            val sources =
                buildList {
                    if (dataStoreManager.amAnimatedArtwork.first() == TRUE) {
                        add(lyricsCanvasRepository.getAMAnimatedArtwork(videoId))
                    }
                    if (dataStoreManager.spotifyCanvas.first() == TRUE) {
                        add(lyricsCanvasRepository.getCanvas(dataStoreManager, videoId, duration))
                    }
                }
            if (sources.isEmpty()) return@launch

            var resolved = false
            for (source in sources) {
                if (resolved) break
                source.cancellable().collect { response ->
                    val data = response.data
                    if (response is Resource.Success && data != null && nowPlayingState.value?.mediaItem?.mediaId == videoId) {
                        resolved = true
                        _canvas.value = data
                        _nowPlayingScreenData.update {
                            it.copy(
                                canvasData =
                                    NowPlayingScreenData.CanvasData(
                                        isVideo = data.isVideo,
                                        url = data.canvasUrl,
                                    ),
                            )
                        }
                        if (data.isVideo) lyricsCanvasRepository.updateCanvasUrl(videoId, data.canvasUrl)
                        data.canvasThumbUrl?.let { lyricsCanvasRepository.updateCanvasThumbUrl(videoId, it) }
                    } else {
                        log("Get canvas miss from a source: ${response.message}", LogLevel.WARN)
                    }
                }
            }

            if (!resolved) {
                nowPlayingState.value?.songEntity?.canvasUrl?.let { url ->
                    _nowPlayingScreenData.update {
                        it.copy(
                            canvasData =
                                NowPlayingScreenData.CanvasData(
                                    isVideo = url.isCanvasVideoUrl(),
                                    url = url,
                                ),
                        )
                    }
                }
            }
        }
    }

    fun getString(key: String): String? {
        val cached = stringCache[key]
        if (cached != null) {
            return if (cached == NULL_SENTINEL) null else cached
        }
        viewModelScope.launch(Dispatchers.IO) {
            val fetched = dataStoreManager.getString(key).firstOrNull()
            stringCache[key] = fetched ?: NULL_SENTINEL
        }
        return null
    }

    fun putString(
        key: String,
        value: String,
    ) {
        stringCache[key] = value
        viewModelScope.launch(Dispatchers.IO) {
            dataStoreManager.putString(key, value)
        }
    }

    fun setSleepTimer(minutes: Int) {
        mediaPlayerHandler.sleepStart(minutes)
    }

    fun stopSleepTimer() {
        mediaPlayerHandler.sleepStop()
    }

    private var _downloadState: MutableStateFlow<DownloadHandler.Download?> = MutableStateFlow(null)
    var downloadState: StateFlow<DownloadHandler.Download?> = _downloadState.asStateFlow()

    fun checkIsRestoring() {
        viewModelScope.launch {
            val downloadedCacheKeys = cacheRepository.getAllCacheKeys(DOWNLOAD_CACHE)
            songRepository.getDownloadedSongs().first().let { songs ->
                songs?.forEach { song ->
                    if (!downloadedCacheKeys.contains(song.videoId)) {
                        songRepository.updateDownloadState(
                            song.videoId,
                            DownloadState.STATE_NOT_DOWNLOADED,
                        )
                    }
                }
            }
            playlistRepository.getAllDownloadedPlaylist().first().let { list ->
                for (data in list) {
                    when (data) {
                        is AlbumEntity -> {
                            val tracks = data.tracks ?: emptyList()
                            if (tracks.isEmpty() ||
                                (
                                    !downloadedCacheKeys.containsAll(
                                        tracks,
                                    )
                                    )
                            ) {
                                albumRepository.updateAlbumDownloadState(
                                    data.browseId,
                                    DownloadState.STATE_NOT_DOWNLOADED,
                                )
                            }
                        }

                        is PlaylistEntity -> {
                            val tracks = data.tracks ?: emptyList()
                            if (tracks.isEmpty() ||
                                (
                                    !downloadedCacheKeys.containsAll(
                                        tracks,
                                    )
                                    )
                            ) {
                                playlistRepository.updatePlaylistDownloadState(
                                    data.id,
                                    DownloadState.STATE_NOT_DOWNLOADED,
                                )
                            }
                        }

                        is LocalPlaylistEntity -> {
                            val tracks = data.tracks ?: emptyList()
                            if (tracks.isEmpty() ||
                                (
                                    !downloadedCacheKeys.containsAll(
                                        tracks,
                                    )
                                    )
                            ) {
                                localPlaylistRepository.updateLocalPlaylistDownloadState(
                                    DownloadState.STATE_NOT_DOWNLOADED,
                                    data.id,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun insertLyrics(lyrics: LyricsEntity) {
        viewModelScope.launch {
            lyricsCanvasRepository.insertLyrics(lyrics)
        }
    }

    fun loadSharedMediaItem(videoId: String) {
        viewModelScope.launch {
            val localSong = songRepository.getSongById(videoId).firstOrNull()
            if (localSong != null) {
                val track = localSong.toTrack()
                val isPodcast = isPodcastTrackInfo(track)
                val normalizedTrack = if (isPodcast) track else track.copy(videoType = "MUSIC_VIDEO_TYPE_ATV")
                mediaPlayerHandler.setQueueData(
                    QueueData.Data(
                        listTracks = arrayListOf(normalizedTrack),
                        firstPlayedTrack = normalizedTrack,
                        playlistId = "RDAMVM$videoId",
                        playlistName = getString(Res.string.shared),
                        playlistType = PlaylistType.RADIO,
                        continuation = null,
                    ),
                )
                loadMediaItemFromTrack(normalizedTrack, SONG_CLICK)
            } else {
                streamRepository.getFullMetadata(videoId).collectLatest { response ->
                    val track = response.data
                    when (response) {
                        is Resource.Success -> {
                            if (track != null) {
                                val isPodcast = isPodcastTrackInfo(track)
                                val normalizedTrack = if (isPodcast) track else track.copy(videoType = "MUSIC_VIDEO_TYPE_ATV")
                                mediaPlayerHandler.setQueueData(
                                    QueueData.Data(
                                        listTracks = arrayListOf(normalizedTrack),
                                        firstPlayedTrack = normalizedTrack,
                                        playlistId = "RDAMVM$videoId",
                                        playlistName = getString(Res.string.shared),
                                        playlistType = PlaylistType.RADIO,
                                        continuation = null,
                                    ),
                                )
                                loadMediaItemFromTrack(normalizedTrack, SONG_CLICK)
                            }
                        }

                        else -> {
                            log("Load shared media item error: ${response.message}", LogLevel.WARN)
                            makeToast("${getString(Res.string.error)}: ${response.message}")
                        }
                    }
                }
            }
        }
    }

    fun loadMediaItemFromTrack(
        track: Track,
        type: String,
        index: Int? = null,
    ) {
        viewModelScope.launch {
            val playlistName = mediaPlayerHandler.queueData.value?.data?.playlistName.orEmpty()
            val isPodcast = isPodcastTrackInfo(track, playlistName)
            val normalizedTrack = if (isPodcast) track else track.copy(videoType = "MUSIC_VIDEO_TYPE_ATV")

            if (!isPodcast) {
                if (_getVideo.value || dataStoreManager.watchVideoInsteadOfPlayingAudio.first() == TRUE) {
                    dataStoreManager.setWatchVideoInsteadOfPlayingAudio(false)
                }
                _getVideo.value = false
            }

            val savedPodcastMs = if (isPodcast) {
                withContext(Dispatchers.IO) {
                    dataStoreManager.getString("podcast_pos_${normalizedTrack.videoId}").firstOrNull()?.toLongOrNull() ?: 0L
                }
            } else {
                0L
            }

            if (savedPodcastMs > 3000L) {
                pendingResumePositionMs = savedPodcastMs
                shouldAutoStartAfterPodcastSeek = (type != RECOVER_TRACK_QUEUE)
                _timeline.update {
                    it.copy(
                        current = savedPodcastMs,
                        loading = true,
                    )
                }
            } else {
                pendingResumePositionMs = null
                shouldAutoStartAfterPodcastSeek = false
            }

            mediaPlayerHandler.clearMediaItems()
            songRepository.insertSong(normalizedTrack.toSongEntity()).lastOrNull()?.let {
                songRepository
                    .getSongById(normalizedTrack.videoId)
                    .collect { songEntity ->
                        if (songEntity != null) {
                            _liked.value = songEntity.liked
                        }
                    }
            }
            normalizedTrack.durationSeconds?.let {
                songRepository.updateDurationSeconds(
                    it,
                    normalizedTrack.videoId,
                )
            }

            val shouldAutoPlayImmediately = (type != RECOVER_TRACK_QUEUE) && (savedPodcastMs <= 3000L)
            withContext(Dispatchers.Main) {
                mediaPlayerHandler.addMediaItem(
                    normalizedTrack.toGenericMediaItem(),
                    playWhenReady = shouldAutoPlayImmediately,
                )
            }

            when (type) {
                SONG_CLICK -> {
                    mediaPlayerHandler.getRelated(normalizedTrack.videoId)
                }

                VIDEO_CLICK -> {
                    mediaPlayerHandler.getRelated(normalizedTrack.videoId)
                }

                SHARE -> {
                    mediaPlayerHandler.getRelated(normalizedTrack.videoId)
                }

                PLAYLIST_CLICK -> {
                    if (index == null) {
                        loadPlaylistOrAlbum(index = 0)
                    } else {
                        loadPlaylistOrAlbum(index = index)
                    }
                }

                ALBUM_CLICK -> {
                    if (index == null) {
                        loadPlaylistOrAlbum(index = 0)
                    } else {
                        loadPlaylistOrAlbum(index = index)
                    }
                }
            }
        }
    }

    fun onUIEvent(uiEvent: UIEvent) =
        viewModelScope.launch {
            when (uiEvent) {
                UIEvent.Backward -> {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.Backward)
                }

                UIEvent.Forward -> {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.Forward)
                }

                UIEvent.PlayPause -> {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.PlayPause)
                }

                UIEvent.Next -> {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.Next)
                }

                UIEvent.Previous -> {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.Previous)
                }

                UIEvent.SkipToPrevious -> {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.SkipToPrevious)
                }

                UIEvent.Stop -> {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.Stop)
                }

                is UIEvent.UpdateProgress -> {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.UpdateProgress(uiEvent.newProgress))
                }

                UIEvent.Repeat -> {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.Repeat)
                }

                UIEvent.Shuffle -> {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.Shuffle)
                }

                UIEvent.ToggleLike -> {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.ToggleLike)
                }

                is UIEvent.UpdateVolume -> {
                    val newVolume = uiEvent.newVolume
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.UpdateVolume(newVolume))
                    dataStoreManager.setPlayerVolume(newVolume)
                }
            }
        }

    override fun onCleared() {
        Logger.w("Check onCleared", "onCleared")
    }

    fun getLocation() {
        viewModelScope.launch(Dispatchers.IO) {
            regionCode = dataStoreManager.location.firstOrNull()
            language = dataStoreManager.getString(SELECTED_LANGUAGE).firstOrNull()
        }
    }

    private fun checkAllDownloadingLocalPlaylists() {
        viewModelScope.launch {
            localPlaylistRepository.getAllDownloadingLocalPlaylists().collectLatest { playlists ->
                playlists.forEach { playlist ->
                    localPlaylistRepository.updateDownloadState(playlist.id, 0, successMessage = getString(Res.string.updated)).lastOrNull()
                }
            }
        }
    }

    private fun checkAllDownloadingPlaylists() {
        viewModelScope.launch {
            playlistRepository.getAllDownloadingPlaylist().collectLatest { list ->
                list.forEach { data ->
                    when (data) {
                        is AlbumEntity -> {
                            albumRepository.updateAlbumDownloadState(data.browseId, 0)
                        }

                        is PlaylistEntity -> {
                            playlistRepository.updatePlaylistDownloadState(data.id, 0)
                        }

                        else -> {
                            // Skip
                        }
                    }
                }
            }
        }
    }

    private fun checkAllDownloadingSongs() {
        viewModelScope.launch {
            songRepository.getDownloadingSongs().collect { songs ->
                songs?.forEach { song ->
                    songRepository.updateDownloadState(song.videoId, DownloadState.STATE_NOT_DOWNLOADED)
                }
            }
            songRepository.getPreparingSongs().collect { songs ->
                songs.forEach { song ->
                    songRepository.updateDownloadState(song.videoId, DownloadState.STATE_NOT_DOWNLOADED)
                }
            }
        }
    }

    private fun getFormat(mediaId: String?) {
        if (mediaId != _format.value?.videoId && !mediaId.isNullOrEmpty()) {
            _format.value = null
            _extractSource.value = streamRepository.getExtractSource(mediaId)
            getFormatFlowJob?.cancel()
            getFormatFlowJob =
                viewModelScope.launch {
                    streamRepository.getFormatFlow(mediaId).cancellable().collectLatest { f ->
                        if (f != null) {
                            _format.emit(f)
                        } else {
                            _format.emit(null)
                        }
                        _extractSource.value = streamRepository.getExtractSource(mediaId)
                    }
                }
        }
    }

    private var songInfoJob: Job? = null

    fun getSongInfo(mediaId: String?) {
        songInfoJob?.cancel()
        songInfoJob =
            viewModelScope.launch {
                if (mediaId != null) {
                    songRepository.getSongInfo(mediaId).collect { song ->
                        _nowPlayingScreenData.update {
                            it.copy(
                                songInfoData = song,
                            )
                        }
                    }
                }
            }
    }

    private var _updateResponse = MutableStateFlow<UpdateData?>(null)
    val updateResponse: StateFlow<UpdateData?> = _updateResponse

    fun checkForUpdate() {
        viewModelScope.launch {
            _isCheckingUpdate.value = true
            val updateChannel = dataStoreManager.updateChannel.first()
            dataStoreManager.putString(
                "CheckForUpdateAt",
                System.currentTimeMillis().toString(),
            )
            if (updateChannel == DataStoreManager.GITHUB) {
                updateRepository.checkForGithubReleaseUpdate().collectLatest { response ->
                    val data = response.data
                    when (response) {
                        is Resource.Success -> {
                            if (data != null) {
                                _updateResponse.value = data
                                showedUpdateDialog = true
                            }
                        }

                        else -> {
                            log("Check for update error: ${response.message}", LogLevel.WARN)
                        }
                    }
                    _isCheckingUpdate.value = false
                }
            } else if (updateChannel == DataStoreManager.FDROID) {
                updateRepository.checkForFdroidUpdate().collectLatest { response ->
                    val data = response.data
                    when (response) {
                        is Resource.Success -> {
                            if (data != null) {
                                _updateResponse.value = data
                                showedUpdateDialog = true
                            }
                        }

                        else -> {
                            log("Check for update error: ${response.message}", LogLevel.WARN)
                        }
                    }
                    _isCheckingUpdate.value = false
                }
            }
        }
    }

    fun stopPlayer() {
        _nowPlayingScreenData.value = NowPlayingScreenData.initial()
        _nowPlayingState.value = null
        mediaPlayerHandler.resetSongAndQueue()
        onUIEvent(UIEvent.Stop)
    }

    private fun loadPlaylistOrAlbum(index: Int? = null) {
        mediaPlayerHandler.loadPlaylistOrAlbum(index)
    }

    private fun Lyrics.isDurationCompatible(targetDurationSec: Int): Boolean {
        if (targetDurationSec <= 0 || syncType == "UNSYNCED" || syncType == null) return true
        val lastLine = lines?.lastOrNull() ?: return false
        val lastEndMs = lastLine.endTimeMs.toLongOrNull()?.takeIf { it > 0L }
            ?: lastLine.startTimeMs.toLongOrNull()
            ?: return true
        if (lastEndMs <= 0L) return true
        val targetMs = targetDurationSec * 1000L
        return (targetMs - lastEndMs) in -6000L..18000L
    }

    private fun verifyLyricsMatchStreamDuration(streamDurationMs: Long) {
        val currentState = _nowPlayingState.value ?: return
        val song = currentState.songEntity ?: return
        val realSec = (streamDurationMs / 1000L).toInt()
        if (realSec <= 0) return

        val isDifferentDuration =
            lastFetchedLyricsVideoId == song.videoId &&
                lastFetchedLyricsDurationSec > 0 &&
                abs(realSec - lastFetchedLyricsDurationSec) > 4

        if (isDifferentDuration) {
            lastFetchedLyricsDurationSec = realSec
            getLyricsFromFormat(
                isVideo = false,
                song = song,
                duration = realSec,
                ignoreSavedCache = true,
            )
        }
    }

    private fun updateLyrics(
        videoId: String,
        duration: Int,
        inputLyrics: Lyrics?,
        isTranslatedLyrics: Boolean,
        lyricsProvider: LyricsProvider = LyricsProvider.SIMPMUSIC,
    ) {
        if (inputLyrics == null) {
            _nowPlayingScreenData.update {
                it.copy(
                    lyricsData = null,
                )
            }
            return
        }

        val cleanedLyrics =
            inputLyrics.copy(
                lines =
                    inputLyrics.lines?.map { line ->
                        line.copy(
                            words = decodeHtmlEntities(line.words),
                        )
                    },
            )

        if (!isTranslatedLyrics) {
            rawBaseLyrics = cleanedLyrics
        } else {
            rawBaseTranslatedLyrics = cleanedLyrics to lyricsProvider
        }

        val lyrics = cleanedLyrics.applyManualOffset(_lyricsSyncOffsetMs.value)

        val shouldSendLyricsToSimpMusic =
            _shareSavedLyrics.value && lyricsProvider != LyricsProvider.SIMPMUSIC
        if (_nowPlayingState.value?.songEntity?.videoId == videoId) {
            val track = _nowPlayingState.value?.track
            when (isTranslatedLyrics) {
                true -> {
                    if (lyricsProvider == LyricsProvider.SIMPMUSIC) {
                        _translatedVoteState.value =
                            VoteData(
                                id = lyrics.simpMusicLyrics?.id ?: "",
                                vote = lyrics.simpMusicLyrics?.vote ?: 0,
                                state = VoteState.Idle,
                            )
                    }
                    _nowPlayingScreenData.update {
                        it.copy(
                            lyricsData =
                                it.lyricsData?.copy(
                                    translatedLyrics = lyrics to lyricsProvider,
                                ),
                        )
                    }
                    if (shouldSendLyricsToSimpMusic && track != null) {
                        viewModelScope.launch {
                            lyricsCanvasRepository
                                .insertSimpMusicTranslatedLyrics(
                                    dataStoreManager,
                                    track,
                                    cleanedLyrics,
                                    dataStoreManager.translationLanguage.first(),
                                ).collect {
                                    when (it) {
                                        is Resource.Error -> log("Insert SimpMusic Translated Lyrics Error ${it.message}")
                                        is Resource.Success -> log("Insert SimpMusic Translated Lyrics Success")
                                    }
                                }
                        }
                    }
                }

                false -> {
                    if (lyricsProvider == LyricsProvider.SIMPMUSIC) {
                        _lyricsVoteState.value =
                            VoteData(
                                id = lyrics.simpMusicLyrics?.id ?: "",
                                vote = lyrics.simpMusicLyrics?.vote ?: 0,
                                state = VoteState.Idle,
                            )
                    }
                    _nowPlayingScreenData.update {
                        it.copy(
                            lyricsData =
                                NowPlayingScreenData.LyricsData(
                                    lyrics = lyrics,
                                    lyricsProvider = lyricsProvider,
                                ),
                        )
                    }
                    viewModelScope.launch {
                        lyricsCanvasRepository.insertLyrics(
                            LyricsEntity(
                                videoId = videoId,
                                error = false,
                                lines = cleanedLyrics.lines,
                                syncType = cleanedLyrics.syncType,
                            ),
                        )
                    }
                    if (shouldSendLyricsToSimpMusic && track != null) {
                        viewModelScope.launch {
                            lyricsCanvasRepository
                                .insertSimpMusicLyrics(
                                    dataStoreManager,
                                    track,
                                    duration,
                                    cleanedLyrics,
                                ).collect {
                                    when (it) {
                                        is Resource.Error -> Logger.w(tag, "Insert SimpMusic Lyrics Error ${it.message}")
                                        is Resource.Success -> Logger.d(tag, "Insert SimpMusic Lyrics Success")
                                    }
                                }
                        }
                    }
                }
            }
        }
    }

    private fun String.cleanSongTitleForLyrics(): String {
        return this
            .substringBefore("|")
            .replace(Regex("\\([^)]*\\)"), "")
            .replace(Regex("\\[[^]]*]"), "")
            .replace(
                Regex(
                    "(?i)\\b(official\\s*(music\\s*)?video|lyric(al)?\\s*video|full\\s*video|audio|hd|4k|8k|mv|remastered|visualizer)\\b",
                ),
                "",
            )
            .replace(Regex("\\s{2,}"), " ")
            .trim(' ', '-', '–', '—')
    }

    private fun String.cleanArtistForLyrics(): String {
        return this
            .replace(Regex("(?i)\\s*-\\s*Topic$"), "")
            .substringBefore(",")
            .substringBefore("&")
            .substringBefore("feat.")
            .substringBefore("ft.")
            .trim()
    }

    private fun getLyricsFromFormat(
        isVideo: Boolean,
        song: SongEntity,
        duration: Int,
        ignoreSavedCache: Boolean = false,
    ) {
        lyricsFetchJob?.cancel()
        lyricsFetchJob = viewModelScope.launch {
            lastFetchedLyricsVideoId = song.videoId
            lastFetchedLyricsDurationSec = duration

            val artistName = song.artistName
            val rawArtist =
                if (artistName?.firstOrNull() != null &&
                    artistName
                        .firstOrNull()
                        ?.contains("Various Artists") == false
                ) {
                    artistName.firstOrNull()
                } else {
                    mediaPlayerHandler.nowPlaying
                        .first()
                        ?.metadata
                        ?.artist
                        ?: ""
                }
            resetLyricsVoteState()

            val cleanTitle = song.title.cleanSongTitleForLyrics().ifBlank { song.title }
            val cleanArtist = (rawArtist ?: "").toString().cleanArtistForLyrics()

            fetchCascadingLyrics(song, cleanTitle, cleanArtist, duration, ignoreSavedCache)
        }
    }

    private fun fetchCascadingLyrics(
        song: SongEntity,
        cleanTitle: String,
        cleanArtist: String,
        duration: Int,
        ignoreSavedCache: Boolean,
    ) {
        viewModelScope.launch {
            val videoId = song.videoId
            val localLyrics = if (ignoreSavedCache) null else lyricsCanvasRepository.getSavedLyrics(videoId).firstOrNull()
            val preferWordByWord = dataStoreManager.preferWordByWordLyrics.first() == TRUE
            val orderList =
                dataStoreManager.lyricsProviderOrder
                    .first()
                    .split(",")
                    .map { it.trim().lowercase() }
                    .filter { it.isNotEmpty() }
                    .ifEmpty {
                        DataStoreManager.DEFAULT_LYRICS_ORDER.split(",")
                    }

            var bestFallback: Pair<Lyrics, LyricsProvider>? = null

            for (providerKey in orderList) {
                val result: Pair<Lyrics, LyricsProvider>? =
                    when (providerKey) {
                        DataStoreManager.BETTER_LYRICS -> {
                            fetchFirstSuccessLyrics(
                                flow = lyricsCanvasRepository.getBetterLyrics(cleanArtist, cleanTitle, duration),
                                provider = LyricsProvider.BETTER_LYRICS,
                            )
                        }

                        DataStoreManager.LRCLIB -> {
                            fetchFirstSuccessLyrics(
                                flow = lyricsCanvasRepository.getLrclibLyricsData(cleanArtist, cleanTitle, duration),
                                provider = LyricsProvider.LRCLIB,
                            )
                        }

                        DataStoreManager.SIMPMUSIC -> {
                            fetchFirstSuccessLyrics(
                                flow = lyricsCanvasRepository.getSimpMusicLyrics(videoId),
                                provider = LyricsProvider.SIMPMUSIC,
                            )
                        }

                        else -> null
                    }

                if (result != null) {
                    val (lyrics, provider) = result
                    val isCompatible = lyrics.isDurationCompatible(duration)
                    val isRichSynced = lyrics.syncType == "RICH_SYNCED"

                    if (isCompatible && (!preferWordByWord || isRichSynced)) {
                        updateLyrics(videoId, duration, lyrics, false, provider)
                        if (provider == LyricsProvider.SIMPMUSIC) {
                            getSimpMusicTranslatedLyrics(videoId, lyrics)
                        } else {
                            getAITranslationLyrics(videoId, lyrics)
                        }
                        return@launch
                    }

                    // Keep the best fallback (prefer RICH_SYNCED if enabled, otherwise compatible lyrics)
                    if (bestFallback == null ||
                        (preferWordByWord && isRichSynced && bestFallback.first.syncType != "RICH_SYNCED") ||
                        (isCompatible && !bestFallback.first.isDurationCompatible(duration))
                    ) {
                        bestFallback = result
                    }
                }
            }

            // Optional Spotify fallback if enabled
            if (dataStoreManager.spotifyLyrics.first() == TRUE) {
                val spotifyResult =
                    fetchFirstSuccessLyrics(
                        flow = lyricsCanvasRepository.getSpotifyLyrics(dataStoreManager, "$cleanTitle $cleanArtist", duration),
                        provider = LyricsProvider.SPOTIFY,
                    )
                if (spotifyResult != null) {
                    val (sLyrics, sProvider) = spotifyResult
                    if (sLyrics.isDurationCompatible(duration) && (!preferWordByWord || sLyrics.syncType == "RICH_SYNCED")) {
                        updateLyrics(videoId, duration, sLyrics, false, sProvider)
                        getAITranslationLyrics(videoId, sLyrics)
                        return@launch
                    }
                    if (bestFallback == null) bestFallback = spotifyResult
                }
            }

            tryLocalOfflineOnly(song, duration, localLyrics, bestFallback)
        }
    }

    private suspend fun fetchFirstSuccessLyrics(
        flow: Flow<Resource<Lyrics>>,
        provider: LyricsProvider,
    ): Pair<Lyrics, LyricsProvider>? {
        var found: Pair<Lyrics, LyricsProvider>? = null
        flow.cancellable().collect { res ->
            val data = res.data
            if (res is Resource.Success && data != null && !data.lines.isNullOrEmpty() && data.syncType != "UNSYNCED") {
                found = data to provider
                return@collect
            }
        }
        return found
    }

    private fun tryLocalOfflineOnly(
        song: SongEntity,
        duration: Int,
        savedFallbackLyrics: LyricsEntity?,
        mismatchedFallback: Pair<Lyrics, LyricsProvider>? = null,
    ) {
        viewModelScope.launch {
            val videoId = song.videoId

            if (mismatchedFallback != null) {
                val (fbLyrics, fbProvider) = mismatchedFallback
                updateLyrics(videoId, duration, fbLyrics, false, fbProvider)
                if (fbProvider == LyricsProvider.SIMPMUSIC) {
                    getSimpMusicTranslatedLyrics(videoId, fbLyrics)
                } else {
                    getAITranslationLyrics(videoId, fbLyrics)
                }
            } else if (savedFallbackLyrics != null && !savedFallbackLyrics.lines.isNullOrEmpty()) {
                val lyricsData = savedFallbackLyrics.toLyrics()
                updateLyrics(videoId, duration, lyricsData, false, LyricsProvider.OFFLINE)
                getAITranslationLyrics(videoId, lyricsData)
            } else {
                _nowPlayingScreenData.update {
                    it.copy(lyricsData = null)
                }
                makeToast("Lyrics not found")
            }
        }
    }

    private suspend fun getSimpMusicTranslatedLyrics(
        videoId: String,
        lyrics: Lyrics,
    ) {
        val translationLanguage = dataStoreManager.translationLanguage.first()
        lyricsCanvasRepository.getSimpMusicTranslatedLyrics(videoId, translationLanguage).collectLatest { response ->
            val data = response.data
            when (response) {
                is Resource.Success -> {
                    if (data != null) {
                        updateLyrics(
                            videoId,
                            0,
                            data,
                            true,
                            LyricsProvider.SIMPMUSIC,
                        )
                    } else {
                        getAITranslationLyrics(
                            videoId,
                            lyrics,
                        )
                    }
                }

                else -> {
                    getAITranslationLyrics(
                        videoId,
                        lyrics,
                    )
                }
            }
        }
    }

    private suspend fun getAITranslationLyrics(
        videoId: String,
        lyrics: Lyrics,
    ) {
        val targetLang = dataStoreManager.translationLanguage.first().ifEmpty { "hi" }

        val savedTranslation = lyricsCanvasRepository.getSavedTranslatedLyrics(videoId, targetLang).firstOrNull()
        if (savedTranslation != null && !savedTranslation.lines.isNullOrEmpty()) {
            updateLyrics(
                videoId,
                0,
                Lyrics(
                    lines = savedTranslation.lines,
                    syncType = savedTranslation.syncType ?: lyrics.syncType,
                ),
                true,
                LyricsProvider.OFFLINE,
            )
            return
        }

        val useAi = dataStoreManager.useAITranslation.first() == TRUE
        val apiKey = dataStoreManager.aiApiKey.first()

        if (useAi && apiKey.isNotEmpty()) {
            val currentLines = lyrics.lines
            if (currentLines.isNullOrEmpty()) return

            val sanitizedLines = currentLines.map { line ->
                val cleanWords = decodeHtmlEntities(line.words)
                    .replace(Regex("<\\d{1,2}:\\d{2}\\.\\d{1,3}>"), "")
                    .replace(Regex("\\[\\d{1,2}:\\d{2}\\.\\d{1,3}\\]"), "")
                    .trim()
                line.copy(words = cleanWords)
            }

            val lyricsForAi = lyrics.copy(
                lines = sanitizedLines,
                syncType = if (lyrics.syncType == "RICH_SYNCED") "LINE_SYNCED" else lyrics.syncType,
            )

            viewModelScope.launch(Dispatchers.IO) {
                try {
                    lyricsCanvasRepository
                        .getAITranslationLyrics(
                            lyricsForAi,
                            targetLang,
                        )
                        .collect { res ->
                            when (res) {
                                is Resource.Success -> {
                                    val data = res.data
                                    val resLines = data?.lines
                                    if (data != null && !resLines.isNullOrEmpty()) {
                                        val alignedLines = if (resLines.size == currentLines.size) {
                                            resLines.mapIndexed { idx, tLine ->
                                                tLine.copy(
                                                    startTimeMs = currentLines[idx].startTimeMs,
                                                    endTimeMs = currentLines[idx].endTimeMs,
                                                )
                                            }
                                        } else {
                                            resLines
                                        }

                                        val finalLyrics = data.copy(lines = alignedLines)

                                        lyricsCanvasRepository.insertTranslatedLyrics(
                                            TranslatedLyricsEntity(
                                                videoId = videoId,
                                                language = targetLang,
                                                error = false,
                                                lines = finalLyrics.lines,
                                                syncType = finalLyrics.syncType,
                                            ),
                                        )
                                        withContext(Dispatchers.Main) {
                                            updateLyrics(
                                                videoId,
                                                0,
                                                finalLyrics,
                                                true,
                                                LyricsProvider.AI,
                                            )
                                        }
                                    }
                                }

                                is Resource.Error -> {
                                    Logger.w(tag, "AI Translation Error: ${res.message}")
                                }
                            }
                        }
                } catch (e: Exception) {
                    Logger.w(tag, "AI Translation Exception: ${e.message}")
                    e.printStackTrace()
                }
            }
        }
    }

    private fun setLyricsProvider() {
        viewModelScope.launch {
            val songEntity = nowPlayingState.value?.songEntity ?: return@launch
            val durSec = (timeline.value.total.toInt() / 1000).takeIf { it > 0 } ?: songEntity.durationSeconds
            getLyricsFromFormat(false, songEntity, durSec, ignoreSavedCache = true)
        }
    }

    private var _recreateActivity: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val recreateActivity: StateFlow<Boolean> = _recreateActivity

    fun activityRecreate() {
        _recreateActivity.value = true
    }

    fun activityRecreateDone() {
        _recreateActivity.value = false
    }

    fun addListToQueue(listTrack: ArrayList<Track>) {
        viewModelScope.launch {
            if (listTrack.size == 1 && dataStoreManager.endlessQueue.first() == TRUE) {
                mediaPlayerHandler.playNext(listTrack.first())
                makeToast(getString(Res.string.play_next))
            } else {
                mediaPlayerHandler.loadMoreCatalog(listTrack)
                makeToast(getString(Res.string.added_to_queue))
            }
        }
    }

    fun addToYouTubeLiked() {
        viewModelScope.launch {
            val videoId = mediaPlayerHandler.nowPlaying.first()?.mediaId
            if (videoId != null) {
                val like = likeStatus.value
                if (!like) {
                    songRepository
                        .addToYouTubeLiked(videoId)
                        .collect { response ->
                            if (response == 200) {
                                makeToast(getString(Res.string.added_to_youtube_liked))
                                getLikeStatus(videoId)
                            } else {
                                makeToast(getString(Res.string.error))
                            }
                        }
                } else {
                    songRepository
                        .removeFromYouTubeLiked(videoId)
                        .collect { response ->
                            if (response == 200) {
                                makeToast(getString(Res.string.removed_from_youtube_liked))
                                getLikeStatus(videoId)
                            } else {
                                makeToast(getString(Res.string.error))
                            }
                        }
                }
            }
        }
    }

    fun getTranslucentBottomBar() = dataStoreManager.translucentBottomBar

    fun getEnableLiquidGlass() = dataStoreManager.enableLiquidGlass

    fun getLocalTrackingEnabled() = dataStoreManager.localTrackingEnabled

    fun getYouTubeLoggedIn() = dataStoreManager.loggedIn

    fun getThemeMode() = dataStoreManager.themeMode

    fun getTextSize() = dataStoreManager.textSize

    fun getThemeColorSource() = dataStoreManager.themeColorSource

    fun getCustomThemeColor() = dataStoreManager.customThemeColor

    fun getNowPlayingStyle() = dataStoreManager.nowPlayingStyle

    fun getLyricsStyle() = dataStoreManager.lyricsStyle

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            dataStoreManager.setThemeMode(mode)
        }
    }

    fun setTextSize(size: String) {
        viewModelScope.launch {
            dataStoreManager.setTextSize(size)
        }
    }

    // --- Batch Step 3: New Feature Getters & Setters ---

    // Mobile Data & Quality
    fun getMobileDataQuality() = dataStoreManager.mobileDataQuality

    fun setMobileDataQuality(quality: String) {
        viewModelScope.launch {
            dataStoreManager.setMobileDataQuality(quality)
        }
    }

    fun getMobileDataVideoQuality() = dataStoreManager.mobileDataVideoQuality

    fun setMobileDataVideoQuality(quality: String) {
        viewModelScope.launch {
            dataStoreManager.setMobileDataVideoQuality(quality)
        }
    }

    fun getSmallerArtworkOnMobileData() = dataStoreManager.smallerArtworkOnMobileData

    fun setSmallerArtworkOnMobileData(enabled: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setSmallerArtworkOnMobileData(enabled)
        }
    }

    // Lyrics Priority & Word-by-Word
    fun getLyricsProviderOrder() = dataStoreManager.lyricsProviderOrder

    fun setLyricsProviderOrder(order: String) {
        viewModelScope.launch {
            dataStoreManager.setLyricsProviderOrder(order)
        }
    }

    fun getPreferWordByWordLyrics() = dataStoreManager.preferWordByWordLyrics

    fun setPreferWordByWordLyrics(prefer: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setPreferWordByWordLyrics(prefer)
        }
    }

    // Audio Effects
    fun getChorusEnabled() = dataStoreManager.chorusEnabled

    fun setChorusEnabled(enabled: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setChorusEnabled(enabled)
        }
    }

    fun getFlangerEnabled() = dataStoreManager.flangerEnabled

    fun setFlangerEnabled(enabled: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setFlangerEnabled(enabled)
        }
    }

    fun getDistortionEnabled() = dataStoreManager.distortionEnabled

    fun setDistortionEnabled(enabled: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setDistortionEnabled(enabled)
        }
    }

    fun getHeadphoneCrossfeedEnabled() = dataStoreManager.headphoneCrossfeedEnabled

    fun setHeadphoneCrossfeedEnabled(enabled: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setHeadphoneCrossfeedEnabled(enabled)
        }
    }

    fun getNightModeEnabled() = dataStoreManager.nightModeEnabled

    fun setNightModeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setNightModeEnabled(enabled)
        }
    }

    fun getMonoAudioEnabled() = dataStoreManager.monoAudioEnabled

    fun setMonoAudioEnabled(enabled: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setMonoAudioEnabled(enabled)
        }
    }

    fun getAudioBalance() = dataStoreManager.audioBalance

    fun setAudioBalance(balance: Float) {
        viewModelScope.launch {
            dataStoreManager.setAudioBalance(balance)
        }
    }

    // Playback Controls & Blocking
    fun getSkipDislikedSongs() = dataStoreManager.skipDislikedSongs

    fun setSkipDislikedSongs(skip: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setSkipDislikedSongs(skip)
        }
    }

    fun getPauseWhenMuted() = dataStoreManager.pauseWhenMuted

    fun setPauseWhenMuted(pause: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setPauseWhenMuted(pause)
        }
    }

    fun getResumeLongTracks() = dataStoreManager.resumeLongTracks

    fun setResumeLongTracks(resume: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setResumeLongTracks(resume)
        }
    }

    fun getBlockedSongs() = dataStoreManager.blockedSongs

    fun setBlockedSongs(songsJson: String) {
        viewModelScope.launch {
            dataStoreManager.setBlockedSongs(songsJson)
        }
    }

    fun getBlockedArtists() = dataStoreManager.blockedArtists

    fun setBlockedArtists(artistsJson: String) {
        viewModelScope.launch {
            dataStoreManager.setBlockedArtists(artistsJson)
        }
    }

    fun getRecognitionHistory() = dataStoreManager.recognitionHistory

    fun setRecognitionHistory(historyJson: String) {
        viewModelScope.launch {
            dataStoreManager.setRecognitionHistory(historyJson)
        }
    }

    // Secure DNS
    fun getSecureDnsProvider() = dataStoreManager.secureDnsProvider

    fun setSecureDnsProvider(provider: String) {
        viewModelScope.launch {
            dataStoreManager.setSecureDnsProvider(provider)
        }
    }

    fun getCustomSecureDnsUrl() = dataStoreManager.customSecureDnsUrl

    fun setCustomSecureDnsUrl(url: String) {
        viewModelScope.launch {
            dataStoreManager.setCustomSecureDnsUrl(url)
        }
    }

    // Downloads Control
    fun getDownloadedMusicOnly() = dataStoreManager.downloadedMusicOnly

    fun setDownloadedMusicOnly(only: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setDownloadedMusicOnly(only)
        }
    }

    fun getAutoDownloadPlaylistNewTracks() = dataStoreManager.autoDownloadPlaylistNewTracks

    fun setAutoDownloadPlaylistNewTracks(enabled: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setAutoDownloadPlaylistNewTracks(enabled)
        }
    }

    fun setThemeColorSource(source: String) {
        viewModelScope.launch {
            dataStoreManager.setThemeColorSource(source)
        }
    }

    fun setCustomThemeColor(argbHex: String) {
        viewModelScope.launch {
            dataStoreManager.setCustomThemeColor(argbHex)
        }
    }

    fun setNowPlayingStyle(style: String) {
        viewModelScope.launch {
            dataStoreManager.setNowPlayingStyle(style)
        }
    }

    fun setLyricsStyle(style: String) {
        viewModelScope.launch {
            dataStoreManager.setLyricsStyle(style)
        }
    }

    fun getRomanizationLanguages() = dataStoreManager.romanizationLanguages

    fun setRomanizationLanguages(languages: Set<RomanizationLanguage>) {
        viewModelScope.launch {
            dataStoreManager.setRomanizationLanguages(languages.map { it.name }.sorted().joinToString(","))
        }
    }

    private val _reloadDestination: MutableStateFlow<KClass<*>?> = MutableStateFlow(null)
    val reloadDestination: StateFlow<KClass<*>?> = _reloadDestination.asStateFlow()

    fun reloadDestination(destination: KClass<*>) {
        _reloadDestination.value = destination
    }

    fun reloadDestinationDone() {
        _reloadDestination.value = null
    }

    fun shouldCheckForUpdate(): Boolean = cachedAutoCheckUpdate

    private var _downloadFileProgress = MutableStateFlow<DownloadProgress>(DownloadProgress.INIT)
    val downloadFileProgress: StateFlow<DownloadProgress> get() = _downloadFileProgress

    fun downloadFile(bitmap: ImageBitmap) {
        val fileName =
            "${nowPlayingScreenData.value.nowPlayingTitle} ${nowPlayingScreenData.value.artistName}"
                .replace(Regex("""[|\\?*<":>]"""), "")
                .replace(" ", "_")
        val path = "${getDownloadFolderPath()}/$fileName"
        viewModelScope.launch {
            nowPlayingState.value?.track?.let { track ->
                val bytesArray = bitmap.toByteArray()
                try {
                    val fileOutputStream = FileOutputStream("$path.jpg")
                    fileOutputStream.write(bytesArray)
                    fileOutputStream.close()
                } catch (e: Exception) {
                    throw RuntimeException(e)
                }
                songRepository
                    .downloadToFile(
                        track = track,
                        videoId = track.videoId,
                        path = path,
                        isVideo = nowPlayingScreenData.value.isVideo,
                    ).collectLatest {
                        _downloadFileProgress.value = it
                    }
            }
        }
    }

    fun downloadFileDone() {
        _downloadFileProgress.value = DownloadProgress.INIT
    }

    fun onDoneReview(isDismissOnly: Boolean = true) {
        viewModelScope.launch {
            if (!isDismissOnly) {
                dataStoreManager.doneOpenAppTime()
            } else {
                dataStoreManager.openApp()
            }
        }
    }

    fun onDoneRequestingShareLyrics(contributor: Pair<String, String>? = null) {
        viewModelScope.launch {
            dataStoreManager.setHelpBuildLyricsDatabase(true)
            dataStoreManager.setContributorLyricsDatabase(contributor)
        }
    }

    fun setBitmap(bitmap: ImageBitmap?) {
        _nowPlayingScreenData.update {
            it.copy(bitmap = bitmap)
        }
    }

    private val _translatedVoteState = MutableStateFlow<VoteData?>(null)
    val translatedVoteState: StateFlow<VoteData?> = _translatedVoteState.asStateFlow()

    private val _lyricsVoteState = MutableStateFlow<VoteData?>(null)
    val lyricsVoteState: StateFlow<VoteData?> = _lyricsVoteState.asStateFlow()

    fun voteLyrics(upvote: Boolean) {
        val lyricsData = _nowPlayingScreenData.value.lyricsData
        val lyricsProvider = lyricsData?.lyricsProvider
        val simpMusicLyricsId = lyricsData?.lyrics?.simpMusicLyrics?.id ?: return

        if (lyricsProvider != LyricsProvider.SIMPMUSIC || simpMusicLyricsId.isEmpty()) {
            return
        }

        viewModelScope.launch {
            _lyricsVoteState.update {
                it?.copy(state = VoteState.Loading)
            }
            lyricsCanvasRepository
                .voteSimpMusicLyrics(
                    lyricsId = simpMusicLyricsId,
                    upvote = upvote,
                ).collectLatest { result ->
                    when (result) {
                        is Resource.Error -> {
                            _lyricsVoteState.update {
                                it?.copy(state = VoteState.Error(result.message ?: "Unknown error"))
                            }
                        }

                        is Resource.Success -> {
                            _lyricsVoteState.update {
                                it?.copy(
                                    state = VoteState.Success(upvote),
                                    vote = it.vote + if (upvote) 1 else -1,
                                )
                            }
                            makeToast(getString(Res.string.vote_submitted))
                        }
                    }
                }
        }
    }

    private fun resetLyricsVoteState() {
        _lyricsVoteState.value = null
        _translatedVoteState.value = null
    }

    fun voteTranslatedLyrics(upvote: Boolean) {
        val translatedLyrics = _nowPlayingScreenData.value.lyricsData?.translatedLyrics
        val lyricsProvider = translatedLyrics?.second
        val simpMusicLyricsId = translatedLyrics?.first?.simpMusicLyrics?.id ?: return

        if (lyricsProvider != LyricsProvider.SIMPMUSIC || simpMusicLyricsId.isEmpty()) {
            return
        }

        viewModelScope.launch {
            _translatedVoteState.update {
                it?.copy(state = VoteState.Loading)
            }
            lyricsCanvasRepository
                .voteSimpMusicTranslatedLyrics(
                    translatedLyricsId = simpMusicLyricsId,
                    upvote = upvote,
                ).collectLatest { result ->
                    when (result) {
                        is Resource.Error -> {
                            _translatedVoteState.update {
                                it?.copy(state = VoteState.Error(result.message ?: "Unknown error"))
                            }
                        }

                        is Resource.Success -> {
                            _translatedVoteState.update {
                                it?.copy(
                                    state = VoteState.Success(upvote),
                                    vote = it.vote + if (upvote) 1 else -1,
                                )
                            }
                            makeToast(getString(Res.string.vote_submitted))
                        }
                    }
                }
        }
    }

    fun shouldStopMusicService(): Boolean = cachedKillServiceOnExit

    fun isUserLoggedIn(): Boolean = cachedIsUserLoggedIn

    fun isUserLoggedInFlow(): Flow<Boolean> = dataStoreManager.cookie.map { it.isNotEmpty() }

    fun isCombineFavoriteAndYTLiked(): Boolean = cachedCombineFavoriteAndYTLiked
}

sealed class UIEvent {
    data object PlayPause : UIEvent()
    data object Backward : UIEvent()
    data object Forward : UIEvent()
    data object Next : UIEvent()
    data object Previous : UIEvent()
    data object SkipToPrevious : UIEvent()
    data object Stop : UIEvent()
    data object Shuffle : UIEvent()
    data object Repeat : UIEvent()
    data class UpdateProgress(val newProgress: Float) : UIEvent()
    data class UpdateVolume(val newVolume: Float) : UIEvent()
    data object ToggleLike : UIEvent()
}

enum class LyricsProvider {
    SIMPMUSIC,
    YOUTUBE,
    SPOTIFY,
    LRCLIB,
    BETTER_LYRICS,
    AI,
    OFFLINE,
}

data class NowPlayingScreenData(
    val playlistName: String,
    val nowPlayingTitle: String,
    val artistName: String,
    val isVideo: Boolean,
    val isExplicit: Boolean = false,
    val thumbnailURL: String?,
    val canvasData: CanvasData? = null,
    val lyricsData: LyricsData? = null,
    val songInfoData: SongInfoEntity? = null,
    val bitmap: ImageBitmap? = null,
) {
    data class CanvasData(
        val isVideo: Boolean,
        val url: String,
    )

    data class LyricsData(
        val lyrics: Lyrics,
        val translatedLyrics: Pair<Lyrics, LyricsProvider>? = null,
        val lyricsProvider: LyricsProvider,
    )

    companion object {
        fun initial(): NowPlayingScreenData =
            NowPlayingScreenData(
                nowPlayingTitle = "",
                artistName = "",
                isVideo = false,
                thumbnailURL = null,
                canvasData = null,
                lyricsData = null,
                songInfoData = null,
                playlistName = "",
            )
    }
}

data class VoteData(
    val id: String,
    val vote: Int,
    val state: VoteState,
)

sealed class VoteState {
    data object Idle : VoteState()
    data object Loading : VoteState()
    data class Success(val upvote: Boolean) : VoteState()
    data class Error(val message: String) : VoteState()
}

private fun String.isCanvasVideoUrl(): Boolean = contains(".mp4") || contains(".m3u8")
