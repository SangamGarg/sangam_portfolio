@file:OptIn(InternalResourceApi::class)

package com.sangam.sangamportfolio.assets

import kotlin.OptIn
import kotlin.String
import kotlin.collections.MutableMap
import org.jetbrains.compose.resources.FontResource
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.ResourceItem

private const val MD: String = "composeResources/com.sangam.sangamportfolio.assets/"

internal val Res.font.acme: FontResource by lazy {
      FontResource("font:acme", setOf(
        ResourceItem(setOf(), "${MD}font/acme.ttf", -1, -1),
      ))
    }

internal val Res.font.arefruqaa: FontResource by lazy {
      FontResource("font:arefruqaa", setOf(
        ResourceItem(setOf(), "${MD}font/arefruqaa.ttf", -1, -1),
      ))
    }

internal val Res.font.cabin: FontResource by lazy {
      FontResource("font:cabin", setOf(
        ResourceItem(setOf(), "${MD}font/cabin.ttf", -1, -1),
      ))
    }

internal val Res.font.poppins: FontResource by lazy {
      FontResource("font:poppins", setOf(
        ResourceItem(setOf(), "${MD}font/poppins.ttf", -1, -1),
      ))
    }

@InternalResourceApi
internal fun _collectCommonMainFont0Resources(map: MutableMap<String, FontResource>) {
  map.put("acme", Res.font.acme)
  map.put("arefruqaa", Res.font.arefruqaa)
  map.put("cabin", Res.font.cabin)
  map.put("poppins", Res.font.poppins)
}
