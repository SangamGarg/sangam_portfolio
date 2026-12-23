package com.sangam.sangamportfolio

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.test.*
import java.io.File
import kotlin.test.*
import org.jetbrains.skia.Image

@OptIn(ExperimentalTestApi::class)
class NavigationTest {
    // To inspect a local rendering, set PORTFOLIO_SCREENSHOTS to a private output directory.
    private fun SkikoComposeUiTest.snapshot(name: String) {
        val folder = System.getenv("PORTFOLIO_SCREENSHOTS") ?: return
        val bitmap = captureToImage().asSkiaBitmap()
        Image.makeFromBitmap(bitmap).use { img ->
            val dst = File(folder, "$name.png")
            dst.parentFile.mkdirs()
            dst.writeBytes(checkNotNull(img.encodeToData()).bytes)
        }
    }

    @Test
    fun phoneNavigationAndContact() = runSkikoComposeUiTest(size = Size(390f, 844f)) {
        val links = mutableListOf<String>()
        val host = PortfolioActions(open = { links.add(it); null })
        mainClock.autoAdvance = false
        setContent { PortfolioApp(host) }
        mainClock.advanceTimeBy(1650)
        snapshot("welcome")
        onNodeWithText("Explore").performClick()
        mainClock.advanceTimeBy(400)
        mainClock.autoAdvance = true
        onNodeWithText("Sangam Garg").assertIsDisplayed()
        onNodeWithText("Call").performClick()
        assertEquals("tel:$CONTACT_NUMBER", links.single())
        onNodeWithText("More about me").performClick()
        onNodeWithText("Close").performClick()
        snapshot("phone")
        onNodeWithText("Email").performClick()
        onNodeWithText("Open my mail app").performClick()
        assertEquals("mailto:$CONTACT_EMAIL", links.last())
        onAllNodesWithText("Send mail").filterToOne(hasClickAction()).performClick()
        onNodeWithText("Enter your name.").assertExists()
        snapshot("contact")
        onNodeWithContentDescription("Back").performClick()
        onNodeWithText("Android").performScrollTo().performClick()
        onNodeWithText("MusclePlay (fitness application)").performClick()
        snapshot("project")
        onNodeWithText("View on GitHub").performClick()
        assertEquals("https://github.com/SangamGarg/MusclePlayApp", links.last())
        onNodeWithText("AR App").performClick()
        onNodeWithText("View on GitHub").assertDoesNotExist()
        onNodeWithText("Close").performClick()
        onNodeWithText("Indian Study Group (freelance)").performClick()
        onNodeWithText("Google Play").performClick()
        assertTrue(links.last().startsWith("https://play.google.com/"))
    }

    @Test
    fun wideHomeKeepsLinksAndOpensTraining() = runSkikoComposeUiTest(size = Size(960f, 720f)) {
        var selected: Screen? = null
        var link: String? = null
        setContent { PortfolioTheme { HomeScreen({ selected = it }, { link = it }) } }
        onNodeWithText("Sangam Garg").assertIsDisplayed()
        onNodeWithText("My portfolio website").performClick()
        assertEquals(WEBSITE, link)
        onNodeWithText("Training & certificates").performClick()
        assertEquals(Screen.TRAINING, selected)
        snapshot("tablet")
        onNodeWithContentDescription("Medium").performScrollTo().performClick()
        assertEquals("https://medium.com/@sangamgarg17", link)
        onNodeWithText("Buy me a coffee").performScrollTo().performClick()
        assertEquals(COFFEE, link)
    }

    @Test
    fun galleryUsesTheRightDownloadAndChangesPage() = runSkikoComposeUiTest(size = Size(380f, 750f)) {
        var download: String? = null
        setContent {
            PortfolioTheme { GalleryScreen(curriculumVitae, {}) { link, _ -> download = link } }
        }
        onNodeWithText("1 / 3").assertExists()
        onNodeWithContentDescription("Download CV PDF").performClick()
        assertEquals(curriculumVitae.pdf, download)
        onNodeWithContentDescription("Next page").performClick()
        onNodeWithText("2 / 3").assertExists()
        onNodeWithContentDescription("Previous page").performClick()
        onNodeWithText("1 / 3").assertExists()
        onNodeWithText("Couldn’t display this image.").assertDoesNotExist()
    }
}
