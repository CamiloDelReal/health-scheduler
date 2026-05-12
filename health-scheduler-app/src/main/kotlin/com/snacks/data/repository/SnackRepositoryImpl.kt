package com.snacks.data.repository

import com.snacks.data.local.LocalStorage
import com.snacks.domain.model.DailyStats
import com.snacks.domain.repository.SnackRepository
import java.time.LocalDate

class SnackRepositoryImpl(
    private val localStorage: LocalStorage,
) : SnackRepository {

    override fun loadStats(): DailyStats = localStorage.load()

    override fun saveStats(stats: DailyStats) = localStorage.save(stats)

    override fun resetStats(): DailyStats {
        val fresh = DailyStats(date = LocalDate.now().toString())
        localStorage.save(fresh)
        return fresh
    }
}
