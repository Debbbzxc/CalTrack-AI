package com.chompmunk.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TdeeCalculatorTest {

    @Test
    fun `mifflin st jeor male moderate maintain`() {
        val result = TdeeCalculator.calculate(
            sex = Sex.MALE,
            ageYears = 30,
            heightCm = 180.0,
            weightKg = 80.0,
            activityLevel = ActivityLevel.MODERATE,
            goalType = GoalType.MAINTAIN
        )
        // BMR = 800 + 1125 - 150 + 5 = 1780; TDEE = 1780 * 1.55 = 2759 -> 2760
        assertEquals(1780, result.bmr)
        assertEquals(2759, result.tdee)
        assertEquals(2760, result.recommendedGoal)
    }

    @Test
    fun `female lose weight respects 1200 kcal safety floor`() {
        val result = TdeeCalculator.calculate(
            sex = Sex.FEMALE,
            ageYears = 45,
            heightCm = 152.0,
            weightKg = 48.0,
            activityLevel = ActivityLevel.SEDENTARY,
            goalType = GoalType.LOSE
        )
        assertTrue(result.recommendedGoal >= 1200)
        assertEquals(1200, result.recommendedGoal)
    }

    @Test
    fun `imperial metric round trip conversions`() {
        val cm = TdeeCalculator.feetInchesToCm(5, 10)
        assertEquals(177.8, cm, 0.01)
        val (ft, inches) = TdeeCalculator.cmToFeetInches(cm)
        assertEquals(5, ft)
        assertEquals(10, inches)

        val kg = TdeeCalculator.lbsToKg(165.0)
        assertEquals(165.0, TdeeCalculator.kgToLbs(kg), 0.01)
    }
}
