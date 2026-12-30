package io.github.angelabosilkovska.plantassistant.assistant

import io.github.angelabosilkovska.plantassistant.tools.ToolResult
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

/** One call from the page. The reply carries the same [id], so the page can match them. */
@Serializable
data class BridgeRequest(val id: String, val tool: String, val args: JsonObject = JsonObject(emptyMap()))

/** The JSON the page and the app exchange. The page's half is `web/src/nativeBridge.ts`. */
object BridgeProtocol {

    private const val MAX_MESSAGE_CHARS = 16_000
    private const val MAX_ID_CHARS = 64

    /** Reads a message from the page, or returns null when it is not a well-formed request. */
    fun parse(message: String?): BridgeRequest? {
        if (message == null || message.length > MAX_MESSAGE_CHARS) return null
        // SerializationException, which malformed JSON throws, is an IllegalArgumentException.
        val request = try {
            Json.decodeFromString<BridgeRequest>(message)
        } catch (_: IllegalArgumentException) {
            return null
        }
        return request.takeIf { it.id.length in 1..MAX_ID_CHARS }
    }

    fun reply(id: String, result: ToolResult): String = buildJsonObject {
        put("id", id)
        when (result) {
            is ToolResult.Success -> {
                put("ok", true)
                put("result", result.value)
            }
            is ToolResult.Failure -> {
                put("ok", false)
                putJsonObject("error") {
                    put("code", result.code)
                    put("message", result.message)
                }
            }
        }
    }.toString()
}
