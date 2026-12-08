package com.example.data.repository

import com.example.data.local.SessionStore
import com.example.data.model.ApiException
import com.example.data.model.AttendanceList
import com.example.data.model.CardChange
import com.example.data.model.Group
import com.example.data.model.JsonParsers
import com.example.data.model.LogEntry
import com.example.data.model.LoginData
import com.example.data.model.Member
import com.example.data.model.PingResult
import com.example.data.model.RekapData
import com.example.data.model.TapOutcome
import com.example.data.model.Terminal
import com.example.data.model.User
import com.example.data.model.WaSettings
import com.example.data.remote.HadirQuApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

/**
 * Single source of truth for HadirQu REST API v1 network operations.
 * Emits on [unauthorizedEvents] whenever a protected request receives HTTP 401.
 */
class HadirQuRepository(
    private val api: HadirQuApi,
    val sessionStore: SessionStore
) {
    private val _unauthorizedEvents = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val unauthorizedEvents: SharedFlow<String> = _unauthorizedEvents.asSharedFlow()

    private fun Map<String, Any?>.toJsonBody(): RequestBody {
        val obj = JSONObject()
        for ((k, v) in this) {
            if (v == null) obj.put(k, JSONObject.NULL) else obj.put(k, v)
        }
        return obj.toString().toRequestBody(JSON_MEDIA_TYPE)
    }

    private suspend fun <T> execute(
        isProtected: Boolean = true,
        call: suspend () -> Response<ResponseBody>,
        mapper: (code: String, message: String, data: Any?) -> T
    ): Result<T> = withContext(Dispatchers.IO) {
        try {
            val response = call()
            val rawBody = if (response.isSuccessful) {
                response.body()?.string().orEmpty()
            } else {
                response.errorBody()?.string().orEmpty()
            }

            if (response.isSuccessful) {
                if (rawBody.isBlank()) {
                    return@withContext Result.success(mapper("OK", "Berhasil.", null))
                }
                val (code, message, data) = runCatching { JsonParsers.parseEnvelope(rawBody) }
                    .getOrElse {
                        return@withContext Result.failure(
                            ApiException(
                                response.code(),
                                "PARSE_ERROR",
                                "Respons server tidak dalam format JSON HadirQu."
                            )
                        )
                    }

                val ok = code.equals("OK", true) || code.equals("CREATED", true) || code.isEmpty()
                if (ok) {
                    Result.success(mapper(code.ifEmpty { "OK" }, message, data))
                } else {
                    Result.failure(
                        ApiException(
                            httpCode = response.code(),
                            code = code,
                            message = message.ifBlank { "Permintaan gagal ($code)." },
                            fieldErrors = JsonParsers.parseFieldErrors(data)
                        )
                    )
                }
            } else {
                val parsed = runCatching { JsonParsers.parseEnvelope(rawBody) }.getOrNull()
                val errCode = parsed?.first?.takeIf { it.isNotBlank() } ?: defaultErrorCode(response.code())
                val errMessage = parsed?.second?.takeIf { it.isNotBlank() }
                    ?: defaultErrorMessage(response.code())
                val fieldErrors = JsonParsers.parseFieldErrors(parsed?.third)

                if (response.code() == 401 && isProtected) {
                    sessionStore.clearSession()
                    _unauthorizedEvents.tryEmit(errMessage)
                }
                Result.failure(
                    ApiException(
                        httpCode = response.code(),
                        code = errCode,
                        message = errMessage,
                        fieldErrors = fieldErrors
                    )
                )
            }
        } catch (e: SocketTimeoutException) {
            Result.failure(ApiException(0, "TIMEOUT", "Koneksi ke server melebihi batas waktu. Periksa alamat server."))
        } catch (e: UnknownHostException) {
            Result.failure(ApiException(0, "HOST_NOT_FOUND", "Alamat server tidak ditemukan. Periksa URL atau jaringan Anda."))
        } catch (e: ConnectException) {
            Result.failure(ApiException(0, "CONNECT_ERROR", "Tidak dapat terhubung ke server. Pastikan server HadirQu aktif."))
        } catch (e: IOException) {
            Result.failure(ApiException(0, "NETWORK_ERROR", e.message ?: "Gangguan jaringan saat menghubungi server."))
        } catch (e: Exception) {
            Result.failure(ApiException(0, "UNKNOWN_ERROR", e.message ?: "Terjadi kesalahan tidak terduga."))
        }
    }

    private fun defaultErrorCode(http: Int): String = when (http) {
        401 -> "UNAUTHORIZED"
        403 -> "FORBIDDEN"
        404 -> "NOT_FOUND"
        405 -> "METHOD_NOT_ALLOWED"
        409 -> "IMMUTABLE_DATA"
        422 -> "VALIDATION_ERROR"
        429 -> "RATE_LIMITED"
        else -> "SERVER_ERROR"
    }

    private fun defaultErrorMessage(http: Int): String = when (http) {
        401 -> "Sesi berakhir atau token tidak valid. Silakan login kembali."
        403 -> "Anda tidak memiliki hak akses untuk tindakan ini."
        404 -> "Endpoint atau data tidak ditemukan (404). Cek Base URL server."
        409 -> "Data memiliki riwayat kehadiran dan tidak boleh dihapus. Nonaktifkan saja."
        422 -> "Data yang dikirim tidak valid. Periksa kembali isian Anda."
        429 -> "Terlalu banyak permintaan. Tunggu sebentar lalu coba lagi."
        in 500..599 -> "Terjadi kesalahan pada server ($http)."
        else -> "Permintaan gagal (HTTP $http)."
    }

    // ---------- Public Ping ----------
    suspend fun ping(): PingResult = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        try {
            val res = api.ping()
            val latency = System.currentTimeMillis() - start
            val body = (if (res.isSuccessful) res.body() else res.errorBody())?.string().orEmpty()
            val parsed = runCatching { JsonParsers.parseEnvelope(body) }.getOrNull()
            if (res.isSuccessful) {
                PingResult(
                    ok = true,
                    message = parsed?.second?.takeIf { it.isNotBlank() } ?: "Server HadirQu aktif.",
                    latencyMs = latency
                )
            } else {
                PingResult(
                    ok = false,
                    message = parsed?.second?.takeIf { it.isNotBlank() }
                        ?: "Server merespons HTTP ${res.code()}.",
                    latencyMs = latency
                )
            }
        } catch (e: Exception) {
            val latency = System.currentTimeMillis() - start
            val msg = when (e) {
                is SocketTimeoutException -> "Timeout — server tidak merespons."
                is UnknownHostException -> "Host tidak ditemukan."
                is ConnectException -> "Koneksi ditolak — pastikan server aktif."
                else -> e.message ?: "Gagal menghubungi server."
            }
            PingResult(ok = false, message = msg, latencyMs = latency)
        }
    }

    // ---------- Auth ----------
    suspend fun login(username: String, password: String): Result<LoginData> {
        val result = execute(
            isProtected = false,
            call = { api.login(mapOf("username" to username.trim(), "password" to password).toJsonBody()) },
            mapper = { _, _, data -> JsonParsers.parseLoginData(data) }
        )
        result.getOrNull()?.let { loginData ->
            sessionStore.saveSession(loginData.apiToken, loginData.user)
        }
        return result
    }

    suspend fun logout(): Result<Unit> {
        val res = execute(
            isProtected = false,
            call = { api.logout() },
            mapper = { _, _, _ -> Unit }
        )
        sessionStore.clearSession()
        return res
    }

    suspend fun getProfile(): Result<User> {
        val res = execute(
            call = { api.profile() },
            mapper = { _, _, data ->
                val obj = JsonParsers.extractObject(data, "user")
                    ?: throw IllegalStateException("Profil kosong.")
                JsonParsers.parseUser(obj)
            }
        )
        res.getOrNull()?.let { sessionStore.updateCachedUser(it) }
        return res
    }

    // ---------- Groups ----------
    suspend fun getGroups(): Result<List<Group>> = execute(
        call = { api.getGroups() },
        mapper = { _, _, data ->
            val arr = JsonParsers.extractArray(data, "groups", "items")
            buildList {
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { add(JsonParsers.parseGroup(it)) }
                }
            }
        }
    )

    suspend fun createGroup(payload: Map<String, Any?>): Result<String> = execute(
        call = { api.createGroup(payload.toJsonBody()) },
        mapper = { _, msg, _ -> msg.ifBlank { "Group berhasil ditambahkan." } }
    )

    suspend fun updateGroup(id: Int, payload: Map<String, Any?>): Result<String> = execute(
        call = { api.updateGroup(id, payload.toJsonBody()) },
        mapper = { _, msg, _ -> msg.ifBlank { "Group berhasil diperbarui." } }
    )

    suspend fun deleteGroup(id: Int): Result<String> = execute(
        call = { api.deleteGroup(id) },
        mapper = { _, msg, _ -> msg.ifBlank { "Group berhasil dihapus." } }
    )

    // ---------- Admins ----------
    suspend fun getAdmins(): Result<List<User>> = execute(
        call = { api.getAdmins() },
        mapper = { _, _, data ->
            val arr = JsonParsers.extractArray(data, "admins", "users", "items")
            buildList {
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { add(JsonParsers.parseUser(it)) }
                }
            }
        }
    )

    suspend fun createAdmin(payload: Map<String, Any?>): Result<String> = execute(
        call = { api.createAdmin(payload.toJsonBody()) },
        mapper = { _, msg, _ -> msg.ifBlank { "Admin berhasil ditambahkan." } }
    )

    suspend fun updateAdmin(id: Int, payload: Map<String, Any?>): Result<String> = execute(
        call = { api.updateAdmin(id, payload.toJsonBody()) },
        mapper = { _, msg, _ -> msg.ifBlank { "Admin berhasil diperbarui." } }
    )

    suspend fun deleteAdmin(id: Int): Result<String> = execute(
        call = { api.deleteAdmin(id) },
        mapper = { _, msg, _ -> msg.ifBlank { "Admin berhasil dihapus." } }
    )

    // ---------- Members ----------
    suspend fun getMembers(
        query: String? = null,
        isActive: Int? = null,
        groupId: Int? = null
    ): Result<List<Member>> = execute(
        call = {
            api.getMembers(
                q = query?.takeIf { it.isNotBlank() },
                isActive = isActive,
                groupId = groupId
            )
        },
        mapper = { _, _, data ->
            val arr = JsonParsers.extractArray(data, "members", "items")
            buildList {
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { add(JsonParsers.parseMember(it)) }
                }
            }
        }
    )

    suspend fun createMember(payload: Map<String, Any?>): Result<String> = execute(
        call = { api.createMember(payload.toJsonBody()) },
        mapper = { _, msg, _ -> msg.ifBlank { "Anggota berhasil ditambahkan." } }
    )

    suspend fun updateMember(id: Int, payload: Map<String, Any?>): Result<String> = execute(
        call = { api.updateMember(id, payload.toJsonBody()) },
        mapper = { _, msg, _ -> msg.ifBlank { "Anggota berhasil diperbarui." } }
    )

    suspend fun deleteMember(id: Int): Result<String> = execute(
        call = { api.deleteMember(id) },
        mapper = { _, msg, _ -> msg.ifBlank { "Anggota berhasil dihapus." } }
    )

    // ---------- Terminals ----------
    suspend fun getTerminals(groupId: Int? = null): Result<List<Terminal>> = execute(
        call = { api.getTerminals(groupId = groupId) },
        mapper = { _, _, data ->
            val arr = JsonParsers.extractArray(data, "terminals", "items")
            buildList {
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { add(JsonParsers.parseTerminal(it)) }
                }
            }
        }
    )

    suspend fun createTerminal(payload: Map<String, Any?>): Result<String> = execute(
        call = { api.createTerminal(payload.toJsonBody()) },
        mapper = { _, msg, _ -> msg.ifBlank { "Terminal berhasil ditambahkan." } }
    )

    suspend fun updateTerminal(id: Int, payload: Map<String, Any?>): Result<String> = execute(
        call = { api.updateTerminal(id, payload.toJsonBody()) },
        mapper = { _, msg, _ -> msg.ifBlank { "Terminal berhasil diperbarui." } }
    )

    suspend fun deleteTerminal(id: Int): Result<String> = execute(
        call = { api.deleteTerminal(id) },
        mapper = { _, msg, _ -> msg.ifBlank { "Terminal berhasil dihapus." } }
    )

    // ---------- Attendance & Rekap ----------
    suspend fun getAttendance(
        from: String? = null,
        to: String? = null,
        memberId: Int? = null,
        groupId: Int? = null,
        limit: Int? = 200
    ): Result<AttendanceList> = execute(
        call = {
            api.getAttendance(
                from = from?.takeIf { it.isNotBlank() },
                to = to?.takeIf { it.isNotBlank() },
                memberId = memberId,
                groupId = groupId,
                limit = limit
            )
        },
        mapper = { _, _, data -> JsonParsers.parseAttendanceList(data) }
    )

    suspend fun getRekap(
        periode: String? = null,
        tanggal: String? = null,
        bulan: String? = null,
        from: String? = null,
        to: String? = null,
        groupId: Int? = null
    ): Result<RekapData> = execute(
        call = {
            api.getRekap(
                periode = periode,
                tanggal = tanggal,
                bulan = bulan,
                from = from,
                to = to,
                groupId = groupId
            )
        },
        mapper = { _, _, data -> JsonParsers.parseRekapData(data) }
    )

    // ---------- Card Changes ----------
    suspend fun getCardChanges(
        memberId: Int? = null,
        groupId: Int? = null,
        limit: Int = 200
    ): Result<List<CardChange>> = execute(
        call = { api.getCardChanges(memberId = memberId, groupId = groupId, limit = limit) },
        mapper = { _, _, data ->
            val arr = JsonParsers.extractArray(data, "card_changes", "items")
            buildList {
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { add(JsonParsers.parseCardChange(it)) }
                }
            }
        }
    )

    suspend fun createCardChange(payload: Map<String, Any?>): Result<String> = execute(
        call = { api.createCardChange(payload.toJsonBody()) },
        mapper = { _, msg, _ -> msg.ifBlank { "Perubahan kartu berhasil dicatat." } }
    )

    // ---------- Logs ----------
    suspend fun getLogs(
        action: String? = null,
        groupId: Int? = null,
        limit: Int = 200
    ): Result<List<LogEntry>> = execute(
        call = {
            api.getLogs(
                action = action?.takeIf { it.isNotBlank() },
                groupId = groupId,
                limit = limit
            )
        },
        mapper = { _, _, data ->
            val arr = JsonParsers.extractArray(data, "logs", "items")
            buildList {
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { add(JsonParsers.parseLogEntry(it)) }
                }
            }
        }
    )

    // ---------- WhatsApp Settings ----------
    suspend fun getWaSettings(groupId: Int? = null): Result<WaSettings> = execute(
        call = { api.getWaSettings(groupId = groupId) },
        mapper = { _, _, data -> JsonParsers.parseWaSettings(data) }
    )

    suspend fun updateWaSettings(
        groupId: Int? = null,
        payload: Map<String, Any?>
    ): Result<Pair<String, WaSettings>> = execute(
        call = { api.updateWaSettings(groupId = groupId, body = payload.toJsonBody()) },
        mapper = { _, msg, data ->
            (msg.ifBlank { "Pengaturan WhatsApp disimpan." }) to JsonParsers.parseWaSettings(data)
        }
    )

    // ---------- Terminal Presensi (no Bearer token, custom codes) ----------
    suspend fun tapPresensi(hwid: String, rfid: String, rssi: Int? = -55): TapOutcome =
        withContext(Dispatchers.IO) {
            try {
                val body = buildMap<String, Any?> {
                    put("hwid", hwid.trim().uppercase())
                    put("rfid", rfid.trim().uppercase())
                    if (rssi != null) put("rssi", rssi)
                }.toJsonBody()
                val res = api.tapPresensi(body)
                val raw = (if (res.isSuccessful) res.body() else res.errorBody())?.string().orEmpty()
                val parsed = runCatching { JsonParsers.parseEnvelope(raw) }.getOrNull()
                TapOutcome(
                    httpCode = res.code(),
                    code = parsed?.first?.ifBlank { "SERVER_ERROR" } ?: "HTTP_${res.code()}",
                    message = parsed?.second?.ifBlank { "Respons HTTP ${res.code()}." }
                        ?: "Respons HTTP ${res.code()}.",
                    result = JsonParsers.parseTapResult(parsed?.third)
                )
            } catch (e: Exception) {
                TapOutcome(
                    httpCode = 0,
                    code = "NETWORK_ERROR",
                    message = when (e) {
                        is SocketTimeoutException -> "Koneksi ke server timeout."
                        is UnknownHostException -> "Alamat server tidak ditemukan."
                        is ConnectException -> "Gagal terhubung ke server HadirQu."
                        else -> e.message ?: "Gangguan jaringan."
                    }
                )
            }
        }
}
