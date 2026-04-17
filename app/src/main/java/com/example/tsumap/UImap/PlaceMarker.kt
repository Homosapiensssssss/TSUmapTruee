package com.example.tsumap.UImap

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PlaceMarker(
    title: String,
    icon: ImageVector,
    tintColor: Color,
    x: Float,
    y: Float,
    markerSize: Int = 12,
    isSelected: Boolean = true,
    clusterColor: Color? = null
) {
    val density = LocalDensity.current
    val halfSizePx = with(density) { (markerSize / 2).dp.toPx() }
    val iconColor = clusterColor ?: tintColor

    Box(
        modifier = Modifier
            .graphicsLayer {
                translationX = x - halfSizePx
                translationY = y - halfSizePx
            },
        contentAlignment = Alignment.TopCenter
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = iconColor,
            modifier = Modifier.size(markerSize.dp)
        )

        Text(
            text = title,
            fontSize = 2.sp,
            color = if (isSelected) Color(0xFFD58063) else Color(0xFF2F6FB7),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = 14.dp)
                .background(
                    if (isSelected) Color(0xFFFFF3E0) else Color.White.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(horizontal = 4.dp, vertical = 2.dp)
        )
    }
}