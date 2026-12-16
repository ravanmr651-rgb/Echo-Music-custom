package com.music.echo.ui.screens.wrapped

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.music.innertube.YouTube
import com.music.innertube.models.SongItem
import com.music.innertube.models.WatchEndpoint
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import echo.music.iad1tya.constants.ContentCountryKey
import echo.music.iad1tya.constants.CountryCodeToName
import echo.music.iad1tya.constants.HideVideoSongsKey
import echo.music.iad1tya.constants.LastFMUsernameKey
import echo.music.iad1tya.constants.SpotifyAccountNameKey
import echo.music.iad1tya.db.MusicDatabase
import echo.music.iad1tya.db.entities.PlaylistEntity
import echo.music.iad1tya.db.entities.PlaylistSongMap
import echo.music.iad1tya.db.entities.Song
import echo.music.iad1tya.generate.GenresRepository
import echo.music.iad1tya.generate.TasteProfileProvider
import echo.music.iad1tya.models.toMediaMetadata
import echo.music.iad1tya.playback.PlayerConnection
import echo.music.iad1tya.playback.queues.YouTubeQueue
import echo.music.iad1tya.utils.AppContextHolder
import echo.music.iad1tya.utils.PodcastProgress
import echo.music.iad1tya.utils.PodcastShowStore
import echo.music.iad1tya.utils.dataStore
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

