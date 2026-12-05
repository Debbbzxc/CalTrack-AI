package com.chompmunk.app.domain

import com.chompmunk.app.data.CalorieEntry
import com.chompmunk.app.data.UserProfile
import com.chompmunk.app.data.WeightEntry
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate

data class BackupPayload(
    val profile: UserProfile? = null,
    val calorieEntries: List<CalorieEntry> = emptyList(),
    val weightEntries: List<WeightEntry> = emptyList()
)

object DataBackupCodec {
    private const val BACKUP_VERSION = 1
    private const val MAX_NAME_LENGTH = 300
    private const val MAX_PORTION_LENGTH = 200
    private const val MAX_CALORIES = 100_000
    private const val MIN_EPOCH_DAY = 0L
    private const val MAX_EPOCH_DAY = 100_000L

    fun exportJson(
        profile: UserProfile,
        calorieEntries: List<CalorieEntry>,
        weightEntries: List<WeightEntry>,
        exportedAt: Instant = Instant.now()
    ): String {
        val profileObj = JSONObject()
            .put("dailyGoal", profile.dailyGoal)
            .put("unitSystem", profile.unitSystem.name)
            .put("sex", profile.sex.name)
            .put("age", profile.age)
            .put("heightCm", profile.heightCm)
            .put("weightKg", profile.weightKg)
            .put("activityLevel", profile.activityLevel.name)
            .put("goalType", profile.goalType.name)

        val caloriesArray = JSONArray()
        calorieEntries.forEach { e ->
            caloriesArray.put(
                JSONObject()
                    .put("date", LocalDate.ofEpochDay(e.dateEpochDay).toString())
                    .put("name", e.name)
                    .put("portion", e.portion)
                    .put("calories", e.calories)
                    .put("createdAtMillis", e.createdAtMillis)
            )
        }

        val weightsArray = JSONArray()
        weightEntries.forEach { w ->
            weightsArray.put(
                JSONObject()
                    .put("date", LocalDate.ofEpochDay(w.dateEpochDay).toString())
                    .put("weightKg", w.weightKg)
                    .put("updatedAtMillis", w.updatedAtMillis)
            )
        }

        return JSONObject()
            .put("version", BACKUP_VERSION)
            .put("exportedAt", exportedAt.toString())
            .put("profile", profileObj)
            .put("calorieEntries", caloriesArray)
            .put("weightEntries", weightsArray)
            .toString(2)
    }

    fun exportCsv(calorieEntries: List<CalorieEntry>): String {
        val sb = StringBuilder()
        sb.append("date,name,portion,calories\n")
        calorieEntries.forEach { e ->
            sb.append(LocalDate.ofEpochDay(e.dateEpochDay).toString())
                .append(',')
                .append(escapeCsv(e.name))
                .append(',')
                .append(escapeCsv(e.portion))
                .append(',')
                .append(e.calories)
                .append('\n')
        }
        return sb.toString()
    }

    fun importAuto(rawText: String): Result<BackupPayload> = runCatching {
        val cleaned = rawText.removePrefix("\uFEFF").trim()
        require(cleaned.isNotEmpty()) { "Backup file is empty." }
        if (cleaned.startsWith("{")) {
            parseJson(cleaned)
        } else {
            parseCsv(cleaned)
        }
    }

