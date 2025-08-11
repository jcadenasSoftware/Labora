package jcadenas.labora.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.material3.Surface
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import jcadenas.labora.presentation.daily.DailyEntryScreen
import jcadenas.labora.presentation.daily.DailyEntryViewModel
import jcadenas.labora.presentation.daily.DailyEntryViewModelFactory
import jcadenas.labora.presentation.home.HomeScreen
import jcadenas.labora.presentation.summary.WeeklySummaryScreen
import jcadenas.labora.presentation.summary.WeeklySummaryViewModel
import jcadenas.labora.presentation.settings.SettingsViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            jcadenas.labora.presentation.theme.LaboraTheme {
                val navController = rememberNavController()

                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            val items = listOf(
                                NavItem("Inicio", "home", Icons.Default.Home),
                                NavItem("Registro", "daily", Icons.AutoMirrored.Filled.List),
                                NavItem("Resumen", "weekly", Icons.Default.DateRange)
                            )
                            items.forEach { item ->
                                NavigationBarItem(
                                    selected = currentRoute == item.route,
                                    onClick = { navController.navigate(item.route) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label) }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Surface(modifier = Modifier.padding(innerPadding)) {
                        NavHost(navController = navController, startDestination = "home") {
                            composable("home") {
                                val settingsVm: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory(applicationContext))
                                HomeScreen(navController, settingsVm)
                            }
                            composable("daily") {
                                val vm: DailyEntryViewModel = viewModel(factory = DailyEntryViewModelFactory(applicationContext))
                                DailyEntryScreen(viewModel = vm)
                            }
                            composable("weekly") {
                                val vm: WeeklySummaryViewModel = viewModel(factory = WeeklySummaryViewModel.Factory(applicationContext))
                                WeeklySummaryScreen(viewModel = vm)
                            }
                        }
                    }
                }
            }
        }
    }

    private data class NavItem(val label: String, val route: String, val icon: ImageVector)
}
