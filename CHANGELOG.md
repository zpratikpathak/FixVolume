# Changelog

All notable changes to this project are documented here. The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project uses [Semantic Versioning](https://semver.org/).

## [1.1] - 2026-12-14

### Added

- Per-sound switches for Ring & Notifications, in-call, media, and alarm volume.
- Setup state in the app, home-screen widget, and Quick Settings tile when no sounds are enabled.
- Muted-media warning when media is enabled and its level is above zero.

### Changed

- All four sliders now start off and must be explicitly enabled.
- Disabled sliders are dimmed, show an **Off** badge, and cannot be moved.
- Only enabled audio streams are applied; everything else is left untouched.
- The app, widget, and tile guide the user to setup instead of silently doing nothing.
- Ringer-mode checks now distinguish between silent mode and zero ring volume when the ring slider is disabled.

### Removed

- The old **Restore in-call volume** and **Also restore media, alarm & system** checkboxes.

## [1.0] - Initial release

- One-tap restore from silent or vibrate mode.
- Optional Do Not Disturb turn-off.
- Home-screen widget and Quick Settings tile.
- Ring & Notifications, in-call, media, and alarm volume controls.
- No network permission and no third-party dependencies.

[1.1]: https://github.com/zpratikpathak/FixVolume/releases/tag/v1.1
