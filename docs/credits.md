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
