package ch.cluf.boilmyegg.core

/** Top-level destinations of the app, in bottom navigation bar order. */
enum class AppTab {
    TIMER,
    RECIPES,
    SETTINGS,
}

/**
 * Pure navigation rules shared by MainActivity and unit tests.
 */
object AppNavigation {
    val DEFAULT_TAB = AppTab.TIMER

    /**
     * Destination after a system back press, or null when the back press should
     * leave the app (already on the Timer tab).
     */
    fun tabAfterBack(current: AppTab): AppTab? =
        if (current == AppTab.TIMER) null else AppTab.TIMER

    /**
     * App shortcuts (#6) always land on the Timer tab so the doneness preset is
     * visible and applied there.
     */
    fun tabAfterShortcut(current: AppTab): AppTab = AppTab.TIMER
}
