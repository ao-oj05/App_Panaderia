package com.example.apppanaderia.views.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apppanaderia.data.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class DashboardViewModel(private val repo: AppRepository) : ViewModel() {


    val pendingTickets = repo.observePendingTickets()
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val paidTickets = repo.observePaidTickets()
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    fun closeDay() {
        viewModelScope.launch {
            repo.clearAllTickets()

        }
    }
}
