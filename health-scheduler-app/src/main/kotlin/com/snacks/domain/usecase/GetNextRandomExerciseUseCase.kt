package com.snacks.domain.usecase

import com.snacks.domain.model.Exercise
import com.snacks.domain.model.ExerciseDailyStats
import com.snacks.domain.model.ExerciseInstruction

class GetNextRandomExerciseUseCase {

    @Suppress("UNUSED_PARAMETER")
    operator fun invoke(
        currentStep: Int,
        stats: ExerciseDailyStats,
        lastExercises: List<Exercise>,
    ): ExerciseInstruction {
        val available = Exercise.entries.filter { it !in lastExercises }
        val pool = available.ifEmpty { Exercise.entries.toList() }

        val shouldCombine = currentStep % 3 == 2
        val items = if (shouldCombine && pool.size >= 2) {
            val first = pool.random()
            val second = (pool - first).random()
            listOf(first, second)
        } else {
            listOf(pool.random())
        }

        return ExerciseInstruction(items = items, stepIndex = currentStep)
    }
}
