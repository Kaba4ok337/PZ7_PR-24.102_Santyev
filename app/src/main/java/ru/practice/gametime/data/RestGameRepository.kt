package ru.practice.gametime.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import ru.practice.gametime.domain.GameDraft
import ru.practice.gametime.domain.GameRepository
import ru.practice.gametime.domain.Session
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI

/**
 * Реализует операции приложения через REST API.
 * Дата создания 03-12-2026. Автор Вадим Сантьев, ПР-24.102.
 */
internal class RestGameRepository(private val baseUrl: String) : GameRepository {
    override suspend fun register(
        name: String, username: String, phone: String, email: String, password: String,
    ): Session = request(
        "register", JSONObject().put("name", name).put("username", username).put("phone", phone)
            .put("email", email).put("password", password),
    ).asSession()

    override suspend fun login(email: String, password: String): Session =
        request("login", JSONObject().put("email", email).put("password", password)).asSession()

    override suspend fun publish(token: String, draft: GameDraft): Long = request(
        "games",
        JSONObject().put("title", draft.title).put("category", draft.category).put("prize", draft.prize)
            .put("from", draft.from.toString()).put("until", draft.until.toString())
            .put("description", draft.description).put("reminder", draft.reminder),
        token,
    ).getLong("id")

    private fun JSONObject.asSession() = Session(getString("token"), getString("name"))

    private suspend fun request(path: String, body: JSONObject, token: String? = null): JSONObject =
        withContext(Dispatchers.IO) {
            val connection = URI.create("${baseUrl.trimEnd('/')}/$path").toURL()
                .openConnection() as HttpURLConnection
            try {
                connection.requestMethod = "POST"
                connection.connectTimeout = 5_000
                connection.readTimeout = 5_000
                connection.instanceFollowRedirects = false
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                if (token != null) connection.setRequestProperty("Authorization", "Bearer $token")
                connection.outputStream.use { it.write(body.toString().encodeToByteArray()) }
                val success = connection.responseCode in 200..299
                val stream = if (success) connection.inputStream else connection.errorStream
                val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (!success) {
                    val message = runCatching { JSONObject(response).getString("error") }.getOrNull()
                    throw IOException(message ?: "Server error (${connection.responseCode}).")
                }
                JSONObject(response)
            } finally {
                connection.disconnect()
            }
        }
}
