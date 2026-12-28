# Modèle de calcul — Boil My Egg

Ce document décrit le modèle implémenté dans
`app/src/main/java/ch/cluf/boilmyegg/core/CookingCalculator.kt`.
Il distingue explicitement les **faits / formules standards** des
**hypothèses de calibration** et des **limites**.

## 1. Point d'ébullition de l'eau selon l'altitude

### Formule (fait — formules standards)

1. Pression atmosphérique dans la troposphère (atmosphère standard) :

   ```
   P(h) = 1013,25 × (1 − 2,25577×10⁻⁵ × h)^5,25588   [hPa, h en m]
   ```

2. Point d'ébullition par l'équation d'Antoine pour l'eau (constantes
   valables pour 1–100 °C, pression en mmHg, température en °C) :

   ```
   log10(P_mmHg) = 8,07131 − 1730,63 / (233,426 + T)
   T_b = 1730,63 / (8,07131 − log10(P_mmHg)) − 233,426
   ```

   avec `P_mmHg = P(h) × 0,750061683`.

### Valeurs de référence

| Altitude | Pression | Point d'ébullition |
|---:|---:|---:|
| −500 m | 1070 hPa | 101,65 °C |
| 0 m | 1013 hPa | 100,00 °C |
| 500 m | 955 hPa | 98,34 °C |
| 1500 m | 846 hPa | 95,03 °C |
| 3000 m | 701 hPa | 90,03 °C |
| 5000 m | 540 hPa | 83,33 °C |

Au voisinage du niveau de la mer, la baisse est de **0,332 °C par 100 m**
(≈ 0,33 °C / 100 m). L'approximation linéaire `100 − 0,0033 × h` reste à
moins de 0,2 °C de la formule complète jusqu'à 5000 m.

L'altitude est **bornée à [−500 m ; 5000 m]** dans le calcul (valeurs hors
plage clampées), pour rester dans le domaine de validité et éviter une
divergence du modèle. En altitude, les guides de sécurité alimentaire
(NMSU Extension, *High Altitude Cooking*, et USDA FSIS, *High Altitude
Cooking*) rappellent que l'eau bout plus froid et qu'il faut allonger les
temps de cuisson ; ces guides restent des repères empiriques, pas une
calibration de ce modèle.

## 2. Temps de cuisson — mode eau bouillante (BOILING_WATER)

### Temps de base (échelle française de référence)

