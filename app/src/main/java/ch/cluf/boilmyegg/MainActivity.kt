package ch.cluf.boilmyegg

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import ch.cluf.boilmyegg.core.AppNavigation
import ch.cluf.boilmyegg.core.AppShortcut
import ch.cluf.boilmyegg.core.AppTab
import ch.cluf.boilmyegg.core.Doneness
import ch.cluf.boilmyegg.data.AppLocale
import ch.cluf.boilmyegg.ui.EggTimerScreen
import ch.cluf.boilmyegg.ui.RecipesScreen
import ch.cluf.boilmyegg.ui.SettingsScreen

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
                var selectedTab by rememberSaveable { mutableStateOf(AppNavigation.DEFAULT_TAB) }
                var currentAltitude by rememberSaveable { mutableStateOf(0.0) }
                var resetEvent by rememberSaveable { mutableIntStateOf(0) }
                val tabStateHolder = rememberSaveableStateHolder()

                LaunchedEffect(shortcutEvent) {
                    if (shortcutEvent > 0) {
                        selectedTab = AppNavigation.tabAfterShortcut(selectedTab)
                    }
                }
                BackHandler(enabled = selectedTab != AppTab.TIMER) {
                    AppNavigation.tabAfterBack(selectedTab)?.let { selectedTab = it }
                }
                Scaffold(
                    bottomBar = {
                        AppBottomBar(
                            selectedTab = selectedTab,
                            onSelectTab = { selectedTab = it },
                        )
                    },
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        tabStateHolder.SaveableStateProvider(selectedTab.name) {
                            when (selectedTab) {
                                AppTab.TIMER -> EggTimerScreen(
                                    shortcutDoneness = shortcutDoneness,
                                    shortcutEvent = shortcutEvent,
                                    onShortcutApplied = {
                                        shortcutDoneness = null
                                        shortcutEvent = 0
                                    },
                                    resetEvent = resetEvent,
                                    onResetApplied = { resetEvent = 0 },
                                    onEffectiveAltitudeChanged = { currentAltitude = it },
                                )

                                AppTab.RECIPES -> RecipesScreen(
                                    altitudeMeters = currentAltitude,
                                    onTimerStarted = { selectedTab = AppTab.TIMER },
                                )

                                AppTab.SETTINGS -> SettingsScreen(
                                    altitudeMeters = currentAltitude,
                                    onResetSettings = { resetEvent += 1 },
                                )
                            }
                        }
                    }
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

@Composable
private fun AppBottomBar(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
) {
    NavigationBar {
        AppTab.entries.forEach { tab ->
            val labelRes = when (tab) {
                AppTab.TIMER -> R.string.tab_timer
                AppTab.RECIPES -> R.string.recipes_title
                AppTab.SETTINGS -> R.string.tab_settings
            }
            val iconRes = when (tab) {
                AppTab.TIMER -> R.drawable.ic_tab_timer
                AppTab.RECIPES -> R.drawable.ic_tab_recipes
                AppTab.SETTINGS -> R.drawable.ic_tab_settings
            }
            NavigationBarItem(
                selected = selectedTab == tab,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                    )
                },
                label = { Text(stringResource(labelRes)) },
            )
        }
    }
}
