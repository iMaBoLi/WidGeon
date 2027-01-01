<div align="center">

<img src="docs/hero.svg" alt="Widgeon: one clock widget cycling through different fonts, colors and layouts" width="100%">

[![Download APK](https://img.shields.io/badge/Download-APK_0.1.0-F4C55C?style=for-the-badge&labelColor=0B2027)](https://github.com/iMaBoLi/WidGeon/releases/latest)
![Android 6.0+](https://img.shields.io/badge/Android-6.0%2B-1F8A70?style=for-the-badge&labelColor=0B2027)
![Kotlin and Jetpack Compose](https://img.shields.io/badge/Kotlin-Jetpack_Compose-A9CBDD?style=for-the-badge&labelColor=0B2027)

</div>

Widgeon (a kind of duck) is an Android app for home screen widgets: clocks, calendars, quotes, shapes, battery and countdowns, each with the font and colors you choose.

## What you get

| Topic | Designs | Examples |
|---|---|---|
| Clock | 27 | Stacked, analog, rings, in words, flip, binary, neon, dot matrix, sun path, radar |
| Calendar | 6 | Calendar page, full month, week, year progress |
| Quotes | 6 | Daily verse, quote, neon sign, sticky note |
| Shapes | 7 | Waves, star, sunrise, heart, tiles |
| Battery | 4 | Ring, classic cell, big number, steps |
| Countdown | 3 | Big countdown, ring, day ticket |

- **83 fonts** in 7 groups, including Arabic, Persian and calligraphy faces.
- **22 palettes**, used by both the widgets and the app theme.
- **7 background shapes**: rounded, sharp, pill, circle, leaf, ticket or none, with adjustable opacity.
- **Live editor** that draws the preview with the same renderer as the home screen.
- Optional Persian (Jalali) calendar and Persian digits.

## Sizes

<div align="center">
<img src="docs/sizes.svg" alt="The same home screen with a 2×2, 4×2, 4×4 and 4×1 widget" width="100%">
</div>

Not every topic comes in every size. Your launcher lists 18 widgets in total.

## Install

1. Download `Widgeon-0.1.0.apk` from the [latest release](https://github.com/iMaBoLi/WidGeon/releases/latest).
2. Open it on your phone and allow installing from that source.
3. Open Widgeon, pick a design and tap **Add to home screen**.

You can also long-press the home screen, open **Widgets** and choose Widgeon. Tap a placed widget to change how it looks. Adding from inside the app needs Android 8 or newer and a launcher that supports it.

## Good to know

- Clocks update every minute without waking a sleeping phone. If your phone stops background apps, remove the battery restriction for Widgeon.
- The app uses the `USE_EXACT_ALARM` permission. Google Play accepts it only for clock, alarm and calendar apps.
- 0.1.0 is the first release. If something breaks, [open an issue](https://github.com/iMaBoLi/WidGeon/issues).

## Build from source

You need JDK 17, Android SDK 36 and Gradle 8.13.

```bash
gradle assembleRelease
```

Pushing a `v*` tag runs the same build on GitHub Actions and publishes the APK as a release.

```
app/src/main/
├── assets/fonts          fonts
├── assets/licenses       license of each font
└── java/com/imaboli/widgeon/
    ├── core              Jalali calendar and number formatting
    ├── render            designs, palettes and the drawing engine
    ├── widget            widget providers and updates
    └── ui                app interface (Compose)
```

## Font licenses

The fonts come from [Google Fonts](https://github.com/google/fonts). Each license is in `app/src/main/assets/licenses`.
