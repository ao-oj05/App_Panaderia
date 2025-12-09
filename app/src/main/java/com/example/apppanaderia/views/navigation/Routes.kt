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
}
