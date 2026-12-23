@file:OptIn(InternalResourceApi::class)

package com.sangam.sangamportfolio.assets

import kotlin.OptIn
import kotlin.String
import kotlin.collections.MutableMap
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.ResourceItem

private const val MD: String = "composeResources/com.sangam.sangamportfolio.assets/"

internal val Res.drawable.achievement: DrawableResource by lazy {
      DrawableResource("drawable:achievement", setOf(
        ResourceItem(setOf(), "${MD}drawable/achievement.png", -1, -1),
      ))
    }

internal val Res.drawable.android: DrawableResource by lazy {
      DrawableResource("drawable:android", setOf(
        ResourceItem(setOf(), "${MD}drawable/android.png", -1, -1),
      ))
    }

internal val Res.drawable.ar: DrawableResource by lazy {
      DrawableResource("drawable:ar", setOf(
        ResourceItem(setOf(), "${MD}drawable/ar.png", -1, -1),
      ))
    }

internal val Res.drawable.baseline_close_24: DrawableResource by lazy {
      DrawableResource("drawable:baseline_close_24", setOf(
        ResourceItem(setOf(), "${MD}drawable/baseline_close_24.xml", -1, -1),
      ))
    }

internal val Res.drawable.baseline_download_24: DrawableResource by lazy {
      DrawableResource("drawable:baseline_download_24", setOf(
        ResourceItem(setOf(), "${MD}drawable/baseline_download_24.xml", -1, -1),
      ))
    }

internal val Res.drawable.baseline_email_24: DrawableResource by lazy {
      DrawableResource("drawable:baseline_email_24", setOf(
        ResourceItem(setOf(), "${MD}drawable/baseline_email_24.xml", -1, -1),
      ))
    }

internal val Res.drawable.baseline_phone_24: DrawableResource by lazy {
      DrawableResource("drawable:baseline_phone_24", setOf(
        ResourceItem(setOf(), "${MD}drawable/baseline_phone_24.xml", -1, -1),
      ))
    }

internal val Res.drawable.bmi: DrawableResource by lazy {
      DrawableResource("drawable:bmi", setOf(
        ResourceItem(setOf(), "${MD}drawable/bmi.png", -1, -1),
      ))
    }

internal val Res.drawable.coffee: DrawableResource by lazy {
      DrawableResource("drawable:coffee", setOf(
        ResourceItem(setOf(), "${MD}drawable/coffee.png", -1, -1),
      ))
    }

internal val Res.drawable.cv: DrawableResource by lazy {
      DrawableResource("drawable:cv", setOf(
        ResourceItem(setOf(), "${MD}drawable/cv.png", -1, -1),
      ))
    }

internal val Res.drawable.education: DrawableResource by lazy {
      DrawableResource("drawable:education", setOf(
        ResourceItem(setOf(), "${MD}drawable/education.png", -1, -1),
      ))
    }

internal val Res.drawable.flutter: DrawableResource by lazy {
      DrawableResource("drawable:flutter", setOf(
        ResourceItem(setOf(), "${MD}drawable/flutter.jpg", -1, -1),
      ))
    }

internal val Res.drawable.github: DrawableResource by lazy {
      DrawableResource("drawable:github", setOf(
        ResourceItem(setOf(), "${MD}drawable/github.png", -1, -1),
      ))
    }

internal val Res.drawable.ic_baseline_arrow_forward_ios_24: DrawableResource by lazy {
      DrawableResource("drawable:ic_baseline_arrow_forward_ios_24", setOf(
        ResourceItem(setOf(), "${MD}drawable/ic_baseline_arrow_forward_ios_24.xml", -1, -1),
      ))
    }

internal val Res.drawable.igllogo: DrawableResource by lazy {
      DrawableResource("drawable:igllogo", setOf(
        ResourceItem(setOf(), "${MD}drawable/igllogo.png", -1, -1),
      ))
    }

internal val Res.drawable.insta: DrawableResource by lazy {
      DrawableResource("drawable:insta", setOf(
        ResourceItem(setOf(), "${MD}drawable/insta.png", -1, -1),
      ))
    }

