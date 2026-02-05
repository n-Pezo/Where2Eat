package com.example.test

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.test.ui.theme.TestTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TestTheme {
                Where2EatApp()
            }
        }
    }
}

/* ---------------------- MODELS ---------------------- */

data class Restaurant(
    val name: String,
    val cuisine: String,
    val price: String,
    val distanceKm: Int
)

data class FilterState(
    val price: String = "$",
    val cuisine: String = "Any",
    val maxDistanceKm: Float = 10f
)

/* ---------------------- MOCK DATA ---------------------- */

val mockRestaurants = listOf(
    Restaurant("Pizza Palace", "Italian", "$", 5),
    Restaurant("Dragon Wok", "Chinese", "$$", 8),
    Restaurant("Sushi Zen", "Japanese", "$$$", 12),
    Restaurant("Burger Hub", "American", "$", 3),
    Restaurant("Curry House", "Indian", "$$", 15),
)

/* ---------------------- APP ROOT ---------------------- */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Where2EatApp() {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var currentScreen by remember { mutableStateOf(AppScreen.HOME) }
    var filters by remember { mutableStateOf(FilterState()) }
    var selectedRestaurant by remember { mutableStateOf<Restaurant?>(mockRestaurants.first()) }
    var showSettingsMenu by remember { mutableStateOf(false) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(12.dp))
                Text(
                    "Where2Eat",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                NavigationDrawerItem(
                    label = { Text("Home") },
                    selected = currentScreen == AppScreen.HOME,
                    onClick = {
                        currentScreen = AppScreen.HOME
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Filters") },
                    selected = currentScreen == AppScreen.FILTERS,
                    onClick = {
                        currentScreen = AppScreen.FILTERS
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.FilterList, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Favorites") },
                    selected = currentScreen == AppScreen.FAVORITES,
                    onClick = {
                        currentScreen = AppScreen.FAVORITES
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Where2Eat") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { showSettingsMenu = true }) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings")
                            }
                            DropdownMenu(
                                expanded = showSettingsMenu,
                                onDismissRequest = { showSettingsMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("About") },
                                    onClick = {
                                        showSettingsMenu = false
                                        currentScreen = AppScreen.ABOUT
                                    }
                                )
                                Divider()
                                DropdownMenuItem(
                                    text = { Text("Sign In / Sign Up") },
                                    onClick = {
                                        showSettingsMenu = false
                                        currentScreen = AppScreen.AUTH
                                    }
                                )
                            }
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (currentScreen) {
                    AppScreen.HOME -> HomeMapScreen(
                        filters = filters,
                        restaurant = selectedRestaurant,
                        onRandom = {
                            val filtered = mockRestaurants.filter {
                                (filters.cuisine == "Any" || it.cuisine == filters.cuisine) &&
                                        it.price == filters.price &&
                                        it.distanceKm <= filters.maxDistanceKm
                            }
                            selectedRestaurant = if (filtered.isNotEmpty()) {
                                filtered.random()
                            } else {
                                null
                            }
                        }
                    )
                    AppScreen.FILTERS -> FilterScreen(filters) { filters = it }
                    AppScreen.FAVORITES -> CenterText("Favorites coming soon ❤️")
                    AppScreen.ABOUT -> CenterText("Where2Eat v1.0\nFind your next meal easily.")
                    AppScreen.AUTH -> CenterText("Authentication Screen 👤")
                }
            }
        }
    }
}

/* ---------------------- HOME (MAP) ---------------------- */

@Composable
fun HomeMapScreen(
    filters: FilterState,
    restaurant: Restaurant?,
    onRandom: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {

        // MAP PLACEHOLDER
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE5E5E5)),
            contentAlignment = Alignment.Center
        ) {
            Text("Map View (Google Maps later)", color = Color.Gray)
        }

        // MOCK USER LOCATION DOT
        Box(
            modifier = Modifier
                .size(16.dp)
                .background(Color.Blue, shape = RoundedCornerShape(50))
                .align(Alignment.Center)
        )

        // RANDOM BUTTON
        FloatingActionButton(
            onClick = onRandom,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp),
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(Icons.Default.Autorenew, contentDescription = "Random")
        }

        // RESTAURANT INFO CARD
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            if (restaurant != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            restaurant.name,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("${restaurant.cuisine} • ${restaurant.price}")
                        Text("${restaurant.distanceKm} km away")
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        "No restaurants match your filters! Try widening your search.",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }
}

/* ---------------------- FILTER SCREEN ---------------------- */

@Composable
fun FilterScreen(
    filters: FilterState,
    onUpdate: (FilterState) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Filters", fontSize = 24.sp, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(16.dp))

        Text("Cuisine", fontWeight = FontWeight.SemiBold)
        listOf("Any", "Italian", "Chinese", "Japanese", "American", "Indian").forEach {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(
                    selected = filters.cuisine == it,
                    onClick = { onUpdate(filters.copy(cuisine = it)) }
                )
                Text(it)
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("Budget", fontWeight = FontWeight.SemiBold)
        listOf("$", "$$", "$$$").forEach {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(
                    selected = filters.price == it,
                    onClick = { onUpdate(filters.copy(price = it)) }
                )
                Text(it)
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("Max Distance: ${filters.maxDistanceKm.toInt()} km", fontWeight = FontWeight.SemiBold)
        Slider(
            value = filters.maxDistanceKm,
            onValueChange = { onUpdate(filters.copy(maxDistanceKm = it)) },
            valueRange = 0f..50f
        )
    }
}

/* ---------------------- UTIL ---------------------- */

@Composable
fun CenterText(text: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text)
    }
}

enum class AppScreen {
    HOME, FILTERS, FAVORITES, ABOUT, AUTH
}
