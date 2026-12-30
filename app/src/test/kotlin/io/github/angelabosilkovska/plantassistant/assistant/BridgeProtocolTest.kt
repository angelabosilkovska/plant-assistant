package io.github.angelabosilkovska.plantassistant.assistant

import io.github.angelabosilkovska.plantassistant.tools.ToolResult
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BridgeProtocolTest {

    @Test
    fun `a well-formed request is read`() {
        val request = BridgeProtocol.parse("""{"id":"1","tool":"get_late_plants","args":{}}""")
        assertEquals("1", request?.id)
        assertEquals("get_late_plants", request?.tool)
    }

    @Test
    fun `anything else is refused`() {
        val malformed = listOf(
            null,
            "",
            "not json",
            "[]",
            """{"tool":"get_late_plants"}""",
            """{"id":"","tool":"get_late_plants"}""",
            """{"id":"1","tool":"get_late_plants","args":"text"}""",
            """{"id":"1","tool":"${"x".repeat(20_000)}"}""",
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
