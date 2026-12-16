package com.music.echo.ui.screens.wrapped

import androidx.compose.runtime.Immutable
import echo.music.iad1tya.db.entities.Album
import echo.music.iad1tya.db.entities.Artist
import echo.music.iad1tya.db.entities.Song
import echo.music.iad1tya.db.entities.SongWithStats

enum class WrappedTimeRange(val label: String) {
  THIS_YEAR("This Year"),
  LAST_YEAR("Last Year"),
  ALL_TIME("All Time"),
}

enum class WrappedSlideKind(val title: String) {
  INTRO_TRACK("Intro Track"),
  TOTAL_MINUTES("Total Minutes"),
  LISTENING_AGE("Listening Age"),
  SOUND_STATUS("Sound Status"),
  GENRE_STATS("Top Genres"),
  SONG_STATS("Song Stats"),
  TOP_SONG_JOURNEY("Song Journey"),
  ALBUM_STATS("Album Crate"),
  TOP_PLAYLISTS("Top Playlists"),
  PODCAST_STATS("Podcast Stats"),
  ARTIST_STATS("Artist Stats"),
  ARTIST_TRADING_CARDS("Trading Cards"),
  LISTENING_PLACE("Listening Place"),
  YEAR_AS_BOOK("Year as a Book"),
  TIME_MACHINE("Time Machine"),
  LISTENING_RECEIPTS("Receipts"),
  THANK_YOU("Thank You"),
  SUMMARY_POSTER("Your Poster"),
}

enum class ListeningAgeGuess {
  OLDER,
  SAME,
  YOUNGER,
}

enum class SoundStatusType(
  val title: String,
  val subtitle: String,
  val badgeLabel: String,
) {
  NIGHT_FREQUENCY(
    title = "The Night Frequency",
    subtitle = "Most alive after midnight",
    badgeLabel = "LATE NIGHT",
  ),
  DEEP_CRATE_DIGGER(
    title = "The Deep Crate Digger",
    subtitle = "Chasing hidden gems across scenes",
    badgeLabel = "EXPLORER",
  ),
  INFINITE_LOOPER(
    title = "The Infinite Looper",
    subtitle = "When a track hits, it stays on repeat",
    badgeLabel = "HIGH REPLAY",
  ),
  DAYBREAK_VOYAGER(
    title = "The Daybreak Voyager",
    subtitle = "Soundtracking early mornings & streaks",
    badgeLabel = "SUNRISE",
  ),
  STORY_SEEKER(
    title = "The Story Seeker",
    subtitle = "Full albums, long episodes, deep listening",
    badgeLabel = "LONG-FORM",
  ),
  MAINSTAGE_DEVOTEE(
    title = "The Mainstage Devotee",
    subtitle = "Ride-or-die loyalty to your favorites",
    badgeLabel = "SUPERFAN",
  ),
}

enum class ReceiptCategory(val label: String) {
  SONGS("Songs"),
  ARTISTS("Artists"),
  ALBUMS("Albums"),
  PLAYLISTS("Playlists"),
  PODCASTS("Podcasts"),
}

enum class ListeningPlaceAtmosphere {
  NEON_CITY,
  COASTAL_HORIZON,
  MIDNIGHT_LOFT,
  FOREST_CABIN,
  UNDERGROUND_CLUB,
  SUNLIT_CAFE,
}

@Immutable
data class DecadeBucket(
  val decadeLabel: String,
  val sharePercent: Int,
)

@Immutable
data class ListeningAgeResult(
  val age: Int,
  val weightedReleaseYear: Int,
  val eraLabel: String,
  val eraSharePercent: Int,
  val decadeBreakdown: List<DecadeBucket>,
  val tracksWithYearCount: Int,
  val isEstimatedFromFallback: Boolean,
  val previousAge: Int? = null,
  val previousYearLabel: String? = null,
  val ageDelta: Int? = null,
  val ageInsight: String = "",
)

@Immutable
data class ListeningAgeGuessEvaluation(
  val guess: ListeningAgeGuess,
  val actualDirection: ListeningAgeGuess,
  val isCorrect: Boolean,
  val headline: String,
  val detail: String,
)

@Immutable
data class SoundStatusTrait(
  val label: String,
  val percent: Int,
)

@Immutable
data class SoundStatusProfile(
  val type: SoundStatusType,
  val headline: String,
  val description: String,
  val reasonLine: String,
  val traits: List<SoundStatusTrait>,
)

@Immutable
data class WrappedGenreItem(
  val name: String,
  val sharePercent: Int,
  val songCount: Int,
  val sampleSong: Song? = null,
  val sampleQuery: String = name,
)

@Immutable
data class SongJourneyItem(
  val rank: Int,
  val song: Song,
  val playCount: Int,
  val minutesListened: Long,
  val discoveredDateLabel: String,
  val peakMonthLabel: String,
)

@Immutable
data class AlbumEntry(
  val album: Album,
  val playCount: Int,
  val minutesListened: Long,
)

