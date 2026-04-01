package com.taskplanner.ai

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.*
import com.taskplanner.ai.domain.model.DailyPlan
import com.taskplanner.ai.ui.home.HomeScreen
import com.taskplanner.ai.ui.insights.InsightsScreen
import com.taskplanner.ai.ui.onboarding.OnboardingScreen
import com.taskplanner.ai.ui.reflection.ReflectionScreen
import com.taskplanner.ai.ui.schedule.ScheduleScreen
import com.taskplanner.ai.ui.settings.SettingsScreen
import com.taskplanner.ai.ui.settings.SettingsViewModel
import com.taskplanner.ai.ui.tasks.EisenhowerScreen
import com.taskplanner.ai.ui.tasks.TaskListScreen
import com.taskplanner.ai.ui.theme.*
import androidx.hilt.navigation.compose.hiltViewModel

sealed class Screen(val route: String, val label: String, val emoji: String) {
    object Home : Screen("home", "Today", "🏠")
    object CheckIn : Screen("checkin", "Check-In", "🌅")
    object Tasks : Screen("tasks", "Tasks", "📋")
    object Eisenhower : Screen("eisenhower", "Matrix", "⚡")
    object Schedule : Screen("schedule", "Schedule", "📅")
    object Reflection : Screen("reflection", "Reflect", "🌙")
    object Insights : Screen("insights", "Insights", "📈")
    object Settings : Screen("settings", "Settings", "⚙️")
}

val bottomNavItems = listOf(
    Screen.Home,
    Screen.CheckIn,
    Screen.Tasks,
    Screen.Schedule,
    Screen.Insights
)

@Composable
fun NavGraph(settingsViewModel: SettingsViewModel = hiltViewModel()) {
    val navController = rememberNavController()
   // val apiKey by settingsViewModel.apiKey.collectAsState()
    val apiKey = "AIzaSyCv4ucyJQHcc-ZcTN3GsG3eJ8hvWrIPBoA"

    // Shared plan state across screens
    var currentPlan by remember { mutableStateOf<DailyPlan?>(null) }
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStack?.destination?.route

    Scaffold(
        containerColor = BackgroundDark,
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceDark,
                contentColor = PrimaryPurple,
                tonalElevation = 0.dp
            ) {
                bottomNavItems.forEach { screen ->
                    val selected = currentRoute == screen.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(Screen.Home.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Text(screen.emoji, fontSize = if (selected) 22.sp else 18.sp)
                        },
                        label = {
                            Text(
                                screen.label,
                                fontSize = 10.sp,
                                color = if (selected) PrimaryPurpleLight else TextMuted
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color.Transparent
                        )
                    )
                }
                // Settings icon at end
                NavigationBarItem(
                    selected = currentRoute == Screen.Settings.route,
                    onClick = {
                        navController.navigate(Screen.Settings.route) {
                            launchSingleTop = true
                        }
                    },
                    icon = { Text(Screen.Settings.emoji, fontSize = if (currentRoute == Screen.Settings.route) 22.sp else 18.sp) },
                    label = { Text(Screen.Settings.label, fontSize = 10.sp, color = if (currentRoute == Screen.Settings.route) PrimaryPurpleLight else TextMuted) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent
                    )
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Home.route,
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() }
            ) {
                HomeScreen(plan = currentPlan)
            }
            composable(Screen.CheckIn.route,
                enterTransition = { slideInHorizontally { it } },
                exitTransition = { slideOutHorizontally { -it } }
            ) {
                OnboardingScreen(
                    apiKey = apiKey,
                    onPlanGenerated = { plan ->
                        currentPlan = plan
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Tasks.route,
                enterTransition = { slideInHorizontally { it } },
                exitTransition = { slideOutHorizontally { -it } }
            ) {
                TaskListScreen()
            }
            composable(Screen.Eisenhower.route) {
                EisenhowerScreen()
            }
            composable(Screen.Schedule.route,
                enterTransition = { slideInHorizontally { it } },
                exitTransition = { slideOutHorizontally { -it } }
            ) {
                ScheduleScreen(plan = currentPlan)
            }
            composable(Screen.Reflection.route) {
                ReflectionScreen(plan = currentPlan)
            }
            composable(Screen.Insights.route,
                enterTransition = { slideInHorizontally { it } },
                exitTransition = { slideOutHorizontally { -it } }
            ) {
                InsightsScreen()
            }
            composable(Screen.Settings.route,
                enterTransition = { slideInVertically { it } },
                exitTransition = { slideOutVertically { it } }
            ) {
                SettingsScreen()
            }
        }
    }
}
