# AURA Music v1.5.0 — Project NEBULA

Target branch: `feature/aura-v1.5-nebula`
Base: current `main` release (`1.4.11.1`, versionCode 173)
Delivery: feature branch and draft PR only. Do not merge into `main` until the owner explicitly approves.

## Product goal

Turn AURA Music into a premium, futuristic music experience without sacrificing startup time, playback reliability, accessibility, battery life or low/mid-range Android performance.

The upgrade must feel coherent rather than like a collection of disconnected gimmicks. Existing playback, queue, downloads, playlists, accounts, library, lyrics, Android Auto, widgets, EQ, listening history and release signing must remain intact.

## User requirements

- Ultimate futuristic visual and audio experience.
- Smooth scrolling, navigation, player transitions and playback; avoid frame drops and excessive memory, CPU or battery use.
- Optional features must have discoverable user controls in Settings. Use independent toggles or selectors where people may want a different experience.
- Respect Reduce Motion, Data Saver, Android lifecycle, and user-selected appearance/player styles.
- Keep development out of `main`; do not merge this work without explicit approval.

## Current repository audit

The current release already has substantial foundations. Upgrade and reuse these rather than building competing systems:

- **Player visuals:** `ui/player/Player.kt` contains the Apple Music-style background, animated 3D artwork tilt, Canvas playback and AURA visualizer. The player supports multiple background styles.
- **Audio:** `:audio-dsp` and `:dsp-core` modules, existing EQ screens/ViewModels, audio-session access, and spatial/audio effect preference keys.
- **AI and discovery:** `AiPlaylistGenerator`, `AiPlaylistModifier`, AI provider settings, Local Taste Engine, Music Flow and recommendation workers already exist.
- **Lyrics:** a dedicated `:lyrics` module and multiple providers already exist, with synced player lyrics.
- **Listening history:** Wrapped screen, ViewModel, models and share helper already exist.
- **Widgets:** multiple home-screen widget receivers and managers already exist.
- **Automotive:** Media3 MediaSession/MediaLibraryService, automotive manifest metadata and an Android Auto browse implementation already exist. Validate before extending; do not claim new compatibility without device/automulator checks.
- **Settings:** DataStore preferences are declared in `core/.../PreferenceKeys.kt`; Compose settings use the existing `Material3SettingsGroup` / `Material3SettingsItem` pattern and `rememberPreference`.

## Implemented on this branch so far

### Phase 1 — AURA Experience Controls

- Added persistent `Aura3DArtworkEnabledKey` and `AuraAudioVisualizerEnabledKey` preferences, defaulting to enabled to preserve the existing player appearance.
- Added `ReduceMotionKey`, defaulting to false.
- Exposed all three controls in Appearance → Player settings.
- The 3D artwork transition is only composed while playback is active and the effect is enabled.
- The visualizer is not composed when disabled, Reduce Motion is active, Data Saver is active, or the current item is an episode.
- Canvas player artwork is suppressed in Reduce Motion and Data Saver modes.
- Added English setting labels and recorded the feature in `upcomingupdate.json`.


### Phase 4 — AURA AI DJ (initial UX slice)

- Rebrand the existing AI playlist creation dialog as AURA AI DJ.
- Add one-tap Chill, Focus, Workout, Road Trip, Late Night and Feel Good prompt presets.
- Add a persisted AI Settings toggle to show/hide mood shortcuts; prompts remain editable after selection.
- Reuse the existing configured AI provider and the account-free Create from Taste path. Do not add an embedded API key or a new network client.


### Phase 6 — AURA Wrapped playback control

- Added a Settings switch to opt in/out of top-track autoplay.
- Track whether Wrapped actually started playback; on exit pause only that same Wrapped-started track, never unrelated playback.
- Keep all listening statistics and story content local unless the user explicitly shares them.

## Additional NEBULA implementation added

