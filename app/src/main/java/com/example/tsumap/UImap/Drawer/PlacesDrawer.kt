package com.example.tsumap.UImap.Drawer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.tsumap.Places

@Composable
fun PlacesDrawerContent(
    places: List<Places>,
    selectedPlaces: Set<Places>,
    onPlaceToggle: (Places) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onBuildRoute: () -> Unit,
    onClose: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .fillMaxHeight(),
        shape = RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp),
        color = Color(0xFFd4e0e8),
        shadowElevation = 16.dp
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFf3f3f3))
                    .padding(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Интересные места",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFF2F6FB7)
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(50.dp)
                            .background(Color(0xFFd4e0e8), CircleShape)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Закрыть",
                            tint = Color.White
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Кнопка Все
                Button(
                    onClick = onSelectAll,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2F6FB7),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Default.SelectAll,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Все", style = MaterialTheme.typography.labelSmall)
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Кнопка "Сброс
                Button(
                    onClick = onClearSelection,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFd4e0e8),
                        contentColor = Color(0xFF2F6FB7)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Сброс", style = MaterialTheme.typography.labelSmall)
                }
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(
                    items = places,
                    key = { it.name }
                ) { place ->
                    val isSelected = place in selectedPlaces

                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = place.title,
                                tint = if (isSelected) Color(0xFF2F6FB7) else Color(0xFFc1dae9)
                            )
                        },
                        label = {
                            Text(
                                place.title,
                                color = Color(0xFF2F6FB7),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        selected = isSelected,
                        onClick = { onPlaceToggle(place) },
                        modifier = Modifier.padding(horizontal = 12.dp),
                        colors = NavigationDrawerItemDefaults.colors(
                            unselectedContainerColor = Color.Transparent,
                            selectedContainerColor = Color(0xFFd4e0e8).copy(alpha = 0.5f)
                        )
                    )
                }
            }
            // Кнопка построения маршрута
            val canBuildRoute = selectedPlaces.size >= 2

            Button(
                onClick = onBuildRoute,
                enabled = canBuildRoute,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (canBuildRoute) Color(0xFF2F6FB7) else Color(0xFFd4e0e8),
                    contentColor = if (canBuildRoute) Color.White else Color(0xFF2F6FB7).copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 8.dp)
            ) {
                Icon(
                    Icons.Default.Route,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (selectedPlaces.isEmpty()) "Выберите места"
                    else if (selectedPlaces.size == 1) "Выберите еще место"
                    else "Построить маршрут (${selectedPlaces.size})"
                )
            }
        }
    }
}