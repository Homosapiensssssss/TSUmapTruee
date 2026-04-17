package com.example.tsumap.algorithms

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.tsumap.R
import com.example.tsumap.map.grid


object BitmapProvider {
    private var walkableGrid: Array<BooleanArray>? = null

    fun init(context: Context) {
        if (walkableGrid == null) {
            val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.pixel_map)
            walkableGrid = grid(bitmap)
            bitmap.recycle()
        }
    }

    fun getBitmap(): Array<BooleanArray> {
        return walkableGrid ?: throw IllegalStateException(
            "BitmapProvider не инициализирован."
        )
    }

    fun clear() {
        walkableGrid = null
    }
}