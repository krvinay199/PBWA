package com.pbwa.app.platform

/**
 * Lightweight zero-dependency HTTP response wrapper for communicating with
 * the local debug mock server (and swappable for Ktor / Firebase / Supabase later).
 */
data class HttpResult(
    val statusCode: Int,
    val body: String,
    val error: String? = null
) {
    val isSuccess: Boolean get() = statusCode in 200..299 && error == null
}

/**
 * Default base URL of the local PBWA debug mock server:
 * - Android emulator routes host loopback via `http://10.0.2.2:8080`
 * - iOS simulator shares host loopback via `http://127.0.0.1:8080`
 */
expect val defaultMockServerBaseUrl: String

expect suspend fun httpRequest(
    method: String,
    url: String,
    jsonBody: String? = null,
    timeoutMs: Int = 4_000
): HttpResult
