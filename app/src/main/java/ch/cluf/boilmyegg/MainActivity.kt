package ch.cluf.boilmyegg

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import ch.cluf.boilmyegg.ui.AboutScreen
import ch.cluf.boilmyegg.ui.EggTimerScreen
import ch.cluf.boilmyegg.ui.RecipesScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme(),
            ) {
                var showRecipes by rememberSaveable { mutableStateOf(false) }
                var showAbout by rememberSaveable { mutableStateOf(false) }
                var recipesAltitude by rememberSaveable { mutableStateOf(0.0) }
                when {
                    showRecipes -> RecipesScreen(
                        altitudeMeters = recipesAltitude,
                        onBack = { showRecipes = false },
                    )

                    showAbout -> AboutScreen(onBack = { showAbout = false })

                    else -> EggTimerScreen(
                        onOpenRecipes = { altitude ->
                            recipesAltitude = altitude
                            showRecipes = true
                        },
                        onOpenAbout = { showAbout = true },
                    )
                }
            }
        }
    }
}
