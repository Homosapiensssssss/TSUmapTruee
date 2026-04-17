package com.example.tsumap.UImap

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.unit.IntSize

@Composable
fun DrawTheWay(
    roints: List<Offset>,
    bitmapWidth: Int,
    bitmapHeight: Int,
    imageOffsetX: Float,
    imageOffsetY: Float,
    displayedImageSize: IntSize
) {
    if (bitmapWidth == 0 || bitmapHeight == 0 || displayedImageSize.width == 0 || displayedImageSize.height == 0) return

    Canvas(modifier = Modifier.fillMaxSize()) {
        val scaleX = displayedImageSize.width.toFloat() / bitmapWidth
        val scaleY = displayedImageSize.height.toFloat() / bitmapHeight

        val screenPoints = roints.map { point ->
            Offset(
                point.x * scaleX + imageOffsetX,
                point.y * scaleY + imageOffsetY
            )
        }

        drawPoints(
            points = screenPoints,
            pointMode = PointMode.Polygon,
            color = Color(0xFF2F6FB7),
            strokeWidth = 3f
        )
    }
}