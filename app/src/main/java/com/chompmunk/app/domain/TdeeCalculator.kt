package com.chompmunk.app.domain

import kotlin.math.roundToInt

enum class UnitSystem { METRIC, IMPERIAL }

enum class Sex(val label: String) {
    MALE("Male"),
    FEMALE("Female"),
    OTHER("Other")
}

enum class ActivityLevel(val label: String, val subtitle: String, val multiplier: Double) {
    SEDENTARY("Sedentary", "Desk job, little exercise", 1.2),
    LIGHT("Lightly Active", "Light workouts 1-3 days/wk", 1.375),
    MODERATE("Moderately Active", "Moderate workouts 3-5 days/wk", 1.55),
    VERY_ACTIVE("Very Active", "Hard workouts 6-7 days/wk", 1.725),
    ATHLETE("Extra Active", "Physical job or 2x/day training", 1.9)
}

enum class GoalType(val label: String, val subtitle: String, val calorieDelta: Int) {
    LOSE("Lose Weight", "~0.45 kg / 1 lb per week", -500),
    MAINTAIN("Maintain", "Stay around current weight", 0),
    GAIN("Gain Weight", "Steady lean surplus", 300)
}

data class TdeeResult(
    val bmr: Int,
    val tdee: Int,
    val recommendedGoal: Int
)

object TdeeCalculator {
    private const val MIN_SAFE_CALORIES = 1200

    fun calculate(
        sex: Sex,
        ageYears: Int,
        heightCm: Double,
        weightKg: Double,
        activityLevel: ActivityLevel,
        goalType: GoalType
    ): TdeeResult {
        val sexOffset = when (sex) {
            Sex.MALE -> 5.0
            Sex.FEMALE -> -161.0
            Sex.OTHER -> -78.0
        }
        val bmr = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * ageYears) + sexOffset
        val tdee = bmr * activityLevel.multiplier
        val rawGoal = (tdee + goalType.calorieDelta).coerceAtLeast(MIN_SAFE_CALORIES.toDouble())
        val roundedGoal = ((rawGoal / 10.0).roundToInt() * 10).coerceAtLeast(MIN_SAFE_CALORIES)
        return TdeeResult(
            bmr = bmr.roundToInt().coerceAtLeast(800),
            tdee = tdee.roundToInt().coerceAtLeast(1000),
            recommendedGoal = roundedGoal
        )
    }

    fun lbsToKg(lbs: Double): Double = lbs * 0.45359237
    fun kgToLbs(kg: Double): Double = kg / 0.45359237

    fun feetInchesToCm(feet: Int, inches: Int): Double = ((feet * 12) + inches) * 2.54

    fun cmToFeetInches(cm: Double): Pair<Int, Int> {
        val totalInches = (cm / 2.54).roundToInt()
        return (totalInches / 12) to (totalInches % 12)
    }
}
