package com.huaweihealth.app

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.huaweihealth.app.data.EntryType
import com.huaweihealth.app.ui.screens.CommunityScreen
import com.huaweihealth.app.ui.screens.DetailScreen
import com.huaweihealth.app.ui.screens.EnvironmentScreen
import com.huaweihealth.app.ui.screens.HistoryScreen
import com.huaweihealth.app.ui.screens.HomeScreen
import com.huaweihealth.app.ui.screens.InsightsScreen
import com.huaweihealth.app.ui.screens.LogEntryScreen
import com.huaweihealth.app.ui.screens.MovementScreen
import com.huaweihealth.app.ui.screens.ProfileScreen
import com.huaweihealth.app.ui.theme.Ink
import com.huaweihealth.app.ui.theme.Orange
import com.huaweihealth.app.ui.theme.TextMuted
import com.huaweihealth.app.viewmodel.HealthViewModel


object Routes {
    const val HOME = "home"
    const val HISTORY = "history"
    const val INSIGHTS = "insights"
    const val PROFILE = "profile"

    // Project 2 — expanded screens (not extra bottom-bar tabs).
    const val ENVIRONMENT = "environment"
    const val MOVEMENT = "movement"
    const val COMMUNITY = "community"

    const val LOG = "log?type={type}"
    const val DETAIL = "detail/{entryId}"

    fun log(type: EntryType? = null): String = "log?type=${type?.name ?: "ANY"}"

    fun detail(entryId: Long): String = "detail/$entryId"
}


private val topLevelRoutes = setOf(
    Routes.HOME,
    Routes.HISTORY,
    Routes.LOG,
    Routes.INSIGHTS,
    Routes.PROFILE
)

