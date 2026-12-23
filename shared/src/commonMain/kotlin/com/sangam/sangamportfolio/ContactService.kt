package com.sangam.sangamportfolio

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

internal const val EMAIL_ENDPOINT = "https://www.sangamgarg.in/send-email-mobile"

// Preserve EmailActivity's provider allowlist, including case-sensitive domain matching.
private val emailPattern = Regex(
    """[a-zA-Z0-9._%+-]+@(gmail\.com|yahoo\.com|outlook\.com|hotmail\.com|icloud\.com|aol\.com|protonmail\.com|zoho\.com|mail\.com|gmx\.com|yandex\.com)"""
)

internal enum class FormError { NAME, EMAIL_MISSING, EMAIL_INVALID, MESSAGE }

internal data class ContactForm(val name: String, val email: String, val message: String) {
    fun validate(): FormError? = when {
        name.isBlank() -> FormError.NAME
        email.isBlank() -> FormError.EMAIL_MISSING
        !emailPattern.matches(email) -> FormError.EMAIL_INVALID
        message.isBlank() -> FormError.MESSAGE
        else -> null
    }

    fun requestBody(): JsonObject = buildJsonObject {
        put("name", name)
        put("email", email)
        put("subject", "Portfolio Mobile Email")
        put("body", message)
    }
}

internal sealed interface SendResult {
    data class Sent(val message: String? = null) : SendResult
    data class Failure(val reason: String) : SendResult
}

internal fun contactClient() = HttpClient {
    followRedirects = false
    install(HttpTimeout) {
        requestTimeoutMillis = 60_000
        connectTimeoutMillis = 60_000
        socketTimeoutMillis = 60_000
    }
}

internal class ContactService(private val client: HttpClient) {
    suspend fun send(form: ContactForm): SendResult {
        if (form.validate() != null) return SendResult.Failure("Check the fields and try again.")
        return try {
            val response = client.post(EMAIL_ENDPOINT) {
                contentType(ContentType.Application.Json)
                setBody(form.requestBody().toString())
            }
            val body = response.bodyAsText()
            when {
                !response.status.isSuccess() -> SendResult.Failure(
                    "The server could not accept the message (${response.status.value}). Try your mail app."
                )
                body.isBlank() -> SendResult.Sent()
                else -> {
                    // The original backend returns a JSON object with an optional message.
                    val json = Json.parseToJsonElement(body) as? JsonObject
                    if (json == null) SendResult.Failure("The server returned an unexpected reply.")
                    else SendResult.Sent((json["message"] as? kotlinx.serialization.json.JsonPrimitive)?.content)
                }
            }
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (_: Exception) {
            SendResult.Failure("Couldn’t confirm delivery. Check your connection or use your mail app.")
        }
    }
}
