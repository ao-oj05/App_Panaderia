package com.example.apppanaderia.views.client

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.apppanaderia.data.model.Ticket
import com.example.apppanaderia.ui.theme.OrangePrimary
import com.example.apppanaderia.views.tickets.TicketViewModel

@Composable
fun ClientTicketsScreen(viewModel: TicketViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Pendientes", "Pagados")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = OrangePrimary
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }

        val ticketsToShow = if (selectedTab == 0) uiState.pendingTickets else uiState.paidTickets

        if (ticketsToShow.isEmpty()) {
             Box(modifier = Modifier.fillMaxSize(), androidx.compose.ui.Alignment.Center) {
                 Text(
                     text = if (selectedTab == 0) "No tienes tickets pendientes" else "No tienes tickets pagados",
                     color = Color.Gray
                 )
             }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(ticketsToShow) { ticket ->
                    TicketCard(ticket = ticket, isPending = selectedTab == 0)
                }
            }
        }
    }
}

@Composable
fun TicketCard(ticket: Ticket, isPending: Boolean) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isPending) Color(0xFFFFF9C4) else Color(0xFFC8E6C9) // Amarillo o Verde claro
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Ticket #${ticket.id}",
                    fontWeight = FontWeight.Bold,
                    color = if (isPending) Color(0xFFFBC02D) else Color(0xFF388E3C)
                )
                Text(
                    text = "$${ticket.total}",
                    fontWeight = FontWeight.Bold
                )
            }
            Text("Productos: ${ticket.productCount}")
            Spacer(modifier = Modifier.height(8.dp))
            if (isPending) {
                Text("⏳ Esperando pago", color = Color(0xFFF57F17), fontWeight = FontWeight.Medium)
            } else {
                Text("✓ Pagado", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
            }
        }
    }
}
