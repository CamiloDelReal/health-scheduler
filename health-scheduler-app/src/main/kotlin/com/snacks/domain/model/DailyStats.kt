package com.snacks.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class DailyStats(
    val date: String = "",
    val greenTeaCount: Int = 0,
    val darkChocolateCount: Int = 0,
    val totalSnackCount: Int = 0,
    val snackHistory: List<String> = emptyList(),
) {
    val chocolateWarning: Boolean get() = darkChocolateCount >= 3
}
