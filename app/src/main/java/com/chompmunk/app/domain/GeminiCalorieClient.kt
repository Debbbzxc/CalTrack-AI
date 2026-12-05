package com.chompmunk.app.domain

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

data class ParsedFoodItem(
    val id: Long,
    val name: String,
    val portion: String,
    val calories: Int
)

class GeminiCalorieClient {
    suspend fun estimateCalories(
        prompt: String,
        apiKey: String,
        model: String = DEFAULT_MODEL
    ): Result<List<ParsedFoodItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val trimmedKey = apiKey.trim()
                require(trimmedKey.isNotEmpty()) {
                    "Add your Gemini API key in Settings (or local.properties) to use AI logging."
                }
                val trimmedPrompt = prompt.trim()
                require(trimmedPrompt.isNotEmpty()) { "Enter a food item to log." }

                val modelId = normalizeModelId(model)
                val endpoint =
                    "https://generativelanguage.googleapis.com/v1beta/models/$modelId:generateContent"
                val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15_000
                    readTimeout = 25_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    setRequestProperty("x-goog-api-key", trimmedKey)
                }

                try {
                    val body = buildRequestBody(trimmedPrompt)
                    OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(body) }

                    val code = conn.responseCode
                    val responseStream = if (code in 200..299) conn.inputStream else conn.errorStream
                    val responseText = responseStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""

                    if (code !in 200..299) {
                        val apiMessage = runCatching {
                            JSONObject(responseText).optJSONObject("error")?.optString("message")
                        }.getOrNull()?.takeIf { it.isNotBlank() }
                        error(apiMessage ?: "Gemini API error (HTTP $code)")
                    }

                    val contentText = extractCandidateText(responseText)
                    val items = parseFoodItemsJson(contentText)
                    if (items.isEmpty()) {
                        error("Couldn't identify any food items in \"$trimmedPrompt\". Try adding a portion, e.g. \"200g chicken breast\".")
                    }
                    items
                } finally {
                    conn.disconnect()
                }
            }
        }

    internal fun buildRequestBody(userPrompt: String): String {
        val systemInstruction = JSONObject().put(
            "parts",
            JSONArray().put(
                JSONObject().put(
                    "text",
                    "You are a precise nutrition calorie estimator. Parse the user's message into one or more food items with realistic USDA-aligned calorie estimates. " +
                        "If no portion is given, assume 1 standard serving and state it clearly in 'portion'. " +
                        "Return ONLY valid JSON matching the schema: {\"items\":[{\"name\":\"Cooked white rice\",\"portion\":\"300g\",\"calories\":390}]}. " +
                        "If the message is not about food or drink, return {\"items\":[]}."
                )
            )
        )

        val itemSchema = JSONObject()
            .put("type", "OBJECT")
            .put(
                "properties",
                JSONObject()
                    .put("name", JSONObject().put("type", "STRING"))
                    .put("portion", JSONObject().put("type", "STRING"))
                    .put("calories", JSONObject().put("type", "INTEGER"))
            )
            .put("required", JSONArray().put("name").put("portion").put("calories"))

        val responseSchema = JSONObject()
            .put("type", "OBJECT")
            .put(
                "properties",
                JSONObject().put(
                    "items",
                    JSONObject()
                        .put("type", "ARRAY")
                        .put("items", itemSchema)
                )
            )
            .put("required", JSONArray().put("items"))

        val root = JSONObject()
            .put("system_instruction", systemInstruction)
            .put(
                "contents",
                JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
                )
            )
            .put(
                "generationConfig",
                JSONObject()
                    .put("temperature", 0.1)
                    .put("responseMimeType", "application/json")
                    .put("responseSchema", responseSchema)
            )
        return root.toString()
    }

    companion object {
        const val DEFAULT_MODEL = "gemini-3.5-flash-lite"
        private val VALID_MODEL_REGEX = Regex("^[A-Za-z0-9._-]+$")
        private const val MAX_NAME_LENGTH = 300
        private const val MAX_PORTION_LENGTH = 200
        private const val MAX_CALORIES = 100_000

        fun normalizeModelId(raw: String): String {
            val cleaned = raw.trim().removePrefix("models/")
            if (cleaned.isEmpty()) return DEFAULT_MODEL
            require(VALID_MODEL_REGEX.matches(cleaned)) {
                "Invalid Gemini model ID \"$cleaned\". Use IDs like gemini-3.5-flash-lite or gemini-2.5-flash."
            }
            return cleaned
        }

        fun formatModelDisplayName(modelId: String): String {
            val cleaned = modelId.trim().removePrefix("models/").ifEmpty { DEFAULT_MODEL }
            return cleaned
                .split('-', '_', ' ')
                .filter { it.isNotEmpty() }
                .joinToString(" ") { token ->
                    token.replaceFirstChar { ch ->
                        if (ch.isLowerCase()) ch.titlecase(Locale.US) else ch.toString()
                    }
                }
        }

        fun extractCandidateText(apiResponseJson: String): String {
            val root = JSONObject(apiResponseJson)
            val candidates = root.optJSONArray("candidates")
                ?: error("Gemini returned no candidates.")
            if (candidates.length() == 0) error("Gemini returned an empty response.")
            val parts = candidates.getJSONObject(0)
                .optJSONObject("content")
                ?.optJSONArray("parts")
                ?: error("Gemini response missing content parts.")
            val sb = StringBuilder()
            for (i in 0 until parts.length()) {
                sb.append(parts.getJSONObject(i).optString("text", ""))
            }
            return sb.toString().trim()
        }

        fun parseFoodItemsJson(rawJson: String): List<ParsedFoodItem> {
            val cleaned = rawJson.trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            if (cleaned.isEmpty()) return emptyList()

            val itemsArray: JSONArray = when {
                cleaned.startsWith("[") -> JSONArray(cleaned)
                else -> JSONObject(cleaned).optJSONArray("items") ?: JSONArray()
            }

            val baseId = System.nanoTime()
            val result = mutableListOf<ParsedFoodItem>()
            for (i in 0 until itemsArray.length()) {
                val obj = itemsArray.optJSONObject(i) ?: continue
                val name = obj.optString("name", "").trim().take(MAX_NAME_LENGTH)
                val portion = obj.optString("portion", "").trim().take(MAX_PORTION_LENGTH)
                val calories = obj.optDouble("calories", Double.NaN)
                if (name.isNotEmpty() && calories.isFinite() && calories >= 0.0) {
                    result.add(
                        ParsedFoodItem(
                            id = baseId + i,
                            name = name,
                            portion = portion.ifEmpty { "1 serving" },
                            calories = calories.toInt().coerceIn(0, MAX_CALORIES)
                        )
                    )
                }
            }
            return result
        }
    }
}
