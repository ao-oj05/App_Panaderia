package com.example.apppanaderia.views.baker

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.LocalOffer // 🟢
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.apppanaderia.ui.theme.OrangePrimary
import com.example.apppanaderia.views.dashboard.DashboardScreen
import com.example.apppanaderia.views.dashboard.DashboardViewModel
import com.example.apppanaderia.views.productos.ProductoViewModel
import com.example.apppanaderia.views.productos.ProductosScreen
import com.example.apppanaderia.views.tickets.TicketViewModel
import com.example.apppanaderia.views.orders.OrderViewModel

sealed class BakerRoute(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Dashboard : BakerRoute("baker_dashboard", "Dashboard", Icons.Default.Dashboard)
    object Orders : BakerRoute("baker_orders_tab", "Pedidos", Icons.Default.ShoppingBag)
    object Promotions : BakerRoute("baker_promotions", "Promociones", Icons.Default.LocalOffer) // 🟢 NUEVO
    object Products : BakerRoute("baker_products", "Productos", Icons.Default.List)
}

@Composable
fun BakerRootScreen(
    dashboardViewModel: DashboardViewModel,
    productoViewModel: ProductoViewModel,
    ticketViewModel: TicketViewModel,
    orderViewModel: OrderViewModel,
    onLogout: () -> Unit,
    onAddProduct: () -> Unit,
    onEditProduct: (Long) -> Unit
) {
    val navController = rememberNavController()
    val items = listOf(
        BakerRoute.Dashboard,
        BakerRoute.Orders,
        BakerRoute.Promotions, // 🟢
        BakerRoute.Products
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OrangePrimary,
                            selectedTextColor = OrangePrimary,
                            indicatorColor = OrangePrimary.copy(alpha = 0.2f)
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
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BakerRoute.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BakerRoute.Dashboard.route) {
                DashboardScreen(
                    navController = navController,
                    viewModel = dashboardViewModel,
                    ticketViewModel = ticketViewModel,
                    productoViewModel = productoViewModel,
                    onLogout = onLogout
                )
            }
            composable(BakerRoute.Orders.route) {
                OrdersManagementScreen(orderViewModel)
            }
            composable(BakerRoute.Promotions.route) { // 🟢
                BakerPromotionsScreen(viewModel = productoViewModel)
            }
            composable(BakerRoute.Products.route) {
                ProductosScreenWrapper(
                    viewModel = productoViewModel,
                    onAdd = onAddProduct,
                    onEdit = onEditProduct
                )
            }
        }
    }
}

@Composable
fun ProductosScreenWrapper(
    viewModel: ProductoViewModel,
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit
) {
    com.example.apppanaderia.views.productos.ProductosScreen(
        viewModel = viewModel,
        onAddClick = onAdd,
        onEditClick = onEdit
    )
}
