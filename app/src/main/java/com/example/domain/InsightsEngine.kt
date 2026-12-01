package com.example.domain

import com.example.data.local.HealthLogEntity
import com.example.data.local.ProductivityLogEntity
import com.example.data.local.UserEntity
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

enum class InsightSeverity {
    POSITIVE,
    INFO,
    WARNING
}

data class WellnessInsight(
    val id: String,
    val category: String,
    val message: String,
    val severity: InsightSeverity
)

data class ProductivitySummaryStats(
    val sevenDayAvgMinutes: Int,
    val workdayAvgMinutes: Int,
    val mostProductiveDay: String?,
    val leastProductiveDay: String?,
    val mostProductiveTimeOfDay: String?
)

object InsightsEngine {

    fun generateHealthInsights(
        user: UserEntity,
        allHealthLogs: List<HealthLogEntity>,
        today: LocalDate = LocalDate.now()
    ): List<WellnessInsight> {
        val insights = mutableListOf<WellnessInsight>()
        val thisWeekStart = today.minusDays(6)
        val prevWeekStart = today.minusDays(13)
        val prevWeekEnd = today.minusDays(7)

        val logsByDate = allHealthLogs.associateBy { LocalDate.parse(it.logDate) }
        val thisWeekLogs = allHealthLogs.filter {
            val d = LocalDate.parse(it.logDate)
            !d.isBefore(thisWeekStart) && !d.isAfter(today)
        }
        val prevWeekLogs = allHealthLogs.filter {
            val d = LocalDate.parse(it.logDate)
            !d.isBefore(prevWeekStart) && !d.isAfter(prevWeekEnd)
        }

        // 1. Sleep insights & threshold (< 6 hours)
        val sleepHoursThisWeek = thisWeekLogs.mapNotNull { it.sleepHours }
        if (sleepHoursThisWeek.isNotEmpty()) {
            val avgSleep = sleepHoursThisWeek.average()
            if (avgSleep < 6.0) {
                insights += WellnessInsight(
                    id = "sleep_low",
                    category = "Sleep",
                    message = "Average sleep is below 6 hours (${String.format(Locale.US, "%.1f", avgSleep)}h) — try putting your phone away earlier before your target bedtime (${user.goalSleepBedtime}).",
                    severity = InsightSeverity.WARNING
                )
            } else if (avgSleep in 7.0..9.0) {
                insights += WellnessInsight(
                    id = "sleep_great",
                    category = "Sleep",
                    message = "You averaged ${String.format(Locale.US, "%.1f", avgSleep)} hours of sleep this week — right in the optimal 7–9h range!",
                    severity = InsightSeverity.POSITIVE
                )
            } else {
                insights += WellnessInsight(
                    id = "sleep_ok",
                    category = "Sleep",
                    message = "Your 7-day average sleep is ${String.format(Locale.US, "%.1f", avgSleep)}h/night. Aim for 7–9 hours.",
                    severity = InsightSeverity.INFO
                )
            }
        }

        // 2. Calorie intake week-over-week comparison
        val calThisWeek = thisWeekLogs.mapNotNull { it.caloriesConsumed }
        val calPrevWeek = prevWeekLogs.mapNotNull { it.caloriesConsumed }
        if (calThisWeek.isNotEmpty() && calPrevWeek.isNotEmpty()) {
            val avgNow = calThisWeek.average().roundToInt()
            val avgPrev = calPrevWeek.average().roundToInt()
            if (avgNow != avgPrev) {
                val dir = if (avgNow > avgPrev) "increased" else "decreased"
                insights += WellnessInsight(
                    id = "calories_delta",
                    category = "Calories",
                    message = "Average caloric intake $dir this week from ${WellnessCalculators.formatNumber(avgPrev)} → ${WellnessCalculators.formatNumber(avgNow)} cal.",
                    severity = if (avgNow <= user.goalCaloriesDaily) InsightSeverity.POSITIVE else InsightSeverity.INFO
                )
            }
        } else if (calThisWeek.isNotEmpty()) {
            val avgNow = calThisWeek.average().roundToInt()
            insights += WellnessInsight(
                id = "calories_avg",
                category = "Calories",
                message = "7-day average intake is ${WellnessCalculators.formatNumber(avgNow)} cal (goal: ${WellnessCalculators.formatNumber(user.goalCaloriesDaily)} cal).",
                severity = InsightSeverity.INFO
            )
        }

        // 3. Exercise tracking & threshold
        val exerciseThisWeek = thisWeekLogs.map { log ->
            (log.exerciseWeightTrainingMin ?: 0) + (log.exerciseCardioMin ?: 0) + (log.exerciseOutdoorMin ?: 0)
        }.filter { it > 0 }
        val exercisePrevWeek = prevWeekLogs.map { log ->
            (log.exerciseWeightTrainingMin ?: 0) + (log.exerciseCardioMin ?: 0) + (log.exerciseOutdoorMin ?: 0)
        }.filter { it > 0 }

        if (exerciseThisWeek.isEmpty()) {
            insights += WellnessInsight(
                id = "exercise_none",
                category = "Exercise",
                message = "No exercise data logged this week — remember to log at least ${user.goalExerciseMinPerDay} min/day!",
                severity = InsightSeverity.WARNING
            )
        } else if (exercisePrevWeek.isNotEmpty() && exerciseThisWeek.sum() < exercisePrevWeek.sum()) {
            insights += WellnessInsight(
                id = "exercise_down",
                category = "Exercise",
                message = "Time spent exercising decreased this week (${exerciseThisWeek.sum()} min vs ${exercisePrevWeek.sum()} min). Remember to hit your target of ${user.goalExerciseMinPerDay} min/day!",
                severity = InsightSeverity.WARNING
            )
        } else {
            val daysLogged = exerciseThisWeek.size
            insights += WellnessInsight(
                id = "exercise_progress",
                category = "Exercise",
                message = "Logged $daysLogged/${user.goalExerciseDaysPerWeek} exercise days this week (${exerciseThisWeek.sum()} min total).",
                severity = if (daysLogged >= user.goalExerciseDaysPerWeek) InsightSeverity.POSITIVE else InsightSeverity.INFO
            )
        }

        // 4. Weight / Body Fat weekly change & ETA to target
        val isBodyFat = user.weightTrackingMode == "BODY_FAT"
        val weightEntries = allHealthLogs
            .filter { if (isBodyFat) it.bodyFatPct != null else it.weightLbs != null }
            .sortedBy { it.logDate }

        if (weightEntries.size >= 2) {
            val latest = weightEntries.last()
            val latestVal = if (isBodyFat) latest.bodyFatPct!! else latest.weightLbs!!
            val latestDate = LocalDate.parse(latest.logDate)
            val weekAgoEntry = weightEntries
                .filter { LocalDate.parse(it.logDate) <= latestDate.minusDays(5) }
                .lastOrNull() ?: weightEntries.first()
            val prevVal = if (isBodyFat) weekAgoEntry.bodyFatPct!! else weekAgoEntry.weightLbs!!
            val daysApart = (latestDate.toEpochDay() - LocalDate.parse(weekAgoEntry.logDate).toEpochDay()).coerceAtLeast(1)
            val weeklyChange = ((latestVal - prevVal) / daysApart) * 7.0
            val unit = if (isBodyFat) "%" else " lbs"
            val target = if (isBodyFat) user.goalTargetBodyFat else user.goalTargetWeight

            val changeDesc = when {
                weeklyChange < -0.05 -> "${String.format(Locale.US, "%.1f", abs(weeklyChange))}$unit lost per week"
                weeklyChange > 0.05 -> "${String.format(Locale.US, "%.1f", weeklyChange)}$unit gained per week"
                else -> "Weight holding steady"
            }

            val etaText = if (target != null && abs(weeklyChange) > 0.05) {
                val remaining = target - latestVal
                if ((remaining < 0 && weeklyChange < 0) || (remaining > 0 && weeklyChange > 0)) {
                    val weeks = abs(remaining / weeklyChange).roundToInt().coerceAtLeast(1)
                    ", ~$weeks weeks to reach target (${String.format(Locale.US, "%.1f", target)}$unit)"
                } else ""
            } else ""

            insights += WellnessInsight(
                id = "weight_trend",
                category = if (isBodyFat) "Body Fat" else "Weight",
                message = "$changeDesc$etaText.",
                severity = InsightSeverity.INFO
            )
        }

        // 5. High stress + screen time correlation
        val highStressDay = thisWeekLogs
            .filter { (it.stressLevel ?: 0) >= 7 && (it.screenTimeTotalMin ?: 0) >= 180 }
            .maxByOrNull { it.stressLevel ?: 0 }
        if (highStressDay != null) {
            val dayName = LocalDate.parse(highStressDay.logDate).dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
            val hrs = String.format(Locale.US, "%.1f", (highStressDay.screenTimeTotalMin ?: 0) / 60.0)
            insights += WellnessInsight(
                id = "stress_screen_corr",
                category = "Stress & Screen",
                message = "Stress was high on $dayName (${highStressDay.stressLevel}/10) with ${hrs}h of screen time — try putting more of that time toward exercise goals.",
                severity = InsightSeverity.WARNING
            )
        } else {
            val stressThisWeek = thisWeekLogs.mapNotNull { it.stressLevel }
            if (stressThisWeek.isNotEmpty()) {
                val avgStress = stressThisWeek.average()
                insights += WellnessInsight(
                    id = "stress_avg",
                    category = "Stress",
                    message = if (avgStress <= user.goalStressTarget) {
                        "Your average stress level is ${String.format(Locale.US, "%.1f", avgStress)}/10 — within your target!"
                    } else {
                        "Your average stress is ${String.format(Locale.US, "%.1f", avgStress)}/10. Consider taking short breaks or deep breathing."
                    },
                    severity = if (avgStress <= user.goalStressTarget) InsightSeverity.POSITIVE else InsightSeverity.INFO
                )
            }
        }

        // 6. Steps insights
        val stepsThisWeek = thisWeekLogs.mapNotNull { it.steps }
        if (stepsThisWeek.isNotEmpty()) {
            val avgSteps = stepsThisWeek.average().roundToInt()
            insights += WellnessInsight(
                id = "steps_avg",
                category = "Steps",
                message = if (avgSteps >= user.goalDailySteps) {
                    "You averaged ${WellnessCalculators.formatNumber(avgSteps)} steps/day — beating your ${WellnessCalculators.formatNumber(user.goalDailySteps)} goal!"
                } else {
                    "Your 7-day average is ${WellnessCalculators.formatNumber(avgSteps)} steps/day. Aim for ${WellnessCalculators.formatNumber(user.goalDailySteps)}."
                },
                severity = if (avgSteps >= user.goalDailySteps) InsightSeverity.POSITIVE else InsightSeverity.INFO
            )
        }

        // Check if today has no logs at all
        if (logsByDate[today] == null && insights.isEmpty()) {
            insights += WellnessInsight(
                id = "empty_prompt",
                category = "Getting Started",
                message = "Log your health metrics today to unlock personalized weekly insights and correlations.",
                severity = InsightSeverity.INFO
            )
        }

        return insights
    }