internal val Res.drawable.linkedin: DrawableResource by lazy {
      DrawableResource("drawable:linkedin", setOf(
        ResourceItem(setOf(), "${MD}drawable/linkedin.png", -1, -1),
      ))
    }

internal val Res.drawable.medium: DrawableResource by lazy {
      DrawableResource("drawable:medium", setOf(
        ResourceItem(setOf(), "${MD}drawable/medium.png", -1, -1),
      ))
    }

internal val Res.drawable.mern: DrawableResource by lazy {
      DrawableResource("drawable:mern", setOf(
        ResourceItem(setOf(), "${MD}drawable/mern.png", -1, -1),
      ))
    }

internal val Res.drawable.mernproject: DrawableResource by lazy {
      DrawableResource("drawable:mernproject", setOf(
        ResourceItem(setOf(), "${MD}drawable/mernproject.png", -1, -1),
      ))
    }

internal val Res.drawable.muscleplayicon: DrawableResource by lazy {
      DrawableResource("drawable:muscleplayicon", setOf(
        ResourceItem(setOf(), "${MD}drawable/muscleplayicon.png", -1, -1),
      ))
    }

internal val Res.drawable.professional: DrawableResource by lazy {
      DrawableResource("drawable:professional", setOf(
        ResourceItem(setOf(), "${MD}drawable/professional.png", -1, -1),
      ))
    }

internal val Res.drawable.quonote: DrawableResource by lazy {
      DrawableResource("drawable:quonote", setOf(
        ResourceItem(setOf(), "${MD}drawable/quonote.jpg", -1, -1),
      ))
    }

internal val Res.drawable.resume: DrawableResource by lazy {
      DrawableResource("drawable:resume", setOf(
        ResourceItem(setOf(), "${MD}drawable/resume.png", -1, -1),
      ))
    }

internal val Res.drawable.sketch: DrawableResource by lazy {
      DrawableResource("drawable:sketch", setOf(
        ResourceItem(setOf(), "${MD}drawable/sketch.png", -1, -1),
      ))
    }

internal val Res.drawable.youtube: DrawableResource by lazy {
      DrawableResource("drawable:youtube", setOf(
        ResourceItem(setOf(), "${MD}drawable/youtube.png", -1, -1),
      ))
    }

@InternalResourceApi
internal fun _collectCommonMainDrawable0Resources(map: MutableMap<String, DrawableResource>) {
  map.put("achievement", Res.drawable.achievement)
  map.put("android", Res.drawable.android)
  map.put("ar", Res.drawable.ar)
  map.put("baseline_close_24", Res.drawable.baseline_close_24)
  map.put("baseline_download_24", Res.drawable.baseline_download_24)
  map.put("baseline_email_24", Res.drawable.baseline_email_24)
  map.put("baseline_phone_24", Res.drawable.baseline_phone_24)
  map.put("bmi", Res.drawable.bmi)
  map.put("coffee", Res.drawable.coffee)
  map.put("cv", Res.drawable.cv)
  map.put("education", Res.drawable.education)
  map.put("flutter", Res.drawable.flutter)
  map.put("github", Res.drawable.github)
  map.put("ic_baseline_arrow_forward_ios_24", Res.drawable.ic_baseline_arrow_forward_ios_24)
  map.put("igllogo", Res.drawable.igllogo)
  map.put("insta", Res.drawable.insta)
  map.put("linkedin", Res.drawable.linkedin)
  map.put("medium", Res.drawable.medium)
  map.put("mern", Res.drawable.mern)
  map.put("mernproject", Res.drawable.mernproject)
  map.put("muscleplayicon", Res.drawable.muscleplayicon)
  map.put("professional", Res.drawable.professional)
  map.put("quonote", Res.drawable.quonote)
  map.put("resume", Res.drawable.resume)
  map.put("sketch", Res.drawable.sketch)
  map.put("youtube", Res.drawable.youtube)
}
