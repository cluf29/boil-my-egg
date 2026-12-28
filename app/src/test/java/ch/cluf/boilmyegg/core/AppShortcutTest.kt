package ch.cluf.boilmyegg.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppShortcutTest {

    @Test
    fun everyDonenessIsReachableByItsShortcutExtra() {
        for (doneness in Doneness.entries) {
            assertEquals(doneness, AppShortcut.donenessFromExtra(doneness.name))
        }
    }

    @Test
    fun unknownOrMissingShortcutExtraIsIgnored() {
        assertNull(AppShortcut.donenessFromExtra(null))
        assertNull(AppShortcut.donenessFromExtra(""))
        assertNull(AppShortcut.donenessFromExtra("soft"))
        assertNull(AppShortcut.donenessFromExtra("POACHED"))
    }
}
