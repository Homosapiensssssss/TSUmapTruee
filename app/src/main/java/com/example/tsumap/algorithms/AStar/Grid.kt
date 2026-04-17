

package com.example.tsumap.map

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Point
import androidx.core.graphics.component1
import androidx.core.graphics.component2


fun grid (bitmap: Bitmap): Array<BooleanArray> {

    val width = bitmap.width
    val height = bitmap.height
    val walkable = Array(height){ BooleanArray(width) }

    for (y in 0 until height){
        for (x in 0 until width){
            val pixel = bitmap.getPixel(x,y)
            val a = Color.alpha(pixel)
            if (a < 128) {
                walkable[y][x] = false
                continue
            }
            val r = Color.red(pixel)
            val g = Color.green(pixel)
            val b = Color.blue(pixel)
            val brightness = (r + g + b) / 3
            val isBlack = brightness < 128
            walkable[y][x] = isBlack
        }
    }
    return walkable
}


fun findNearestWalkable(startX: Int, startY: Int, grid: Array<BooleanArray>): Point? {
    if (startY !in 0 until grid.size || startX !in 0 until grid[0].size) return null
    if (grid[startY][startX]) return Point(startX, startY)

    val ochered = ArrayDeque<Point>()
    val visited = Array(grid.size) { BooleanArray(grid[0].size) }
    ochered.add(Point(startX, startY))
    visited[startY][startX] = true

    val directions = listOf(0 to 1, 0 to -1, 1 to 0, -1 to 0)

    while (ochered.isNotEmpty()) {
        val (x, y) = ochered.removeFirst()
        for ((dx, dy) in directions) {
            val nx = x + dx
            val ny = y + dy
            if (nx in 0 until grid[0].size && ny in 0 until grid.size && !visited[ny][nx]) {
                if (grid[ny][nx]) {
                    return Point(nx, ny)
                }
                visited[ny][nx] = true
                ochered.add(Point(nx, ny))
            }
        }
    }
    return null // если тру пикселей нет вообще
}