package com.example.apppanaderia.views.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apppanaderia.data.model.Ticket
import com.example.apppanaderia.data.repository.AppRepository
// 🟢 IMPORTACIONES CLAVE FALTANTES 🟢
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn // Esto resuelve 'Unresolved reference stateIn'
import kotlinx.coroutines.launch

class DashboardViewModel(private val repo: AppRepository) : ViewModel() {

    // 1. Conteo de Productos para las estadísticas
    val productCount: StateFlow<Int> = repo.observeLocalProducts()
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    // 2. Lista real de Tickets Pendientes para el listado
    val pendingTicketsList: StateFlow<List<Ticket>> = repo.observePendingTickets()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // 3. Conteo de Tickets Pendientes (para la tarjeta de estadísticas)
    val pendingTicketsCount: StateFlow<Int> = pendingTicketsList
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    // 4. Conteo de Tickets Pagados (para la tarjeta de estadísticas)
    val paidTicketsCount: StateFlow<Int> = repo.observePaidTickets()
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    fun closeDay() {
        viewModelScope.launch {
            repo.clearAllTickets()
        }
    }
}