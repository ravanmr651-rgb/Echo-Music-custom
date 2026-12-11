# Echo Music Design Guidelines

Echo Music follows a **custom, modern aesthetic** that blends some Material Design principles with unique, iOS-inspired patterns. 

This document is the definitive guide for designing and implementing UI in the Echo Music codebase. All new UI work and refactors must follow these custom principles rather than strictly adhering to Google's Material Design 3 spec.

---

## 1. Color System & Theming

We use a dynamic color system, but apply it in a custom way to achieve a unique look.

### Dynamic Color & Seed
*   **Dynamic First:** Colors must come from `MaterialTheme.colorScheme`. For devices running Android 12+, dynamic system colors are extracted. On older devices, the default theme seed `0xFFED5564` is used to generate the palette using `materialKolor`.
*   **Translucency:** A core part of the Echo Music look is translucent surfaces. For example, cards often use `surfaceVariant.copy(alpha = 0.3f)` rather than solid M3 container colors.

### Semantic Color Roles
Use the correct semantic color roles as defined by our theme:
*   **Primary (`primary` / `onPrimary`):** Used for the most prominent components across the app, active states, and filled buttons.
*   **Surface (`surface` / `onSurface`):** Backgrounds for the app and solid menus.
*   **Translucent Surfaces:** Custom translucent backgrounds (like `surfaceVariant.copy(alpha = 0.3f)`) are heavily used for cards, segmented buttons, and grouped lists to create a softer, layered aesthetic.

---

## 2. Liquid Glass System (Glassmorphism)

A signature part of Echo Music's design is the **Liquid Glass** effect, which provides high-quality blur, refraction, and translucency to navigation bars, headers, and media players.

### Core Implementation
The Liquid Glass effect is driven by a custom `Modifier.liquidGlass()` extension found in `GlassEffect.kt`. It utilizes a heavily customized RenderEffect pipeline (available on Android 12 / API 31+) over a recorded `Backdrop`.

```kotlin
// Basic Usage
Modifier.liquidGlass(
    config = LocalGlassEffectConfig.current,
    shape = RoundedCornerShape(24.dp),
    applyEdgeEffects = true // Set to false for full-screen surfaces
)
```

### Technical Details & Parameters

1. **Backdrop Resolution Scaling:** To maintain high performance, the glass surface records and processes its backdrop at a lower resolution (down to `33%`), relying on the blur to hide the upscaling. The `glassResolutionScale` function dynamically adjusts this based on the requested blur radius.
2. **API Requirements:** Glass requires Android 12 (`Build.VERSION_CODES.S`). Devices on older versions gracefully fall back to solid/standard transparency by checking `isGlassSupported()`.
3. **Lens Refraction (Edge Effects):** Small pills (like floating bottom bars) read as physical glass by applying edge effects. These include lens refraction (`lensHeight`, `lensAmount`), a specular highlight rim (`Highlight.Default`), and a drop shadow (`Shadow.Default`). **Note:** These are enabled via `applyEdgeEffects = true` and rely on `CornerBasedShape`s. (Using a non-corner-based shape throws `UnsupportedOperationException`).
4. **Full-Screen Blur Tuning:** For large surfaces like the full-screen player background, edge effects should be disabled (`applyEdgeEffects = false`) to avoid a stray band of light. Instead, they use a `PLAYER_BLUR_MULTIPLIER` (4x the standard pill blur) to match the deep-blurred material seen in Apple Music.

### Color and Vibrancy
*   **Vibrancy:** Configurable saturation multiplier (default `1.5x` saturation) applies directly via `colorControls` RenderEffect.
*   **Surface Tint:** Apple's glass is typically a light material on light content and dark on dark. If `surfaceTintColor` is unspecified, it defaults to `0xFFFAFAFA` for light mode and `0xFF121212` for dark mode, layered with a typical `surfaceOpacity` of `0.4f`.
*   **Flat Integration:** Action buttons (like FABs or overflow menus) placed on top of Liquid Glass surfaces must use flat elevations (`elevation = 0.dp`). M3 drop shadows interact poorly with translucent layers and will render as ugly dark blobs beneath the component.

---

## 3. Components in Detail

Do NOT strictly force Material 3 components if they break the app's custom aesthetic. Match the existing components found in the app.

