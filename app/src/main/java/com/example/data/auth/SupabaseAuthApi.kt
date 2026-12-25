package com.example.data.auth

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

/**
 * Retrofit contract for Supabase GoTrue REST authentication endpoints.
 * Connect a live Supabase project by setting SUPABASE_URL and SUPABASE_ANON_KEY
 * via AI Studio Secrets / environment config (never hardcode service-role keys).
 */
interface SupabaseAuthApi {
    @POST("auth/v1/signup")
    suspend fun signUp(
        @Header("apikey") anonKey: String,
        @Body body: SupabaseAuthRequest,
    ): SupabaseAuthResponse

    @POST("auth/v1/token?grant_type=password")
    suspend fun signInWithPassword(
        @Header("apikey") anonKey: String,
        @Body body: SupabaseAuthRequest,
    ): SupabaseAuthResponse

    @POST("auth/v1/logout")
    suspend fun signOut(
        @Header("apikey") anonKey: String,
        @Header("Authorization") bearerToken: String,
    )
}

@JsonClass(generateAdapter = true)
data class SupabaseAuthRequest(
    val email: String,
    val password: String,
    val data: Map<String, String>? = null,
)

@JsonClass(generateAdapter = true)
data class SupabaseAuthResponse(
    @Json(name = "access_token") val accessToken: String? = null,
    @Json(name = "token_type") val tokenType: String? = null,
    val user: SupabaseUserDto? = null,
)

@JsonClass(generateAdapter = true)
data class SupabaseUserDto(
    val id: String = "",
    val email: String? = null,
    @Json(name = "user_metadata") val userMetadata: Map<String, Any?>? = null,
    /** Server-controlled claims only; users cannot modify app_metadata from client SDK. */
    @Json(name = "app_metadata") val appMetadata: Map<String, Any?>? = null,
)
