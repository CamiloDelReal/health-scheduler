package com.snacks.domain.usecase

import com.snacks.domain.model.DailyStats
import com.snacks.domain.model.Snack
import com.snacks.domain.model.SnackInstruction
import com.snacks.domain.repository.SnackRepository

class TrackConsumptionUseCase(
    private val repository: SnackRepository,
) {
    operator fun invoke(instruction: SnackInstruction): DailyStats {
        val current = repository.loadStats()
        val updated = current.copy(
            greenTeaCount = current.greenTeaCount +
                instruction.items.count { it == Snack.GREEN_TEA },
            darkChocolateCount = current.darkChocolateCount +
                instruction.items.count { it == Snack.DARK_CHOCOLATE },
            totalSnackCount = current.totalSnackCount + 1,
            snackHistory = current.snackHistory +
                instruction.items.joinToString("+") { it.name },
        )
        repository.saveStats(updated)
        return updated
    }
}
