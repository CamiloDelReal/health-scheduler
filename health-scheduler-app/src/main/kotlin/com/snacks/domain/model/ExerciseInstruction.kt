package com.snacks.domain.model

data class ExerciseInstruction(
    val items: List<Exercise>,
    val stepIndex: Int,
) {
    val displayText: String
        get() {
            val names = items.joinToString(" + ") { "${it.emoji} ${it.displayName}" }
            return "Do $names"
        }
}
