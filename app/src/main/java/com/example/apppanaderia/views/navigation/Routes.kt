package com.example.apppanaderia.views.navigation

sealed class Routes(val route: String) {
    object Dashboard : Routes("dashboard")
    object Productos : Routes("productos")
    object NuevoProducto : Routes("nuevo_producto")
    object EditarProducto : Routes("editar_producto/{productId}") {
        fun createRoute(id: Long) = "editar_producto/$id"
    }
    object Tickets : Routes("tickets")
    object TicketDetail : Routes("ticket_detail/{ticketId}") {
        fun createRoute(id: Long) = "ticket_detail/$id"
    }

    // Auth Routes
    object Login : Routes("login")
    object Register : Routes("register")

    // Role Routes
    object ClientHome : Routes("client_home")
    object BakerHome : Routes("baker_home")
    object BakerOrders : Routes("baker_orders") // 🟢 Nueva ruta para gestión de pedidos
}
