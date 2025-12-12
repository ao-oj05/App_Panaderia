package com.example.apppanaderia.views.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.apppanaderia.data.repository.AppRepository
import com.example.apppanaderia.views.dashboard.DashboardScreen
import com.example.apppanaderia.views.productos.ProductosScreen
import com.example.apppanaderia.views.productos.NuevoProductoScreen
import com.example.apppanaderia.views.productos.EditarProductoScreen
import com.example.apppanaderia.views.tickets.TicketsScreen
import com.example.apppanaderia.views.tickets.TicketDetailScreen
import com.example.apppanaderia.views.productos.ProductoViewModel
import com.example.apppanaderia.views.productos.ProductoViewModelFactory
import com.example.apppanaderia.views.dashboard.DashboardViewModel
import com.example.apppanaderia.views.dashboard.DashboardViewModelFactory
import com.example.apppanaderia.views.tickets.TicketViewModel // 🟢 Importación necesaria
import com.example.apppanaderia.views.tickets.TicketViewModelFactory // 🟢 Importación necesaria
import com.example.apppanaderia.views.auth.LoginScreen
import com.example.apppanaderia.views.auth.RegisterScreen
import androidx.compose.material3.Text 
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import com.example.apppanaderia.views.client.ClientRootScreen

import com.example.apppanaderia.views.notifications.NotificationViewModel
import com.example.apppanaderia.views.orders.OrderViewModel
import com.example.apppanaderia.data.local.SessionManager
import com.example.apppanaderia.data.repository.AuthRepository
import com.example.apppanaderia.views.auth.AuthViewModel

// Factorías simples inline
class NotifViewModelFactory(private val repo: AppRepository, private val userId: String) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return NotificationViewModel(repo, userId) as T
    }
}
class OrderViewModelFactory(private val repo: AppRepository) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return OrderViewModel(repo) as T
    }
}
class AuthViewModelFactory(private val authRepo: AuthRepository) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return AuthViewModel(authRepo) as T
    }
}

@Composable
fun AppNavigation(repository: AppRepository, authRepository: AuthRepository) {
    val navController = rememberNavController()

    // 1. ProductoViewModel (Compartido)
    val productoViewModelFactory = ProductoViewModelFactory(repository)
    val productoViewModel: ProductoViewModel = viewModel(factory = productoViewModelFactory)

    // 2. TicketViewModel (Compartido)
    val ticketViewModelFactory = TicketViewModelFactory(repository)
    val ticketViewModel: TicketViewModel = viewModel(factory = ticketViewModelFactory)

    // 3. OrderViewModel (Compartido)
    val orderViewModel: OrderViewModel = viewModel(factory = OrderViewModelFactory(repository))

    // 4. AuthViewModel (Compartido) - IMPORTANTE: Usa el mismo repositorio
    val authViewModelFactory = AuthViewModelFactory(authRepository)
    val authViewModel: AuthViewModel = viewModel(factory = authViewModelFactory)

    
    NavHost(navController = navController, startDestination = Routes.Login.route) {

        // AUTH
        composable(Routes.Login.route) {
            LoginScreen(navController, authViewModel)
        }
        composable(Routes.Register.route) {
            RegisterScreen(navController, authViewModel)
        }
        composable(Routes.ClientHome.route) {
             // Crear NotificationViewModel aquí para tener el userId actualizado
             val currentUser = SessionManager.currentUserName
             val notifViewModel: NotificationViewModel = viewModel(factory = NotifViewModelFactory(repository, currentUser))

             ClientRootScreen(
                 viewModel = productoViewModel,
                 ticketViewModel = ticketViewModel,
                 notificationViewModel = notifViewModel,
                 orderViewModel = orderViewModel,
                 onLogout = {
                     navController.navigate(Routes.Login.route) {
                         popUpTo(Routes.Login.route) { inclusive = true }
                     }
                 }
             )
        }
        composable(Routes.BakerHome.route) {
             val dashboardFactory = DashboardViewModelFactory(repository)
             val dashboardViewModel: DashboardViewModel = viewModel(factory = dashboardFactory)
             
             com.example.apppanaderia.views.baker.BakerRootScreen(
                 dashboardViewModel = dashboardViewModel,
                 productoViewModel = productoViewModel,
                 ticketViewModel = ticketViewModel,
                 orderViewModel = orderViewModel, // 🟢
                 onLogout = {
                     navController.navigate(Routes.Login.route) {
                         popUpTo(Routes.Login.route) { inclusive = true }
                     }
                 },
                 onAddProduct = { navController.navigate(Routes.NuevoProducto.route) },
                 onEditProduct = { id -> navController.navigate(Routes.EditarProducto.createRoute(id)) }
             )
        }

        composable(Routes.Dashboard.route) {
            val dashboardFactory = DashboardViewModelFactory(repository)
            val dashboardViewModel: DashboardViewModel = viewModel(factory = dashboardFactory)
            DashboardScreen(
                navController = navController, 
                viewModel = dashboardViewModel,
                ticketViewModel = ticketViewModel,
                productoViewModel = productoViewModel,
                onLogout = {
                     navController.navigate(Routes.Login.route) {
                         popUpTo(Routes.Login.route) { inclusive = true }
                     }
                }
            )
        }

        composable(Routes.Productos.route) {
            ProductosScreen(
                viewModel = productoViewModel,
                onAddClick = { navController.navigate(Routes.NuevoProducto.route) },
                onEditClick = { id -> navController.navigate(Routes.EditarProducto.createRoute(id)) }
            )
        }

        composable(Routes.NuevoProducto.route) {
            NuevoProductoScreen(navController, viewModel = productoViewModel)
        }

        composable(
            route = Routes.EditarProducto.route,
            arguments = listOf(navArgument("productId") { type = NavType.LongType })
        ) { backStack ->
            val id = backStack.arguments?.getLong("productId") ?: 0L
            EditarProductoScreen(navController, id, viewModel = productoViewModel)
        }

        // 🟢 CORRECCIÓN: Pasar el TicketViewModel
        composable(Routes.Tickets.route) {
            TicketsScreen(navController, viewModel = ticketViewModel)
        }

        // 🟢 CORRECCIÓN: Pasar el TicketViewModel para que la vista de detalle pueda cargar los datos
        composable(
            route = Routes.TicketDetail.route,
            arguments = listOf(navArgument("ticketId") { type = NavType.LongType })
        ) { backStack ->
            val ticketId = backStack.arguments?.getLong("ticketId") ?: 0L
            TicketDetailScreen(navController, ticketId, viewModel = ticketViewModel) // Pasar ViewModel
        }
    }
}