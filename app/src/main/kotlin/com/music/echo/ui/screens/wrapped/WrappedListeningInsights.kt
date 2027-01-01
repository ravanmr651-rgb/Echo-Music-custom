package com.music.echo.ui.screens.wrapped

import echo.music.iad1tya.db.entities.Event
import java.time.LocalDate

/** Listening-pattern metrics calculated only from the user's recorded play-history events. */
internal data class WrappedListeningInsights(
  val activeListeningDays: Int = 0,
  val longestListeningStreakDays: Int = 0,
  val peakListeningHour: Int? = null,
  val peakListeningHourPlayTimeMs: Long = 0L,
)

/**
 * Computes recap metrics from timestamped play events.
 * A day is active when it contains at least one event with positive play time.
 * Peak hour is selected by total listened milliseconds, not by event count.
 */
internal fun calculateWrappedListeningInsights(events: List<Event>): WrappedListeningInsights {
  val playedEvents = events.filter { it.playTime > 0L }
  if (playedEvents.isEmpty()) return WrappedListeningInsights()

  val activeDates = playedEvents.map { it.timestamp.toLocalDate() }.distinct().sorted()
  var longestStreak = 0
  var currentStreak = 0
  var previousDate: LocalDate? = null

  activeDates.forEach { date ->
    val previous = previousDate
    currentStreak = if (previous != null && previous.plusDays(1) == date) currentStreak + 1 else 1
    longestStreak = maxOf(longestStreak, currentStreak)
    previousDate = date
  }

  val hourTotals =
    playedEvents
      .groupBy { it.timestamp.hour }
      .mapValues { (_, hourEvents) -> hourEvents.sumOf { it.playTime } }
  val peakHour =
    hourTotals.entries
      .sortedWith(compareByDescending<Map.Entry<Int, Long>> { it.value }.thenBy { it.key })
      .firstOrNull()

  return WrappedListeningInsights(
    activeListeningDays = activeDates.size,
    longestListeningStreakDays = longestStreak,
    peakListeningHour = peakHour?.key,
    peakListeningHourPlayTimeMs = peakHour?.value ?: 0L,
  )
}
