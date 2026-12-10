# App Icon

Source logos: `logo/PaiggySudoku.png` and candidates under `logo/test/`.

## Adaptive launcher (minSdk 26)

Configured in `mipmap-anydpi-v26/ic_launcher*.xml`:

- Foreground: `drawable/ic_launcher_foreground.png`
- Dark foreground: `drawable-night/ic_launcher_foreground.png`
- Background: `ic_launcher_background` (`#F7F3EB`, night `#1C1820`)

Android 12+ cold-start splash uses this adaptive icon. Rebuild after replacing
the foreground PNGs. Launcher may need a reinstall or system dark-mode flip
before the home-screen icon visibly switches.

## Android Studio Image Asset (optional regenerate)

1. Right-click `app/src/main/res` → **New → Image Asset**
2. Select the light logo as Foreground
3. Background Color `#F7F3EB`
4. Finish, then re-copy the dark logo into `drawable-night/ic_launcher_foreground.png`
