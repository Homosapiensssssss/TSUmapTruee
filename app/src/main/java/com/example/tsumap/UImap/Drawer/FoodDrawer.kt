package com.example.tsumap.UImap

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tsumap.algorithms.Tree.DecisionTree
import com.example.tsumap.algorithms.Tree.TreeNode

// Пример csv по умолчанию
private val DEFAULT_CSV = """
location,budget,time_available,food_type,queue_tolerance,weather,recommended_place
main_building,low,short,snack,low,good,Main_Cafeteria
main_building,medium,medium,full_meal,medium,good,Yarche
second_building,high,medium,coffee,high,good,Second_Building_Cafe
bus_stop,low,very_short,coffee,low,bad,Bus_Stop_Coffee
campus_center,high,medium,pancakes,high,good,Siberian_Pancakes
main_building,medium,short,coffee,medium,good,Starbooks
second_building,low,short,snack,low,bad,Vending_Machine
campus_center,medium,medium,full_meal,medium,good,Main_Cafeteria
bus_stop,medium,short,coffee,medium,bad,Bus_Stop_Coffee
main_building,high,medium,full_meal,high,good,Yarche
campus_center,low,short,snack,low,good,Vending_Machine
second_building,medium,short,full_meal,medium,good,Second_Building_Cafe
bus_stop,high,medium,coffee,high,good,Starbooks
main_building,low,very_short,coffee,low,bad,Bus_Stop_Coffee
campus_center,high,medium,pancakes,medium,good,Siberian_Pancakes
""".trimIndent()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodDrawerContent(onClose: () -> Unit) {

    var csvText by remember { mutableStateOf(DEFAULT_CSV) }
    var showCsvEditor by remember { mutableStateOf(false) }

    var treeRoot by remember { mutableStateOf<TreeNode?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showTree by remember { mutableStateOf(false) }

    var location by remember { mutableStateOf("") }
    var budget by remember { mutableStateOf("") }
    var timeAvailable by remember { mutableStateOf("") }
    var foodType by remember { mutableStateOf("") }
    var queueTolerance by remember { mutableStateOf("") }
    var weather by remember { mutableStateOf("") }

    var prediction by remember { mutableStateOf<String?>(null) }
    var trace by remember { mutableStateOf<List<String>>(emptyList()) }
    var predictionError by remember { mutableStateOf<String?>(null) }

    val validLocations = listOf("main_building", "second_building", "bus_stop", "campus_center")
    val validBudgets = listOf("low", "medium", "high")
    val validTimes = listOf("very_short", "short", "medium")
    val validFoodTypes = listOf("coffee", "pancakes", "full_meal", "snack")
    val validQueueTolerances = listOf("low", "medium", "high")
    val validWeathers = listOf("good", "bad")

    val placeNames = mapOf(
        "Starbooks" to "Starbooks (Кофейня)",
        "Siberian_Pancakes" to "Сибирские Блины",
        "Main_Cafeteria" to "Главная Столовая",
        "Yarche" to "Ярче (Столовая)",
        "Bus_Stop_Coffee" to "Кофе у Остановки",
        "Second_Building_Cafe" to "Кафе во Втором Корпусе",
        "Vending_Machine" to "Торговый Автомат"
    )

    // построить дерево из текущего csvText
    fun buildTree() {
        try {
            if (csvText.isBlank()) {
                errorMessage = "CSV данные пусты"
                return
            }
            val (trainingData, featureNames) = DecisionTree.parseCSV(csvText)
            if (trainingData.isEmpty() || featureNames.isEmpty()) {
                errorMessage = "Недостаточно данных для построения дерева"
                return
            }
            treeRoot = DecisionTree.build(trainingData, featureNames.toSet())
            errorMessage = null
            // сброс предыдущего результата
            prediction = null
            trace = emptyList()
            predictionError = null
        } catch (e: Exception) {
            errorMessage = "Ошибка: ${e.message}"
            treeRoot = null
        }
    }

    fun makePrediction() {
        predictionError = null
        prediction = null
        trace = emptyList()

        if (treeRoot == null) {
            predictionError = "Сначала постройте дерево"
            return
        }
        if (location.isBlank() || budget.isBlank() || timeAvailable.isBlank() ||
            foodType.isBlank() || queueTolerance.isBlank() || weather.isBlank()
        ) {
            predictionError = "Заполните все поля"
            return
        }

        fun <T> check(value: T, allowed: List<T>, name: String): String? =
            if (value !in allowed) "Неверное значение «$name». Допустимо: ${allowed.joinToString()}" else null

        val err = check(location, validLocations, "location")
            ?: check(budget, validBudgets, "budget")
            ?: check(timeAvailable, validTimes, "time_available")
            ?: check(foodType, validFoodTypes, "food_type")
            ?: check(queueTolerance, validQueueTolerances, "queue_tolerance")
            ?: check(weather, validWeathers, "weather")

        if (err != null) { predictionError = err; return }

        try {
            val input = mapOf(
                "location" to location,
                "budget" to budget,
                "time_available" to timeAvailable,
                "food_type" to foodType,
                "queue_tolerance" to queueTolerance,
                "weather" to weather
            )
            val traceList = mutableListOf<String>()
            val result = DecisionTree.predictWithTrace(treeRoot!!, input, traceList)
            prediction = result
            trace = traceList
        } catch (e: Exception) {
            predictionError = "Ошибка предсказания: ${e.message}"
        }
    }

    //полный сброс
    fun resetAll() {
        csvText = DEFAULT_CSV
        showCsvEditor = false
        treeRoot = null
        errorMessage = null
        showTree = false
        location = ""; budget = ""; timeAvailable = ""
        foodType = ""; queueTolerance = ""; weather = ""
        prediction = null; trace = emptyList(); predictionError = null
        buildTree()                          // перестроить с дефолтом
    }

    LaunchedEffect(Unit) { buildTree() }


    Surface(
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .fillMaxHeight(),
        shape = RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp),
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
                        "Выбери место",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFF2F6FB7)
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(50.dp)
                            .background(Color(0xFFd4e0e8), CircleShape)
                    ) {
                        Icon(Icons.Default.Close, "Закрыть", tint = Color.White)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {

                treeRoot?.let {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF83c1e5))
                        Spacer(Modifier.width(8.dp))
                        Text("Дерево решений построено", color = Color(0xFF83c1e5))
                    }
                    Spacer(Modifier.height(8.dp))
                }

                errorMessage?.let {
                    Text("$it", color = Color.Red, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showCsvEditor = !showCsvEditor },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (showCsvEditor) Color(0xFFd89a74) else Color(0xFF83c1e5),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            if (showCsvEditor) Icons.Default.VisibilityOff
                            else Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (showCsvEditor) "Скрыть" else "Изменить",
                            fontSize = 13.sp
                        )
                    }

                    Button(
                        onClick = { buildTree() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2F6FB7),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Refresh, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Перестроить", fontSize = 13.sp)
                    }
                }

                AnimatedVisibility(visible = showCsvEditor) {
                    Column {
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = csvText,
                            onValueChange = { csvText = it },
                            label = { Text("CSV обучающая выборка") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 120.dp, max = 300.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF2F6FB7),
                                unfocusedBorderColor = Color(0xFF83c1e5)
                            )
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Формат: location,budget,time_available,food_type,queue_tolerance,weather,recommended_place",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }

                if (treeRoot != null) {
                    Spacer(Modifier.height(16.dp))
                    Divider(color = Color(0xFF2F6FB7), thickness = 1.dp)
                    Spacer(Modifier.height(16.dp))

                    Text(
                        "Выбери параметры",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF2F6FB7),
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    DropdownField("Где ты находишься?", location, validLocations) { location = it }
                    Spacer(Modifier.height(8.dp))
                    DropdownField("Твой бюджет", budget, validBudgets) { budget = it }
                    Spacer(Modifier.height(8.dp))
                    DropdownField("Сколько есть времени?", timeAvailable, validTimes) { timeAvailable = it }
                    Spacer(Modifier.height(8.dp))
                    DropdownField("Что хочешь?", foodType, validFoodTypes) { foodType = it }
                    Spacer(Modifier.height(8.dp))
                    DropdownField("Готов ждать очередь?", queueTolerance, validQueueTolerances) { queueTolerance = it }
                    Spacer(Modifier.height(8.dp))
                    DropdownField("Погода", weather, validWeathers) { weather = it }

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = ::makePrediction,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFd89a74),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Restaurant, null)
                        Spacer(Modifier.width(4.dp))
                        Text("Получить рекомендацию")
                    }

                    predictionError?.let {
                        Spacer(Modifier.height(8.dp))
                        Text("$it", color = Color(0xFFd89a74), style = MaterialTheme.typography.bodySmall)
                    }

                    //карточка результата
                    prediction?.let { result ->
                        Spacer(Modifier.height(16.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFfdd9b5)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "Рекомендация:",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = placeNames[result] ?: result,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    "Путь решения:",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White
                                )
                                Spacer(Modifier.height(8.dp))
                                trace.forEachIndexed { idx, step ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp)
                                    ) {
                                        Box(
                                            Modifier
                                                .size(24.dp)
                                                .background(Color.White, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                "${idx + 1}",
                                                color = Color(0xFFfdd9b5),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(step, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }

                //сброс
                Spacer(Modifier.height(16.dp))
                OutlinedButton(
                    onClick = ::resetAll,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFd32f2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.RestartAlt, null, tint = Color(0xFFd89a74))
                    Spacer(Modifier.width(4.dp))
                    Text("Сбросить всё", color = Color(0xFFd89a74))
                }

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownField(
    label: String,
    value: String,
    options: List<String>,
    onValueChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF2F6FB7),
                unfocusedBorderColor = Color(0xFF83c1e5)
            )
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = { onValueChange(option); expanded = false },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}