    fun calculateProductivityStats(
        logs: List<ProductivityLogEntity>,
        today: LocalDate = LocalDate.now()
    ): ProductivitySummaryStats {
        val completed = logs.filter { !it.isRunning && it.minutesTracked > 0 }
        val weekStart = today.minusDays(6)
        val last7DaysLogs = completed.filter {
            val d = LocalDate.parse(it.logDate)
            !d.isBefore(weekStart) && !d.isAfter(today)
        }
        val sevenDayAvg = (last7DaysLogs.sumOf { it.minutesTracked } / 7.0).roundToInt()

        val byDate = completed.groupBy { LocalDate.parse(it.logDate) }
        val workdayTotals = byDate.filterKeys {
            it.dayOfWeek != DayOfWeek.SATURDAY && it.dayOfWeek != DayOfWeek.SUNDAY
        }.values.map { dayLogs -> dayLogs.sumOf { it.minutesTracked } }
        val workdayAvg = if (workdayTotals.isNotEmpty()) workdayTotals.average().roundToInt() else 0

        val avgByDayOfWeek = byDate.entries
            .groupBy { it.key.dayOfWeek }
            .mapValues { (_, entries) ->
                entries.map { it.value.sumOf { log -> log.minutesTracked } }.average()
            }

        val mostProdDay = avgByDayOfWeek.maxByOrNull { it.value }?.key
            ?.getDisplayName(TextStyle.FULL, Locale.getDefault())
        val leastProdDay = if (avgByDayOfWeek.size >= 2) {
            avgByDayOfWeek.minByOrNull { it.value }?.key
                ?.getDisplayName(TextStyle.FULL, Locale.getDefault())
        } else null

        val timeBuckets = mutableMapOf("Morning (5am–12pm)" to 0, "Afternoon (12pm–5pm)" to 0, "Evening (5pm–12am)" to 0)
        completed.forEach { log ->
            val startMs = log.startedAtEpochMs ?: return@forEach
            val hour = Instant.ofEpochMilli(startMs).atZone(ZoneId.systemDefault()).hour
            val bucket = when {
                hour in 5..11 -> "Morning (5am–12pm)"
                hour in 12..16 -> "Afternoon (12pm–5pm)"
                else -> "Evening (5pm–12am)"
            }
            timeBuckets[bucket] = (timeBuckets[bucket] ?: 0) + log.minutesTracked
        }
        val mostProdTime = timeBuckets.filterValues { it > 0 }.maxByOrNull { it.value }?.key

        return ProductivitySummaryStats(
            sevenDayAvgMinutes = sevenDayAvg,
            workdayAvgMinutes = workdayAvg,
            mostProductiveDay = mostProdDay,
            leastProductiveDay = leastProdDay,
            mostProductiveTimeOfDay = mostProdTime
        )
    }
}
