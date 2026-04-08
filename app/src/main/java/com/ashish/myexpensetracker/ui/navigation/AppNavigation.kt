package com.ashish.myexpensetracker.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.WindowInsets
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ashish.myexpensetracker.ui.screens.add.AddTransactionScreen
import com.ashish.myexpensetracker.ui.screens.auth.AuthScreen
import com.ashish.myexpensetracker.ui.screens.home.HomeScreen
import com.ashish.myexpensetracker.ui.screens.notifications.NotificationsScreen
import com.ashish.myexpensetracker.ui.screens.profile.ProfileDetailsScreen
import com.ashish.myexpensetracker.ui.screens.profile.ProfileScreen
import com.ashish.myexpensetracker.ui.screens.stats.StatsScreen

sealed class Screen(val route: String) {
    object Auth : Screen("auth")
    object Home : Screen("home")
    object Stats : Screen("stats")
    object Profile : Screen("profile")
    object Notifications : Screen("notifications")
    object ProfileDetails : Screen("profile_details")
    object AddTransaction : Screen("add_transaction?id={id}") {
        fun createRoute(id: Long = -1L) = "add_transaction?id=$id"
    }
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Home, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavItem(Screen.Stats, "Stats", Icons.Filled.BarChart, Icons.Outlined.BarChart),
    BottomNavItem(Screen.Profile, "Profile", Icons.Filled.Person, Icons.Outlined.Person),
)

@Composable
fun AppNavigation(
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route

    val showBottomBar = currentRoute in listOf(
        Screen.Home.route, Screen.Stats.route, Screen.Profile.route
    )
    val addTransactionRoute = Screen.AddTransaction.route

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                AppBottomBar(navController = navController, currentRoute = currentRoute)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Auth.route,
            modifier = Modifier.padding(padding),
            enterTransition = {
                if (targetState.destination.route == addTransactionRoute) {
                    slideInVertically(tween(340)) { it / 6 } +
                        fadeIn(tween(240)) +
                        scaleIn(initialScale = 0.94f, animationSpec = tween(340))
                } else {
                    slideInHorizontally(tween(300)) { it / 4 } + fadeIn(tween(300))
                }
            },
            exitTransition = {
                if (targetState.destination.route == addTransactionRoute) {
                    fadeOut(tween(220)) + scaleOut(targetScale = 0.98f, animationSpec = tween(220))
                } else {
                    slideOutHorizontally(tween(300)) { -it / 4 } + fadeOut(tween(300))
                }
            },
            popEnterTransition = {
                if (initialState.destination.route == addTransactionRoute) {
                    fadeIn(tween(220)) + scaleIn(initialScale = 0.98f, animationSpec = tween(220))
                } else {
                    slideInHorizontally(tween(300)) { -it / 4 } + fadeIn(tween(300))
                }
            },
            popExitTransition = {
                if (initialState.destination.route == addTransactionRoute) {
                    slideOutVertically(tween(280)) { it / 4 } + fadeOut(tween(240))
                } else {
                    slideOutHorizontally(tween(300)) { it / 4 } + fadeOut(tween(300))
                }
            }
        ) {
            composable(Screen.Auth.route) {
                AuthScreen(
                    onContinue = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(Screen.Home.route) {
                HomeScreen(
                    onAddClick = { navController.navigate(Screen.AddTransaction.createRoute()) },
                    onTransactionClick = { id -> navController.navigate(Screen.AddTransaction.createRoute(id)) },
                    onNotificationClick = { navController.navigate(Screen.Notifications.route) }
                )
            }
            composable(Screen.Stats.route) {
                StatsScreen(onNotificationClick = { navController.navigate(Screen.Notifications.route) })
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    isDarkMode = isDarkMode,
                    onToggleTheme = onToggleTheme,
                    onNotificationClick = { navController.navigate(Screen.Notifications.route) },
                    onProfileDetailsClick = { navController.navigate(Screen.ProfileDetails.route) }
                )
            }
            composable(Screen.Notifications.route) {
                NotificationsScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.ProfileDetails.route) {
                ProfileDetailsScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = Screen.AddTransaction.route,
            ) { backStack ->
                val id = backStack.arguments?.getString("id")?.toLongOrNull() ?: -1L
                AddTransactionScreen(
                    transactionId = id,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun AppBottomBar(navController: NavController, currentRoute: String?) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = androidx.compose.ui.unit.Dp(0f)
    ) {
        bottomNavItems.forEach { item ->
            val selected = currentRoute == item.screen.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(item.screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label
                    )
                },
                label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
