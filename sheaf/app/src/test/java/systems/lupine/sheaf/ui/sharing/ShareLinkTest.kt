package systems.lupine.sheaf.ui.sharing

import kotlin.test.Test
import kotlin.test.assertEquals

class ShareLinkTest {

    @Test
    fun `prepends the base url and share path`() {
        assertEquals("https://sheaf.example/s/abc", buildShareLink("https://sheaf.example", "abc"))
    }

    @Test
    fun `trims a trailing slash`() {
        assertEquals("https://sheaf.example/s/abc", buildShareLink("https://sheaf.example/", "abc"))
        assertEquals("https://x.example/app/s/abc", buildShareLink("https://x.example/app/", "abc"))
    }

    @Test
    fun `falls back to the bare token without a base url`() {
        assertEquals("abc", buildShareLink(null, "abc"))
        assertEquals("abc", buildShareLink("", "abc"))
    }
}
