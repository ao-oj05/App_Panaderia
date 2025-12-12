package com.example.apppanaderia.data.model

data class Product(
    val id: Long = 0L,
    val name: String,
    val description: String = "",
    val category: String = "pan",
    val price: Double = 0.0,
    val stock: Int = 0,
    val imageUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true,
    // V4 Update: Promotions and Freshness
    val isPromotion: Boolean = false,
    val discount: Int = 0,
    val isFreshlyBaked: Boolean = false
) {
    fun getDiscountedPrice(): Double {
        if (isPromotion && discount > 0) {
            return price * (1 - discount / 100.0)
        }
        return price
    }
}
