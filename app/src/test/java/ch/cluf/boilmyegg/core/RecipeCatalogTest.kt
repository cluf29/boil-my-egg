package ch.cluf.boilmyegg.core

import ch.cluf.boilmyegg.R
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
        val ids = recipes.map { it.id }
        assertTrue(
            ids.containsAll(
                listOf(
                    "soft-boiled",
                    "medium-boiled",
                    "hard-boiled",
                    "medium-boiled-cold-start",
                    "poached",
                    "scrambled-french",
                    "oeufs-cocotte",
                    "oeuf-parfait",
                    "onsen-tamago",
                    "ajitsuke-tamago",
                ),
            ),
        )
        assertTrue(recipes.all { it.titleRes != 0 })
        assertEquals(recipes.size, recipes.map { it.titleRes }.distinct().size)
    }

    @Test
    fun everyRecipeHasNonEmptyFields() {
        for (recipe in RecipeCatalog.recipes) {
            assertTrue("empty id", recipe.id.isNotBlank())
            assertTrue("missing title resource (${recipe.id})", recipe.titleRes != 0)
            assertTrue("missing time resource (${recipe.id})", recipe.timeTextRes != 0)
            assertTrue("no steps (${recipe.id})", recipe.stepsRes.isNotEmpty())
            assertTrue("missing step resource (${recipe.id})", recipe.stepsRes.all { it != 0 })
            assertTrue("expected 2-4 steps (${recipe.id})", recipe.stepsRes.size in 2..4)
            recipe.equipmentRes?.let {
                assertTrue("missing equipment resource (${recipe.id})", it != 0)
            }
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
        assertEquals(
            RecipeTimerPreset.Fixed(240, R.string.recipe_poached_title),
            presets["poached"],
        )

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
