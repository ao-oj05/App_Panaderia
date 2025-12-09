package com.example.apppanaderia.data.repository

import com.example.apppanaderia.data.dao.ProductDao
import com.example.apppanaderia.data.dao.TicketDao
import com.example.apppanaderia.data.firebase.FirebaseProductService
import com.example.apppanaderia.data.firebase.FirebaseTicketService
import com.example.apppanaderia.data.model.Product
import com.example.apppanaderia.data.model.Ticket
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(
    private val productDao: ProductDao,
    private val ticketDao: TicketDao,
    private val firebaseProductService: FirebaseProductService? = null,
    private val firebaseTicketService: FirebaseTicketService? = null
) {
    // PRODUCTS
    fun observeLocalProducts(): Flow<List<Product>> = productDao.getAllProducts()

    fun observeActiveLocalProducts(): Flow<List<Product>> = productDao.getActiveProducts()

    suspend fun addProduct(product: Product) = withContext(Dispatchers.IO) {
        productDao.insert(product)
        firebaseProductService?.pushProduct(product)
    }

    suspend fun updateProduct(product: Product) = withContext(Dispatchers.IO) {
        productDao.update(product)
        firebaseProductService?.pushProduct(product)
    }

    suspend fun deleteProduct(product: Product) = withContext(Dispatchers.IO) {
        productDao.delete(product)
        firebaseProductService?.deleteProduct(product.id)
    }

    suspend fun getProductById(id: Long) = withContext(Dispatchers.IO) {
        productDao.getById(id)
    }

    // Tikets
    fun observePendingTickets(): Flow<List<Ticket>> = ticketDao.getTicketsByStatus("pending")
    fun observePaidTickets(): Flow<List<Ticket>> = ticketDao.getTicketsByStatus("paid")
    fun observeAllTickets(): Flow<List<Ticket>> = ticketDao.getAllTickets()

    suspend fun addTicket(ticket: Ticket) = withContext(Dispatchers.IO) {
        ticketDao.insert(ticket)
        firebaseTicketService?.pushTicket(ticket)
    }

    suspend fun markTicketAsPaid(ticket: Ticket) = withContext(Dispatchers.IO) {
        val updated = ticket.copy(status = "paid")
        ticketDao.update(updated)
        firebaseTicketService?.updateTicketStatus(ticket.id, "paid")
    }

    suspend fun clearAllTickets() = withContext(Dispatchers.IO) {
        ticketDao.clearAll()
        // opcional: notificar firebase
    }
}
