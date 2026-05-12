package com.snacks.data.repository

import com.snacks.data.local.LocalStorage
import com.snacks.domain.model.ExerciseDailyStats
import com.snacks.domain.repository.ExerciseRepository
import java.time.LocalDate

class ExerciseRepositoryImpl(
    private val localStorage: LocalStorage,
) : ExerciseRepository {

    override fun loadStats(): ExerciseDailyStats = localStorage.loadExerciseStats()

    override fun saveStats(stats: ExerciseDailyStats) = localStorage.saveExerciseStats(stats)

    override fun resetStats(): ExerciseDailyStats {
        val fresh = ExerciseDailyStats(date = LocalDate.now().toString())
        localStorage.saveExerciseStats(fresh)
        return fresh
    }
}
