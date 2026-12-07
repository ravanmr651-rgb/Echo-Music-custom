package echo.music.iad1tya.playback.smart

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CrossmixPlannerTest {
  @Test
  fun lengthPresetsScaleBaseDuration() {
    assertEquals(3250L, CrossmixPlanner.effectiveDurationMs(5f, CrossmixLength.SHORT))
    assertEquals(5000L, CrossmixPlanner.effectiveDurationMs(5f, CrossmixLength.MEDIUM))
    assertEquals(7250L, CrossmixPlanner.effectiveDurationMs(5f, CrossmixLength.LONG))
  }

  @Test
  fun automaticStyleRespondsToEnergyDifference() {
    val settings = CrossmixSettings(style = CrossmixStyle.AUTO, stunts = true)
    assertEquals(
      CrossmixStyle.ENERGY_LIFT,
      CrossmixPlanner.resolveStyle(settings, outgoingLoudness = 0.2, incomingLoudness = 0.5),
    )
    assertEquals(
      CrossmixStyle.CHILL_DROP,
      CrossmixPlanner.resolveStyle(settings, outgoingLoudness = 0.5, incomingLoudness = 0.2),
    )
  }

  @Test
  fun disablingStuntsAvoidsTapeStopStyle() {
    val settings = CrossmixSettings(style = CrossmixStyle.TAPE_STOP, stunts = false)
    assertEquals(CrossmixStyle.SMOOTH_BLEND, CrossmixPlanner.resolveStyle(settings))
  }

  @Test
  fun envelopeIsBoundedAtBothEnds() {
    val start = CrossmixPlanner.sampleEnvelope(CrossmixStyle.SMOOTH_BLEND, 0f)
    val end = CrossmixPlanner.sampleEnvelope(CrossmixStyle.SMOOTH_BLEND, 1f)
    assertEquals(1f, start.outgoingGain, 0.001f)
    assertEquals(0f, start.incomingGain, 0.001f)
    assertEquals(0f, end.outgoingGain, 0.001f)
    assertEquals(1f, end.incomingGain, 0.001f)
    assertTrue(start.duckFactor >= 0f && end.duckFactor >= 0f)
  }
}
