package com.snacks.domain.model

enum class SnackCategory { DRINK, FOOD }

enum class Snack(
    val displayName: String,
    val emoji: String,
    val category: SnackCategory,
) {
    GREEN_TEA("Green Tea", "🍵", SnackCategory.DRINK),
    BEETROOT_JUICE("Beetroot Juice", "🥤", SnackCategory.DRINK),
    BANANA("Banana", "🍌", SnackCategory.FOOD),
    APPLE("Apple", "🍎", SnackCategory.FOOD),
    POMEGRANATE("Pomegranate", "🫐", SnackCategory.FOOD),
    ALMONDS("Almonds", "🥜", SnackCategory.FOOD),
    DARK_CHOCOLATE("Dark Chocolate 85%", "🍫", SnackCategory.FOOD),
    BERRIES("Blueberries", "🫐", SnackCategory.FOOD),
}
