# Credits and licenses

## "Chicken" finish sound

- **Bundled file**: `app/src/main/res/raw/poule.ogg` — 4.0 s excerpt
  (OGG Vorbis, ~33 KB).
- **Source work**: *Chickens demanding food.ogg* by **alys** (PDSounds.org).
- **License**: **public domain** (PDSounds.org / Wikimedia Commons).
- **Source**:
  <https://commons.wikimedia.org/wiki/File:Chickens_demanding_food.ogg>
- **Usage**: played once when the timer ends via `MediaPlayer` on the alarm
  channel; falls back to the system alarm sound if playback fails or if the
  user selects "System" in "Finish sound".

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
