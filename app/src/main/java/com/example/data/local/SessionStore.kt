package com.example.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.JsonParsers
import com.example.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private val Context.hadirQuDataStore by preferencesDataStore(name = "hadirqu_prefs")

/**
 * Persists the dynamic server Base URL, encrypted Bearer API token (Android Keystore AES-GCM),
 * and cached user profile using Jetpack DataStore.
 */
class SessionStore(private val context: Context) {

    companion object {
        const val DEFAULT_BASE_URL = "http://10.0.2.2/presensi_rfid/api/v1/"
        private const val KEY_ALIAS = "hadirqu_token_aes_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"

        private val KEY_BASE_URL = stringPreferencesKey("server_base_url")
        private val KEY_ENC_TOKEN = stringPreferencesKey("encrypted_api_token")
        private val KEY_USER_JSON = stringPreferencesKey("cached_user_json")

        /**
         * Normalizes user-provided server address into a valid Retrofit base URL ending with '/'.
         * Returns null if invalid.
         */
        fun normalizeBaseUrl(raw: String): String? {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return DEFAULT_BASE_URL
            val withScheme = if (
                trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("https://", ignoreCase = true)
            ) {
                trimmed
            } else {
                "http://$trimmed"
            }
            val withTrailingSlash = if (withScheme.endsWith("/")) withScheme else "$withScheme/"
            val parsed = withTrailingSlash.toHttpUrlOrNull() ?: return null
            if (parsed.host.isBlank()) return null
            return parsed.toString()
        }
    }

    @Volatile
    var currentBaseUrl: String = DEFAULT_BASE_URL
        private set

    @Volatile
    var currentToken: String? = null
        private set

    val baseUrlFlow: Flow<String> = context.hadirQuDataStore.data.map { prefs ->
        val stored = prefs[KEY_BASE_URL]
        if (stored.isNullOrBlank()) DEFAULT_BASE_URL else stored
    }

    suspend fun initialize(): Pair<String, User?> {
        val prefs = context.hadirQuDataStore.data.first()
        val url = prefs[KEY_BASE_URL]?.takeIf { it.isNotBlank() } ?: DEFAULT_BASE_URL
        currentBaseUrl = url

        val encToken = prefs[KEY_ENC_TOKEN]
        currentToken = encToken?.let { decryptToken(it) }?.takeIf { it.isNotBlank() }

        val user = if (currentToken != null) {
            prefs[KEY_USER_JSON]?.let { json ->
                runCatching { JsonParsers.parseUser(JSONObject(json)) }.getOrNull()
            }
        } else {
            null
        }
        return url to user
    }

    suspend fun saveBaseUrl(url: String): String {
        val normalized = normalizeBaseUrl(url) ?: DEFAULT_BASE_URL
        currentBaseUrl = normalized
        context.hadirQuDataStore.edit { prefs ->
            if (normalized == DEFAULT_BASE_URL) {
                prefs.remove(KEY_BASE_URL)
            } else {
                prefs[KEY_BASE_URL] = normalized
            }
        }
        return normalized
    }

    suspend fun resetBaseUrl(): String {
        currentBaseUrl = DEFAULT_BASE_URL
        context.hadirQuDataStore.edit { prefs ->
            prefs.remove(KEY_BASE_URL)
        }
        return DEFAULT_BASE_URL
    }

    suspend fun saveSession(token: String, user: User) {
        currentToken = token
        val encrypted = encryptToken(token)
        val userJson = JsonParsers.userToJson(user)
        context.hadirQuDataStore.edit { prefs ->
            prefs[KEY_ENC_TOKEN] = encrypted
            prefs[KEY_USER_JSON] = userJson
        }
    }

    suspend fun updateCachedUser(user: User) {
        val userJson = JsonParsers.userToJson(user)
        context.hadirQuDataStore.edit { prefs ->
            prefs[KEY_USER_JSON] = userJson
        }
    }

    suspend fun clearSession() {
        currentToken = null
        context.hadirQuDataStore.edit { prefs ->
            prefs.remove(KEY_ENC_TOKEN)
            prefs.remove(KEY_USER_JSON)
        }
    }

    private fun getOrCreateSecretKey(): SecretKey? = runCatching {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return@runCatching existing

        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        keyGen.init(spec)
        keyGen.generateKey()
    }.getOrNull()

    private fun encryptToken(plain: String): String {
        val key = getOrCreateSecretKey() ?: return "plain:$plain"
        return runCatching {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val iv = cipher.iv
            val ciphertext = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
            val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
            val ctB64 = Base64.encodeToString(ciphertext, Base64.NO_WRAP)
            "gcm:$ivB64:$ctB64"
        }.getOrElse { "plain:$plain" }
    }

    private fun decryptToken(stored: String): String? {
        if (stored.startsWith("plain:")) return stored.removePrefix("plain:")
        if (!stored.startsWith("gcm:")) return null
        val parts = stored.split(":")
        if (parts.size != 3) return null
        val key = getOrCreateSecretKey() ?: return null
        return runCatching {
            val iv = Base64.decode(parts[1], Base64.NO_WRAP)
            val ct = Base64.decode(parts[2], Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
            String(cipher.doFinal(ct), Charsets.UTF_8)
        }.getOrNull()
    }
}
