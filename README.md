# Boil My Egg

Minuteur de cuisson des œufs ajusté à l'altitude du lieu, pour Android.

L'eau bout à plus basse température en altitude (~0,33 °C par 100 m), donc un
œuf cuit plus lentement. Boil My Egg ajuste le temps de cuisson selon
l'altitude (GPS ou saisie manuelle), le type de cuisson (à la coque / mollet /
dur), la taille (S/M/L), la température de départ (frigo / ambiant), le mode
de départ, le nombre d'œufs et — en eau froide — le type de plaque.

Application **100 % locale et hors ligne** : pas de compte, pas de publicité,
pas d'analytics, aucune permission `INTERNET`, aucune donnée collectée ni
transmise. La localisation n'est demandée que ponctuellement au clic sur
« Détecter » ; sans permission, l'altitude se saisit à la main.

## Fonctionnalités

- **Calcul** : point d'ébullition (atmosphère standard + Antoine) et temps de
  cuisson selon l'altitude, la cuisson (échelle française 3 / 6 / 9 min), la
  taille, le départ frigo/ambiant et le nombre d'œufs (1–6).
- **Eau bouillante ou eau froide** : décompte depuis le plongement dans l'eau
  bouillante, ou depuis l'allumage avec les œufs dans l'eau froide (ancre
  mesurée maison : 8:00 pour 1 œuf mollet, 8:30 pour 2 œufs à 172 m).
- **Plaque** (eau froide uniquement) : vitrocéramique (référence), induction,
  gaz — ajuste le temps de chauffe.
- **Minuteur fiable** : foreground service Android, notification chronomètre,
  vibration et son à la fin (sonnerie « poule » libre de droits, repli sur la
  sonnerie système, réglage local Poulet / Système).
- **Ajustements locaux** : saisie du temps constaté (mm:ss) pour mémoriser un
  facteur par combinaison, bouton « Revenir au modèle » et gestion des
  ajustements enregistrés.
- **Recettes** : 10 fiches locales (œuf à la coque, mollet, dur, eau froide,
  poché, brouillés, cocotte, parfait, onsen tamago, ajitsuke tamago) avec
  minuteur préréglé pour les cuissons à l'eau.
- **Sécurité alimentaire** : rappel sur les œufs peu cuits déconseillés aux
  personnes fragiles (femmes enceintes, jeunes enfants, personnes âgées ou
  immunodéprimées).

## Architecture

Un seul module Gradle `app`, Kotlin + Jetpack Compose (Material 3).

```
app/src/main/java/ch/cluf/boilmyegg/
├── MainActivity.kt              point d'entrée Compose
├── core/CookingCalculator.kt    calcul pur Kotlin/JVM (ébullition + temps)
├── core/CookingAdjustments.kt   facteurs d'ajustement (bornes, mm:ss, clé)
├── core/RecipeCatalog.kt        catalogue statique des recettes
├── data/CookingAdjustmentStore.kt  stockage local des ajustements
├── data/FinishSoundStore.kt     préférence locale de sonnerie
├── location/AltitudeProvider.kt LocationManager natif (sans Play Services)
├── timer/                       foreground service, état, notifications
└── ui/                          écran principal + écran Recettes
```

Le modèle de calcul, les valeurs de référence, les sources et les limites sont
documentés dans [`docs/calcul.md`](docs/calcul.md). Les fiches recettes et
leurs sources sont dans [`docs/recettes.md`](docs/recettes.md), les crédits
audio dans [`docs/credits.md`](docs/credits.md).

## Installation

- **Release GitHub** : télécharger l'APK depuis
  [la dernière release](https://github.com/cluf29/boil-my-egg/releases/latest)
  (APK release signé, même signature à vie pour les mises à jour).
- **Obtainium** : coller `https://github.com/cluf29/boil-my-egg` dans
  *Add App*.
  - Deep link : `obtainium://add/https://github.com/cluf29/boil-my-egg`
  - Version web :
    `https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/cluf29/boil-my-egg`

Boil My Egg est distribué sous licence **AGPL-3.0** (voir [Licence](#licence)).

## Build et tests

Prérequis : JDK 17 et Android SDK avec la plateforme **API 37.2**
(`platforms;android-37.2`) et `build-tools;36.0.0`.

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

L'APK debug est produit dans `app/build/outputs/apk/debug/app-debug.apk`.
Installation sur un appareil ou un émulateur connecté :

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Le wrapper Gradle (9.9.4) est fourni et épinglé par `distributionSha256Sum`.
Versions : AGP 9.5.3, Gradle 9.9.4, Kotlin 2.5.0 (Kotlin intégré à AGP 9 +
plugin Compose 2.5.0), Compose BOM 2026.12.00, `core-ktx` 1.20.0,
`activity-compose` 1.13.1, `coroutines` 1.11.0 ; `compileSdk = 37`
(`compileSdkMinor = 2`), `targetSdk = 36`, `minSdk = 26` (Android 8.0).
`local.properties` (`sdk.dir=...`) n'est pas versionné.

## Sécurité

Le projet est hors ligne et sans collecte de données. Pour signaler une
vulnérabilité, voir [`SECURITY.md`](SECURITY.md).

## Licence

Boil My Egg est distribué sous **GNU Affero General Public License v3.0**
(`AGPL-3.0-only`). Voir le texte complet dans [`LICENSE`](LICENSE).
