package io.github.angelabosilkovska.plantassistant.assistant

import io.github.angelabosilkovska.plantassistant.tools.ToolResult
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BridgeProtocolTest {

    @Test
    fun `calls and cancels are read`() {
        val call = BridgeProtocol.parse("""{"type":"call","id":"1","tool":"get_plants","args":{}}""")
        assertEquals(PageMessage.Call("1", "get_plants"), call)
        assertEquals(PageMessage.Cancel("1"), BridgeProtocol.parse("""{"type":"cancel","id":"1"}"""))
    }

    @Test
    fun `anything else is refused`() {
        val malformed = listOf(
            null,
            "",
            "not json",
            "[]",
            """{"id":"1","tool":"get_plants"}""",
            """{"type":"other","id":"1"}""",
            """{"type":"call","tool":"get_plants"}""",
            """{"type":"call","id":"","tool":"get_plants"}""",
            """{"type":"call","id":"1","tool":"get_plants","args":"text"}""",
            """{"type":"call","id":"1","tool":"${"x".repeat(20_000)}"}""",
        )
        malformed.forEach { assertNull(it?.take(60), BridgeProtocol.parse(it)) }
    }

    @Test
    fun `replies carry the id with the result or the error`() {
        assertEquals(
            """{"id":"1","ok":true,"result":"yes"}""",
            BridgeProtocol.reply("1", ToolResult.Success(JsonPrimitive("yes"))),
        )
        assertEquals(
            """{"id":"2","ok":false,"error":{"code":"c","message":"m"}}""",
            BridgeProtocol.reply("2", ToolResult.Failure("c", "m")),
        )
    }
}
