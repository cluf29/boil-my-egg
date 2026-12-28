package ch.cluf.boilmyegg.core

import androidx.annotation.StringRes
import ch.cluf.boilmyegg.R

/** Action « Lancer le minuteur » proposée par une fiche recette. */
sealed interface RecipeTimerPreset {
    /** Minuteur calculé par le modèle pour M / ambiant / 1 œuf (altitude courante). */
    data class Model(val doneness: Doneness, val waterMode: WaterMode) : RecipeTimerPreset

    /** Minuteur simple à durée fixe (ex. œuf poché 4 min). */
    data class Fixed(val seconds: Int, @StringRes val labelRes: Int) : RecipeTimerPreset
}

/** Fiche recette locale, sans image ni réseau. */
data class Recipe(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val timeTextRes: Int,
    @StringRes val stepsRes: List<Int>,
    @StringRes val equipmentRes: Int? = null,
    val safetyNote: Boolean = false,
    val timerPreset: RecipeTimerPreset? = null,
)

/**
 * Catalogue statique des recettes (identifiants et ressources de chaînes, testable en JVM).
 * Contenu et sources détaillés dans docs/recipes.md.
 */
object RecipeCatalog {
    val recipes: List<Recipe> = listOf(
        Recipe(
            id = "soft-boiled",
            titleRes = R.string.recipe_soft_boiled_title,
            timeTextRes = R.string.recipe_soft_boiled_time,
            stepsRes = listOf(
                R.string.recipe_soft_boiled_step_1,
                R.string.recipe_soft_boiled_step_2,
                R.string.recipe_soft_boiled_step_3,
                R.string.recipe_soft_boiled_step_4,
            ),
            equipmentRes = R.string.recipe_soft_boiled_equipment,
            safetyNote = true,
            timerPreset = RecipeTimerPreset.Model(Doneness.SOFT, WaterMode.BOILING_WATER),
        ),
        Recipe(
            id = "medium-boiled",
            titleRes = R.string.recipe_medium_boiled_title,
            timeTextRes = R.string.recipe_medium_boiled_time,
            stepsRes = listOf(
                R.string.recipe_medium_boiled_step_1,
                R.string.recipe_medium_boiled_step_2,
                R.string.recipe_medium_boiled_step_3,
                R.string.recipe_medium_boiled_step_4,
            ),
            equipmentRes = R.string.recipe_equipment_pot_bowl_ice,
            safetyNote = true,
            timerPreset = RecipeTimerPreset.Model(Doneness.MEDIUM, WaterMode.BOILING_WATER),
        ),
        Recipe(
            id = "hard-boiled",
            titleRes = R.string.recipe_hard_boiled_title,
            timeTextRes = R.string.recipe_hard_boiled_time,
            stepsRes = listOf(
                R.string.recipe_hard_boiled_step_1,
                R.string.recipe_hard_boiled_step_2,
                R.string.recipe_hard_boiled_step_3,
            ),
            equipmentRes = R.string.recipe_equipment_pot_bowl_ice,
            timerPreset = RecipeTimerPreset.Model(Doneness.HARD, WaterMode.BOILING_WATER),
        ),
        Recipe(
            id = "medium-boiled-cold-start",
            titleRes = R.string.recipe_medium_boiled_cold_start_title,
            timeTextRes = R.string.recipe_medium_boiled_cold_start_time,
            stepsRes = listOf(
                R.string.recipe_medium_boiled_cold_start_step_1,
                R.string.recipe_medium_boiled_cold_start_step_2,
                R.string.recipe_medium_boiled_cold_start_step_3,
                R.string.recipe_medium_boiled_cold_start_step_4,
            ),
            equipmentRes = R.string.recipe_medium_boiled_cold_start_equipment,
            safetyNote = true,
            timerPreset = RecipeTimerPreset.Model(Doneness.MEDIUM, WaterMode.COLD_WATER),
        ),
        Recipe(
            id = "poached",
            titleRes = R.string.recipe_poached_title,
            timeTextRes = R.string.recipe_poached_time,
            stepsRes = listOf(
                R.string.recipe_poached_step_1,
                R.string.recipe_poached_step_2,
                R.string.recipe_poached_step_3,
                R.string.recipe_poached_step_4,
            ),
            equipmentRes = R.string.recipe_poached_equipment,
            safetyNote = true,
            timerPreset = RecipeTimerPreset.Fixed(240, R.string.recipe_poached_title),
        ),
        Recipe(
            id = "scrambled-french",
            titleRes = R.string.recipe_scrambled_french_title,
            timeTextRes = R.string.recipe_scrambled_french_time,
            stepsRes = listOf(
                R.string.recipe_scrambled_french_step_1,
                R.string.recipe_scrambled_french_step_2,
                R.string.recipe_scrambled_french_step_3,
            ),
            equipmentRes = R.string.recipe_scrambled_french_equipment,
        ),
        Recipe(
            id = "oeufs-cocotte",
            titleRes = R.string.recipe_oeufs_cocotte_title,
            timeTextRes = R.string.recipe_oeufs_cocotte_time,
            stepsRes = listOf(
                R.string.recipe_oeufs_cocotte_step_1,
                R.string.recipe_oeufs_cocotte_step_2,
                R.string.recipe_oeufs_cocotte_step_3,
            ),
            equipmentRes = R.string.recipe_oeufs_cocotte_equipment,
        ),
        Recipe(
            id = "oeuf-parfait",
            titleRes = R.string.recipe_oeuf_parfait_title,
            timeTextRes = R.string.recipe_oeuf_parfait_time,
            stepsRes = listOf(
                R.string.recipe_oeuf_parfait_step_1,
                R.string.recipe_oeuf_parfait_step_2,
                R.string.recipe_oeuf_parfait_step_3,
            ),
            equipmentRes = R.string.recipe_oeuf_parfait_equipment,
            safetyNote = true,
        ),
        Recipe(
            id = "onsen-tamago",
            titleRes = R.string.recipe_onsen_tamago_title,
            timeTextRes = R.string.recipe_onsen_tamago_time,
            stepsRes = listOf(
                R.string.recipe_onsen_tamago_step_1,
                R.string.recipe_onsen_tamago_step_2,
                R.string.recipe_onsen_tamago_step_3,
            ),
            equipmentRes = R.string.recipe_onsen_tamago_equipment,
            safetyNote = true,
        ),
        Recipe(
            id = "ajitsuke-tamago",
            titleRes = R.string.recipe_ajitsuke_tamago_title,
            timeTextRes = R.string.recipe_ajitsuke_tamago_time,
            stepsRes = listOf(
                R.string.recipe_ajitsuke_tamago_step_1,
                R.string.recipe_ajitsuke_tamago_step_2,
                R.string.recipe_ajitsuke_tamago_step_3,
            ),
            equipmentRes = R.string.recipe_ajitsuke_tamago_equipment,
            safetyNote = true,
        ),
    )
}
