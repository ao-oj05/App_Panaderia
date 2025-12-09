package com.example.apppanaderia.data.model

data class TicketItem(
    val productId: Long,
    val productName: String,
    val price: Double,
    val quantity: Int,
    val imageUrl: String? = null
)
