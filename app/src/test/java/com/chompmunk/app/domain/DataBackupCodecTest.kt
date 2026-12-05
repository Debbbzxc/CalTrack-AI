package com.chompmunk.app.domain

import com.chompmunk.app.data.CalorieEntry
import com.chompmunk.app.data.UserProfile
import com.chompmunk.app.data.WeightEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

class DataBackupCodecTest {

    @Test
    fun jsonRoundTripPreservesDataAndExcludesApiKey() {
        val profile = UserProfile(
            onboardingCompleted = true,
            dailyGoal = 2150,
            unitSystem = UnitSystem.IMPERIAL,
            sex = Sex.FEMALE,
            age = 31,
            heightCm = 165.0,
            weightKg = 61.5,
            activityLevel = ActivityLevel.LIGHT,
            goalType = GoalType.LOSE,
            customApiKey = "AIza-super-secret-key"
        )
        val day = LocalDate.of(2026, 11, 20).toEpochDay()
        val entries = listOf(
            CalorieEntry(id = 1, dateEpochDay = day, name = "Greek yogurt", portion = "170g", calories = 120, createdAtMillis = 1000L)
        )
        val weights = listOf(
            WeightEntry(dateEpochDay = day, weightKg = 61.5, updatedAtMillis = 2000L)
        )

        val json = DataBackupCodec.exportJson(profile, entries, weights, Instant.parse("2026-11-27T00:00:00Z"))
        assertFalse("API key must never be exported", json.contains("AIza-super-secret-key"))

        val parsed = DataBackupCodec.importAuto(json).getOrThrow()
        assertNotNull(parsed.profile)
        assertEquals(2150, parsed.profile?.dailyGoal)
        assertEquals(UnitSystem.IMPERIAL, parsed.profile?.unitSystem)
        assertEquals(1, parsed.calorieEntries.size)
        assertEquals("Greek yogurt", parsed.calorieEntries.first().name)
        assertEquals(120, parsed.calorieEntries.first().calories)
        assertEquals(1, parsed.weightEntries.size)
        assertEquals(61.5, parsed.weightEntries.first().weightKg, 0.001)
    }

    @Test
    fun csvRoundTripHandlesCommasAndQuotes() {
        val day = LocalDate.of(2026, 11, 21).toEpochDay()
        val entries = listOf(
            CalorieEntry(dateEpochDay = day, name = "Chicken, \"grilled\"", portion = "200g, boneless", calories = 330),
            CalorieEntry(dateEpochDay = day, name = "Banana", portion = "1 medium", calories = 105)
        )

        val csv = DataBackupCodec.exportCsv(entries)
        val parsed = DataBackupCodec.importAuto(csv).getOrThrow()

        assertEquals(2, parsed.calorieEntries.size)
        assertEquals("Chicken, \"grilled\"", parsed.calorieEntries[0].name)
        assertEquals("200g, boneless", parsed.calorieEntries[0].portion)
        assertEquals(330, parsed.calorieEntries[0].calories)
        assertEquals("Banana", parsed.calorieEntries[1].name)
    }

    @Test
    fun jsonAndCsvPreserveBlankOptionalPortion() {
        val day = LocalDate.of(2026, 11, 22).toEpochDay()
        val entries = listOf(
            CalorieEntry(dateEpochDay = day, name = "Black coffee", portion = "", calories = 5, createdAtMillis = 1000L)
        )

        val jsonParsed = DataBackupCodec.importAuto(
            DataBackupCodec.exportJson(UserProfile(onboardingCompleted = true), entries, emptyList())
        ).getOrThrow()
        assertEquals("", jsonParsed.calorieEntries.single().portion)

        val csvParsed = DataBackupCodec.importAuto(DataBackupCodec.exportCsv(entries)).getOrThrow()
        assertEquals("", csvParsed.calorieEntries.single().portion)
    }

    @Test
    fun importAutoRejectsEmptyOrMalformedInput() {
        assertTrue(DataBackupCodec.importAuto("   ").isFailure)
        assertTrue(DataBackupCodec.importAuto("date,name,portion,calories\n").isFailure)
        assertTrue(DataBackupCodec.importAuto("{}").isFailure)
    }

    @Test
    fun exportCsvNeutralizesSpreadsheetFormulaPrefixes() {
        val day = LocalDate.of(2026, 11, 23).toEpochDay()
        val entries = listOf(
            CalorieEntry(dateEpochDay = day, name = "=HYPERLINK(\"https://example.com\",\"x\")", portion = "+100g", calories = 200),
            CalorieEntry(dateEpochDay = day, name = "-Oats", portion = "@bowl", calories = 150)
        )

        val csv = DataBackupCodec.exportCsv(entries)
        assertTrue(csv.contains("\"'=HYPERLINK(\"\"https://example.com\"\",\"\"x\"\")\""))
        assertTrue(csv.contains(",'+100g,"))
        assertTrue(csv.contains(",'-Oats,'@bowl,"))
    }

    @Test
    fun importEnforcesFirestoreSchemaBounds() {
        val longName = "A".repeat(400)
        val longPortion = "B".repeat(250)
        val json = """
            {
              "version": 1,
              "calorieEntries": [
                {"date": "1969-12-31", "name": "Too old", "portion": "1", "calories": 100, "createdAtMillis": 1000},
                {"date": "2026-11-23", "name": "Too high kcal", "portion": "1", "calories": 100001, "createdAtMillis": 1000},
                {"date": "2026-11-23", "name": "$longName", "portion": "$longPortion", "calories": 500, "createdAtMillis": -50}
              ],
              "weightEntries": [
                {"date": "1969-12-31", "weightKg": 70.0, "updatedAtMillis": 1000},
                {"date": "2026-11-23", "weightKg": 70.0, "updatedAtMillis": -10}
              ]
            }
        """.trimIndent()

        val parsed = DataBackupCodec.importAuto(json).getOrThrow()
        assertEquals(1, parsed.calorieEntries.size)
        assertEquals(300, parsed.calorieEntries.single().name.length)
        assertEquals(200, parsed.calorieEntries.single().portion.length)
        assertEquals(0L, parsed.calorieEntries.single().createdAtMillis)
        assertEquals(1, parsed.weightEntries.size)
        assertEquals(0L, parsed.weightEntries.single().updatedAtMillis)
    }
}
