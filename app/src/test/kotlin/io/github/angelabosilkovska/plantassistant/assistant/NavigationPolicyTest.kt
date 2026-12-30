package io.github.angelabosilkovska.plantassistant.assistant

import io.github.angelabosilkovska.plantassistant.assistant.NavigationPolicy.Decision
import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationPolicyTest {

    private val policy = NavigationPolicy("https://plants.example")

    private fun check(expected: Decision, vararg urls: String) =
        urls.forEach { assertEquals(it, expected, policy.decide(it)) }

    @Test
    fun `our page and the two sign-in sites stay in the app`() = check(
        Decision.IN_APP,
        "https://plants.example/?code=1#x",
        "https://plan.tensorpass.app/authorize?a=b",
        "https://openrouter.ai/auth",
    )

    @Test
    fun `other https sites open in the browser, lookalikes included`() = check(
        Decision.BROWSER,
        "https://tensorpass.app/wallet",
        "https://plants.example.evil.test/",
        "https://plants.example:8443/",
        "https://notopenrouter.ai/",
    )

    @Test
    fun `everything else is blocked`() = check(
        Decision.BLOCK,
        "http://plants.example/",
        "intent://scan/#Intent;scheme=zxing;end",
        "file:///data/data/x",
        "javascript:alert(1)",
        "https://plants.example@evil.test/",
        "not a url",
    )
}
