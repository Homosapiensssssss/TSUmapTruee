package com.example.tsumap.map

import android.graphics.Point
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import com.example.tsumap.algorithms.BitmapProvider
import java.util.PriorityQueue
import kotlin.math.abs


data class Node(val x: Int, val y: Int, val g: Int, val h: Int, val parent: Node?) {
    val f: Int get() = g + h
}

fun getAStar(start: Point, end: Point): List<Offset> {
    val walkable = BitmapProvider.getBitmap()

    if (start.x !in 0 until walkable[0].size || start.y !in 0 until walkable.size) return emptyList()
    if (end.x !in 0 until walkable[0].size || end.y !in 0 until walkable.size) return emptyList()

    val actualStart = if(walkable[start.y][start.x]){start} else {findNearestWalkable(start.x, start.y, walkable) ?: return emptyList()}
    val actualEnd = if(walkable[end.y][end.x]){end} else {findNearestWalkable(end.x, end.y, walkable) ?: return emptyList()}

    val openSet = PriorityQueue<Node>(compareBy { it.f })
    val closedSet = mutableSetOf<Pair<Int, Int>>()
    val startNode = Node(actualStart.x, actualStart.y, 0, evrist(actualStart, actualEnd), null)
    openSet.add(startNode)

    while (openSet.isNotEmpty()) {
        val current = openSet.poll()
        val currentKey = current.x to current.y
        if (currentKey in closedSet) continue
        closedSet.add(currentKey)

        if (current.x == actualEnd.x && current.y == actualEnd.y) {
            val path = mutableListOf<Offset>()
            var node: Node? = current
            while (node != null) {
                path.add(Offset(node.x.toFloat(), node.y.toFloat()))
                node = node.parent
            }
            return path.reversed()
        }

        val sosedi = listOf(
            current.x + 1 to current.y, current.x - 1 to current.y, current.x to current.y + 1, current.x to current.y - 1
        ).filter {
                (nx, ny) -> nx in 0 until walkable[0].size && ny in 0 until walkable.size && walkable[ny][nx]
        }

        for ((nx, ny) in sosedi) {
            if (nx to ny in closedSet) continue
            val g = current.g + 1
            val h = evrist(Point(nx, ny), actualEnd)
            val sosedNode = Node(nx, ny, g, h, current)

            val existing = openSet.find { it.x == nx && it.y == ny }
            if (existing == null || existing.g > g) {
                openSet.add(sosedNode)
            }
        }
    }
    return emptyList()
}

private fun evrist(a: Point, b: Point): Int = abs(a.x - b.x) + abs(a.y - b.y)