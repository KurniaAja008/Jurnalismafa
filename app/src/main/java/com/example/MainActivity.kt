package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.AppDatabase
import com.example.data.ScholasticRepository
import com.example.ui.ScholasticViewModel
import com.example.ui.ScholasticViewModelFactory
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Setup Database & Repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = ScholasticRepository(database.scholasticDao())
        val viewModelFactory = ScholasticViewModelFactory(repository)

        setContent {
            MyApplicationTheme {
                val viewModel: ScholasticViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                    factory = viewModelFactory
                )
                MainAppScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppScreen(viewModel: ScholasticViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Screens displaying bottom navigation bar
    val mainTabs = listOf("home", "analytics", "subscribers", "profile")

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (currentRoute in mainTabs) {
                NavigationBar(
                    modifier = Modifier.testTag("global_navigation_bar")
                ) {
                    NavigationBarItem(
                        selected = currentRoute == "home",
                        onClick = {
                            if (currentRoute != "home") {
                                navController.navigate("home") {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home", modifier = Modifier.size(24.dp)) },
                        label = { Text("News") },
                        modifier = Modifier.testTag("nav_home_tab")
                    )

                    NavigationBarItem(
                        selected = currentRoute == "analytics",
                        onClick = {
                            if (currentRoute != "analytics") {
                                navController.navigate("analytics") {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(Icons.Default.Assessment, contentDescription = "Analytics", modifier = Modifier.size(24.dp)) },
                        label = { Text("Analytics") },
                        modifier = Modifier.testTag("nav_analytics_tab")
                    )

                    NavigationBarItem(
                        selected = currentRoute == "subscribers",
                        onClick = {
                            if (currentRoute != "subscribers") {
                                navController.navigate("subscribers") {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(Icons.Default.Group, contentDescription = "Subscribers", modifier = Modifier.size(24.dp)) },
                        label = { Text("Subscribers") },
                        modifier = Modifier.testTag("nav_subscribers_tab")
                    )

                    NavigationBarItem(
                        selected = currentRoute == "profile",
                        onClick = {
                            if (currentRoute != "profile") {
                                navController.navigate("profile") {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile", modifier = Modifier.size(24.dp)) },
                        label = { Text("Profile") },
                        modifier = Modifier.testTag("nav_profile_tab")
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    viewModel = viewModel,
                    onArticleClick = { articleId ->
                        viewModel.selectArticle(articleId)
                        navController.navigate("detail")
                    },
                    onNavigateToSubmit = {
                        navController.navigate("submit")
                    }
                )
            }

            composable("submit") {
                SubmitStoryScreen(
                    viewModel = viewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable("detail") {
                ArticleDetailScreen(
                    viewModel = viewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onRelatedArticleClick = { articleId ->
                        viewModel.selectArticle(articleId)
                    }
                )
            }

            composable("analytics") {
                AnalyticsScreen(
                    viewModel = viewModel
                )
            }

            composable("subscribers") {
                SubscriberScreen(
                    viewModel = viewModel
                )
            }

            composable("profile") {
                ProfileScreen(
                    viewModel = viewModel,
                    onArticleClick = { articleId ->
                        viewModel.selectArticle(articleId)
                        navController.navigate("detail")
                    }
                )
            }
        }
    }
}
