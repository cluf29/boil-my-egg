# Cooking model — Boil My Egg

This document describes the model implemented in
`app/src/main/java/ch/cluf/boilmyegg/core/CookingCalculator.kt`.
It explicitly separates **facts / standard formulas** from **calibration
assumptions** and **limitations**.

## 1. Water boiling point versus altitude

### Formula (fact — standard formulas)

1. Atmospheric pressure in the troposphere (standard atmosphere):

   ```
   P(h) = 1013.25 × (1 − 2.25577×10⁻⁵ × h)^5.25588   [hPa, h in m]
   ```

2. Boiling point from the Antoine equation for water (constants valid for
   1–100 °C, pressure in mmHg, temperature in °C):

   ```
   log10(P_mmHg) = 8.07131 − 1730.63 / (233.426 + T)
   T_b = 1730.63 / (8.07131 − log10(P_mmHg)) − 233.426
   ```

   with `P_mmHg = P(h) × 0.750061683`.

### Reference values

| Altitude | Pressure | Boiling point |
|---:|---:|---:|
| −500 m | 1070 hPa | 101.65 °C |
| 0 m | 1013 hPa | 100.00 °C |
| 500 m | 955 hPa | 98.34 °C |
| 1500 m | 846 hPa | 95.03 °C |
| 3000 m | 701 hPa | 90.03 °C |
| 5000 m | 540 hPa | 83.33 °C |

Near sea level, the decrease is **0.332 °C per 100 m** (≈ 0.33 °C / 100 m).
The linear approximation `100 − 0.0033 × h` stays within 0.2 °C of the full
formula up to 5000 m.

Altitude is **clamped to [−500 m; 5000 m]** in the calculation (out-of-range
values are clamped) to stay within the validity domain and avoid model
divergence. At altitude, food-safety guides (NMSU Extension, *High Altitude
Cooking*, and USDA FSIS, *High Altitude Cooking*) point out that water boils
cooler and cooking times must be extended; these guides remain empirical
references, not a calibration of this model.

## 2. Cooking time — boiling-water mode (BOILING_WATER)

### Base times (French reference scale)

- **Base times at 0 m**, **already boiling** water (count from when the **boil
  resumes**), **room-temperature** egg (20 °C), size **M**:
  - soft-boiled: **3 min**;
  - medium-boiled: **6 min**;
  - hard-boiled: **9 min**.

This is the French reference scale (CNPO / lesoeufs.fr: 3 / 6 / 9 min). US
publications **diverge**: for example, Serious Eats gives about 11 min for a
large hard-boiled egg straight from the fridge; the app follows the French
scale, not the US scale.

### Calibration assumptions (not facts)

- **Target temperatures** (modelling convention; coagulation is not a single
  temperature): 65 °C (soft-boiled), 70 °C (medium-boiled), 78 °C
  (hard-boiled).
- **Size**: factor S = 0.9; M = 1.0; L = 1.1. Order of magnitude from thermal
  diffusion (mass^(2/3): 45 g / 55 g → 0.87; 65 g / 55 g → 1.12), rounded.
- **Starting temperature**: fridge 4 °C, room 20 °C.

### Formula

```
T_b = boilingPoint(altitude)
t = base_minutes(doneness) × size_factor
    × ln((T_b − T_start) / (T_b − T_target))
    / ln((100 − 20) / (100 − T_target))
```

Interpretation: Newtonian heating of the egg (the heating rate is proportional
to `T_water − T_egg`), normalised to the 0 m / room / water at 100 °C
reference. The result is rounded to the nearest second. The formula is
**monotonically increasing with altitude**: higher up, water boils cooler, the
thermal gap is smaller, so it takes longer.

### Reference values (size M egg)

| Altitude | Soft-boiled (room / fridge) | Medium-boiled (room / fridge) | Hard-boiled (room / fridge) |
|---:|---:|---:|---:|
| 0 m | 3.0 / 3.7 min | 6.0 / 7.1 min | 9.0 / 10.3 min |
| 1500 m | 3.3 / 4.0 min | 6.7 / 7.9 min | 10.3 / 11.7 min |
| 3000 m | 3.7 / 4.5 min | 7.7 / 8.9 min | 12.3 / 13.7 min |
| 5000 m | 4.5 / 5.3 min | 9.5 / 10.9 min | 17.3 / 18.8 min |

