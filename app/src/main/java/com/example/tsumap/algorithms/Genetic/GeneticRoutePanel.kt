package com.example.tsumap.UImap

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tsumap.Food

@Composable
fun GeneticRoutePanel(
    isRunning: Boolean,
    currentGeneration: Int,
    totalGenerations: Int,
    bestDistance: Double,
    bestWalkingTime: Double,
    bestRoute: List<Int>,
    foodList: List<Food>,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = if (totalGenerations > 0) {
        currentGeneration.toFloat() / totalGenerations.toFloat()
    } else 0f

    val infiniteTransition = rememberInfiniteTransition()
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        )
    )

    val pulseColor by infiniteTransition.animateColor(
        initialValue = Color(0xFF2F6FB7),
        targetValue = Color(0xFF64B5F6),
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        )
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 10.dp,
        color = Color(0xFFf8f9fa)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Psychology,
                        null,
                        tint = if (isRunning) pulseColor else Color(0xFF557E57),
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (isRunning) "Генетический алгоритм…" else "Маршрут найден!",
                        fontWeight = FontWeight.Bold,
                        color = if (isRunning) Color(0xFF2F6FB7) else Color(0xFF557E57),
                        fontSize = 15.sp
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Default.Close, null, tint = Color(0xFF999999))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF2F6FB7),
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (isRunning) pulseColor else Color(0xFF4C794F),
                    trackColor = Color(0xFFe0e0e0),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatCard(
                    Icons.Default.DirectionsWalk,
                    "Расстояние",
                    "${"%.0f".format(bestDistance * 10)} м",
                    Color(0xFF4B754B)
                )
                StatCard(
                    Icons.Default.Timer,
                    "В пути",
                    "${"%.1f".format(bestWalkingTime)} мин",
                    Color(0xFF916A3D)
                )
                StatCard(
                    Icons.Default.Store,
                    "Заведений",
                    "${bestRoute.size}",
                    Color(0xFF2196F3)
                )
            }

            if (bestRoute.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Маршрут:",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF888888)
                )
                Spacer(modifier = Modifier.height(6.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    itemsIndexed(bestRoute) { index, routeIdx ->
                        val food = foodList.getOrNull(routeIdx)
                        if (food != null) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF2F6FB7).copy(alpha = 0.1f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .background(Color(0xFF2F6FB7), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "${index + 1}",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        food.title,
                                        fontSize = 12.sp,
                                        color = Color(0xFF2F6FB7),
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        if (index < bestRoute.size - 1) {
                            Icon(
                                Icons.Default.ArrowForward,
                                null,
                                tint = Color(0xFFcccccc),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(color.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, fontWeight = FontWeight.Bold, color = color, fontSize = 14.sp)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF999999))
    }
}
data class GeneticRouteState(
    val isRunning: Boolean = false,
    val currentGeneration: Int = 0,
    val totalGenerations: Int = 2000,
    val bestDistance: Double = 0.0,
    val bestWalkingTime: Double = 0.0,
    val bestRoute: List<Int> = emptyList()
)