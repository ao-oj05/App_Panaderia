package com.example.apppanaderia.data.model

import java.util.Date

data class Ticket(
    val id: Long = 0,
    // 🟢 Propiedad necesaria para mostrar el nombre del cliente en TicketsScreen
    val clientName: String = "",
    val total: Double = 0.0,
    val productCount: Int = 0,
    val status: String = "pending", // "pending" or "paid"
    val createdAt: Long = Date().time
    // Nota: Los ítems del ticket (TicketItem) se suelen guardar en otra tabla (uno a muchos)
)