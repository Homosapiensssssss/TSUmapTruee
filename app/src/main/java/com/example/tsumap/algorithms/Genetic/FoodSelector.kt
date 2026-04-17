package com.example.tsumap.algorithms.Genetic

import com.example.tsumap.Food
import java.time.LocalTime

class FoodSelector(
    private val currentTime: LocalTime = LocalTime.now()
) {
    data class SelectionResult(
        val selectedFoods: Map<Food, List<String>>,
        val unavailableDishes: List<String>,
        val closedFoods: List<Pair<Food, String>>
    )

    fun selectEstablishments(desiredDishes: List<String>): SelectionResult {
        val remaining = desiredDishes.toMutableList()
        val selected = mutableMapOf<Food, MutableList<String>>()
        val closedFoods = mutableListOf<Pair<Food, String>>()

        val openFoods = Food.entries
            .filter { it.canOrder(currentTime) }
            .sortedByDescending { food ->
                food.menu.count { it in remaining }
            }

        val prioritizedFoods = openFoods.sortedWith(
            compareByDescending<Food> { food ->
                food.menu.count { it in remaining }
            }.thenBy { food ->
                food.minutesUntilClose(currentTime)
            }
        )

        for (food in prioritizedFoods) {
            if (remaining.isEmpty()) break

            val available = food.menu.filter { it in remaining }
            if (available.isNotEmpty()) {
                selected.getOrPut(food) { mutableListOf() }.addAll(available)
                remaining.removeAll(available)
            }
        }

        for (dish in remaining) {
            val closedWithDish = Food.entries
                .filter { !it.canOrder(currentTime) && dish in it.menu }
            for (food in closedWithDish) {
                closedFoods.add(food to dish)
            }
        }

        return SelectionResult(
            selectedFoods = selected.mapValues { it.value.toList() },
            unavailableDishes = remaining.toList(),
            closedFoods = closedFoods
        )
    }

    fun getAvailableDishes(): Map<String, List<Food>> {
        val result = mutableMapOf<String, MutableList<Food>>()
        for (food in Food.entries) {
            if (food.canOrder(currentTime)) {
                for (dish in food.menu) {
                    result.getOrPut(dish) { mutableListOf() }.add(food)
                }
            }
        }
        return result
    }

    fun getAllDishes(): List<String> {
        return Food.entries.flatMap { it.menu }.distinct().sorted()
    }
}