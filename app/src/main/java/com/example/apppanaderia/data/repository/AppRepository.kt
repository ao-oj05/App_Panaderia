package com.example.apppanaderia.data.repository

import com.example.apppanaderia.data.model.Product
import com.example.apppanaderia.data.model.Ticket
import com.example.apppanaderia.data.model.CustomOrder
import com.example.apppanaderia.data.model.Notification
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class AppRepository {
    
    // Almacenamiento en memoria
    private val products = MutableStateFlow<List<Product>>(emptyList())
    private val tickets = MutableStateFlow<List<Ticket>>(emptyList())
    private val customOrders = MutableStateFlow<List<CustomOrder>>(emptyList())
    private val notifications = MutableStateFlow<List<Notification>>(emptyList())
    
    private var productIdCounter = 1L
    private var ticketIdCounter = 1L
    private var customOrderIdCounter = 1L
    private var notificationIdCounter = 1L
    
    init {
        // Productos de ejemplo pre-cargados
        products.value = listOf(
            Product(
                id = productIdCounter++,
                name = "Baguette",
                description = "Pan francés tradicional",
                category = "pan",
                price = 25.0,
                stock = 20,
                isActive = true,
                isFreshlyBaked = true
            ),
            Product(
                id = productIdCounter++,
                name = "Croissant",
                description = "Croissant de mantequilla",
                category = "pan",
                price = 18.0,
                stock = 15,
                isActive = true
            ),
            Product(
                id = productIdCounter++,
                name = "Pan Integral",
                description = "Pan integral con semillas",
                category = "pan",
                price = 30.0,
                stock = 10,
                isActive = true
            ),
            Product(
                id = productIdCounter++,
                name = "Concha",
                description = "Pan dulce tradicional mexicano",
                category = "pan dulce",
                price = 12.0,
                stock = 25,
                isActive = true,
                isPromotion = true,
                discount = 10
            ),
            Product(
                id = productIdCounter++,
                name = "Dona Glaseada",
                description = "Dona con glaseado de chocolate",
                category = "pan dulce",
                price = 15.0,
                stock = 18,
                isActive = true
            )
        )
    }
    
    // PRODUCTS
    fun observeLocalProducts(): Flow<List<Product>> = products
    
    fun observeActiveLocalProducts(): Flow<List<Product>> = 
        products.map { list -> list.filter { it.isActive } }
    
    suspend fun addProduct(product: Product) {
        val newProduct = product.copy(id = productIdCounter++)
        products.value = products.value + newProduct
    }
    
    suspend fun updateProduct(product: Product) {
        products.value = products.value.map { 
            if (it.id == product.id) product else it 
        }
    }
    
    suspend fun deleteProduct(product: Product) {
        products.value = products.value.filter { it.id != product.id }
    }
    
    suspend fun getProductById(id: Long): Product? {
        return products.value.find { it.id == id }
    }
    
    // TICKETS
    fun observePendingTickets(): Flow<List<Ticket>> = 
        tickets.map { list -> list.filter { it.status == "pending" } }
    
    fun observePaidTickets(): Flow<List<Ticket>> = 
        tickets.map { list -> list.filter { it.status == "paid" } }
    
    fun observeAllTickets(): Flow<List<Ticket>> = tickets
    
    suspend fun addTicket(ticket: Ticket): Long {
        val id = ticketIdCounter++
        val newTicket = ticket.copy(id = id)
        tickets.value = tickets.value + newTicket
        return id
    }
    
    suspend fun markTicketAsPaid(ticket: Ticket) {
        tickets.value = tickets.value.map { 
            if (it.id == ticket.id) it.copy(status = "paid") else it 
        }
    }
    
    suspend fun clearAllTickets() {
        tickets.value = emptyList()
    }
    
    // CUSTOM ORDERS
    fun observeOrdersByStatus(status: String): Flow<List<CustomOrder>> = 
        customOrders.map { list -> list.filter { it.status == status } }
    
    suspend fun addCustomOrder(order: CustomOrder): Long {
        val id = customOrderIdCounter++
        val newOrder = order.copy(id = id)
        customOrders.value = customOrders.value + newOrder
        return id
    }
    
    suspend fun updateCustomOrder(order: CustomOrder) {
        customOrders.value = customOrders.value.map { 
            if (it.id == order.id) order else it 
        }
    }
    
    // NOTIFICATIONS
    fun observeNotifications(userId: String): Flow<List<Notification>> = 
        notifications.map { list -> list.filter { it.targetUserId == userId || it.targetUserId == "ALL" } }
    
    fun observeUnreadCount(userId: String): Flow<Int> = 
        notifications.map { list -> 
            list.count { (it.targetUserId == userId || it.targetUserId == "ALL") && !it.isRead } 
        }
    
    suspend fun addNotification(notification: Notification) {
        val newNotification = notification.copy(id = notificationIdCounter++)
        notifications.value = notifications.value + newNotification
    }
    
    suspend fun markNotificationAsRead(id: Long) {
        notifications.value = notifications.value.map { 
            if (it.id == id) it.copy(isRead = true) else it 
        }
    }
    
    suspend fun markAllNotificationsAsRead(userId: String) {
        notifications.value = notifications.value.map { 
            if (it.targetUserId == userId || it.targetUserId == "ALL") it.copy(isRead = true) else it 
        }
    }
}