### Buttons & Controls
*   **Segmented Controls:** We frequently use custom segmented buttons (e.g., Row with rounded buttons) rather than M3 standard tabs or segmented buttons.
*   **Rounded Shapes:** Elements heavily lean towards large corner radii (`RoundedCornerShape(24.dp)` or `CircleShape`), providing a friendlier, softer UI.
*   **Settings Groups:** We use a grouped-list style (similar to iOS Settings) by encapsulating lists within a `surfaceContainerHighest` card with `24.dp` corners, rather than separate pill cards.

### Cards & Surfaces
*   **Custom Cards:** Unlike standard M3 cards (which use solid `surfaceContainer` colors), Echo Music cards typically use:
    *   *Container:* `surfaceVariant.copy(alpha = 0.3f)`
    *   *Shape:* `RoundedCornerShape(24.dp)` or `28.dp`
    *   *Elevation:* 0.dp (flat, translucent look).
*   Grouped items within cards are a common pattern.

### Navigation & Headers
*   **Top App Bars:** We often use custom implementations or standard `TopAppBar` rather than `LargeTopAppBar`. Headers are sometimes manually placed over scrolling content with custom fade-in animations rather than using standard M3 `Scaffold` scroll behaviors.
*   **Bottom Navigation Bar:** Custom floating tab bars (`ui/component/floatingtabbar/`) are preferred over the standard M3 `NavigationBar`.

---

## 4. Typography & Iconography

*   **Typography:** Always use `MaterialTheme.typography` but respect the app's established font weights and sizes. Echo Music leans towards bold, expressive headers and softer, highly legible body text.
*   **Iconography:** We use a mix of Material Symbols/Icons Extended (`androidx.compose.material.material-icons-extended`) and custom SVG drawables. Check `scripts/compose_svg_drawable.py` and existing drawables before importing new vector assets to avoid duplication.

---

## 5. Extending the Design System

Before adding a brand new UI component, always check `ui/component/` to see if an existing one already implements our conventions.

**Key Rule:** When working on UI, **look at the existing screens** (like the original Listen Together or Settings screens) and copy their specific visual style, spacing, and modifier chains. Do NOT refactor existing screens to match standard Material 3 unless explicitly requested. Our custom aesthetic takes precedence over M3 guidelines.


## Music Flow

Vertical swipe discovery, laid out like a Resso-style "For You" page (interaction pattern only — no copied assets).

*   **Full-bleed artwork:** Black base, the artwork blurred (`blur(80.dp)` on API 31+) as a tinted backdrop, and the sharp artwork as a centred square with 24dp side padding and 24dp rounded corners. A page-wide scrim darkens the top (0.45) and bottom (0.8 → 0.95) for text contrast. Muted Canvas replaces the square on the active playing page only.
*   **Lyrics first:** Under the transparent top bar, the current synced line in `headlineMedium` ExtraBold white, the next line in `titleLarge` at 45% white. The pair advances at the next lyric timestamp with a 280ms upward slide/fade (24dp incoming travel, 12dp outgoing travel, 180ms outgoing fade) and smooth height changes; backward seeks reverse the slide. Reduced motion disables transitions. Position is sampled every 50ms, including paused seeks, with the saved per-song timing offset applied. Intros and timestamped instrumental gaps keep the upcoming line dimmed until its timestamp. Hidden when no synced lyrics exist.
*   **Metadata:** Bottom-left title (`headlineSmall`, bold), artist (`titleMedium`, 75% white) followed by an outlined "View artist" pill (1dp 40% white border, 24dp radius).
*   **Action row:** Icon-only 48dp touch targets with spoken labels — like, lyrics, share on the left; download, add to playlist, more on the right. No counts (we have no real numbers to show). Disabled actions drop to 35% alpha.
*   **Playback:** A 56dp play glyph at 65% white appears centered inside the album artwork only while playback is paused, with a transparent 72dp touch target and no filled button background. The glyph hides while playing; tapping the target toggles the shared player. The 2dp progress line with an 8dp white thumb stays at the bottom, with 16dp bottom spacing. Tapping anywhere on the page also toggles playback; double-tap likes; long-press opens `YouTubeSongMenu`.
*   **Chrome:** Top bar is just back, "Music Flow" and an overflow (Previous/Next for people who cannot swipe, Open player, Restore previous queue, feedback, Settings). Previous/Next are also TalkBack custom actions on the pager. A translucent status pill (`White 14%`, 24dp radius) reports loading, casting/Listen Together blocks and "playing elsewhere".
*   **Home entry:** `MusicFlowEntryCard` follows the card rule above — `surfaceVariant.copy(alpha = 0.3f)`, 24dp corners, flat — with an inverted (onSurface) circular icon.

