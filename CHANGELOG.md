# Changelog

All notable user-visible changes to Boil My Egg are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [1.6.0] - 2027-01-01

### Added

- **Optional support link**: a discreet support link is available in
  Settings → About. Boil My Egg stays free, with no account and no data
  collection; the app itself still makes no network requests.

**Full Changelog**: https://github.com/cluf29/boil-my-egg/compare/v1.5.0...v1.6.0

## [1.5.0] - 2026-12-29

### Added

- **Settings tab and bottom navigation**: Boil My Egg now has a three-tab
  bottom bar — Timer, Recipes and Settings. All preferences (finish sound,
  language, personal times, reset settings and About) live in the Settings
  tab, leaving the Timer tab focused on cooking.

### Changed

- **Clearer personal time**: the old "Adjust" action is now **My time**, with
  a plain-language explanation, −1 min / −10 s / +10 s / +1 min buttons, a
  live preview of the resulting time and a **Reset to estimated time** button.
  Saved personal times are listed and managed in the Settings tab.

**Full Changelog**: https://github.com/cluf29/boil-my-egg/compare/v1.4.1...v1.5.0

## [1.4.1] - 2026-12-28

### Fixed

- **App shortcut icons**: the Soft-boiled egg, Medium-boiled egg and
  Hard-boiled egg shortcuts now show their own egg icon instead of the generic
  Android placeholder icon in the long-press menu.

**Full Changelog**: https://github.com/cluf29/boil-my-egg/compare/v1.4.0...v1.4.1

## [1.4.0] - 2026-12-28

### Added

- **In-app language selector**: choose the language of Boil My Egg directly in
  the app — System default, Français, English, Deutsch, Italiano or Español.
  Your choice is saved locally and applies throughout the app (main screen,
  settings, recipes, notifications and finish sounds) without changing your
  phone's language.
- **Home screen widget**: a compact 2×1 widget shows your last cooking setting
  and lets you start that timer with one tap without opening the app. If no
  timer has been used yet, the widget opens the app.
- **Quick Settings tile** (Android 13+): add the Boil My Egg tile to your Quick
  Settings panel to start your last timer with one tap, or open the app if no
  timer has been used yet.

No new permission is required: the app stays 100% offline.

**Full Changelog**: https://github.com/cluf29/boil-my-egg/compare/v1.3.0...v1.4.0

## [1.3.0] - 2026-12-28

### Added

- **German, Italian and Spanish interface**: Boil My Egg is now available in
  French, English, German, Italian and Spanish, following the Android system
  language (and the per-app language preference on Android 13+). All screens,
  settings, help texts, recipe cards, notifications and finish-sound options
  are translated.
- **More finish sounds**: choose between four bundled royalty-free chicken
  sounds (Chicken, Hen, Rooster, Hens) and the system alarm, each with a
  preview button.
- **Phone sound**: pick any ringtone, alarm or notification sound already on
  your phone with the Android ringtone picker. The app stays 100% offline and
  asks for no new permission; if the picked sound is no longer available, it
  falls back to the default chicken sound.
- **Restart from the notification**: when a timer finishes, a **Restart**
  button on the completion notification starts the same timer again without
  opening the app.
- **App shortcuts**: long-press the Boil My Egg icon to choose **Soft-boiled
  egg**, **Medium-boiled egg** or **Hard-boiled egg** and open the app with
  that doneness already selected.

**Full Changelog**: https://github.com/cluf29/boil-my-egg/compare/v1.2.0...v1.3.0

## [1.2.0] - 2026-12-28

### Added

- **Remembered settings**: Boil My Egg now remembers your last cooking
  settings (doneness, egg size, egg temperature, water start mode, hob, egg
  count and entered altitude) and restores them the next time you open the
  app. A **Reset settings** button restores the defaults at any time.
- **About screen**: a new About screen shows the app version, the AGPL-3.0
  license, credits (chicken sound and cooking model sources) and links to the
  documentation and GitHub repository.

### Security

- Automated dependency vulnerability scanning and a documented vulnerability
  reporting and response process help catch and fix known security issues
  early.

**Full Changelog**: https://github.com/cluf29/boil-my-egg/compare/v1.1.0...v1.2.0

## [1.1.0] - 2026-12-28

### Added

- **English interface**: Boil My Egg now follows the Android system language
  (and the per-app language preference on Android 13+). French remains the
  default language. All screens, settings, help texts, recipe cards,
  notifications and finish-sound options are available in English.

**Full Changelog**: https://github.com/cluf29/boil-my-egg/compare/v1.0.0...v1.1.0

## [1.0.0] - 2026-12-28

### Added

- Altitude-adjusted egg cooking timer: water boiling point and cooking time
  based on your altitude (GPS or manual entry), doneness (soft-boiled, medium
  or hard-boiled), egg size (S/M/L), fridge or room-temperature start, water
  start mode, egg count (1–6) and — for cold-water starts — hob type.
- **Cold-water mode**: count the time from switching on the hob with eggs
  already in cold water, with ceramic, induction and gas hob settings.
- **Reliable background timer**: foreground service with a chronometer
  notification, vibration and an alarm sound at the end ("chicken" sound or
  system alarm).
- **10 local recipe cards**: soft-boiled, medium-boiled, hard-boiled,
  cold-water medium-boiled, poached, French-style scrambled, baked eggs,
  perfect egg, onsen tamago and ajitsuke tamago, with preset timers for
  water-cooked eggs.
- **Local adjustments**: enter the time you actually observed and the app
  remembers a factor for that combination, with reset, delete and clear-all.
- **Food safety reminder** for undercooked eggs and vulnerable people.
- **100% local and offline**: no account, no ads, no analytics, no
  `INTERNET` permission, no data collected or sent.
