package ch.cluf.boilmyegg.core

/** Action « Lancer le minuteur » proposée par une fiche recette. */
sealed interface RecipeTimerPreset {
    /** Minuteur calculé par le modèle pour M / ambiant / 1 œuf (altitude courante). */
    data class Model(val doneness: Doneness, val waterMode: WaterMode) : RecipeTimerPreset

    /** Minuteur simple à durée fixe (ex. œuf poché 4 min). */
    data class Fixed(val seconds: Int, val label: String) : RecipeTimerPreset
}

/** Fiche recette locale, sans image ni réseau. */
data class Recipe(
    val id: String,
    val title: String,
    val timeText: String,
    val steps: List<String>,
    val equipment: String? = null,
    val safetyNote: Boolean = false,
    val timerPreset: RecipeTimerPreset? = null,
)

/**
 * Catalogue statique des recettes (Kotlin pur, testable en JVM).
 * Contenu et sources détaillés dans docs/recettes.md.
 */
object RecipeCatalog {
    val recipes: List<Recipe> = listOf(
        Recipe(
            id = "soft-boiled",
            title = "Œuf à la coque + mouillettes",
            timeText = "3 min",
            steps = listOf(
                "Porter l'eau à ébullition dans une casserole.",
                "Plonger délicatement l'œuf (taille M, température ambiante).",
                "Compter 3 min depuis la reprise de l'ébullition.",
                "Servir aussitôt avec des mouillettes beurrées.",
            ),
            equipment = "Casserole, cuillère",
            safetyNote = true,
            timerPreset = RecipeTimerPreset.Model(Doneness.SOFT, WaterMode.BOILING_WATER),
        ),
        Recipe(
            id = "medium-boiled",
            title = "Œuf mollet",
            timeText = "6 min + bain de glace",
            steps = listOf(
                "Plonger l'œuf (M, ambiant) dans l'eau bouillante.",
                "Cuire 6 min depuis la reprise de l'ébullition.",
                "Transférer aussitôt dans un bain de glace pour stopper la cuisson.",
                "Écaler délicatement sous un filet d'eau.",
            ),
            equipment = "Casserole, saladier et glaçons",
            safetyNote = true,
            timerPreset = RecipeTimerPreset.Model(Doneness.MEDIUM, WaterMode.BOILING_WATER),
        ),
        Recipe(
            id = "hard-boiled",
            title = "Œuf dur",
            timeText = "9 min + bain de glace 15 min",
            steps = listOf(
                "Plonger l'œuf (M, ambiant) dans l'eau bouillante.",
                "Cuire 9 min depuis la reprise de l'ébullition.",
                "Refroidir 15 min dans un bain de glace pour faciliter l'écalage.",
            ),
            equipment = "Casserole, saladier et glaçons",
            timerPreset = RecipeTimerPreset.Model(Doneness.HARD, WaterMode.BOILING_WATER),
        ),
        Recipe(
            id = "medium-boiled-cold-start",
            title = "Œuf mollet – départ eau froide (méthode maison)",
            timeText = "8 min (1 œuf) · 8 min 30 (2 œufs)",
            steps = listOf(
                "Déposer l'œuf (M, ambiant) dans une petite casserole avec juste assez d'eau froide pour le couvrir.",
                "Mettre la plaque vitrocéramique à fond et allumer.",
                "Compter 8 min depuis l'allumage pour 1 œuf (8 min 30 pour 2 œufs).",
                "Écaler délicatement et servir aussitôt.",
            ),
            equipment = "Plaque vitrocéramique, petite casserole (conditions de la mesure à 172 m)",
            safetyNote = true,
            timerPreset = RecipeTimerPreset.Model(Doneness.MEDIUM, WaterMode.COLD_WATER),
        ),
        Recipe(
            id = "poached",
            title = "Œuf poché",
            timeText = "~4 min",
            steps = listOf(
                "Maintenir l'eau à 82–88 °C, à peine frémissante (vinaigre facultatif).",
                "Casser l'œuf dans un ramequin et le glisser doucement dans l'eau.",
                "Cuire environ 4 min.",
                "Égoutter sur une passoire fine.",
            ),
            equipment = "Thermomètre (82–88 °C), passoire fine",
            safetyNote = true,
            timerPreset = RecipeTimerPreset.Fixed(240, "Œuf poché"),
        ),
        Recipe(
            id = "scrambled-french",
            title = "Œufs brouillés à la française",
            timeText = "5–10 min",
            steps = listOf(
                "Faire fondre du beurre à feu doux.",
                "Verser les œufs battus et remuer sans arrêt.",
                "Retirer du feu encore crémeux (5 à 10 min selon la texture).",
            ),
            equipment = "Casserole à fond épais ou poêle, spatule",
        ),
        Recipe(
            id = "oeufs-cocotte",
            title = "Œufs cocotte",
            timeText = "8–12 min",
            steps = listOf(
                "Préchauffer le four à 180 °C et beurrer de petits ramequins.",
                "Casser un œuf par ramequin, saler et poivrer.",
                "Poser les ramequins couverts dans un bain-marie et enfourner 8 à 12 min.",
            ),
            equipment = "Four 180 °C, ramequins, bain-marie",
        ),
        Recipe(
            id = "oeuf-parfait",
            title = "Œuf parfait",
            timeText = "45 min à 1 h 30",
            steps = listOf(
                "Régler le bain d'eau à 63–65 °C (thermomètre ou thermoplongeur obligatoire).",
                "Plonger les œufs et cuire 45 min à 1 h 30 selon la texture voulue.",
                "Refroidir puis casser délicatement dans l'assiette.",
            ),
            equipment = "Thermoplongeur ou thermomètre obligatoire",
            safetyNote = true,
        ),
        Recipe(
            id = "onsen-tamago",
            title = "Onsen tamago",
            timeText = "~30 min",
            steps = listOf(
                "Maintenir l'eau entre 65 et 68 °C (thermomètre).",
                "Plonger les œufs et cuire environ 30 min.",
                "Refroidir sous l'eau froide puis casser délicatement.",
            ),
            equipment = "Thermomètre",
            safetyNote = true,
        ),
        Recipe(
            id = "ajitsuke-tamago",
            title = "Ajitsuke tamago (ramen)",
            timeText = "6–7 min + marinade 4–12 h au frigo",
            steps = listOf(
                "Cuire les œufs 6 à 7 min en eau bouillante, puis les refroidir et les écaler.",
                "Préparer une marinade (sauce soja, mirin, eau ou dashi) et y plonger les œufs.",
                "Laisser mariner 4 à 12 h au réfrigérateur, puis égoutter et couper en deux.",
            ),
            equipment = "Boîte hermétique, réfrigérateur",
            safetyNote = true,
        ),
    )
}
