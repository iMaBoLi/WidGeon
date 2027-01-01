<div align="center">

<img src="docs/hero.svg" alt="WidGeon: one clock widget cycling through different fonts, colors and layouts" width="100%">

[![Windows builder](https://img.shields.io/badge/Windows_builder-0.2.5-F4C55C?style=for-the-badge&labelColor=0B2027)](https://github.com/iMaBoLi/WidGeon/releases/latest)
![Android 6.0+](https://img.shields.io/badge/Android-6.0%2B-1F8A70?style=for-the-badge&labelColor=0B2027)
![Kotlin and Jetpack Compose](https://img.shields.io/badge/Kotlin-Jetpack_Compose-A9CBDD?style=for-the-badge&labelColor=0B2027)

</div>

WidGeon is an Android app for home screen widgets: clocks, calendars, quotes, shapes, battery, countdowns, moon, world clock, time progress, device status, greetings, notes, counters, market prices and app usage, each with the font and colors you choose.

## New in 0.2.5

- Gold, dollar, currency and crypto price widgets, and app usage widgets.
- Notes and counter widgets, plus new designs for the other topics.
- A rebuilt **My widgets** page and settings page.
- More ways to edit a widget, and previews that sit in the middle of their boxes.

## What you get

| Topic | Designs | Examples |
|---|---|---|
| Clock | 29 | Stacked, analog, rings, in words, flip, binary, neon, dot matrix, sun path, radar |
| Calendar | 8 | Calendar page, full month, week, year progress |
| Quotes | 7 | Daily verse, quote, neon sign, sticky note |
| Shapes | 8 | Waves, star, sunrise, heart, tiles |
| Battery | 5 | Ring, classic cell, big number, steps |
| Countdown | 4 | Big countdown, ring, day ticket |
| Moon | 5 | Moon phase, night sky, halo, to full moon |
| World clock | 4 | Four cities, city list, four dials, Tehran |
| Progress | 5 | Time bars, time rings, day so far, week blocks |
| Device | 5 | Storage, memory, phone overview, next alarm |
| Greeting | 4 | Hello, sun and moon, hello with time, hello and today |
| Notes | 3 | Checklist, big note, today's focus |
| Counters | 3 | Goal ring, filling cells, big tally |
| Gold and currency | 7 | Dollar and gold, currencies, coins, crypto |
| App usage | 4 | Hours per app, screen time, most used app |

- **83 fonts** in 7 groups, including Arabic, Persian and calligraphy faces.
- **23 palettes**, used by both the widgets and the app theme.
- **7 background shapes**: rounded, sharp, pill, circle, leaf, ticket or none, with adjustable opacity.
- **Live editor** that draws the preview with the same renderer as the home screen.
- Photo backgrounds, your own text and highlight colors, patterns, borders and a choice of what a tap does.
- Optional Persian (Jalali) calendar and Persian digits.

## Inside the app

| Screen | What you can do |
|---|---|
| Home | Browse designs by topic and add one to your home screen |
| Editor | Change design and size, colors, font and text, background or photo, and the tap action |
| My widgets | See your placed widgets, filter by topic, edit, add a copy, shuffle the look and undo |
| Settings | App look, home page, new widget defaults, permissions, widgets and prices, about |

## Permissions

| Permission | Why |
|---|---|
| Internet | Download gold and currency prices |
| Usage access (optional, you turn it on) | Show the hours spent in each app |
| Exact alarms | Keep clocks changing on the minute |
| Run at startup | Keep widgets updating after a restart |

## Sizes

<div align="center">
<img src="docs/sizes.svg" alt="The same home screen with a 2×2, 4×2, 4×4 and 4×1 widget" width="100%">
</div>

Not every topic comes in every size. Your launcher lists 44 widgets in total.

## Build it on Windows

1. Download [`Build-Widgeon.bat`](https://github.com/iMaBoLi/WidGeon/releases/latest) from the latest release.
2. Double-click it. If Windows SmartScreen stops it, choose **More info**, then **Run anyway**.
3. Accept the Android SDK license and press **Build APK**.

The builder installs Java 17, the Android SDK and Gradle 8.13 into `%LOCALAPPDATA%\WidgeonBuilder`, builds a signed APK and puts `Widgeon-0.2.5.apk` on your desktop. You need 64-bit Windows 10 or 11, an internet connection and 6 GB of free space. With a phone connected over USB and USB debugging on, **Install on phone** installs it for you.

Keep the `signing` folder inside `WidgeonBuilder`. A new version only installs over the old one when it is signed with the same key.

## Add a widget

Open WidGeon, pick a design and tap **Add to home screen**. You can also long-press the home screen, open **Widgets** and choose WidGeon. Tap a placed widget to change how it looks. Adding from inside the app needs Android 8 or newer and a launcher that supports it.

## Good to know

- Clocks update every minute without waking a sleeping phone. If your phone stops background apps, remove the battery restriction for WidGeon.
- Gold and currency prices come from the public feed of [tgju.org](https://www.tgju.org). It is not an official API, so it can change or stop.
- App usage widgets need you to allow usage access. The numbers stay on your phone.
- The app uses the `USE_EXACT_ALARM` permission. Google Play accepts it only for clock, alarm and calendar apps.
- The current version is 0.2.5. If something breaks, [open an issue](https://github.com/iMaBoLi/WidGeon/issues).

## Project layout

On other systems, build with JDK 17, Android SDK 36 and Gradle 8.13: `gradle assembleRelease`.

```
app/src/main/
├── assets/fonts          fonts
├── assets/licenses       license of each font
└── java/com/imaboli/widgeon/
    ├── core              Jalali calendar and number formatting
    ├── render            designs, palettes and the drawing engine
    ├── market            gold and currency prices
    ├── widget            widget providers and updates
    └── ui                app interface (Compose)
```

## Font licenses

The fonts come from [Google Fonts](https://github.com/google/fonts). Each license is in `app/src/main/assets/licenses`.
