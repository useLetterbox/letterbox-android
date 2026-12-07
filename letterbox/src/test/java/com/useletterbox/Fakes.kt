package com.useletterbox

import org.json.JSONObject

/** Answers the SDK's requests like the server would, and keeps what was sent. */
internal class FakeServer : Transport {
    data class Request(val url: String, val action: String, val body: String) {
        val json: JSONObject get() = JSONObject(body)
    }

    val requests = mutableListOf<Request>()
    private val handlers = mutableMapOf<String, (JSONObject) -> Pair<Int, String>>()
    var tokens = 0

    init {
        on("session") { body ->
            tokens += 1
            200 to JSONObject().put("ok", true).put("token", body.optString("token").ifEmpty { "token-$tokens" }).toString()
        }
    }

    fun on(action: String, handler: (JSONObject) -> Pair<Int, String>) {
        handlers[action] = handler
    }

    fun actions(): List<String> = requests.map { it.action }

    fun last(action: String): JSONObject = requests.last { it.action == action }.json

    override suspend fun post(url: String, contentType: String, body: ByteArray): Pair<Int, String> {
        val action = url.substringAfter("/api/sdk/v1/", missingDelimiterValue = "upload")
        val text = String(body)
        requests += Request(url, action, if (contentType == "application/json") text else "{}")
        val handler = handlers[action] ?: return 200 to "{}"
        return handler(if (contentType == "application/json") JSONObject(text) else JSONObject())
    }
}

internal class MemoryPrefs : Prefs {
    val values = mutableMapOf<String, String>()
    override fun get(key: String): String? = values[key]
    override fun set(key: String, value: String?) {
        if (value == null) values.remove(key) else values[key] = value
    }
}

internal fun configJson(): JSONObject = JSONObject("""
{
  "key": "k1", "company": "Acme", "logo": null, "color": "#0f766e", "textColor": "#ffffff",
  "title": "Chat", "tagline": "We're here", "greeting": "Hi!", "replyTimeText": "Typically replies in minutes",
  "locale": "en", "team": [{"seed": "a", "name": "Sam", "image": null}],
  "officeHours": {"enabled": false, "timezone": "UTC", "days": []},
  "online": true, "awayMessage": "", "rating": true, "attachments": true, "branded": true, "ai": false,
  "preChat": {"enabled": false, "message": "", "name": "off", "email": "off", "phone": "off", "questions": []},
  "strings": {"error": "Something went wrong.", "seen": "Seen"},
  "look": {"darkColor": "#fde047", "darkTextColor": "#17181a", "bubbles": "rounded", "appearance": "dark"}
}
""".trimIndent())
