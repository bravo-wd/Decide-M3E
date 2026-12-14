# 决择 · Decide M3E

[![Latest Release](https://img.shields.io/github/v/release/bravo-wd/Decide-M3E)](https://github.com/bravo-wd/Decide-M3E/releases)
[![Downloads](https://img.shields.io/github/downloads/bravo-wd/Decide-M3E/total?logo=github&color=4C4ECD)](https://github.com/bravo-wd/Decide-M3E/releases)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026%2B)-3DDC84?logo=android&logoColor=white)](https://developer.android.com)

**决择 (DecideM3E)** is a Material 3 Expressive Android random decision app combining a **Weighted Spin Wheel (转盘)**, **Polyhedral Dice Roller (多面体骰子)**, and **3D Coin Flip (掷硬币)** with linear-motor LRA haptics and Google Sans Flex rounded typography.

## Features

- **Weighted Spin Wheel (转盘)**:
  - 4 localized built-in presets (*今天吃什么 / 做个决定 / 喝点什么 / 聚会挑战*) plus full **Create / Edit / Delete** wheel management and `1x / 2x / 3x` option weights.
  - Flat solid M3E tonal slice palette (no gradients), `Cookie9Sided` center spin hub + primary spin CTA, spring-deflecting 12-o'clock pointer, and sector-crossing LRA detent ticks.
  - Optional **Eliminate After Pick (抽中后暂不重复)** mode with deferred slice removal until the next spin starts.
- **Polyhedral Dice Roller (骰子)**:
  - Supports **D4, D6, D8, D10, D12** in **1 / 2 / 3 / 4 / 6** dice sets (`D6` renders classic pip faces; polyhedral dice use M3E geometric shapes).
  - **Tap any die to lock/hold** its value across rolls, **Shake-to-Roll** accelerometer support, cascading LRA tumble haptics, and automatic total sum + breakdown badges.
- **3D Coin Flip (硬币)**:
  - Flip **1 / 2 / 3 coins** simultaneously in classic **正 / 反 (Heads / Tails)** mode with parabolic 3D `rotationX` flip animation (`Cookie12Sided` Heads vs `Clover8Leaf` Tails).
  - Tap or shake to flip (respecting the Shake setting), session Heads/Tails tally badges, and thumb-flick + metallic land haptics.
- **Material 3 Expressive UI & Typography**:
  - Bundled **Google Sans Flex** (`ROND = 100`) rounded variable typography across all roles.
  - Icon-only floating pill dock when unselected that smoothly expands the active tab's label (`4.84` constant weight sum, zero horizontal jitter) and auto-hides when scrolling down overflowing pages.
  - Unified History sheet (`Wheel / Dice / Coin` filters) with swipe-to-delete + inline Undo.
  - Interactive live-preview **Theme Picker** (`Auto / Dark`), split-circle **Palette Picker** (`Orion / Ocean / Forest / Sunset`), standalone **Material You** & **AMOLED Black** toggles, 120Hz display refresh preference, and CN / EN / Follow-System switching.

## Build

### Prerequisites

- JDK 17+
- Android SDK Platform 36.1 (`compileSdk = 36` minor 1, `minSdk = 26`, `targetSdk = 36`)

Set `ANDROID_HOME` or configure `sdk.dir` in `local.properties` to point to your Android SDK.

### Build from source

```bash
git clone https://github.com/bravo-wd/Decide-M3E.git
cd Decide-M3E
```

Run unit tests:

```bash
./gradlew testDebugUnitTest
```

Build the Release APK:

```bash
./gradlew assembleRelease
```

## Download

Pre-built signed APKs are available on the [Releases](https://github.com/bravo-wd/Decide-M3E/releases) page.

## License

Licensed under the GNU General Public License v3.0. See [LICENSE](LICENSE) for details.