## Ambient Mode Canvas

Ambient Mode may layer muted Canvas video artwork inside the existing album-art square. Keep the original square size, rounded clipping, and interaction surface unchanged; Canvas is a non-interactive visual layer above the normal album art and follows playback state. The existing glow background remains separate underneath the screen.


## AURA v1.5.0 Player Experience Controls

- Place player-effect preferences in the existing Appearance → Player settings group, using `Material3SettingsGroup`, `Material3SettingsItem` and persistent DataStore-backed `rememberPreference` values.
- Give independently optional visual effects independent switches. AURA 3D artwork motion defaults to on; the AURA audio visualizer is not included in the current player UI; Reduce Motion defaults to off.
- Reduce Motion must suppress non-essential continuous player motion. Data Saver must also suppress the Canvas layer.
- The unused AURA visualizer setting has been removed; do not describe a player visualizer as shipped until a renderer exists and is tested.
- Start infinite motion only while playback is active and the relevant player surface is composed. Remove conditional visual layers entirely when disabled so their effects and resources are disposed.
- Keep descriptive labels and concise descriptions for every new control; do not hide customization in undocumented gestures.


## AURA AI DJ Mood Shortcuts

- The AI playlist creation surface is branded **AURA AI DJ** and presents one horizontal, scrollable row of mood `AssistChip` presets above the existing prompt field.
- Keep mood presets optional through the persisted `AiDjMoodShortcutsKey` toggle in AI Settings. Tapping a preset appends a descriptive starting prompt; the prompt remains editable.
- Keep the chips horizontally scrollable rather than wrapping into a tall layout. The existing AI provider settings and Create from Taste offline path remain unchanged.


## AURA Wrapped Playback Preference

- Expose a discoverable `Auto-play Wrapped Top Song` switch in Settings and persist it via DataStore.
- When disabled, opening Wrapped must not change playback.
- When enabled, stop playback on exit only if Wrapped started it and the currently active track is still Wrapped's top track. Do not pause an unrelated track the user switched to.

## AURA NEBULA — signature motion

- Apply the mini-player fold to both the New Mini Player and Legacy Mini Player so the chosen design does not change swipe behavior. Use drag progress only (no free-running animation), hinge from the leading/trailing edge, clamp perspective, and return to a neutral transform when the gesture settles.
- The AURA Home wordmark is static. Do not add continuous 3D tilt, lift or glow to the title.
- The default player and Home experience must remain fully usable with all motion toggles off.

## AURA Pro EQ — output profiles

- Show the detected current output route in the advanced equalizer.
- Custom presets saved while output-profile switching is used are associated with that route label.
- Auto-switching is a separate opt-in preference. Match only exact route labels, apply the saved profile through the existing DSP controller, and release the audio-device callback with the ViewModel lifecycle.

## AURA Wrapped — deeper listening summary

- For year-scoped recaps, show average daily listening minutes alongside total listening time.
- Build a generated Wrapped playlist using the selected recap period's exact start and end timestamps; All Time uses the full available history.
- Do not upload listening history or statistics unless the user explicitly chooses a share action.


## AURA launcher icon

- Use the supplied AURA Music logo as the default launcher artwork on both legacy and adaptive launchers.
- Adaptive icon foreground uses a density-independent bitmap with safe padding and a white background; keep the wordmark and the MUSIC line within the central safe region.
- Keep optional alternate icon choices separate from the default icon resource.


## AURA v1.5 — Echo v1.4.11 settings additions

- Keep Smart Crossmix settings inside the existing Player Settings grouped list. Show transition style, length and DJ-stunts preferences only when crossfade or Automix is enabled.
- The Audio Lab entry belongs in Settings and opens the dedicated Audio Lab & Signal Path screen. Reverb and Spatial 8D are opt-in DSP effects; when disabled the processor must take its fast passthrough path.
- Built-in audio providers appear as separate switches under Extension Sources. Monochrome FLAC and JioSaavn default OFF, so neither provider can change the stream selection until enabled.
- Screen-Off Volume Key Controls are an explicit Player Settings switch. Explain that a long press changes tracks while the display is off and a short press adjusts volume.
- Keep AURA's launcher icon artwork as the default for both adaptive and legacy launchers. Keep the logo centered within the Android adaptive-icon safe area.
- Low-End Performance Mode defaults OFF. Preserve the baseline scrolling and mini-player performance optimizations independently of this optional mode.
