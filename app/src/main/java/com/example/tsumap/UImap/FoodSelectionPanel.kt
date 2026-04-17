package com.example.tsumap.UImap

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tsumap.Food
import com.example.tsumap.MealType
import com.example.tsumap.algorithms.Genetic.FoodSelector
import java.time.LocalTime


@Composable
fun FoodSelectionBottomSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    onBuildRoute: (List<String>) -> Unit
) {
    val currentTime = remember { LocalTime.now() }
    val foodSelector = remember(currentTime) { FoodSelector(currentTime) }

    var selectedMealType by remember { mutableStateOf<MealType?>(null) }
    var selectedDishes by remember { mutableStateOf(setOf<String>()) }

    val allDishes = remember { foodSelector.getAllDishes() }

    val selectionResult = remember(selectedDishes) {
        if (selectedDishes.isNotEmpty()) {
            foodSelector.selectEstablishments(selectedDishes.toList())
        } else null
    }

    LaunchedEffect(selectedMealType) {
        selectedMealType?.let { meal ->
            if (meal != MealType.CUSTOM) {
                val available = foodSelector.getAvailableDishes()
                selectedDishes = meal.dishes.filter { it in available.keys }.toSet()
            } else {
                selectedDishes = emptySet()
            }
        }
    }

    LaunchedEffect(visible) {
        if (!visible) {
            selectedMealType = null
            selectedDishes = emptySet()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.75f)
                    .clickable(enabled = false) {}, // блокируем клик сквозь
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                shadowElevation = 16.dp,
                color = Color(0xFFf8f9fa)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                            .width(40.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0xFFcccccc))
                            .align(Alignment.CenterHorizontally)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(0xFF2F6FB7).copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Fastfood,
                                    null,
                                    tint = Color(0xFF2F6FB7),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "Что хотите поесть?",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2F6FB7)
                                )
                                Text(
                                    "Выберите блюда → построим маршрут",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF888888)
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                Icons.Default.Close, null,
                                tint = Color(0xFF999999)
                            )
                        }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFe8f4fd)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Schedule, null,
                                tint = Color(0xFF2F6FB7), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Сейчас: ${currentTime} • Скорость: 5 км/ч",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF2F6FB7)
                            )
                        }
                    }

                    Text(
                        "Приём пищи:",
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF2F6FB7),
                        modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(MealType.entries.toList()) { mealType ->
                            val isSelected = selectedMealType == mealType
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedMealType = if (isSelected) null else mealType
                                },
                                label = { Text(mealType.displayName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF2F6FB7),
                                    selectedLabelColor = Color.White,
                                    containerColor = Color(0xFFe8f4fd),
                                    labelColor = Color(0xFF2F6FB7)
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Блюда (${selectedDishes.size} выбрано):",
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF2F6FB7)
                        )
                        if (selectedDishes.isNotEmpty()) {
                            TextButton(onClick = {
                                selectedDishes = emptySet()
                                selectedMealType = null
                            }) {
                                Text("Сбросить", color = Color(0xFFA17C42))
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        val categories = mapOf(
                            "Горячее" to listOf("Горячий обед", "Паста", "Лапша", "Рис", "Томям", "Пельмени", "Борщ"),
                            "Фастфуд" to listOf("Бургер", "Картошка фри", "Наггетсы", "Пицца"),
                            "Завтрак" to listOf("Завтрак", "Омлет", "Бутерброд", "Каша", "Блины"),
                            "Выпечка" to listOf("Выпечка", "Круассан", "Пироги", "Десерт"),
                            "Салаты и супы" to listOf("Салат", "Суп", "Холодный обед"),
                            "Другое" to listOf("Деликатес", "Суши", "Роллы", "Спринг-роллы", "Мороженое"),
                            "Напитки" to listOf("Кофе", "Чай", "Капучино", "Латте", "Кола", "Компот")
                        )

                        categories.forEach { (category, dishes) ->
                            val availableDishes = dishes.filter { it in allDishes }
                            if (availableDishes.isNotEmpty()) {
                                item {
                                    Text(
                                        category,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFF5c90cc),
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                                    )
                                }

                                items(availableDishes) { dish ->
                                    val isSelected = dish in selectedDishes
                                    val foodPlaces = foodSelector.getAvailableDishes()[dish] ?: emptyList()

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (isSelected) Color(0xFF2F6FB7).copy(alpha = 0.08f)
                                                else Color.Transparent
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) Color(0xFF2F6FB7)
                                                else Color(0xFFe0e0e0),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable {
                                                selectedDishes = if (isSelected) {
                                                    selectedDishes - dish
                                                } else {
                                                    selectedDishes + dish
                                                }
                                            }
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = isSelected,
                                            onCheckedChange = { checked ->
                                                selectedDishes = if (checked) {
                                                    selectedDishes + dish
                                                } else {
                                                    selectedDishes - dish
                                                }
                                            },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = Color(0xFF2F6FB7),
                                                uncheckedColor = Color(0xFFc1dae9)
                                            ),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                dish,
                                                fontWeight = if (isSelected) FontWeight.Bold
                                                else FontWeight.Normal,
                                                color = Color(0xFF2F6FB7),
                                                fontSize = 14.sp
                                            )
                                            Text(
                                                "В: ${foodPlaces.joinToString(", ") { it.title }}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF999999),
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item { Spacer(modifier = Modifier.height(4.dp)) }
                    }

                    if (selectionResult != null && selectedDishes.isNotEmpty()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFe8f5e9)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    "Маршрут: ${selectionResult.selectedFoods.size} завед.",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF39603A),
                                    fontSize = 13.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))

                                selectionResult.selectedFoods.forEach { (food, dishes) ->
                                    val minutesLeft = food.minutesUntilClose(currentTime)
                                    val urgencyColor = when {
                                        minutesLeft <= 30 -> Color(0xFF8C6228)
                                        minutesLeft <= 60 -> Color(0xFF8A803C)
                                        else -> Color(0xFF406E42)
                                    }

                                    Row(
                                        modifier = Modifier.padding(vertical = 1.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "• ${food.title}",
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            "(${dishes.joinToString()})",
                                            fontSize = 11.sp,
                                            color = Color(0xFF888888)
                                        )
                                        Spacer(modifier = Modifier.weight(1f))
                                        Text(
                                            "${minutesLeft}мин",
                                            fontSize = 11.sp,
                                            color = urgencyColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                if (selectionResult.unavailableDishes.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        "Нет в наличии: ${selectionResult.unavailableDishes.joinToString()}",
                                        fontSize = 11.sp,
                                        color = Color(0xFF795E3B)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (selectedDishes.isNotEmpty()) {
                                onBuildRoute(selectedDishes.toList())
                                onDismiss()
                            }
                        },
                        enabled = selectedDishes.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2F6FB7),
                            disabledContainerColor = Color(0xFFcccccc)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Route, null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Построить маршрут",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun FoodFabButton(
    onClick: () -> Unit,
    isGeneticRunning: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            onClick = onClick,
            modifier = Modifier
                .size(56.dp)
                .shadow(8.dp, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            color = if (isGeneticRunning) Color(0xFF4CAF50) else Color(0xFF2F6FB7),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    if (isGeneticRunning) Icons.Default.Route else Icons.Default.Restaurant,
                    contentDescription = "Выбрать еду",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF2F6FB7).copy(alpha = 0.9f),
        ) {
            Text(
                if (isGeneticRunning) "Маршрут" else "Еда",
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}