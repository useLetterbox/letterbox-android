package com.useletterbox

import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ChatStoreTest {
    private val server = FakeServer()
    private val prefs = MemoryPrefs()

    private fun TestScope.store(options: Letterbox.Options = Letterbox.Options(baseUrl = "https://example.test")) = ChatStore(
        appKey = "app1",
        options = options,
        api = Api(options.baseUrl, server),
        prefs = prefs,
        appInfo = { JSONObject().put("platform", "android") },
        scope = backgroundScope,
        clock = { testScheduler.currentTime },
    )

    @Test
    fun opensOneSessionPerLaunchAndKeepsIt() = runTest {
        val store = store()
        store.identity = mapOf("id" to "u1", "name" to "Jo")
        store.call("unread")
        store.call("unread")
        assertEquals(listOf("session", "unread", "unread"), server.actions())
        val session = server.last("session")
        assertEquals("app1", session.getString("key"))
        assertEquals("u1", session.getJSONObject("identity").getString("id"))
        assertEquals("token-1", prefs["session.app1"])
        assertEquals("token-1", server.last("unread").getString("token"))
    }

    @Test
    fun picksUpTheSessionFromBeforeWithThisLaunchsDetails() = runTest {
        prefs["session.app1"] = "old-token"
        store().call("unread")
        assertEquals("old-token", server.last("session").getString("token"))
    }

    @Test
    fun opensANewSessionWhenTheOldOneEnded() = runTest {
        var first = true
        server.on("sync") {
            if (first) {
                first = false
                401 to """{"code":"session"}"""
            } else {
                200 to "{}"
            }
        }
        prefs["session.app1"] = "expired"
        server.on("session") { body ->
            server.tokens += 1
            // The server turns the old token down after it ended: a new one comes back.
            200 to JSONObject().put("ok", true).put("token", if (body.has("token")) body.getString("token") else "fresh").toString()
        }
        val store = store()
        store.call("sync")
        assertEquals(listOf("session", "sync", "session", "sync"), server.actions())
        assertFalse(server.requests[2].json.has("token"))
        assertEquals("fresh", prefs["session.app1"])
    }

    @Test
    fun startsAChatWithThePhotoAndDetails() = runTest {
        server.on("upload-url") { 200 to """{"url":"https://upload.test/1"}""" }
        server.on("upload") { 200 to """{"storageId":"s1"}""" }
        server.on("start") { 200 to """{"conversationId":"c1"}""" }
        val store = store()
        store.load()
        val id = store.send("  Hello  ", byteArrayOf(1, 2, 3), JSONObject().put("email", "jo@example.com"))
        assertEquals("c1", id)
        val start = server.last("start")
        assertEquals("Hello", start.getString("text"))
        assertEquals("s1", start.getJSONArray("uploads").getJSONObject(0).getString("storageId"))
        assertEquals("jo@example.com", start.getJSONObject("details").getString("email"))
        assertEquals("c1", store.state.value.openConversationId)
        assertTrue(store.state.value.pending.isEmpty())
        // Then into the same chat.
        store.send("More", null)
        assertEquals("c1", server.last("send").getString("conversationId"))
    }

    @Test
    fun keepsAMessageThatDidntSendToTryAgain() = runTest {
        server.on("start") { 500 to """{"error":"Too many messages"}""" }
        val store = store()
        assertNull(store.send("Hello", null))
        val pending = store.state.value.pending.single()
        assertTrue(pending.failed)
        assertEquals("Too many messages", store.state.value.sendError)

        server.on("start") { 200 to """{"conversationId":"c1"}""" }
        store.retry(pending)
        assertTrue(store.state.value.pending.isEmpty())
        assertNull(store.state.value.sendError)
    }

    @Test
    fun sendsNothingEmpty() = runTest {
        assertNull(store().send("   ", null))
        assertTrue(server.requests.isEmpty())
    }

    @Test
    fun tellsTheAppWhenUnreadRepliesChange() = runTest {
        prefs["session.app1"] = "t"
        server.on("unread") { 200 to """{"count":2}""" }
        val store = store()
        val seen = mutableListOf<Int>()
        store.onUnreadChange = { seen += it }
        assertEquals(2, store.refreshUnread())
        assertEquals(2, store.refreshUnread())
        assertEquals(listOf(2), seen)
    }

    @Test
    fun checksNoUnreadWithoutASession() = runTest {
        assertEquals(0, store().refreshUnread())
        assertTrue(server.requests.isEmpty())
    }

    @Test
    fun registersThePhoneForAlertsOnceThereIsASession() = runTest {
        val store = store()
        store.setPushToken("fcm", "push-1")
        runCurrent()
        assertFalse("device" in server.actions())
        store.call("unread")
        runCurrent()
        assertEquals("push-1", server.last("device").getString("pushToken"))
        store.registerPush()
        assertEquals(1, server.actions().count { it == "device" })
    }

    @Test
    fun theTeamSeesTypingAtMostEveryFewSeconds() = runTest {
        server.on("start") { 200 to """{"conversationId":"c1"}""" }
        val store = store()
        store.send("Hi", null)
        store.typing()
        store.typing()
        runCurrent()
        assertEquals(1, server.actions().count { it == "typing" })
    }

    @Test
    fun signingOutForgetsTheSessionButNotTheApp() = runTest {
        val store = store()
        store.setPushToken("fcm", "push-1")
        store.call("unread")
        runCurrent()
        store.logout()
        assertNull(prefs["session.app1"])
        assertNull(prefs["push.app1"])
        assertEquals("logout", server.actions().last())
        assertTrue(store.state.value.conversations.isEmpty())
    }

    @Test
    fun saysWhyTheChatIsntAvailable() = runTest {
        server.on("config") { 404 to """{"code":"unavailable","error":"Chat is off"}""" }
        val store = store()
        store.load()
        assertEquals("Chat is off", store.state.value.loadError)
        assertNull(store.state.value.config)
    }

    @Test
    fun wordsComeFromSettingsWithFallbacks() = runTest {
        server.on("config") { 200 to configJson().toString() }
        val store = store()
        assertEquals("Try again", store.s("tryAgain"))
        store.load()
        assertEquals("Seen", store.s("seen"))
        assertEquals("unknownKey", store.s("unknownKey"))
    }

    @Test
    fun opensAtTheHomeScreenOrTheChatAskedFor() = runTest {
        val store = store()
        store.push(Route.NewChat)
        store.chatOpened()
        assertEquals(emptyList<Route>(), store.state.value.path)
        store.requestConversation("c1")
        store.chatOpened()
        assertEquals(listOf<Route>(Route.Conversation("c1")), store.state.value.path)
    }

    @Test
    fun aNewChatBecomesThatChatOnceItStarts() = runTest {
        val store = store()
        store.push(Route.NewChat)
        store.started("c9")
        assertEquals(listOf<Route>(Route.Conversation("c9")), store.state.value.path)
    }

    @Test
    fun pickingAChatAlreadyOpenGoesBackToIt() = runTest {
        val store = store()
        store.pick("c1")
        store.push(Route.Chats)
        store.pick("c1")
        assertEquals(listOf<Route>(Route.Conversation("c1")), store.state.value.path)
        store.push(Route.Chats)
        store.pick("c2")
        assertEquals(listOf(Route.Conversation("c1"), Route.Chats, Route.Conversation("c2")), store.state.value.path)
    }
}
