package com.example.domain

enum class HealthMetric(
    val title: String,
    val quickLabel: String,
    val unit: String,
    val chartType: ChartType
) {
    SLEEP("Sleep", "Log Sleep", "hrs", ChartType.LINE),
    STRESS("Stress", "Rate Stress", "/10", ChartType.LINE),
    SCREEN_TIME("Screen Time", "Screen Time", "min", ChartType.BAR),
    STEPS("Steps", "Log Steps", "steps", ChartType.BAR),
    CALORIES("Calories", "Calories", "cal", ChartType.BAR),
    EXERCISE("Exercise", "Exercise", "min", ChartType.BAR),
    HYDRATION("Hydration", "Hydrate", "/10", ChartType.LINE),
    WEIGHT("Weight", "Weight", "lbs", ChartType.LINE)
}

enum class ChartType {
    LINE,
    BAR
}

enum class InsightsTrendMetric(val title: String, val unit: String) {
    STEPS("Steps", "steps"),
    SLEEP_HOURS("Sleep Hours", "hrs"),
    SLEEP_CONSISTENCY("Sleep Consistency", "/10"),
    STRESS("Stress Level", "/10"),
    CALORIES("Calories", "cal"),
    EXERCISE("Exercise", "min"),
    SCREEN_TIME("Screen Time", "min"),
    HYDRATION("Hydration", "/10"),
    WEIGHT("Weight", "lbs"),
    BODY_FAT("Body Fat %", "%")
}
