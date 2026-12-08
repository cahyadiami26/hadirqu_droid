package com.example.data.remote

import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit service interface for HadirQu REST API v1.
 * Uses Response<ResponseBody> so error envelopes (401/403/404/409/422/429/5xx) and
 * both wrapped/unwrapped data arrays are parsed safely with zero Moshi reflection issues.
 */
interface HadirQuApi {

    // ---------- Public ----------
    @GET("ping")
    suspend fun ping(): Response<ResponseBody>

    // ---------- Auth ----------
    @POST("auth/login")
    suspend fun login(@Body body: RequestBody): Response<ResponseBody>

    @POST("auth/logout")
    suspend fun logout(): Response<ResponseBody>

    @GET("auth/profile")
    suspend fun profile(): Response<ResponseBody>

    // ---------- Groups ----------
    @GET("groups")
    suspend fun getGroups(): Response<ResponseBody>

    @GET("groups/{id}")
    suspend fun getGroup(@Path("id") id: Int): Response<ResponseBody>

    @POST("groups")
    suspend fun createGroup(@Body body: RequestBody): Response<ResponseBody>

    @PUT("groups/{id}")
    suspend fun updateGroup(@Path("id") id: Int, @Body body: RequestBody): Response<ResponseBody>

    @DELETE("groups/{id}")
    suspend fun deleteGroup(@Path("id") id: Int): Response<ResponseBody>

    // ---------- Admins (superadmin only) ----------
    @GET("admins")
    suspend fun getAdmins(): Response<ResponseBody>

    @GET("admins/{id}")
    suspend fun getAdmin(@Path("id") id: Int): Response<ResponseBody>

    @POST("admins")
    suspend fun createAdmin(@Body body: RequestBody): Response<ResponseBody>

    @PUT("admins/{id}")
    suspend fun updateAdmin(@Path("id") id: Int, @Body body: RequestBody): Response<ResponseBody>

    @DELETE("admins/{id}")
    suspend fun deleteAdmin(@Path("id") id: Int): Response<ResponseBody>

    // ---------- Members ----------
    @GET("members")
    suspend fun getMembers(
        @Query("q") q: String? = null,
        @Query("is_active") isActive: Int? = null,
        @Query("group_id") groupId: Int? = null
    ): Response<ResponseBody>

    @GET("members/{id}")
    suspend fun getMember(@Path("id") id: Int): Response<ResponseBody>

    @POST("members")
    suspend fun createMember(@Body body: RequestBody): Response<ResponseBody>

    @PUT("members/{id}")
    suspend fun updateMember(@Path("id") id: Int, @Body body: RequestBody): Response<ResponseBody>

    @DELETE("members/{id}")
    suspend fun deleteMember(@Path("id") id: Int): Response<ResponseBody>

    // ---------- Terminals ----------
    @GET("terminals")
    suspend fun getTerminals(
        @Query("group_id") groupId: Int? = null
    ): Response<ResponseBody>

    @GET("terminals/{id}")
    suspend fun getTerminal(@Path("id") id: Int): Response<ResponseBody>

    @POST("terminals")
    suspend fun createTerminal(@Body body: RequestBody): Response<ResponseBody>

    @PUT("terminals/{id}")
    suspend fun updateTerminal(@Path("id") id: Int, @Body body: RequestBody): Response<ResponseBody>

    @DELETE("terminals/{id}")
    suspend fun deleteTerminal(@Path("id") id: Int): Response<ResponseBody>

    // ---------- Attendance & Rekap ----------
    @GET("attendance")
    suspend fun getAttendance(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("member_id") memberId: Int? = null,
        @Query("group_id") groupId: Int? = null,
        @Query("limit") limit: Int? = null
    ): Response<ResponseBody>

    @GET("attendance/rekap")
    suspend fun getRekap(
        @Query("periode") periode: String? = null,
        @Query("tanggal") tanggal: String? = null,
        @Query("bulan") bulan: String? = null,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("group_id") groupId: Int? = null
    ): Response<ResponseBody>

    // ---------- Card Changes ----------
    @GET("card-changes")
    suspend fun getCardChanges(
        @Query("member_id") memberId: Int? = null,
        @Query("group_id") groupId: Int? = null,
        @Query("limit") limit: Int? = null
    ): Response<ResponseBody>

    @POST("card-changes")
    suspend fun createCardChange(@Body body: RequestBody): Response<ResponseBody>

    // ---------- Activity Logs ----------
    @GET("logs")
    suspend fun getLogs(
        @Query("action") action: String? = null,
        @Query("group_id") groupId: Int? = null,
        @Query("limit") limit: Int? = null
    ): Response<ResponseBody>

    // ---------- WhatsApp Settings ----------
    @GET("settings/wa")
    suspend fun getWaSettings(
        @Query("group_id") groupId: Int? = null
    ): Response<ResponseBody>

    @PUT("settings/wa")
    suspend fun updateWaSettings(
        @Query("group_id") groupId: Int? = null,
        @Body body: RequestBody
    ): Response<ResponseBody>

    // ---------- Terminal Presensi (no Bearer token) ----------
    @POST("terminal/presensi")
    suspend fun tapPresensi(@Body body: RequestBody): Response<ResponseBody>
}
