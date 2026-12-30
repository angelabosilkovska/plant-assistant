package io.github.angelabosilkovska.plantassistant.link

private val WATER_LINK = Regex("plantassistant://water/([0-9]{1,18})")

/** The plant id in a link such as `plantassistant://water/3`, or null for anything else. Any app can send a link. */
fun plantIdFromLink(link: String?): Long? = link?.let(WATER_LINK::matchEntire)?.groupValues?.get(1)?.toLong()
