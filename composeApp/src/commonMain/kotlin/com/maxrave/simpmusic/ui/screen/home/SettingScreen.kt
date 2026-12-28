package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.eygraber.uri.toKmpUri
import com.maxrave.common.LIMIT_CACHE_SIZE
import com.maxrave.common.QUALITY
import com.maxrave.common.SUPPORTED_LANGUAGE
import com.maxrave.common.SUPPORTED_LOCATION
import com.maxrave.common.SponsorBlockType
import com.maxrave.common.VIDEO_QUALITY
import com.maxrave.domain.data.model.lyrics.RomanizationDictionaryState
import com.maxrave.domain.data.model.lyrics.RomanizationLanguage
import com.maxrave.domain.extension.now
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.manager.DataStoreManager.Values.TRUE
import com.maxrave.domain.repository.ImportProgress
import com.maxrave.domain.utils.LocalResource
import com.maxrave.simpmusic.ImportState
import com.maxrave.simpmusic.expect.ui.PlatformBackdrop
import com.maxrave.simpmusic.expect.ui.clearDownloadedUpdateApks
import com.maxrave.simpmusic.expect.ui.fileSaverResult
import com.maxrave.simpmusic.expect.ui.getDownloadedUpdateApkSize
import com.maxrave.simpmusic.expect.ui.isLyricsBlurSupported
import com.maxrave.simpmusic.expect.ui.isWallpaperDynamicColorSupported
import com.maxrave.simpmusic.expect.ui.layerBackdrop
import com.maxrave.simpmusic.expect.ui.openAppLinkingSettings
import com.maxrave.simpmusic.expect.ui.rememberBackdrop
import com.maxrave.simpmusic.extension.bytesToMB
import com.maxrave.simpmusic.extension.displayString
import com.maxrave.simpmusic.extension.isTwoLetterCode
import com.maxrave.simpmusic.extension.isValidProxyHost
import com.maxrave.simpmusic.ui.component.ActionButton
import com.maxrave.simpmusic.ui.component.CenterLoadingBox
import com.maxrave.simpmusic.ui.component.EndOfPage
import com.maxrave.simpmusic.ui.component.LoadingDialog
import com.maxrave.simpmusic.ui.component.RippleIconButton
import com.maxrave.simpmusic.ui.component.SettingItem
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
import com.maxrave.simpmusic.ui.icon.Close
import com.maxrave.simpmusic.ui.icon.Error
import com.maxrave.simpmusic.ui.icon.PeopleAlt
import com.maxrave.simpmusic.ui.icon.PlaylistAdd
import com.maxrave.simpmusic.ui.icon.Search
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.navigation.destination.home.CreditDestination
import com.maxrave.simpmusic.ui.navigation.destination.login.DiscordLoginDestination
import com.maxrave.simpmusic.ui.navigation.destination.login.LastfmLoginDestination
import com.maxrave.simpmusic.ui.navigation.destination.login.LoginDestination
import com.maxrave.simpmusic.ui.navigation.destination.login.SpotifyLoginDestination
import com.maxrave.simpmusic.ui.theme.parseThemeColorHex
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.utils.VersionManager
import com.maxrave.simpmusic.viewModel.ImportViewModel
import com.maxrave.simpmusic.viewModel.SettingAlertState
import com.maxrave.simpmusic.viewModel.SettingBasicAlertState
import com.maxrave.simpmusic.viewModel.SettingsViewModel
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.ui.compose.ChipColors
import com.mikepenz.aboutlibraries.ui.compose.LibraryDefaults
import com.mikepenz.aboutlibraries.ui.compose.m3.LibrariesContainer
import com.mikepenz.aboutlibraries.ui.compose.m3.libraryColors
import com.mikepenz.aboutlibraries.ui.compose.produceLibraries
import com.mohamedrejeb.calf.core.ExperimentalCalfApi
import com.mohamedrejeb.calf.io.getPath
import com.mohamedrejeb.calf.io.readByteArray
import com.mohamedrejeb.calf.picker.FilePickerFileType
import com.mohamedrejeb.calf.picker.FilePickerSelectionMode
import com.mohamedrejeb.calf.picker.rememberFilePickerLauncher
import java.io.File
import java.io.FileOutputStream
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.format
import kotlinx.datetime.format.FormatStringsInDatetimeFormats
import kotlinx.datetime.format.byUnicodePattern
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.about_us
import simpmusic.composeapp.generated.resources.add_an_account
import simpmusic.composeapp.generated.resources.ai
import simpmusic.composeapp.generated.resources.ai_api_key
import simpmusic.composeapp.generated.resources.ai_provider
import simpmusic.composeapp.generated.resources.animated_artwork_info
import simpmusic.composeapp.generated.resources.app_name
import simpmusic.composeapp.generated.resources.audio_delay
import simpmusic.composeapp.generated.resources.audio_delay_description
import simpmusic.composeapp.generated.resources.audio_reverb
import simpmusic.composeapp.generated.resources.audio_reverb_description
import simpmusic.composeapp.generated.resources.author
import simpmusic.composeapp.generated.resources.auto_backup
import simpmusic.composeapp.generated.resources.auto_backup_description
import simpmusic.composeapp.generated.resources.auto_check_for_update
import simpmusic.composeapp.generated.resources.auto_check_for_update_description
import simpmusic.composeapp.generated.resources.auto_download_liked_songs
import simpmusic.composeapp.generated.resources.auto_download_liked_songs_description
import simpmusic.composeapp.generated.resources.backup
import simpmusic.composeapp.generated.resources.backup_downloaded
import simpmusic.composeapp.generated.resources.backup_downloaded_description
import simpmusic.composeapp.generated.resources.balance_media_loudness
import simpmusic.composeapp.generated.resources.better_lyrics
import simpmusic.composeapp.generated.resources.cancel
import simpmusic.composeapp.generated.resources.canvas_info
import simpmusic.composeapp.generated.resources.categories_sponsor_block
import simpmusic.composeapp.generated.resources.change
import simpmusic.composeapp.generated.resources.change_language_warning
import simpmusic.composeapp.generated.resources.check_for_update
import simpmusic.composeapp.generated.resources.checking
import simpmusic.composeapp.generated.resources.clear
import simpmusic.composeapp.generated.resources.clear_downloaded_cache
import simpmusic.composeapp.generated.resources.clear_listening_history
import simpmusic.composeapp.generated.resources.clear_listening_history_confirm
import simpmusic.composeapp.generated.resources.clear_listening_history_description
import simpmusic.composeapp.generated.resources.clear_player_cache
import simpmusic.composeapp.generated.resources.clear_thumbnail_cache
import simpmusic.composeapp.generated.resources.content
import simpmusic.composeapp.generated.resources.content_country
import simpmusic.composeapp.generated.resources.crossfade
import simpmusic.composeapp.generated.resources.crossfade_auto
import simpmusic.composeapp.generated.resources.crossfade_description
import simpmusic.composeapp.generated.resources.crossfade_dj_mode
import simpmusic.composeapp.generated.resources.crossfade_dj_mode_description
import simpmusic.composeapp.generated.resources.crossfade_duration
import simpmusic.composeapp.generated.resources.crossfade_skip_album
import simpmusic.composeapp.generated.resources.crossfade_skip_album_description
import simpmusic.composeapp.generated.resources.custom_ai_model_id
import simpmusic.composeapp.generated.resources.custom_color
import simpmusic.composeapp.generated.resources.custom_model_id_messages
import simpmusic.composeapp.generated.resources.default_models
import simpmusic.composeapp.generated.resources.description_and_licenses
import simpmusic.composeapp.generated.resources.download_quality
import simpmusic.composeapp.generated.resources.downloaded_cache
import simpmusic.composeapp.generated.resources.enable_animated_artwork
import simpmusic.composeapp.generated.resources.enable_canvas
import simpmusic.composeapp.generated.resources.enable_liquid_glass_effect
import simpmusic.composeapp.generated.resources.enable_liquid_glass_effect_description
import simpmusic.composeapp.generated.resources.enable_rich_presence
import simpmusic.composeapp.generated.resources.enable_scrobbling
import simpmusic.composeapp.generated.resources.enable_sponsor_block
import simpmusic.composeapp.generated.resources.enable_spotify_lyrics
import simpmusic.composeapp.generated.resources.equalizer
import simpmusic.composeapp.generated.resources.equalizer_description
import simpmusic.composeapp.generated.resources.gemini
import simpmusic.composeapp.generated.resources.guest
import simpmusic.composeapp.generated.resources.help_build_lyrics_database
import simpmusic.composeapp.generated.resources.help_build_lyrics_database_description
import simpmusic.composeapp.generated.resources.http
import simpmusic.composeapp.generated.resources.import_data
import simpmusic.composeapp.generated.resources.import_failed
import simpmusic.composeapp.generated.resources.import_playlists_from_other_apps
import simpmusic.composeapp.generated.resources.import_progress_songs
import simpmusic.composeapp.generated.resources.import_reading_file
import simpmusic.composeapp.generated.resources.import_result
import simpmusic.composeapp.generated.resources.import_result_skipped
import simpmusic.composeapp.generated.resources.intro_login_to_discord
import simpmusic.composeapp.generated.resources.intro_login_to_lastfm
import simpmusic.composeapp.generated.resources.intro_login_to_spotify
import simpmusic.composeapp.generated.resources.invalid
import simpmusic.composeapp.generated.resources.invalid_api_key
import simpmusic.composeapp.generated.resources.invalid_host
import simpmusic.composeapp.generated.resources.invalid_language_code
import simpmusic.composeapp.generated.resources.invalid_port
import simpmusic.composeapp.generated.resources.keep_service_alive
import simpmusic.composeapp.generated.resources.keep_service_alive_description
import simpmusic.composeapp.generated.resources.keep_your_youtube_playlist_offline
import simpmusic.composeapp.generated.resources.keep_your_youtube_playlist_offline_description
import simpmusic.composeapp.generated.resources.kill_service_on_exit
import simpmusic.composeapp.generated.resources.kill_service_on_exit_description
import simpmusic.composeapp.generated.resources.language
import simpmusic.composeapp.generated.resources.last_checked_at
import simpmusic.composeapp.generated.resources.limit_player_cache
import simpmusic.composeapp.generated.resources.log_in_to_discord
import simpmusic.composeapp.generated.resources.log_in_to_lastfm
import simpmusic.composeapp.generated.resources.log_in_to_spotify
import simpmusic.composeapp.generated.resources.log_out
import simpmusic.composeapp.generated.resources.log_out_from_discord
import simpmusic.composeapp.generated.resources.log_out_from_lastfm
import simpmusic.composeapp.generated.resources.log_out_from_spotify
import simpmusic.composeapp.generated.resources.log_out_warning
import simpmusic.composeapp.generated.resources.logged_in
import simpmusic.composeapp.generated.resources.logged_in_as
import simpmusic.composeapp.generated.resources.lrclib
import simpmusic.composeapp.generated.resources.lyrics
import simpmusic.composeapp.generated.resources.lyrics_romanization
import simpmusic.composeapp.generated.resources.lyrics_romanization_description
import simpmusic.composeapp.generated.resources.lyrics_style
import simpmusic.composeapp.generated.resources.lyrics_style_apple_music
import simpmusic.composeapp.generated.resources.lyrics_style_classic
import simpmusic.composeapp.generated.resources.main_lyrics_provider
import simpmusic.composeapp.generated.resources.manage_your_youtube_accounts
import simpmusic.composeapp.generated.resources.no_account
import simpmusic.composeapp.generated.resources.normalize_volume
import simpmusic.composeapp.generated.resources.not_available_while_casting
import simpmusic.composeapp.generated.resources.ok
import simpmusic.composeapp.generated.resources.openai
import simpmusic.composeapp.generated.resources.openai_api_compatible
import simpmusic.composeapp.generated.resources.play_explicit_content
import simpmusic.composeapp.generated.resources.play_explicit_content_description
import simpmusic.composeapp.generated.resources.play_video_for_video_track_instead_of_audio_only
import simpmusic.composeapp.generated.resources.playback
import simpmusic.composeapp.generated.resources.player_cache
import simpmusic.composeapp.generated.resources.proxy
import simpmusic.composeapp.generated.resources.proxy_description
import simpmusic.composeapp.generated.resources.proxy_host
import simpmusic.composeapp.generated.resources.proxy_host_message
import simpmusic.composeapp.generated.resources.proxy_password
import simpmusic.composeapp.generated.resources.proxy_password_message
import simpmusic.composeapp.generated.resources.proxy_port
import simpmusic.composeapp.generated.resources.proxy_port_message
import simpmusic.composeapp.generated.resources.proxy_type
import simpmusic.composeapp.generated.resources.proxy_username
import simpmusic.composeapp.generated.resources.proxy_username_message
import simpmusic.composeapp.generated.resources.quality
import simpmusic.composeapp.generated.resources.radio_audio_only
import simpmusic.composeapp.generated.resources.radio_audio_only_description
import simpmusic.composeapp.generated.resources.requires_android_12
import simpmusic.composeapp.generated.resources.restore_your_data
import simpmusic.composeapp.generated.resources.restore_your_saved_data
import simpmusic.composeapp.generated.resources.rich_presence_info
import simpmusic.composeapp.generated.resources.romanization_belarusian
import simpmusic.composeapp.generated.resources.romanization_bulgarian
import simpmusic.composeapp.generated.resources.romanization_chinese
import simpmusic.composeapp.generated.resources.romanization_hindi
import simpmusic.composeapp.generated.resources.romanization_japanese
import simpmusic.composeapp.generated.resources.romanization_japanese_dict_downloading
import simpmusic.composeapp.generated.resources.romanization_japanese_dict_failed
import simpmusic.composeapp.generated.resources.romanization_korean
import simpmusic.composeapp.generated.resources.romanization_kyrgyz
import simpmusic.composeapp.generated.resources.romanization_macedonian
import simpmusic.composeapp.generated.resources.romanization_punjabi
import simpmusic.composeapp.generated.resources.romanization_russian
import simpmusic.composeapp.generated.resources.romanization_serbian
import simpmusic.composeapp.generated.resources.romanization_ukrainian
import simpmusic.composeapp.generated.resources.save
import simpmusic.composeapp.generated.resources.save_all_your_playlist_data
import simpmusic.composeapp.generated.resources.save_last_played
import simpmusic.composeapp.generated.resources.save_last_played_track_and_queue
import simpmusic.composeapp.generated.resources.save_playback_state
import simpmusic.composeapp.generated.resources.save_shuffle_and_repeat_mode
import simpmusic.composeapp.generated.resources.scrobbling_info
import simpmusic.composeapp.generated.resources.send_back_listening_data_to_google
import simpmusic.composeapp.generated.resources.set
import simpmusic.composeapp.generated.resources.settings
import simpmusic.composeapp.generated.resources.signed_in
import simpmusic.composeapp.generated.resources.simpmusic_lyrics
import simpmusic.composeapp.generated.resources.skip_no_music_part
import simpmusic.composeapp.generated.resources.skip_silent
import simpmusic.composeapp.generated.resources.skip_sponsor_part_of_video
import simpmusic.composeapp.generated.resources.socks
import simpmusic.composeapp.generated.resources.spotify_lyrícs_info
import simpmusic.composeapp.generated.resources.storage
import simpmusic.composeapp.generated.resources.such_as_music_video_lyrics_video_podcasts_and_more
import simpmusic.composeapp.generated.resources.sync_follow_to_youtube
import simpmusic.composeapp.generated.resources.sync_follow_to_youtube_description
import simpmusic.composeapp.generated.resources.theme
import simpmusic.composeapp.generated.resources.theme_color
import simpmusic.composeapp.generated.resources.theme_color_custom
import simpmusic.composeapp.generated.resources.theme_color_default
import simpmusic.composeapp.generated.resources.theme_color_wallpaper
import simpmusic.composeapp.generated.resources.theme_mode_dark
import simpmusic.composeapp.generated.resources.theme_mode_light
import simpmusic.composeapp.generated.resources.theme_mode_system
import simpmusic.composeapp.generated.resources.third_party_libraries
import simpmusic.composeapp.generated.resources.thumbnail_cache
import simpmusic.composeapp.generated.resources.translation_language
import simpmusic.composeapp.generated.resources.translation_language_message
import simpmusic.composeapp.generated.resources.translucent_bottom_navigation_bar
import simpmusic.composeapp.generated.resources.unknown
import simpmusic.composeapp.generated.resources.upload_your_listening_history_to_youtube_music_server_it_will_make_yt_music_recommendation_system_better_working_only_if_logged_in
import simpmusic.composeapp.generated.resources.use_ai_translation
import simpmusic.composeapp.generated.resources.use_ai_translation_description
import simpmusic.composeapp.generated.resources.user_interface
import simpmusic.composeapp.generated.resources.version
import simpmusic.composeapp.generated.resources.version_format
import simpmusic.composeapp.generated.resources.video_download_quality
import simpmusic.composeapp.generated.resources.video_quality
import simpmusic.composeapp.generated.resources.warning
import simpmusic.composeapp.generated.resources.what_segments_will_be_skipped
import simpmusic.composeapp.generated.resources.you_can_see_the_content_below_the_bottom_bar
import simpmusic.composeapp.generated.resources.youtube_account
import simpmusic.composeapp.generated.resources.youtube_subtitle_language
import simpmusic.composeapp.generated.resources.youtube_subtitle_language_message
import simpmusic.composeapp.generated.resources.youtube_transcript

