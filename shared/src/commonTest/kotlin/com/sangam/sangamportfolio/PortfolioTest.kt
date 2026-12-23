package com.sangam.sangamportfolio

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.*
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.*

class PortfolioTest {
    private val valid = ContactForm("Viewer", "portfolio.test+one@gmail.com", "A quote: \"hello\"\nनमस्ते")

    @Test
    fun contactValidationKeepsOriginalOrderAndProviders() {
        assertEquals(FormError.NAME, ContactForm(" ", "", "").validate())
        assertEquals(FormError.EMAIL_MISSING, valid.copy(email = "  ").validate())
        assertEquals(FormError.EMAIL_INVALID, valid.copy(email = "test@company.example").validate())
        assertEquals(FormError.EMAIL_INVALID, valid.copy(email = "missing-at.gmail.com").validate())
        assertEquals(FormError.MESSAGE, valid.copy(message = " \n").validate())
        listOf("gmail", "yahoo", "outlook", "hotmail", "icloud", "aol", "protonmail",
            "zoho", "mail", "gmx", "yandex").forEach { domain ->
            assertNull(valid.copy(email = "one+test@$domain.com").validate())
        }
    }

    @Test
    fun contactPostsOriginalJsonToPortfolioWebsite() = runTest {
        var requests = 0
        val engine = MockEngine { request ->
            requests++
            assertEquals(HttpMethod.Post, request.method)
            assertEquals("https://www.sangamgarg.in/send-email-mobile", request.url.toString())
            assertTrue(request.body.contentType?.match(ContentType.Application.Json) == true)
            val json = Json.parseToJsonElement(request.body.toByteArray().decodeToString()).jsonObject
            assertEquals(setOf("name", "email", "subject", "body"), json.keys)
            assertEquals("Portfolio Mobile Email", json.getValue("subject").jsonPrimitive.content)
            assertEquals(valid.name, json.getValue("name").jsonPrimitive.content)
            assertEquals(valid.email, json.getValue("email").jsonPrimitive.content)
            assertEquals(valid.message, json.getValue("body").jsonPrimitive.content)
            respond("""{"message":"ok","other":true}""", HttpStatusCode.OK)
        }
        val client = HttpClient(engine)
        try {
            val service = ContactService(client)
            assertIs<SendResult.Failure>(service.send(valid.copy(name = "")))
            assertEquals(0, requests)
            assertEquals(SendResult.Sent("ok"), service.send(valid))
            assertEquals(1, requests)
        } finally { client.close() }
    }

    @Test
    fun serverAndNetworkFailuresDoNotReportSuccessOrEchoPrivateData() = runTest {
        var n = 0
        val engine = MockEngine {
            when (++n) {
                1 -> respond(valid.email, HttpStatusCode.BadRequest)
                2 -> respond("<html>Not found</html>")
                3 -> respond("", HttpStatusCode.NoContent)
                else -> error("network offline")
            }
        }
        val client = HttpClient(engine)
        try {
            val api = ContactService(client)
            val failure = assertIs<SendResult.Failure>(api.send(valid))
            assertFalse(failure.reason.contains(valid.email))
            assertIs<SendResult.Failure>(api.send(valid))
            assertIs<SendResult.Sent>(api.send(valid))
            assertIs<SendResult.Failure>(api.send(valid))
        } finally { client.close() }
    }

    @Test
    fun catalogMatchesExistingNavigation() {
        assertEquals(listOf(4, 1, 1), ProjectGroup.entries.map { group -> projects.count { it.group == group } })
        assertEquals(listOf(2, 7, 3), RecordGroup.entries.map { group -> records.count { it.group == group } })
        (ProjectGroup.entries.map { it.name } + RecordGroup.entries.map { it.name }).forEach {
            assertTrue(Screen.valueOf(it).isChild)
        }
        assertEquals(5, socialLinks.size)
        assertEquals(1, projects.count { it.url == null })
        assertEquals(1, projects.count { it.url?.startsWith("https://play.google.com/") == true })
        assertTrue(projects.filter { it.url == null }.single().title.contains("AR"))
        assertEquals(3, curriculumVitae.pages.size)
        assertEquals(1, resume.pages.size)
        assertEquals(11, sketches.pages.size)
        assertNull(sketches.pdf)
        assertTrue(listOf(curriculumVitae, resume).all { it.pdf?.startsWith("https://firebasestorage.googleapis.com/") == true })
    }
}
