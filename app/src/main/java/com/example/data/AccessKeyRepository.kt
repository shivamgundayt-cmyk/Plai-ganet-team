package com.example.data

import com.example.model.AccessKeyRecordEntity
import com.example.model.AccessValidationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.security.SecureRandom
import java.util.concurrent.TimeUnit

class AccessKeyRepository(
    private val dao: PriyaDao,
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()
) {
    private val random = SecureRandom()
    private val charset = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    fun observeAccessKeys(): Flow<List<AccessKeyRecordEntity>> = dao.observeAccessKeys()

    /**
     * Validates an access key without any hardcoded keys in client code.
     * 1) If [remoteEndpointUrl] is configured, verifies via HTTPS JSON POST.
     * 2) Otherwise verifies against the dynamic subscription key registry in Room.
     */
    suspend fun validateAccessKey(
        rawKey: String,
        remoteEndpointUrl: String
    ): AccessValidationResult {
        val normalized = rawKey.trim().uppercase()
        if (normalized.isEmpty()) {
            return AccessValidationResult(
                isValid = false,
                statusTitle = "Empty Access Key",
                message = "Kripya apna Access Key enter karein ya GENERATE KEY par click karke purchase karein."
            )
        }

        if (remoteEndpointUrl.isNotBlank() &&
            (remoteEndpointUrl.startsWith("https://") || remoteEndpointUrl.startsWith("http://"))
        ) {
            return validateWithRemoteBackend(normalized, remoteEndpointUrl.trim())
        }

        val record = dao.findAccessKey(normalized)
            ?: return AccessValidationResult(
                isValid = false,
                statusTitle = "Wrong Access Key",
                message = "Wrong Access Key! Ye key valid nahi hai. GENERATE KEY par click karke official website se key purchase karein."
            )

        if (!record.active) {
            return AccessValidationResult(
                isValid = false,
                statusTitle = "Key Deactivated",
                message = "Ye Access Key deactivate ya revoke ho chuki hai. Nayi key generate ya renew karein."
            )
        }

        val now = System.currentTimeMillis()
        if (record.expiresAtMillis <= now) {
            return AccessValidationResult(
                isValid = false,
                statusTitle = "Access Key Expired",
                message = "Aapki ${record.planName} subscription expire ho chuki hai. Website se renew karein."
            )
        }

        return AccessValidationResult(
            isValid = true,
            statusTitle = "Access Granted",
            message = "Welcome back Shivam! ${record.planName} plan active hai.",
            planName = record.planName,
            expiresAtMillis = record.expiresAtMillis
        )
    }

    private suspend fun validateWithRemoteBackend(
        normalizedKey: String,
        endpointUrl: String
    ): AccessValidationResult = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().put("accessKey", normalizedKey).toString()
            val body = payload.toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(endpointUrl)
                .post(body)
                .build()

            httpClient.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext AccessValidationResult(
                        isValid = false,
                        statusTitle = "Wrong Access Key",
                        message = "Server verification failed (HTTP ${response.code}). Wrong or unauthorized Access Key."
                    )
                }
                val json = JSONObject(rawBody)
                val valid = json.optBoolean("valid", false)
                if (!valid) {
                    return@withContext AccessValidationResult(
                        isValid = false,
                        statusTitle = json.optString("title", "Wrong Access Key"),
                        message = json.optString(
                            "message",
                            "Wrong Access Key! Server par ye key active nahi mili."
                        )
                    )
                }
                AccessValidationResult(
                    isValid = true,
                    statusTitle = "Verified Online",
                    message = json.optString("message", "Subscription verified!"),
                    planName = json.optString("planName", "Pro"),
                    expiresAtMillis = json.optLong(
                        "expiresAtMillis",
                        System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000
                    )
                )
            }
        } catch (e: Exception) {
            AccessValidationResult(
                isValid = false,
                statusTitle = "Backend Unreachable",
                message = "Key server connect nahi ho paya: ${e.localizedMessage ?: "Network error"}"
            )
        }
    }

    suspend fun issueSubscriptionKey(
        planName: String,
        durationDays: Int,
        ownerName: String = "Shivam"
    ): AccessKeyRecordEntity {
        val code = buildString {
            append("PRIYA-")
            repeat(4) { append(charset[random.nextInt(charset.length)]) }
            append("-")
            repeat(4) { append(charset[random.nextInt(charset.length)]) }
        }
        val now = System.currentTimeMillis()
        val expiresAt = now + durationDays.toLong() * 24L * 60L * 60L * 1000L
        val record = AccessKeyRecordEntity(
            keyCode = code,
            planName = planName,
            ownerName = ownerName,
            active = true,
            expiresAtMillis = expiresAt,
            createdAtMillis = now
        )
        dao.upsertAccessKey(record)
        return record
    }

    suspend fun renewKey(keyCode: String, extraDays: Int) {
        val existing = dao.findAccessKey(keyCode) ?: return
        val baseTime = maxOf(System.currentTimeMillis(), existing.expiresAtMillis)
        val updated = existing.copy(
            active = true,
            expiresAtMillis = baseTime + extraDays.toLong() * 24L * 60L * 60L * 1000L
        )
        dao.upsertAccessKey(updated)
    }

    suspend fun toggleKeyActive(keyCode: String, active: Boolean) {
        dao.setAccessKeyActive(keyCode, active)
    }
}