- **Temps de base à 0 m**, eau **déjà bouillante** (compter depuis la
  **reprise de l'ébullition**), œuf **ambiant (20 °C)**, taille **M** :
  - à la coque : **3 min** ;
  - mollet : **6 min** ;
  - dur : **9 min**.

C'est l'échelle française de référence (CNPO / lesoeufs.fr : 3 / 6 / 9 min).
Les publications américaines **divergent** : p. ex. Serious Eats indique
environ 11 min pour un œuf dur de taille large sortant du frigo ; l'app suit
l'échelle française et non l'échelle US.

### Hypothèses de calibration (pas des faits)

- **Températures cibles** (convention de modélisation, la coagulation n'est
  pas une température unique) : 65 °C (à la coque), 70 °C (mollet), 78 °C
  (dur).
- **Taille** : facteur S = 0,9 ; M = 1,0 ; L = 1,1. Ordre de grandeur issu
  de la diffusion thermique (masse^(2/3) : 45 g / 55 g → 0,87 ; 65 g / 55 g
  → 1,12), arrondi.
- **Départ** : frigo 4 °C, ambiant 20 °C.

### Formule

```
T_b = boilingPoint(altitude)
t = base_minutes(cuisson) × facteur_taille
    × ln((T_b − T_départ) / (T_b − T_cible))
    / ln((100 − 20) / (100 − T_cible))
```

Interprétation : échauffement newtonien de l'œuf (la vitesse de montée en
température est proportionnelle à l'écart `T_eau − T_œuf`), normalisé sur la
référence 0 m / ambiant / eau à 100 °C. Le résultat est arrondi à la seconde.
La formule est **monotone croissante en altitude** : plus haut, l'eau bout
plus froid, l'écart thermique est plus faible, donc c'est plus long.

### Valeurs de référence (œuf M)

| Altitude | Coque (ambiant / frigo) | Mollet (ambiant / frigo) | Dur (ambiant / frigo) |
|---:|---:|---:|---:|
| 0 m | 3,0 / 3,7 min | 6,0 / 7,1 min | 9,0 / 10,3 min |
| 1500 m | 3,3 / 4,0 min | 6,7 / 7,9 min | 10,3 / 11,7 min |
| 3000 m | 3,7 / 4,5 min | 7,7 / 8,9 min | 12,3 / 13,7 min |
| 5000 m | 4,5 / 5,3 min | 9,5 / 10,9 min | 17,3 / 18,8 min |

À 0 m, l'œuf à la coque M varie de 2,7 min (S) à 3,3 min (L) ; l'œuf dur M
de 8,1 min (S) à 9,9 min (L). Contrôle de plausibilité : un œuf dur M
sortant du frigo à 0 m donne **10 min 16 s** (616 s), soit bien ≈ 10 min.

### Effet réel de l'altitude

- **En plaine** (0–500 m) : l'effet est **marginal**, moins de 20 s sur un
  œuf mollet ou dur. Un minuteur standard suffit presque.
- **À 1500 m** (Valais central, Alpes) : +0,3 à +1,3 min selon la cuisson.
- **À 3000 m** : +0,7 à +3,3 min selon la cuisson.

## 3. Mode eau froide (COLD_WATER), nombre d'œufs et plaque

### Mesures (faits — Lucas, 2026-12-28)

- Altitude **172 m**, œufs **taille M**, **température ambiante**, **eau froide
  du robinet**, **plaque à fond**, œufs déposés **avant l'allumage**.
- Matériel (précision Lucas) : **plaque vitrocéramique**, **petite
  casserole**, **juste assez d'eau pour recouvrir les œufs** (1 œuf).
- Cuisson : **MOLLET (MEDIUM)** — corrigé par Lucas le 2026-12-28 (l'hypothèse
  initiale « dur », puis « à la coque », étaient erronées).
- **1 œuf** : **8 min 00 s** au total depuis l'allumage.
- **2 œufs** : **8 min 30 s** au total depuis l'allumage.

### Formule (ancrée sur la mesure, extrapolée pour le reste)

```
t_offset_ref = 480 s − t_boiling(MEDIUM, M, AMBIANT, 172 m)
t_chauffe(plaque) = t_offset_ref × facteur_plaque

t_cold(d, s, start, h, n, plaque) =
    t_boiling(d, s, start, h) + t_chauffe(plaque) + 30 s × (n − 1)
```

- `t_boiling` est **strictement** le modèle eau bouillante existant
  (Antoine + atmosphère standard) ; le mode `BOILING_WATER` n'est pas modifié
  et ignore `n` **et la plaque** (eau maintenue à ébullition ⇒ temps de
  chauffe nul, l'effet de la plaque est nul).
- `n` (nombre d'œufs) est **borné à 1..6** (valeurs hors plage clampées).
- Avec l'échelle 3 / 6 / 9 min, `t_boiling(MEDIUM, M, AMBIANT, 172 m) = 364 s`
  (6:04), donc **`t_offset_ref = 480 − 364 = 116 s` (1 min 56 s)** pour la
  plaque de référence vitrocéramique (facteur ×1,00).
- **Ancre exacte** : à 172 m, MOLLET, M, ambiant, vitrocéramique :
  `364 + 116 = 480 s` (**8:00**) pour 1 œuf, `+ 30 = 510 s` (**8:30**) pour
  2 œufs. L'offset est recalculé à partir de `t_boiling` courant : l'ancre
  reste exacte même si l'échelle de base change.
- **+30 s par œuf au-delà du premier** : calibration linéaire sur la seule
  paire mesurée 1 → 2 œufs ; l'extrapolation à 3–6 œufs est une
  **approximation supposée** (non mesurée).

#### Facteurs de plaque (estimations non mesurées, sauf vitrocéramique)

| Plaque | Facteur sur le temps de chauffe | Justification / statut |
|---|---:|---|
| Vitrocéramique | **×1,00** | **Référence mesurée** (172 m, 8:00 / 8:30) |
| Induction | **×0,85** | Estimation : montée en température ~15 % plus rapide |
| Gaz | **×1,05** | Estimation : légère perte de chaleur autour d'une petite casserole |

Ces facteurs sont des **approximations** (aucune mesure comparative) ; ils ne
s'appliquent qu'à l'offset de chauffe (pas au temps de cuisson à ébullition)
et l'utilisateur peut les corriger via « Ajuster » (spécifique à la plaque).

- **Coque et dur en eau froide (non mesurés)** : **même offset de chauffe
  additif** que le mollet (116 s × facteur plaque), c.-à-d. temps de chauffe
  + temps eau bouillante. L'offset additif reste physique (chauffe + cuisson)
  et préserve l'ordre coque < mollet < dur.
- **Altitude, taille, frigo/ambiant** : leurs sensibilités sont héritées de
  `t_boiling` (l'offset de chauffe est constant). Non mesuré en eau froide à
  d'autres altitudes ; choix le plus simple et cohérent.
- Le résultat est monotone croissant en altitude, taille, frigo vs ambiant,
  nombre d'œufs, type de cuisson et facteur de plaque (induction <
  vitrocéramique < gaz).

### Valeurs de référence — COLD_WATER, M, ambiant, vitrocéramique, 1 œuf

| Altitude | Coque (SOFT) | Mollet (MEDIUM) | Dur (HARD) |
|---:|---:|---:|---:|
| **172 m** | 4:58 (298 s) | **8:00** (480 s) — mesure | 11:04 (664 s) |
| 1500 m | 5:15 (315 s) | 8:39 (519 s) | 12:16 (736 s) |
| 3000 m | 5:40 (340 s) | 9:35 (575 s) | 14:13 (853 s) |

Pour 2 œufs à 172 m (M, ambiant, vitrocéramique) : coque 328 s (5:28),
**mollet 510 s (8:30, mesure)**, dur 694 s (11:34) ; à 1500 m : 345 s (5:45),
549 s (9:09), 766 s (12:46). À 172 m, 6 œufs mollet : 10:30 (630 s). Effet
plaque à 172 m, mollet 1 œuf : induction 463 s (7:43), vitrocéramique 480 s
(8:00), gaz 486 s (8:06). Le maximum du modèle (dur, L, frigo, 5000 m, 6 œufs,
gaz) est 25:15 (1515 s), sous la borne service d'1 h.

Cohérence physique : à 172 m, l'eau froide « mollet » (8:00) est plus longue
que l'eau bouillante « mollet » (6:04), soit +1 min 56 s de chauffe.

## 4. Ajustements utilisateur (facteur par combinaison)

Pour permettre de corriger un temps mal estimé ou de cuisiner autrement,
l'utilisateur peut saisir le temps réellement constaté. Le **modèle par défaut
n'est jamais modifié** : on applique un facteur multiplicatif.

- **Clé d'ajustement** (sans altitude) :
  `(cuisson, taille, température de l'œuf, mode de départ, plaque, nombre
  d'œufs)`. L'altitude reste portée par le modèle : le facteur s'applique au
  temps modèle calculé à l'altitude courante. La plaque fait partie de la clé
  (overrides spécifiques à la plaque).
- **Temps final** = `temps_modele(altitude courante) × facteur`, arrondi à la
  seconde (fonction pure `CookingAdjustments.adjustedSeconds`, borné
  [1 s ; 1 h] comme le service).
- **Facteur** = `temps saisi (mm:ss) / temps_modele` pour la combinaison et
  l'altitude courantes, **borné à [0,5 ; 2,0]**.
- **Retour au modèle** : saisir exactement le temps du modèle (ou utiliser
  « Revenir au modèle ») supprime l'override (facteur absent).
- **Stockage** : SharedPreferences privées de l'app, fichier
  `cooking_adjustments`, clé texte
  `DONENESS|SIZE|START|WATERMODE|PLATE|EGGCOUNT` (ex.
  `MEDIUM|M|ROOM|COLD_WATER|VITROCERAMIQUE|2`), valeur = facteur décimal en
  texte. Aucune donnée personnelle, aucun réseau. Les anciennes clés à 5
  champs (sans plaque) sont ignorées à la lecture.
- **Gestion** : dialogue « Ajuster » près du temps calculé ; dialogue « Mes
  ajustements » listant les combinaisons ajustées avec suppression
  individuelle et « Tout effacer ». L'indicateur « ajusté ×1,06 — Revenir au
  modèle » s'affiche pour la combinaison courante.
- **Limites** : le facteur est mémorisé par combinaison, pas par altitude (une
  correction mesurée à une altitude s'applique à toutes les altitudes) ; une
  mesure unique peut être imprécise ; les bornes [0,5 ; 2,0] limitent les
  erreurs de saisie ; changer un réglage crée une autre clé.

## 5. Sources

Faits / formules :

- Formule barométrique de l'atmosphère standard (ISA), p. ex.
  <https://en.wikipedia.org/wiki/Barometric_formula>.
- Équation d'Antoine et constantes de l'eau (NIST Chemistry WebBook,
  <https://webbook.nist.gov/chemistry/> ; valeurs usuelles 8,07131 / 1730,63 /
  233,426 pour 1–100 °C).
- **Échelle française de cuisson des œufs (3 / 6 / 9 min depuis la reprise de
  l'ébullition)** : Les œufs / CNPO,
  <https://www.lesoeufs.fr/tout-savoir/se-faire-cuire-oeuf/>.
- **Publications US (divergentes, non retenues pour les bases)** : Serious
  Eats, *The Secrets to Peeling Hard Boiled Eggs* (env. 11 min pour un œuf
  dur large sortant du frigo),
  <https://www.seriouseats.com/the-secrets-to-peeling-hard-boiled-eggs> ;
  Serious Eats, *Perfect Soft-Boiled Eggs*,
  <https://www.seriouseats.com/perfect-soft-boiled-eggs>.
- **Altitude / sécurité alimentaire** : NMSU Extension, *High Altitude
  Cooking* (guide E-215), <https://pubs.nmsu.edu/_e/E215/> ; USDA FSIS,
  *High Altitude Cooking*,
  <https://www.fsis.usda.gov/food-safety/safe-food-handling-and-preparation/food-safety-basics/high-altitude-cooking> ;
  Colorado State University Extension, *High Elevation Hard Cooked Eggs*,
  <https://extension.colostate.edu/resource/high-altitude-hard-cooked-eggs/>.
- **Sécurité alimentaire (œufs peu cuits)** : Santé publique France,
  *Salmonellose — la maladie*,
  <https://www.santepubliquefrance.fr/maladies-et-traumatismes/maladies-infectieuses-d-origine-alimentaire/salmonellose/la-maladie>.

Les règles culinaires d'altitude (souvent +1 min par 300 m au-dessus de
900 m) sont **empiriques et plus généreuses** que ce modèle physique, qui
reste volontairement prudent et cohérent. Elles ne sont pas utilisées comme
calibration.

## 6. Limites du modèle

- **Approximation, pas une garantie** : une seule cuisson réelle sert d'ancre
  (eau froide, 172 m, mollet, 1 et 2 œufs, plaque vitrocéramique) ; le modèle
  n'a pas été validé à plusieurs altitudes, ni pour 3–6 œufs, ni pour
  coque/dur en eau froide (extrapolés par le même offset de chauffe additif
  que le mollet), ni pour les autres plaques (facteurs induction ×0,85 et gaz
  ×1,05 = **estimations non mesurées**). À ajuster après tests.
- En mode **BOILING_WATER**, il suppose l'**eau déjà bouillante** au moment
  où l'œuf est plongé et un maintien à ébullition douce (compter depuis la
  reprise de l'ébullition, comme l'échelle française). Plonger l'œuf baisse
  la température de l'eau quelques instants (non modélisé).
- En mode **COLD_WATER**, le temps total depuis l'allumage est ancré sur la
  mesure à 172 m, réalisée avec une **plaque vitrocéramique** (à fond), une
  **petite casserole** et **juste assez d'eau pour recouvrir les œufs** : la
  phase de chauffe (type de plaque, volume d'eau, casserole, couvercle) n'est
  pas modélisée séparément (offset de chauffe de référence 1:56, modulé par un
  facteur de plaque approximatif). Une autre plaque, un autre volume d'eau ou
  une autre casserole changerait le temps de chauffe. Les sensibilités
  altitude/taille/température/cuisson sont héritées du modèle eau bouillante.
- **Nombre d'œufs** : effet linéaire de +30 s/œuf calibré sur 1 → 2 œufs
  seulement, extrapolé à 6 ; en eau bouillante l'effet est supposé nul.
- **Échelles culinaires** : les sources US divergent de l'échelle française
  (ex. dur 11 min pour un large frigo chez Serious Eats) ; l'app suit
  l'échelle FR 3 / 6 / 9 min, et les ajustements utilisateur permettent de
  corriger localement.
- La **taille** réelle et la **température initiale** varient d'un œuf à
  l'autre ; la température ambiante de cuisine est supposée à 20 °C.
- Ne modélise ni la casserole, ni la puissance du feu, ni le couvercle, ni
  l'écart entre altitude GPS et pression réelle du jour (météo).
- L'**altitude GPS** est celle de l'ellipsoïde WGS84, avec une erreur de
  l'ordre de ±20 m (≈ 0,07 °C, négligeable devant les autres incertitudes) et
  un écart possible au géoïde local de quelques dizaines de mètres.
- Au-delà de **5000 m**, le modèle est borné et devient très raide à
  l'approche de la température cible (surtout pour l'œuf dur) : ne pas
  l'utiliser comme référence en haute montagne extrême ni pour la sécurité
  alimentaire.
- Les **ajustements utilisateur** sont des facteurs multiplicatifs locaux
  (voir section 4) : ils ne valident pas le modèle et restent bornés
  [0,5 ; 2,0].
- Les durées sont des **estimations** ; l'utilisateur reste maître de sa
  cuisson.

## 7. Sécurité alimentaire

Les œufs peu cuits (à la coque, mollet, pochés) sont **déconseillés aux
personnes fragiles** : femmes enceintes, jeunes enfants, personnes âgées ou
immunodéprimées (recommandation Santé publique France / OFSP). Cette note
est affichée dans l'app sous les options de cuisson. Source : Santé publique
France, *Salmonellose — la maladie*,
<https://www.santepubliquefrance.fr/maladies-et-traumatismes/maladies-infectieuses-d-origine-alimentaire/salmonellose/la-maladie>.
