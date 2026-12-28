package ch.cluf.boilmyegg

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import ch.cluf.boilmyegg.core.AppShortcut
import ch.cluf.boilmyegg.core.Doneness
import ch.cluf.boilmyegg.data.AppLocale
import ch.cluf.boilmyegg.ui.AboutScreen
import ch.cluf.boilmyegg.ui.EggTimerScreen
import ch.cluf.boilmyegg.ui.RecipesScreen

class MainActivity : ComponentActivity() {
    private var shortcutDoneness by mutableStateOf<Doneness?>(null)
    private var shortcutEvent by mutableIntStateOf(0)

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocale.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            applyShortcutIntent(intent)
        }
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme(),
            ) {
                var showRecipes by rememberSaveable { mutableStateOf(false) }
                var showAbout by rememberSaveable { mutableStateOf(false) }
                var recipesAltitude by rememberSaveable { mutableStateOf(0.0) }
                LaunchedEffect(shortcutEvent) {
                    if (shortcutEvent > 0) {
                        showRecipes = false
                        showAbout = false
                    }
                }
                when {
                    showRecipes -> RecipesScreen(
                        altitudeMeters = recipesAltitude,
                        onBack = { showRecipes = false },
                    )

                    showAbout -> AboutScreen(onBack = { showAbout = false })

                    else -> EggTimerScreen(
                        shortcutDoneness = shortcutDoneness,
                        shortcutEvent = shortcutEvent,
                        onShortcutApplied = {
                            shortcutDoneness = null
                            shortcutEvent = 0
                        },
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

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        applyShortcutIntent(intent)
    }

    private fun applyShortcutIntent(intent: Intent?) {
        val doneness = AppShortcut.donenessFromExtra(
            intent?.getStringExtra(AppShortcut.EXTRA_DONENESS),
        ) ?: return
        shortcutDoneness = doneness
        shortcutEvent += 1
    }
}