@HiltViewModel
class EchoWrappedViewModel
@Inject
constructor(
  @ApplicationContext private val context: Context,
  val database: MusicDatabase,
  private val genresRepository: GenresRepository,
  private val tasteProfileProvider: TasteProfileProvider,
  private val podcastShowStore: PodcastShowStore,
  private val nowProvider: () -> LocalDateTime,
) : ViewModel() {

  @Inject
  constructor(
    @ApplicationContext context: Context,
    database: MusicDatabase,
    genresRepository: GenresRepository,
    tasteProfileProvider: TasteProfileProvider,
    podcastShowStore: PodcastShowStore,
  ) : this(
    context = context,
    database = database,
    genresRepository = genresRepository,
    tasteProfileProvider = tasteProfileProvider,
    podcastShowStore = podcastShowStore,
    nowProvider = { LocalDateTime.now() },
  )

  private val _selectedRange = MutableStateFlow(WrappedTimeRange.THIS_YEAR)
  val selectedRange: StateFlow<WrappedTimeRange> = _selectedRange.asStateFlow()

  private val _uiState = MutableStateFlow<WrappedUiState>(WrappedUiState.Loading)
  val uiState: StateFlow<WrappedUiState> = _uiState.asStateFlow()

  private val _isPlaylistSaving = MutableStateFlow(false)
  val isPlaylistSaving: StateFlow<Boolean> = _isPlaylistSaving.asStateFlow()

  private val _playlistSaved = MutableStateFlow(false)
  val playlistSaved: StateFlow<Boolean> = _playlistSaved.asStateFlow()

  private val _savedPlaylistId = MutableStateFlow<String?>(null)
  val savedPlaylistId: StateFlow<String?> = _savedPlaylistId.asStateFlow()

  private val _samplingGenre = MutableStateFlow<String?>(null)
  val samplingGenre: StateFlow<String?> = _samplingGenre.asStateFlow()

  private val _samplingTrackLabel = MutableStateFlow<String?>(null)
  val samplingTrackLabel: StateFlow<String?> = _samplingTrackLabel.asStateFlow()

  private val _listeningAgeGuessEvaluation = MutableStateFlow<ListeningAgeGuessEvaluation?>(null)
  val listeningAgeGuessEvaluation: StateFlow<ListeningAgeGuessEvaluation?> =
    _listeningAgeGuessEvaluation.asStateFlow()

  private var activeSampleToken: Long = 0L
  private var activeSampleJob: Job? = null

  init {
    loadWrappedData(WrappedTimeRange.THIS_YEAR)
  }

  fun cancelPendingSamples() {
    activeSampleToken++
    activeSampleJob?.cancel()
    activeSampleJob = null
    _samplingGenre.value = null
  }

  fun setTimeRange(range: WrappedTimeRange) {
    if (_selectedRange.value == range) return
    _selectedRange.value = range
    _playlistSaved.value = false
    _savedPlaylistId.value = null
    _listeningAgeGuessEvaluation.value = null
    loadWrappedData(range)
  }

  fun submitListeningAgeGuess(guess: ListeningAgeGuess) {
    val current = (_uiState.value as? WrappedUiState.Ready)?.data ?: return
    val prev = current.listeningAge.previousAge ?: return
    val currentLabel =
      if (current.timeRange == WrappedTimeRange.ALL_TIME) "All-Time" else current.yearLabel
    _listeningAgeGuessEvaluation.value =
      WrappedAnalytics.evaluateListeningAgeGuess(
        guess = guess,
        actualAge = current.listeningAge.age,
        previousAge = prev,
        currentPeriodLabel = currentLabel,
        previousPeriodLabel = current.listeningAge.previousYearLabel,
      )
  }

  fun sampleGenre(genre: WrappedGenreItem, playerConnection: PlayerConnection?) {
    if (playerConnection == null) return
    val token = ++activeSampleToken
    activeSampleJob?.cancel()
    activeSampleJob = viewModelScope.launch {
      if (_samplingGenre.value == genre.name && playerConnection.isPlaying.value) {
        playerConnection.pause()
        _samplingGenre.value = null
        _samplingTrackLabel.value = null
        return@launch
      }
      _samplingGenre.value = genre.name
      val localSong = genre.sampleSong
      if (localSong != null) {
        if (token != activeSampleToken) return@launch
        _samplingTrackLabel.value = "${localSong.title} · ${localSong.artistsText}"
        playerConnection.playQueue(
          YouTubeQueue(
            endpoint = WatchEndpoint(localSong.id),
            preloadItem = localSong.toMediaMetadata(),
          ),
        )
        return@launch
      }

      // Remote search fallback when no local/event song mapped to the genre
      val searched =
        withContext(Dispatchers.IO) {
          withTimeoutOrNull(3500L) {
            YouTube.search(genre.sampleQuery, YouTube.SearchFilter.FILTER_SONG)
              .getOrNull()
              ?.items
              ?.filterIsInstance<SongItem>()
              ?.firstOrNull()
          }
        }
      if (token != activeSampleToken) return@launch
      if (searched != null) {
        _samplingTrackLabel.value =
          "${searched.title} · ${searched.artists.joinToString(", ") { it.name }}"
        playerConnection.playQueue(
          YouTubeQueue(
            endpoint = WatchEndpoint(searched.id),
            preloadItem = searched.toMediaMetadata(),
          ),
        )
      } else {
        _samplingGenre.value = null
        _samplingTrackLabel.value = null
      }
    }
  }

  fun sampleSong(song: Song, playerConnection: PlayerConnection?) {
    if (playerConnection == null) return
    activeSampleToken++
    activeSampleJob?.cancel()
    activeSampleJob = null
    _samplingGenre.value = null
    _samplingTrackLabel.value = "${song.title} · ${song.artistsText}"
    playerConnection.playQueue(
      YouTubeQueue(
        endpoint = WatchEndpoint(song.id),
        preloadItem = song.toMediaMetadata(),
      ),
    )
  }

  fun sampleSongById(songId: String, title: String, playerConnection: PlayerConnection?) {
    if (playerConnection == null || songId.isBlank()) return
    val token = ++activeSampleToken
    activeSampleJob?.cancel()
    activeSampleJob = viewModelScope.launch {
      val dbSong = withContext(Dispatchers.IO) { database.getSongById(songId) }
      if (token != activeSampleToken) return@launch
      if (dbSong != null) {
        _samplingGenre.value = null
        _samplingTrackLabel.value = "${dbSong.title} · ${dbSong.artistsText}"
        playerConnection.playQueue(
          YouTubeQueue(
            endpoint = WatchEndpoint(dbSong.id),
            preloadItem = dbSong.toMediaMetadata(),
          ),
        )
      } else {
        _samplingGenre.value = null
        _samplingTrackLabel.value = title
        playerConnection.playQueue(YouTubeQueue(endpoint = WatchEndpoint(songId)))
      }
    }
  }

  fun loadWrappedData(range: WrappedTimeRange) {
    viewModelScope.launch(Dispatchers.IO) {
      val loadClearEpoch = WrappedHistoryStore.currentClearEpoch()
      _uiState.value = WrappedUiState.Loading

      val now = LocalDateTime.now()
      val (fromTimeStamp, toTimeStamp, yearLabel) =
        when (range) {
          WrappedTimeRange.THIS_YEAR -> {
            val startOfYear = now.withDayOfYear(1).withHour(0).withMinute(0).withSecond(0)
            Triple(
              startOfYear.toInstant(ZoneOffset.UTC).toEpochMilli(),
              now.toInstant(ZoneOffset.UTC).toEpochMilli(),
              now.year.toString(),
            )
          }
          WrappedTimeRange.LAST_YEAR -> {
            val lastYear = now.minusYears(1)
            val startOfYear = lastYear.withDayOfYear(1).withHour(0).withMinute(0).withSecond(0)
            val endOfYear =
              lastYear.withMonth(12).withDayOfMonth(31).withHour(23).withMinute(59).withSecond(59)
            Triple(
              startOfYear.toInstant(ZoneOffset.UTC).toEpochMilli(),
              endOfYear.toInstant(ZoneOffset.UTC).toEpochMilli(),
              lastYear.year.toString(),
            )
          }
          WrappedTimeRange.ALL_TIME -> {
            Triple(
              0L,
              now.toInstant(ZoneOffset.UTC).toEpochMilli(),
              "All-Time",
            )
          }
        }

      val uniqueSongsCount = database.getUniqueSongCountInRange(fromTimeStamp, toTimeStamp).first()

      // If user doesn't have enough data for the selected period, check all time as fallback
      // recommendation
      if (uniqueSongsCount < 3) {
        val allTimeSongs = database.getUniqueSongCountInRange(0L, Long.MAX_VALUE).first()
        if (range != WrappedTimeRange.ALL_TIME && allTimeSongs >= 3) {
          // Auto fallback to All Time if current year has insufficient listens
          _selectedRange.value = WrappedTimeRange.ALL_TIME
          loadWrappedData(WrappedTimeRange.ALL_TIME)
          return@launch
        }
        _uiState.value =
          WrappedUiState.InsufficientData(
            songsPlayed = uniqueSongsCount,
            minSongsRequired = 3,
          )
        return@launch
      }

      val prefs: Preferences? =
        withTimeoutOrNull(1000L) { runCatching { context.dataStore.data.first() }.getOrNull() }
      val hideVideoSongs = runCatching { prefs?.get(HideVideoSongsKey) }.getOrNull() ?: false

      val totalPlayTimeMs =
        database.getTotalPlayTimeInRange(fromTimeStamp, toTimeStamp).first() ?: 0L
      val uniqueArtistsCount =
        database.getUniqueArtistCountInRange(fromTimeStamp, toTimeStamp).first()
      val uniqueAlbumsCount =
        database.getUniqueAlbumCountInRange(fromTimeStamp, toTimeStamp).first()

      val listeningInsights =
        calculateWrappedListeningInsights(
          database.eventsForPeriod(fromTimeStamp, toTimeStamp).first().map { it.event },
        )

      val topSongsStats =
        database
          .mostPlayedSongsStats(
            fromTimeStamp = fromTimeStamp,
            limit = 50,
            toTimeStamp = toTimeStamp,
          )
          .first()
          .let { list -> if (hideVideoSongs) list.filter { !it.isVideo } else list }

      val topSongs =
        database
          .mostPlayedSongs(
            fromTimeStamp = fromTimeStamp,
            limit = 50,
            toTimeStamp = toTimeStamp,
            hideVideoSongs = hideVideoSongs,
          )
          .first()

      val topArtists =
        database
          .mostPlayedArtists(
            fromTimeStamp = fromTimeStamp,
            limit = 10,
            toTimeStamp = toTimeStamp,
          )
          .first()

      val artistStatsRows =
        database
          .mostPlayedArtistStatsInRange(
            fromTimeStamp = fromTimeStamp,
            toTimeStamp = toTimeStamp,
            limit = 10,
          )
          .first()

      val topAlbums =
        database
          .mostPlayedAlbums(
            fromTimeStamp = fromTimeStamp,
            limit = 10,
            toTimeStamp = toTimeStamp,
          )
          .first()

      val topSong = topSongs.firstOrNull()
      val topSongStat =
        topSongsStats.firstOrNull { it.id == topSong?.id } ?: topSongsStats.firstOrNull()
      val topArtist = topArtists.firstOrNull()
      val topAlbum = topAlbums.firstOrNull()

      val totalMinutes = totalPlayTimeMs / 60000L
      val daysInRange =
        when (range) {
          WrappedTimeRange.THIS_YEAR -> now.dayOfYear.toLong().coerceAtLeast(1L)
          WrappedTimeRange.LAST_YEAR -> now.minusYears(1).toLocalDate().lengthOfYear().toLong()
          WrappedTimeRange.ALL_TIME -> 0L
        }
      val averageDailyMinutes =
        if (daysInRange > 0L) totalMinutes / daysInRange else 0L
      val dominantVibe =
        when {
          totalMinutes > 5000L -> "Certified Audiophile"
          uniqueArtistsCount > 30 -> "Musical Nomad"
          uniqueSongsCount > 100 -> "Infinite Playlist Curator"
          topArtist != null && (topArtist.timeListened ?: 0) > (totalPlayTimeMs / 3) ->
            "Devoted Superfan"
          else -> "Sonic Explorer"
        }
      val monthlyReceipts =
        WrappedAnalytics.buildMonthlyReceipts(
          events = events,
          playlistSongMaps = allPlaylistMaps,
          playlistNamesById = playlistMetaMap,
          podcastEpisodes = allPodcastEntries,
          targetYear = targetYearForReceipts,
        )

      // Slide 14: Year as a Book
      val userDisplayName =
        prefs?.get(SpotifyAccountNameKey)?.takeIf { it.isNotBlank() }
          ?: prefs?.get(LastFMUsernameKey)?.takeIf { it.isNotBlank() }
      val activeMonthsCount = monthlyReceipts.itemsFor(ReceiptCategory.SONGS).size.coerceAtLeast(1)
      val yearBook =
        WrappedAnalytics.generateYearBook(
          yearLabel = yearLabel,
          topGenres = top5Genres,
          soundStatus = soundStatus,
          topArtistName = topArtist?.title,
          topSongTitle = topSong?.title,
          peakMonthLabel = circadian.peakMonthLabel,
          activeMonthsCount = activeMonthsCount,
          uniqueSongsCount = uniqueSongsCount,
          totalMinutes = totalMinutes,
          listeningAge = listeningAge,
          authorName = userDisplayName,
        )

      // Slide 17: Thank You Message
      val topPod = groupedPodcasts.firstOrNull()
      val topArtistEntry = richArtists.firstOrNull()
      val thankYouNote =
        ThankYouProfile(
          topArtistName = topArtist?.title ?: "Your Favorite Artists",
          topArtistAvatarUrl = topArtist?.thumbnailUrl ?: topSong?.thumbnailUrl,
          artistMinutes = topArtistEntry?.minutesListened ?: totalMinutes,
          artistMessage =
            if (topArtist != null) {
              "Thank you for spinning ${topArtist.title} for ${topArtistEntry?.minutesListened ?: 0} minutes this year — every late-night queue and full-volume chorus meant everything."
            } else {
              "Thank you for pressing play on Echo Music every day this year."
            },
          runnerUpArtistNames = topArtists.drop(1).take(3).map { it.title },
          topPodcastShowName = topPod?.showName,
          podcastHostAvatarUrl = topPod?.thumbnailUrl,
          podcastMinutes = totalPodcastMinutes,
          podcastMessage =
            if (topPod != null) {
              "\"Thanks for tuning into ${topPod.showName} (${totalPodcastMinutes}m tracked episode progress) — see you on the next episode.\""
            } else {
              "Ready for deeper stories next year? Explore podcast shows inside Echo Music whenever you want a break between tracks."
            },
        )

      val wrappedData =
        WrappedData(
          timeRange = range,
          yearLabel = yearLabel,
          totalPlayTimeMs = totalPlayTimeMs,
          totalMinutes = totalMinutes,
          averageDailyMinutes = averageDailyMinutes,
          uniqueSongsCount = uniqueSongsCount,
          uniqueArtistsCount = uniqueArtistsCount,
          uniqueAlbumsCount = uniqueAlbumsCount,
          topSong = topSong,
          topSongStats = topSongStat,
          top5Songs = topSongs.take(5),
          top5SongsStats = topSongsStats.take(5),
          topArtist = topArtist,
          top5Artists = topArtists.take(5),
          topAlbum = topAlbum,
          top5Albums = topAlbums.take(5),
          activeListeningDays = listeningInsights.activeListeningDays,
          longestListeningStreakDays = listeningInsights.longestListeningStreakDays,
          peakListeningHour = listeningInsights.peakListeningHour,
          peakListeningHourPlayTimeMs = listeningInsights.peakListeningHourPlayTimeMs,
          dominantVibe = dominantVibe,
        )
      }

      _uiState.value = WrappedUiState.Ready(wrappedData)

      // Opportunistically enrich missing release years in background and refresh Listening Age
      hydrateMissingYearsAndUpdate(
        wrappedData = wrappedData,
        topSongs = topSongs.take(8),
        songsWithTime = songsWithTime,
        referenceYear = referenceYear,
        range = range,
        loadClearEpoch = loadClearEpoch,
      )
    }
  }

  private fun resolveUsableReleaseYear(
    song: Song,
    referenceYear: Int,
    fallbackYear: Int? = null,
  ): Int? =
    listOf(song.song.year, song.album?.year, song.song.date?.year, fallbackYear).firstOrNull {
      candidate ->
      candidate != null && candidate in 1945..referenceYear
    }

  private suspend fun computePreviousYearDbAge(currentYear: Int): Pair<Int, String>? {
    val prevYear = currentYear - 1
    val start = LocalDateTime.of(prevYear, 1, 1, 0, 0).toInstant(ZoneOffset.UTC).toEpochMilli()
    val end =
      LocalDateTime.of(prevYear, 12, 31, 23, 59, 59).toInstant(ZoneOffset.UTC).toEpochMilli()
    val prevSongs = database.mostPlayedSongs(start, limit = 15, toTimeStamp = end).first()
    if (prevSongs.size < 2) return null
    val stats = database.mostPlayedSongsStats(start, limit = 15, toTimeStamp = end).first()
    val signals = prevSongs.map { s ->
      val w = stats.firstOrNull { it.id == s.id }?.timeListened ?: s.song.totalPlayTime
      TrackReleaseSignal(
        title = s.title,
        artistName = s.artistsText,
        releaseYear = resolveUsableReleaseYear(s, prevYear),
        playTimeMs = w.coerceAtLeast(30_000L),
      )
    }
    val ageRes = WrappedAnalytics.computeListeningAge(signals, prevYear)
    return ageRes.age to prevYear.toString()
  }

  private suspend fun fetchArtistGenreTags(artistNames: List<String>): Map<String, List<String>> =
    coroutineScope {
      artistNames
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinct()
        .map { artist ->
          async {
            val tags =
              withTimeoutOrNull(1500L) {
                  runCatching { genresRepository.genresForTrack("wrapped|$artist") }.getOrNull()
                }
                .orEmpty()
            artist.lowercase() to tags
          }
        }
        .map { it.await() }
        .toMap()
    }

  private suspend fun hydrateMissingYearsAndUpdate(
    wrappedData: WrappedData,
    topSongs: List<Song>,
    songsWithTime: List<Pair<Song, Long>>,
    referenceYear: Int,
    range: WrappedTimeRange,
    loadClearEpoch: Long,
  ) {
    val missing = topSongs.filter { resolveUsableReleaseYear(it, referenceYear) == null }.take(5)
    if (missing.isEmpty()) return

    val verifiedYears = mutableMapOf<String, Int>()
    val estimatedUploadYears = mutableMapOf<String, Int>()
    for (song in missing) {
      val (verifiedYear, uploadYear) =
        withTimeoutOrNull(1800L) {
          val albumYear =
            song.song.albumId?.let { albumId ->
              YouTube.album(albumId, withSongs = false).getOrNull()?.album?.year
            }
          if (albumYear != null && albumYear in 1945..referenceYear) {
            song.song.albumId?.let { database.updateAlbumYearIfMissing(it, albumYear) }
            albumYear to null
          } else {
            val mediaInfo = YouTube.getMediaInfo(song.id).getOrNull()
            val parsedUpload =
              mediaInfo?.uploadDate?.let { raw ->
                Regex("(19|20)\\d{2}").find(raw)?.value?.toIntOrNull()?.takeIf {
                  it in 1945..referenceYear
                }
              }
            null to parsedUpload
          }
        } ?: (null to null)

      if (verifiedYear != null) {
        database.updateSongYearIfMissing(song.id, verifiedYear)
        verifiedYears[song.id] = verifiedYear
      } else if (uploadYear != null) {
        // Keep upload-year heuristics in memory only; never persist uploadDate as release year.
        estimatedUploadYears[song.id] = uploadYear
      }
    }

    if (verifiedYears.isEmpty() && estimatedUploadYears.isEmpty()) return
    if (WrappedHistoryStore.currentClearEpoch() != loadClearEpoch) return

    val refreshedSignals = songsWithTime.map { (song, weightMs) ->
      TrackReleaseSignal(
        title = song.title,
        artistName = song.artistsText,
        releaseYear =
          resolveUsableReleaseYear(
            song = song,
            referenceYear = referenceYear,
            fallbackYear = verifiedYears[song.id] ?: estimatedUploadYears[song.id],
          ),
        playTimeMs = weightMs,
      )
    }
    val updatedAge =
      WrappedAnalytics.computeListeningAge(
        tracks = refreshedSignals,
        referenceYear = referenceYear,
        previousAge = wrappedData.listeningAge.previousAge,
        previousYearLabel = wrappedData.listeningAge.previousYearLabel,
        fallbackGenres = wrappedData.top5Genres.map { it.name },
      )
    val latest = (_uiState.value as? WrappedUiState.Ready)?.data ?: return
    if (
      latest.timeRange == wrappedData.timeRange &&
        _listeningAgeGuessEvaluation.value == null &&
        WrappedHistoryStore.currentClearEpoch() == loadClearEpoch
    ) {
      _uiState.value = WrappedUiState.Ready(latest.copy(listeningAge = updatedAge))
      if (range == WrappedTimeRange.THIS_YEAR) {
        WrappedHistoryStore.saveSnapshot(
          context = context,
          year = referenceYear,
          snapshot =
            SavedWrappedSnapshot(
              year = referenceYear,
              listeningAge = updatedAge.age,
              totalMinutes = latest.totalMinutes,
              topArtistName = latest.topArtist?.title,
              topSongTitle = latest.topSong?.title,
              soundStatusName = latest.soundStatus.headline,
              savedAtMillis = System.currentTimeMillis(),
            ),
          expectedClearEpoch = loadClearEpoch,
        )
      }
    }
  }

  fun createWrappedPlaylist(data: WrappedData, onComplete: (Boolean) -> Unit) {
    if (_isPlaylistSaving.value) return
    _isPlaylistSaving.value = true

    viewModelScope.launch(Dispatchers.IO) {
      try {
        val playlistName = "Your ${data.yearLabel} Wrapped"
        val playlistEntity =
          PlaylistEntity(
            name = playlistName,
            bookmarkedAt = LocalDateTime.now(),
            isLocal = true,
            isEditable = true,
          )
        database.insert(playlistEntity)
        val playlistId = playlistEntity.id

        val now = LocalDateTime.now()
        val (playlistFrom, playlistTo) =
          when (data.timeRange) {
            WrappedTimeRange.THIS_YEAR ->
              Pair(
                now.withDayOfYear(1).withHour(0).withMinute(0).withSecond(0)
                  .toInstant(ZoneOffset.UTC).toEpochMilli(),
                now.toInstant(ZoneOffset.UTC).toEpochMilli(),
              )
            WrappedTimeRange.LAST_YEAR -> {
              val lastYear = now.minusYears(1)
              Pair(
                lastYear.withDayOfYear(1).withHour(0).withMinute(0).withSecond(0)
                  .toInstant(ZoneOffset.UTC).toEpochMilli(),
                lastYear.withMonth(12).withDayOfMonth(31).withHour(23).withMinute(59).withSecond(59)
                  .toInstant(ZoneOffset.UTC).toEpochMilli(),
              )
            }
            WrappedTimeRange.ALL_TIME ->
              Pair(0L, now.toInstant(ZoneOffset.UTC).toEpochMilli())
          }

        val songsToInsert =
          if (data.top5Songs.isNotEmpty()) {
            database
              .mostPlayedSongs(
                fromTimeStamp = playlistFrom,
                limit = 50,
                toTimeStamp = playlistTo,
              )
              .first()
              .ifEmpty { data.top5Songs }
          } else {
            emptyList()
          }

        songsToInsert.take(50).forEachIndexed { index, song ->
          database.insert(
            PlaylistSongMap(playlistId = playlistId, songId = song.id, position = index),
          )
        }

        _playlistSaved.value = true
        _isPlaylistSaving.value = false
        if (_selectedRange.value == data.timeRange) {
          _savedPlaylistId.value = playlistId
          _playlistSaved.value = true
        }
        withContext(Dispatchers.Main) {
          onComplete(true)
        }
      } catch (e: Exception) {
        _isPlaylistSaving.value = false
        withContext(Dispatchers.Main) {
          onComplete(false)
        }
      }
    }
  }

  private data class RangeBounds(
    val fromMs: Long,
    val toMs: Long,
    val label: String,
    val referenceYear: Int,
  )

  private fun computeRangeBounds(range: WrappedTimeRange, now: LocalDateTime): RangeBounds =
    when (range) {
      WrappedTimeRange.THIS_YEAR -> {
        val startOfYear = now.withDayOfYear(1).withHour(0).withMinute(0).withSecond(0)
        RangeBounds(
          fromMs = startOfYear.toInstant(ZoneOffset.UTC).toEpochMilli(),
          toMs = now.toInstant(ZoneOffset.UTC).toEpochMilli(),
          label = now.year.toString(),
          referenceYear = now.year,
        )
      }
      WrappedTimeRange.LAST_YEAR -> {
        val lastYear = now.minusYears(1)
        val startOfYear = lastYear.withDayOfYear(1).withHour(0).withMinute(0).withSecond(0)
        val endOfYear =
          lastYear.withMonth(12).withDayOfMonth(31).withHour(23).withMinute(59).withSecond(59)
        RangeBounds(
          fromMs = startOfYear.toInstant(ZoneOffset.UTC).toEpochMilli(),
          toMs = endOfYear.toInstant(ZoneOffset.UTC).toEpochMilli(),
          label = lastYear.year.toString(),
          referenceYear = lastYear.year,
        )
      }
      WrappedTimeRange.ALL_TIME -> {
        RangeBounds(
          fromMs = 0L,
          toMs = now.toInstant(ZoneOffset.UTC).toEpochMilli(),
          label = "All-Time",
          referenceYear = now.year,
        )
      }
    }
}
