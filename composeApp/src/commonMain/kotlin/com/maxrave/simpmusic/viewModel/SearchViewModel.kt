package com.maxrave.simpmusic.viewModel

import androidx.lifecycle.viewModelScope
import com.maxrave.common.SELECTED_LANGUAGE
import com.maxrave.domain.data.entities.SearchHistory
import com.maxrave.domain.data.model.mood.Mood
import com.maxrave.domain.data.model.searchResult.albums.AlbumsResult
import com.maxrave.domain.data.model.searchResult.artists.ArtistsResult
import com.maxrave.domain.data.model.searchResult.playlists.PlaylistsResult
import com.maxrave.domain.data.model.searchResult.songs.SongsResult
import com.maxrave.domain.data.model.searchResult.videos.VideosResult
import com.maxrave.domain.data.type.SearchResultType
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.repository.HomeRepository
import com.maxrave.domain.repository.SearchRepository
import com.maxrave.domain.utils.Resource
import com.maxrave.domain.utils.toQueryList
import com.maxrave.logger.LogLevel
import com.maxrave.logger.Logger
import com.maxrave.simpmusic.viewModel.base.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.albums
import simpmusic.composeapp.generated.resources.all
import simpmusic.composeapp.generated.resources.artists
import simpmusic.composeapp.generated.resources.featured_playlists
import simpmusic.composeapp.generated.resources.playlists
import simpmusic.composeapp.generated.resources.podcasts
import simpmusic.composeapp.generated.resources.songs
import simpmusic.composeapp.generated.resources.videos

data class SearchScreenState(
    val searchType: SearchType = SearchType.ALL,
    val searchAllResult: List<SearchResultType> = emptyList(),
    val searchSongsResult: List<SongsResult> = emptyList(),
    val searchVideosResult: List<VideosResult> = emptyList(),
    val searchAlbumsResult: List<AlbumsResult> = emptyList(),
    val searchArtistsResult: List<ArtistsResult> = emptyList(),
    val searchPlaylistsResult: List<PlaylistsResult> = emptyList(),
    val searchFeaturedPlaylistsResult: List<PlaylistsResult> = emptyList(),
    val searchPodcastsResult: List<PlaylistsResult> = emptyList(),
    val suggestQueries: List<String> = emptyList(),
    val suggestYTItems: List<SearchResultType> = emptyList(),
)

enum class SearchType {
    ALL,
    SONGS,
    VIDEOS,
    ALBUMS,
    ARTISTS,
    PLAYLISTS,
    FEATURED_PLAYLISTS,
    PODCASTS,
}

fun SearchType.toStringRes(): StringResource =
    when (this) {
        SearchType.ALL -> Res.string.all
        SearchType.SONGS -> Res.string.songs
        SearchType.VIDEOS -> Res.string.videos
        SearchType.ALBUMS -> Res.string.albums
        SearchType.ARTISTS -> Res.string.artists
        SearchType.PLAYLISTS -> Res.string.playlists
        SearchType.FEATURED_PLAYLISTS -> Res.string.featured_playlists
        SearchType.PODCASTS -> Res.string.podcasts
    }

sealed class SearchScreenUIState {
    object Empty : SearchScreenUIState()
    object Loading : SearchScreenUIState()
    object Success : SearchScreenUIState()
    object Error : SearchScreenUIState()
}

