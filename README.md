# 决择 · Decide M3E

[![Latest Release](https://img.shields.io/github/v/release/bravo-wd/Decide-M3E)](https://github.com/bravo-wd/Decide-M3E/releases)
[![Downloads](https://img.shields.io/github/downloads/bravo-wd/Decide-M3E/total?logo=github&color=4C4ECD)](https://github.com/bravo-wd/Decide-M3E/releases)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026%2B)-3DDC84?logo=android&logoColor=white)](https://developer.android.com)

**决择 (DecideM3E)** is a Material 3 Expressive Android random decision app combining a **Weighted Spin Wheel (转盘)**, **Polyhedral Dice Roller (多面体骰子)**, and **3D Coin Flip (掷硬币)** with linear-motor LRA haptics.

## Features

- **Weighted Spin Wheel (转盘)**:
  - 4 localized built-in presets (*今天吃什么 / 做个决定 / 喝点什么 / 聚会挑战*) plus full **Create / Edit / Delete** wheel management and `1x / 2x / 3x` option weights.
  - Flat solid M3E tonal slice palette (no gradients), `Cookie9Sided` spin hub, one-way clockwise flick gesture, spring-deflecting 12-o'clock pointer, and sector-crossing LRA detent ticks.
  - Optional **Eliminate After Pick (抽中后暂不重复)** mode that removes picked options on subsequent spins until reset.
- **Polyhedral Dice Roller (骰子)**:
  - Supports **D4, D6, D8, D10, D12, D20** in **1 / 2 / 3 / 4 / 6** dice sets (`D6` renders classic pip faces; polyhedral dice use M3E geometric shapes).
  - **Tap any die to lock/hold** its value across rolls, **Shake-to-Roll** accelerometer support, cascading LRA tumble haptics, and automatic total sum + breakdown calculation.
- **3D Coin Flip (硬币)**:
  - Flip **1 / 2 / 3 coins** simultaneously with parabolic 3D `rotationX` flip animation (`Cookie12Sided` Heads vs `Clover8Leaf` Tails).
  - Switchable face presets (**正 / 反**, **是 / 否**, **去 / 不去**), tap or shake to flip, session Heads/Tails tally, and thumb-flick + metallic land haptics.
- **History & Material 3 Expressive UI**:
  - Unified History sheet (`Wheel / Dice / Coin` filters) with swipe-to-delete + inline Undo.
  - Orion-inspired color palettes (`ORION`, `OCEAN`, `FOREST`, Material You `DYNAMIC`), Auto / Dark theme mode, independent AMOLED pure-black toggle, fixed-width zero-jitter floating pill dock, 120Hz display refresh preference, and CN / EN / Follow-System language switching.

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
