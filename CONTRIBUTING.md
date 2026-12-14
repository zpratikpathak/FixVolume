# Contributing to Fix Volume

Thanks for taking the time to contribute.

## Before you start

- This project is intentionally tiny: Java 17, platform Views only, no AndroidX, and no third-party libraries.
- Keep changes focused. A bug fix should not also restyle the app.
- Test on a real Android device when possible. The target device is a realme narzo N55 running Android 15 / realme UI 6.0, but reports from other devices are welcome.

## Report a bug

Open an issue with:

- Phone model and Android/ROM version
- Fix Volume version
- Steps to reproduce
- What you expected versus what happened
- A screenshot or screen recording if the UI is involved
- `adb logcat` output if the app crashed or the phone rejected a volume change

## Suggest a feature

Open an issue describing the problem first, not only the solution. Explain what you are trying to do and why the current app does not cover it.

## Pull requests

1. Fork the repository and create a branch.
2. Make the change.
3. Build the debug APK:

   ```powershell
   docker build -t fixvolume-build .
   docker run --rm -v "${PWD}:/workspace" -w /workspace fixvolume-build `
     gradle --no-daemon assembleDebug
   ```

4. Test on a device if the change touches audio, the widget, the tile, or permissions.
5. Update `README.md` and `CHANGELOG.md` if behavior changes.
6. Open a pull request with a short description and test notes.

## Code style

- Java 17, four-space indentation.
- Keep audio behavior in `SoundFixer`; do not duplicate it in activities or providers.
- No new dependencies without a good reason. The zero-dependency footprint is a feature.
- Put user-facing strings in `app/src/main/res/values/strings.xml`.

## License

By contributing, you agree that your contributions are licensed under the MIT License.
