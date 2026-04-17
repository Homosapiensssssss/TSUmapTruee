package com.example.tsumap.UImap

import android.content.ContentValues.TAG
import android.graphics.BitmapFactory
import android.graphics.Point
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.tsumap.Food
import com.example.tsumap.Places
import com.example.tsumap.R
import com.example.tsumap.algorithms.BitmapProvider
import com.example.tsumap.map.getAStar

@Composable
fun DraggableMap(
    selectingPoint: Int?,
    onPointSelected: (Point) -> Unit,
    point1: Point?,
    point2: Point?,
    places: List<Places>,
    showPlaceMarkers: Boolean,
    food: List<Food>,
    showFoodMarkers: Boolean,
    selectedPlaces: Set<Places>,
    multiRoutePoints: List<Point>,
    clusterColors: Map<Point, Color> = emptyMap()
) {
    val context = LocalContext.current

    val mapRealSize = remember {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(context.resources, R.drawable.map, opts)
        IntSize(opts.outWidth, opts.outHeight)
    }

    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var zoom by remember { mutableStateOf(2f) }

    val bitmapData = BitmapProvider.getBitmap()
    val bitmapWidth = if (bitmapData.isNotEmpty()) bitmapData[0].size else 0
    val bitmapHeight = bitmapData.size

    val minZoom = 2f
    val maxZoom = 5f

    val displayedImageSize = remember(containerSize, mapRealSize) {
        if (containerSize.width > 0 && containerSize.height > 0 &&
            mapRealSize.width > 0 && mapRealSize.height > 0) {
            val scaleFactor = minOf(
                containerSize.width.toFloat() / mapRealSize.width,
                containerSize.height.toFloat() / mapRealSize.height
            )
            IntSize(
                (mapRealSize.width * scaleFactor).toInt(),
                (mapRealSize.height * scaleFactor).toInt()
            )
        } else IntSize.Zero
    }

    val imageOffsetX = (containerSize.width - displayedImageSize.width) / 2f
    val imageOffsetY = (containerSize.height - displayedImageSize.height) / 2f

    val maxOffsetX = remember(containerSize, displayedImageSize, zoom) {
        if (containerSize.width > 0 && displayedImageSize.width > 0) {
            ((displayedImageSize.width * zoom - containerSize.width) / 2f).coerceAtLeast(0f)
        } else 0f
    }

    val maxOffsetY = remember(containerSize, displayedImageSize, zoom) {
        if (containerSize.height > 0 && displayedImageSize.height > 0) {
            ((displayedImageSize.height * zoom - containerSize.height) / 2f).coerceAtLeast(0f)
        } else 0f
    }

    var isSelectingMode by remember { mutableStateOf(false) }

    LaunchedEffect(selectingPoint) {
        isSelectingMode = selectingPoint != null
    }

    val multiRoute = remember(multiRoutePoints) {
        if (multiRoutePoints.size < 2) {
            emptyList()
        } else {
            try {
                val fullRoute = mutableListOf<Offset>()

                for (i in 0 until multiRoutePoints.size - 1) {
                    val start = multiRoutePoints[i]
                    val end = multiRoutePoints[i + 1]

                    val segmentRoute = getAStar(start, end)

                    fullRoute.addAll(segmentRoute)
                }

                if (multiRoutePoints.isNotEmpty()) {
                    val last = multiRoutePoints.last()
                    val first = multiRoutePoints.first()
                    val closingRoute = getAStar(last, first)
                    fullRoute.addAll(closingRoute)
                }

                fullRoute
            } catch (e: Exception) {
                Log.e(TAG, "Ошибка построения маршрута: ${e.message}")
                emptyList()
            }
        }
    }

    val twoPointRoute = remember(point1, point2) {
        if (point1 != null && point2 != null && bitmapData.isNotEmpty()) {
            try {
                getAStar(point1, point2)
            } catch (e: Exception) {
                Log.e(TAG, "Ошибка построения маршрута: ${e.message}")
                emptyList()
            }
        } else {
            emptyList()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { containerSize = it }
            .graphicsLayer {
                scaleX = zoom
                scaleY = zoom
                translationX = offsetX
                translationY = offsetY
            }
    ) {
        Image(
            painter = painterResource(id = R.drawable.map),
            contentDescription = "Карта",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isSelectingMode) {
                    if (isSelectingMode) {
                        detectTapGestures { offset ->
                            if (displayedImageSize.width == 0 || displayedImageSize.height == 0 ||
                                bitmapHeight == 0 || bitmapWidth == 0)
                                return@detectTapGestures

                            val imageX = offset.x - imageOffsetX
                            val imageY = offset.y - imageOffsetY

                            if (imageX < 0 || imageX > displayedImageSize.width ||
                                imageY < 0 || imageY > displayedImageSize.height)
                                return@detectTapGestures

                            val scaleX = bitmapWidth.toFloat() / displayedImageSize.width
                            val scaleY = bitmapHeight.toFloat() / displayedImageSize.height

                            val xPoint = (imageX * scaleX).toInt().coerceIn(0, bitmapWidth - 1)
                            val yPoint = (imageY * scaleY).toInt().coerceIn(0, bitmapHeight - 1)

                            val point = Point(xPoint, yPoint)

                            Log.d(TAG, "Выбрана точка $selectingPoint: $point")
                            onPointSelected(point)
                        }
                    } else {
                        detectTransformGestures { centroid, pan, zoomChange, _ ->
                            if (zoomChange != 1f) {
                                val newZoom = (zoom * zoomChange).coerceIn(minZoom, maxZoom)
                                val zoomFactor = newZoom / zoom

                                offsetX = (offsetX - centroid.x) * zoomFactor + centroid.x
                                offsetY = (offsetY - centroid.y) * zoomFactor + centroid.y

                                zoom = newZoom
                            }
                            if (pan != Offset.Zero) {
                                val scrollSpeedMultiplier = 3.0f
                                val adjustedPanX = pan.x * scrollSpeedMultiplier / zoom
                                val adjustedPanY = pan.y * scrollSpeedMultiplier / zoom
                                offsetX = (offsetX + adjustedPanX).coerceIn(-maxOffsetX, maxOffsetX)
                                offsetY = (offsetY + adjustedPanY).coerceIn(-maxOffsetY, maxOffsetY)
                            }
                        }
                    }
                }
        )

        // Маркеры мест
        if (showPlaceMarkers && bitmapWidth > 0 && bitmapHeight > 0 && displayedImageSize.width > 0) {
            val scaleX = displayedImageSize.width.toFloat() / bitmapWidth
            val scaleY = displayedImageSize.height.toFloat() / bitmapHeight

            places.forEach { place ->
                val isSelected = place in selectedPlaces
                val markerColor = if (isSelected) Color(0xFF5c90cc) else Color(0xFF2F6FB7)

                PlaceMarker(
                    title = place.title,
                    icon = Icons.Default.LocationOn,
                    tintColor = markerColor,
                    x = place.coord.x * scaleX + imageOffsetX,
                    y = place.coord.y * scaleY + imageOffsetY,
                    isSelected = isSelected
                )
            }
        }

        // Маркеры еды
        if (showFoodMarkers && bitmapWidth > 0 && bitmapHeight > 0 && displayedImageSize.width > 0) {
            val scaleX = displayedImageSize.width.toFloat() / bitmapWidth
            val scaleY = displayedImageSize.height.toFloat() / bitmapHeight

            if (showFoodMarkers) {
                food.forEach { item ->
                    val color = clusterColors[item.coord] ?: Color(0xFF83c1e5)

                    PlaceMarker(
                        title = item.title,
                        icon = Icons.Default.Fastfood,
                        tintColor = color,
                        x = item.coord.x * scaleX + imageOffsetX,
                        y = item.coord.y * scaleY + imageOffsetY,
                        markerSize = 12,
                        isSelected = false
                )
            }
        }

        // ОТРИСОВКА МАРШРУТА МЕЖДУ ДВУМЯ ТОЧКАМИ
        if (twoPointRoute.isNotEmpty()) {
            DrawTheWay(
                roints = twoPointRoute,
                bitmapWidth = bitmapWidth,
                bitmapHeight = bitmapHeight,
                imageOffsetX = imageOffsetX,
                imageOffsetY = imageOffsetY,
                displayedImageSize = displayedImageSize
            )
        }

        // ОТРИСОВКА МАРШРУТА МЕЖДУ НЕСКОЛЬКИМИ МЕСТАМИ
        if (multiRoute.isNotEmpty()) {
            DrawTheWay(
                roints = multiRoute,
                bitmapWidth = bitmapWidth,
                bitmapHeight = bitmapHeight,
                imageOffsetX = imageOffsetX,
                imageOffsetY = imageOffsetY,
                displayedImageSize = displayedImageSize
            )
        }
    }
}}