At 0 m, a size M soft-boiled egg ranges from 2.7 min (S) to 3.3 min (L); a
size M hard-boiled egg from 8.1 min (S) to 9.9 min (L). Plausibility check: a
size M hard-boiled egg straight from the fridge at 0 m gives **10 min 16 s**
(616 s), which is indeed ≈ 10 min.

### Real effect of altitude

- **In lowlands** (0–500 m): the effect is **marginal**, less than 20 s on a
  medium or hard-boiled egg. A standard timer is almost enough.
- **At 1500 m** (central Valais, Alps): +0.3 to +1.3 min depending on
  doneness.
- **At 3000 m**: +0.7 to +3.3 min depending on doneness.

## 3. Cold-water mode (COLD_WATER), egg count and hob

### Measurements (facts — Lucas, 2026-12-28)

- Altitude **172 m**, **size M** eggs, **room temperature**, **cold tap
  water**, **hob at maximum**, eggs placed in the pot **before switching on**.
- Equipment (confirmed by Lucas): **ceramic hob**, **small saucepan**, **just
  enough water to cover the eggs** (1 egg).
- Doneness: **MEDIUM** — corrected by Lucas on 2026-12-28 (the initial
  "hard-boiled" hypothesis, then "soft-boiled", were wrong).
- **1 egg**: **8 min 00 s** total from switching on.
- **2 eggs**: **8 min 30 s** total from switching on.

### Formula (anchored on the measurement, extrapolated for the rest)

```
t_offset_ref = 480 s − t_boiling(MEDIUM, M, ROOM, 172 m)
t_heat(hob) = t_offset_ref × hob_factor

t_cold(d, s, start, h, n, hob) =
    t_boiling(d, s, start, h) + t_heat(hob) + 30 s × (n − 1)
```

- `t_boiling` is **strictly** the existing boiling-water model (Antoine +
  standard atmosphere); `BOILING_WATER` mode is unchanged and ignores `n`
  **and the hob** (water kept at a boil ⇒ zero heating time, zero hob effect).
- `n` (egg count) is **clamped to 1..6** (out-of-range values are clamped).
- With the 3 / 6 / 9 min scale, `t_boiling(MEDIUM, M, ROOM, 172 m) = 364 s`
  (6:04), so **`t_offset_ref = 480 − 364 = 116 s` (1 min 56 s)** for the
  ceramic reference hob (factor ×1.00).
- **Exact anchor**: at 172 m, MEDIUM, M, room temperature, ceramic:
  `364 + 116 = 480 s` (**8:00**) for 1 egg, `+ 30 = 510 s` (**8:30**) for 2
  eggs. The offset is recomputed from the current `t_boiling`: the anchor
  stays exact even if the base scale changes.
- **+30 s per egg beyond the first**: linear calibration on the only measured
  pair, 1 → 2 eggs; extrapolation to 3–6 eggs is an **assumed approximation**
  (not measured).

#### Hob factors (estimates, not measured — except ceramic)

| Hob | Factor on heating time | Rationale / status |
|---|---:|---|
| Ceramic | **×1.00** | **Measured reference** (172 m, 8:00 / 8:30) |
| Induction | **×0.85** | Estimate: heating ~15% faster |
| Gas | **×1.05** | Estimate: slight heat loss around a small saucepan |

These factors are **approximations** (no comparative measurements); they apply
only to the heating offset (not to the boiling time) and the user can correct
them with "Adjust" (specific to the hob).

- **Soft-boiled and hard-boiled in cold water (not measured)**: **same
  additive heating offset** as medium-boiled (116 s × hob factor), i.e.
  heating time + boiling-water time. The additive offset remains physical
  (heating + cooking) and preserves the order soft < medium < hard.
- **Altitude, size, fridge/room**: their sensitivities are inherited from
  `t_boiling` (the heating offset is constant). Not measured in cold water at
  other altitudes; simplest and most consistent choice.
- The result is monotonically increasing with altitude, size, fridge versus
  room temperature, egg count, doneness and hob factor (induction < ceramic <
  gas).