- **Immersive player:** the left/right mini-player swipe now has a capped 3D hinge-fold transform in both player layouts. Existing swipe thresholds and next/previous behavior are preserved.
- **AURA Home title:** the Home wordmark has a 3D tilt, lift and glow. Its DataStore preference is independently switchable and the infinite animation is not composed when disabled, under Reduce Motion, or in Data Saver.
- **AURA Pro EQ:** existing 10-band DSP, advanced mode, AutoEQ headphone profiles and custom presets are retained. New custom presets record the currently detected output route; an opt-in setting watches route changes and applies only a matching saved device profile.
- **AURA Smart Queue:** the existing queue engine already provides persistent queue, auto-load-more, similar-content continuation, persistent shuffle/repeat controls, duplicate prevention and skip-on-error. These controls are grouped under the AURA Smart Queue label; no second queue implementation is introduced.
- **AURA widgets:** the current release already includes multiple player, queue, playlist, recognizer and Aurora Studio widget layouts. Their existing receivers and manager remain the source of truth; avoid duplicate widget receivers.
- **Android Auto:** the existing MediaLibrarySession callback already provides browse hierarchy, suggested/recent content, artwork, voice search, per-item actions and opt-in queue restoration. The setting is now labelled AURA Android Auto Queue Resume; it remains off by default.
- **AURA Wrapped:** year recaps now show average daily listening time. Generated playlists use the same selected period boundaries, including Last Year and All Time, rather than silently using the current year.

These additions reuse existing audio, queue, widget and Media3 systems. Android Auto still requires a real automotive device/emulator smoke test before claiming device-level validation.
## Delivery phases

1. **Experience foundation and performance controls**
   - Finish Settings discoverability, lifecycle gating, regression checks and accessibility review.
   - Preserve current defaults and make every optional visual effect independently configurable.
2. **Immersive player and design system**
   - Refine player transitions, artwork treatment, visualizer modes and AURA theming.
   - Add quality levels (Auto / Battery Saver / Balanced / Immersive) only where they measurably change rendering cost.
   - Avoid continuous animations outside the visible/playing player.
3. **Audio engine and Pro EQ**
   - Audit existing EQ/DSP before adding bands or effects.
   - Improve presets, per-device profiles and optional spatial effects.
   - Keep effects tied to the active audio session; provide a safe fallback when an effect is unsupported.
4. **AURA AI DJ**
   - Build on existing AI provider settings, AI playlist generation and Local Taste Engine.
   - Add mood/activity/genre prompts, preview-before-apply and an explicit queue/playlist action.
   - API-backed behavior must clearly show when a user key/network is required; offer local taste recommendations when offline.
   - Never ship embedded private API keys or require a paid API by default.
5. **Lyrics and smart queue experience**
   - Improve synced/karaoke presentation, search and queue controls using existing providers and player state.
   - Preserve manual queue order, repeat/shuffle semantics and current playback position.
6. **Wrapped, library and widgets**
   - Improve AURA-branded listening stories, share cards and widget customization using existing data models and receivers.
   - Keep listening analytics local unless the user explicitly chooses to share.
7. **Android Auto and final integration**
   - Audit browse hierarchy, artwork, media actions, automotive resource usage and voice-search intents.
   - Validate on emulator/device before announcing new automotive capabilities.
8. **Release hardening**
   - Set versionName to `1.5.0` and increment versionCode only after feature scope is finalized.
   - Run unit tests, build Universal FOSS debug/release CI, inspect APK signing and test install/update behavior.
   - Publish no release automatically; the owner controls release publishing.

## Performance and UX acceptance criteria

- No infinite player animation runs while playback is paused, the player is not composed, or Reduce Motion is enabled.
- Heavy Canvas/video/visualizer layers are gated by user preferences, Data Saver and playback/lifecycle state.
- Do not do network, file I/O, bitmap decoding or database work on the main thread.
- Cancel obsolete work on song changes, navigation and lifecycle changes; bound caches and avoid duplicate background jobs.
- Prefer existing dependencies/components; add dependencies only for a concrete gap.
- Settings switches persist across process restarts and take effect without requiring a restart unless the platform genuinely requires one.
- Accessibility: clear labels, adequate touch targets, readable contrast and reduced-motion behavior.
- Regression checks cover playback start/pause/seek/next, queue state, lyrics, downloads, account login, local library and Android Auto service.

This document is a living implementation plan. A listed phase is not complete until code, tests and validation are present.
