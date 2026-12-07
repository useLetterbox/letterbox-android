package com.useletterbox

import com.useletterbox.ui.Format
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormatTest {
    @Test
    fun findsLinksWithoutTheSentencesFullStop() {
        val text = "See https://example.com/help. Or www.example.org, or (mailto:jo@example.com)."
        val links = Format.links(text).map { it.second }
        assertEquals(listOf("https://example.com/help", "https://www.example.org", "mailto:jo@example.com"), links)
        val (range, _) = Format.links(text).first()
        assertEquals("https://example.com/help", text.substring(range))
    }

    @Test
    fun plainTextHasNoLinks() {
        assertTrue(Format.links("Thanks, see you at 3.30").isEmpty())
    }
}