enum class SettingSection {
    ACCOUNTS,
    USER_INTERFACE,
    CONTENT_PREFERENCES,
    AUDIO_PLAYBACK,
    LYRICS_AI,
    STORAGE_BACKUP,
    ABOUT,
}

@Composable
fun Modifier.settingCleanLiquidGlass(
    backdrop: PlatformBackdrop,
    shape: Shape = RoundedCornerShape(22.dp),
): Modifier {
    return this.homeCleanLiquidGlass(
        backdrop = backdrop,
        shape = shape,
    )
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalCoilApi::class,
    FormatStringsInDatetimeFormats::class,
    ExperimentalCalfApi::class,
)
@Composable
fun SettingScreen(
    innerPadding: PaddingValues,
    navController: NavController,
    viewModel: SettingsViewModel = koinViewModel(),
    sharedViewModel: SharedViewModel = koinInject(),
    dataStoreManager: DataStoreManager = koinInject(),
) {
    val platformContext = LocalPlatformContext.current
    val pl = com.mohamedrejeb.calf.core.LocalPlatformContext.current
    val localDensity = LocalDensity.current
    val uriHandler = LocalUriHandler.current
    val coroutineScope = rememberCoroutineScope()

    var expandedSection by rememberSaveable { mutableStateOf<SettingSection?>(null) }
    var updateApkSize by remember { mutableStateOf(getDownloadedUpdateApkSize(platformContext)) }

    val formatter = LocalDateTime.Format { byUnicodePattern("yyyyMMddHHmmss") }
    val appName = stringResource(Res.string.app_name)

    val backupLauncher =
        fileSaverResult(
            "${appName}_${now().format(formatter)}.backup",
            "application/octet-stream",
        ) { uri ->
            uri?.let { viewModel.backup(it.toKmpUri()) }
        }

    val restoreLauncher =
        rememberFilePickerLauncher(
            type = FilePickerFileType.All,
            selectionMode = FilePickerSelectionMode.Single,
        ) { file ->
            file.firstOrNull()?.getPath(pl)?.toKmpUri()?.let {
                viewModel.restore(it)
            }
        }

    val customBackgroundUri by dataStoreManager.customBackgroundUri.collectAsStateWithLifecycle(initialValue = null)

    val customWallpaperLauncher =
        rememberFilePickerLauncher(
            type = FilePickerFileType.Image,
            selectionMode = FilePickerSelectionMode.Single,
        ) { files ->
            files.firstOrNull()?.let { file ->
                coroutineScope.launch(Dispatchers.IO) {
                    try {
                        val bytes = file.readByteArray(pl)
                        val baseDir = File(System.getProperty("java.io.tmpdir") ?: ".").parentFile ?: File(".")
                        val filesDir = File(baseDir, "files").apply { if (!exists()) mkdirs() }

                        val oldPath = customBackgroundUri
                        if (!oldPath.isNullOrEmpty()) {
                            try { File(oldPath).delete() } catch (_: Exception) {}
                        }

                        val newWallpaperFile = File(filesDir, "custom_wallpaper_${System.currentTimeMillis()}.jpg")
                        FileOutputStream(newWallpaperFile).use { out ->
                            out.write(bytes)
                        }
                        dataStoreManager.setCustomBackgroundUri(newWallpaperFile.absolutePath)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }

    val importViewModel: ImportViewModel = koinViewModel()
    val importState by importViewModel.importState.collectAsStateWithLifecycle()
    val spotifyImportState by importViewModel.spotifyImportState.collectAsStateWithLifecycle()
    var showSpotifyImportDialog by rememberSaveable { mutableStateOf(false) }

    val importLauncher =
        rememberFilePickerLauncher(
            type = FilePickerFileType.All,
            selectionMode = FilePickerSelectionMode.Single,
        ) { file ->
            file.firstOrNull()?.let {
                importViewModel.import(it, pl)
            }
        }

    val enableTranslucentNavBar by remember { viewModel.translucentBottomBar.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val language by viewModel.language.collectAsStateWithLifecycle()
    val location by viewModel.location.collectAsStateWithLifecycle()
    val quality by viewModel.quality.collectAsStateWithLifecycle()
    val downloadQuality by viewModel.downloadQuality.collectAsStateWithLifecycle()
    val autoDownloadLikedSongs by viewModel.autoDownloadLikedSongs.collectAsStateWithLifecycle()
    val videoDownloadQuality by viewModel.videoDownloadQuality.collectAsStateWithLifecycle()
    val keepYoutubePlaylistOffline by viewModel.keepYouTubePlaylistOffline.collectAsStateWithLifecycle()
    val localTrackingEnabled by viewModel.localTrackingEnabled.collectAsStateWithLifecycle(initialValue = false)
    val playVideo by remember { viewModel.playVideoInsteadOfAudio.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val radioAudioOnly by remember { viewModel.radioAudioOnly.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val videoQuality by viewModel.videoQuality.collectAsStateWithLifecycle()
    val sendData by remember { viewModel.sendBackToGoogle.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val normalizeVolume by remember { viewModel.normalizeVolume.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val skipSilent by remember { viewModel.skipSilent.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val savePlaybackState by remember { viewModel.savedPlaybackState.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val saveLastPlayed by remember { viewModel.saveRecentSongAndQueue.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val killServiceOnExit by remember { viewModel.killServiceOnExit.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = true)
    val mainLyricsProvider by viewModel.mainLyricsProvider.collectAsStateWithLifecycle()
    val youtubeSubtitleLanguage by viewModel.youtubeSubtitleLanguage.collectAsStateWithLifecycle()
    val spotifyLoggedIn by viewModel.spotifyLogIn.collectAsStateWithLifecycle()
    val spotifyLyrics by viewModel.spotifyLyrics.collectAsStateWithLifecycle()
    val spotifyCanvas by viewModel.spotifyCanvas.collectAsStateWithLifecycle()
    val amAnimatedArtwork by viewModel.amAnimatedArtwork.collectAsStateWithLifecycle()
    val enableSponsorBlock by remember { viewModel.sponsorBlockEnabled.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val skipSegments by viewModel.sponsorBlockCategories.collectAsStateWithLifecycle()
    val playerCache by viewModel.cacheSize.collectAsStateWithLifecycle()
    val downloadedCache by viewModel.downloadedCacheSize.collectAsStateWithLifecycle()
    val thumbnailCache by viewModel.thumbCacheSize.collectAsStateWithLifecycle()
    val limitPlayerCache by viewModel.playerCacheLimit.collectAsStateWithLifecycle()
    val lastCheckUpdate by viewModel.lastCheckForUpdate.collectAsStateWithLifecycle()
    val explicitContentEnabled by viewModel.explicitContentEnabled.collectAsStateWithLifecycle()
    val usingProxy by viewModel.usingProxy.collectAsStateWithLifecycle()
    val proxyType by viewModel.proxyType.collectAsStateWithLifecycle()
    val proxyHost by viewModel.proxyHost.collectAsStateWithLifecycle()
    val proxyPort by viewModel.proxyPort.collectAsStateWithLifecycle()
    val proxyUsername by viewModel.proxyUsername.collectAsStateWithLifecycle()
    val proxyPassword by viewModel.proxyPassword.collectAsStateWithLifecycle()
    val autoCheckUpdate by viewModel.autoCheckUpdate.collectAsStateWithLifecycle()
    val aiProvider by viewModel.aiProvider.collectAsStateWithLifecycle()
    val isHasApiKey by viewModel.isHasApiKey.collectAsStateWithLifecycle()
    val useAITranslation by viewModel.useAITranslation.collectAsStateWithLifecycle()
    val translationLanguage by viewModel.translationLanguage.collectAsStateWithLifecycle()
    val customModelId by viewModel.customModelId.collectAsStateWithLifecycle()
    val helpBuildLyricsDatabase by viewModel.helpBuildLyricsDatabase.collectAsStateWithLifecycle()
    val backupDownloaded by viewModel.backupDownloaded.collectAsStateWithLifecycle()
    val autoBackupEnabled by viewModel.autoBackupEnabled.collectAsStateWithLifecycle()
    val enableLiquidGlass by viewModel.enableLiquidGlass.collectAsStateWithLifecycle()
    val themeMode by sharedViewModel.getThemeMode().collectAsStateWithLifecycle(DataStoreManager.THEME_MODE_DARK)
    val textSize by sharedViewModel.getTextSize().collectAsStateWithLifecycle(DataStoreManager.TEXT_SIZE_DEFAULT)

    // --- Batch Step 4: New Feature States ---
    val mobileDataQuality by sharedViewModel.getMobileDataQuality().collectAsStateWithLifecycle(QUALITY.items[0].toString())
    val mobileDataVideoQuality by sharedViewModel.getMobileDataVideoQuality().collectAsStateWithLifecycle("360p")
    val smallerArtworkOnMobileData by remember { sharedViewModel.getSmallerArtworkOnMobileData().map { it == TRUE } }.collectAsStateWithLifecycle(false)
    val lyricsProviderOrder by sharedViewModel.getLyricsProviderOrder().collectAsStateWithLifecycle(DataStoreManager.DEFAULT_LYRICS_ORDER)
    val preferWordByWordLyrics by remember { sharedViewModel.getPreferWordByWordLyrics().map { it == TRUE } }.collectAsStateWithLifecycle(false)
    val chorusEnabled by remember { sharedViewModel.getChorusEnabled().map { it == TRUE } }.collectAsStateWithLifecycle(false)
    val flangerEnabled by remember { sharedViewModel.getFlangerEnabled().map { it == TRUE } }.collectAsStateWithLifecycle(false)
    val distortionEnabled by remember { sharedViewModel.getDistortionEnabled().map { it == TRUE } }.collectAsStateWithLifecycle(false)
    val headphoneCrossfeedEnabled by remember { sharedViewModel.getHeadphoneCrossfeedEnabled().map { it == TRUE } }.collectAsStateWithLifecycle(false)
    val nightModeEnabled by remember { sharedViewModel.getNightModeEnabled().map { it == TRUE } }.collectAsStateWithLifecycle(false)
    val monoAudioEnabled by remember { sharedViewModel.getMonoAudioEnabled().map { it == TRUE } }.collectAsStateWithLifecycle(false)
    val audioBalance by sharedViewModel.getAudioBalance().collectAsStateWithLifecycle(0f)
    val skipDislikedSongs by remember { sharedViewModel.getSkipDislikedSongs().map { it == TRUE } }.collectAsStateWithLifecycle(false)
    val pauseWhenMuted by remember { sharedViewModel.getPauseWhenMuted().map { it == TRUE } }.collectAsStateWithLifecycle(false)
    val resumeLongTracks by remember { sharedViewModel.getResumeLongTracks().map { it == TRUE } }.collectAsStateWithLifecycle(true)
    val secureDnsProvider by sharedViewModel.getSecureDnsProvider().collectAsStateWithLifecycle(DataStoreManager.SECURE_DNS_OFF)
    val customSecureDnsUrl by sharedViewModel.getCustomSecureDnsUrl().collectAsStateWithLifecycle("")
    val downloadedMusicOnly by remember { sharedViewModel.getDownloadedMusicOnly().map { it == TRUE } }.collectAsStateWithLifecycle(false)
    val autoDownloadPlaylistNewTracks by remember { sharedViewModel.getAutoDownloadPlaylistNewTracks().map { it == TRUE } }.collectAsStateWithLifecycle(false)

    val themeColorSource by sharedViewModel.getThemeColorSource().collectAsStateWithLifecycle(DataStoreManager.THEME_COLOR_DEFAULT)
    val customThemeColorHex by sharedViewModel.getCustomThemeColor().collectAsStateWithLifecycle(DataStoreManager.DEFAULT_THEME_COLOR_HEX)
    val lyricsStyle by sharedViewModel.getLyricsStyle().collectAsStateWithLifecycle(DataStoreManager.LYRICS_STYLE_CLASSIC)
    val romanizationStored by sharedViewModel.getRomanizationLanguages().collectAsStateWithLifecycle("")
    val japaneseDictionaryState by viewModel.japaneseDictionaryState.collectAsStateWithLifecycle()
    var showColorPickerDialog by rememberSaveable { mutableStateOf(false) }
    val discordLoggedIn by viewModel.discordLoggedIn.collectAsStateWithLifecycle()
    val loggedIn by viewModel.loggedIn.collectAsStateWithLifecycle()
    val syncFollowToYouTube by viewModel.syncFollowToYouTube.collectAsStateWithLifecycle()
    val equalizerEnabled by viewModel.equalizerEnabled.collectAsStateWithLifecycle()
    val delayEnabled by viewModel.delayEnabled.collectAsStateWithLifecycle()
    val reverbEnabled by viewModel.reverbEnabled.collectAsStateWithLifecycle()
    val lastfmLoggedIn by viewModel.lastfmLoggedIn.collectAsStateWithLifecycle()
    val lastfmUsername by viewModel.lastfmUsername.collectAsStateWithLifecycle()
    val lastfmScrobbleEnabled by viewModel.lastfmScrobbleEnabled.collectAsStateWithLifecycle()
    val richPresenceEnabled by viewModel.richPresenceEnabled.collectAsStateWithLifecycle()
    val keepServiceAlive by viewModel.keepServiceAlive.collectAsStateWithLifecycle()

    val crossfadeEnabled by viewModel.crossfadeEnabled.collectAsStateWithLifecycle()
    val crossfadeDuration by viewModel.crossfadeDuration.collectAsStateWithLifecycle()
    val crossfadeDjMode by viewModel.crossfadeDjMode.collectAsStateWithLifecycle()
    val crossfadeSkipAlbum by viewModel.crossfadeSkipAlbum.collectAsStateWithLifecycle()
    val castState by viewModel.castState.collectAsStateWithLifecycle()
    val isCheckingUpdate by sharedViewModel.isCheckingUpdate.collectAsStateWithLifecycle()

    val backdrop = rememberBackdrop(Color.Transparent)
    var topAppBarHeightPx by rememberSaveable { mutableIntStateOf(0) }
    var manualCheckedTime by rememberSaveable { mutableStateOf<Long?>(null) }

    val checkForUpdateSubtitle by remember {
        derivedStateOf {
            if (isCheckingUpdate) {
                return@derivedStateOf runBlocking { getString(Res.string.checking) }
            } else {
                val lastCheckLong =
                    manualCheckedTime
                        ?: lastCheckUpdate?.toLong()?.takeIf { it > 0L }
                        ?: System.currentTimeMillis()

                return@derivedStateOf runBlocking {
                    getString(
                        Res.string.last_checked_at,
                        DateTimeFormatter
                            .ofPattern("yyyy-MM-dd HH:mm:ss")
                            .withZone(ZoneId.systemDefault())
                            .format(Instant.ofEpochMilli(lastCheckLong)),
                    )
                }
            }
        }
    }
    var showYouTubeAccountDialog by rememberSaveable { mutableStateOf(false) }
    var showThirdPartyLibraries by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(true) {
        viewModel.getAllGoogleAccount()
        viewModel.getData()
        viewModel.getThumbCacheSize(platformContext)
        updateApkSize = getDownloadedUpdateApkSize(platformContext)
    }

    val settingListState = rememberLazyListState()

    var isSearchActive by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val sectionIndexMap = remember {
        mapOf(
            SettingSection.ACCOUNTS to 1,
            SettingSection.USER_INTERFACE to 2,
            SettingSection.CONTENT_PREFERENCES to 3,
            SettingSection.AUDIO_PLAYBACK to 4,
            SettingSection.LYRICS_AI to 5,
            SettingSection.STORAGE_BACKUP to 6,
            SettingSection.ABOUT to 7,
        )
    }

    val searchableSettings = remember {
        listOf(
            Triple("YouTube Account", "Accounts & Linked Services", SettingSection.ACCOUNTS),
            Triple("Sync Follow with YouTube", "Accounts & Linked Services", SettingSection.ACCOUNTS),
            Triple("Send back listening data to Google", "Accounts & Linked Services", SettingSection.ACCOUNTS),
            Triple("Spotify Login / Lyrics / Canvas", "Accounts & Linked Services", SettingSection.ACCOUNTS),
            Triple("Animated Artwork", "Accounts & Linked Services", SettingSection.ACCOUNTS),
            Triple("Discord Rich Presence", "Accounts & Linked Services", SettingSection.ACCOUNTS),
            Triple("Last.fm Scrobbling", "Accounts & Linked Services", SettingSection.ACCOUNTS),

            Triple("Theme (Dark / Light / System)", "Interface", SettingSection.USER_INTERFACE),
            Triple("Text size", "Interface", SettingSection.USER_INTERFACE),
            Triple("Lyrics style", "Interface", SettingSection.USER_INTERFACE),
            Triple("Theme color / Custom color", "Interface", SettingSection.USER_INTERFACE),
            Triple("Custom Wallpaper", "Interface", SettingSection.USER_INTERFACE),
            Triple("Translucent bottom navigation bar", "Interface", SettingSection.USER_INTERFACE),
            Triple("Liquid glass effect", "Interface", SettingSection.USER_INTERFACE),

            Triple("Language", "Content", SettingSection.CONTENT_PREFERENCES),
            Triple("Content Country (India / US)", "Content", SettingSection.CONTENT_PREFERENCES),
            Triple("Audio Quality / Download Quality", "Content", SettingSection.CONTENT_PREFERENCES),
            Triple("Video Quality", "Content", SettingSection.CONTENT_PREFERENCES),
            Triple("Auto download liked songs", "Content", SettingSection.CONTENT_PREFERENCES),
            Triple("Mobile Data Audio & Video Quality", "Content", SettingSection.CONTENT_PREFERENCES),
            Triple("Downloaded Music Only", "Content", SettingSection.CONTENT_PREFERENCES),
            Triple("Secure DNS (DoH)", "Content", SettingSection.CONTENT_PREFERENCES),
            Triple("Radio audio only", "Content", SettingSection.CONTENT_PREFERENCES),
            Triple("Play explicit content", "Content", SettingSection.CONTENT_PREFERENCES),
            Triple("SponsorBlock", "Content", SettingSection.CONTENT_PREFERENCES),
            Triple("Proxy", "Content", SettingSection.CONTENT_PREFERENCES),

            Triple("Normalize Volume", "Playback", SettingSection.AUDIO_PLAYBACK),
            Triple("Skip Silent", "Playback", SettingSection.AUDIO_PLAYBACK),
            Triple("Equalizer", "Playback", SettingSection.AUDIO_PLAYBACK),
            Triple("Delay & Reverb", "Playback", SettingSection.AUDIO_PLAYBACK),
            Triple("Chorus / Flanger / Distortion", "Playback", SettingSection.AUDIO_PLAYBACK),
            Triple("Headphone Crossfeed", "Playback", SettingSection.AUDIO_PLAYBACK),
            Triple("Night Mode / Mono Audio", "Playback", SettingSection.AUDIO_PLAYBACK),
            Triple("Audio Balance (L/R)", "Playback", SettingSection.AUDIO_PLAYBACK),
            Triple("Skip Disliked Songs", "Playback", SettingSection.AUDIO_PLAYBACK),
            Triple("Crossfade / DJ Mode", "Playback", SettingSection.AUDIO_PLAYBACK),
            Triple("Save Playback State / Last Played", "Playback", SettingSection.AUDIO_PLAYBACK),
            Triple("Kill service on exit / Keep alive", "Playback", SettingSection.AUDIO_PLAYBACK),

            Triple("Main Lyrics Provider", "Lyrics & AI", SettingSection.LYRICS_AI),
            Triple("Lyrics Provider Priority", "Lyrics & AI", SettingSection.LYRICS_AI),
            Triple("Prefer Word-by-Word Lyrics", "Lyrics & AI", SettingSection.LYRICS_AI),
            Triple("Lyrics Romanization", "Lyrics & AI", SettingSection.LYRICS_AI),
            Triple("Translation Language", "Lyrics & AI", SettingSection.LYRICS_AI),
            Triple("AI Provider / API Key / Model ID", "Lyrics & AI", SettingSection.LYRICS_AI),
            Triple("Use AI Lyric Translation", "Lyrics & AI", SettingSection.LYRICS_AI),

            Triple("Player Cache / Downloaded Cache", "Storage & Backup", SettingSection.STORAGE_BACKUP),
            Triple("Thumbnail Cache / Limit Cache", "Storage & Backup", SettingSection.STORAGE_BACKUP),
            Triple("Auto Backup / Backup / Restore", "Storage & Backup", SettingSection.STORAGE_BACKUP),
            Triple("Import playlists / Spotify Playlist", "Storage & Backup", SettingSection.STORAGE_BACKUP),
            Triple("Clear listening history", "Storage & Backup", SettingSection.STORAGE_BACKUP),

            Triple("Version", "About us", SettingSection.ABOUT),
            Triple("Check for update", "About us", SettingSection.ABOUT),
            Triple("Source Code / Supported Links", "About us", SettingSection.ABOUT),
            Triple("Clear Downloaded Update", "About us", SettingSection.ABOUT),
            Triple("Third party libraries", "About us", SettingSection.ABOUT),
        )
    }

    val filteredSearchResults by remember(searchQuery) {
        derivedStateOf {
            if (searchQuery.isBlank()) {
                emptyList()
            } else {
                searchableSettings.filter {
                    it.first.contains(searchQuery, ignoreCase = true) ||
                        it.second.contains(searchQuery, ignoreCase = true)
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF030508))
    ) {
        key(customBackgroundUri) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop)
            ) {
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
                            ImageRequest.Builder(platformContext)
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

        val calculatedHeaderSpacerHeight = if (topAppBarHeightPx > 0) {
            with(localDensity) { topAppBarHeightPx.toDp() + 14.dp }
        } else {
            96.dp
        }

        LazyColumn(
            state = settingListState,
            contentPadding = PaddingValues(bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
        ) {
            item {
                Spacer(
                    modifier = Modifier
                        .statusBarsPadding()
                        .height(calculatedHeaderSpacerHeight)
                )
            }

            item(key = "accounts_section") {
                val isExpanded = expandedSection == SettingSection.ACCOUNTS
                ExpandableSettingGroupCard(
                    title = "Accounts & Linked Services",
                    isExpanded = isExpanded,
                    backdrop = backdrop,
                    onToggle = {
                        expandedSection = if (isExpanded) null else SettingSection.ACCOUNTS
                    },
                ) {
                    SettingItem(
                        title = stringResource(Res.string.youtube_account),
                        subtitle = stringResource(Res.string.manage_your_youtube_accounts),
                        onClick = {
                            viewModel.getAllGoogleAccount()
                            showYouTubeAccountDialog = true
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.sync_follow_to_youtube),
                        subtitle = stringResource(Res.string.sync_follow_to_youtube_description),
                        smallSubtitle = true,
                        switch = (syncFollowToYouTube to { viewModel.setSyncFollowToYouTube(it) }),
                        isEnable = loggedIn == DataStoreManager.TRUE,
                    )
                    SettingItem(
                        title = stringResource(Res.string.send_back_listening_data_to_google),
                        subtitle = stringResource(Res.string.upload_your_listening_history_to_youtube_music_server_it_will_make_yt_music_recommendation_system_better_working_only_if_logged_in),
                        smallSubtitle = true,
                        switch = (sendData to { viewModel.setSendBackToGoogle(it) }),
                    )

                    SettingItem(
                        title = if (spotifyLoggedIn) stringResource(Res.string.log_out_from_spotify) else stringResource(Res.string.log_in_to_spotify),
                        subtitle = if (spotifyLoggedIn) stringResource(Res.string.logged_in) else stringResource(Res.string.intro_login_to_spotify),
                        onClick = {
                            if (spotifyLoggedIn) {
                                viewModel.confirmLogOut(confirmLabel = runBlocking { getString(Res.string.log_out_from_spotify) }) { viewModel.setSpotifyLogIn(false) }
                            } else {
                                navController.navigate(SpotifyLoginDestination)
                            }
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.enable_spotify_lyrics),
                        subtitle = stringResource(Res.string.spotify_lyrícs_info),
                        switch = (spotifyLyrics to { viewModel.setSpotifyLyrics(it) }),
                        isEnable = spotifyLoggedIn,
                    )
                    SettingItem(
                        title = stringResource(Res.string.enable_canvas),
                        subtitle = stringResource(Res.string.canvas_info),
                        switch = (spotifyCanvas to { viewModel.setSpotifyCanvas(it) }),
                        isEnable = spotifyLoggedIn,
                    )
                    SettingItem(
                        title = stringResource(Res.string.enable_animated_artwork),
                        subtitle = stringResource(Res.string.animated_artwork_info),
                        switch = (amAnimatedArtwork to { viewModel.setAMAnimatedArtwork(it) }),
                    )

                    SettingItem(
                        title = if (discordLoggedIn) stringResource(Res.string.log_out_from_discord) else stringResource(Res.string.log_in_to_discord),
                        subtitle = if (discordLoggedIn) stringResource(Res.string.logged_in) else stringResource(Res.string.intro_login_to_discord),
                        onClick = {
                            if (discordLoggedIn) {
                                viewModel.confirmLogOut(confirmLabel = runBlocking { getString(Res.string.log_out_from_discord) }) { viewModel.logOutDiscord() }
                            } else {
                                navController.navigate(DiscordLoginDestination)
                            }
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.enable_rich_presence),
                        subtitle = stringResource(Res.string.rich_presence_info),
                        switch = (richPresenceEnabled to { viewModel.setDiscordRichPresenceEnabled(it) }),
                        isEnable = discordLoggedIn,
                    )

                    if (viewModel.lastfmAvailable) {
                        SettingItem(
                            title = if (lastfmLoggedIn) stringResource(Res.string.log_out_from_lastfm) else stringResource(Res.string.log_in_to_lastfm),
                            subtitle = if (lastfmLoggedIn) stringResource(Res.string.logged_in_as, lastfmUsername) else stringResource(Res.string.intro_login_to_lastfm),
                            onClick = {
                                if (lastfmLoggedIn) {
                                    viewModel.confirmLogOut(confirmLabel = runBlocking { getString(Res.string.log_out_from_lastfm) }) { viewModel.logOutLastfm() }
                                } else {
                                    navController.navigate(LastfmLoginDestination)
                                }
                            },
                        )
                        SettingItem(
                            title = stringResource(Res.string.enable_scrobbling),
                            subtitle = stringResource(Res.string.scrobbling_info),
                            switch = (lastfmScrobbleEnabled to { viewModel.setLastfmScrobbleEnabled(it) }),
                            isEnable = lastfmLoggedIn,
                        )
                    }
                }
            }

            item(key = "user_interface") {
                val isExpanded = expandedSection == SettingSection.USER_INTERFACE
                ExpandableSettingGroupCard(
                    title = stringResource(Res.string.user_interface),
                    isExpanded = isExpanded,
                    backdrop = backdrop,
                    onToggle = {
                        expandedSection = if (isExpanded) null else SettingSection.USER_INTERFACE
                    },
                ) {
                    val themeModeLabels =
                        listOf(
                            DataStoreManager.THEME_MODE_SYSTEM to stringResource(Res.string.theme_mode_system),
                            DataStoreManager.THEME_MODE_DARK to stringResource(Res.string.theme_mode_dark),
                            DataStoreManager.THEME_MODE_LIGHT to stringResource(Res.string.theme_mode_light),
                        )
                    SettingItem(
                        title = stringResource(Res.string.theme),
                        subtitle = themeModeLabels.firstOrNull { it.first == themeMode }?.second ?: "",
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = runBlocking { getString(Res.string.theme) },
                                    selectOne =
                                        SettingAlertState.SelectData(
                                            listSelect = themeModeLabels.map { (it.first == themeMode) to it.second },
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.change) } to { state ->
                                            val selected = state.selectOne?.getSelected()
                                            themeModeLabels.firstOrNull { it.second == selected }?.first?.let {
                                                sharedViewModel.setThemeMode(it)
                                            }
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    val textSizeLabels =
                        listOf(
                            DataStoreManager.TEXT_SIZE_SMALL to "Small",
                            DataStoreManager.TEXT_SIZE_DEFAULT to "Default",
                            DataStoreManager.TEXT_SIZE_LARGE to "Large",
                        )
                    SettingItem(
                        title = "Text size",
                        subtitle = textSizeLabels.firstOrNull { it.first == textSize }?.second ?: "Default",
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = "Text size",
                                    selectOne =
                                        SettingAlertState.SelectData(
                                            listSelect = textSizeLabels.map { (it.first == textSize) to it.second },
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.change) } to { state ->
                                            val selected = state.selectOne?.getSelected()
                                            textSizeLabels.firstOrNull { it.second == selected }?.first?.let {
                                                sharedViewModel.setTextSize(it)
                                            }
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    val requiresAndroid12 = " (" + stringResource(Res.string.requires_android_12) + ")"
                    if (isLyricsBlurSupported()) {
                        val lyricsStyleLabels =
                            listOf(
                                DataStoreManager.LYRICS_STYLE_CLASSIC to stringResource(Res.string.lyrics_style_classic),
                                DataStoreManager.LYRICS_STYLE_APPLE_MUSIC to stringResource(Res.string.lyrics_style_apple_music) + requiresAndroid12,
                            )
                        SettingItem(
                            title = stringResource(Res.string.lyrics_style),
                            subtitle = lyricsStyleLabels.firstOrNull { it.first == lyricsStyle }?.second ?: "",
                            onClick = {
                                viewModel.setAlertData(
                                    SettingAlertState(
                                        title = runBlocking { getString(Res.string.lyrics_style) },
                                        selectOne =
                                            SettingAlertState.SelectData(
                                                listSelect = lyricsStyleLabels.map { (it.first == lyricsStyle) to it.second },
                                            ),
                                        confirm =
                                            runBlocking { getString(Res.string.change) } to { state ->
                                                val selected = state.selectOne?.getSelected()
                                                lyricsStyleLabels.firstOrNull { it.second == selected }?.first?.let {
                                                    sharedViewModel.setLyricsStyle(it)
                                                }
                                            },
                                        dismiss = runBlocking { getString(Res.string.cancel) },
                                    ),
                                )
                            },
                        )
                    }

                    val colorSourceLabels =
                        buildList {
                            add(DataStoreManager.THEME_COLOR_DEFAULT to stringResource(Res.string.theme_color_default))
                            if (isWallpaperDynamicColorSupported()) {
                                add(DataStoreManager.THEME_COLOR_WALLPAPER to stringResource(Res.string.theme_color_wallpaper))
                            }
                            add(DataStoreManager.THEME_COLOR_CUSTOM to stringResource(Res.string.theme_color_custom))
                        }
                    SettingItem(
                        title = stringResource(Res.string.theme_color),
                        subtitle = colorSourceLabels.firstOrNull { it.first == themeColorSource }?.second ?: "",
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = runBlocking { getString(Res.string.theme_color) },
                                    selectOne =
                                        SettingAlertState.SelectData(
                                            listSelect = colorSourceLabels.map { (it.first == themeColorSource) to it.second },
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.change) } to { state ->
                                            val selected = state.selectOne?.getSelected()
                                            colorSourceLabels.firstOrNull { it.second == selected }?.first?.let {
                                                sharedViewModel.setThemeColorSource(it)
                                                if (it == DataStoreManager.THEME_COLOR_CUSTOM) {
                                                    showColorPickerDialog = true
                                                }
                                            }
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    if (themeColorSource == DataStoreManager.THEME_COLOR_CUSTOM) {
                        SettingItem(
                            title = stringResource(Res.string.custom_color),
                            subtitle = "#${customThemeColorHex.takeLast(6)}",
                            smallSubtitle = true,
                            onClick = { showColorPickerDialog = true },
                        )
                    }

                    SettingItem(
                        title = "Custom Wallpaper",
                        subtitle = if (customBackgroundUri != null) "Custom wallpaper active (Tap to change)" else "None (Using default ambient glow)",
                        smallSubtitle = true,
                        onClick = {
                            coroutineScope.launch { customWallpaperLauncher.launch() }
                        },
                    )

                    if (customBackgroundUri != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(
                                    model = ImageRequest.Builder(platformContext)
                                        .data(File(customBackgroundUri!!))
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Wallpaper Preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp)),
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = "Active Wallpaper",
                                    style = typo().bodySmall,
                                    color = Color.White.copy(alpha = 0.8f),
                                )
                            }

                            TextButton(
                                onClick = {
                                    coroutineScope.launch(Dispatchers.IO) {
                                        try {
                                            customBackgroundUri?.let { path ->
                                                val file = File(path)
                                                if (file.exists()) {
                                                    file.delete()
                                                }
                                            }
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }
                                        dataStoreManager.setCustomBackgroundUri(null)
                                    }
                                },
                            ) {
                                Text(
                                    text = "Reset Default",
                                    color = MaterialTheme.colorScheme.error,
                                    style = typo().labelMedium,
                                )
                            }
                        }
                    }

                    SettingItem(
                        title = stringResource(Res.string.translucent_bottom_navigation_bar),
                        subtitle = stringResource(Res.string.you_can_see_the_content_below_the_bottom_bar),
                        smallSubtitle = true,
                        switch = (enableTranslucentNavBar to { viewModel.setTranslucentBottomBar(it) }),
                    )
                    SettingItem(
                        title = stringResource(Res.string.enable_liquid_glass_effect),
                        subtitle = stringResource(Res.string.enable_liquid_glass_effect_description),
                        smallSubtitle = true,
                        switch = (enableLiquidGlass to { viewModel.setEnableLiquidGlass(it) }),
                    )
                }
            }

            item(key = "content_preferences") {
                val isExpanded = expandedSection == SettingSection.CONTENT_PREFERENCES
                ExpandableSettingGroupCard(
                    title = stringResource(Res.string.content),
                    isExpanded = isExpanded,
                    backdrop = backdrop,
                    onToggle = {
                        expandedSection = if (isExpanded) null else SettingSection.CONTENT_PREFERENCES
                    },
                ) {
                    SettingItem(
                        title = stringResource(Res.string.language),
                        subtitle = SUPPORTED_LANGUAGE.getLanguageFromCode(language ?: "en-US"),
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = runBlocking { getString(Res.string.language) },
                                    selectOne =
                                        SettingAlertState.SelectData(
                                            listSelect =
                                                SUPPORTED_LANGUAGE.items.map {
                                                    (it.toString() == SUPPORTED_LANGUAGE.getLanguageFromCode(language ?: "en-US")) to it.toString()
                                                },
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.change) } to { state ->
                                            val code = SUPPORTED_LANGUAGE.getCodeFromLanguage(state.selectOne?.getSelected() ?: "English")
                                            viewModel.setBasicAlertData(
                                                SettingBasicAlertState(
                                                    title = runBlocking { getString(Res.string.warning) },
                                                    message = runBlocking { getString(Res.string.change_language_warning) },
                                                    confirm =
                                                        runBlocking { getString(Res.string.change) } to {
                                                            sharedViewModel.activityRecreate()
                                                            viewModel.setBasicAlertData(null)
                                                            viewModel.changeLanguage(code)
                                                        },
                                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                                ),
                                            )
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.content_country),
                        subtitle = location ?: "",
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = runBlocking { getString(Res.string.content_country) },
                                    selectOne =
                                        SettingAlertState.SelectData(
                                            listSelect =
                                                SUPPORTED_LOCATION.items.map { item ->
                                                    (item.toString() == location) to item.toString()
                                                },
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.change) } to { state ->
                                            viewModel.changeLocation(state.selectOne?.getSelected() ?: "IN")
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.quality),
                        subtitle = quality ?: "",
                        smallSubtitle = true,
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = runBlocking { getString(Res.string.quality) },
                                    selectOne =
                                        SettingAlertState.SelectData(
                                            listSelect =
                                                QUALITY.items.map { item ->
                                                    (item.toString() == quality) to item.toString()
                                                },
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.change) } to { state ->
                                            viewModel.changeQuality(state.selectOne?.getSelected())
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.download_quality),
                        subtitle = downloadQuality ?: "",
                        smallSubtitle = true,
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = runBlocking { getString(Res.string.download_quality) },
                                    selectOne =
                                        SettingAlertState.SelectData(
                                            listSelect =
                                                QUALITY.items.map { item ->
                                                    (item.toString() == downloadQuality) to item.toString()
                                                },
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.change) } to { state ->
                                            state.selectOne?.getSelected()?.let { viewModel.setDownloadQuality(it) }
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.video_quality),
                        subtitle = videoQuality ?: "",
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = runBlocking { getString(Res.string.video_quality) },
                                    selectOne =
                                        SettingAlertState.SelectData(
                                            listSelect =
                                                VIDEO_QUALITY.items.map { item ->
                                                    (item.toString() == videoQuality) to item.toString()
                                                },
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.change) } to { state ->
                                            viewModel.changeVideoQuality(state.selectOne?.getSelected() ?: "")
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.video_download_quality),
                        subtitle = videoDownloadQuality ?: "",
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = runBlocking { getString(Res.string.video_download_quality) },
                                    selectOne =
                                        SettingAlertState.SelectData(
                                            listSelect =
                                                VIDEO_QUALITY.items.map { item ->
                                                    (item.toString() == videoDownloadQuality) to item.toString()
                                                },
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.change) } to { state ->
                                            viewModel.setVideoDownloadQuality(state.selectOne?.getSelected() ?: "")
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.auto_download_liked_songs),
                        subtitle = stringResource(Res.string.auto_download_liked_songs_description),
                        smallSubtitle = true,
                        switch = (autoDownloadLikedSongs to { viewModel.setAutoDownloadLikedSongs(it) }),
                    )
                    SettingItem(
                        title = "Mobile Data Audio Quality",
                        subtitle = mobileDataQuality,
                        smallSubtitle = true,
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = "Mobile Data Audio Quality",
                                    selectOne =
                                        SettingAlertState.SelectData(
                                            listSelect = QUALITY.items.map { (it.toString() == mobileDataQuality) to it.toString() },
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.change) } to { state ->
                                            state.selectOne?.getSelected()?.let { sharedViewModel.setMobileDataQuality(it) }
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = "Mobile Data Video Quality",
                        subtitle = mobileDataVideoQuality,
                        smallSubtitle = true,
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = "Mobile Data Video Quality",
                                    selectOne =
                                        SettingAlertState.SelectData(
                                            listSelect = VIDEO_QUALITY.items.map { (it.toString() == mobileDataVideoQuality) to it.toString() },
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.change) } to { state ->
                                            state.selectOne?.getSelected()?.let { sharedViewModel.setMobileDataVideoQuality(it) }
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = "Smaller Artwork on Mobile Data",
                        subtitle = "Save data by loading lower-res album covers on cellular",
                        smallSubtitle = true,
                        switch = (smallerArtworkOnMobileData to { sharedViewModel.setSmallerArtworkOnMobileData(it) }),
                    )
                    SettingItem(
                        title = "Downloaded Music Only",
                        subtitle = "Restrict playback and browsing to offline downloaded tracks",
                        smallSubtitle = true,
                        switch = (downloadedMusicOnly to { sharedViewModel.setDownloadedMusicOnly(it) }),
                    )
                    SettingItem(
                        title = "Auto-download New Playlist Tracks",
                        subtitle = "Automatically download new songs added to downloaded playlists",
                        smallSubtitle = true,
                        switch = (autoDownloadPlaylistNewTracks to { sharedViewModel.setAutoDownloadPlaylistNewTracks(it) }),
                    )
                    val dnsOptions =
                        listOf(
                            DataStoreManager.SECURE_DNS_OFF to "Off (System Default)",
                            DataStoreManager.SECURE_DNS_CLOUDFLARE to "Cloudflare (1.1.1.1)",
                            DataStoreManager.SECURE_DNS_GOOGLE to "Google (8.8.8.8)",
                            DataStoreManager.SECURE_DNS_ADGUARD to "AdGuard DNS",
                            DataStoreManager.SECURE_DNS_CUSTOM to "Custom DoH URL",
                        )
                    SettingItem(
                        title = "Secure DNS (DoH)",
                        subtitle = dnsOptions.firstOrNull { it.first == secureDnsProvider }?.second ?: "Off",
                        smallSubtitle = true,
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = "Secure DNS (DoH)",
                                    selectOne =
                                        SettingAlertState.SelectData(
                                            listSelect = dnsOptions.map { (it.first == secureDnsProvider) to it.second },
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.change) } to { state ->
                                            val selected = state.selectOne?.getSelected()
                                            dnsOptions.firstOrNull { it.second == selected }?.first?.let {
                                                sharedViewModel.setSecureDnsProvider(it)
                                            }
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    if (secureDnsProvider == DataStoreManager.SECURE_DNS_CUSTOM) {
                        SettingItem(
                            title = "Custom Secure DNS URL",
                            subtitle = customSecureDnsUrl.ifEmpty { "https://dns.example.com/dns-query" },
                            smallSubtitle = true,
                            onClick = {
                                viewModel.setAlertData(
                                    SettingAlertState(
                                        title = "Custom Secure DNS URL",
                                        message = "Enter DNS-over-HTTPS (DoH) endpoint URL:",
                                        textField =
                                            SettingAlertState.TextFieldData(
                                                label = "DoH URL",
                                                value = customSecureDnsUrl,
                                            ),
                                        confirm =
                                            runBlocking { getString(Res.string.save) } to { state ->
                                                sharedViewModel.setCustomSecureDnsUrl(state.textField?.value ?: "")
                                            },
                                        dismiss = runBlocking { getString(Res.string.cancel) },
                                    ),
                                )
                            },
                        )
                    }
                    SettingItem(
                        title = stringResource(Res.string.play_video_for_video_track_instead_of_audio_only),
                        subtitle = stringResource(Res.string.such_as_music_video_lyrics_video_podcasts_and_more),
                        smallSubtitle = true,
                        switch = (playVideo to { viewModel.setPlayVideoInsteadOfAudio(it) }),
                    )
                    SettingItem(
                        title = stringResource(Res.string.radio_audio_only),
                        subtitle = stringResource(Res.string.radio_audio_only_description),
                        smallSubtitle = true,
                        switch = (radioAudioOnly to { viewModel.setRadioAudioOnly(it) }),
                    )
                    SettingItem(
                        title = stringResource(Res.string.play_explicit_content),
                        subtitle = stringResource(Res.string.play_explicit_content_description),
                        switch = (explicitContentEnabled to { viewModel.setExplicitContentEnabled(it) }),
                    )
                    SettingItem(
                        title = stringResource(Res.string.keep_your_youtube_playlist_offline),
                        subtitle = stringResource(Res.string.keep_your_youtube_playlist_offline_description),
                        switch = (keepYoutubePlaylistOffline to { viewModel.setKeepYouTubePlaylistOffline(it) }),
                    )
                    SettingItem(
                        title = stringResource(Res.string.enable_sponsor_block),
                        subtitle = stringResource(Res.string.skip_sponsor_part_of_video),
                        switch = (enableSponsorBlock to { viewModel.setSponsorBlockEnabled(it) }),
                    )
                    val listName = SponsorBlockType.toList().map { it.displayString() }
                    SettingItem(
                        title = stringResource(Res.string.categories_sponsor_block),
                        subtitle = stringResource(Res.string.what_segments_will_be_skipped),
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = runBlocking { getString(Res.string.categories_sponsor_block) },
                                    multipleSelect =
                                        SettingAlertState.SelectData(
                                            listSelect =
                                                listName.mapIndexed { index, item ->
                                                    (skipSegments?.contains(SponsorBlockType.toList().getOrNull(index)?.value) == true) to item
                                                },
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.save) } to { state ->
                                            viewModel.setSponsorBlockCategories(
                                                state.multipleSelect?.getListSelected()?.map { selected -> listName.indexOf(selected) }
                                                    ?.mapNotNull { s -> SponsorBlockType.toList().getOrNull(s)?.value }
                                                    ?.toCollection(ArrayList()) ?: arrayListOf(),
                                            )
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                        isEnable = enableSponsorBlock,
                    )
                    SettingItem(
                        title = stringResource(Res.string.proxy),
                        subtitle = stringResource(Res.string.proxy_description),
                        switch = (usingProxy to { viewModel.setUsingProxy(it) }),
                    )

                    if (usingProxy) {
                        SettingItem(
                            title = stringResource(Res.string.proxy_type),
                            subtitle =
                                when (proxyType) {
                                    DataStoreManager.ProxyType.PROXY_TYPE_HTTP -> stringResource(Res.string.http)
                                    DataStoreManager.ProxyType.PROXY_TYPE_SOCKS -> stringResource(Res.string.socks)
                                },
                            onClick = {
                                viewModel.setAlertData(
                                    SettingAlertState(
                                        title = runBlocking { getString(Res.string.proxy_type) },
                                        selectOne =
                                            SettingAlertState.SelectData(
                                                listSelect =
                                                    listOf(
                                                        (proxyType == DataStoreManager.ProxyType.PROXY_TYPE_HTTP) to runBlocking { getString(Res.string.http) },
                                                        (proxyType == DataStoreManager.ProxyType.PROXY_TYPE_SOCKS) to runBlocking { getString(Res.string.socks) },
                                                    ),
                                            ),
                                        confirm =
                                            runBlocking { getString(Res.string.change) } to { state ->
                                                viewModel.setProxy(
                                                    if (state.selectOne?.getSelected() == runBlocking { getString(Res.string.socks) }) {
                                                        DataStoreManager.ProxyType.PROXY_TYPE_SOCKS
                                                    } else {
                                                        DataStoreManager.ProxyType.PROXY_TYPE_HTTP
                                                    },
                                                    proxyHost,
                                                    proxyPort,
                                                )
                                            },
                                        dismiss = runBlocking { getString(Res.string.cancel) },
                                    ),
                                )
                            },
                        )
                        SettingItem(
                            title = stringResource(Res.string.proxy_host),
                            subtitle = proxyHost,
                            onClick = {
                                viewModel.setAlertData(
                                    SettingAlertState(
                                        title = runBlocking { getString(Res.string.proxy_host) },
                                        message = runBlocking { getString(Res.string.proxy_host_message) },
                                        textField =
                                            SettingAlertState.TextFieldData(
                                                label = runBlocking { getString(Res.string.proxy_host) },
                                                value = proxyHost,
                                                verifyCodeBlock = { isValidProxyHost(it) to runBlocking { getString(Res.string.invalid_host) } },
                                            ),
                                        confirm =
                                            runBlocking { getString(Res.string.change) } to { state ->
                                                viewModel.setProxy(proxyType, state.textField?.value ?: "", proxyPort)
                                            },
                                        dismiss = runBlocking { getString(Res.string.cancel) },
                                    ),
                                )
                            },
                        )
                        SettingItem(
                            title = stringResource(Res.string.proxy_port),
                            subtitle = proxyPort.toString(),
                            onClick = {
                                viewModel.setAlertData(
                                    SettingAlertState(
                                        title = runBlocking { getString(Res.string.proxy_port) },
                                        message = runBlocking { getString(Res.string.proxy_port_message) },
                                        textField =
                                            SettingAlertState.TextFieldData(
                                                label = runBlocking { getString(Res.string.proxy_port) },
                                                value = proxyPort.toString(),
                                                verifyCodeBlock = { (it.toIntOrNull() != null) to runBlocking { getString(Res.string.invalid_port) } },
                                            ),
                                        confirm =
                                            runBlocking { getString(Res.string.change) } to { state ->
                                                viewModel.setProxy(proxyType, proxyHost, state.textField?.value?.toIntOrNull() ?: 0)
                                            },
                                        dismiss = runBlocking { getString(Res.string.cancel) },
                                    ),
                                )
                            },
                        )
                        SettingItem(
                            title = stringResource(Res.string.proxy_username),
                            subtitle = proxyUsername,
                            onClick = {
                                viewModel.setAlertData(
                                    SettingAlertState(
                                        title = runBlocking { getString(Res.string.proxy_username) },
                                        message = runBlocking { getString(Res.string.proxy_username_message) },
                                        textField =
                                            SettingAlertState.TextFieldData(
                                                label = runBlocking { getString(Res.string.proxy_username) },
                                                value = proxyUsername,
                                            ),
                                        confirm =
                                            runBlocking { getString(Res.string.change) } to { state ->
                                                viewModel.setProxyCredentials(state.textField?.value ?: "", proxyPassword)
                                            },
                                        dismiss = runBlocking { getString(Res.string.cancel) },
                                    ),
                                )
                            },
                        )
                        SettingItem(
                            title = stringResource(Res.string.proxy_password),
                            subtitle = if (proxyPassword.isEmpty()) "" else "\u2022".repeat(proxyPassword.length),
                            onClick = {
                                viewModel.setAlertData(
                                    SettingAlertState(
                                        title = runBlocking { getString(Res.string.proxy_password) },
                                        message = runBlocking { getString(Res.string.proxy_password_message) },
                                        textField =
                                            SettingAlertState.TextFieldData(
                                                label = runBlocking { getString(Res.string.proxy_password) },
                                                value = proxyPassword,
                                            ),
                                        confirm =
                                            runBlocking { getString(Res.string.change) } to { state ->
                                                viewModel.setProxyCredentials(proxyUsername, state.textField?.value ?: "")
                                            },
                                        dismiss = runBlocking { getString(Res.string.cancel) },
                                    ),
                                )
                            },
                        )
                    }
                }
            }

            item(key = "audio_playback") {
                val isExpanded = expandedSection == SettingSection.AUDIO_PLAYBACK
                ExpandableSettingGroupCard(
                    title = stringResource(Res.string.playback),
                    isExpanded = isExpanded,
                    backdrop = backdrop,
                    onToggle = {
                        expandedSection = if (isExpanded) null else SettingSection.AUDIO_PLAYBACK
                    },
                ) {
                    SettingItem(
                        title = stringResource(Res.string.normalize_volume),
                        subtitle = stringResource(Res.string.balance_media_loudness),
                        switch = (normalizeVolume to { viewModel.setNormalizeVolume(it) }),
                    )
                    SettingItem(
                        title = stringResource(Res.string.skip_silent),
                        subtitle = stringResource(Res.string.skip_no_music_part),
                        switch = (skipSilent to { viewModel.setSkipSilent(it) }),
                    )
                    SettingItem(
                        title = stringResource(Res.string.equalizer),
                        subtitle = stringResource(Res.string.equalizer_description),
                        smallSubtitle = true,
                        switch = (equalizerEnabled to { viewModel.setEqualizerEnabled(it) }),
                    )
                    AnimatedVisibility(visible = equalizerEnabled) {
                        EqualizerSection()
                    }
                    SettingItem(
                        title = stringResource(Res.string.audio_delay),
                        subtitle = stringResource(Res.string.audio_delay_description),
                        smallSubtitle = true,
                        switch = (delayEnabled to { viewModel.setDelayEnabled(it) }),
                    )
                    AnimatedVisibility(visible = delayEnabled) {
                        DelaySection()
                    }
                    SettingItem(
                        title = stringResource(Res.string.audio_reverb),
                        subtitle = stringResource(Res.string.audio_reverb_description),
                        smallSubtitle = true,
                        switch = (reverbEnabled to { viewModel.setReverbEnabled(it) }),
                    )
                    AnimatedVisibility(visible = reverbEnabled) {
                        ReverbSection()
                    }
                    SettingItem(
                        title = "Chorus",
                        subtitle = "Add subtle width and doubling effect",
                        smallSubtitle = true,
                        switch = (chorusEnabled to { sharedViewModel.setChorusEnabled(it) }),
                    )
                    SettingItem(
                        title = "Flanger",
                        subtitle = "Sweeping modulation audio effect",
                        smallSubtitle = true,
                        switch = (flangerEnabled to { sharedViewModel.setFlangerEnabled(it) }),
                    )
                    SettingItem(
                        title = "Distortion",
                        subtitle = "Warm overdrive saturation effect",
                        smallSubtitle = true,
                        switch = (distortionEnabled to { sharedViewModel.setDistortionEnabled(it) }),
                    )
                    SettingItem(
                        title = "Headphone Crossfeed",
                        subtitle = "Natural speaker-like stereo imaging for headphones",
                        smallSubtitle = true,
                        switch = (headphoneCrossfeedEnabled to { sharedViewModel.setHeadphoneCrossfeedEnabled(it) }),
                    )
                    SettingItem(
                        title = "Night Mode",
                        subtitle = "Compress dynamic range for quieter listening",
                        smallSubtitle = true,
                        switch = (nightModeEnabled to { sharedViewModel.setNightModeEnabled(it) }),
                    )
                    SettingItem(
                        title = "Mono Audio",
                        subtitle = "Combine left and right channels into one",
                        smallSubtitle = true,
                        switch = (monoAudioEnabled to { sharedViewModel.setMonoAudioEnabled(it) }),
                    )
                    val balanceOptions =
                        listOf(
                            -1.0f to "Full Left",
                            -0.5f to "Slightly Left",
                            0.0f to "Center",
                            0.5f to "Slightly Right",
                            1.0f to "Full Right",
                        )
                    SettingItem(
                        title = "Audio Balance (L/R)",
                        subtitle = balanceOptions.minByOrNull { abs(it.first - audioBalance) }?.second ?: "Center",
                        smallSubtitle = true,
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = "Audio Balance (L/R)",
                                    selectOne =
                                        SettingAlertState.SelectData(
                                            listSelect = balanceOptions.map { (abs(it.first - audioBalance) < 0.1f) to it.second },
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.change) } to { state ->
                                            val selected = state.selectOne?.getSelected()
                                            balanceOptions.firstOrNull { it.second == selected }?.first?.let {
                                                sharedViewModel.setAudioBalance(it)
                                            }
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = "Skip Disliked Songs",
                        subtitle = "Automatically skip tracks you have disliked",
                        smallSubtitle = true,
                        switch = (skipDislikedSongs to { sharedViewModel.setSkipDislikedSongs(it) }),
                    )
                    SettingItem(
                        title = "Pause When Muted",
                        subtitle = "Automatically pause playback when media volume hits zero",
                        smallSubtitle = true,
                        switch = (pauseWhenMuted to { sharedViewModel.setPauseWhenMuted(it) }),
                    )
                    SettingItem(
                        title = "Resume Long Tracks",
                        subtitle = "Remember playback position for podcasts and long mixes",
                        smallSubtitle = true,
                        switch = (resumeLongTracks to { sharedViewModel.setResumeLongTracks(it) }),
                    )
                    SettingItem(
                        title = stringResource(Res.string.crossfade),
                        subtitle = if (castState.isRemote) stringResource(Res.string.not_available_while_casting) else stringResource(Res.string.crossfade_description),
                        smallSubtitle = true,
                        switch = (crossfadeEnabled to { viewModel.setCrossfadeEnabled(it) }),
                        isEnable = !castState.isRemote,
                    )
                    AnimatedVisibility(visible = crossfadeEnabled) {
                        Column {
                            SettingItem(
                                title = stringResource(Res.string.crossfade_duration),
                                subtitle =
                                    if (castState.isRemote) {
                                        stringResource(Res.string.not_available_while_casting)
                                    } else if (crossfadeDuration == DataStoreManager.CROSSFADE_DURATION_AUTO) {
                                        stringResource(Res.string.crossfade_auto)
                                    } else {
                                        "${crossfadeDuration / 1000}s"
                                    },
                                isEnable = !castState.isRemote,
                                onClick = {
                                    viewModel.setAlertData(
                                        SettingAlertState(
                                            title = runBlocking { getString(Res.string.crossfade_duration) },
                                            selectOne =
                                                SettingAlertState.SelectData(
                                                    listSelect =
                                                        listOf(
                                                            (crossfadeDuration == DataStoreManager.CROSSFADE_DURATION_AUTO) to runBlocking { getString(Res.string.crossfade_auto) },
                                                            (crossfadeDuration == 1000) to "1s",
                                                            (crossfadeDuration == 2000) to "2s",
                                                            (crossfadeDuration == 3000) to "3s",
                                                            (crossfadeDuration == 5000) to "5s",
                                                            (crossfadeDuration == 8000) to "8s",
                                                            (crossfadeDuration == 10000) to "10s",
                                                            (crossfadeDuration == 12000) to "12s",
                                                            (crossfadeDuration == 15000) to "15s",
                                                            (crossfadeDuration == 20000) to "20s",
                                                            (crossfadeDuration == 30000) to "30s",
                                                        ),
                                                ),
                                            confirm =
                                                runBlocking { getString(Res.string.change) } to { state ->
                                                    val duration =
                                                        when (state.selectOne?.getSelected()) {
                                                            runBlocking { getString(Res.string.crossfade_auto) } -> DataStoreManager.CROSSFADE_DURATION_AUTO
                                                            "1s" -> 1000
                                                            "2s" -> 2000
                                                            "3s" -> 3000
                                                            "5s" -> 5000
                                                            "8s" -> 8000
                                                            "10s" -> 10000
                                                            "12s" -> 12000
                                                            "15s" -> 15000
                                                            "20s" -> 20000
                                                            "30s" -> 30000
                                                            else -> 5000
                                                        }
                                                    viewModel.setCrossfadeDuration(duration)
                                                },
                                            dismiss = runBlocking { getString(Res.string.cancel) },
                                        ),
                                    )
                                },
                            )
                            SettingItem(
                                title = stringResource(Res.string.crossfade_dj_mode),
                                subtitle = if (castState.isRemote) stringResource(Res.string.not_available_while_casting) else stringResource(Res.string.crossfade_dj_mode_description),
                                smallSubtitle = true,
                                switch = ((crossfadeDjMode) to { viewModel.setCrossfadeDjMode(it) }),
                                isEnable = !castState.isRemote,
                            )
                            SettingItem(
                                title = stringResource(Res.string.crossfade_skip_album),
                                subtitle = if (castState.isRemote) stringResource(Res.string.not_available_while_casting) else stringResource(Res.string.crossfade_skip_album_description),
                                smallSubtitle = true,
                                switch = ((crossfadeSkipAlbum) to { viewModel.setCrossfadeSkipAlbum(it) }),
                                isEnable = !castState.isRemote,
                            )
                        }
                    }
                    SettingItem(
                        title = stringResource(Res.string.save_playback_state),
                        subtitle = stringResource(Res.string.save_shuffle_and_repeat_mode),
                        switch = (savePlaybackState to { viewModel.setSavedPlaybackState(it) }),
                    )
                    SettingItem(
                        title = stringResource(Res.string.save_last_played),
                        subtitle = stringResource(Res.string.save_last_played_track_and_queue),
                        switch = (saveLastPlayed to { viewModel.setSaveLastPlayed(it) }),
                    )
                    SettingItem(
                        title = stringResource(Res.string.kill_service_on_exit),
                        subtitle = stringResource(Res.string.kill_service_on_exit_description),
                        switch = (killServiceOnExit to { viewModel.setKillServiceOnExit(it) }),
                    )
                    SettingItem(
                        title = stringResource(Res.string.keep_service_alive),
                        subtitle = stringResource(Res.string.keep_service_alive_description),
                        switch = (keepServiceAlive to { viewModel.setKeepServiceAlive(it) }),
                    )
                }
            }

            item(key = "lyrics_ai") {
                val isExpanded = expandedSection == SettingSection.LYRICS_AI
                ExpandableSettingGroupCard(
                    title = stringResource(Res.string.lyrics) + " & " + stringResource(Res.string.ai),
                    isExpanded = isExpanded,
                    backdrop = backdrop,
                    onToggle = {
                        expandedSection = if (isExpanded) null else SettingSection.LYRICS_AI
                    },
                ) {
                    SettingItem(
                        title = stringResource(Res.string.main_lyrics_provider),
                        subtitle =
                            when (mainLyricsProvider) {
                                DataStoreManager.SIMPMUSIC -> stringResource(Res.string.simpmusic_lyrics)
                                DataStoreManager.YOUTUBE -> stringResource(Res.string.youtube_transcript)
                                DataStoreManager.LRCLIB -> stringResource(Res.string.lrclib)
                                DataStoreManager.BETTER_LYRICS -> stringResource(Res.string.better_lyrics)
                                else -> stringResource(Res.string.unknown)
                            },
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = runBlocking { getString(Res.string.main_lyrics_provider) },
                                    selectOne =
                                        SettingAlertState.SelectData(
                                            listSelect =
                                                listOf(
                                                    (mainLyricsProvider == DataStoreManager.SIMPMUSIC) to runBlocking { getString(Res.string.simpmusic_lyrics) },
                                                    (mainLyricsProvider == DataStoreManager.YOUTUBE) to runBlocking { getString(Res.string.youtube_transcript) },
                                                    (mainLyricsProvider == DataStoreManager.LRCLIB) to runBlocking { getString(Res.string.lrclib) },
                                                    (mainLyricsProvider == DataStoreManager.BETTER_LYRICS) to runBlocking { getString(Res.string.better_lyrics) },
                                                ),
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.change) } to { state ->
                                            viewModel.setLyricsProvider(
                                                when (state.selectOne?.getSelected()) {
                                                    runBlocking { getString(Res.string.simpmusic_lyrics) } -> DataStoreManager.SIMPMUSIC
                                                    runBlocking { getString(Res.string.youtube_transcript) } -> DataStoreManager.YOUTUBE
                                                    runBlocking { getString(Res.string.lrclib) } -> DataStoreManager.LRCLIB
                                                    runBlocking { getString(Res.string.better_lyrics) } -> DataStoreManager.BETTER_LYRICS
                                                    else -> DataStoreManager.SIMPMUSIC
                                                },
                                            )
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = "Lyrics Provider Priority",
                        subtitle = lyricsProviderOrder,
                        smallSubtitle = true,
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = "Lyrics Provider Priority",
                                    message = "Comma-separated order (e.g. better_lyrics,lrclib,simpmusic,kugou,netease,lrc_red,youtube):",
                                    textField =
                                        SettingAlertState.TextFieldData(
                                            label = "Provider Order",
                                            value = lyricsProviderOrder,
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.save) } to { state ->
                                            val value = state.textField?.value?.trim().orEmpty()
                                            sharedViewModel.setLyricsProviderOrder(
                                                value.ifEmpty { DataStoreManager.DEFAULT_LYRICS_ORDER },
                                            )
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = "Prefer Word-by-Word Lyrics",
                        subtitle = "Prioritize rich word-synced lyrics when available",
                        smallSubtitle = true,
                        switch = (preferWordByWordLyrics to { sharedViewModel.setPreferWordByWordLyrics(it) }),
                    )
                    val romanizationLabels =
                        listOf(
                            RomanizationLanguage.JAPANESE to stringResource(Res.string.romanization_japanese),
                            RomanizationLanguage.KOREAN to stringResource(Res.string.romanization_korean),
                            RomanizationLanguage.CHINESE to stringResource(Res.string.romanization_chinese),
                            RomanizationLanguage.HINDI to stringResource(Res.string.romanization_hindi),
                            RomanizationLanguage.PUNJABI to stringResource(Res.string.romanization_punjabi),
                            RomanizationLanguage.RUSSIAN to stringResource(Res.string.romanization_russian),
                            RomanizationLanguage.UKRAINIAN to stringResource(Res.string.romanization_ukrainian),
                            RomanizationLanguage.SERBIAN to stringResource(Res.string.romanization_serbian),
                            RomanizationLanguage.BULGARIAN to stringResource(Res.string.romanization_bulgarian),
                            RomanizationLanguage.BELARUSIAN to stringResource(Res.string.romanization_belarusian),
                            RomanizationLanguage.KYRGYZ to stringResource(Res.string.romanization_kyrgyz),
                            RomanizationLanguage.MACEDONIAN to stringResource(Res.string.romanization_macedonian),
                        )
                    val romanizationSelected = RomanizationLanguage.parse(romanizationStored)
                    SettingItem(
                        title = stringResource(Res.string.lyrics_romanization),
                        subtitle =
                            if (romanizationSelected.isEmpty()) {
                                stringResource(Res.string.lyrics_romanization_description)
                            } else {
                                val selectedNames = romanizationLabels.filter { it.first in romanizationSelected }.joinToString(", ") { it.second }
                                when {
                                    RomanizationLanguage.JAPANESE !in romanizationSelected -> selectedNames
                                    japaneseDictionaryState == RomanizationDictionaryState.DOWNLOADING -> "$selectedNames — ${stringResource(Res.string.romanization_japanese_dict_downloading)}"
                                    japaneseDictionaryState == RomanizationDictionaryState.FAILED -> "$selectedNames — ${stringResource(Res.string.romanization_japanese_dict_failed)}"
                                    else -> selectedNames
                                }
                            },
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = runBlocking { getString(Res.string.lyrics_romanization) },
                                    multipleSelect =
                                        SettingAlertState.SelectData(
                                            listSelect = romanizationLabels.map { (language, label) -> (language in romanizationSelected) to label },
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.save) } to { state ->
                                            val chosen = state.multipleSelect?.getListSelected().orEmpty()
                                            val languages = romanizationLabels.filter { it.second in chosen }.map { it.first }.toSet()
                                            sharedViewModel.setRomanizationLanguages(languages)
                                            if (RomanizationLanguage.JAPANESE in languages) {
                                                viewModel.downloadJapaneseDictionaryIfNeeded()
                                            }
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.translation_language),
                        subtitle = translationLanguage ?: "",
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = runBlocking { getString(Res.string.translation_language) },
                                    textField =
                                        SettingAlertState.TextFieldData(
                                            label = runBlocking { getString(Res.string.translation_language) },
                                            value = translationLanguage ?: "",
                                            verifyCodeBlock = { (it.length == 2 && it.isTwoLetterCode()) to runBlocking { getString(Res.string.invalid_language_code) } },
                                        ),
                                    message = runBlocking { getString(Res.string.translation_language_message) },
                                    confirm =
                                        runBlocking { getString(Res.string.change) } to { state ->
                                            viewModel.setTranslationLanguage(state.textField?.value ?: "")
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.youtube_subtitle_language),
                        subtitle = youtubeSubtitleLanguage,
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = runBlocking { getString(Res.string.youtube_subtitle_language) },
                                    textField =
                                        SettingAlertState.TextFieldData(
                                            label = runBlocking { getString(Res.string.youtube_subtitle_language) },
                                            value = youtubeSubtitleLanguage,
                                            verifyCodeBlock = { (it.length == 2 && it.isTwoLetterCode()) to runBlocking { getString(Res.string.invalid_language_code) } },
                                        ),
                                    message = runBlocking { getString(Res.string.youtube_subtitle_language_message) },
                                    confirm =
                                        runBlocking { getString(Res.string.change) } to { state ->
                                            viewModel.setYoutubeSubtitleLanguage(state.textField?.value ?: "")
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.ai_provider),
                        subtitle =
                            when (aiProvider) {
                                DataStoreManager.AI_PROVIDER_KILO -> "Kilo (free, no API key)"
                                DataStoreManager.AI_PROVIDER_OPENAI -> stringResource(Res.string.openai)
                                DataStoreManager.AI_PROVIDER_GEMINI -> stringResource(Res.string.gemini)
                                DataStoreManager.AI_PROVIDER_CUSTOM_OPENAI -> stringResource(Res.string.openai_api_compatible)
                                else -> stringResource(Res.string.unknown)
                            },
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = runBlocking { getString(Res.string.ai_provider) },
                                    selectOne =
                                        SettingAlertState.SelectData(
                                            listSelect =
                                                listOf(
                                                    (aiProvider == DataStoreManager.AI_PROVIDER_KILO) to "Kilo (free, no API key)",
                                                    (aiProvider == DataStoreManager.AI_PROVIDER_OPENAI) to runBlocking { getString(Res.string.openai) },
                                                    (aiProvider == DataStoreManager.AI_PROVIDER_GEMINI) to runBlocking { getString(Res.string.gemini) },
                                                    (aiProvider == DataStoreManager.AI_PROVIDER_CUSTOM_OPENAI) to runBlocking { getString(Res.string.openai_api_compatible) },
                                                ),
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.change) } to { state ->
                                            viewModel.setAIProvider(
                                                when (state.selectOne?.getSelected()) {
                                                    "Kilo (free, no API key)" -> DataStoreManager.AI_PROVIDER_KILO
                                                    runBlocking { getString(Res.string.openai) } -> DataStoreManager.AI_PROVIDER_OPENAI
                                                    runBlocking { getString(Res.string.gemini) } -> DataStoreManager.AI_PROVIDER_GEMINI
                                                    runBlocking { getString(Res.string.openai_api_compatible) } -> DataStoreManager.AI_PROVIDER_CUSTOM_OPENAI
                                                    else -> DataStoreManager.AI_PROVIDER_OPENAI
                                                },
                                            )
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    if (aiProvider != DataStoreManager.AI_PROVIDER_KILO) {
                        SettingItem(
                            title = stringResource(Res.string.ai_api_key),
                            subtitle = if (isHasApiKey) "XXXXXXXXXX" else "N/A",
                            onClick = {
                                viewModel.setAlertData(
                                    SettingAlertState(
                                        title = runBlocking { getString(Res.string.ai_api_key) },
                                        textField =
                                            SettingAlertState.TextFieldData(
                                                label = runBlocking { getString(Res.string.ai_api_key) },
                                                value = "",
                                                verifyCodeBlock = { (it.isNotEmpty()) to runBlocking { getString(Res.string.invalid_api_key) } },
                                            ),
                                        message = "",
                                        confirm =
                                            runBlocking { getString(Res.string.set) } to { state ->
                                                viewModel.setAIApiKey(state.textField?.value ?: "")
                                            },
                                        dismiss = runBlocking { getString(Res.string.cancel) },
                                    ),
                                )
                            },
                        )
                    }
                    SettingItem(
                        title = stringResource(Res.string.custom_ai_model_id),
                        subtitle = customModelId.ifEmpty { stringResource(Res.string.default_models) },
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = runBlocking { getString(Res.string.custom_ai_model_id) },
                                    textField =
                                        SettingAlertState.TextFieldData(
                                            label = runBlocking { getString(Res.string.custom_ai_model_id) },
                                            value = "",
                                            verifyCodeBlock = { (it.isNotEmpty() && !it.contains(" ")) to runBlocking { getString(Res.string.invalid) } },
                                        ),
                                    message = runBlocking { getString(Res.string.custom_model_id_messages) },
                                    confirm =
                                        runBlocking { getString(Res.string.set) } to { state ->
                                            viewModel.setCustomModelId(state.textField?.value ?: "")
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.use_ai_translation),
                        subtitle = stringResource(Res.string.use_ai_translation_description),
                        switch = (useAITranslation to { viewModel.setAITranslation(it) }),
                        isEnable = isHasApiKey || aiProvider == DataStoreManager.AI_PROVIDER_KILO,
                    )
                    SettingItem(
                        title = stringResource(Res.string.help_build_lyrics_database),
                        subtitle = stringResource(Res.string.help_build_lyrics_database_description),
                        switch = (helpBuildLyricsDatabase to { viewModel.setHelpBuildLyricsDatabase(it) }),
                    )
                }
            }

            item(key = "storage_backup") {
                val isExpanded = expandedSection == SettingSection.STORAGE_BACKUP
                ExpandableSettingGroupCard(
                    title = stringResource(Res.string.storage) + " & " + stringResource(Res.string.backup),
                    isExpanded = isExpanded,
                    backdrop = backdrop,
                    onToggle = {
                        expandedSection = if (isExpanded) null else SettingSection.STORAGE_BACKUP
                    },
                ) {
                    SettingItem(
                        title = stringResource(Res.string.player_cache),
                        subtitle = "${playerCache.bytesToMB()} MB",
                        onClick = {
                            viewModel.setBasicAlertData(
                                SettingBasicAlertState(
                                    title = runBlocking { getString(Res.string.clear_player_cache) },
                                    message = null,
                                    confirm = runBlocking { getString(Res.string.clear) } to { viewModel.clearPlayerCache() },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.downloaded_cache),
                        subtitle = "${downloadedCache.bytesToMB()} MB",
                        onClick = {
                            viewModel.setBasicAlertData(
                                SettingBasicAlertState(
                                    title = runBlocking { getString(Res.string.clear_downloaded_cache) },
                                    message = null,
                                    confirm = runBlocking { getString(Res.string.clear) } to { viewModel.clearDownloadedCache() },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.thumbnail_cache),
                        subtitle = "${thumbnailCache.bytesToMB()} MB",
                        onClick = {
                            viewModel.setBasicAlertData(
                                SettingBasicAlertState(
                                    title = runBlocking { getString(Res.string.clear_thumbnail_cache) },
                                    message = null,
                                    confirm = runBlocking { getString(Res.string.clear) } to { viewModel.clearThumbnailCache(platformContext) },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.limit_player_cache),
                        subtitle = LIMIT_CACHE_SIZE.getItemFromData(limitPlayerCache).toString(),
                        onClick = {
                            viewModel.setAlertData(
                                SettingAlertState(
                                    title = runBlocking { getString(Res.string.limit_player_cache) },
                                    selectOne =
                                        SettingAlertState.SelectData(
                                            listSelect =
                                                LIMIT_CACHE_SIZE.items.map { item ->
                                                    (item == LIMIT_CACHE_SIZE.getItemFromData(limitPlayerCache)) to item.toString()
                                                },
                                        ),
                                    confirm =
                                        runBlocking { getString(Res.string.change) } to { state ->
                                            viewModel.setPlayerCacheLimit(LIMIT_CACHE_SIZE.getDataFromItem(state.selectOne?.getSelected()))
                                        },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.backup_downloaded),
                        subtitle = stringResource(Res.string.backup_downloaded_description),
                        switch = (backupDownloaded to { viewModel.setBackupDownloaded(it) }),
                    )
                    SettingItem(
                        title = stringResource(Res.string.auto_backup),
                        subtitle = stringResource(Res.string.auto_backup_description),
                        switch = (autoBackupEnabled to { viewModel.setAutoBackupEnabled(it) }),
                    )
                    SettingItem(
                        title = stringResource(Res.string.backup),
                        subtitle = stringResource(Res.string.save_all_your_playlist_data),
                        onClick = { coroutineScope.launch { backupLauncher.launch() } },
                    )
                    SettingItem(
                        title = stringResource(Res.string.restore_your_data),
                        subtitle = stringResource(Res.string.restore_your_saved_data),
                        onClick = { coroutineScope.launch { restoreLauncher.launch() } },
                    )
                    SettingItem(
                        title = stringResource(Res.string.import_data),
                        subtitle = stringResource(Res.string.import_playlists_from_other_apps),
                        onClick = { coroutineScope.launch { importLauncher.launch() } },
                    )
                    SettingItem(
                        title = "Import Spotify Playlist",
                        subtitle = "Import public playlist via Spotify share link",
                        onClick = { showSpotifyImportDialog = true },
                    )
                    SettingItem(
                        title = stringResource(Res.string.clear_listening_history),
                        subtitle = stringResource(Res.string.clear_listening_history_description),
                        onClick = {
                            viewModel.setBasicAlertData(
                                SettingBasicAlertState(
                                    title = runBlocking { getString(Res.string.clear_listening_history) },
                                    message = runBlocking { getString(Res.string.clear_listening_history_confirm) },
                                    confirm = runBlocking { getString(Res.string.clear) } to { viewModel.clearListeningHistory() },
                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                ),
                            )
                        },
                    )
                }
            }

            item(key = "about") {
                val isExpanded = expandedSection == SettingSection.ABOUT
                ExpandableSettingGroupCard(
                    title = stringResource(Res.string.about_us),
                    isExpanded = isExpanded,
                    backdrop = backdrop,
                    onToggle = {
                        expandedSection = if (isExpanded) null else SettingSection.ABOUT
                    },
                ) {
                    SettingItem(
                        title = stringResource(Res.string.version),
                        subtitle = stringResource(Res.string.version_format, VersionManager.getVersionName()),
                        onClick = { navController.navigate(CreditDestination) },
                    )
                    SettingItem(
                        title = stringResource(Res.string.auto_check_for_update),
                        subtitle = stringResource(Res.string.auto_check_for_update_description),
                        switch = (autoCheckUpdate to { viewModel.setAutoCheckUpdate(it) }),
                    )
                    SettingItem(
                        title = stringResource(Res.string.check_for_update),
                        subtitle = checkForUpdateSubtitle,
                        onClick = {
                            val now = System.currentTimeMillis()
                            manualCheckedTime = now
                            sharedViewModel.showedUpdateDialog = false
                            sharedViewModel.checkForUpdate()
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.author),
                        subtitle = "silenteye1",
                        onClick = { uriHandler.openUri("https://github.com/silenteye1") },
                    )
                    SettingItem(
                        title = "Source Code",
                        subtitle = "silenteye1/DHUN-Music",
                        onClick = { uriHandler.openUri("https://github.com/silenteye1/DHUN-Music") },
                    )
                    SettingItem(
                        title = "Supported Links",
                        subtitle = "App linking settings",
                        onClick = { openAppLinkingSettings(platformContext) },
                    )
                    SettingItem(
                        title = "Clear Downloaded Update",
                        subtitle = if (updateApkSize > 0L) "${updateApkSize.bytesToMB()} MB (Tap to clear)" else "No downloaded APK found",
                        isEnable = updateApkSize > 0L,
                        onClick = {
                            viewModel.setBasicAlertData(
                                SettingBasicAlertState(
                                    title = "Clear Downloaded Update",
                                    message = "Are you sure you want to delete the downloaded APK file?",
                                    confirm =
                                        "Clear" to {
                                            clearDownloadedUpdateApks(platformContext)
                                            updateApkSize = getDownloadedUpdateApkSize(platformContext)
                                        },
                                    dismiss = "Cancel",
                                ),
                            )
                        },
                    )
                    SettingItem(
                        title = stringResource(Res.string.third_party_libraries),
                        subtitle = stringResource(Res.string.description_and_licenses),
                        onClick = { showThirdPartyLibraries = true },
                    )
                }
            }

            item(key = "end") {
                EndOfPage()
            }
        }

        val headerCapsuleShape = RoundedCornerShape(26.dp)

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .zIndex(100f)
                .onGloballyPositioned { coordinates ->
                    topAppBarHeightPx = coordinates.size.height
                },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .settingCleanLiquidGlass(
                        backdrop = backdrop,
                        shape = headerCapsuleShape,
                    ),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    TopAppBar(
                        windowInsets = WindowInsets(0, 0, 0, 0),
                        title = {
                            if (isSearchActive) {
                                TextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = {
                                        Text(
                                            text = "Search settings...",
                                            style = typo().bodyMedium,
                                            color = Color.White.copy(alpha = 0.6f),
                                        )
                                    },
                                    singleLine = true,
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        cursorColor = MaterialTheme.colorScheme.primary,
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            } else {
                                Text(
                                    text = stringResource(Res.string.settings),
                                    style = typo().titleMedium,
                                    color = Color.White,
                                )
                            }
                        },
                        navigationIcon = {
                            Box(Modifier.padding(horizontal = 6.dp)) {
                                RippleIconButton(
                                    SimpIcons.ArrowBackIosNew,
                                    Modifier.size(32.dp),
                                    true,
                                    tint = Color.White,
                                ) {
                                    if (isSearchActive) {
                                        isSearchActive = false
                                        searchQuery = ""
                                    } else {
                                        navController.navigateUp()
                                    }
                                }
                            }
                        },
                        actions = {
                            Box(Modifier.padding(horizontal = 6.dp)) {
                                RippleIconButton(
                                    if (isSearchActive) SimpIcons.Close else SimpIcons.Search,
                                    Modifier.size(32.dp),
                                    true,
                                    tint = Color.White,
                                ) {
                                    if (isSearchActive) {
                                        if (searchQuery.isNotEmpty()) {
                                            searchQuery = ""
                                        } else {
                                            isSearchActive = false
                                        }
                                    } else {
                                        isSearchActive = true
                                    }
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            scrolledContainerColor = Color.Transparent,
                        ),
                    )

                    AnimatedVisibility(visible = isSearchActive && searchQuery.isNotBlank()) {
                        if (filteredSearchResults.isEmpty()) {
                            Text(
                                text = "No matching setting found",
                                style = typo().bodySmall,
                                color = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 260.dp)
                                    .padding(bottom = 8.dp),
                            ) {
                                items(filteredSearchResults) { (title, sectionName, section) ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                expandedSection = section
                                                isSearchActive = false
                                                searchQuery = ""
                                                coroutineScope.launch {
                                                    sectionIndexMap[section]?.let { targetIndex ->
                                                        settingListState.animateScrollToItem(targetIndex)
                                                    }
                                                }
                                            }
                                            .padding(horizontal = 20.dp, vertical = 10.dp),
                                    ) {
                                        Text(
                                            text = title,
                                            style = typo().bodyMedium,
                                            color = Color.White,
                                        )
                                        Text(
                                            text = sectionName,
                                            style = typo().bodySmall,
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSpotifyImportDialog) {
        var inputUrl by rememberSaveable { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSpotifyImportDialog = false },
            title = { Text(text = "Import Spotify Playlist", style = typo().titleSmall) },
            text = {
                Column {
                    Text(
                        text = "Paste public Spotify playlist link below:",
                        style = typo().bodyMedium,
                    )
                    Spacer(Modifier.height(12.dp))
                    TextField(
                        value = inputUrl,
                        onValueChange = { inputUrl = it },
                        label = { Text("Playlist URL") },
                        placeholder = { Text("https://open.spotify.com/playlist/...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = inputUrl.trim().isNotEmpty(),
                    onClick = {
                        val targetUrl = inputUrl.trim()
                        showSpotifyImportDialog = false
                        importViewModel.importSpotifyPlaylist(targetUrl)
                    },
                ) {
                    Text("Import")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSpotifyImportDialog = false }) {
                    Text(stringResource(Res.string.cancel))
                }
            },
        )
    }

    if (spotifyImportState !is ImportState.Idle) {
        SpotifyImportProgressDialog(
            state = spotifyImportState,
            onDismiss = importViewModel::dismissSpotifyImport,
        )
    }

    importState?.let { progress ->
        ImportProgressDialog(
            progress = progress,
            onDismiss = importViewModel::dismiss,
        )
    }
    val showLoadingDialog by viewModel.showLoadingDialog.collectAsStateWithLifecycle()
    if (showLoadingDialog.first) {
        LoadingDialog(
            true,
            showLoadingDialog.second,
        )
    }
    val basisAlertData by viewModel.basicAlertData.collectAsStateWithLifecycle()
    if (basisAlertData != null) {
        val alertBasicState = basisAlertData ?: return
        AlertDialog(
            onDismissRequest = { viewModel.setBasicAlertData(null) },
            title = { Text(text = alertBasicState.title, style = typo().titleSmall) },
            text = {
                if (alertBasicState.message != null) {
                    Text(text = alertBasicState.message)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        alertBasicState.confirm.second.invoke()
                        viewModel.setBasicAlertData(null)
                    },
                ) {
                    Text(text = alertBasicState.confirm.first)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.setBasicAlertData(null) },
                ) {
                    Text(text = alertBasicState.dismiss)
                }
            },
        )
    }
    if (showColorPickerDialog) {
        val presetColors =
            listOf(
                "FF8ECAE6", "FF4C82EF", "FF9B72CF", "FFEF6C9B", "FFEF5350",
                "FFF4A340", "FFFFCA28", "FF66BB6A", "FF26A69A", "FFBDBDBD",
            )
        var pendingHex by rememberSaveable { mutableStateOf(customThemeColorHex.takeLast(6)) }
        val parsedColor = parseThemeColorHex(pendingHex)
        AlertDialog(
            onDismissRequest = { showColorPickerDialog = false },
            title = { Text(text = stringResource(Res.string.custom_color), style = typo().titleSmall) },
            text = {
                Column {
                    presetColors.chunked(5).forEach { rowColors ->
                        Row(modifier = Modifier.padding(vertical = 4.dp)) {
                            rowColors.forEach { hex ->
                                val color = parseThemeColorHex(hex) ?: Color.Gray
                                val isSelected = pendingHex.equals(hex.takeLast(6), ignoreCase = true)
                                Box(
                                    modifier =
                                        Modifier
                                            .padding(4.dp)
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                            .border(
                                                width = if (isSelected) 3.dp else 0.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                                shape = CircleShape,
                                            ).clickable { pendingHex = hex.takeLast(6) },
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    TextField(
                        value = pendingHex,
                        onValueChange = { pendingHex = it.removePrefix("#").take(8).uppercase() },
                        label = { Text("HEX") },
                        prefix = { Text("#") },
                        singleLine = true,
                        isError = parsedColor == null,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = parsedColor != null,
                    onClick = {
                        parsedColor?.let {
                            val argb = "FF${pendingHex.takeLast(6).uppercase()}"
                            sharedViewModel.setCustomThemeColor(argb)
                            sharedViewModel.setThemeColorSource(DataStoreManager.THEME_COLOR_CUSTOM)
                        }
                        showColorPickerDialog = false
                    },
                ) { Text(text = stringResource(Res.string.change)) }
            },
            dismissButton = {
                TextButton(onClick = { showColorPickerDialog = false }) {
                    Text(text = stringResource(Res.string.cancel))
                }
            },
        )
    }

    if (showYouTubeAccountDialog) {
        BasicAlertDialog(
            onDismissRequest = { },
            modifier = Modifier.wrapContentSize(),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = AlertDialogDefaults.TonalElevation,
                shadowElevation = 1.dp,
            ) {
                val googleAccounts by viewModel.googleAccounts.collectAsStateWithLifecycle(
                    minActiveState = Lifecycle.State.RESUMED,
                )
                LazyColumn(modifier = Modifier.padding(8.dp)) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                        ) {
                            IconButton(
                                onClick = { showYouTubeAccountDialog = false },
                                colors = IconButtonDefaults.iconButtonColors().copy(contentColor = MaterialTheme.colorScheme.onSurface),
                                modifier = Modifier.align(Alignment.CenterStart).fillMaxHeight(),
                            ) {
                                Icon(SimpIcons.Close, null, tint = MaterialTheme.colorScheme.onSurface)
                            }
                            Text(
                                stringResource(Res.string.youtube_account),
                                style = typo().titleMedium,
                                modifier = Modifier.align(Alignment.Center).wrapContentHeight(align = Alignment.CenterVertically).wrapContentWidth(),
                            )
                        }
                    }
                    if (googleAccounts is LocalResource.Success) {
                        val data = googleAccounts.data
                        if (data.isNullOrEmpty()) {
                            item {
                                Text(
                                    stringResource(Res.string.no_account),
                                    style = typo().bodyMedium,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                )
                            }
                        } else {
                            items(data) {
                                Row(
                                    modifier = Modifier.padding(vertical = 8.dp).clickable { viewModel.setUsedAccount(it) },
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Spacer(Modifier.width(24.dp))
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalPlatformContext.current).data(it.thumbnailUrl).crossfade(550).build(),
                                        placeholder = rememberVectorPainter(SimpIcons.PeopleAlt),
                                        error = rememberVectorPainter(SimpIcons.PeopleAlt),
                                        contentDescription = it.name,
                                        modifier = Modifier.size(48.dp).clip(CircleShape),
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(it.name, style = typo().labelMedium, color = MaterialTheme.colorScheme.onBackground)
                                        Text(it.email, style = typo().bodySmall)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    AnimatedVisibility(it.isUsed) {
                                        Text(
                                            stringResource(Res.string.signed_in),
                                            style = typo().bodySmall,
                                            maxLines = 2,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.widthIn(0.dp, 64.dp),
                                        )
                                    }
                                    Spacer(Modifier.width(24.dp))
                                }
                            }
                        }
                    } else {
                        item {
                            CenterLoadingBox(Modifier.fillMaxWidth().height(80.dp))
                        }
                    }
                    item {
                        Column {
                            ActionButton(icon = SimpIcons.PeopleAlt, text = Res.string.guest) {
                                viewModel.setUsedAccount(null)
                                showYouTubeAccountDialog = false
                            }
                            ActionButton(icon = SimpIcons.Close, text = Res.string.log_out) {
                                viewModel.setBasicAlertData(
                                    SettingBasicAlertState(
                                        title = runBlocking { getString(Res.string.warning) },
                                        message = runBlocking { getString(Res.string.log_out_warning) },
                                        confirm =
                                            runBlocking { getString(Res.string.log_out) } to {
                                                viewModel.logOutAllYouTube()
                                                showYouTubeAccountDialog = false
                                            },
                                        dismiss = runBlocking { getString(Res.string.cancel) },
                                    ),
                                )
                            }
                            ActionButton(icon = SimpIcons.PlaylistAdd, text = Res.string.add_an_account) {
                                showYouTubeAccountDialog = false
                                navController.navigate(LoginDestination)
                            }
                        }
                    }
                }
            }
        }
    }

    val alertData by viewModel.alertData.collectAsStateWithLifecycle()
    if (alertData != null) {
        val alertState = alertData ?: return
        AlertDialog(
            onDismissRequest = { viewModel.setAlertData(null) },
            title = { Text(text = alertState.title, style = typo().titleSmall) },
            text = {
                if (alertState.message != null) {
                    Column {
                        Text(text = alertState.message)
                        if (alertState.textField != null) {
                            val verify = alertState.textField.verifyCodeBlock?.invoke(alertState.textField.value) ?: (true to null)
                            TextField(
                                value = alertState.textField.value,
                                onValueChange = { viewModel.setAlertData(alertState.copy(textField = alertState.textField.copy(value = it))) },
                                isError = !verify.first,
                                label = { Text(text = alertState.textField.label) },
                                supportingText = {
                                    if (!verify.first) {
                                        Text(modifier = Modifier.fillMaxWidth(), text = verify.second ?: "", color = MaterialTheme.colorScheme.error)
                                    }
                                },
                                trailingIcon = { if (!verify.first) SimpIcons.Error },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            )
                        }
                    }
                } else if (alertState.selectOne != null) {
                    LazyColumn(
                        Modifier.padding(vertical = 6.dp).heightIn(0.dp, 500.dp),
                    ) {
                        items(alertState.selectOne.listSelect) { item ->
                            val onSelect = {
                                viewModel.setAlertData(
                                    alertState.copy(
                                        selectOne =
                                            alertState.selectOne.copy(
                                                listSelect =
                                                    alertState.selectOne.listSelect.toMutableList().map {
                                                        if (it == item) true to it.second else false to it.second
                                                    },
                                            ),
                                    ),
                                )
                            }
                            Row(
                                Modifier.padding(vertical = 4.dp).clickable { onSelect.invoke() }.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(selected = item.first, onClick = { onSelect.invoke() })
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = item.second,
                                    style = typo().bodyMedium,
                                    maxLines = 1,
                                    modifier =
                                        Modifier.fillMaxWidth().wrapContentHeight(align = Alignment.CenterVertically).basicMarquee(
                                            iterations = Int.MAX_VALUE,
                                            animationMode = MarqueeAnimationMode.Immediately,
                                        ).focusable(),
                                )
                            }
                        }
                    }
                } else if (alertState.multipleSelect != null) {
                    LazyColumn(
                        Modifier.padding(vertical = 6.dp),
                    ) {
                        items(alertState.multipleSelect.listSelect) { item ->
                            val onCheck = {
                                viewModel.setAlertData(
                                    alertState.copy(
                                        multipleSelect =
                                            alertState.multipleSelect.copy(
                                                listSelect =
                                                    alertState.multipleSelect.listSelect.toMutableList().map {
                                                        if (it == item) !it.first to it.second else it
                                                    },
                                            ),
                                    ),
                                )
                            }
                            Row(
                                Modifier.padding(vertical = 4.dp).clickable { onCheck.invoke() }.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(checked = item.first, onCheckedChange = { onCheck.invoke() })
                                Spacer(Modifier.width(8.dp))
                                Text(text = item.second, style = typo().bodyMedium, maxLines = 1)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        alertState.confirm.second.invoke(alertState)
                        viewModel.setAlertData(null)
                    },
                    enabled = alertState.textField?.verifyCodeBlock?.invoke(alertState.textField.value)?.first ?: true,
                ) {
                    Text(text = alertState.confirm.first)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.setAlertData(null) }) {
                    Text(text = alertState.dismiss)
                }
            },
        )
    }

    if (showThirdPartyLibraries) {
        val libraries by produceLibraries {
            Res.readBytes("files/aboutlibraries.json").decodeToString()
        }
        val lazyListState = rememberLazyListState()
        val canScrollBackward by remember { derivedStateOf { lazyListState.canScrollBackward } }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true, confirmValueChange = { !canScrollBackward })
        val sheetScope = rememberCoroutineScope()
        ModalBottomSheet(
            modifier = Modifier.fillMaxHeight(),
            onDismissRequest = { showThirdPartyLibraries = false },
            containerColor = MaterialTheme.colorScheme.surface,
            dragHandle = {},
            scrimColor = Color.Black.copy(alpha = .5f),
            sheetState = sheetState,
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
            shape = RectangleShape,
        ) {
            val surfaceContainerHighestColor = MaterialTheme.colorScheme.surfaceContainerHighest
            val onSurfaceColor = MaterialTheme.colorScheme.onSurface
            LibrariesContainer(
                libraries?.copy(
                    libraries = libraries?.libraries?.distinctBy { it.name }?.toImmutableList() ?: emptyList<Library>().toImmutableList(),
                ),
                Modifier.fillMaxSize(),
                lazyListState = lazyListState,
                contentPadding = innerPadding,
                colors =
                    LibraryDefaults.libraryColors(
                        licenseChipColors =
                            object : ChipColors {
                                override val containerColor: Color get() = surfaceContainerHighestColor
                                override val contentColor: Color get() = onSurfaceColor
                            },
                    ),
                header = {
                    item {
                        TopAppBar(
                            windowInsets = WindowInsets(0, 0, 0, 0),
                            title = { Text(text = stringResource(Res.string.third_party_libraries), style = typo().titleMedium) },
                            navigationIcon = {
                                Box(Modifier.padding(horizontal = 5.dp)) {
                                    RippleIconButton(SimpIcons.ArrowBackIosNew, Modifier.size(32.dp), true, tint = MaterialTheme.colorScheme.onSurface) {
                                        sheetScope.launch {
                                            sheetState.hide()
                                            showThirdPartyLibraries = false
                                        }
                                    }
                                }
                            },
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun ExpandableSettingGroupCard(
    title: String,
    isExpanded: Boolean,
    backdrop: PlatformBackdrop,
    onToggle: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val arrowRotation by animateFloatAsState(
        targetValue = if (isExpanded) 90f else 270f,
        animationSpec = tween(durationMillis = 240),
        label = "ArrowRotation",
    )

    val cardShape = remember { RoundedCornerShape(22.dp) }
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .settingCleanLiquidGlass(
                    backdrop = backdrop,
                    shape = cardShape,
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onToggle,
                ),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 17.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = title,
                style = typo().titleSmall,
                color = if (isExpanded) MaterialTheme.colorScheme.primary else Color.White,
            )
            Icon(
                imageVector = SimpIcons.ArrowBackIosNew,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.5f),
                modifier =
                    Modifier
                        .size(15.dp)
                        .graphicsLayer { rotationZ = arrowRotation },
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(animationSpec = tween(240)) + fadeIn(animationSpec = tween(240)),
            exit = shrinkVertically(animationSpec = tween(240)) + fadeOut(animationSpec = tween(240)),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = {},
                        )
                        .padding(bottom = 10.dp),
                content = content,
            )
        }
    }
}

@Composable
private fun DelaySection() {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = stringResource(Res.string.audio_delay_description),
            style = typo().bodySmall,
            color = Color.White.copy(alpha = 0.7f),
        )
    }
}

@Composable
private fun ReverbSection() {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = stringResource(Res.string.audio_reverb_description),
            style = typo().bodySmall,
            color = Color.White.copy(alpha = 0.7f),
        )
    }
}

@Composable
private fun SpotifyImportProgressDialog(
    state: ImportState,
    onDismiss: () -> Unit,
) {
    val finished = state is ImportState.Success || state is ImportState.Error
    AlertDialog(
        onDismissRequest = { if (finished) onDismiss() },
        properties = DialogProperties(dismissOnBackPress = finished, dismissOnClickOutside = finished),
        title = {
            Text(
                text =
                    when (state) {
                        is ImportState.Error -> "Import Failed"
                        is ImportState.Success -> "Import Complete"
                        else -> "Importing Spotify Playlist"
                    },
                style = typo().titleSmall,
            )
        },
        text = {
            Column {
                when (state) {
                    is ImportState.Idle -> {}
                    is ImportState.FetchingMetadata -> {
                        Text(text = "Fetching playlist tracks from Spotify...", style = typo().bodyMedium)
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    is ImportState.MatchingTracks -> {
                        Text(
                            text = "Matching tracks (${state.current}/${state.total})...",
                            style = typo().bodyMedium,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = state.songTitle,
                            style = typo().bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { if (state.total > 0) state.current.toFloat() / state.total else 0f },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    is ImportState.CreatingYouTubePlaylist -> {
                        Text(
                            text = "Creating and syncing playlist to your YouTube Music account...",
                            style = typo().bodyMedium,
                        )
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    is ImportState.Success -> {
                        Text(
                            text = "Imported \"${state.playlistName}\" successfully!\nMatched songs: ${state.matchedCount}",
                            style = typo().bodyMedium,
                        )
                    }
                    is ImportState.Error -> {
                        Text(text = state.message, style = typo().bodyMedium, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            if (finished) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(Res.string.ok))
                }
            }
        },
    )
}

@Composable
private fun ImportProgressDialog(
    progress: ImportProgress,
    onDismiss: () -> Unit,
) {
    val finished = progress is ImportProgress.Success || progress is ImportProgress.Error
    AlertDialog(
        onDismissRequest = { if (finished) onDismiss() },
        properties = DialogProperties(dismissOnBackPress = finished, dismissOnClickOutside = finished),
        title = {
            Text(
                text = stringResource(if (progress is ImportProgress.Error) Res.string.import_failed else Res.string.import_data),
                style = typo().titleSmall,
            )
        },
        text = {
            Column {
                when (progress) {
                    is ImportProgress.Preparing -> {
                        Text(text = stringResource(Res.string.import_reading_file), style = typo().bodyMedium)
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    is ImportProgress.Importing -> {
                        Text(text = stringResource(Res.string.import_progress_songs, progress.processed, progress.total), style = typo().bodyMedium)
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { if (progress.total > 0) progress.processed.toFloat() / progress.total else 0f },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    is ImportProgress.Success -> {
                        Text(
                            text = stringResource(Res.string.import_result, progress.result.playlistsCreated, progress.result.songsImported),
                            style = typo().bodyMedium,
                        )
                        if (progress.result.skippedEntries > 0) {
                            Spacer(Modifier.height(8.dp))
                            Text(text = stringResource(Res.string.import_result_skipped, progress.result.skippedEntries), style = typo().bodySmall)
                        }
                    }
                    is ImportProgress.Error -> {
                        Text(text = progress.message, style = typo().bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            if (finished) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(Res.string.ok))
                }
            }
        },
    )
}
