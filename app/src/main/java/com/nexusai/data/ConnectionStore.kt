package com.nexusai.data

import android.content.Context

/** Публичный адрес сервера NEXUS (Cloudflare Worker). Это не секрет. */
const val DEFAULT_BASE_URL = "https://nexusapi.dilarkamaldinov.workers.dev"

/** Настройки подключения. Токен приложения хранится на телефоне только в зашифрованном виде. */
data class ConnectionConfig(
    val baseUrl: String,
    val token: String,
    val mode: String,
    val model: String
) {
    val isComplete: Boolean
        get() = baseUrl.isNotBlank() && token.isNotBlank()
}

class ConnectionStore(context: Context) {

    private val prefs = context.getSharedPreferences("nexus_connection", Context.MODE_PRIVATE)

    fun load(): ConnectionConfig {
        val encrypted = prefs.getString("token_enc", null)
        val token = if (encrypted.isNullOrEmpty()) "" else (SecretBox.decrypt(encrypted) ?: "")
        val savedUrl = prefs.getString("baseUrl", null)
        return ConnectionConfig(
            baseUrl = if (savedUrl.isNullOrBlank()) DEFAULT_BASE_URL else savedUrl,
            token = token,
            mode = prefs.getString("mode", "smart") ?: "smart",
            model = prefs.getString("model", "") ?: ""
        )
    }

    /** Возвращает false, если токен не удалось зашифровать. Тогда ничего не сохраняется. */
    fun save(config: ConnectionConfig): Boolean {
        val encrypted = if (config.token.isEmpty()) {
            ""
        } else {
            try {
                SecretBox.encrypt(config.token)
            } catch (e: Exception) {
                return false
            }
        }
        prefs.edit()
            .putString("baseUrl", config.baseUrl)
            .putString("token_enc", encrypted)
            .putString("mode", config.mode)
            .putString("model", config.model)
            .apply()
        return true
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
