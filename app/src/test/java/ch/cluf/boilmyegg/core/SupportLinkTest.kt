package ch.cluf.boilmyegg.core

import java.net.URI
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SupportLinkTest {
    @Test
    fun urlIsTheSingleRevolutDonationLink() {
        assertEquals("https://revolut.me/lucasp1e", SupportLink.URL)
    }

    @Test
    fun urlHasNoQueryOrTrackingParameters() {
        val uri = URI(SupportLink.URL)
        assertEquals("https", uri.scheme)
        assertEquals("revolut.me", uri.host)
        assertNull(uri.query)
        assertNull(uri.fragment)
        assertFalse(SupportLink.URL.contains("?"))
        assertFalse(SupportLink.URL.lowercase().contains("utm_"))
    }

    @Test
    fun urlIsHttpsWithoutTrailingSlash() {
        assertTrue(SupportLink.URL.startsWith("https://"))
        assertFalse(SupportLink.URL.endsWith("/"))
    }
}
