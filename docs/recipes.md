# Recipes — Boil My Egg

The **"Recipes"** screen is **100% local**: static cards in
`app/src/main/java/ch/cluf/boilmyegg/core/RecipeCatalog.kt`, no images, no
network, no dependencies. All titles, steps, equipment and times are Android
string resources (`res/values/strings.xml` for French and
`res/values-en/strings.xml` for English). Times are indicative for a size M
egg; the "Start timer" buttons on recipes 1–4 use the model (M, room, 1 egg,
current altitude) and any local adjustments; the poached egg uses a simple
4 min timer.

## Recipe cards

1. **Soft-boiled egg + soldiers** — 3 min from boiling water (count from when
   the boil resumes). Timer: Soft-boiled / boiling water. Safety: undercooked
   egg.
2. **Medium-boiled egg** — 6 min + ice bath. Timer: Medium / boiling water.
   Safety: undercooked egg.
3. **Hard-boiled egg** — 9 min + 15 min ice bath. Timer: Hard-boiled / boiling
   water.
4. **Medium-boiled egg – cold-water start (house method)** — 8 min for 1 egg
   (8 min 30 for 2 eggs), egg placed before switching on, ceramic hob at
   maximum, small saucepan, just enough water to cover (measurement conditions
   at 172 m). Timer: Medium / cold water. Safety: undercooked egg.
5. **Poached egg** — water at 82–88 °C, barely simmering, ~4 min, vinegar
   optional, drain on a fine-mesh sieve. Simple timer: 4 min ("Poached egg").
   Safety: undercooked egg.
6. **French-style scrambled eggs** — low heat, 5–10 min, stir constantly,
   butter. No timer (cook by eye).
7. **Baked eggs in ramekins** — oven at 180 °C, water bath, covered ramekins,
   8–12 min. No timer.
8. **Perfect egg** — 63–65 °C, 45 min to 1 h 30; ⚠️ immersion circulator or
   thermometer required. No timer. Safety: undercooked egg.
9. **Onsen tamago** — 65–68 °C, ~30 min (thermometer). No timer. Safety:
   undercooked egg.
10. **Ajitsuke tamago (ramen)** — 6–7 min in boiling water then 4–12 h
    marinade in the refrigerator. No timer. Safety: undercooked egg.

## Food safety reminder

Undercooked eggs (soft-boiled, medium-boiled, poached, perfect egg, onsen
tamago, ajitsuke tamago) are not advised for vulnerable people: pregnant
women, young children, elderly or immunocompromised people (Santé publique
France / FOPH recommendation). The reminder appears on the relevant cards and
at the bottom of the list in the app.

## Sources

- Les œufs / CNPO — cooking eggs (3 / 6 / 9 min from when the boil resumes):
  <https://www.lesoeufs.fr/tout-savoir/se-faire-cuire-oeuf/>
- Serious Eats — *Perfect Soft-Boiled Eggs*:
  <https://www.seriouseats.com/perfect-soft-boiled-eggs>
- Serious Eats — *The Secrets to Peeling Hard Boiled Eggs*:
  <https://www.seriouseats.com/the-secrets-to-peeling-hard-boiled-eggs>
- Wikipedia — *Onsen tamago*:
  <https://en.wikipedia.org/wiki/Onsen_tamago>
- Just One Cookbook — *Ramen Egg (Ajitsuke Tamago)*:
  <https://www.justonecookbook.com/ramen-egg/>
- Santé publique France — *Salmonellose — la maladie*:
  <https://www.santepubliquefrance.fr/maladies-et-traumatismes/maladies-infectieuses-d-origine-alimentaire/salmonellose/la-maladie>