@Immutable
data class AlbumCrateInfo(
  val album: Album,
  val tracks: List<Song>,
  val releaseYear: Int?,
  val playCount: Int,
  val minutesListened: Long,
  val totalTracksCount: Int,
)

@Immutable
data class WrappedPlaylistEntry(
  val id: String,
  val browseId: String? = null,
  val name: String,
  val thumbnailUrl: String? = null,
  val songCount: Int,
  val songsPlayed: Int,
  val playCount: Int,
  val minutesListened: Long,
  val isUserMix: Boolean,
  val sampleSongId: String? = null,
)

@Immutable
data class WrappedPodcastEntry(
  val id: String,
  val title: String,
  val showName: String,
  val showBrowseId: String? = null,
  val thumbnailUrl: String? = null,
  val minutesListened: Long,
  val episodeCount: Int,
  val completedEpisodes: Int,
)

@Immutable
data class WrappedArtistEntry(
  val artist: Artist,
  val playCount: Int,
  val minutesListened: Long,
  val uniqueSongsPlayed: Int,
  val isNewlyDiscovered: Boolean,
  val fanPercentileLabel: String,
  val discoveredDateLabel: String? = null,
  val topSongForArtist: Song? = null,
)

@Immutable
data class ArtistTradingCardData(
  val rank: Int,
  val artistId: String,
  val artistName: String,
  val thumbnailUrl: String? = null,
  val minutesListened: Long,
  val playCount: Int,
  val uniqueSongsPlayed: Int,
  val signatureTrackTitle: String,
  val signatureTrackId: String? = null,
  val fanTierLabel: String,
  val rarityLabel: String,
  val discoveryLabel: String,
  val primaryGenre: String,
)

@Immutable
data class ListeningPlaceProfile(
  val placeName: String,
  val regionLabel: String,
  val vibeTagline: String,
  val description: String,
  val matchedSignals: List<String>,
  val atmosphere: ListeningPlaceAtmosphere,
  val provenanceNote: String,
)

@Immutable
data class YearBookSummary(
  val title: String,
  val subtitle: String,
  val editionLabel: String,
  val authorLabel: String,
  val chapterCount: Int,
  val pageCount: Int,
  val blurb: String,
  val chapters: List<String>,
)

@Immutable
data class TimeMachineYear(
  val year: Int,
  val totalMinutes: Long,
  val uniqueSongs: Int,
  val uniqueArtists: Int,
  val topSongTitle: String? = null,
  val topArtistName: String? = null,
)

@Immutable
data class TimeMachineSummary(
  val memberSinceLabel: String,
  val years: List<TimeMachineYear>,
  val growthLabel: String,
  val isSingleYearOrigin: Boolean,
)

@Immutable
data class ReceiptLineItem(
  val monthNumber: Int,
  val monthShort: String,
  val monthFull: String,
  val primaryLabel: String,
  val secondaryLabel: String,
  val quantityLabel: String,
  val minutesListened: Long,
  val thumbnailUrl: String? = null,
)

@Immutable
data class MonthlyReceiptsData(
  val byCategory: Map<ReceiptCategory, List<ReceiptLineItem>>,
) {
  fun itemsFor(category: ReceiptCategory): List<ReceiptLineItem> = byCategory[category].orEmpty()
}

@Immutable
data class ThankYouProfile(
  val topArtistName: String,
  val topArtistAvatarUrl: String? = null,
  val artistMinutes: Long,
  val artistMessage: String,
  val runnerUpArtistNames: List<String> = emptyList(),
  val topPodcastShowName: String? = null,
  val podcastHostAvatarUrl: String? = null,
  val podcastMinutes: Long = 0L,
  val podcastMessage: String,
)

@Immutable
data class WrappedData(
  val timeRange: WrappedTimeRange,
  val yearLabel: String,
  val totalPlayTimeMs: Long,
  val totalMinutes: Long = totalPlayTimeMs / 60000L,
  val averageDailyMinutes: Long = 0L,
  val uniqueSongsCount: Int,
  val uniqueArtistsCount: Int,
  val uniqueAlbumsCount: Int,
  val topSong: Song?,
  val topSongStats: SongWithStats?,
  val top5Songs: List<Song>,
  val top5SongsStats: List<SongWithStats>,
  val topArtist: Artist?,
  val top5Artists: List<Artist>,
  val topAlbum: Album?,
  val top5Albums: List<Album>,
  val activeListeningDays: Int = 0,
  val longestListeningStreakDays: Int = 0,
  val peakListeningHour: Int? = null,
  val peakListeningHourPlayTimeMs: Long = 0L,
  val dominantVibe: String = "Diverse Explorer",
)

sealed interface WrappedUiState {
  object Loading : WrappedUiState

  data class InsufficientData(
    val songsPlayed: Int,
    val minSongsRequired: Int = 3,
  ) : WrappedUiState

  data class Ready(val data: WrappedData) : WrappedUiState
}