@Composable
fun HuaweiHealthApp(viewModel: HealthViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showChrome = currentRoute != null && currentRoute in topLevelRoutes

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }


    fun navigateBottom(route: String) {
        if (route == Routes.LOG) {
            if (currentRoute == Routes.LOG) return
            navController.navigate(Routes.log()) {
                launchSingleTop = true
            }
        } else {
            navigateTopLevel(route)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Ink,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showChrome) {
                HuaweiBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = ::navigateBottom
                )
            }
        }
    ) { innerPadding ->
        // 【Project 2｜Navigation】NavHost 管理 9 个分屏：5 个底部功能 + 详情 + 环境/传感器/社区。
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                fadeIn(tween(220)) +
                    slideInHorizontally(tween(260), initialOffsetX = { it / 12 })
            },
            exitTransition = { fadeOut(tween(160)) },
            popEnterTransition = {
                fadeIn(tween(220)) +
                    slideInHorizontally(tween(260), initialOffsetX = { -it / 12 })
            },
            popExitTransition = { fadeOut(tween(160)) }
        ) {
            composable(Routes.HOME) {
                // 底部功能 1：Today 仪表盘。
                HomeScreen(
                    viewModel = viewModel,
                    onLogClick = { type -> navController.navigate(Routes.log(type)) },
                    onEntryClick = { id -> navController.navigate(Routes.detail(id)) },
                    onSeeAll = { navigateTopLevel(Routes.HISTORY) },
                    onInsights = { navigateTopLevel(Routes.INSIGHTS) },
                    onEnvironment = { navController.navigate(Routes.ENVIRONMENT) },
                    onMovement = { navController.navigate(Routes.MOVEMENT) },
                    onCommunity = { navController.navigate(Routes.COMMUNITY) }
                )
            }

            composable(Routes.HISTORY) {
                // 底部功能 2：History 列表。
                HistoryScreen(
                    viewModel = viewModel,
                    onEntryClick = { id -> navController.navigate(Routes.detail(id)) },
                    onAddClick = { navController.navigate(Routes.log()) }
                )
            }

            composable(Routes.INSIGHTS) {
                // 底部功能 4：Insights 统计与目标。
                InsightsScreen(
                    viewModel = viewModel,
                    onAddClick = { navController.navigate(Routes.log()) }
                )
            }

            composable(Routes.PROFILE) {
                // 底部功能 5：Profile 个人资料。
                ProfileScreen(
                    viewModel = viewModel,
                    onInsightsClick = { navigateTopLevel(Routes.INSIGHTS) }
                )
            }

            // Project 2 — REST API + GPS sensor screen.
            composable(Routes.ENVIRONMENT) {
                EnvironmentScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            // Project 2 — accelerometer sensor screen.
            composable(Routes.MOVEMENT) {
                MovementScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            // Project 2 — Firestore community + cloud backup screen.
            composable(Routes.COMMUNITY) {
                CommunityScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.LOG,
                arguments = listOf(
                    navArgument("type") {
                        type = NavType.StringType
                        defaultValue = "ANY"
                    }
                )
            ) { logEntry ->
                val initialType = logEntry.arguments
                    ?.getString("type")
                    ?.let { runCatching { EntryType.valueOf(it) }.getOrNull() }
                    ?: EntryType.WORKOUT

                LogEntryScreen(
                    initialType = initialType,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onSaved = { newId ->
                        // 【Lab 4】保存后：把表单从返回栈移除，再进入新记录详情。
                        navController.navigate(Routes.detail(newId)) {
                            popUpTo(logEntry.destination.id) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = Routes.DETAIL,
                arguments = listOf(
                    navArgument("entryId") { type = NavType.LongType }
                )
            ) { detailEntry ->
                // 【Lab 4｜参数】详情页只接收 entryId，再从 ViewModel 取最新数据。
                val entryId = detailEntry.arguments?.getLong("entryId") ?: -1L
                DetailScreen(
                    entryId = entryId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

/** 底部任务栏：5 个可用功能，满足“至少五个分屏”的要求。 */
@Composable
private fun HuaweiBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = Color(0xFF111114),
        tonalElevation = 0.dp
    ) {
        // 1/5 Today：健康仪表盘。
        NavigationBarItem(
            selected = currentRoute == Routes.HOME,
            onClick = { onNavigate(Routes.HOME) },
            icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
            label = { Text("Today") },
            colors = huaweiNavItemColors()
        )
        // 2/5 History：按日期分组的记录列表。
        NavigationBarItem(
            selected = currentRoute == Routes.HISTORY,
            onClick = { onNavigate(Routes.HISTORY) },
            icon = { Icon(Icons.Rounded.History, contentDescription = null) },
            label = { Text("History") },
            colors = huaweiNavItemColors()
        )
        // 3/5 Add：新增记录表单。
        NavigationBarItem(
            selected = currentRoute == Routes.LOG,
            onClick = { onNavigate(Routes.LOG) },
            icon = { Icon(Icons.Rounded.AddCircle, contentDescription = null) },
            label = { Text("Add") },
            colors = huaweiNavItemColors()
        )
        // 4/5 Insights：周统计、评分和目标。
        NavigationBarItem(
            selected = currentRoute == Routes.INSIGHTS,
            onClick = { onNavigate(Routes.INSIGHTS) },
            icon = { Icon(Icons.Rounded.Insights, contentDescription = null) },
            label = { Text("Insights") },
            colors = huaweiNavItemColors()
        )
        // 5/5 Profile：个人资料、里程碑和重置演示数据。
        NavigationBarItem(
            selected = currentRoute == Routes.PROFILE,
            onClick = { onNavigate(Routes.PROFILE) },
            icon = { Icon(Icons.Rounded.Person, contentDescription = null) },
            label = { Text("Profile") },
            colors = huaweiNavItemColors()
        )
    }
}

@Composable
private fun huaweiNavItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = Orange,
    selectedTextColor = Orange,
    indicatorColor = Orange.copy(alpha = 0.14f),
    unselectedIconColor = TextMuted,
    unselectedTextColor = TextMuted
)
