package com.snacks.domain.repository

import com.snacks.domain.model.ExerciseDailyStats

interface ExerciseRepository {
    fun loadStats(): ExerciseDailyStats
    fun saveStats(stats: ExerciseDailyStats)
    fun resetStats(): ExerciseDailyStats
}
