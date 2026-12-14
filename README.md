<p align="center">
  <img src="docs/icon.png" width="132" height="132" alt="Fix Volume app icon">
</p>

<h1 align="center">Fix Volume</h1>

<p align="center">
  <strong>One tap. Sound back on.</strong><br>
  A tiny, offline Android app that restores the sounds you choose.
</p>

<p align="center">
  <a href="https://github.com/zpratikpathak/FixVolume/releases/latest"><img src="https://img.shields.io/github/v/release/zpratikpathak/FixVolume?style=flat-square&label=release" alt="Latest release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/zpratikpathak/FixVolume?style=flat-square" alt="MIT License"></a>
  <a href="https://github.com/zpratikpathak/FixVolume/actions/workflows/build.yml"><img src="https://github.com/zpratikpathak/FixVolume/actions/workflows/build.yml/badge.svg" alt="Build status"></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 8.0 or newer">
  <img src="https://img.shields.io/badge/APK-62%20KB-0D9455?style=flat-square" alt="APK size about 62 KB">
  <img src="https://img.shields.io/badge/internet-not%20required-0D9455?style=flat-square" alt="No internet permission">
</p>

<p align="center">
  <a href="https://github.com/zpratikpathak/FixVolume/releases/latest"><strong>Download the latest APK</strong></a>
  &nbsp;·&nbsp;
  <a href="#features">Features</a>
  &nbsp;·&nbsp;
  <a href="#install">Install</a>
  &nbsp;·&nbsp;
  <a href="#build-from-source">Build from source</a>
  &nbsp;·&nbsp;
  <a href="CONTRIBUTING.md">Contributing</a>
</p>

---

**Fix Volume** puts a phone back on ring with one tap. It was built for a **realme narzo N55 (RMX3710)** running **Android 15 / realme UI 6.0**, and for anyone who should not have to hunt through Settings when the phone accidentally goes quiet.

Every sound control starts **off**. Switch on only the sounds Fix Volume should manage, set their levels, and the app, home-screen widget, or Quick Settings tile applies those — and only those — in a single tap.

## Preview

<p align="center">
  <img src="docs/widget-preview.png" width="320" alt="Fix Sound home-screen widget">
</p>

<p align="center"><em>The home-screen widget, ready when the phone goes quiet.</em></p>

## Features

- **One tap, three places.** Use the big button in the app, a home-screen widget, or a Quick Settings tile.
- **Per-sound control.** Ring & Notifications, in-call volume, media, and alarm each have their own switch and level.
- **Off means untouched.** A disabled stream is never written to. Only the sounds you enabled are restored.
- **Handles the usual culprits.** Silent and vibrate ringer modes, Do Not Disturb, and muted media when media is enabled.
- **Setup-aware.** With no sounds enabled, the app says **SET UP SOUNDS** and the widget/tile turn amber instead of pretending a fix is possible.
- **Tiny and dependency-free.** About 62 KB, Java 17, platform Views only, no AndroidX, no third-party libraries.
- **Private by design.** No internet permission, no ads, no accounts, no analytics, and no tracking.
- **Android 8.0+.** Minimum API 26, compiled and targeted against API 34.

## Why Fix Volume?

Phones quietly end up in silent mode, vibrate mode, or Do Not Disturb at the worst possible time. Android normally expects you to find the right setting and fix it yourself. Fix Volume makes that a single, obvious tap.

The app only changes audio when you ask it to. A small JobScheduler watcher refreshes the widget's appearance when system sound settings change, but it never changes the audio itself — so intentional silence during a meeting or at night stays intentional.

## How it works

Everything goes through one method, `SoundFixer.fix()`:

1. Checks Do Not Disturb access. If it is missing, the app opens the setup screen instead of failing silently.
2. Turns off Do Not Disturb when that option is enabled.
3. Switches the ringer to **normal**.
4. Applies only the streams you switched on.
5. Verifies the phone accepted the change. If an OEM build rejected it, the status card says so.
6. Gives a short vibration when enabled and returns the result. The caller then refreshes the widget and Quick Settings tile.

