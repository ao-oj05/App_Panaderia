package com.example.apppanaderia.data.firebase

import com.example.apppanaderia.data.model.Ticket
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FirebaseTicketService {

    fun observeTickets(): Flow<List<Ticket>> = flow { emit(emptyList()) }

    suspend fun pushTicket(ticket: Ticket) {
        // subir ticket a Firebase
    }

    suspend fun updateTicketStatus(ticketId: Long, status: String) {
        // actualizar status en Firebase
    }
}
