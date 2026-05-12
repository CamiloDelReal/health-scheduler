package com.snacks.domain.usecase

import com.snacks.domain.model.Snack
import com.snacks.domain.model.SnackInstruction

class GetNextPlannedSnackUseCase {

    private val schedule = listOf(
        listOf(Snack.GREEN_TEA, Snack.BERRIES, Snack.DARK_CHOCOLATE),
        listOf(Snack.BANANA, Snack.ALMONDS),
        listOf(Snack.BEETROOT_JUICE, Snack.POMEGRANATE),
        listOf(Snack.GREEN_TEA, Snack.BERRIES, Snack.DARK_CHOCOLATE),
        listOf(Snack.APPLE, Snack.ALMONDS),
        listOf(Snack.BEETROOT_JUICE, Snack.DARK_CHOCOLATE),
    )

    operator fun invoke(currentStep: Int): SnackInstruction {
        val index = currentStep % schedule.size
        return SnackInstruction(
            items = schedule[index],
            stepIndex = currentStep,
        )
    }
}
