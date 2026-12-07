<div align="center">

# ✦ AURA MUSIC

### Your music. Your mood. Your universe.

**A beautiful, feature-rich Android music experience — crafted around immersive playback, synced lyrics and thoughtful customization.**

<p>
  <a href="https://github.com/ravanmr651-rgb/Echo-Music-custom/releases/latest"><img src="https://img.shields.io/github/v/release/ravanmr651-rgb/Echo-Music-custom?display_name=tag&style=for-the-badge&color=8B5CF6" alt="Latest release"></a>
  <a href="https://github.com/ravanmr651-rgb/Echo-Music-custom/actions/workflows/android-build.yml"><img src="https://img.shields.io/github/actions/workflow/status/ravanmr651-rgb/Echo-Music-custom/android-build.yml?branch=feature/aura-v1.5-nebula&style=for-the-badge&label=build" alt="Android build status"></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-34A853?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0 and above">
  <img src="https://img.shields.io/badge/Kotlin-powered-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Powered by Kotlin">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-64748B?style=for-the-badge" alt="GPL 3.0 license"></a>
</p>

<p>
  <a href="https://github.com/ravanmr651-rgb/Echo-Music-custom/releases/latest"><strong>↓ Get AURA Music</strong></a>
  &nbsp; · &nbsp;
  <a href="https://t.me/ULTRAAMODS"><strong>Join the Community</strong></a>
  &nbsp; · &nbsp;
  <a href="#-screenshots"><strong>Explore Screenshots</strong></a>
</p>

</div>

---

## ✨ About AURA

