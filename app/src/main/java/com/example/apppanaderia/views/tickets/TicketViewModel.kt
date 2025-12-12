package com.example.apppanaderia.views.tickets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.apppanaderia.data.model.Ticket
import com.example.apppanaderia.data.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update


// Define el estado para la UI de Tickets
data class TicketUiState(
    val pendingTickets: List<Ticket> = emptyList(),
    val paidTickets: List<Ticket> = emptyList(),
    val isLoading: Boolean = true,
    val isMarkingPaid: Boolean = false
)

class TicketViewModel(private val repo: AppRepository) : ViewModel() {

    // 🟢 Lógica del Carrito
    private val _cartItems = kotlinx.coroutines.flow.MutableStateFlow<List<com.example.apppanaderia.data.model.CartItem>>(emptyList())
    val cartItems: kotlinx.coroutines.flow.StateFlow<List<com.example.apppanaderia.data.model.CartItem>> = _cartItems.asStateFlow()
    val cart = cartItems // Alias para compatibilidad

    fun addToCart(product: com.example.apppanaderia.data.model.Product) {
        _cartItems.update { currentItems ->
            val existingItem = currentItems.find { it.product.id == product.id }
            if (existingItem != null) {
                currentItems.map {
                    if (it.product.id == product.id) it.copy(quantity = it.quantity + 1) else it
                }
            } else {
                currentItems + com.example.apppanaderia.data.model.CartItem(product, 1)
            }
        }
    }

    fun removeFromCart(product: com.example.apppanaderia.data.model.Product) {
        _cartItems.update { currentItems ->
            currentItems.filter { it.product.id != product.id }
        }
    }

    fun updateQuantity(product: com.example.apppanaderia.data.model.Product, delta: Int) {
        _cartItems.update { currentItems ->
            currentItems.mapNotNull { item ->
                if (item.product.id == product.id) {
                    val newQuantity = item.quantity + delta
                    if (newQuantity > 0) item.copy(quantity = newQuantity) else null
                } else {
                    item
                }
            }
        }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }

    fun calculateTotal(): Double {
        return _cartItems.value.sumOf { item ->
            val effectivePrice = if (item.product.isPromotion && item.product.discount > 0) {
                item.product.getDiscountedPrice()
            } else {
                item.product.price
            }
            effectivePrice * item.quantity
        }
    }

    // 🟢 Ticket Generado Recientemente (para mostrar Popup)
    private val _lastGeneratedTicket = kotlinx.coroutines.flow.MutableStateFlow<Ticket?>(null)
    val lastGeneratedTicket = _lastGeneratedTicket.asStateFlow()

    fun clearLastGeneratedTicket() {
        _lastGeneratedTicket.value = null
    }

    // 🟢 Generar Ticket
    fun generateTicket(clientName: String = "Cliente") {
        val currentItems = _cartItems.value
        if (currentItems.isNotEmpty()) {
             // Clona items para snapshot
             val itemsSnapshot = currentItems.toList()
             val total = calculateTotal()
             viewModelScope.launch {
                 val newTicket = Ticket(
                     clientName = clientName,
                     total = total,
                     status = "pending",
                     productCount = itemsSnapshot.sumOf { it.quantity },
                     createdAt = System.currentTimeMillis()
                 )
                 val id = repo.addTicket(newTicket)
                 
                 // Crear objeto ticket completo con el ID asignado para mostrar en popup
                 val completeTicket = newTicket.copy(id = id)
                 _lastGeneratedTicket.value = completeTicket
                 
                 clearCart()
            }
        }
    }

    // Combinar los dos flujos de tickets en un único StateFlow para la UI
    val uiState: StateFlow<TicketUiState> = repo.observeAllTickets() // Usa el método del repositorio
        .map { allTickets ->
            TicketUiState(
                // Asume que Ticket tiene una propiedad 'status' que puede ser "pending" o "paid"
                pendingTickets = allTickets.filter { it.status == "pending" },
                paidTickets = allTickets.filter { it.status == "paid" },
                isLoading = false
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TicketUiState()
        )

    /**
     * Marca un ticket específico como pagado.
     * Envía una notificación al cliente.
     */
    fun markAsPaid(ticket: Ticket) {
        viewModelScope.launch {
            repo.markTicketAsPaid(ticket)
            
            // 🟢 Enviar notificación al cliente
            val notification = com.example.apppanaderia.data.model.Notification(
                targetUserId = ticket.clientName, // Usando clientName como ID temporal
                title = "✅ Ticket Pagado",
                message = "Tu ticket #${ticket.id} por $${ticket.total} ha sido marcado como pagado. ¡Gracias por tu compra!",
                type = "general",
                relatedItemId = ticket.id
            )
            repo.addNotification(notification)
        }
    }

    /**
     * Borra todos los tickets (útil para cerrar la caja diaria).
     * Devuelve el total de ventas del día antes de borrar.
     */
    fun closeDailySession(onResult: (Double) -> Unit) {
        viewModelScope.launch {
            val totalSales = uiState.value.paidTickets.sumOf { it.total }
            repo.clearAllTickets()
            onResult(totalSales)
        }
    }
}


// 🟢 TICKET VIEW MODEL FACTORY (La que faltaba)
class TicketViewModelFactory(private val repo: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TicketViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TicketViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}