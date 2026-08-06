package com.example

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.leads.LeadDetailScreen
import com.example.ui.sales.SaleDetailScreen
import com.example.ui.notifications.NotificationsScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.shared.LoginScreen
import com.example.ui.shared.OtpScreen
import com.example.ui.theme.MobiWaveBlue

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Filled.Dashboard)
    object Leads : Screen("leads", "Leads", Icons.Filled.People)
    object Sales : Screen("sales", "Sales", Icons.Filled.AddShoppingCart)
    object Products : Screen("products", "Products", Icons.Filled.ShoppingCart)
    object Commissions : Screen("commissions", "Commissions", Icons.Filled.AccountBalanceWallet)
}

val bottomNavItems = listOf(
    Screen.Dashboard,
    Screen.Leads,
    Screen.Sales,
    Screen.Products,
    Screen.Commissions
)

@Composable
fun MobiWaveApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Show bottom bar only on primary screens
    val shouldShowBottomBar = bottomNavItems.any { it.route == currentRoute } && isLoggedIn

    Scaffold(
        bottomBar = {
            if (shouldShowBottomBar) {
                MobiWaveBottomBar(navController = navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            // Deep-link starting destination logic: direct to login first if not authenticated, else start at dashboard
            startDestination = if (isLoggedIn) Screen.Dashboard.route else "login",
            modifier = Modifier.padding(innerPadding)
        ) {
            // Authentication routes
            composable("login") {
                LoginScreen(
                    viewModel = viewModel,
                    onNavigateToOtp = { phone ->
                        navController.navigate("otp/$phone") {
                            popUpTo("login") { saveState = true }
                        }
                    }
                )
            }
            
            composable(
                route = "otp/{phone}",
                arguments = listOf(navArgument("phone") { type = NavType.StringType })
            ) { backStackEntry ->
                val phone = backStackEntry.arguments?.getString("phone") ?: ""
                OtpScreen(
                    viewModel = viewModel,
                    phone = phone,
                    onNavigateBack = { navController.popBackStack() },
                    onSuccess = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                )
            }

            // Primary Bottom Nav Tab screens
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToNotifications = { navController.navigate("notifications") },
                    onNavigateToProfile = { navController.navigate("profile") },
                    onNavigateToSaleDetail = { saleId -> navController.navigate("sales/$saleId") }
                )
            }
            composable(Screen.Leads.route) {
                LeadsScreen(
                    viewModel = viewModel,
                    onLeadClick = { leadId -> navController.navigate("leads/$leadId") }
                )
            }
            composable(Screen.Sales.route) { backStackEntry ->
                val preselectedLeadId = backStackEntry.savedStateHandle.get<String>("preselectedLeadId")
                SalesScreen(
                    viewModel = viewModel,
                    preselectedLeadId = preselectedLeadId,
                    onSaleClick = { saleId -> navController.navigate("sales/$saleId") }
                )
                // Consume key immediately
                backStackEntry.savedStateHandle.remove<String>("preselectedLeadId")
            }
            composable(Screen.Products.route) {
                ProductsScreen(viewModel)
            }
            composable(Screen.Commissions.route) {
                CommissionsScreen(viewModel)
            }

            // Detail & Secondary deep link routes
            composable(
                route = "leads/{leadId}",
                arguments = listOf(navArgument("leadId") { type = NavType.StringType })
            ) { backStackEntry ->
                val leadId = backStackEntry.arguments?.getString("leadId") ?: ""
                LeadDetailScreen(
                    viewModel = viewModel,
                    leadId = leadId,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToCreateSale = { forwardedLeadId ->
                        // Navigate to Sales screen and pass preselected leadId using savedStateHandle
                        navController.previousBackStackEntry?.savedStateHandle?.set("preselectedLeadId", forwardedLeadId)
                        navController.navigate(Screen.Sales.route) {
                            popUpTo(Screen.Dashboard.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(
                route = "sales/{saleId}",
                arguments = listOf(navArgument("saleId") { type = NavType.StringType })
            ) { backStackEntry ->
                val saleId = backStackEntry.arguments?.getString("saleId") ?: ""
                SaleDetailScreen(
                    viewModel = viewModel,
                    saleId = saleId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("notifications") {
                NotificationsScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("profile") {
                ProfileScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onLogoutSuccess = {
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun MobiWaveBottomBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar {
        bottomNavItems.forEach { screen ->
            AddItem(
                screen = screen,
                currentDestination = currentDestination,
                navController = navController
            )
        }
    }
}

@Composable
fun RowScope.AddItem(
    screen: Screen,
    currentDestination: NavDestination?,
    navController: NavHostController
) {
    NavigationBarItem(
        label = { Text(text = screen.title) },
        icon = { Icon(imageVector = screen.icon, contentDescription = "${screen.title} Navigation Icon") },
        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
        colors = NavigationBarItemDefaults.colors(
            indicatorColor = MobiWaveBlue.copy(alpha = 0.2f),
            selectedIconColor = MobiWaveBlue,
            selectedTextColor = MobiWaveBlue
        ),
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
