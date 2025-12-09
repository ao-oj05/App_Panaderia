package com.example.apppanaderia.views.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.apppanaderia.views.dashboard.DashboardScreen
import com.example.apppanaderia.views.productos.ProductosScreen
import com.example.apppanaderia.views.productos.NuevoProductoScreen
import com.example.apppanaderia.views.productos.EditarProductoScreen
import com.example.apppanaderia.views.tickets.TicketsScreen
import com.example.apppanaderia.views.tickets.TicketDetailScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.Dashboard.route) {
        composable(Routes.Dashboard.route) {
            DashboardScreen(navController)
        }
        composable(Routes.Productos.route) {
            ProductosScreen(navController)
        }
        composable(Routes.NuevoProducto.route) {
            NuevoProductoScreen(navController)
        }
        composable(Routes.EditarProducto.route, arguments = listOf(navArgument("productId") { type = NavType.LongType })) { backStack ->
            val id = backStack.arguments?.getLong("productId") ?: 0L
            EditarProductoScreen(navController, id)
        }
        composable(Routes.Tickets.route) {
            TicketsScreen(navController)
        }
        composable(Routes.TicketDetail.route, arguments = listOf(navArgument("ticketId") { type = NavType.LongType })) { backStack ->
            val ticketId = backStack.arguments?.getLong("ticketId") ?: 0L
            TicketDetailScreen(navController, ticketId)
        }
    }
}