class SearchViewModel(
    private val dataStoreManager: DataStoreManager,
    private val searchRepository: SearchRepository,
    private val homeRepository: HomeRepository,
) : BaseViewModel() {
    private val _searchScreenUIState = MutableStateFlow<SearchScreenUIState>(SearchScreenUIState.Empty)
    val searchScreenUIState: StateFlow<SearchScreenUIState> get() = _searchScreenUIState.asStateFlow()

    private val _searchScreenState = MutableStateFlow(SearchScreenState())
    val searchScreenState: StateFlow<SearchScreenState> get() = _searchScreenState.asStateFlow()

    private val _searchHistory: MutableStateFlow<List<String>> = MutableStateFlow(emptyList())
    val searchHistory: StateFlow<List<String>> get() = _searchHistory.asStateFlow()

    private val _moodAndGenres: MutableStateFlow<Mood?> = MutableStateFlow(null)
    val moodAndGenres: StateFlow<Mood?> get() = _moodAndGenres.asStateFlow()

    private val _moodArtwork = MutableStateFlow(emptyMap<String, String>())
    val moodArtwork = _moodArtwork.asStateFlow()

    private val requestedArtwork = mutableSetOf<String>()

    private var searchJob: Job? = null
    private var suggestJob: Job? = null

    var regionCode: String? = null
    var language: String? = null

    init {
        viewModelScope.launch {
            regionCode = dataStoreManager.location.first()
            language = dataStoreManager.getString(SELECTED_LANGUAGE).first()
        }
        getSearchHistory()
        getMoodAndGenres()
    }

    private fun getMoodAndGenres() {
        if (_moodAndGenres.value != null) return
        viewModelScope.launch {
            homeRepository.getMoodAndMomentsData().collect { resource ->
                if (resource is Resource.Success) {
                    _moodAndGenres.value = resource.data
                }
            }
        }
    }

    fun loadMoodArtwork(params: String) {
        if (!requestedArtwork.add(params)) return
        viewModelScope.launch {
            homeRepository.getMoodCategoryArtwork(params).collect { url ->
                if (url != null) {
                    _moodArtwork.update { it + (params to url) }
                }
            }
        }
    }

    private fun getSearchHistory() {
        viewModelScope.launch {
            searchRepository.getSearchHistory().collect { values ->
                if (values.isNotEmpty()) {
                    values.toQueryList().reversed().let { list ->
                        _searchHistory.value = list
                        log("Search history updated: $list")
                    }
                } else {
                    _searchHistory.value = emptyList()
                    log("Search history is empty")
                }
            }
        }
    }

    fun insertSearchHistory(query: String) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return
        viewModelScope.launch {
            searchRepository.insertSearchHistory(SearchHistory(query = cleanQuery)).collectLatest {
                Logger.d(tag, "Inserted search history: $cleanQuery, $it")
                getSearchHistory()
            }
        }
    }

    fun deleteSearchHistory() {
        viewModelScope.launch {
            searchRepository.deleteSearchHistory()
            delay(300)
            getSearchHistory()
        }
    }

    fun searchSongs(query: String) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return
        searchJob?.cancel()
        _searchScreenUIState.value = SearchScreenUIState.Loading
        searchJob =
            viewModelScope.launch {
                searchRepository.getSearchDataSong(cleanQuery).collect { values ->
                    when (values) {
                        is Resource.Success -> {
                            values.data?.let { songsList ->
                                _searchScreenState.update { state ->
                                    state.copy(
                                        searchType = SearchType.SONGS,
                                        searchSongsResult = songsList,
                                    )
                                }
                            }
                            _searchScreenUIState.value = SearchScreenUIState.Success
                        }

                        is Resource.Error -> {
                            _searchScreenUIState.value = SearchScreenUIState.Error
                        }
                    }
                }
            }
    }

    fun searchAll(query: String) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return
        searchJob?.cancel()
        _searchScreenUIState.value = SearchScreenUIState.Loading
        searchJob =
            viewModelScope.launch {
                var song = ArrayList<SongsResult>()
                val video = ArrayList<VideosResult>()
                var album = ArrayList<AlbumsResult>()
                var artist = ArrayList<ArtistsResult>()
                var playlist = ArrayList<PlaylistsResult>()
                var featuredPlaylist = ArrayList<PlaylistsResult>()
                var podcast = ArrayList<PlaylistsResult>()
                val temp: ArrayList<SearchResultType> = ArrayList()

                val job1 =
                    launch {
                        searchRepository.getSearchDataSong(cleanQuery).collect { values ->
                            if (values is Resource.Success) values.data?.let { song = it }
                        }
                    }
                val job2 =
                    launch {
                        searchRepository.getSearchDataArtist(cleanQuery).collect { values ->
                            if (values is Resource.Success) values.data?.let { artist = it }
                        }
                    }
                val job3 =
                    launch {
                        searchRepository.getSearchDataAlbum(cleanQuery).collect { values ->
                            if (values is Resource.Success) values.data?.let { album = it }
                        }
                    }
                val job4 =
                    launch {
                        searchRepository.getSearchDataPlaylist(cleanQuery).collect { values ->
                            if (values is Resource.Success) values.data?.let { playlist = it }
                        }
                    }
                val job5 =
                    launch {
                        searchRepository.getSearchDataVideo(cleanQuery).collect { values ->
                            if (values is Resource.Success) values.data?.let { video.addAll(it) }
                        }
                    }
                val job6 =
                    launch {
                        searchRepository.getSearchDataFeaturedPlaylist(cleanQuery).collect { values ->
                            if (values is Resource.Success) values.data?.let { featuredPlaylist = it }
                        }
                    }
                val job7 =
                    launch {
                        searchRepository.getSearchDataPodcast(cleanQuery).collect { values ->
                            if (values is Resource.Success) values.data?.let { podcast = it }
                        }
                    }
                job1.join()
                job2.join()
                job3.join()
                job4.join()
                job5.join()
                job6.join()
                job7.join()

                try {
                    // YouTube-style order: videos first, then songs and rest
                    temp.addAll(video)
                    temp.addAll(song)
                    temp.addAll(album)
                    temp.addAll(playlist)
                    temp.addAll(featuredPlaylist)
                    temp.addAll(artist)
                    temp.addAll(podcast)

                    _searchScreenState.update { state ->
                        state.copy(
                            searchType = SearchType.ALL,
                            searchAllResult = temp,
                            searchSongsResult = song,
                            searchArtistsResult = artist,
                            searchAlbumsResult = album,
                            searchPlaylistsResult = playlist,
                            searchVideosResult = video,
                            searchFeaturedPlaylistsResult = featuredPlaylist,
                            searchPodcastsResult = podcast,
                        )
                    }
                    _searchScreenUIState.value = SearchScreenUIState.Success
                } catch (e: Exception) {
                    e.printStackTrace()
                    _searchScreenUIState.value = SearchScreenUIState.Error
                }
            }
    }

    fun suggestQuery(query: String) {
        val cleanQuery = query.trim()
        suggestJob?.cancel()
        if (cleanQuery.isEmpty()) {
            _searchScreenState.update { state ->
                state.copy(
                    suggestQueries = emptyList(),
                    suggestYTItems = emptyList(),
                )
            }
            return
        }
        suggestJob =
            viewModelScope.launch {
                delay(300)
                searchRepository.getSuggestQuery(cleanQuery).collect { values ->
                    when (values) {
                        is Resource.Success -> {
                            values.data?.let { suggestData ->
                                _searchScreenState.update { state ->
                                    state.copy(
                                        suggestQueries = suggestData.queries,
                                        suggestYTItems = suggestData.recommendedItems,
                                    )
                                }
                            }
                        }

                        is Resource.Error -> {
                            log("Error fetching suggest queries: ${values.message}", LogLevel.ERROR)
                        }
                    }
                }
            }
    }

    fun searchAlbums(query: String) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return
        searchJob?.cancel()
        _searchScreenUIState.value = SearchScreenUIState.Loading
        searchJob =
            viewModelScope.launch {
                searchRepository.getSearchDataAlbum(cleanQuery).collect { values ->
                    when (values) {
                        is Resource.Success -> {
                            values.data?.let { albumsList ->
                                _searchScreenState.update { state ->
                                    state.copy(
                                        searchType = SearchType.ALBUMS,
                                        searchAlbumsResult = albumsList,
                                    )
                                }
                            }
                            _searchScreenUIState.value = SearchScreenUIState.Success
                        }

                        is Resource.Error -> {
                            _searchScreenUIState.value = SearchScreenUIState.Error
                        }
                    }
                }
            }
    }

    fun searchFeaturedPlaylist(query: String) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return
        searchJob?.cancel()
        _searchScreenUIState.value = SearchScreenUIState.Loading
        searchJob =
            viewModelScope.launch {
                searchRepository.getSearchDataFeaturedPlaylist(cleanQuery).collect { values ->
                    when (values) {
                        is Resource.Success -> {
                            values.data?.let { featuredPlaylistList ->
                                _searchScreenState.update { state ->
                                    state.copy(
                                        searchType = SearchType.FEATURED_PLAYLISTS,
                                        searchFeaturedPlaylistsResult = featuredPlaylistList,
                                    )
                                }
                            }
                            _searchScreenUIState.value = SearchScreenUIState.Success
                        }

                        is Resource.Error -> {
                            _searchScreenUIState.value = SearchScreenUIState.Error
                        }
                    }
                }
            }
    }

    fun searchPodcast(query: String) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return
        searchJob?.cancel()
        _searchScreenUIState.value = SearchScreenUIState.Loading
        searchJob =
            viewModelScope.launch {
                searchRepository.getSearchDataPodcast(cleanQuery).collect { values ->
                    when (values) {
                        is Resource.Success -> {
                            values.data?.let { podcastList ->
                                _searchScreenState.update { state ->
                                    state.copy(
                                        searchType = SearchType.PODCASTS,
                                        searchPodcastsResult = podcastList,
                                    )
                                }
                            }
                            _searchScreenUIState.value = SearchScreenUIState.Success
                        }

                        is Resource.Error -> {
                            _searchScreenUIState.value = SearchScreenUIState.Error
                        }
                    }
                }
            }
    }

    fun searchArtists(query: String) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return
        searchJob?.cancel()
        _searchScreenUIState.value = SearchScreenUIState.Loading
        searchJob =
            viewModelScope.launch {
                searchRepository.getSearchDataArtist(cleanQuery).collect { values ->
                    when (values) {
                        is Resource.Success -> {
                            values.data?.let { artistsList ->
                                _searchScreenState.update { state ->
                                    state.copy(
                                        searchType = SearchType.ARTISTS,
                                        searchArtistsResult = artistsList,
                                    )
                                }
                            }
                            _searchScreenUIState.value = SearchScreenUIState.Success
                        }

                        is Resource.Error -> {
                            _searchScreenUIState.value = SearchScreenUIState.Error
                        }
                    }
                }
            }
    }

    fun searchPlaylists(query: String) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return
        searchJob?.cancel()
        _searchScreenUIState.value = SearchScreenUIState.Loading
        searchJob =
            viewModelScope.launch {
                searchRepository.getSearchDataPlaylist(cleanQuery).collect { values ->
                    when (values) {
                        is Resource.Success -> {
                            values.data?.let { playlistsList ->
                                _searchScreenState.update { state ->
                                    state.copy(
                                        searchType = SearchType.PLAYLISTS,
                                        searchPlaylistsResult = playlistsList,
                                    )
                                }
                            }
                            _searchScreenUIState.value = SearchScreenUIState.Success
                        }

                        is Resource.Error -> {
                            _searchScreenUIState.value = SearchScreenUIState.Error
                        }
                    }
                }
            }
    }

    fun searchVideos(query: String) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return
        searchJob?.cancel()
        _searchScreenUIState.value = SearchScreenUIState.Loading
        searchJob =
            viewModelScope.launch {
                searchRepository.getSearchDataVideo(cleanQuery).collect { values ->
                    when (values) {
                        is Resource.Success -> {
                            values.data?.let { videosList ->
                                _searchScreenState.update { state ->
                                    state.copy(
                                        searchType = SearchType.VIDEOS,
                                        searchVideosResult = videosList,
                                    )
                                }
                            }
                            _searchScreenUIState.value = SearchScreenUIState.Success
                        }

                        is Resource.Error -> {
                            _searchScreenUIState.value = SearchScreenUIState.Error
                        }
                    }
                }
            }
    }

    fun setSearchType(searchType: SearchType) {
        _searchScreenState.update { state ->
            state.copy(searchType = searchType)
        }
    }
}