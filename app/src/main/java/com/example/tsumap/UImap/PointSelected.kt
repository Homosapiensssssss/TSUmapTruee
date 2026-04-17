package com.example.tsumap.UImap

import android.content.ContentValues.TAG
import android.graphics.BitmapFactory
import android.graphics.Point
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.consumeAllChanges
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.tsumap.algorithms.BitmapProvider
import com.example.tsumap.map.getAStar
import kotlinx.coroutines.launch
@Composable
fun PointSelectionPanel(
    point1: Point?,
    point2: Point?,
    selectingPoint: Int?,
    onSelectPoint1: () -> Unit,
    onSelectPoint2: () -> Unit,
    onRemovePoint1: () -> Unit,
    onRemovePoint2: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 8.dp,
        color = Color(0xFFf3f3f3)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Заголовок
            Text(
                text = when (selectingPoint) {
                    1 -> "Кликните на карту для точки 1"
                    2 -> "Кликните на карту для точки 2"
                    else -> "Построение маршрута"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF2F6FB7),
                modifier = Modifier.padding(bottom = 4.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Точка 1
                PointCard(
                    label = "Точка 1",
                    point = point1,
                    isSelected = selectingPoint == 1,
                    onSelect = onSelectPoint1,
                    onRemove = onRemovePoint1,
                    modifier = Modifier.weight(1f)
                )

                // Стрелка
                Icon(
                    Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = Color(0xFF2F6FB7),
                    modifier = Modifier.align(Alignment.CenterVertically)
                )

                // Точка 2
                PointCard(
                    label = "Точка 2",
                    point = point2,
                    isSelected = selectingPoint == 2,
                    onSelect = onSelectPoint2,
                    onRemove = onRemovePoint2,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun PointSelectionPanel(
    point1: Point?,
    point2: Point?,
    selectingPoint: Int?,
    onSelectPoint1: () -> Unit,
    onSelectPoint2: () -> Unit,
    onRemovePoint1: () -> Unit,
    onRemovePoint2: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 8.dp,
        color = Color(0xFFf3f3f3)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = when (selectingPoint) {
                        1 -> "Кликните на карту для точки 1"
                        2 -> "Кликните на карту для точки 2"
                        else -> "Построение маршрута"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF2F6FB7),
                    modifier = Modifier.weight(1f)
                )

                // Кнопка закрытия панели
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Закрыть",
                        tint = Color(0xFF2F6FB7),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Точка 1
                PointCard(
                    label = "Точка 1",
                    point = point1,
                    isSelected = selectingPoint == 1,
                    onSelect = onSelectPoint1,
                    onRemove = onRemovePoint1,
                    modifier = Modifier.weight(1f)
                )

                // Стрелка
                Icon(
                    Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = Color(0xFF2F6FB7),
                    modifier = Modifier.align(Alignment.CenterVertically)
                )

                // Точка 2
                PointCard(
                    label = "Точка 2",
                    point = point2,
                    isSelected = selectingPoint == 2,
                    onSelect = onSelectPoint2,
                    onRemove = onRemovePoint2,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun PointCard(
    label: String,
    point: Point?,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when {
        isSelected -> Color(0xFF2F6FB7)
        point != null -> Color(0xFFd4e0e8)
        else -> Color(0xFFe8e8e8)
    }

    val contentColor = if (isSelected) Color.White else Color(0xFF2F6FB7)

    Box(
        modifier = modifier
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(12.dp)
            )
            .then(
                if (point == null) {
                    Modifier.clickable { onSelect() }
                } else {
                    Modifier
                }
            )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor
            )

            Spacer(modifier = Modifier.height(4.dp))

            if (point != null) {
                // Точка выбрана
                Text(
                    text = "(${point.x}, ${point.y})",
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                IconButton(
                    onClick = {
                        onRemove()
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Убрать $label",
                        tint = contentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else {
                // Точка не выбрана
                IconButton(onClick = onSelect) {
                    Icon(
                        if (isSelected) Icons.Default.TouchApp else Icons.Default.AddLocation,
                        contentDescription = "Выбрать $label",
                        tint = contentColor
                    )
                }
            }
        }
    }
}