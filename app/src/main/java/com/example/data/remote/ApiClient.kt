package com.example.data.remote

import com.example.data.local.SessionStore
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.io.IOException
import java.util.concurrent.TimeUnit

private const val PLACEHOLDER_BASE = "http://hadirqu.local/"

/**
 * Rewrites every request URL on-the-fly to use the latest saved/configured Base URL
 * from [SessionStore], allowing instant server switching from the front screen.
 */
class DynamicBaseUrlInterceptor(
    private val sessionStore: SessionStore
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val rawBase = sessionStore.currentBaseUrl.ifBlank { SessionStore.DEFAULT_BASE_URL }
        val targetBase = rawBase.toHttpUrlOrNull()
            ?: throw IOException("Alamat server tidak valid: $rawBase")

        // Relative path after the placeholder root host (e.g., "auth/login", "members/5")
        val relativePath = original.url.encodedPath.removePrefix("/")
        val baseEncodedPath = targetBase.encodedPath.trimEnd('/')
        val combinedPath = if (relativePath.isEmpty()) {
            "$baseEncodedPath/"
        } else {
            "$baseEncodedPath/$relativePath"
        }

        val newUrl = targetBase.newBuilder()
            .encodedPath(combinedPath)
            .encodedQuery(original.url.encodedQuery)
            .build()

        val updatedRequest = original.newBuilder()
            .url(newUrl)
            .build()
        return chain.proceed(updatedRequest)
    }
}

/**
 * Attaches `Authorization: Bearer <api_token>` to all protected HadirQu endpoints.
 * Public endpoints (`ping`, `auth/login`, `terminal/presensi`) are sent without a Bearer header.
 */
class AuthInterceptor(
    private val sessionStore: SessionStore
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath
        val isPublic = path.endsWith("/ping") ||
            path.endsWith("/auth/login") ||
            path.endsWith("/terminal/presensi")

        val builder = original.newBuilder()
            .header("Accept", "application/json")

        if (!isPublic) {
            val token = sessionStore.currentToken
            if (!token.isNullOrBlank()) {
                builder.header("Authorization", "Bearer $token")
            }
        }
        return chain.proceed(builder.build())
    }
}

object ApiClient {
    fun create(sessionStore: SessionStore): HadirQuApi {
        val logging = HttpLoggingInterceptor().apply {
            redactHeader("Authorization")
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val okHttp = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(DynamicBaseUrlInterceptor(sessionStore))
            .addInterceptor(AuthInterceptor(sessionStore))
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(PLACEHOLDER_BASE)
            .client(okHttp)
            .build()
            .create(HadirQuApi::class.java)
    }
}
