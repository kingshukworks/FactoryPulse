package app.rork.s243685zipvgq3o24cize.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class ApiError(message: String) : Exception(message)

/** Thin REST wrapper around Supabase Auth + PostgREST. */
class SupabaseApi(private val baseUrl: String, private val anonKey: String) {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = false
    }

    private val client = HttpClient(Android) {
        expectSuccess = true
        install(ContentNegotiation) { json(json) }
    }

    // ---- Auth ----

    suspend fun signUp(email: String, password: String): JsonObject =
        authCall("$baseUrl/auth/v1/signup", buildJsonObject {
            put("email", email)
            put("password", password)
        })

    suspend fun signIn(email: String, password: String): JsonObject =
        authCall("$baseUrl/auth/v1/token?grant_type=password", buildJsonObject {
            put("email", email)
            put("password", password)
        })

    suspend fun refreshSession(refreshToken: String): JsonObject =
        authCall("$baseUrl/auth/v1/token?grant_type=refresh_token", buildJsonObject {
            put("refresh_token", refreshToken)
        })

    /** Emails a 6-digit code to the user (password reset step 1). */
    suspend fun sendOtp(email: String): JsonObject =
        authCall("$baseUrl/auth/v1/otp", buildJsonObject {
            put("email", email.trim())
            put("create_user", false)
        })

    /** Exchanges the emailed code for a session (password reset step 2). */
    suspend fun verifyOtp(email: String, code: String): JsonObject =
        authCall("$baseUrl/auth/v1/verify", buildJsonObject {
            put("type", "email")
            put("email", email.trim())
            put("token", code.trim())
        })

    /** Sets a new password for the session returned by verifyOtp. */
    suspend fun updateUserPassword(accessToken: String, password: String): JsonObject = try {
        val resp = client.put("$baseUrl/auth/v1/user") {
            header("apikey", anonKey)
            header("Authorization", "Bearer $accessToken")
            contentType(ContentType.Application.Json)
            setBody(buildJsonObject { put("password", password) })
        }
        json.parseToJsonElement(resp.bodyAsText()).jsonObject
    } catch (e: ClientRequestException) {
        throw ApiError(errorMessage(e))
    } catch (e: ResponseException) {
        throw ApiError(errorMessage(e))
    }

    // ---- PostgREST ----

    suspend fun select(table: String, query: String, token: String): JsonArray {
        val result = rest("GET", "$baseUrl/rest/v1/$table?$query", token, null)
        return if (result is JsonArray) result else JsonArray(emptyList())
    }

    suspend fun insert(table: String, rows: JsonArray, token: String): JsonArray {
        val result = rest("POST", "$baseUrl/rest/v1/$table", token, rows, prefer = "return=representation,resolution=merge-duplicates")
        return if (result is JsonArray) result else JsonArray(emptyList())
    }

    suspend fun patch(table: String, query: String, body: JsonElement, token: String): JsonElement =
        rest("PATCH", "$baseUrl/rest/v1/$table?$query", token, body, prefer = "return=representation")

    suspend fun deleteRows(table: String, column: String, value: String, token: String) {
        rest("DELETE", "$baseUrl/rest/v1/$table?$column=eq.$value", token, null)
    }

    suspend fun rpc(name: String, body: JsonObject, token: String): JsonElement =
        rest("POST", "$baseUrl/rest/v1/rpc/$name", token, body)

    // ---- internals ----

    private suspend fun authCall(url: String, body: JsonObject): JsonObject = try {
        val resp = client.post(url) {
            header("apikey", anonKey)
            header(HttpHeaders.ContentType, ContentType.Application.Json)
            setBody(body)
        }
        json.parseToJsonElement(resp.bodyAsText()).jsonObject
    } catch (e: ClientRequestException) {
        throw ApiError(errorMessage(e))
    } catch (e: ResponseException) {
        throw ApiError(errorMessage(e))
    }

    private suspend fun rest(
        method: String,
        url: String,
        token: String,
        body: JsonElement?,
        prefer: String? = null,
    ): JsonElement = try {
        val resp = when (method) {
            "GET" -> client.get(url) { apiHeaders(token) }
            "POST" -> client.post(url) {
                apiHeaders(token)
                prefer?.let { header("Prefer", it) }
                contentType(ContentType.Application.Json)
                body?.let { setBody(it) }
            }
            "PATCH" -> client.patch(url) {
                apiHeaders(token)
                prefer?.let { header("Prefer", it) }
                contentType(ContentType.Application.Json)
                body?.let { setBody(it) }
            }
            "DELETE" -> client.delete(url) { apiHeaders(token) }
            else -> throw ApiError("Unsupported method")
        }
        val text = resp.bodyAsText()
        if (text.isBlank()) JsonNull else json.parseToJsonElement(text)
    } catch (e: ClientRequestException) {
        throw ApiError(errorMessage(e))
    } catch (e: ResponseException) {
        throw ApiError(errorMessage(e))
    }

    private fun io.ktor.client.request.HttpRequestBuilder.apiHeaders(token: String) {
        header("apikey", anonKey)
        header("Authorization", "Bearer $token")
    }

    private suspend fun errorMessage(e: ResponseException): String = try {
        val body = json.parseToJsonElement(e.response.bodyAsText()).jsonObject
        body["message"]?.jsonPrimitive?.content
            ?: body["msg"]?.jsonPrimitive?.content
            ?: body["error_description"]?.jsonPrimitive?.content
            ?: "HTTP ${e.response.status.value}"
    } catch (_: Exception) {
        "HTTP ${e.response.status.value}"
    }
}
