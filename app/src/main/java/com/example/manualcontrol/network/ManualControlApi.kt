package com.example.manualcontrol.network

import java.io.IOException
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

class ManualControlApi private constructor(
    private val baseUrl: HttpUrl,
    private val bearerToken: String,
    private val client: OkHttpClient
) {

    suspend fun sendManualSell(symbol: String): Result<Unit> =
        performRequest(
            pathSegment = "manual-sell",
            jsonBody = """
                {"symbol":"${symbol.uppercase(Locale.US)}","reason":"android-app","note":"Manual close from Android"}
            """.trimIndent()
        )

    suspend fun sendHaltAll(): Result<Unit> =
        performRequest(
            pathSegment = "halt",
            jsonBody = """{"reason":"Android app manual halt"}"""
        )

    private suspend fun performRequest(pathSegment: String, jsonBody: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val requestUrl = baseUrl.newBuilder()
                .addPathSegment(pathSegment)
                .build()

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = jsonBody.toRequestBody(mediaType)

            val request = Request.Builder()
                .url(requestUrl)
                .post(requestBody)
                .addHeader("Authorization", "Bearer $bearerToken")
                .addHeader("Content-Type", mediaType.toString())
                .build()

            try {
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        Result.success(Unit)
                    } else {
                        Result.failure(IOException(response.errorMessage()))
                    }
                }
            } catch (ex: Exception) {
                Result.failure(ex)
            }
        }

    private fun Response.errorMessage(): String =
        "HTTP ${code}: ${message}"

    companion object {
        fun fromBaseUrl(baseUrl: String, token: String): ManualControlApi {
            val sanitizedUrl = baseUrl.trim().trimEnd('/')
            require(sanitizedUrl.isNotEmpty()) { "fastapi_base_url boş olamaz" }
            require(token.isNotBlank()) { "fastapi_token boş olamaz" }

            val parsedUrl = sanitizedUrl.toHttpUrlOrNull()
                ?: throw IllegalArgumentException("Geçersiz FastAPI base URL: $sanitizedUrl")

            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }

            val httpClient = OkHttpClient.Builder()
                .addInterceptor(logging)
                .build()

            return ManualControlApi(parsedUrl, token.trim(), httpClient)
        }
    }
}
