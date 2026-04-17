package com.example.tsumap.algorithms.Genetic

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import com.example.tsumap.Food
import java.time.LocalTime
import kotlin.random.Random

class GeneticAlgorithm(
    private val cities: List<Offset>,
    private val neededIndices: List<Int>,
    private val foodList: List<Food>,
    private val currentTime: LocalTime = LocalTime.now(),
    private val populationSize: Int = 200,
    private val mutationRate: Double = 0.05,
    private val tournamentSize: Int = 5,
    private val generations: Int = 1000,
    private val elitismCount: Int = 2,
    private val seed: Long = 42L,
    private val onProgress: ((Int, Individual) -> Unit)? = null
) {
    private val random = Random(seed)

    val currentBestRoute = mutableStateOf<List<Int>>(emptyList())
    val currentGeneration = mutableStateOf(0)
    val currentFitness = mutableStateOf(0.0)

    fun run(): Individual {
        initDistanceCache()

        var population = initPopulation()
        var bestEver = population.maxByOrNull { it.fitness }!!

        Log.d("GeneticAlgorithm", "Старт. Популяция: ${population.size}, Поколений: $generations")
        Log.d("GeneticAlgorithm", "Нужные заведения: ${neededIndices.map { foodList.getOrNull(it)?.title ?: it }}")

        for (gen in 0 until generations) {
            val nextGen = mutableListOf<Individual>()

            val sorted = population.sortedByDescending { it.fitness }
            nextGen.addAll(sorted.take(elitismCount))

            while (nextGen.size < populationSize) {
                val parent1 = tournamentSelection(population)
                val parent2 = tournamentSelection(population)

                var childRoute = orderCrossover(parent1, parent2)
                childRoute = mutate(childRoute)

                childRoute = ensureNeededOnly(childRoute)

                val child = Individual(
                    route = childRoute,
                    cities = cities,
                    foodIndices = neededIndices,
                    currentTime = currentTime,
                    foodList = foodList
                )
                nextGen.add(child)
            }

            population = nextGen

            val genBest = population.maxByOrNull { it.fitness }!!
            if (genBest.fitness > bestEver.fitness) {
                bestEver = genBest
            }

            currentBestRoute.value = bestEver.route
            currentGeneration.value = gen + 1
            currentFitness.value = bestEver.fitness

            onProgress?.invoke(gen + 1, bestEver)

            if ((gen + 1) % 100 == 0) {
                Log.d("GeneticAlgorithm",
                    "Поколение ${gen + 1}: fitness=${"%.6f".format(bestEver.fitness)}, " +
                            "distance=${"%.1f".format(bestEver.distance)}, " +
                            "time=${"%.1f".format(bestEver.walkingTimeMinutes)} мин"
                )
            }
        }

        Log.d("GeneticAlgorithm", "Завершено. Лучший fitness: ${bestEver.fitness}")
        return bestEver
    }

    private fun initDistanceCache() {
        for (i in cities.indices) {
            for (j in cities.indices) {
                if (i != j && (i to j) !in distanceCache) {
                    val from = cities[i]
                    val to = cities[j]
                    val dx = from.x - to.x
                    val dy = from.y - to.y
                    val dist = Math.sqrt((dx * dx + dy * dy).toDouble())
                    distanceCache[i to j] = dist
                }
            }
        }
    }

    private fun initPopulation(): List<Individual> {
        return (1..populationSize).map {
            val shuffledNeeded = neededIndices.shuffled(random)
            Individual(
                route = shuffledNeeded,
                cities = cities,
                foodIndices = neededIndices,
                currentTime = currentTime,
                foodList = foodList
            )
        }
    }

    private fun tournamentSelection(pop: List<Individual>): Individual {
        var best: Individual? = null
        repeat(tournamentSize) {
            val candidate = pop[random.nextInt(pop.size)]
            if (best == null || candidate.fitness > best!!.fitness) {
                best = candidate
            }
        }
        return best!!
    }

    private fun orderCrossover(parent1: Individual, parent2: Individual): List<Int> {
        val size = parent1.route.size
        if (size <= 2) return parent1.route.toList()

        val child = IntArray(size) { -1 }

        val start = random.nextInt(size)
        var end = random.nextInt(size)
        if (start == end) end = (end + 1) % size
        val (s, e) = if (start < end) start to end else end to start

        val segment = mutableSetOf<Int>()
        for (i in s..e) {
            child[i] = parent1.route[i]
            segment.add(parent1.route[i])
        }

        val remaining = parent2.route.filter { it !in segment }
        var pos = (e + 1) % size
        for (gene in remaining) {
            while (child[pos] != -1) {
                pos = (pos + 1) % size
            }
            child[pos] = gene
            pos = (pos + 1) % size
        }

        return child.toList()
    }

    private fun mutate(route: List<Int>): List<Int> {
        if (random.nextDouble() > mutationRate) return route

        val mutable = route.toMutableList()
        when (random.nextInt(3)) {
            0 -> swapMutation(mutable)
            1 -> inversionMutation(mutable)
            2 -> insertionMutation(mutable)
        }
        return mutable
    }

    private fun swapMutation(route: MutableList<Int>) {
        val i = random.nextInt(route.size)
        var j = random.nextInt(route.size)
        while (i == j) j = random.nextInt(route.size)
        val temp = route[i]
        route[i] = route[j]
        route[j] = temp
    }

    private fun inversionMutation(route: MutableList<Int>) {
        val i = random.nextInt(route.size)
        var j = random.nextInt(route.size)
        if (i > j) {
            val temp = i
            route.subList(j, i + 1).reverse()
        } else {
            route.subList(i, j + 1).reverse()
        }
    }

    private fun insertionMutation(route: MutableList<Int>) {
        val from = random.nextInt(route.size)
        var to = random.nextInt(route.size)
        while (from == to) to = random.nextInt(route.size)
        val gene = route.removeAt(from)
        route.add(to, gene)
    }

    private fun ensureNeededOnly(route: List<Int>): List<Int> {
        val routeSet = route.toSet()
        val neededSet = neededIndices.toSet()

        val filtered = route.filter { it in neededSet }.toMutableList()

        val missing = neededSet - filtered.toSet()
        filtered.addAll(missing)

        if (filtered.size != neededIndices.size) {
            return neededIndices.shuffled(random)
        }

        return filtered
    }
}