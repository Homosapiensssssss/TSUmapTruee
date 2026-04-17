package com.example.tsumap.algorithms.Genetic

import androidx.compose.ui.geometry.Offset
import com.example.tsumap.Food
import java.time.LocalTime

val distanceCache = mutableMapOf<Pair<Int, Int>, Double>()

const val STEP_TO_METERS = 10.0

const val WALK_SPEED_M_PER_MIN = 83.33

data class Individual(
    val route: List<Int>,
    val cities: List<Offset>,
    val foodIndices: List<Int>? = null,
    val currentTime: LocalTime = LocalTime.now(),
    val foodList: List<Food>? = null
) {
    val distance: Double by lazy { calculateDistance() }

    val walkingTimeMinutes: Double by lazy {
        distance * STEP_TO_METERS / WALK_SPEED_M_PER_MIN
    }

    val timePenalty: Double by lazy { calculateTimePenalty() }

    val fitness: Double by lazy { calculateFitness() }

    private fun calculateDistance(): Double {
        if (route.size < 2) return 0.0
        var dist = 0.0
        for (i in 0 until route.size - 1) {
            val fromIdx = route[i]
            val toIdx = route[i + 1]
            dist += distanceCache[fromIdx to toIdx] ?: 0.0
        }
        return dist
    }

    private fun calculateTimePenalty(): Double {
        if (foodList == null || route.isEmpty()) return 0.0
        var penalty = 0.0
        var elapsedMinutes = 0.0

        for (i in route.indices) {
            val foodIdx = route[i]
            if (foodIdx < foodList.size) {
                val food = foodList[foodIdx]
                val arrivalTime = currentTime.plusMinutes(elapsedMinutes.toLong())

                if (!food.canOrder(arrivalTime)) {
                    penalty += 1000.0
                } else {
                    val priority = food.closingPriority(arrivalTime)
                    if (priority > 1.0) {
                        penalty += priority * (i + 1)
                    }
                }

                if (i < route.size - 1) {
                    val nextIdx = route[i + 1]
                    val dist = distanceCache[foodIdx to nextIdx] ?: 0.0
                    elapsedMinutes += dist * STEP_TO_METERS / WALK_SPEED_M_PER_MIN
                }
            }
        }
        return penalty
    }

    private fun calculateFitness(): Double {
        val distanceFitness = 1.0 / (distance + 1.0)
        val penaltyFactor = 1.0 / (1.0 + timePenalty * 0.01)

        val neededBonus = if (foodIndices != null) {
            val routeSet = route.toSet()
            val neededSet = foodIndices.toSet()
            if (routeSet == neededSet) 2.0 else 1.0
        } else 1.0

        return distanceFitness * penaltyFactor * neededBonus
    }
}