| Control | Android stream(s) |
| --- | --- |
| Ring & Notifications | `STREAM_RING`, `STREAM_NOTIFICATION`, `STREAM_SYSTEM` |
| In-call volume | `STREAM_VOICE_CALL` |
| Media | `STREAM_MUSIC` |
| Alarm | `STREAM_ALARM` |

Disabled rows are dimmed, show an **Off** badge, and cannot be moved. Nothing changes audio in the background.

## Install

1. Download `FixVolume.apk` from the [latest release](https://github.com/zpratikpathak/FixVolume/releases/latest).
2. Open the APK on the phone. If prompted, allow **Install unknown apps** for the file manager or browser.
3. Open **Fix Volume** and tap **ALLOW ACCESS**. Grant **Do Not Disturb access**.
4. In **Sounds to fix**, switch on the sounds you want, set each level, and tap **FIX SOUND**.

The app tries to open the right Settings page. On realme UI the manual path is usually:

**Settings → Apps → Special app access → Do Not Disturb access → Fix Volume**

<details>
<summary>Verify the downloaded APK</summary>

Current release: **v1.1** · **62,996 bytes**

SHA-256:

```text
D2CDC3DAEDE337E277C28BB797A18AEA532BA76CD4A53C57589EC4AEAA69E322
```

</details>

### Add the home-screen button

Tap **Add home button** and confirm the launcher prompt. If the launcher does not support pinning, long-press the home screen → **Widgets** → **Fix Volume** → drag it out.

### Add the Quick Settings tile

Tap **Add Quick Settings tile** on Android 13 or newer. If the prompt does not appear, swipe down twice, tap the edit/pencil button, find **Fix Volume**, and drag it into the panel.

## Daily use

- **App:** one tap on **FIX SOUND**.
- **Home-screen widget:** one tap.
- **Quick Settings tile:** one tap.

The widget changes color:

| Color | Meaning |
| --- | --- |
| **Green** | Sound is ready. |
| **Red** | The phone is silent, Do Not Disturb is on, or enabled media is muted. |
| **Amber** | Do Not Disturb access is missing, or no sounds have been enabled yet. |

## Privacy

- No internet permission.
- No ads, accounts, analytics, or tracking.
- Settings are stored only in the app's local preferences.
- Do Not Disturb access is used to read the current state and, when you tap fix, to turn DND off. It is not used for anything else.
- No data is collected or shared.

## Compatibility

- Built and tested on a **realme narzo N55 (RMX3710)**, Android 15 / realme UI 6.0.
- Minimum Android 8.0 (API 26); target and compile SDK 34.
- The in-app **Add Quick Settings tile** shortcut requires Android 13+. On older versions, add the tile manually from the Quick Settings editor.
- Other devices should work, but customized ROMs can ignore individual stream writes. When that happens, the status card reports that the phone rejected the change.
- v1.1 adds per-slider enablement. The original one-tap flow was verified on the target phone; the new per-slider controls are built and signed and are still being checked on-device.

## Build from source

Requirements: Docker Desktop and PowerShell, or Android Studio with JDK 17 and Android SDK 34.

### Quick build

```powershell
git clone https://github.com/zpratikpathak/FixVolume.git
cd FixVolume

# Create your own signing key. The real key is not published.
New-Item -ItemType Directory -Force signing | Out-Null
keytool -genkeypair -v -keystore signing/my-release.jks `
  -alias fixvolume -keyalg RSA -keysize 2048 -validity 10000

Copy-Item keystore.properties.example keystore.properties
# Edit keystore.properties with your passwords.

.\build-apk.ps1
```

The signed APK is copied to `FixVolume.apk` in the repository root.

### Manual Docker build

```powershell
docker build -t fixvolume-build .
docker run --rm -v "${PWD}:/workspace" -w /workspace fixvolume-build `
  gradle --no-daemon clean assembleRelease
```

### Android Studio

Open the repository folder in Android Studio and run the `app` configuration. Debug builds do not need the release keystore.

## Project structure

```text
FixVolume/
├── app/
│   └── src/main/
│       ├── java/com/fixvolume/app/
│       │   ├── MainActivity.java           # Setup screen, switches and status card
│       │   ├── SoundFixer.java             # Shared one-tap audio logic
│       │   ├── Prefs.java                  # Local-only settings
│       │   ├── FixSoundWidgetProvider.java # Home-screen widget
│       │   ├── FixSoundTileService.java    # Quick Settings tile
│       │   ├── FixSoundActivity.java       # Transparent widget trampoline
│       │   ├── FixSoundReceiver.java       # Optional internal broadcast entry point
│       │   └── SoundWatchJobService.java   # Widget-only visual refresh
│       └── res/                            # Layouts, drawables and strings
├── docs/
│   ├── icon.png
│   └── widget-preview.png
├── signing/                                # Local key, ignored by Git
├── build-apk.ps1
├── Dockerfile
└── keystore.properties.example
```

## Architecture

```mermaid
flowchart LR
    A[App button] --> F[SoundFixer]
    B[Home-screen widget] --> T[FixSoundActivity]
    C[Quick Settings tile] --> F
    T --> F
    P[Prefs] --> F
    F --> D[Do Not Disturb]
    F --> V[Enabled volume streams]
    F --> W[Refresh widget and tile]
```

`MainActivity`, `FixSoundActivity`, `FixSoundTileService`, and the optional broadcast receiver all delegate to `SoundFixer`, so the one-tap behavior stays identical everywhere.

The widget launches the transparent, no-history `FixSoundActivity` instead of relying on a background broadcast. This works around realme UI's `OplusHansManager` restrictions on audio changes from background widget taps.

## Signing

This repository does **not** include the release signing key. The key used for the published APK stays private to its owner. Android requires future updates to be signed with the same key.

For local builds, copy `keystore.properties.example` to `keystore.properties` and point it at your own keystore. Both `keystore.properties` and `signing/*.jks` are ignored by Git.

## Testing

The app is intentionally small, so testing is mostly about the audio state and the three entry points. A useful manual pass:

- [ ] All switches off → app shows **SET UP SOUNDS**, widget/tile show amber setup state.
- [ ] Only Ring & Notifications on → ring and notification streams restore; other streams stay unchanged.
- [ ] Only in-call on → voice-call stream is written where the device exposes it.
- [ ] Only media on, media muted → status shows the media warning; fix restores media.
- [ ] Only alarm on → alarm stream restores.
- [ ] Phone on silent with the ring switch off → ringer mode becomes normal, ring volume is left alone.
- [ ] Widget tap, tile tap, and app button produce the same result.
- [ ] Widget and tile colors update after the fix.

## Troubleshooting

- **The permission is labelled differently.** Look for **Do Not Disturb access** or **Notification policy access**.
- **DND comes back later.** Scheduled Do Not Disturb/bedtime modes can switch it on again. Fix Volume only changes the current state when tapped.
- **The volume did not change.** Some customized ROMs ignore individual stream writes. Check the status card; it reports when the phone rejects the change.
- **The widget does not update.** Remove and re-add the widget, or open the app once so it can refresh.
- **The tile did not appear.** Use the Quick Settings edit button and drag **Fix Volume** into the panel manually.

## Contributing

Bug reports, feature requests, and pull requests are welcome. This project is intentionally dependency-free and small; focused changes are easiest to review.

- Read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request.
- Use [GitHub Issues](https://github.com/zpratikpathak/FixVolume/issues) for bugs and ideas.
- For security-sensitive reports, see [SECURITY.md](SECURITY.md).

## License

Released under the [MIT License](LICENSE).

## Credits

Made by **Mini Pratik**, with a heart.
