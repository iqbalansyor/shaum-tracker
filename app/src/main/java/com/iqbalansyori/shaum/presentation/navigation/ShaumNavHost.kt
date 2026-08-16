package com.iqbalansyori.shaum.presentation.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.iqbalansyori.shaum.presentation.calendar.CalendarRoot
import com.iqbalansyori.shaum.presentation.components.PillNavBar
import com.iqbalansyori.shaum.presentation.home.HomeRoot
import com.iqbalansyori.shaum.presentation.insights.InsightsRoot
import com.iqbalansyori.shaum.presentation.more.MoreRoot
import com.iqbalansyori.shaum.presentation.splash.SplashScreen
import com.iqbalansyori.shaum.presentation.theme.ShaumColors

private val MAIN_DESTINATION_ROUTES = setOf(
    Route.Home::class.qualifiedName,
    Route.Calendar::class.qualifiedName,
    Route.Insights::class.qualifiedName,
    Route.More::class.qualifiedName
)

/**
 * Hosts the whole app's navigation graph. A [Scaffold] wraps every destination
 * and shows the floating [PillNavBar] on the 4 main destinations (Home,
 * Calendar, Insights, More) but not on Splash.
 */
@Composable
fun ShaumNavHost(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showNavBar = currentRoute in MAIN_DESTINATION_ROUTES

    Scaffold(
        containerColor = ShaumColors.Background,
        bottomBar = {
            if (showNavBar) {
                val current = currentRouteFor(currentRoute)
                PillNavBar(
                    current = current,
                    onSelect = { destination ->
                        navController.navigate(destination) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Route.Splash,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable<Route.Splash> {
                SplashScreen(
                    onFinished = {
                        navController.navigate(Route.Home) {
                            popUpTo(Route.Splash) { inclusive = true }
                        }
                    }
                )
            }
            composable<Route.Home> {
                HomeRoot()
            }
            composable<Route.Calendar> {
                CalendarRoot()
            }
            composable<Route.Insights> {
                InsightsRoot()
            }
            composable<Route.More> {
                MoreRoot()
            }
        }
    }
}

private fun currentRouteFor(routeName: String?): Route = when (routeName) {
    Route.Calendar::class.qualifiedName -> Route.Calendar
    Route.Insights::class.qualifiedName -> Route.Insights
    Route.More::class.qualifiedName -> Route.More
    else -> Route.Home
}
