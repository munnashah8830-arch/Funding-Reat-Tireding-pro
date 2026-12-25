package com.example.data.auth

import com.example.BuildConfig
import com.example.data.model.AccountStatus
import com.example.data.model.AuthProviderMode
import com.example.data.model.AuthSession
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.delay
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import java.util.concurrent.TimeUnit

interface AuthRepository {
    val providerMode: AuthProviderMode
    suspend fun signIn(email: String, password: String): Result<AuthSession>
    suspend fun register(displayName: String, email: String, password: String): Result<AuthSession>
    suspend fun signOut(session: AuthSession?)
    fun demoAccounts(): List<DemoCredentialHint> = emptyList()
}

data class DemoCredentialHint(
    val label: String,
    val email: String,
    val passwordPreview: String,
    val roleNote: String,
    val role: UserRole,
)

object AuthRepositoryProvider {
    fun create(): AuthRepository {
        val url = BuildConfig.SUPABASE_URL.trim()
        val anonKey = BuildConfig.SUPABASE_ANON_KEY.trim()
        return if (url.startsWith("https://") && anonKey.length >= 20) {
            SupabaseAuthRepository(baseUrl = url, anonKey = anonKey)
        } else {
            PrototypeAuthRepository()
        }
    }
}

/**
 * Production-ready Supabase Auth client.
 * Security notes:
 * - Uses only the public anon key (never service-role key).
 * - Admin privileges are strictly read from server-controlled `app_metadata.role`.
 */
class SupabaseAuthRepository(
    baseUrl: String,
    private val anonKey: String,
) : AuthRepository {
    override val providerMode: AuthProviderMode = AuthProviderMode.SUPABASE_LIVE

    private val api: SupabaseAuthApi by lazy {
        val normalizedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl(normalizedUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SupabaseAuthApi::class.java)
    }

    override suspend fun signIn(email: String, password: String): Result<AuthSession> {
        return runCatching {
            val cleanEmail = email.trim().lowercase()
            require(cleanEmail.contains("@")) { "Enter a valid email address." }
            require(password.length >= 6) { "Password must be at least 6 characters." }
            val resp = api.signInWithPassword(
                anonKey = anonKey,
                body = SupabaseAuthRequest(email = cleanEmail, password = password),
            )
            mapResponse(resp, fallbackEmail = cleanEmail)
        }
    }

    override suspend fun register(
        displayName: String,
        email: String,
        password: String,
    ): Result<AuthSession> {
        return runCatching {
            val cleanName = displayName.trim()
            val cleanEmail = email.trim().lowercase()
            require(cleanName.length >= 2) { "Enter your display name." }
            require(cleanEmail.contains("@")) { "Enter a valid email address." }
            require(password.length >= 8) { "Password must be at least 8 characters." }
            // Role is intentionally NOT sent from client; server assigns "trader" by default.
            val resp = api.signUp(
                anonKey = anonKey,
                body = SupabaseAuthRequest(
                    email = cleanEmail,
                    password = password,
                    data = mapOf("display_name" to cleanName),
                ),
            )
            mapResponse(resp, fallbackEmail = cleanEmail)
        }
    }

    override suspend fun signOut(session: AuthSession?) {
        val token = session?.accessTokenPreview ?: return
        runCatching { api.signOut(anonKey = anonKey, bearerToken = "Bearer $token") }
    }

    private fun mapResponse(resp: SupabaseAuthResponse, fallbackEmail: String): AuthSession {
        val userDto = resp.user ?: throw IllegalStateException("Supabase returned empty user profile.")
        val roleClaim = userDto.appMetadata?.get("role")?.toString()?.lowercase()
        val serverRole = if (roleClaim == "admin") UserRole.ADMIN else UserRole.TRADER
        val displayName = userDto.userMetadata?.get("display_name")?.toString()?.takeIf { it.isNotBlank() }
            ?: fallbackEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
        val profile = UserProfile(
            id = userDto.id.ifBlank { UUID.randomUUID().toString() },
            email = userDto.email ?: fallbackEmail,
            displayName = displayName,
            role = serverRole,
            status = AccountStatus.ACTIVE,
        )
        return AuthSession(
            user = profile,
            providerMode = providerMode,
            accessTokenPreview = resp.accessToken.orEmpty().take(18),
        )
    }
}

/**
 * In-memory prototype authentication used when SUPABASE_URL / SUPABASE_ANON_KEY are not yet set.
 * Passwords are stored strictly as salted SHA-256 hashes in memory.
 * Admin role is pre-seeded only as a simulated server-assigned account and cannot be self-assigned on registration.
 */
