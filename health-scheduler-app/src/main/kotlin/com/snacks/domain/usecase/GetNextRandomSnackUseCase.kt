package com.snacks.domain.usecase

import com.snacks.domain.model.DailyStats
import com.snacks.domain.model.Snack
import com.snacks.domain.model.SnackCategory
import com.snacks.domain.model.SnackInstruction

class GetNextRandomSnackUseCase {

    private val drinkItems = listOf(Snack.GREEN_TEA, Snack.BEETROOT_JUICE)

    private val foodItems = listOf(
        Snack.BANANA, Snack.APPLE, Snack.POMEGRANATE, Snack.ALMONDS,
        Snack.DARK_CHOCOLATE, Snack.BERRIES,
    )

    /**
     * Weighted pool favoring berries and pomegranate.
     * Blueberries get 3x weight, pomegranate 3x, apple 1x, rest 2x.
     */
    private fun weightedFoodPool(stats: DailyStats, lastSnacks: List<Snack>): List<Snack> {
        val pool = mutableListOf<Snack>()
        for (item in foodItems) {
            if (item in lastSnacks) continue
            if (item == Snack.DARK_CHOCOLATE && stats.darkChocolateCount >= 3) continue

            val weight = when (item) {
                Snack.BERRIES -> 3
                Snack.POMEGRANATE -> 3
                Snack.APPLE -> 1
                else -> 2
            }
            repeat(weight) { pool.add(item) }
        }
        return pool
    }

    private fun pickDrink(lastSnacks: List<Snack>): Snack {
        val available = drinkItems.filter { it !in lastSnacks }
        return if (available.isNotEmpty()) available.random() else drinkItems.random()
    }

    operator fun invoke(
        currentStep: Int,
        stats: DailyStats,
        lastSnacks: List<Snack>,
    ): SnackInstruction {
        val shouldDrink = currentStep % 2 == 0

        val items = if (shouldDrink) {
            val drink = pickDrink(lastSnacks)
            val extras = weightedFoodPool(stats, lastSnacks + drink)
            val companion = if (extras.isNotEmpty()) listOf(extras.random()) else emptyList()
            listOf(drink) + companion
        } else {
            val pool = weightedFoodPool(stats, lastSnacks)
            if (pool.size >= 2) {
                val first = pool.random()
                val secondPool = pool.filter { it != first }
                val second = if (secondPool.isNotEmpty()) secondPool.random() else first
                listOf(first, second).distinct()
            } else if (pool.isNotEmpty()) {
                listOf(pool.random())
            } else {
                listOf(Snack.BANANA)
            }
        }

        return SnackInstruction(items = items, stepIndex = currentStep)
    }
}
