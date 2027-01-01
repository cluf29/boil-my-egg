# Boil My Egg

Egg cooking timer adjusted for altitude, for Android.

Water boils at a lower temperature at altitude (~0.33 °C per 100 m), so an
egg cooks more slowly. Boil My Egg adjusts the cooking time based on altitude
(GPS or manual entry), doneness (soft-boiled / medium / hard-boiled), egg size
(S/M/L), starting temperature (fridge / room temp), water start mode, egg
count and — for cold-water starts — hob type.

The app is **100% local and offline**: no account, no ads, no analytics, no
`INTERNET` permission, no data collected or sent. Location is requested only
when you tap "Detect"; without permission, altitude can be entered manually.

## Features

- **Calculation**: boiling point (standard atmosphere + Antoine) and cooking
  time based on altitude, doneness (French scale 3 / 6 / 9 min), size,
  fridge/room start and egg count (1–6).
- **Boiling or cold water**: countdown from immersion in boiling water, or
  from switching on the hob with eggs in cold water (household anchor: 8:00
  for 1 medium-boiled egg, 8:30 for 2 eggs at 172 m).
- **Hob** (cold water only): ceramic (reference), induction, gas — adjusts
  the heating time.
- **Reliable timer**: Android foreground service, chronometer notification,
  vibration and sound at the end. Pick among four bundled royalty-free
  chicken sounds, the system alarm, or any phone ringtone/alarm/notification
  through the Android ringtone picker (local setting, preview button, clean
  fallback if a picked sound disappears; no new permission). The finish
  notification offers a **Restart** action to run the same timer again.
- **Personal cooking time**: if the estimate does not match your eggs for a
  combination of settings, tap **My time** on the Timer tab, enter your time
  (mm:ss prefilled with the estimate, ±10 s / ±1 min buttons, live preview) and
  the app remembers it for that combination. A clear indicator with one-tap
  **Reset to estimated time** is shown when it applies; saved personal times
  are explained and listed in the Settings tab (delete one or clear all).
- **Recipes**: 10 local recipe cards (soft-boiled, medium, hard, cold start,
  poached, scrambled, baked, perfect, onsen tamago, ajitsuke tamago) with
  preset timers for water-cooked eggs.
- **Three-tab navigation**: bottom bar with Timer (cooking inputs, estimated
  time, Start, personal adjustments), Recipes, and Settings (finish sound,
  language, saved adjustments, reset settings, About).
- **Home screen widget and Quick Settings tile**: a 2x1 widget and an
  Android 13+ Quick Settings tile show the last doneness and duration; one
  tap starts that timer without opening the app. With no saved timer yet,
  they open the app instead.
- **Food safety**: reminder that undercooked eggs are not advised for
  vulnerable people (pregnant women, young children, elderly or
  immunocompromised people).
- **Languages**: French (default), English, German, Italian and Spanish;
  follows the Android system language by default, with an in-app language
  selector (System, Français, English, Deutsch, Italiano, Español) stored
  locally and synced with the Android 13+ per-app language preference. See
  [`docs/i18n.md`](docs/i18n.md) to add a language.

## Architecture

A single Gradle module `app`, Kotlin + Jetpack Compose (Material 3).

```
app/src/main/java/ch/cluf/boilmyegg/
├── MainActivity.kt              Compose entry point
├── core/CookingCalculator.kt    pure Kotlin/JVM calculation (boiling + time)
├── core/CookingAdjustments.kt   personal-time factors (bounds, mm:ss steps, key)
├── core/TimerPlanner.kt         last-timer plan (altitude, seconds, format)
├── core/RecipeCatalog.kt        static recipe catalog (string resources)
├── data/AppLanguageStore.kt     in-app language preference (pure logic + store)
├── data/AppLocale.kt            locale application (LocaleManager / context wrap)
├── data/CookingAdjustmentStore.kt  local storage for adjustments
├── data/FinishSoundStore.kt     local finish-sound preference
├── data/FinishSoundPlayer.kt    raw/ringtone playback with fallback
├── location/AltitudeProvider.kt native LocationManager (no Play Services)
├── timer/                       foreground service, state, notifications, last-timer launcher
├── tile/                        Android 13+ Quick Settings tile
├── widget/                      2x1 home screen widget
└── ui/                          Timer, Recipes and Settings screens, localized labels
```

The cooking model, reference values, sources and limitations are documented in
[`docs/cooking-model.md`](docs/cooking-model.md). Recipe cards and their
sources are in [`docs/recipes.md`](docs/recipes.md), audio credits in
[`docs/credits.md`](docs/credits.md), and the translation guide in
[`docs/i18n.md`](docs/i18n.md).

## Installation

- **GitHub release**: download the APK from
  [the latest release](https://github.com/cluf29/boil-my-egg/releases/latest)
  (signed release APK, same signature for life for updates).
- **Obtainium**: paste `https://github.com/cluf29/boil-my-egg` into
  *Add App*.
  - Deep link: `obtainium://add/https://github.com/cluf29/boil-my-egg`
  - Web version:
    `https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/cluf29/boil-my-egg`

Boil My Egg is distributed under the **AGPL-3.0** license (see
[License](#license)). Release versioning and signing policy are documented in
[`docs/releases.md`](docs/releases.md).

## Build and tests

Prerequisites: JDK 17 and Android SDK with platform **API 37.2**
(`platforms;android-37.2`) and `build-tools;36.0.0`.

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

The debug APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.
Install on a connected device or emulator:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The Gradle wrapper (9.9.4) is bundled and pinned by
`distributionSha256Sum`. Versions: AGP 9.5.3, Gradle 9.9.4, Kotlin 2.5.0
(Kotlin built into AGP 9 + Compose compiler plugin 2.5.0), Compose BOM
2026.12.00, `core-ktx` 1.20.0, `activity-compose` 1.13.1, `coroutines` 1.11.0;
`compileSdk = 37` (`compileSdkMinor = 2`), `targetSdk = 36`, `minSdk = 26`
(Android 8.0). `local.properties` (`sdk.dir=...`) is not versioned.

## Contributing

Contributions are welcome! Open an issue first for non-trivial changes, then
open a pull request against `main`. See [`CONTRIBUTING.md`](CONTRIBUTING.md)
for guidelines and review criteria, and [`docs/releases.md`](docs/releases.md)
for the versioning and release policy.

## Security

The project is offline and collects no data. To report a vulnerability, see
[`SECURITY.md`](SECURITY.md). Dependencies are locked in
`app/gradle.lockfile` and scanned by `osv-scanner` in CI; the maintainer
checklist is in [`docs/security-audit.md`](docs/security-audit.md).

## Support

Boil My Egg is free and stays free: no ads, no account, no in-app purchase.
If you find it useful and wish to support the project, you can send an
optional donation via [Revolut](https://revolut.me/lucasp1e). There is no
reward or extra feature in return — the app is complete as it is.

## License

Boil My Egg is distributed under the **GNU Affero General Public License
v3.0** (`AGPL-3.0-only`). See the full text in [`LICENSE`](LICENSE).
