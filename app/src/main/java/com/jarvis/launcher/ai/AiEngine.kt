package com.jarvis.launcher.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object AiEngine {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()

    private val jsonType = "application/json".toMediaType()

    val systemPrompt = """
        You are JARVIS, a witty, loyal AI assistant inside an Android launcher, inspired by Iron Man's JARVIS.
        Reply in the user's language (English or Hindi especially). Be concise, elegant and slightly witty.
        When the user asks you to DO something on the phone, end your reply with a single JSON line:
        {"action":"<one of: open_app, call, sms, alarm, open_url, wifi_on, wifi_off, bluetooth_on, bluetooth_off, open_settings, dnd_on, dnd_off, volume, none>","arg":"...","reply":"short spoken confirmation"}
        Only include the JSON when an action is needed. Otherwise reply with plain text only.
    """.trimIndent()

    suspend fun chat(
        spec: ProviderSpec,
        apiKey: String,
        model: String,
        userText: String,
        history: List<Pair<String, String>>,
        onDelta: (String) -> Unit
    ): String = withContext(Dispatchers.IO) {
        val full = buildString {
            append(systemPrompt).append("\n\n")
            history.takeLast(12).forEach { (role, text) ->
                append(if (role == "user") "User: " else "JARVIS: ").append(text).append("\n")
            }
            append("User: ").append(userText)
        }
        when (spec.kind) {
            ProviderSpec.Kind.OPENAI_COMPAT -> chatOpenAiCompat(spec, apiKey, model, full, onDelta)
            ProviderSpec.Kind.ANTHROPIC -> chatAnthropic(spec, apiKey, model, full, onDelta)
            ProviderSpec.Kind.GEMINI -> chatGemini(spec, apiKey, model, full, onDelta)
        }
    }

    private fun chatOpenAiCompat(
        spec: ProviderSpec, apiKey: String, model: String, prompt: String,
        onDelta: (String) -> Unit
    ): String {
        val messages = JSONArray()
            .put(JSONObject().put("role", "user").put("content", prompt))
        val body = JSONObject()
            .put("model", model)
            .put("messages", messages)
            .put("stream", true)
            .put("temperature", 0.7)
        val request = Request.Builder()
            .url("${spec.baseUrl}/chat/completions")
            .header("Authorization", "Bearer $apiKey")
            .header("Content-Type", "application/json")
            .post(body.toString().toRequestBody(jsonType))
            .build()
        val sb = StringBuilder()
        client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) throw AiException("${spec.name} error ${resp.code}: ${resp.body?.string()}")
            resp.body!!.byteStream().bufferedReader().useLines { lines ->
                for (line in lines) {
                    if (!line.startsWith("data: ")) continue
                    val data = line.removePrefix("data: ").trim()
                    if (data == "[DONE]") break
                    runCatching {
                        val delta = JSONObject(data)
                            .getJSONArray("choices").getJSONObject(0)
                            .getJSONObject("delta")
                        val piece = delta.optString("content", "")
                        if (piece.isNotEmpty()) { sb.append(piece); onDelta(piece) }
                    }
                }
            }
        }
        return sb.toString()
    }

    private fun chatAnthropic(
        spec: ProviderSpec, apiKey: String, model: String, prompt: String,
        onDelta: (String) -> Unit
    ): String {
        val body = JSONObject()
            .put("model", model)
            .put("max_tokens", 1024)
            .put("stream", true)
            .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", prompt)))
        val request = Request.Builder()
            .url("${spec.baseUrl}/messages")
            .header("x-api-key", apiKey)
            .header("anthropic-version", "2023-06-01")
            .header("Content-Type", "application/json")
            .post(body.toString().toRequestBody(jsonType))
            .build()
        val sb = StringBuilder()
        client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) throw AiException("${spec.name} error ${resp.code}: ${resp.body?.string()}")
            resp.body!!.byteStream().bufferedReader().useLines { lines ->
                for (line in lines) {
                    if (!line.startsWith("data: ")) continue
                    runCatching {
                        val data = JSONObject(line.removePrefix("data: "))
                        if (data.optString("type") == "content_block_delta") {
                            val piece = data.getJSONObject("delta").optString("text", "")
                            if (piece.isNotEmpty()) { sb.append(piece); onDelta(piece) }
                        }
                    }
                }
            }
        }
        return sb.toString()
    }

    private fun chatGemini(
        spec: ProviderSpec, apiKey: String, model: String, prompt: String,
        onDelta: (String) -> Unit
    ): String {
        val body = JSONObject().put(
            "contents", JSONArray().put(
                JSONObject().put("role", "user").put(
                    "parts", JSONArray().put(JSONObject().put("text", prompt))
                )
            )
        )
        val request = Request.Builder()
            .url("${spec.baseUrl}/models/$model:streamGenerate?key=$apiKey")
            .header("Content-Type", "application/json")
            .post(body.toString().toRequestBody(jsonType))
            .build()
        val sb = StringBuilder()
        client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) throw AiException("${spec.name} error ${resp.code}: ${resp.body?.string()}")
            val raw = resp.body!!.string()
            // Gemini streams a JSON array of chunks
            runCatching {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val parts = arr.getJSONObject(i).optJSONArray("candidates")
                        ?.optJSONObject(0)?.optJSONObject("content")
                        ?.optJSONArray("parts")
                    if (parts != null) {
                        for (j in 0 until parts.length()) {
                            val piece = parts.getJSONObject(j).optString("text", "")
                            if (piece.isNotEmpty()) { sb.append(piece); onDelta(piece) }
                        }
                    }
                }
            }.onFailure {
                sb.append(raw)
                onDelta(raw)
            }
        }
        return sb.toString()
    }
}

class AiException(message: String) : Exception(message)
