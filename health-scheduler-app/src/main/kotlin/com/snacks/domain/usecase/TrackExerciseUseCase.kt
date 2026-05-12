package com.snacks.domain.usecase

import com.snacks.domain.model.Exercise
import com.snacks.domain.model.ExerciseDailyStats
import com.snacks.domain.model.ExerciseInstruction
import com.snacks.domain.repository.ExerciseRepository

class TrackExerciseUseCase(
    private val repository: ExerciseRepository,
) {
    operator fun invoke(instruction: ExerciseInstruction): ExerciseDailyStats {
        val current = repository.loadStats()
        val updated = current.copy(
            standUpCount = current.standUpCount +
                instruction.items.count { it == Exercise.STAND_UP },
            walkCount = current.walkCount +
                instruction.items.count { it == Exercise.WALK },
            kegelsCount = current.kegelsCount +
                instruction.items.count { it == Exercise.KEGELS },
            massageCount = current.massageCount +
                instruction.items.count { it == Exercise.FINGERS_LEGS_MASSAGE },
            totalExerciseCount = current.totalExerciseCount + 1,
            exerciseHistory = current.exerciseHistory +
                instruction.items.joinToString("+") { it.name },
        )
        repository.saveStats(updated)
        return updated
    }
}
