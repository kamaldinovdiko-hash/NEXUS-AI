package com.nexusai.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException

sealed class ApiResult<out T> {
    data class Success<T>(val value: T) : ApiResult<T>()
    data class Failure(val message: String) : ApiResult<Nothing>()
}

data class ApiMessage(val role: String, val content: String)

data class ChatReply(
    val text: String,
    val model: String,
    val promptTokens: Int,
    val completionTokens: Int,
    val reason: String,
    val escalated: Boolean,
    val costEstimate: Double?,
    val priceUnit: String
)

data class ModelsInfo(
    val models: List<String>,
    val economy: String,
    val smart: String,
    val max: String
)

/**
 * Клиент сервера NEXUS. Ключ TurboRouter здесь не используется: он лежит только на сервере.
 * Разбор ответов терпимый: понимает и компактный, и расширенный формат ответа Worker.
 */
object NexusApi {

    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 150_000

    fun normalizeBaseUrl(raw: String): String {
        var s = raw.trim().trimEnd('/')
        if (s.isNotEmpty() && !s.startsWith("http://") && !s.startsWith("https://")) {
            s = "https://$s"
        }
        return s
    }

    suspend fun models(config: ConnectionConfig): ApiResult<ModelsInfo> =
        withContext(Dispatchers.IO) {
            when (val result = request(config, "GET", "/models", null)) {
                is ApiResult.Failure -> result
                is ApiResult.Success -> ApiResult.Success(parseModels(result.value))
            }
        }

    suspend fun chat(config: ConnectionConfig, history: List<ApiMessage>): ApiResult<ChatReply> =
        withContext(Dispatchers.IO) {
            val messages = JSONArray()
            history.forEach { message ->
                messages.put(
                    JSONObject()
                        .put("role", message.role)
                        .put("content", message.content)
                )
            }
            val manual = config.model.isNotBlank()
            val body = JSONObject()
                .put("mode", if (manual) "manual" else config.mode)
                .put("messages", messages)
            if (manual) body.put("model", config.model)

            when (val result = request(config, "POST", "/chat", body.toString())) {
                is ApiResult.Failure -> result
                is ApiResult.Success -> parseReply(result.value)
            }
        }

    private fun firstName(value: Any?): String = when (value) {
        is String -> value
        is JSONArray -> if (value.length() > 0) value.optString(0, "") else ""
        else -> ""
    }

    private fun parseModels(json: JSONObject): ModelsInfo {
        val array = json.optJSONArray("models") ?: json.optJSONArray("all") ?: JSONArray()
        val list = (0 until array.length())
            .map { array.optString(it, "") }
            .filter { it.isNotBlank() }
            .distinct()
        val configured = json.optJSONObject("configured") ?: json
        return ModelsInfo(
            models = list,
            economy = firstName(configured.opt("economy")),
            smart = firstName(configured.opt("smart")),
            max = firstName(configured.opt("max"))
        )
    }

    private fun parseReply(json: JSONObject): ApiResult<ChatReply> {
        val text = json.optString("reply", "")
        if (text.isBlank()) return ApiResult.Failure("Сервер вернул пустой ответ.")

        val usage = json.optJSONObject("usage")
        val prompt = if (usage == null) {
            0
        } else if (usage.has("prompt_tokens")) {
            usage.optInt("prompt_tokens", 0)
        } else {
            usage.optInt("prompt", 0)
        }
        val completion = if (usage == null) {
            0
        } else if (usage.has("completion_tokens")) {
            usage.optInt("completion_tokens", 0)
        } else {
            usage.optInt("completion", 0)
        }

        val route = json.optJSONObject("route")
        val reason = route?.optString("reason", "") ?: json.optString("reason", "")
        val escalated = route?.optBoolean("escalated", false) ?: json.optBoolean("escalated", false)

        val cost: Double? =
            if (json.has("cost_estimate") && !json.isNull("cost_estimate")) {
                json.optDouble("cost_estimate")
            } else {
                null
            }

        return ApiResult.Success(
            ChatReply(
                text = text,
                model = json.optString("model", "?"),
                promptTokens = prompt,
                completionTokens = completion,
                reason = reason,
                escalated = escalated,
                costEstimate = cost,
                priceUnit = json.optString("price_unit", "")
            )
        )
    }

    private fun request(
        config: ConnectionConfig,
        method: String,
        path: String,
        body: String?
    ): ApiResult<JSONObject> {
        val base = normalizeBaseUrl(config.baseUrl)
        if (!base.startsWith("https://")) {
            return ApiResult.Failure("Адрес сервера должен начинаться с https://")
        }

        var connection: HttpURLConnection? = null
        return try {
            connection = URL(base + path).openConnection() as HttpURLConnection
            connection.requestMethod = method
            connection.connectTimeout = CONNECT_TIMEOUT_MS
            connection.readTimeout = READ_TIMEOUT_MS
            connection.setRequestProperty("X-App-Token", config.token)
            connection.setRequestProperty("Accept", "application/json")
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }

            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            val json = try {
                JSONObject(text)
            } catch (e: Exception) {
                null
            }

            if (code in 200..299) {
                if (json != null) {
                    ApiResult.Success(json)
                } else {
                    ApiResult.Failure("Сервер вернул некорректный ответ.")
                }
            } else {
                ApiResult.Failure(errorMessage(code, json))
            }
        } catch (e: SocketTimeoutException) {
            ApiResult.Failure("Сервер не ответил вовремя. Попробуйте ещё раз.")
        } catch (e: UnknownHostException) {
            ApiResult.Failure("Нет связи с сервером. Проверьте интернет.")
        } catch (e: IOException) {
            ApiResult.Failure("Не удалось связаться с сервером. Проверьте интернет.")
        } catch (e: Exception) {
            ApiResult.Failure("Ошибка запроса. Проверьте адрес сервера.")
        } finally {
            connection?.disconnect()
        }
    }

    private fun errorMessage(code: Int, json: JSONObject?): String {
        val err = json?.opt("error")
        val fromServer = if (err is JSONObject) {
            err.optString("message", "")
        } else {
            json?.optString("message", "") ?: ""
        }
        if (fromServer.isNotBlank()) return fromServer
        return when (code) {
            401 -> "Неверный токен приложения."
            402 -> "Закончился баланс или лимит ключа."
            403 -> "Доступ запрещён."
            404 -> "Адрес сервера не найден. Проверьте ссылку."
            429 -> "Слишком много запросов. Попробуйте позже."
            in 500..599 -> "Сервер временно недоступен."
            else -> "Ошибка сервера (код $code)."
        }
    }
}
