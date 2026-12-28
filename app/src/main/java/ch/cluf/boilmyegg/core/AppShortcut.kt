package ch.cluf.boilmyegg.core

/**
 * Static app shortcuts (long-press on the launcher icon). Pure mapping between
 * the intent extra declared in res/xml/shortcuts.xml and a doneness preset.
 */
object AppShortcut {
    const val EXTRA_DONENESS = "ch.cluf.boilmyegg.extra.SHORTCUT_DONENESS"

    fun donenessFromExtra(raw: String?): Doneness? =
        Doneness.entries.firstOrNull { it.name == raw }
}
