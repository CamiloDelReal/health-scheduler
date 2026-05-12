package com.snacks.domain.model

data class SnackInstruction(
    val items: List<Snack>,
    val stepIndex: Int,
) {
    val displayText: String
        get() {
            val verb = if (items.any { it.category == SnackCategory.DRINK }) "Drink" else "Eat"
            val names = items.joinToString(" + ") { "${it.emoji} ${it.displayName}" }
            return "$verb $names"
        }
}
