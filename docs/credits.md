# Credits and licenses

## Finish sounds

All bundled finish sounds are short excerpts (2–4 s, trimmed, faded, mono
Ogg Vorbis ~64–84 kbps) re-encoded from public-domain or CC0 recordings. The
files are played once when the timer ends via `MediaPlayer` on the alarm
channel; playback falls back to the default chicken sound and then to the
system alarm if a sound or a picked phone ringtone cannot be played.

### "Chicken" (default)

- **Bundled file**: `app/src/main/res/raw/poule.ogg` — 4.0 s excerpt
  (Ogg Vorbis, ~33 KB).
- **Source work**: *Chickens demanding food.ogg* by **alys** (PDSounds.org).
- **License**: **public domain** (PDSounds.org / Wikimedia Commons).
- **Source**:
  <https://commons.wikimedia.org/wiki/File:Chickens_demanding_food.ogg>

### "Hen"

- **Bundled file**: `app/src/main/res/raw/caquetement.ogg` — 2.0 s excerpt
  (Ogg Vorbis, ~20 KB).
- **Source work**: *Hen cluck.ogg* by **Edo.pt2** (own work).
- **License**: **CC0 1.0** (Creative Commons Zero, public domain dedication).
- **Source**:
  <https://commons.wikimedia.org/wiki/File:Hen_cluck.ogg>

### "Rooster"

- **Bundled file**: `app/src/main/res/raw/coq.ogg` — 3.3 s excerpt
  (Ogg Vorbis, ~30 KB).
- **Source work**: *Medium rooster crowing.ogg* by **alys** (PDSounds.org).
- **License**: **public domain** (PDSounds.org / Wikimedia Commons).
- **Source**:
  <https://commons.wikimedia.org/wiki/File:Medium_rooster_crowing.ogg>

### "Hens"

- **Bundled file**: `app/src/main/res/raw/poules.ogg` — 3.5 s excerpt
  (Ogg Vorbis, ~30 KB).
- **Source work**: *Hens leaving coop.ogg* by **alys** (PDSounds.org).
- **License**: **public domain** (PDSounds.org / Wikimedia Commons).
- **Source**:
  <https://commons.wikimedia.org/wiki/File:Hens_leaving_coop.ogg>

## Phone ringtone

Users can also pick any ringtone, alarm or notification sound already on
their phone with the Android system ringtone picker (`RingtoneManager`). Only
the picked URI is stored locally in the app's private preferences; the sound
itself stays on the device and the app declares no storage or audio
permission.

## Cooking model and sources

The cooking time model and its calibration are documented in
[`docs/cooking-model.md`](cooking-model.md), including the full source list:

- French egg cooking scale (3 / 6 / 9 min): Les œufs / CNPO,
  <https://www.lesoeufs.fr/tout-savoir/se-faire-cuire-oeuf/>.
- Standard atmosphere barometric formula and Antoine equation (NIST Chemistry
  WebBook, <https://webbook.nist.gov/chemistry/>).
- High-altitude cooking and food-safety guides: NMSU Extension (E-215),
  USDA FSIS and Colorado State University Extension.
- Food safety for undercooked eggs: Santé publique France.

The app includes no third-party code libraries beyond AndroidX, Kotlin and
Jetpack Compose, all distributed under the Apache License 2.0.
