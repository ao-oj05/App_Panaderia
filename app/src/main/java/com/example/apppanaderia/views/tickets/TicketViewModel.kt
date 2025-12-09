package com.example.apppanaderia.views.tickets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apppanaderia.data.model.Ticket
import com.example.apppanaderia.data.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TicketViewModel(private val repo: AppRepository) : ViewModel() {

    val pendingTickets: StateFlow<List<Ticket>> = repo.observePendingTickets()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val paidTickets: StateFlow<List<Ticket>> = repo.observePaidTickets()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun addTicket(ticket: Ticket) {
        viewModelScope.launch { repo.addTicket(ticket) }
    }

    fun markAsPaid(ticket: Ticket) {
        viewModelScope.launch { repo.markTicketAsPaid(ticket) }
    }
}
