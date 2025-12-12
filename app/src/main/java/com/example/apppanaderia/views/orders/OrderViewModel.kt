package com.example.apppanaderia.views.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apppanaderia.data.model.CustomOrder
import com.example.apppanaderia.data.model.Notification
import com.example.apppanaderia.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OrderViewModel(
    private val repository: AppRepository
) : ViewModel() {

    // For Client: view their own orders logic would go here if needed, 
    // or we can reuse repository.customOrderDao.getOrdersByClient directly in UI 
    // but better to expose via ViewModel.
    
    // For Bakery: view all orders by status
    fun getOrdersByStatus(status: String) = repository.observeOrdersByStatus(status)

    // Actions
    fun createOrder(clientId: String, clientName: String, description: String, quantity: Int, estimatedPrice: Double?) = viewModelScope.launch {
        val newOrder = CustomOrder(
            clientId = clientId,
            clientName = clientName,
            description = description,
            quantity = quantity,
            estimatedPrice = estimatedPrice,
            status = "pending"
        )
        val orderId = repository.addCustomOrder(newOrder)
        
        // Notify Client (confirmation of receipt)? Optional.
        // Notify Bakery? Usually this is via backend functions, but local DB just updates.
    }

    fun updateStatus(order: CustomOrder, newStatus: String, finalPrice: Double? = null, notes: String? = null) = viewModelScope.launch {
        val updated = order.copy(
            status = newStatus,
            finalPrice = finalPrice ?: order.finalPrice,
            bakeryNotes = notes ?: order.bakeryNotes
        )
        repository.updateCustomOrder(updated)

        // Notify Client
        val message = when (newStatus) {
            "confirmed" -> if (order.estimatedPrice != null) {
                "Tu pedido '${order.description}' ha sido confirmado. Precio: $${order.estimatedPrice}"
            } else {
                "Tu pedido '${order.description}' ha sido confirmado."
            }
            "ready" -> "¡Tu pedido '${order.description}' está listo!"
            "cancelled" -> "Tu pedido '${order.description}' ha sido cancelado."
            else -> "Actualización en tu pedido: $newStatus"
        }

        val notification = Notification(
            targetUserId = order.clientId,
            title = "🔔 Actualización de Pedido",
            message = message,
            type = "order",
            relatedItemId = order.id
        )
        repository.addNotification(notification)
    }
    
    // 🟢 Nueva función para actualizar precio
    fun updateOrderPrice(order: CustomOrder, price: Double) = viewModelScope.launch {
        val updated = order.copy(estimatedPrice = price)
        repository.updateCustomOrder(updated)
        
        // Notificar al cliente sobre el precio
        val notification = Notification(
            targetUserId = order.clientId,
            title = "💰 Precio de Pedido",
            message = "El precio estimado para tu pedido '${order.description}' es: $${price}",
            type = "order",
            relatedItemId = order.id
        )
        repository.addNotification(notification)
    }
}
