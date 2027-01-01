package com.music.echo.ui.screens.wrapped

import echo.music.iad1tya.db.entities.Event
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class WrappedListeningInsightsTest {
  @Test
  fun countsDistinctActiveDaysAndLongestConsecutiveStreak() {
    val events =
      listOf(
        event("a", "2026-01-01T09:00:00", 60_000L),
        event("b", "2026-01-01T11:00:00", 30_000L),
        event("c", "2026-01-02T10:00:00", 60_000L),
        event("d", "2026-01-03T10:00:00", 60_000L),
        event("e", "2026-01-05T10:00:00", 60_000L),
      )
    val insights = calculateWrappedListeningInsights(events)
    assertEquals(4, insights.activeListeningDays)
    assertEquals(3, insights.longestListeningStreakDays)
  }

  @Test
  fun peakHourUsesTotalListeningTimeAndBreaksTiesByEarlierHour() {
    val events =
      listOf(
        event("a", "2026-01-01T20:05:00", 60_000L),
        event("b", "2026-01-02T20:35:00", 120_000L),
        event("c", "2026-01-02T09:15:00", 180_000L),
      )
    val insights = calculateWrappedListeningInsights(events)
    assertEquals(9, insights.peakListeningHour)
    assertEquals(180_000L, insights.peakListeningHourPlayTimeMs)
  }

  @Test
  fun ignoresEventsWithoutPositivePlayTime() {
    val insights =
      calculateWrappedListeningInsights(
        listOf(
          event("a", "2026-01-01T20:05:00", 0L),
          event("b", "2026-01-02T20:35:00", -10L),
        ),
      )
    assertEquals(0, insights.activeListeningDays)
    assertEquals(0, insights.longestListeningStreakDays)
    assertEquals(null, insights.peakListeningHour)
  }

  private fun event(id: String, timestamp: String, playTimeMs: Long) =
    Event(songId = id, timestamp = LocalDateTime.parse(timestamp), playTime = playTimeMs)
}
