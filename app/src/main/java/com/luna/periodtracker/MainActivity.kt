package com.luna.periodtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.luna.periodtracker.ui.screens.*
import com.luna.periodtracker.ui.theme.LunaTheme
import com.luna.periodtracker.viewmodel.MainViewModel
import com.luna.periodtracker.viewmodel.MainViewModelFactory

sealed class Screen(val route: String, val titleRes: Int, val icon: ImageVector) {
    object Home : Screen("home", R.string.home, Icons.Default.Home)
    object Calendar : Screen("calendar", R.string.calendar, Icons.Default.CalendarMonth)
    object Journal : Screen("journal", R.string.journal, Icons.Default.EditNote)
    object Stats : Screen("stats", R.string.stats, Icons.Default.BarChart)
    object Profile : Screen("profile", R.string.profile, Icons.Default.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LunaTheme {
                val app = application as LunaApp
                val viewModel: MainViewModel = viewModel(
                    factory = MainViewModelFactory(app.database)
                )
                MainScreen(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val items = listOf(
        Screen.Home,
        Screen.Calendar,
        Screen.Journal,
        Screen.Stats,
        Screen.Profile
    )

    val settings by viewModel.settings.collectAsState()
    var showOnboarding by remember { mutableStateOf(false) }

    LaunchedEffect(settings) {
        if (settings != null && !settings!!.onboardingDone) {
            showOnboarding = true
        }
    }

    if (showOnboarding) {
        OnboardingScreen(
            onComplete = { cycleLen, periodLen, lastStart ->
                viewModel.completeOnboarding(cycleLen, periodLen, lastStart)
                showOnboarding = false
            }
        )
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination
                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = null) },
                            label = { Text(stringResource(screen.titleRes)) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Home.route) {
                    HomeScreen(viewModel = viewModel, onNavigateToJournal = {
                        navController.navigate(Screen.Journal.route)
                    })
                }
                composable(Screen.Calendar.route) {
                    CalendarScreen(viewModel = viewModel)
                }
                composable(Screen.Journal.route) {
                    JournalScreen(viewModel = viewModel)
                }
                composable(Screen.Stats.route) {
                    StatsScreen(viewModel = viewModel)
                }
                composable(Screen.Profile.route) {
                    ProfileScreen(viewModel = viewModel)
                }
            }
        }
    }
}
