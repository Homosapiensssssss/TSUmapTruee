package com.example.tsumap.algorithms.AntCommune

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import android.graphics.Point
import androidx.compose.ui.geometry.Offset
import com.example.tsumap.Places
import com.example.tsumap.algorithms.BitmapProvider
import com.example.tsumap.algorithms.AntCommune.AntColonyGridTSP
import com.example.tsumap.map.getAStar

@Composable
fun MultiRouteInfoPanel(
    selectedPlaces: Set<Places>,
    routePoints: List<Point>,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isCollapsed by remember { mutableStateOf(false) }

    // ── Свёрнутая версия: кнопка-таблетка ──
    if (isCollapsed) {
        Surface(
            onClick = { isCollapsed = false },
            modifier = modifier,
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 8.dp,
            color = Color(0xFF2F6FB7)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Route,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    "Маршрут (${selectedPlaces.size} мест)",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium
                )
                Icon(
                    Icons.Default.ExpandLess,
                    contentDescription = "Развернуть",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        return
    }

    // ── Развёрнутая версия: полная панель ──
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
            // Заголовок с кнопкой сворачивания и закрытия
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.Route,
                        contentDescription = null,
                        tint = Color(0xFF2F6FB7)
                    )
                    Text(
                        text = "Маршрут построен",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF2F6FB7)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Кнопка сворачивания
                    IconButton(
                        onClick = { isCollapsed = true },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            Icons.Default.ExpandMore,
                            contentDescription = "Свернуть",
                            tint = Color(0xFF2F6FB7),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Кнопка закрытия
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
            }

            // Список выбранных мест (с прокруткой если много)
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Порядок посещения:",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF2F6FB7)
                )

                LazyColumn(
                    modifier = Modifier
                        .heightIn(max = 200.dp),  // Ограничиваем высоту
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    itemsIndexed(selectedPlaces.toList()) { index, place ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFd4e0e8), RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "${index + 1}.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF2F6FB7)
                            )
                            Text(
                                text = place.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF2F6FB7)
                            )
                        }
                    }
                }
            }
        }
    }
}