class PrototypeAuthRepository : AuthRepository {
    override val providerMode: AuthProviderMode = AuthProviderMode.PROTOTYPE_LOCAL

    private data class LocalAccountRecord(
        val profile: UserProfile,
        val saltHex: String,
        val passwordHash: String,
    )

    private val accounts = mutableMapOf<String, LocalAccountRecord>()

    init {
        seedAccount(
            id = "usr_trader_001",
            email = "trader@fundingtrader.demo",
            displayName = "Aarav Mehta",
            role = UserRole.TRADER,
            demoSecret = "TraderDemo#2026",
        )
        seedAccount(
            id = "usr_admin_001",
            email = "admin@fundingtrader.demo",
            displayName = "Elena Vance (Admin)",
            role = UserRole.ADMIN,
            demoSecret = "AdminDemo#2026",
        )
    }

    private fun seedAccount(
        id: String,
        email: String,
        displayName: String,
        role: UserRole,
        demoSecret: String,
    ) {
        val salt = generateSaltHex()
        accounts[email] = LocalAccountRecord(
            profile = UserProfile(
                id = id,
                email = email,
                displayName = displayName,
                role = role,
                status = AccountStatus.ACTIVE,
            ),
            saltHex = salt,
            passwordHash = hashPassword(salt, demoSecret),
        )
    }

    override fun demoAccounts(): List<DemoCredentialHint> = listOf(
        DemoCredentialHint(
            label = "Trader Demo",
            email = "trader@fundingtrader.demo",
            passwordPreview = "TraderDemo#2026",
            roleNote = "Standard trader permissions",
            role = UserRole.TRADER,
        ),
        DemoCredentialHint(
            label = "Admin Demo",
            email = "admin@fundingtrader.demo",
            passwordPreview = "AdminDemo#2026",
            roleNote = "Simulated server-assigned admin role",
            role = UserRole.ADMIN,
        ),
    )

    override suspend fun signIn(email: String, password: String): Result<AuthSession> {
        delay(260)
        return runCatching {
            val cleanEmail = email.trim().lowercase()
            require(cleanEmail.contains("@") && cleanEmail.contains(".")) {
                "Enter a valid email address."
            }
            require(password.length >= 6) {
                "Password must be at least 6 characters."
            }
            val record = accounts[cleanEmail]
                ?: throw IllegalArgumentException("No prototype account found for $cleanEmail. Try Register or a Demo shortcut.")
            val computed = hashPassword(record.saltHex, password)
            if (!MessageDigest.isEqual(computed.toByteArray(), record.passwordHash.toByteArray())) {
                throw IllegalArgumentException("Incorrect password. Use the demo credentials or register a new account.")
            }
            if (record.profile.status == AccountStatus.SUSPENDED) {
                throw IllegalStateException("This account is suspended by an administrator.")
            }
            AuthSession(
                user = record.profile,
                providerMode = providerMode,
                accessTokenPreview = "proto_jwt_${UUID.randomUUID().toString().take(10)}",
            )
        }
    }

    override suspend fun register(
        displayName: String,
        email: String,
        password: String,
    ): Result<AuthSession> {
        delay(320)
        return runCatching {
            val cleanName = displayName.trim()
            val cleanEmail = email.trim().lowercase()
            require(cleanName.length >= 2) { "Display name must be at least 2 characters." }
            require(cleanEmail.contains("@") && cleanEmail.contains(".")) { "Enter a valid email address." }
            require(password.length >= 8) { "Password must be at least 8 characters." }
            if (accounts.containsKey(cleanEmail)) {
                throw IllegalStateException("An account with this email already exists.")
            }
            val salt = generateSaltHex()
            // Security invariant: self-registration ALWAYS assigns TRADER role.
            val newProfile = UserProfile(
                id = "usr_${UUID.randomUUID().toString().take(8)}",
                email = cleanEmail,
                displayName = cleanName,
                role = UserRole.TRADER,
                status = AccountStatus.ACTIVE,
            )
            accounts[cleanEmail] = LocalAccountRecord(
                profile = newProfile,
                saltHex = salt,
                passwordHash = hashPassword(salt, password),
            )
            AuthSession(
                user = newProfile,
                providerMode = providerMode,
                accessTokenPreview = "proto_jwt_${UUID.randomUUID().toString().take(10)}",
            )
        }
    }

    override suspend fun signOut(session: AuthSession?) {
        delay(120)
    }

    private fun generateSaltHex(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun hashPassword(saltHex: String, password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$saltHex:$password".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