### Reference values — COLD_WATER, M, room, ceramic, 1 egg

| Altitude | Soft-boiled (SOFT) | Medium-boiled (MEDIUM) | Hard-boiled (HARD) |
|---:|---:|---:|---:|
| **172 m** | 4:58 (298 s) | **8:00** (480 s) — measured | 11:04 (664 s) |
| 1500 m | 5:15 (315 s) | 8:39 (519 s) | 12:16 (736 s) |
| 3000 m | 5:40 (340 s) | 9:35 (575 s) | 14:13 (853 s) |

For 2 eggs at 172 m (M, room, ceramic): soft-boiled 328 s (5:28),
**medium-boiled 510 s (8:30, measured)**, hard-boiled 694 s (11:34); at
1500 m: 345 s (5:45), 549 s (9:09), 766 s (12:46). At 172 m, 6 medium-boiled
eggs: 10:30 (630 s). Hob effect at 172 m, medium-boiled, 1 egg: induction
463 s (7:43), ceramic 480 s (8:00), gas 486 s (8:06). The model maximum
(hard-boiled, L, fridge, 5000 m, 6 eggs, gas) is 25:15 (1515 s), below the
1 h service bound.

Physical consistency: at 172 m, cold-water medium-boiled (8:00) is longer
than boiling-water medium-boiled (6:04), i.e. +1 min 56 s of heating.

## 4. User adjustments (factor per combination)

To correct a poorly estimated time or to cook differently, the user can enter
the time actually observed. The **default model is never modified**: a
multiplicative factor is applied instead.

- **Adjustment key** (without altitude):
  `(doneness, size, egg temperature, start mode, hob, egg count)`. Altitude
  remains in the model: the factor applies to the model time computed at the
  current altitude. The hob is part of the key (hob-specific overrides).
- **Final time** = `model_time(current altitude) × factor`, rounded to the
  nearest second (pure function `CookingAdjustments.adjustedSeconds`, clamped
  to [1 s; 1 h] like the service).
- **Factor** = `entered time (mm:ss) / model_time` for the current combination
  and altitude, **clamped to [0.5; 2.0]**.
- **Back to the estimate**: entering the exact estimated time (or using
  "Reset to estimated time") removes the override (no factor).
- **Storage**: the app's private SharedPreferences, file
  `cooking_adjustments`, text key
  `DONENESS|SIZE|START|WATERMODE|PLATE|EGGCOUNT` (e.g.
  `MEDIUM|M|ROOM|COLD_WATER|VITROCERAMIQUE|2`), value = decimal factor as
  text. No personal data, no network. Old 5-field keys (without hob) are
  ignored on read.
- **Management**: the Timer tab's **My time** dialog explains the feature in
  plain language and shows the estimated time, the matching settings, a
  prefilled mm:ss field, ±10 s / ±1 min buttons, a live preview (estimated →
  your time, adjusted ×factor), and a reset action when a personal time
  exists. The Settings tab lists saved **Personal times** with their
  combination and resulting time, with individual deletion and **Clear all**.
  When a personal time applies, the timer card shows "Your personal time
  (adjusted ×1.06)" with a one-tap **Reset to estimated time** button.
- **Limitations**: the factor is stored per combination, not per altitude (a
  correction measured at one altitude applies to all altitudes); a single
  measurement may be imprecise; the [0.5; 2.0] bounds limit data-entry
  mistakes; changing a setting creates another key.

## 5. Sources

Facts / formulas:

- Standard atmosphere (ISA) barometric formula, e.g.
  <https://en.wikipedia.org/wiki/Barometric_formula>.
- Antoine equation and water constants (NIST Chemistry WebBook,
  <https://webbook.nist.gov/chemistry/>; usual values 8.07131 / 1730.63 /
  233.426 for 1–100 °C).
- **French egg cooking scale (3 / 6 / 9 min from when the boil resumes)**:
  Les œufs / CNPO,
  <https://www.lesoeufs.fr/tout-savoir/se-faire-cuire-oeuf/>.
