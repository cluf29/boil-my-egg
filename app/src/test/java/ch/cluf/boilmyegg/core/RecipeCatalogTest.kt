package ch.cluf.boilmyegg.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeCatalogTest {

    @Test
    fun catalogIsNotEmptyAndHasExpectedRecipes() {
        val recipes = RecipeCatalog.recipes
        assertTrue(recipes.size >= 10)
        assertEquals(recipes.size, recipes.map { it.id }.distinct().size)
        val titles = recipes.map { it.title }
        assertTrue(titles.any { it.contains("coque") })
        assertTrue(titles.any { it.contains("mollet") })
        assertTrue(titles.any { it.contains("dur") })
        assertTrue(titles.any { it.contains("poché") })
        assertTrue(titles.any { it.contains("brouillés") })
        assertTrue(titles.any { it.contains("cocotte") })
        assertTrue(titles.any { it.contains("parfait") })
        assertTrue(titles.any { it.contains("Onsen") })
        assertTrue(titles.any { it.contains("Ajitsuke") })
    }

    @Test
    fun everyRecipeHasNonEmptyFields() {
        for (recipe in RecipeCatalog.recipes) {
            assertTrue("id vide", recipe.id.isNotBlank())
            assertTrue("titre vide (${recipe.id})", recipe.title.isNotBlank())
            assertTrue("temps vide (${recipe.id})", recipe.timeText.isNotBlank())
            assertTrue("étapes vides (${recipe.id})", recipe.steps.isNotEmpty())
            assertTrue("étape vide (${recipe.id})", recipe.steps.all { it.isNotBlank() })
            assertTrue("étapes 2-4 attendues (${recipe.id})", recipe.steps.size in 2..4)
            recipe.equipment?.let { assertTrue("matériel vide (${recipe.id})", it.isNotBlank()) }
        }
    }

    @Test
    fun timerPresetsMatchExpectedRecipes() {
        val presets = RecipeCatalog.recipes.associate { it.id to it.timerPreset }
        assertEquals(
            RecipeTimerPreset.Model(Doneness.SOFT, WaterMode.BOILING_WATER),
            presets["soft-boiled"],
        )
        assertEquals(
            RecipeTimerPreset.Model(Doneness.MEDIUM, WaterMode.BOILING_WATER),
            presets["medium-boiled"],
        )
        assertEquals(
            RecipeTimerPreset.Model(Doneness.HARD, WaterMode.BOILING_WATER),
            presets["hard-boiled"],
        )
        assertEquals(
            RecipeTimerPreset.Model(Doneness.MEDIUM, WaterMode.COLD_WATER),
            presets["medium-boiled-cold-start"],
        )
        assertEquals(RecipeTimerPreset.Fixed(240, "Œuf poché"), presets["poached"])

        val withoutTimer = RecipeCatalog.recipes.filter { it.timerPreset == null }.map { it.id }
        assertEquals(
            listOf(
                "scrambled-french",
                "oeufs-cocotte",
                "oeuf-parfait",
                "onsen-tamago",
                "ajitsuke-tamago",
            ),
            withoutTimer,
        )
    }

    @Test
    fun safetyNoteIsFlaggedOnUndercookedRecipes() {
        val flagged = RecipeCatalog.recipes.filter { it.safetyNote }.map { it.id }.toSet()
        assertTrue(flagged.containsAll(setOf("soft-boiled", "poached", "oeuf-parfait", "onsen-tamago")))
        val hardBoiled = RecipeCatalog.recipes.firstOrNull { it.id == "hard-boiled" }
        assertNotNull(hardBoiled)
        assertTrue(hardBoiled?.safetyNote == false)
    }
}
