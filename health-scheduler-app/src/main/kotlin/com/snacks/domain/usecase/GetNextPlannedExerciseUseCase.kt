package com.snacks.domain.usecase

import com.snacks.domain.model.Exercise
import com.snacks.domain.model.ExerciseInstruction

class GetNextPlannedExerciseUseCase {

    private val schedule = listOf(
        listOf(Exercise.STAND_UP),
        listOf(Exercise.WALK),
        listOf(Exercise.KEGELS),
        listOf(Exercise.FINGERS_LEGS_MASSAGE),
        listOf(Exercise.STAND_UP, Exercise.KEGELS),
        listOf(Exercise.WALK, Exercise.FINGERS_LEGS_MASSAGE),
    )

    operator fun invoke(currentStep: Int): ExerciseInstruction {
        val index = currentStep % schedule.size
        return ExerciseInstruction(
            items = schedule[index],
            stepIndex = currentStep,
        )
    }
}
