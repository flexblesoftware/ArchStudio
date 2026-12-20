package com.archstudio.free.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.archstudio.free.ui.dashboard.DashboardScreen
import com.archstudio.free.ui.settings.SettingsScreen
import com.archstudio.free.ui.workspace.ProjectWorkspaceScreen

object Routes {
    const val DASHBOARD = "dashboard"
    const val WORKSPACE = "workspace/{projectId}"
    const val SETTINGS = "settings"

    fun workspace(projectId: Long) = "workspace/$projectId"
}

@Composable
fun ArchStudioNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.DASHBOARD
    ) {
        composable(Routes.DASHBOARD) {
            DashboardScreen(
                onOpenProject = { projectId ->
                    navController.navigate(Routes.workspace(projectId))
                },
                onOpenSettings = {
                    navController.navigate(Routes.SETTINGS)
                }
            )
        }

        composable(
            route = Routes.WORKSPACE,
            arguments = listOf(navArgument("projectId") { type = NavType.LongType })
        ) {
            ProjectWorkspaceScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
