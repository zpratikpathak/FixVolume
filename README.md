# Fix Volume

A tiny, offline Android app that puts sound back on with one tap. Built for a **realme narzo N55 (RMX3710)** and for anyone who should not have to hunt through Settings when the phone accidentally goes quiet.

[**Download the latest APK**](https://github.com/zpratikpathak/FixVolume/releases/latest) · Android 8.0+

## What it does

Every sound control starts **off**. Turn on only the sounds Fix Volume should manage:

- **Ring & Notifications** (20–100%)
- **In-call volume** (20–100%)
- **Media** (0–100%)
- **Alarm** (20–100%)

Then one tap of the big green button, the home-screen widget, or the Quick Settings tile:

1. Turns off Do Not Disturb, if that option is enabled.
2. Switches the ringer from silent/vibrate to **normal**.
3. Applies only the sliders that are switched on.
4. Leaves every switched-off stream untouched.
5. Gives a short vibration so you know it worked.

If no slider is enabled, the button says **SET UP SOUNDS** and takes you to the slider card instead of changing anything.

## Why it exists

Phones quietly end up in silent mode, vibrate mode, or Do Not Disturb. Android normally expects you to find the right setting and fix it yourself. Fix Volume makes that a single, obvious tap.

The app only acts when tapped. There is no always-on listener that could undo intentional silence during a meeting or at night.

## Install

1. Download `FixVolume.apk` from the [latest release](https://github.com/zpratikpathak/FixVolume/releases/latest).
2. Open the APK on the phone. If prompted, allow **Install unknown apps** for the file manager or browser.
3. Open **Fix Volume**.
4. Tap **ALLOW ACCESS** and grant **Do Not Disturb access**.
5. In **Sounds to fix**, switch on the sounds you want, slide each one to its level, then tap **FIX SOUND**.

The app tries to open the right Settings page. On realme UI the manual path is usually:

**Settings → Apps → Special app access → Do Not Disturb access → Fix Volume**

### Add the home-screen button

Tap **Add home button** and confirm the launcher prompt. If the launcher does not support pinning, long-press the home screen → **Widgets** → **Fix Volume** → drag it out.

### Add the Quick Settings tile

Tap **Add Quick Settings tile** on Android 13 or newer. If the prompt does not appear, swipe down twice, tap the edit/pencil button, find **Fix Volume**, and drag it into the panel.

## Daily use

- **Home-screen widget:** one tap.
- **Quick Settings tile:** one tap.
- **App:** one tap on **FIX SOUND**.

The widget changes color:

- **Green:** sound is ready.
- **Red:** silent mode, Do Not Disturb, or enabled media is muted.
- **Amber:** permission is missing, or no sounds have been enabled yet.

## Privacy

- No internet permission.
- No ads, accounts, analytics, or tracking.
- Settings are stored only in the app's local preferences.
- Do Not Disturb access is used only when you tap the fix action.

## Build from source

Requirements: Docker Desktop and PowerShell.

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

Without the convenience script:

```powershell
docker build -t fixvolume-build .
docker run --rm -v "${PWD}:/workspace" -w /workspace fixvolume-build `
  gradle --no-daemon clean assembleRelease
```

You can also open the folder in Android Studio and run the `app` configuration.

## Signing

This repository does **not** include the release signing key. The key used for the published APK stays private to its owner. Android requires future updates to be signed with the same key.

For local builds, copy `keystore.properties.example` to `keystore.properties` and point it at your own keystore. Both `keystore.properties` and `signing/*.jks` are ignored by Git.

## Technical details

- Package: `com.fixvolume.app`
- Version: 1.1 (versionCode 2)
- Min Android: 8.0 (API 26)
- Target/compile: Android 14 (API 34)
- Tested on: realme narzo N55, Android 15 / realme UI 6.0
- Language: Java 17, platform Views only
- Dependencies: none — no AndroidX, no third-party libraries
- Permissions: `MODIFY_AUDIO_SETTINGS`, `ACCESS_NOTIFICATION_POLICY`, `VIBRATE`
- No internet permission

## How the one-tap fix works

`SoundFixer` is shared by the app button, the widget, the Quick Settings tile, and the broadcast receiver. It checks Do Not Disturb access, turns off DND if requested, sets ringer mode to normal, then writes only the enabled streams:

- `STREAM_RING`, `STREAM_NOTIFICATION`, and `STREAM_SYSTEM` for Ring & Notifications
- `STREAM_VOICE_CALL` for In-call volume
- `STREAM_MUSIC` for Media
- `STREAM_ALARM` for Alarm

The home-screen widget launches a transparent, no-history activity instead of relying on a background broadcast. This works around realme UI's background restrictions on audio changes.

## realme UI notes

- The permission may be labelled **Do Not Disturb access** or **Notification policy access**.
- Scheduled Do Not Disturb/bedtime modes can switch DND back on later. Fix Volume only changes the current state when tapped.
- Some customized ROM builds ignore individual volume writes. If that happens, the status card stays red and reports that the phone rejected the change.

## Credits

Made by **Mini Pratik**, with a heart.
