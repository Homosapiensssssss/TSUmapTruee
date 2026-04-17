package com.example.tsumap.UImap

import android.graphics.Point
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.tsumap.Food
import com.example.tsumap.Places
import com.example.tsumap.UImap.Drawer.PlacesDrawerContent
import com.example.tsumap.algorithms.AntCommune.MultiRouteInfoPanel
import com.example.tsumap.algorithms.Cluster.StartKlasterising
import com.example.tsumap.algorithms.Genetic.GeneticAlgorithm
import com.example.tsumap.algorithms.Genetic.FoodSelector
import com.example.tsumap.algorithms.Genetic.distanceCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalTime

enum class BottomNavItem(
    val title: String,
    val icon: ImageVector
) {
    Food("Еда", Icons.Default.Fastfood),
    Home("Главная", Icons.Default.Home),
    Places("Интересности", Icons.Default.Place)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    var selectedPoint1 by remember { mutableStateOf<Point?>(null) }
    var selectedPoint2 by remember { mutableStateOf<Point?>(null) }
    var isSelectingPoint by remember { mutableStateOf<Int?>(null) }
    var selectedBottomTab by remember { mutableStateOf(BottomNavItem.Home) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }

    var showRoutePanel by remember { mutableStateOf(false) }
    var isFoodDrawerOpen by remember { mutableStateOf(false) }
    var isPlacesDrawerOpen by remember { mutableStateOf(false) }

    var showPlaceMarkers by remember { mutableStateOf(true) }
    var showFoodMarkers by remember { mutableStateOf(true) }

    var selectedPlaces by remember { mutableStateOf(setOf<Places>()) }
    var showMultiRoutePanel by remember { mutableStateOf(false) }
    var multiRoutePoints by remember { mutableStateOf<List<Point>>(emptyList()) }

    var isRoutePanelCollapsed by remember { mutableStateOf(false) }

    var isClusteringMode by remember { mutableStateOf(false) }
    var clusterColors by remember { mutableStateOf<Map<Point, Color>>(emptyMap()) }

    // ===== ГЕНЕТИЧЕСКИЙ АЛГОРИТМ: СОСТОЯНИЕ =====
    var showFoodSelector by remember { mutableStateOf(false) }
    var showGeneticPanel by remember { mutableStateOf(false) }
    var geneticRouteState by remember {
        mutableStateOf(
            GeneticRouteState(
                isRunning = false,
                currentGeneration = 0,
                totalGenerations = 2000,
                bestDistance = 0.0,
                bestWalkingTime = 0.0,
                bestRoute = emptyList()
            )
        )
    }
    var selectedFoodForRoute by remember { mutableStateOf<List<Food>>(emptyList()) }

    val scope = rememberCoroutineScope()

    fun startClustering() {
        val foodPoints = Food.entries.map { it.coord }
        if (foodPoints.size >= 2) {
            val resultClusters = StartKlasterising(foodPoints)

            val colors = listOf(
                Color(0xFFD0C679),
                Color(0xFF2196F3),
                Color(0xFF71B273),
                Color(0xFF00BCD4),
                Color(0xFF795548),
                Color(0xFF607D8B),
                Color(0xFF965C2C)
            )

            val colorMap = mutableMapOf<Point, Color>()
            resultClusters.forEachIndexed { index, cluster ->
                val color = colors.getOrElse(index) { Color(0xFF7E694A) }
                cluster.Points.forEach { point ->
                    colorMap[point] = color
                }
            }
            clusterColors = colorMap
            isClusteringMode = true
        }
    }

    fun resetClustering() {
        isClusteringMode = false
        clusterColors = emptyMap()
    }

    fun resetRoutePoints() {
        selectedPoint1 = null
        selectedPoint2 = null
        isSelectingPoint = null
        isRoutePanelCollapsed = false
    }

    fun resetMultiRoute() {
        selectedPlaces = emptySet()
        multiRoutePoints = emptyList()
        showMultiRoutePanel = false
    }

    // Запуск генетического алгоритма
    fun startGeneticRoute(selectedDishes: List<String>) {
        val currentTime = LocalTime.now()
        val selector = FoodSelector(currentTime)
        val result = selector.selectEstablishments(selectedDishes)

        if (result.selectedFoods.isEmpty()) return

        val foods = result.selectedFoods.keys.toList()

        showGeneticPanel = true
        selectedFoodForRoute = foods

        scope.launch(Dispatchers.Default) {
            geneticRouteState = geneticRouteState.copy(isRunning = true)

            val cities = foods.map {
                androidx.compose.ui.geometry.Offset(it.coord.x.toFloat(), it.coord.y.toFloat())
            }

            for (i in cities.indices) {
                for (j in cities.indices) {
                    if (i != j) {
                        val dx = cities[i].x - cities[j].x
                        val dy = cities[i].y - cities[j].y
                        distanceCache[i to j] = Math.sqrt((dx * dx + dy * dy).toDouble())
                    }
                }
            }

            val ga = GeneticAlgorithm(
                cities = cities,
                neededIndices = foods.indices.toList(),
                foodList = foods,
                currentTime = currentTime,
                populationSize = 300,
                generations = 2000,
                mutationRate = 0.05,
                elitismCount = 2,
                onProgress = { gen, best ->
                    geneticRouteState = geneticRouteState.copy(
                        currentGeneration = gen,
                        bestDistance = best.distance,
                        bestWalkingTime = best.walkingTimeMinutes,
                        bestRoute = best.route
                    )
                }
            )

            val best = ga.run()
            geneticRouteState = geneticRouteState.copy(
                isRunning = false,
                bestRoute = best.route,
                bestDistance = best.distance,
                bestWalkingTime = best.walkingTimeMinutes
            )
        }
    }

    fun resetGeneticRoute() {
        showGeneticPanel = false
        selectedFoodForRoute = emptyList()
        geneticRouteState = GeneticRouteState(
            isRunning = false,
            currentGeneration = 0,
            totalGenerations = 2000,
            bestDistance = 0.0,
            bestWalkingTime = 0.0,
            bestRoute = emptyList()
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                Surface(
                    shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                    shadowElevation = 10.dp,
                    color = Color(0xFFf3f3f3),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TopAppBar(
                        title = {
                            if (isSearchActive) {
                                TextField(
                                    shape = RoundedCornerShape(8.dp),
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = { Text("Поиск...") },
                                    singleLine = true,
                                    colors = TextFieldDefaults.colors(
                                        focusedTextColor = Color(0xFF2F6FB7),
                                        unfocusedTextColor = Color(0xFF2F6FB7),
                                        focusedContainerColor = Color(0xFFd4e0e8),
                                        unfocusedContainerColor = Color(0xFFd4e0e8),
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp)
                                        .background(Color(0xFFd4e0e8), RoundedCornerShape(16.dp))
                                )
                            }
                        },
                        navigationIcon = {
                            if (!isSearchActive) {
                                IconButton(onClick = { isSearchActive = true }) {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = "Поиск",
                                        tint = Color(0xFF2F6FB7)
                                    )
                                }
                            }
                        },
                        actions = {
                            if (isSearchActive) {
                                IconButton(onClick = {
                                    isSearchActive = false
                                    searchQuery = ""
                                }) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Закрыть поиск",
                                        tint = Color(0xFF2F6FB7)
                                    )
                                }
                            } else {
                                // Кнопка кластеризации
                                IconButton(
                                    onClick = {
                                        if (isClusteringMode) {
                                            resetClustering()
                                        } else {
                                            startClustering()
                                        }
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Palette,
                                        contentDescription = "Кластеризация",
                                        tint = if (isClusteringMode) Color(0xFF49804C) else Color(0xFF2F6FB7)
                                    )
                                }

                                IconButton(onClick = { showFoodMarkers = !showFoodMarkers }) {
                                    Icon(
                                        if (showFoodMarkers) Icons.Default.Fastfood else Icons.Default.RestaurantMenu,
                                        contentDescription = "Показать еду",
                                        tint = if (showFoodMarkers) Color(0xFF83c1e5) else Color(0xFF2F6FB7)
                                    )
                                }
                                IconButton(onClick = { showPlaceMarkers = !showPlaceMarkers }) {
                                    Icon(
                                        if (showPlaceMarkers) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Показать места",
                                        tint = if (showPlaceMarkers) Color(0xFF83c1e5) else Color(0xFF2F6FB7)
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                    )
                }
            },
            bottomBar = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    shadowElevation = 20.dp,
                    color = Color(0xFFf3f3f3),
                    tonalElevation = 0.dp
                ) {
                    NavigationBar(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = Color.Transparent,
                        tonalElevation = 0.dp
                    ) {
                        BottomNavItem.entries.forEach { item ->
                            NavigationBarItem(
                                modifier = Modifier.weight(1f),
                                icon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title,
                                        tint = Color(0xFF2F6FB7)
                                    )
                                },
                                label = {
                                    Text(
                                        item.title,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                },
                                selected = selectedBottomTab == item,
                                onClick = {
                                    when (item) {
                                        BottomNavItem.Food -> {
                                            isPlacesDrawerOpen = false
                                            isFoodDrawerOpen = !isFoodDrawerOpen
                                            showRoutePanel = false
                                            showMultiRoutePanel = false
                                            resetRoutePoints()
                                            resetMultiRoute()
                                        }
                                        BottomNavItem.Places -> {
                                            isFoodDrawerOpen = false
                                            isPlacesDrawerOpen = !isPlacesDrawerOpen
                                            showRoutePanel = false
                                            showMultiRoutePanel = false
                                            resetRoutePoints()
                                            resetMultiRoute()
                                        }
                                        BottomNavItem.Home -> {
                                            isFoodDrawerOpen = false
                                            isPlacesDrawerOpen = false
                                            showRoutePanel = false
                                            showMultiRoutePanel = false
                                            resetRoutePoints()
                                            resetMultiRoute()
                                            selectedBottomTab = item
                                        }
                                    }
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFFc1dae9),
                                    selectedTextColor = Color(0xFF2F6FB7),
                                    unselectedIconColor = Color(0xFFc1dae9),
                                    unselectedTextColor = Color(0xFF2F6FB7),
                                    indicatorColor = Color(0xFFf3f3f3)
                                )
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color(0xFFf3f3f3)),
                contentAlignment = Alignment.Center
            ) {
                when (selectedBottomTab) {
                    BottomNavItem.Food -> {}
                    BottomNavItem.Home -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            DraggableMap(
                                selectingPoint = isSelectingPoint,
                                onPointSelected = { point ->
                                    when (isSelectingPoint) {
                                        1 -> {
                                            selectedPoint1 = point
                                            isSelectingPoint = null
                                        }
                                        2 -> {
                                            selectedPoint2 = point
                                            isSelectingPoint = null
                                        }
                                    }
                                },
                                point1 = selectedPoint1,
                                point2 = selectedPoint2,
                                places = Places.entries.toList(),
                                showPlaceMarkers = showPlaceMarkers,
                                food = Food.entries.toList(),
                                showFoodMarkers = showFoodMarkers,
                                selectedPlaces = selectedPlaces,
                                multiRoutePoints = if (showMultiRoutePanel) multiRoutePoints else emptyList(),
                                clusterColors = clusterColors
                            )

                            // ===== БОКОВАЯ КНОПКА «ПОДОБРАТЬ ЕДУ» (генетический алгоритм) =====
                            FoodFabButton(
                                onClick = { showFoodSelector = true },
                                isGeneticRunning = showGeneticPanel,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 12.dp)
                            )

                            // Панель генетического алгоритма (внизу, не перекрывает кнопку)
                            if (showGeneticPanel) {
                                GeneticRoutePanel(
                                    isRunning = geneticRouteState.isRunning,
                                    currentGeneration = geneticRouteState.currentGeneration,
                                    totalGenerations = geneticRouteState.totalGenerations,
                                    bestDistance = geneticRouteState.bestDistance,
                                    bestWalkingTime = geneticRouteState.bestWalkingTime,
                                    bestRoute = geneticRouteState.bestRoute,
                                    foodList = selectedFoodForRoute,
                                    onClose = { resetGeneticRoute() },
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 16.dp, start = 16.dp, end = 80.dp)
                                )
                            }

                            if (showMultiRoutePanel && multiRoutePoints.isNotEmpty()) {
                                MultiRouteInfoPanel(
                                    selectedPlaces = selectedPlaces,
                                    routePoints = multiRoutePoints,
                                    onClose = { resetMultiRoute() },
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 16.dp)
                                )
                            }

                            if (!showRoutePanel && !showMultiRoutePanel && !showGeneticPanel) {
                                Button(
                                    onClick = { showRoutePanel = true },
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF2F6FB7),
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Route,
                                        contentDescription = "Построить маршрут",
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Построить маршрут")
                                }
                            }
                            if (showRoutePanel) {
                                if (isRoutePanelCollapsed) {
                                    Surface(
                                        onClick = { isRoutePanelCollapsed = false },
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 16.dp),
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
                                                "Маршрут построен",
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
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            onClick = {
                                                if (selectedPoint1 != null && selectedPoint2 != null) {
                                                    isRoutePanelCollapsed = true
                                                }
                                            },
                                            shape = RoundedCornerShape(16.dp),
                                            shadowElevation = 8.dp,
                                            color = Color(0xFF2F6FB7),
                                            enabled = selectedPoint1 != null && selectedPoint2 != null
                                        ) {
                                            Icon(
                                                Icons.Default.ExpandMore,
                                                contentDescription = "Свернуть панель",
                                                tint = if (selectedPoint1 != null && selectedPoint2 != null)
                                                    Color.White
                                                else
                                                    Color.White.copy(alpha = 0.5f),
                                                modifier = Modifier
                                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                                                    .size(20.dp)
                                            )
                                        }

                                        PointSelectionPanel(
                                            point1 = selectedPoint1,
                                            point2 = selectedPoint2,
                                            selectingPoint = isSelectingPoint,
                                            onSelectPoint1 = { isSelectingPoint = 1 },
                                            onSelectPoint2 = { isSelectingPoint = 2 },
                                            onRemovePoint1 = {
                                                selectedPoint1 = null
                                                isSelectingPoint = null
                                                isRoutePanelCollapsed = false
                                            },
                                            onRemovePoint2 = {
                                                selectedPoint2 = null
                                                isSelectingPoint = null
                                                isRoutePanelCollapsed = false
                                            },
                                            onClose = {
                                                showRoutePanel = false
                                                resetRoutePoints()
                                            },
                                            modifier = Modifier.fillMaxWidth(0.95f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    BottomNavItem.Places -> TabContent(
                        title = "Коворкинг",
                        description = "Найти место для работы"
                    )
                }
            }
        }

        // Оверлей при открытых drawer
        if (isFoodDrawerOpen || isPlacesDrawerOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f))
                    .pointerInput(Unit) {
                        detectTapGestures {
                            isFoodDrawerOpen = false
                            isPlacesDrawerOpen = false
                        }
                    }
            )
        }

        // Food drawer (из нижней вкладки «Еда») — без изменений
        AnimatedVisibility(
            visible = isFoodDrawerOpen,
            enter = slideInHorizontally(initialOffsetX = { -it }),
            exit = slideOutHorizontally(targetOffsetX = { -it }),
            modifier = Modifier.align(Alignment.TopStart)
        ) {
            FoodDrawerContent(
                onClose = { isFoodDrawerOpen = false }
            )
        }

        // Places drawer — без изменений
        AnimatedVisibility(
            visible = isPlacesDrawerOpen,
            enter = slideInHorizontally(initialOffsetX = { it }),
            exit = slideOutHorizontally(targetOffsetX = { it }),
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            PlacesDrawerContent(
                places = Places.entries.toList(),
                selectedPlaces = selectedPlaces,
                onPlaceToggle = { place ->
                    selectedPlaces = if (place in selectedPlaces) {
                        selectedPlaces - place
                    } else {
                        selectedPlaces + place
                    }
                },
                onSelectAll = {
                    selectedPlaces = Places.entries.toSet()
                },
                onClearSelection = {
                    selectedPlaces = emptySet()
                },
                onBuildRoute = {
                    if (selectedPlaces.size >= 2) {
                        val points = selectedPlaces.map { it.coord }
                        multiRoutePoints = points
                        showMultiRoutePanel = true
                        isPlacesDrawerOpen = false
                    }
                },
                onClose = { isPlacesDrawerOpen = false }
            )
        }

        // ===== МОДАЛЬНОЕ ОКНО ВЫБОРА БЛЮД (открывается по боковой кнопке) =====
        FoodSelectionBottomSheet(
            visible = showFoodSelector,
            onDismiss = { showFoodSelector = false },
            onBuildRoute = { dishes -> startGeneticRoute(dishes) }
        )
    }
}

@Composable
fun TabContent(title: String, description: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = Color(0xFF2F6FB7),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFF2F6FB7)
        )
    }
}