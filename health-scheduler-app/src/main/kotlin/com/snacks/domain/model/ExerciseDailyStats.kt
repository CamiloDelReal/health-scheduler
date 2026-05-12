package com.snacks.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class ExerciseDailyStats(
    val date: String = "",
    val standUpCount: Int = 0,
    val walkCount: Int = 0,
    val kegelsCount: Int = 0,
    val massageCount: Int = 0,
    val totalExerciseCount: Int = 0,
    val exerciseHistory: List<String> = emptyList(),
)