- **US publications (divergent, not used for base times)**: Serious Eats,
  *The Secrets to Peeling Hard Boiled Eggs* (~11 min for a large hard-boiled
  egg straight from the fridge),
  <https://www.seriouseats.com/the-secrets-to-peeling-hard-boiled-eggs>;
  Serious Eats, *Perfect Soft-Boiled Eggs*,
  <https://www.seriouseats.com/perfect-soft-boiled-eggs>.
- **Altitude / food safety**: NMSU Extension, *High Altitude Cooking* (guide
  E-215), <https://pubs.nmsu.edu/_e/E215/>; USDA FSIS, *High Altitude
  Cooking*,
  <https://www.fsis.usda.gov/food-safety/safe-food-handling-and-preparation/food-safety-basics/high-altitude-cooking>;
  Colorado State University Extension, *High Elevation Hard Cooked Eggs*,
  <https://extension.colostate.edu/resource/high-altitude-hard-cooked-eggs/>.
- **Food safety (undercooked eggs)**: Santé publique France, *Salmonellose —
  la maladie*,
  <https://www.santepubliquefrance.fr/maladies-et-traumatismes/maladies-infectieuses-d-origine-alimentaire/salmonellose/la-maladie>.

Culinary altitude rules (often +1 min per 300 m above 900 m) are **empirical
and more generous** than this physical model, which deliberately remains
conservative and consistent. They are not used as calibration.

## 6. Model limitations

- **Approximation, not a guarantee**: a single real cooking test serves as the
  cold-water anchor (172 m, medium-boiled, 1 and 2 eggs, ceramic hob); the
  model has not been validated at several altitudes, nor for 3–6 eggs, nor
  for soft/hard-boiled cold-water starts (extrapolated with the same additive
  heating offset as medium-boiled), nor for other hobs (induction ×0.85 and
  gas ×1.05 factors = **unmeasured estimates**). To be adjusted after testing.
- In **BOILING_WATER** mode, it assumes **already boiling** water when the egg
  is lowered in and a gentle boil (count from when the boil resumes, as in the
  French scale). Lowering the egg drops the water temperature for a few
  moments (not modelled).
- In **COLD_WATER** mode, the total time from switching on is anchored on the
  172 m measurement, made with a **ceramic hob** (at maximum), a **small
  saucepan** and **just enough water to cover the eggs**: the heating phase
  (hob type, water volume, saucepan, lid) is not modelled separately
  (reference heating offset 1:56, modulated by an approximate hob factor). A
  different hob, water volume or saucepan would change the heating time. The
  altitude/size/temperature/doneness sensitivities are inherited from the
  boiling-water model.
- **Egg count**: linear effect of +30 s per egg calibrated on 1 → 2 eggs only,
  extrapolated to 6; in boiling water the effect is assumed to be zero.
- **Culinary scales**: US sources diverge from the French scale (e.g.,
  hard-boiled 11 min for a large fridge egg in Serious Eats); the app follows
  the FR 3 / 6 / 9 min scale, and user adjustments allow local corrections.
- Actual **size** and **initial temperature** vary from egg to egg; kitchen
  room temperature is assumed to be 20 °C.
- Does not model the saucepan, burner power, lid, or the difference between
  GPS altitude and the actual pressure of the day (weather).
- **GPS altitude** is the WGS84 ellipsoid altitude, with an error of about
  ±20 m (≈ 0.07 °C, negligible compared to other uncertainties) and a possible
  offset from the local geoid of a few tens of metres.
- Above **5000 m**, the model is clamped and becomes very steep near the
  target temperature (especially for hard-boiled eggs): do not use it as a
  reference for extreme high mountains or for food safety.
- **User adjustments** are local multiplicative factors (see section 4): they
  do not validate the model and remain clamped to [0.5; 2.0].
- Times are **estimates**; the user remains in control of their cooking.

## 7. Food safety

Undercooked eggs (soft-boiled, medium-boiled, poached) are **not advised for
vulnerable people**: pregnant women, young children, elderly or
immunocompromised people (Santé publique France / FOPH recommendation). This
note is displayed in the app below the cooking options. Source: Santé
publique France, *Salmonellose — la maladie*,
<https://www.santepubliquefrance.fr/maladies-et-traumatismes/maladies-infectieuses-d-origine-alimentaire/salmonellose/la-maladie>.
