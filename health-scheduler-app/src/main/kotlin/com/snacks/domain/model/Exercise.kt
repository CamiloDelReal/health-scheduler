package com.snacks.domain.model

enum class ExerciseCategory { MOVEMENT, STRETCH, MASSAGE }

enum class Exercise(
    val displayName: String,
    val emoji: String,
    val category: ExerciseCategory,
) {
    STAND_UP("Stand Up", "🧍", ExerciseCategory.MOVEMENT),
    WALK("Walk", "🚶", ExerciseCategory.MOVEMENT),
    KEGELS("Kegels", "🧘", ExerciseCategory.STRETCH),
    FINGERS_LEGS_MASSAGE("Fingers & Legs Massage", "💆", ExerciseCategory.MASSAGE),
}
