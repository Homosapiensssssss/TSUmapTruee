package com.example.tsumap.algorithms.AntCommune

import android.content.ContentValues.TAG
import android.util.Log
import androidx.compose.ui.geometry.Offset
import kotlin.math.pow
import kotlin.collections.ArrayDeque
import kotlin.random.Random

class AntColonyGridTSP(
    private val cities: List<Offset>,
    private val grid: Array<BooleanArray>,
    private val numAnts: Int = 15,
    private val iterations: Int = 200,
    private val alpha: Double = 1.0,
    private val beta: Double = 2.5,
    private val rho: Double = 0.5,
    private val q: Double = 1.0,
    private val use8Directions: Boolean = false
) {
    private val n = cities.size
    private val height = grid.size
    private val width = if (height > 0) grid[0].size else 0

    private val distMatrix: Array<DoubleArray>
    private val heuristic: Array<DoubleArray>
    private val pheromone: Array<DoubleArray>
    private val random = Random(System.nanoTime())

    init {
        distMatrix = computeDistanceMatrix()
        heuristic = Array(n) { DoubleArray(n) }
        pheromone = Array(n) { DoubleArray(n) }

        for (i in 0 until n) {
            for (j in 0 until n) {
                val d = distMatrix[i][j]
                heuristic[i][j] = if (d > 0 && d != Double.POSITIVE_INFINITY) 1.0 / d else 0.0
                pheromone[i][j] = 1.0
            }
        }
    }

    private fun computeDistanceMatrix(): Array<DoubleArray> {
        val matrix = Array(n) { DoubleArray(n) }
        for (i in 0 until n) {
            val dists = bfs(cities[i])
            for (j in 0 until n) {
                val d = dists[cities[j].y.toInt()][cities[j].x.toInt()]
                matrix[i][j] = if (d >= 0) d.toDouble() else Double.POSITIVE_INFINITY
            }
        }
        return matrix
    }

    private fun bfs(start: Offset): Array<IntArray> {
        val dist = Array(height) { IntArray(width) { -1 } }
        val queue = ArrayDeque<Offset>()
        val startX = start.x.toInt()
        val startY = start.y.toInt()
        dist[startY][startX] = 0
        queue.add(start)

        val dirs = if (use8Directions) {
            listOf(0 to 1, 0 to -1, 1 to 0, -1 to 0, 1 to 1, 1 to -1, -1 to 1, -1 to -1)
        } else {
            listOf(0 to 1, 0 to -1, 1 to 0, -1 to 0)
        }

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            val x = current.x.toInt()
            val y = current.y.toInt()

            for ((dx, dy) in dirs) {
                val nx = x + dx
                val ny = y + dy
                if (nx in 0 until width && ny in 0 until height &&
                    !grid[ny][nx] && dist[ny][nx] == -1
                ) {
                    dist[ny][nx] = dist[y][x] + 1
                    queue.add(Offset(nx.toFloat(), ny.toFloat()))
                }
            }
        }
        return dist
    }

    fun solve(): Pair<List<Int>, Double> {
        var bestTour: List<Int> = List(n) { it }
        var bestLength = Double.MAX_VALUE

        repeat(iterations) {
            val antTours = mutableListOf<Pair<List<Int>, Double>>()
            repeat(numAnts) {
                val (tour, length) = constructTour()
                antTours.add(tour to length)
                if (length < bestLength) {
                    bestLength = length
                    bestTour = tour
                }
            }
            updatePheromones(antTours)
        }
        return bestTour to bestLength
    }

    private fun constructTour(): Pair<List<Int>, Double> {
        val visited = BooleanArray(n) { false }
        val tour = mutableListOf<Int>()

        var current = random.nextInt(n)
        visited[current] = true
        tour.add(current)
        var length = 0.0

        for (step in 1 until n) {
            val probs = DoubleArray(n) { 0.0 }
            var sum = 0.0

            for (j in 0 until n) {
                if (!visited[j]) {
                    probs[j] = pheromone[current][j].pow(alpha) * heuristic[current][j].pow(beta)
                    sum += probs[j]
                }
            }

            val next = if (sum > 0) {
                var r = random.nextDouble() * sum
                var selected = -1
                for (j in 0 until n) {
                    if (!visited[j]) {
                        r -= probs[j]
                        if (r <= 0.0) {
                            selected = j
                            break
                        }
                    }
                }
                if (selected == -1) visited.indexOf(false) else selected
            } else {
                visited.indexOf(false).takeIf { it != -1 } ?: -1
            }

            if (next == -1) break

            length += distMatrix[current][next]
            current = next
            visited[current] = true
            tour.add(current)
        }

        if (tour.size == n && current != tour.first()) {
            length += distMatrix[current][tour.first()]
        }
        return tour to length
    }

    private fun updatePheromones(antTours: List<Pair<List<Int>, Double>>) {
        for (i in 0 until n) {
            for (j in 0 until n) {
                pheromone[i][j] *= (1.0 - rho)
            }
        }
        for ((tour, length) in antTours) {
            if (length == Double.MAX_VALUE || length <= 0) continue
            val deposit = q / length
            for (k in 0 until n - 1) {
                val u = tour[k]
                val v = tour[k + 1]
                pheromone[u][v] += deposit
                pheromone[v][u] += deposit
            }
            pheromone[tour.last()][tour.first()] += deposit
            pheromone[tour.first()][tour.last()] += deposit
        }
    }
}

fun ACO(BITMAP: Array<BooleanArray>) {
    val cities = listOf(
        Offset(137f, 103f),
        Offset(198f, 172f),
        Offset(145f, 99f),
        Offset(145f, 102f),
        Offset(110f, 136f)
    )


    val aco = AntColonyGridTSP(
        cities = cities,
        grid = BITMAP,
        numAnts = 20,
        iterations = 300,
        alpha = 1.0,
        beta = 3.0,
        rho = 0.4,
        q = 1.0,
        use8Directions = false
    )

    val (bestTour, bestLength) = aco.solve()

    val pathCoords = bestTour
        .map { idx -> cities[idx] }
        .map { "(${it.x.toInt()}, ${it.y.toInt()})" }
        .joinToString(" -> ")

    val firstCity = cities[bestTour.first()]
    val fullRoute = "$pathCoords -> (${firstCity.x.toInt()}, ${firstCity.y.toInt()})"

    Log.d(TAG, "Лучший порядок: $fullRoute")
    Log.d(TAG, "Длина маршрута: ${"%.2f".format(bestLength)} шагов")
}