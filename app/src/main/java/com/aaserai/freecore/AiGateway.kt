package com.aaserai.freecore

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class AiGateway(private val keys: SecureKeyStore) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .callTimeout(100, TimeUnit.SECONDS)
        .build()

    suspend fun reply(prompt: String, provider: AiProvider): String = withContext(Dispatchers.IO) {
        val key = keys.get(provider)
        require(key.isNotBlank()) { "أضف مفتاح API من زر المفاتيح أولاً." }
        when (provider) {
            AiProvider.GROQ -> openAiCompatible(prompt, key, "https://api.groq.com/openai/v1/chat/completions", "llama-3.3-70b-versatile")
            AiProvider.OPENROUTER -> openAiCompatible(prompt, key, "https://openrouter.ai/api/v1/chat/completions", "meta-llama/llama-3.3-70b-instruct:free")
            AiProvider.GEMINI -> gemini(prompt, key)
        }
    }

    private fun openAiCompatible(prompt: String, key: String, endpoint: String, model: String): String {
        val body = JSONObject().put("model", model).put("messages", JSONArray()
            .put(JSONObject().put("role", "system").put("content", "أنت AASER AI، مساعد عربي دقيق ومفيد. أجب بلغة المستخدم."))
            .put(JSONObject().put("role", "user").put("content", prompt)))
            .put("temperature", 0.65).put("stream", false)
        val request = Request.Builder().url(endpoint).header("Authorization", "Bearer $key")
            .header("Content-Type", "application/json")
            .post(body.toString().toRequestBody("application/json".toMediaType())).build()
        client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) error("HTTP ${response.code}: ${extractError(raw)}")
            return JSONObject(raw).getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
        }
    }

    private fun gemini(prompt: String, key: String): String {
        val body = JSONObject().put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", "أنت AASER AI، مساعد عربي دقيق ومفيد. أجب بلغة المستخدم."))))
            .put("contents", JSONArray().put(JSONObject().put("role", "user").put("parts", JSONArray().put(JSONObject().put("text", prompt)))))
        val request = Request.Builder().url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent")
            .header("x-goog-api-key", key).header("Content-Type", "application/json")
            .post(body.toString().toRequestBody("application/json".toMediaType())).build()
        client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) error("HTTP ${response.code}: ${extractError(raw)}")
            return JSONObject(raw).getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text")
        }
    }

    private fun extractError(raw: String): String = runCatching {
        JSONObject(raw).optJSONObject("error")?.optString("message")
    }.getOrNull()?.takeIf { !it.isNullOrBlank() } ?: raw.take(240)
}
