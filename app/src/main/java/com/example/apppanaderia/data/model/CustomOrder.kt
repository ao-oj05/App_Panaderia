package com.example.apppanaderia.data.model

import java.util.Date

data class CustomOrder(
    val id: Long = 0,
    val clientId: String, // Or User ID if auth is fully implemented
    val clientName: String,
    val description: String,
    val quantity: Int,
    val status: String = "pending", // pending, confirmed, ready, completed, cancelled
    val estimatedPrice: Double? = null,
    val finalPrice: Double? = null,
    val bakeryNotes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
