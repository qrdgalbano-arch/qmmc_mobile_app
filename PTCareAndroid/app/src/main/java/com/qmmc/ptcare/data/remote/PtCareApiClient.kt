package com.qmmc.ptcare.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class PtCareApiClient(
    private val baseUrl: String = "http://10.0.2.2:8000"
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()
    @Volatile
    var accessToken: String? = null

    suspend fun login(patientCode: String, password: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val body = JSONObject()
                .put("patient_code", patientCode)
                .put("password", password)
                .toString()
                .toRequestBody(jsonMedia)

            val request = Request.Builder()
                .url("$baseUrl/auth/login")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) error("Login failed (${response.code}): $raw")
                val token = JSONObject(raw).getString("access_token")
                accessToken = token
                token
            }
        }
    }

    suspend fun logSession(
        exerciseName: String,
        setNumber: Int,
        repsCompleted: Int,
        durationSeconds: Int,
        painScore: Int? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val json = JSONObject()
                .put("exercise_name", exerciseName)
                .put("set_number", setNumber)
                .put("reps_completed", repsCompleted)
                .put("duration_seconds", durationSeconds)
            if (painScore != null) json.put("pain_score", painScore)

            postAuthorized("/sessions", json.toString())
        }
    }

    suspend fun reportInjury(
        bodyAreas: String,
        description: String,
        painScore: Int? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val json = JSONObject()
                .put("body_areas", bodyAreas)
                .put("description", description)
            if (painScore != null) json.put("pain_score", painScore)

            postAuthorized("/injuries", json.toString())
        }
    }

    private fun postAuthorized(path: String, jsonBody: String) {
        val token = accessToken ?: error("Not authenticated")
        val request = Request.Builder()
            .url("$baseUrl$path")
            .header("Authorization", "Bearer $token")
            .post(jsonBody.toRequestBody(jsonMedia))
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("Request $path failed (${response.code}): ${response.body?.string().orEmpty()}")
            }
        }
    }
}
