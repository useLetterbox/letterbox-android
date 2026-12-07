package com.useletterbox

import com.useletterbox.ui.Field
import com.useletterbox.ui.PreChatValues
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PreChatTest {
    private val preChat = PreChat(
        enabled = true,
        message = "Before we start",
        name = "optional",
        email = "required",
        phone = "off",
        questions = listOf(
            PreChatQuestion("seats", "Seats", "number", emptyList(), required = false),
            PreChatQuestion("terms", "I agree", "checkbox", emptyList(), required = true),
            PreChatQuestion("plan", "Plan", "select", listOf("Basic", "Pro"), required = false),
        ),
    )
    private val visitor = VisitorInfo(name = null, displayName = "Visitor", email = null, phone = null, answered = emptyList(), aiConsent = null)
    private val words = mapOf("fieldEmail" to "Email")
    private fun s(key: String) = words[key] ?: key

    @Test
    fun asksOnlyWhatIsntKnown() {
        val known = visitor.copy(email = "jo@example.com", answered = listOf("plan"))
        assertEquals(listOf("name", "q:seats", "q:terms"), Field.all(preChat, known).map { it.key })
        assertTrue(Field.all(preChat.copy(enabled = false), visitor).isEmpty())
    }

    @Test
    fun saysWhatsMissing() {
        val missing = PreChatValues(name = "Jo").details(preChat, visitor, ::s)
        assertEquals(PreChatValues.Result.Missing("Email *"), missing)
        val unchecked = PreChatValues(email = "jo@example.com").details(preChat, visitor, ::s)
        assertEquals(PreChatValues.Result.Missing("I agree *"), unchecked)
    }

    @Test
    fun sendsTheAnswers() {
        val values = PreChatValues(
            email = " jo@example.com ",
            answers = mapOf("seats" to "2,5", "plan" to "Pro"),
            checks = mapOf("terms" to true),
        )
        val result = values.details(preChat, visitor, ::s) as PreChatValues.Result.Ready
        val details = result.details
        assertEquals("jo@example.com", details.getString("email"))
        assertFalse(details.has("name"))
        val answers = details.getJSONObject("answers")
        assertEquals(2.5, answers.getDouble("seats"), 0.0)
        assertEquals("Pro", answers.getString("plan"))
        assertTrue(answers.getBoolean("terms"))
    }
}
