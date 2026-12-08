package com.example.data.model

import org.json.JSONArray
import org.json.JSONObject

/**
 * Resilient JSON parser helpers for HadirQu API v1 responses.
 * Handles PHP/MySQL loose typing (e.g. "1"/1/true for booleans/ints, numeric strings)
 * and supports both wrapped (`data.members`) and direct (`data: [...]`) array responses.
 */
object JsonParsers {

    fun parseEnvelope(raw: String): Triple<String, String, Any?> {
        val obj = JSONObject(raw)
        val code = obj.optString("code", "")
        val message = obj.optString("message", "")
        val data = if (obj.has("data") && !obj.isNull("data")) obj.get("data") else null
        return Triple(code, message, data)
    }

    fun parseFieldErrors(data: Any?): Map<String, String> {
        val obj = data as? JSONObject ?: return emptyMap()
        val errorsObj = obj.optJSONObject("errors") ?: return emptyMap()
        val result = linkedMapOf<String, String>()
        val keys = errorsObj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val v = errorsObj.opt(key)
            result[key] = when (v) {
                is JSONArray -> (0 until v.length()).joinToString(", ") { v.optString(it) }
                else -> v?.toString().orEmpty()
            }
        }
        return result
    }

    fun extractArray(data: Any?, vararg wrapperKeys: String): JSONArray {
        if (data is JSONArray) return data
        if (data is JSONObject) {
            for (key in wrapperKeys) {
                val arr = data.optJSONArray(key)
                if (arr != null) return arr
            }
        }
        return JSONArray()
    }

    fun extractObject(data: Any?, vararg wrapperKeys: String): JSONObject? {
        val obj = data as? JSONObject ?: return null
        for (key in wrapperKeys) {
            val nested = obj.optJSONObject(key)
            if (nested != null) return nested
        }
        return obj
    }

    private fun JSONObject.optIntFlex(key: String, default: Int = 0): Int {
        if (!has(key) || isNull(key)) return default
        return when (val v = opt(key)) {
            is Number -> v.toInt()
            is Boolean -> if (v) 1 else 0
            is String -> v.trim().toIntOrNull()
                ?: if (v.equals("true", true)) 1 else if (v.equals("false", true)) 0 else default
            else -> default
        }
    }

    private fun JSONObject.optNullableInt(key: String): Int? {
        if (!has(key) || isNull(key)) return null
        return when (val v = opt(key)) {
            is Number -> v.toInt()
            is String -> v.trim().toIntOrNull()
            else -> null
        }
    }

    private fun JSONObject.optNullableString(key: String): String? {
        if (!has(key) || isNull(key)) return null
        val s = optString(key, "")
        return s.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
    }

    private fun JSONObject.optBoolFlex(key: String, default: Boolean = false): Boolean {
        if (!has(key) || isNull(key)) return default
        return when (val v = opt(key)) {
            is Boolean -> v
            is Number -> v.toInt() != 0
            is String -> v == "1" || v.equals("true", ignoreCase = true)
            else -> default
        }
    }

    fun parseUser(obj: JSONObject): User = User(
        id = obj.optIntFlex("id"),
        username = obj.optString("username", ""),
        name = obj.optNullableString("name"),
        email = obj.optNullableString("email"),
        phone = obj.optNullableString("phone"),
        role = obj.optString("role", "admin"),
        groupId = obj.optNullableInt("group_id"),
        isActive = obj.optIntFlex("is_active", 1),
        createdAt = obj.optNullableString("created_at")
    )

    fun userToJson(user: User): String = JSONObject().apply {
        put("id", user.id)
        put("username", user.username)
        put("name", user.name ?: JSONObject.NULL)
        put("email", user.email ?: JSONObject.NULL)
        put("phone", user.phone ?: JSONObject.NULL)
        put("role", user.role)
        put("group_id", user.groupId ?: JSONObject.NULL)
        put("is_active", user.isActive)
        put("created_at", user.createdAt ?: JSONObject.NULL)
    }.toString()

    fun parseLoginData(data: Any?): LoginData {
        val obj = data as? JSONObject ?: throw IllegalStateException("Respons login tidak valid.")
        val token = obj.optString("api_token", "")
        val userObj = obj.optJSONObject("user")
            ?: throw IllegalStateException("Profil pengguna tidak ditemukan.")
        return LoginData(apiToken = token, user = parseUser(userObj))
    }

    fun parseGroup(obj: JSONObject): Group = Group(
        id = obj.optIntFlex("id"),
        name = obj.optString("name", ""),
        address = obj.optNullableString("address"),
        phone = obj.optNullableString("phone"),
        email = obj.optNullableString("email"),
        logo = obj.optNullableString("logo"),
        jamMasuk = obj.optNullableString("jam_masuk") ?: "08:00:00",
        jamPulang = obj.optNullableString("jam_pulang") ?: "17:00:00",
        toleransiTerlambat = obj.optIntFlex("toleransi_terlambat", 15),
        isActive = obj.optIntFlex("is_active", 1)
    )

    fun parseMember(obj: JSONObject): Member = Member(
        id = obj.optIntFlex("id"),
        groupId = obj.optIntFlex("group_id"),
        employeeCode = obj.optNullableString("employee_code"),
        name = obj.optString("name", ""),
        address = obj.optNullableString("address"),
        phone = obj.optNullableString("phone"),
        email = obj.optNullableString("email"),
        position = obj.optNullableString("position"),
        division = obj.optNullableString("division"),
        rfid1 = obj.optNullableString("rfid1"),
        rfid2 = obj.optNullableString("rfid2"),
        photo = obj.optNullableString("photo"),
        isActive = obj.optIntFlex("is_active", 1)
    )

    fun parseTerminal(obj: JSONObject): Terminal = Terminal(
        id = obj.optIntFlex("id"),
        groupId = obj.optIntFlex("group_id"),
        hwid = obj.optString("hwid", ""),
        name = obj.optString("name", ""),
        location = obj.optNullableString("location"),
        ipAddress = obj.optNullableString("ip_address"),
        firmwareVer = obj.optNullableString("firmware_ver"),
        lastSeen = obj.optNullableString("last_seen"),
        isActive = obj.optIntFlex("is_active", 1)
    )

    fun parseAttendance(obj: JSONObject): Attendance = Attendance(
        id = obj.optIntFlex("id"),
        groupId = obj.optIntFlex("group_id"),
        memberId = obj.optIntFlex("member_id"),
        memberName = obj.optString("member_name", "-"),
        rfid = obj.optNullableString("rfid"),
        hwid = obj.optNullableString("hwid"),
        tapDate = obj.optString("tap_date", ""),
        tapTime = obj.optString("tap_time", ""),
        tapType = obj.optString("tap_type", "masuk"),
        status = obj.optString("status", "hadir")
    )

    fun parseAttendanceList(data: Any?): AttendanceList {
        val arr = extractArray(data, "attendance", "items")
        val list = buildList {
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { add(parseAttendance(it)) }
            }
        }
        val count = (data as? JSONObject)?.optIntFlex("count", list.size) ?: list.size
        return AttendanceList(count = count, attendance = list)
    }

    fun parseRekapData(data: Any?): RekapData {
        val obj = data as? JSONObject ?: JSONObject()
        val pObj = obj.optJSONObject("periode") ?: JSONObject()
        val periode = RekapPeriode(
            from = pObj.optString("from", ""),
            to = pObj.optString("to", ""),
            label = pObj.optString("label", "-"),
            periode = pObj.optString("periode", "bulanan")
        )
        val arr = obj.optJSONArray("rekap") ?: JSONArray()
        val rows = buildList {
            for (i in 0 until arr.length()) {
                val r = arr.optJSONObject(i) ?: continue
                add(
                    RekapRow(
                        id = r.optIntFlex("id"),
                        name = r.optString("name", "-"),
                        employeeCode = r.optNullableString("employee_code"),
                        division = r.optNullableString("division"),
                        position = r.optNullableString("position"),
                        jmlMasuk = r.optIntFlex("jml_masuk"),
                        jmlPulang = r.optIntFlex("jml_pulang"),
                        jmlHadir = r.optIntFlex("jml_hadir"),
                        jmlTelat = r.optIntFlex("jml_telat"),
                        jmlPulangCepat = r.optIntFlex("jml_pulang_cepat")
                    )
                )
            }
        }
        return RekapData(periode = periode, rekap = rows)
    }

    fun parseCardChange(obj: JSONObject): CardChange = CardChange(
        id = obj.optIntFlex("id"),
        groupId = obj.optIntFlex("group_id"),
        memberId = obj.optIntFlex("member_id"),
        memberName = obj.optNullableString("member_name"),
        slot = obj.optString("slot", "rfid1"),
        oldRfid = obj.optNullableString("old_rfid"),
        newRfid = obj.optString("new_rfid", ""),
        reason = obj.optString("reason", ""),
        changedBy = obj.optNullableInt("changed_by"),
        changedByName = obj.optNullableString("changed_by_name"),
        createdAt = obj.optNullableString("created_at")
    )

    fun parseLogEntry(obj: JSONObject): LogEntry {
        val detailRaw = if (obj.has("detail") && !obj.isNull("detail")) obj.opt("detail") else null
        val summary = when (detailRaw) {
            is JSONObject -> {
                val parts = mutableListOf<String>()
                val keys = detailRaw.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = detailRaw.opt(k)
                    if (v != null && v != JSONObject.NULL) {
                        parts.add("$k: $v")
                    }
                }
                parts.joinToString(" • ").takeIf { it.isNotBlank() }
            }
            is JSONArray -> detailRaw.toString()
            is String -> detailRaw.takeIf { it.isNotBlank() && it != "null" }
            else -> detailRaw?.toString()
        }
        return LogEntry(
            id = obj.optIntFlex("id"),
            userId = obj.optNullableInt("user_id"),
            username = obj.optNullableString("username"),
            groupId = obj.optNullableInt("group_id"),
            action = obj.optString("action", ""),
            entity = obj.optNullableString("entity"),
            entityId = obj.optNullableString("entity_id"),
            detailSummary = summary,
            ipAddress = obj.optNullableString("ip_address"),
            createdAt = obj.optNullableString("created_at")
        )
    }

    fun parseWaSettings(data: Any?): WaSettings {
        val obj = extractObject(data, "settings") ?: return WaSettings()
        return WaSettings(
            waEnabled = obj.optBoolFlex("wa_enabled", false),
            waTemplateMasuk = obj.optString("wa_template_masuk", ""),
            waTemplatePulang = obj.optString("wa_template_pulang", ""),
            waTemplateTerlambat = obj.optString("wa_template_terlambat", ""),
            fonnteTokenSet = obj.optBoolFlex("fonnte_token_set", false),
            fonnteTokenMasked = obj.optNullableString("fonnte_token_masked")
        )
    }

    fun parseTapResult(data: Any?): TapResult? {
        val obj = data as? JSONObject ?: return null
        return TapResult(
            nama = obj.optNullableString("nama"),
            jabatan = obj.optNullableString("jabatan"),
            divisi = obj.optNullableString("divisi"),
            jenis = obj.optNullableString("jenis"),
            status = obj.optNullableString("status"),
            statusLabel = obj.optNullableString("status_label"),
            tanggal = obj.optNullableString("tanggal"),
            jam = obj.optNullableString("jam"),
            group = obj.optNullableString("group")
        )
    }
}
