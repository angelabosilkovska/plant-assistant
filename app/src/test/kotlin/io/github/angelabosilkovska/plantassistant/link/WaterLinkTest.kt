package io.github.angelabosilkovska.plantassistant.link

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WaterLinkTest {

    @Test
    fun `a watering link gives its plant id`() {
        assertEquals(3L, plantIdFromLink("plantassistant://water/3"))
    }

    @Test
    fun `anything else is refused`() {
        val bad = listOf(
            null,
            "",
            "plantassistant://water/",
            "plantassistant://water/-3",
            "plantassistant://water/3/4",
            "plantassistant://water/3?confirmed=true",
            "plantassistant://water/99999999999999999999",
            "plantassistant://delete/3",
            "https://water/3",
        )
        bad.forEach { assertNull(it, plantIdFromLink(it)) }
    }
}
