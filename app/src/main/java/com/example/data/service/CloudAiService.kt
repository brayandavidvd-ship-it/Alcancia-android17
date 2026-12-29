package com.example.data.service

import com.example.data.security.AiProvider
import com.example.data.security.AppPreferences
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.net.ConnectException
import java.net.InetAddress
import java.net.URI
import java.net.UnknownHostException
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Multi-API cloud AI client supporting OpenAI-compatible endpoints and OpenRouter
 * via existing OkHttp dependency (100% FLOSS/F-Droid compatible).
 * Enforces HTTPS-only validation blocking loopback, private, and link-local hosts.
 */
object CloudAiService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    /**
     * Validates that a custom endpoint URL uses HTTPS and does not point to
     * loopback, private RFC1918, or link-local metadata addresses.
     */
    fun validateCustomEndpointUrl(rawUrl: String): Result<String> {
        val trimmed = rawUrl.trim().trimEnd('/')
        if (trimmed.isEmpty()) {
            return Result.failure(Exception("Ingresa una URL base HTTPS válida."))
        }
        val uri = try {
            URI(trimmed)
        } catch (_: Exception) {
            return Result.failure(Exception("La URL del servidor no es válida."))
        }
        val scheme = uri.scheme?.lowercase(Locale.ROOT)
        if (scheme != "https") {
            return Result.failure(Exception("Por seguridad, solo se permiten endpoints HTTPS."))
        }
        val host = uri.host?.lowercase(Locale.ROOT)
            ?: return Result.failure(Exception("La URL no contiene un dominio válido."))

        if (host == "localhost" || host.endsWith(".local") || host == "0.0.0.0") {
            return Result.failure(Exception("No se permiten direcciones locales o internas."))
        }

        // Reject literal private/loopback/link-local IPs
        val isIpLiteral = host.matches(Regex("^\\d{1,3}(\\.\\d{1,3}){3}$")) || host.contains(":")
        if (isIpLiteral) {
            try {
                val addr = InetAddress.getByName(host)
                if (addr.isLoopbackAddress || addr.isSiteLocalAddress || addr.isLinkLocalAddress || addr.isAnyLocalAddress) {
                    return Result.failure(Exception("No se permiten direcciones IP privadas o locales."))
                }
            } catch (_: Exception) {
                return Result.failure(Exception("Dirección IP inválida."))
            }
        }
        return Result.success(trimmed)
    }

    private fun resolveChatCompletionsUrl(provider: AiProvider, customBaseUrl: String): Result<String> {
        val base = when (provider) {
            AiProvider.OPENROUTER -> AppPreferences.OPENROUTER_BASE_URL
            AiProvider.OPENAI_COMPATIBLE -> {
                val validated = validateCustomEndpointUrl(customBaseUrl)
                if (validated.isFailure) return validated
                validated.getOrThrow()
            }
            AiProvider.GEMINI -> return Result.failure(Exception("Usa GeminiService para Gemini."))
        }
        return Result.success(
            if (base.endsWith("/chat/completions")) base else "$base/chat/completions"
        )
    }

    suspend fun testConnection(
        provider: AiProvider,
        apiKey: String,
        model: String,
        customBaseUrl: String = AppPreferences.DEFAULT_OPENAI_BASE_URL
    ): Result<String> = withContext(Dispatchers.IO) {
        if (provider == AiProvider.GEMINI) {
            return@withContext GeminiService.testConnection(apiKey, model)
        }
        if (apiKey.isBlank()) {
            return@withContext Result.failure(Exception("Clave de API inválida o no configurada."))
        }
        val urlResult = resolveChatCompletionsUrl(provider, customBaseUrl)
        if (urlResult.isFailure) return@withContext urlResult
        val url = urlResult.getOrThrow()
        val cleanModel = model.trim().ifEmpty {
            if (provider == AiProvider.OPENROUTER) AppPreferences.DEFAULT_OPENROUTER_MODEL
            else AppPreferences.DEFAULT_OPENAI_MODEL
        }

        val bodyJson = JSONObject().apply {
            put("model", cleanModel)
            put("stream", false)
            put("max_tokens", 16)
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", "Responde solo con la palabra: OK")
                })
            })
        }

        val requestBuilder = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer ${apiKey.trim()}")
            .addHeader("Content-Type", "application/json")
            .post(bodyJson.toString().toRequestBody(JSON_MEDIA_TYPE))

        if (provider == AiProvider.OPENROUTER) {
            requestBuilder.addHeader("X-Title", "Alcancia Android")
        }

        try {
            client.newCall(requestBuilder.build()).execute().use { response ->
                val responseBody = response.body?.string().orEmpty()
                when {
                    response.isSuccessful -> {
                        Result.success("Conexión exitosa con ${provider.displayName} ($cleanModel)")
                    }
                    response.code == 401 || response.code == 403 -> {
                        Result.failure(Exception("Clave de API inválida o sin permisos."))
                    }
                    response.code == 429 -> {
                        Result.failure(Exception("Límite de solicitudes alcanzado. Intenta más tarde."))
                    }
                    else -> {
                        val msg = extractOpenAiError(responseBody, response.code)
                        Result.failure(Exception("Error del servidor (${response.code}): $msg"))
                    }
                }
            }
        } catch (_: UnknownHostException) {
            Result.failure(Exception("No hay conexión a internet o dominio inválido."))
        } catch (_: ConnectException) {
            Result.failure(Exception("No se pudo conectar con el servidor."))
        } catch (_: IOException) {
            Result.failure(Exception("Tiempo de espera agotado o fallo de red."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Error desconocido"))
        }
    }

    /**
     * Streams a chat completion from OpenAI-compatible or OpenRouter endpoints using SSE.
     * Falls back cleanly to standard JSON if the server returns non-streaming JSON.
     */
    suspend fun generateChatStream(
        provider: AiProvider,
        apiKey: String,
        model: String,
        currencySymbol: String,
        history: List<GeminiMessage>,
        customBaseUrl: String = AppPreferences.DEFAULT_OPENAI_BASE_URL,
        extraContextInstruction: String? = null,
        onTextChunk: suspend (String) -> Unit
    ): GeminiTurnResult = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext GeminiTurnResult.Error("Clave de API inválida o no configurada.")
        }
        val urlResult = resolveChatCompletionsUrl(provider, customBaseUrl)
        if (urlResult.isFailure) {
            return@withContext GeminiTurnResult.Error(urlResult.exceptionOrNull()?.message ?: "Endpoint inválido.")
        }
        val url = urlResult.getOrThrow()
        val cleanModel = model.trim().ifEmpty {
            if (provider == AiProvider.OPENROUTER) AppPreferences.DEFAULT_OPENROUTER_MODEL
            else AppPreferences.DEFAULT_OPENAI_MODEL
        }

        val messagesArray = JSONArray().apply {
            put(JSONObject().apply {
                put("role", "system")
                put("content", GeminiService.buildStrictSystemInstructionText(currencySymbol, extraContextInstruction))
            })
            for (msg in history) {
                val role = if (msg.role == "model") "assistant" else "user"
                val textBuilder = StringBuilder()
                for (part in msg.parts) {
                    val t = part.optString("text", "")
                    if (t.isNotBlank()) {
                        if (textBuilder.isNotEmpty()) textBuilder.append("\n")
                        textBuilder.append(t)
                    } else if (part.has("functionResponse")) {
                        val resp = part.optJSONObject("functionResponse")?.optJSONObject("response")?.toString().orEmpty()
                        if (resp.isNotBlank()) {
                            if (textBuilder.isNotEmpty()) textBuilder.append("\n")
                            textBuilder.append("Datos devueltos por la app: $resp")
                        }
                    }
                }
                val content = textBuilder.toString().trim()
                if (content.isNotEmpty()) {
                    put(JSONObject().apply {
                        put("role", role)
                        put("content", content)
                    })
                }
            }
        }

        val bodyJson = JSONObject().apply {
            put("model", cleanModel)
            put("stream", true)
            put("temperature", 0.2)
            put("messages", messagesArray)
        }

        val requestBuilder = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer ${apiKey.trim()}")
            .addHeader("Accept", "text/event-stream, application/json")
            .addHeader("Content-Type", "application/json")
            .post(bodyJson.toString().toRequestBody(JSON_MEDIA_TYPE))

        if (provider == AiProvider.OPENROUTER) {
            requestBuilder.addHeader("X-Title", "Alcancia Android")
        }

        try {
            client.newCall(requestBuilder.build()).execute().use { response ->
                val contentType = response.header("Content-Type").orEmpty()
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string().orEmpty()
                    val msg = when (response.code) {
                        401, 403 -> "Clave de API inválida o sin permisos."
                        429 -> "Límite de solicitudes alcanzado. Intenta más tarde."
                        else -> "Error del servidor (${response.code}): ${extractOpenAiError(errorBody, response.code)}"
                    }
                    return@withContext GeminiTurnResult.Error(
                        message = msg,
                        technicalDetail = "HTTP ${response.code}: $errorBody",
                        statusCode = response.code
                    )
                }

                val body = response.body ?: return@withContext GeminiTurnResult.Error("Respuesta vacía del servidor.")
                if (contentType.contains("event-stream", ignoreCase = true)) {
                    val fullText = StringBuilder()
                    BufferedReader(InputStreamReader(body.byteStream(), Charsets.UTF_8)).use { reader ->
                        var line: String?
                        while (reader.readLine().also { line = it } != null) {
                            currentCoroutineContext().ensureActive()
                            val trimmedLine = line!!.trim()
                            if (!trimmedLine.startsWith("data:")) continue
                            val dataPayload = trimmedLine.removePrefix("data:").trim()
                            if (dataPayload == "[DONE]" || dataPayload.isEmpty()) continue
                            try {
                                val json = JSONObject(dataPayload)
                                val delta = json.optJSONArray("choices")
                                    ?.optJSONObject(0)
                                    ?.optJSONObject("delta")
                                    ?.optString("content", "")
                                    .orEmpty()
                                if (delta.isNotEmpty()) {
                                    fullText.append(delta)
                                    onTextChunk(delta)
                                }
                            } catch (_: Exception) {
                                // Ignore malformed SSE keep-alive chunks
                            }
                        }
                    }
                    val finalText = fullText.toString().ifEmpty { "No recibí respuesta del modelo." }
                    GeminiTurnResult.TextResponse(
                        text = finalText,
                        rawModelParts = listOf(JSONObject().put("text", finalText))
                    )
                } else {
                    val responseBody = body.string()
                    val json = JSONObject(responseBody)
                    val content = json.optJSONArray("choices")
                        ?.optJSONObject(0)
                        ?.optJSONObject("message")
                        ?.optString("content", "")
                        .orEmpty()
                        .ifEmpty { "No recibí respuesta del modelo." }
                    onTextChunk(content)
                    GeminiTurnResult.TextResponse(
                        text = content,
                        rawModelParts = listOf(JSONObject().put("text", content))
                    )
                }
            }
        } catch (_: UnknownHostException) {
            GeminiTurnResult.Error("No hay conexión a internet. Revisa tu conexión.", statusCode = -1)
        } catch (_: ConnectException) {
            GeminiTurnResult.Error("No se pudo conectar con el servidor.", statusCode = -1)
        } catch (_: IOException) {
            GeminiTurnResult.Error("Tiempo de espera agotado o fallo de conexión.", statusCode = -2)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            GeminiTurnResult.Error(e.message ?: "Error al procesar la solicitud.", statusCode = -3)
        }
    }

    private fun extractOpenAiError(responseBody: String, code: Int): String = try {
        val json = JSONObject(responseBody)
        json.optJSONObject("error")?.optString("message")?.takeIf { it.isNotBlank() } ?: "Error $code"
    } catch (_: Exception) {
        "Error $code"
    }
}
