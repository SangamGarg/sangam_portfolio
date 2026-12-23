package com.sangam.sangamportfolio

import com.sangam.sangamportfolio.assets.Res
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import kotlin.test.*

class ResourceTest {
    @Test
    fun originalImagesAndWelcomeArtAreReadable() = runBlocking {
        val names = records.map { it.image } + curriculumVitae.pages + resume.pages + sketches.pages
        assertEquals(27, names.distinct().size)
        val images = names.map { "files/gallery/$it" } + listOf("files/sangampic.jpg", "files/coding.png")
        images.forEach { path ->
            val content = Res.readBytes(path)
            ImageIO.createImageInputStream(ByteArrayInputStream(content)).use { stream ->
                val reader = ImageIO.getImageReaders(stream).next()
                try {
                    reader.input = stream
                    assertTrue(reader.getWidth(0) > 0 && reader.getHeight(0) > 0, path)
                } finally { reader.dispose() }
            }
        }
        val json = Json.parseToJsonElement(Res.readBytes("files/hello.json").decodeToString()).jsonObject
        assertTrue(json.getValue("layers").jsonArray.isNotEmpty())
    }
}
