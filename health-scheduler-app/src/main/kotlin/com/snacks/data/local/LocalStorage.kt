package com.snacks.data.local

import com.snacks.domain.model.DailyStats
import com.snacks.domain.model.ExerciseDailyStats
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.time.LocalDate

class LocalStorage {

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    private val storageDir: File by lazy {
        val dir = File(System.getProperty("user.home"), ".snacks-scheduler")
        dir.mkdirs()
        dir
    }

    private val statsFile: File get() = File(storageDir, "daily_stats.json")
    private val exerciseStatsFile: File get() = File(storageDir, "exercise_daily_stats.json")

    fun load(): DailyStats {
        val today = LocalDate.now().toString()
        if (!statsFile.exists()) return DailyStats(date = today)

        return try {
            val stored = json.decodeFromString<DailyStats>(statsFile.readText())
            if (stored.date != today) DailyStats(date = today) else stored
        } catch (_: Exception) {
            DailyStats(date = today)
        }
    }

    fun save(stats: DailyStats) {
        statsFile.writeText(json.encodeToString(stats))
    }

    fun loadExerciseStats(): ExerciseDailyStats {
        val today = LocalDate.now().toString()
        if (!exerciseStatsFile.exists()) return ExerciseDailyStats(date = today)

        return try {
            val stored = json.decodeFromString<ExerciseDailyStats>(exerciseStatsFile.readText())
            if (stored.date != today) ExerciseDailyStats(date = today) else stored
        } catch (_: Exception) {
            ExerciseDailyStats(date = today)
        }
    }

    fun saveExerciseStats(stats: ExerciseDailyStats) {
        exerciseStatsFile.writeText(json.encodeToString(stats))
    }
}
