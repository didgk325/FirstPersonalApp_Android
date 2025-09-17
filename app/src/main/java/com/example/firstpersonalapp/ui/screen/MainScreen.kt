package com.example.firstpersonalapp.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.firstpersonalapp.ui.SupabaseManager
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch


sealed class BottomNavItem(val route: String, val icon: ImageVector, val label: String) {
    object Notice : BottomNavItem("notices", Icons.AutoMirrored.Filled.Article, "공지사항")
    object Maintenance : BottomNavItem("maintenance", Icons.Default.Build, "보수 관리")
    object Settings : BottomNavItem("settings", Icons.Default.Settings, "설정")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(mainNavController: NavController) {
    val userProfile by SupabaseManager.currentUserProfile.collectAsState()
    val scope = rememberCoroutineScope()

    if (userProfile == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        val bottomNavController = rememberNavController()
        val items = listOf(BottomNavItem.Notice, BottomNavItem.Maintenance, BottomNavItem.Settings)
        Scaffold(
            topBar = {
                val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                val currentScreen = items.find { it.route == currentRoute } ?: BottomNavItem.Notice // Default to Notice

                TopAppBar(
                    title = { Text(currentScreen.label) },
                    actions = {
                        IconButton(onClick = {
                            scope.launch {
                                SupabaseManager.clearUserProfile()
                                SupabaseManager.supabase.auth.signOut()
                                mainNavController.navigate("login") {
                                    popUpTo("main") { inclusive = true }
                                }
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "로그아웃")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination
                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.label) },
                            label = { Text(screen.label) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                bottomNavController.navigate(screen.route) {
                                    popUpTo(bottomNavController.graph.findStartDestination().id) { saveState = true }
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
                navController = bottomNavController,
                startDestination = BottomNavItem.Notice.route,
            ) {
                composable(BottomNavItem.Notice.route) {
                    NoticeScreen(navController = mainNavController, paddingValues = innerPadding)
                }
                composable(BottomNavItem.Maintenance.route) {
                    MaintenanceScreen(navController = mainNavController, paddingValues = innerPadding)
                }
                composable(BottomNavItem.Settings.route) {
                    SettingsScreen(
                        paddingValues = innerPadding,
                        onLogout = {
                            scope.launch {
                                SupabaseManager.softDeleteUser()
                                SupabaseManager.clearUserProfile()
                                mainNavController.navigate("login") {
                                    popUpTo("main") { inclusive = true }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}