**AURA Music** is a customized, open-source Android music app built on the foundation of [Echo Music](https://github.com/EchoMusicApp/Echo-Music). It brings music discovery, playback and personalization together in an experience designed to feel expressive, modern and immersive.

From synchronized lyrics and powerful playback tools to a customizable player and AURA Live Island, the goal is simple: make listening feel special without making the app feel complicated.

> [!NOTE]
> AURA is an independent community customization of the upstream Echo Music project. It is not affiliated with, endorsed by, or an official product of YouTube, Google or any music provider.

## 🚀 Highlights

| Experience | What it brings |
| --- | --- |
| 🎧 **Music & playback** | Music discovery, background playback, queue controls and a dedicated download experience |
| 🎤 **Synced lyrics** | Multiple lyric sources, synchronized lines and word-by-word lyric presentation where available |
| 🪩 **Immersive player** | Rich artwork, expressive player layouts, visual effects and smooth transitions |
| ⚡ **AURA Live Island** | A Dynamic Island-inspired now-playing experience with compact and expanded controls |
| 🎛️ **AURA Pro EQ** | 10-band equalizer, DSP effects, presets and supported headphone profiles |
| 🧠 **AURA AI DJ** | Mood-based playlist prompts powered by the AI provider configured by the user |
| 📊 **AURA Wrapped** | Listening insights and recap experiences built from your listening history |
| 🔎 **Music recognition** | Identify music with the supported recognition integration |
| 📱 **Widgets & Android Auto** | Quick playback access on the home screen and supported automotive interfaces |
| 🎨 **Personalization** | Material You styling, player preferences, visual toggles and reduced-motion controls |

*Feature availability can vary by device, Android version, build variant, provider configuration and enabled settings. Some online features require an internet connection.*

## 🎨 Made to feel like yours

AURA is designed to balance visual detail with everyday usability.

- **Player styles:** Choose the player presentation that suits your taste.
- **Visual controls:** Enable or disable supported visual effects from Settings.
- **Reduced motion:** Reduce motion-heavy effects when you prefer a calmer interface.
- **Data-aware behavior:** Some visual effects are limited while Data Saver is active.
- **High-refresh displays:** The interface can take advantage of supported display refresh rates; actual smoothness depends on the device and workload.

## 📸 Screenshots

<div align="center">
  <table>
    <tr>
      <td align="center">
        <strong>Home</strong><br><br>
        <img src="Screenshots/Home.png" alt="AURA Music home screen" width="210">
      </td>
      <td align="center">
        <strong>Immersive Player</strong><br><br>
        <img src="Screenshots/Apple%20inspired%20music%20page.png" alt="Immersive music player" width="210">
      </td>
      <td align="center">
        <strong>Material Player</strong><br><br>
        <img src="Screenshots/Material%20you%20music%20page.png" alt="Material You music player" width="210">
      </td>
    </tr>
    <tr>
      <td align="center">
        <strong>Synced Lyrics</strong><br><br>
        <img src="Screenshots/lyrics.png" alt="Synchronized lyrics screen" width="210">
      </td>
      <td align="center">
        <strong>Explore</strong><br><br>
        <img src="Screenshots/search%20page.png" alt="Music search and explore screen" width="210">
      </td>
      <td align="center">
        <strong>Your Library</strong><br><br>
        <img src="Screenshots/library.png" alt="Music library screen" width="210">
      </td>
    </tr>
  </table>
</div>

> Screenshots are representative previews of the app UI. The interface continues to evolve between builds.

## 📥 Download & install

### Get the latest release

1. Open the **[AURA Music Releases](https://github.com/ravanmr651-rgb/Echo-Music-custom/releases/latest)** page.
2. Download the APK asset attached to the latest release.
3. Open the downloaded APK and allow installation from your browser or file manager if Android asks.
4. Launch AURA Music and complete the initial setup.

### Preview builds

Development builds may be published as workflow artifacts before a public release. Visit **[GitHub Actions](https://github.com/ravanmr651-rgb/Echo-Music-custom/actions)**, open a successful Android build, and download its APK artifact. If the artifact is a ZIP, extract it first and install the APK inside.

> [!IMPORTANT]
> Android may ask you to allow installation from the app used to open the APK. Only install builds from this repository that you trust. Debug and release builds can use different application IDs or signing keys, so Android may treat them as separate apps or reject an in-place update.

## 🛠️ Build from source

AURA is an Android project built with Kotlin and Jetpack Compose.

### Requirements

- Android Studio with a compatible Android SDK
- **JDK 21**
- Git
- Android SDK platform and build tools required by the project

### Clone the AURA repository

<pre><code>git clone https://github.com/ravanmr651-rgb/Echo-Music-custom.git
cd Echo-Music-custom
git checkout feature/aura-v1.5-nebula</code></pre>

### Configure Android SDK

Create a file named local.properties in the project root and set your local SDK path:

<pre><code>sdk.dir=/path/to/your/Android/Sdk</code></pre>

### Build a debug APK

Universal GMS build:

<pre><code>./gradlew assembleUniversalGmsDebug</code></pre>

Universal FOSS build:

<pre><code>./gradlew assembleUniversalFossDebug</code></pre>

The generated APKs are placed under the app module's build/outputs/apk/ directory. On Windows, use gradlew.bat instead of ./gradlew.

For Firebase, signing and additional development configuration, see **[SETUP.md](SETUP.md)**. Never commit signing keys, passwords, API secrets or private configuration files.

### App identity

| Setting | Value |
| --- | --- |
| App name | AURA Music |
| Release application ID | com.luv.auramusic |
| Minimum Android version | Android 8.0 (API 26) |
| Current project version | 1.5.0 |
| Main implementation language | Kotlin |

*Debug builds append .debug to the application ID.*

## 💬 Community & support

Questions, feedback and suggestions are welcome.

<div align="center">

[![Telegram](https://img.shields.io/badge/Telegram-Join%20AURA%20Community-26A5E4?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/ULTRAAMODS)

**Support AURA development**

[UPI support link](https://get.famapp.in/?utm_source=qr)

</div>

## 🤝 Credits & acknowledgements

AURA Music is a customized fork built on the work of the **[Echo Music project](https://github.com/EchoMusicApp/Echo-Music)** and the wider open-source Android music ecosystem.

AURA also tracks selected fixes and improvements from the upstream Echo Music releases. Release-specific changes are reviewed and adapted to preserve AURA's own branding, Live Island and player customizations. The Song Editor flow and its local lyrics/artwork helpers are adapted from the upstream Echo Music v1.4.11 implementation.

We are grateful to the original maintainers, contributors, library authors and projects whose work makes this app possible. Please refer to the upstream project and the relevant dependency licenses for their original credits.

### Special Thanks

| Project | Adapted work |
| --- | --- |
| [Echo Music](https://github.com/EchoMusicApp/Echo-Music) | Upstream v1.4.11 Song Editor and lyrics/artwork helpers, Smart Crossmix planner, Audio Lab DSP and Spatial Reverb, optional Monochrome/JioSaavn source integration, screen-off volume-key controller and media-button startup guard. |

## 📄 License

This project is distributed under the **GNU General Public License v3.0**. See the [LICENSE](LICENSE) file for the full license text.

---

<div align="center">

**AURA MUSIC**  
*Press play. Feel the atmosphere.*

[Repository](https://github.com/ravanmr651-rgb/Echo-Music-custom) · [Releases](https://github.com/ravanmr651-rgb/Echo-Music-custom/releases) · [Telegram](https://t.me/ULTRAAMODS)

</div>
