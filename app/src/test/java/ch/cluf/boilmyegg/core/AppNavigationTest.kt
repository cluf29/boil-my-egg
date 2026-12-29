package ch.cluf.boilmyegg.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppNavigationTest {

    @Test
    fun defaultTabIsTimer() {
        assertEquals(AppTab.TIMER, AppNavigation.DEFAULT_TAB)
    }

    @Test
    fun backFromSecondaryTabsReturnsToTimer() {
        assertEquals(AppTab.TIMER, AppNavigation.tabAfterBack(AppTab.RECIPES))
        assertEquals(AppTab.TIMER, AppNavigation.tabAfterBack(AppTab.SETTINGS))
    }

    @Test
    fun backFromTimerLeavesTheApp() {
        assertNull(AppNavigation.tabAfterBack(AppTab.TIMER))
    }

    @Test
    fun shortcutAlwaysReturnsToTimer() {
        for (tab in AppTab.entries) {
            assertEquals(AppTab.TIMER, AppNavigation.tabAfterShortcut(tab))
        }
    }
}
