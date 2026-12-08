package com.example.data.model

/**
 * Standard API response envelope from HadirQu REST API v1.
 */
data class ApiResponse<T>(
    val code: String = "",
    val message: String = "",
    val data: T? = null
) {
    val isSuccess: Boolean
        get() = code.equals("OK", ignoreCase = true) || code.equals("CREATED", ignoreCase = true)
}

/**
 * Structured error returned when an API call fails.
 */
class ApiException(
    val httpCode: Int,
    val code: String,
    override val message: String,
    val fieldErrors: Map<String, String> = emptyMap()
) : Exception(message) {
    val isUnauthorized: Boolean get() = httpCode == 401 || code == "UNAUTHORIZED"
    val isImmutable: Boolean get() = httpCode == 409 || code == "IMMUTABLE_DATA"
    val isValidation: Boolean get() = httpCode == 422 || code == "VALIDATION_ERROR"
    val isForbidden: Boolean get() = httpCode == 403 || code == "FORBIDDEN"
    val isRateLimited: Boolean get() = httpCode == 429 || code == "RATE_LIMITED"
}

data class PingResult(
    val ok: Boolean,
    val message: String,
    val latencyMs: Long
)

data class User(
    val id: Int,
    val username: String,
    val name: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val role: String = "admin",
    val groupId: Int? = null,
    val isActive: Int = 1,
    val createdAt: String? = null
) {
    val isSuperAdmin: Boolean get() = role.equals("superadmin", ignoreCase = true)
    val displayName: String get() = name?.takeIf { it.isNotBlank() } ?: username
    val active: Boolean get() = isActive == 1
    val initial: String get() = displayName.firstOrNull()?.uppercase() ?: "U"
}

data class LoginData(
    val apiToken: String,
    val user: User
)

data class Group(
    val id: Int,
    val name: String,
    val address: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val logo: String? = null,
    val jamMasuk: String? = "08:00:00",
    val jamPulang: String? = "17:00:00",
    val toleransiTerlambat: Int = 15,
    val isActive: Int = 1
) {
    val active: Boolean get() = isActive == 1
    val jamMasukShort: String get() = jamMasuk?.take(5) ?: "08:00"
    val jamPulangShort: String get() = jamPulang?.take(5) ?: "17:00"
}

data class Member(
    val id: Int,
    val groupId: Int,
    val employeeCode: String? = null,
    val name: String,
    val address: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val position: String? = null,
    val division: String? = null,
    val rfid1: String? = null,
    val rfid2: String? = null,
    val photo: String? = null,
    val isActive: Int = 1
) {
    val active: Boolean get() = isActive == 1
    val initial: String get() = name.trim().firstOrNull()?.uppercase() ?: "A"
}

data class Terminal(
    val id: Int,
    val groupId: Int,
    val hwid: String,
    val name: String,
    val location: String? = null,
    val ipAddress: String? = null,
    val firmwareVer: String? = null,
    val lastSeen: String? = null,
    val isActive: Int = 1
) {
    val active: Boolean get() = isActive == 1
}

data class Attendance(
    val id: Int,
    val groupId: Int,
    val memberId: Int,
    val memberName: String,
    val rfid: String? = null,
    val hwid: String? = null,
    val tapDate: String,
    val tapTime: String,
    val tapType: String,
    val status: String
) {
    val timeOnly: String
        get() = tapTime.substringAfter(" ", tapTime).take(8)
}

data class AttendanceList(
    val count: Int,
    val attendance: List<Attendance>
)

data class RekapPeriode(
    val from: String,
    val to: String,
    val label: String,
    val periode: String
)

data class RekapRow(
    val id: Int,
    val name: String,
    val employeeCode: String? = null,
    val division: String? = null,
    val position: String? = null,
    val jmlMasuk: Int = 0,
    val jmlPulang: Int = 0,
    val jmlHadir: Int = 0,
    val jmlTelat: Int = 0,
    val jmlPulangCepat: Int = 0
)

data class RekapData(
    val periode: RekapPeriode,
    val rekap: List<RekapRow>
)

data class CardChange(
    val id: Int,
    val groupId: Int,
    val memberId: Int,
    val memberName: String? = null,
    val slot: String,
    val oldRfid: String? = null,
    val newRfid: String,
    val reason: String,
    val changedBy: Int? = null,
    val changedByName: String? = null,
    val createdAt: String? = null
)

data class LogEntry(
    val id: Int,
    val userId: Int? = null,
    val username: String? = null,
    val groupId: Int? = null,
    val action: String,
    val entity: String? = null,
    val entityId: String? = null,
    val detailSummary: String? = null,
    val ipAddress: String? = null,
    val createdAt: String? = null
)

data class WaSettings(
    val waEnabled: Boolean = false,
    val waTemplateMasuk: String = "",
    val waTemplatePulang: String = "",
    val waTemplateTerlambat: String = "",
    val fonnteTokenSet: Boolean = false,
    val fonnteTokenMasked: String? = null
)

data class TapResult(
    val nama: String? = null,
    val jabatan: String? = null,
    val divisi: String? = null,
    val jenis: String? = null,
    val status: String? = null,
    val statusLabel: String? = null,
    val tanggal: String? = null,
    val jam: String? = null,
    val group: String? = null
)

data class TapOutcome(
    val httpCode: Int,
    val code: String,
    val message: String,
    val result: TapResult? = null
)
