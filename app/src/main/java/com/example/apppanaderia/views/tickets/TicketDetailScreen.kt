package com.example.apppanaderia.views.tickets

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController

@Composable
fun TicketDetailScreen(navController: NavController, ticketId: Long, viewModel: TicketViewModel? = null) {
    Column {
        Text("Detalle Ticket #$ticketId")

    }
}