    private fun parseJson(text: String): BackupPayload {
        val root = JSONObject(text)
        val profile = root.optJSONObject("profile")?.let { p ->
            val dailyGoal = p.optInt("dailyGoal", 2000).coerceIn(800, 10000)
            UserProfile(
                onboardingCompleted = true,
                dailyGoal = dailyGoal,
                unitSystem = enumOrDefault(p.optString("unitSystem"), UnitSystem.METRIC),
                sex = enumOrDefault(p.optString("sex"), Sex.MALE),
                age = p.optInt("age", 28).coerceIn(10, 120),
                heightCm = p.optDouble("heightCm", 175.0).takeIf { it in 50.0..280.0 } ?: 175.0,
                weightKg = p.optDouble("weightKg", 72.0).takeIf { it in 20.0..400.0 } ?: 72.0,
                activityLevel = enumOrDefault(p.optString("activityLevel"), ActivityLevel.MODERATE),
                goalType = enumOrDefault(p.optString("goalType"), GoalType.MAINTAIN)
            )
        }

        val calories = mutableListOf<CalorieEntry>()
        val caloriesArr = root.optJSONArray("calorieEntries")
        if (caloriesArr != null) {
            for (i in 0 until caloriesArr.length()) {
                val obj = caloriesArr.optJSONObject(i) ?: continue
                val date = runCatching { LocalDate.parse(obj.optString("date")) }.getOrNull() ?: continue
                val epochDay = date.toEpochDay()
                if (epochDay !in MIN_EPOCH_DAY..MAX_EPOCH_DAY) continue
                val name = obj.optString("name", "").trim().take(MAX_NAME_LENGTH)
                val portion = obj.optString("portion", "").trim().take(MAX_PORTION_LENGTH)
                val kcal = obj.optInt("calories", -1)
                if (name.isEmpty() || kcal !in 0..MAX_CALORIES) continue
                val createdAt = obj.optLong("createdAtMillis", System.currentTimeMillis() + i).coerceAtLeast(0L)
                calories.add(
                    CalorieEntry(
                        dateEpochDay = epochDay,
                        name = name,
                        portion = portion,
                        calories = kcal,
                        createdAtMillis = createdAt
                    )
                )
            }
        }

        val weights = mutableListOf<WeightEntry>()
        val weightsArr = root.optJSONArray("weightEntries")
        if (weightsArr != null) {
            for (i in 0 until weightsArr.length()) {
                val obj = weightsArr.optJSONObject(i) ?: continue
                val date = runCatching { LocalDate.parse(obj.optString("date")) }.getOrNull() ?: continue
                val epochDay = date.toEpochDay()
                if (epochDay !in MIN_EPOCH_DAY..MAX_EPOCH_DAY) continue
                val kg = obj.optDouble("weightKg", Double.NaN)
                if (kg.isNaN() || kg !in 20.0..400.0) continue
                val updatedAt = obj.optLong("updatedAtMillis", System.currentTimeMillis() + i).coerceAtLeast(0L)
                weights.add(
                    WeightEntry(
                        dateEpochDay = epochDay,
                        weightKg = kg,
                        updatedAtMillis = updatedAt
                    )
                )
            }
        }

        require(profile != null || calories.isNotEmpty() || weights.isNotEmpty()) {
            "No valid Chompmunk data found in JSON file."
        }
        return BackupPayload(profile = profile, calorieEntries = calories, weightEntries = weights)
    }

    private fun parseCsv(text: String): BackupPayload {
        val rows = parseCsvRows(text)
        val entries = mutableListOf<CalorieEntry>()
        val baseTime = System.currentTimeMillis()
        rows.forEachIndexed { idx, cols ->
            if (cols.size < 4) return@forEachIndexed
            val dateStr = cols[0].trim()
            if (idx == 0 && dateStr.equals("date", ignoreCase = true)) return@forEachIndexed
            val date = runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: return@forEachIndexed
            val epochDay = date.toEpochDay()
            if (epochDay !in MIN_EPOCH_DAY..MAX_EPOCH_DAY) return@forEachIndexed
            val name = cols[1].trim().take(MAX_NAME_LENGTH)
            val portion = cols[2].trim().take(MAX_PORTION_LENGTH)
            val rawKcal = cols[3].trim().toDoubleOrNull()?.takeIf { it.isFinite() } ?: return@forEachIndexed
            val kcal = rawKcal.toInt()
            if (name.isEmpty() || kcal !in 0..MAX_CALORIES) return@forEachIndexed
            entries.add(
                CalorieEntry(
                    dateEpochDay = epochDay,
                    name = name,
                    portion = portion,
                    calories = kcal,
                    createdAtMillis = baseTime + idx
                )
            )
        }
        require(entries.isNotEmpty()) {
            "No valid food entries found in CSV. Expected columns: date,name,portion,calories."
        }
        return BackupPayload(calorieEntries = entries)
    }

    private fun escapeCsv(value: String): String {
        // Prefix spreadsheet formula triggers so exported CSV cells cannot execute when opened in Excel/Sheets.
        val safe = if (value.isNotEmpty() && value[0] in FORMULA_PREFIXES) "'$value" else value
        val needsQuotes = safe.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuotes) "\"${safe.replace("\"", "\"\"")}\"" else safe
    }

    private val FORMULA_PREFIXES = charArrayOf('=', '+', '-', '@', '\t', '\r')

    private fun parseCsvRows(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val currentRow = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                inQuotes -> {
                    if (c == '"') {
                        if (i + 1 < text.length && text[i + 1] == '"') {
                            field.append('"')
                            i++
                        } else {
                            inQuotes = false
                        }
                    } else {
                        field.append(c)
                    }
                }
                c == '"' -> inQuotes = true
                c == ',' -> {
                    currentRow.add(field.toString())
                    field.setLength(0)
                }
                c == '\r' || c == '\n' -> {
                    if (c == '\r' && i + 1 < text.length && text[i + 1] == '\n') i++
                    currentRow.add(field.toString())
                    field.setLength(0)
                    if (currentRow.any { it.isNotBlank() }) rows.add(currentRow.toList())
                    currentRow.clear()
                }
                else -> field.append(c)
            }
            i++
        }
        if (field.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(field.toString())
            if (currentRow.any { it.isNotBlank() }) rows.add(currentRow.toList())
        }
        return rows
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String, fallback: T): T =
        runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
}
