package com.example.apppanaderia.views.client

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.LocalOffer // Promociones
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ShoppingBag // Custom Orders
import androidx.compose.material.icons.automirrored.filled.ExitToApp // Logout Icon
import androidx.compose.foundation.layout.Column // 🟢
import androidx.compose.foundation.layout.Arrangement // 🟢
import androidx.compose.ui.Alignment // 🟢
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.apppanaderia.ui.theme.OrangePrimary
import com.example.apppanaderia.views.productos.ProductoViewModel
import com.example.apppanaderia.views.tickets.TicketViewModel
import com.example.apppanaderia.views.notifications.NotificationViewModel
import com.example.apppanaderia.views.orders.OrderViewModel
import com.example.apppanaderia.data.local.SessionManager

sealed class ClientRoute(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Home : ClientRoute("home", "Inicio", Icons.Default.Home)
    object Favorites : ClientRoute("favorites", "Favoritos", Icons.Default.Favorite)
    object Promotions : ClientRoute("promotions", "Promos", Icons.Default.LocalOffer) // 🟢 NUEVO
    object Cart : ClientRoute("cart", "Carrito", Icons.Default.ShoppingCart)
    object Tickets : ClientRoute("tickets", "Tickets", Icons.Default.Receipt)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientRootScreen(
    viewModel: ProductoViewModel,
    ticketViewModel: TicketViewModel,
    notificationViewModel: NotificationViewModel,
    orderViewModel: OrderViewModel,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val items = listOf(
        ClientRoute.Home,
        ClientRoute.Favorites,
        ClientRoute.Promotions,
        ClientRoute.Cart,
        ClientRoute.Tickets
    )
    
    // States for Dialogs
    var showNotifications by remember { mutableStateOf(false) }
    var showCustomOrders by remember { mutableStateOf(false) }
    
    // Observables
    val unreadCount by notificationViewModel.unreadCount.collectAsState()

    Scaffold(
        topBar = {
            // 🟢 CUSTOM HEADER (Orange Banner)
            Surface(
                color = OrangePrimary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Hola, ${SessionManager.currentUserName}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        IconButton(onClick = onLogout) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Salir", tint = Color.White)
                        }
                    }
                    Text(
                        text = "¿Qué se te antoja hoy?",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        },
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 🟢 FAB Pedidos Personalizados
                FloatingActionButton(
                    onClick = { showCustomOrders = true },
                    containerColor = OrangePrimary,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = "Pedidos")
                }

                // 🟢 FAB Notificaciones con Badge
                FloatingActionButton(
                    onClick = { showNotifications = true },
                    containerColor = OrangePrimary,
                    contentColor = Color.White
                ) {
                    if (unreadCount > 0) {
                        BadgedBox(
                            badge = { 
                                Badge(
                                    containerColor = Color.Red,
                                    contentColor = Color.White
                                ) { 
                                    Text(
                                        text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                                        style = MaterialTheme.typography.labelSmall
                                    ) 
                                } 
                            }
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notificaciones")
                        }
                    } else {
                        Icon(Icons.Default.Notifications, contentDescription = "Notificaciones")
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                val cartItems by ticketViewModel.cart.collectAsState()
                
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { 
                            if (screen == ClientRoute.Cart && cartItems.isNotEmpty()) {
                                BadgedBox(
                                    badge = { Badge { Text(text = cartItems.sumOf { it.quantity }.toString()) } }
                                ) {
                                    Icon(screen.icon, contentDescription = screen.title)
                                }
                            } else {
                                Icon(screen.icon, contentDescription = screen.title)
                            }
                        },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OrangePrimary,
                            selectedTextColor = OrangePrimary,
                            indicatorColor = OrangePrimary.copy(alpha = 0.2f)
                        ),
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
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
            startDestination = ClientRoute.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ClientRoute.Home.route) {
                ClientHomeScreen(viewModel = viewModel, ticketViewModel = ticketViewModel, onLogout = onLogout)
            }
            composable(ClientRoute.Favorites.route) {
                FavoritesScreen(viewModel = viewModel, ticketViewModel = ticketViewModel)
            }
            composable(ClientRoute.Promotions.route) {
                PromotionsScreen(viewModel = viewModel, ticketViewModel = ticketViewModel)
            }
            composable(ClientRoute.Cart.route) {
                CartScreen(ticketViewModel = ticketViewModel)
            }
            composable(ClientRoute.Tickets.route) {
                ClientTicketsScreen(viewModel = ticketViewModel)
            }
        }

        // 🟢 Dialogs
        if (showNotifications) {
            NotificationsDialog(
                viewModel = notificationViewModel,
                onDismiss = { showNotifications = false }
            )
        }
        
        if (showCustomOrders) {
            CustomOrdersDialog(
                viewModel = orderViewModel,
                clientId = SessionManager.currentUserName, // Using username as ID for mockup
                clientName = SessionManager.currentUserName,
                onDismiss = { showCustomOrders = false }
            )
        }
    }
}
