package com.example.apppanaderia.data.model

data class Notification(
    val id: Long = 0,
    val targetUserId: String = "ALL", // "ALL" for promotions/fresh, specific ID for orders
    val title: String,
    val message: String,
    val type: String, // promotion, freshBaked, order, general
    val relatedItemId: Long? = null, // Product ID or Order ID
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
