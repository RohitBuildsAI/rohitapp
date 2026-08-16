package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.StudyViewModel

sealed class Screen(val route: String, val title: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector) {
    data object Home : Screen("home", "Home", Icons.Filled.Home, Icons.Outlined.Home)
    data object Practice : Screen("practice", "Practice", Icons.Filled.Quiz, Icons.Outlined.Quiz)
    data object Library : Screen("library", "Library", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook)
    data object Progress : Screen("progress", "Progress", Icons.Filled.Analytics, Icons.Outlined.Analytics)
    data object Bookmarks : Screen("bookmarks", "Saved", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder)
    data object Dashboard : Screen("dashboard/{docId}", "Study", Icons.Filled.School, Icons.Outlined.School) {
        fun createRoute(docId: String) = "dashboard/$docId"
    }
    data object Quiz : Screen("quiz?docId={docId}", "Quiz", Icons.Filled.Bolt, Icons.Outlined.Bolt) {
        fun createRoute(docId: String? = null) = if (docId != null) "quiz?docId=$docId" else "quiz"
    }
    data object Profile : Screen("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StudyAITheme {
                val viewModel: StudyViewModel = viewModel()
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                val bottomBarScreens = listOf(
                    Screen.Home,
                    Screen.Practice,
                    Screen.Library,
                    Screen.Progress,
                    Screen.Bookmarks
                )

                val showBottomBar = bottomBarScreens.any { it.route == currentDestination?.route }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar(
                                modifier = Modifier.testTag("bottom_navigation_bar"),
                                containerColor = Color.White,
                                tonalElevation = 3.dp
                            ) {
                                bottomBarScreens.forEach { screen ->
                                    val isSelected = currentDestination?.route == screen.route
                                    NavigationBarItem(
                                        icon = {
                                            Icon(
                                                imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                                contentDescription = screen.title
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = screen.title,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            )
                                        },
                                        selected = isSelected,
                                        onClick = {
                                            navController.navigate(screen.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = Indigo600,
                                            selectedTextColor = Indigo600,
                                            indicatorColor = Indigo50,
                                            unselectedIconColor = Slate400,
                                            unselectedTextColor = Slate500
                                        ),
                                        modifier = Modifier.testTag("nav_item_${screen.route}")
                                    )
                                }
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
                            HomeScreen(
                                viewModel = viewModel,
                                onNavigateToDashboard = { docId ->
                                    navController.navigate(Screen.Dashboard.createRoute(docId))
                                },
                                onNavigateToPractice = {
                                    navController.navigate(Screen.Practice.route)
                                },
                                onNavigateToQuiz = { docId ->
                                    viewModel.startQuiz(docId)
                                    navController.navigate(Screen.Quiz.createRoute(docId))
                                },
                                onNavigateToProfile = {
                                    navController.navigate(Screen.Profile.route)
                                }
                            )
                        }

                        composable(Screen.Practice.route) {
                            PracticeScreen(
                                viewModel = viewModel,
                                onStartQuiz = { docId ->
                                    viewModel.startQuiz(docId)
                                    navController.navigate(Screen.Quiz.createRoute(docId))
                                }
                            )
                        }

                        composable(Screen.Library.route) {
                            LibraryScreen(
                                viewModel = viewModel,
                                onNavigateToDashboard = { docId ->
                                    navController.navigate(Screen.Dashboard.createRoute(docId))
                                }
                            )
                        }

                        composable(Screen.Progress.route) {
                            ProgressScreen(
                                viewModel = viewModel,
                                onStartQuiz = { docId ->
                                    viewModel.startQuiz(docId)
                                    navController.navigate(Screen.Quiz.createRoute(docId))
                                }
                            )
                        }

                        composable(Screen.Bookmarks.route) {
                            BookmarksScreen(
                                viewModel = viewModel,
                                onNavigateToDashboard = { docId ->
                                    navController.navigate(Screen.Dashboard.createRoute(docId))
                                }
                            )
                        }

                        composable(
                            route = Screen.Dashboard.route,
                            arguments = listOf(navArgument("docId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val docId = backStackEntry.arguments?.getString("docId") ?: ""
                            LaunchedEffect(docId) {
                                viewModel.selectDocument(docId)
                            }
                            StudyDashboardScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onStartQuiz = { targetDocId ->
                                    viewModel.startQuiz(targetDocId)
                                    navController.navigate(Screen.Quiz.createRoute(targetDocId))
                                }
                            )
                        }

                        composable(
                            route = Screen.Quiz.route,
                            arguments = listOf(navArgument("docId") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            })
                        ) {
                            QuizScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Screen.Profile.route) {
                            ProfileScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
