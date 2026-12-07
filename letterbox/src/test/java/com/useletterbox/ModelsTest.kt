package com.useletterbox

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ModelsTest {
    @Test
    fun readsTheChatsLookAndWords() {
        val config = ChatConfig.from(configJson())
        assertEquals("Acme", config.company)
        assertEquals("#fde047", config.look?.darkColor)
        assertEquals("rounded", config.look?.bubbles)
        assertEquals("Seen", config.strings["seen"])
        assertEquals("Sam", config.team.single().name)
        assertTrue(config.teamIn())
    }

    @Test
    fun anAiMessageIsAnAnswerUnlessTheServerSaysOtherwise() {
        val answer = ChatMessage.from(JSONObject("""{"_id":"m1","from":"team","text":"Hi","bot":true,"createdAt":1}"""))
        assertTrue(answer.answer)
        val handoff = ChatMessage.from(JSONObject("""{"_id":"m2","from":"team","text":"A person will reply","bot":true,"answer":false,"createdAt":2}"""))
        assertFalse(handoff.answer)
        assertTrue(handoff.fromTeam)
    }

    @Test
    fun readsAThreadWithItsRatingAndTyping() {
        val thread = ThreadPayload.from(JSONObject("""
            {"conversation":{"_id":"c1","status":"closed","rating":{"score":4},"botActive":false},
             "messages":[{"_id":"m1","from":"visitor","text":"Hi","createdAt":5,"files":[{"_id":"f","name":"a.png","type":"image/png","size":10,"url":"https://x.test/a.png"}]}],
             "teamReadAt":6,"agentTyping":{"name":"Sam","image":null}}
        """.trimIndent()))!!
        assertTrue(thread.conversation.closed)
        assertEquals(4, thread.conversation.rating)
        assertTrue(thread.messages.single().files.single().isImage)
        assertEquals("Sam", thread.agentTyping?.name)
    }

    @Test
    fun aThreadWithNoConversationIsNothing() {
        assertNull(ThreadPayload.from(JSONObject("{}")))
    }

    @Test
    fun officeHoursWrapPastMidnight() {
        val days = List(7) { DayHours(open = true, start = "22:00", end = "02:00") }
        val hours = OfficeHours(enabled = true, timezone = "UTC", days = days)
        fun at(hour: Int): Long = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2026, Calendar.DECEMBER, 7, hour, 30, 0)
        }.timeInMillis
        assertTrue(hours.isOpen(at(23)))
        assertTrue(hours.isOpen(at(1)))
        assertFalse(hours.isOpen(at(12)))
    }

    @Test
    fun closedDaysAreClosed() {
        val days = List(7) { DayHours(open = false, start = "09:00", end = "17:00") }
        assertFalse(OfficeHours(enabled = true, timezone = "UTC", days = days).isOpen())
        assertTrue(OfficeHours(enabled = false, timezone = "UTC", days = days).isOpen())
    }

    @Test
    fun aReviewCardOpensOnlyTheStoresPages() {
        val play = ReviewRequest.from(JSONObject("""{"platform":"android","url":"https://play.google.com/store/apps/details?id=com.acme.app"}"""))
        assertEquals("android", play?.platform)
        assertEquals(null, ReviewRequest.from(JSONObject("""{"platform":"android","url":"https://evil.example/store"}""")))
        assertEquals(null, ReviewRequest.from(JSONObject("""{"platform":"android","url":"http://play.google.com/store/apps/details?id=x"}""")))
    }
}
