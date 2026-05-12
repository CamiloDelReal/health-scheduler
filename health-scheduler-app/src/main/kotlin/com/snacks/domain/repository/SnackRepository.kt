package com.snacks.domain.repository

import com.snacks.domain.model.DailyStats

interface SnackRepository {
    fun loadStats(): DailyStats
    fun saveStats(stats: DailyStats)
    fun resetStats(): DailyStats
}
