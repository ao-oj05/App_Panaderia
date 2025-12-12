package com.example.apppanaderia.views.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.apppanaderia.views.navigation.Routes // 🟢 Necesario para la navegación

// Asumo que tienes un color naranja principal en ui.theme.Color.kt
val OrangePrimary = Color(0xFFE65100)
val OrangeLight = Color(0xFFFFB74D)

@Composable
fun DashboardScreen(
    navController: NavController, 
    viewModel: DashboardViewModel,
    ticketViewModel: com.example.apppanaderia.views.tickets.TicketViewModel,
    productoViewModel: com.example.apppanaderia.views.productos.ProductoViewModel,
    onLogout: () -> Unit // Nuevo parámetro
) {
    val ticketState by ticketViewModel.uiState.collectAsState()
    val products by productoViewModel.products.collectAsState()
    val userName = com.example.apppanaderia.data.local.SessionManager.currentUserName.ifBlank { "PANADERO" }

    var showDialog by remember { mutableStateOf(false) }
    var totalSales by remember { mutableStateOf(0.0) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Caja Cerrada") },
            text = { Text("La caja del día se ha cerrado correctamente.\n\nTotal Vendido: $${totalSales}") },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Aceptar")
                }
            }
        )
    }

    Scaffold(
        topBar = { DashboardTopBar(userName, onLogout) }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Stats
            item { 
                StatsRow(
                    productsCount = products.size,
                    pendingTicketsCount = ticketState.pendingTickets.size,
                    paidTicketsCount = ticketState.paidTickets.size
                ) 
            }

            // Ticket Management
            item { 
                TicketsManagementSection(
                    pendingTickets = ticketState.pendingTickets,
                    onMarkAsPaid = { ticket -> ticketViewModel.markAsPaid(ticket) },
                    onCloseRegister = { 
                        ticketViewModel.closeDailySession { total ->
                            totalSales = total
                            showDialog = true
                        }
                    }
                ) 
            }
        }
    }
}

@Composable
fun DashboardTopBar(userName: String, onLogout: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(OrangePrimary)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Panel Panadería",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onLogout) {
                Icon(
                    imageVector = Icons.Filled.Logout,
                    contentDescription = "Cerrar Sesión",
                    tint = Color.White
                )
            }
        }
        Text(
            text = "Bienvenido, $userName",
            color = Color.White,
            fontSize = 14.sp
        )
    }
}

@Composable
fun StatsRow(productsCount: Int, pendingTicketsCount: Int, paidTicketsCount: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        StatCard(
            title = "Productos",
            value = productsCount.toString(),
            color = Color(0xFF4CAF50),
            modifier = Modifier.weight(1f).padding(end = 8.dp)
        )
        StatCard(
            title = "Pendientes",
            value = pendingTicketsCount.toString(),
            color = OrangeLight,
            modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
        )
        StatCard(
            title = "Pagados",
            value = paidTicketsCount.toString(),
            color = Color(0xFF64B5F6),
            modifier = Modifier.weight(1f).padding(start = 8.dp)
        )
    }
}

@Composable
fun StatCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, color = Color.White, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun TicketsManagementSection(
    pendingTickets: List<com.example.apppanaderia.data.model.Ticket>,
    onMarkAsPaid: (com.example.apppanaderia.data.model.Ticket) -> Unit,
    onCloseRegister: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Gestión de Tickets",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
            Button(
                onClick = onCloseRegister,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(text = "Cerrar Caja", fontSize = 12.sp)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Tickets Pendientes", fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))

        if (pendingTickets.isEmpty()) {
            Text("No hay tickets pendientes", color = Color.Gray, fontSize = 14.sp)
        } else {
            pendingTickets.forEach { ticket ->
                TicketItem(ticket = ticket, onMarkAsPaid = { onMarkAsPaid(ticket) })
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun TicketItem(ticket: com.example.apppanaderia.data.model.Ticket, onMarkAsPaid: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.Yellow.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "#${ticket.id} ${ticket.clientName}", fontWeight = FontWeight.Bold)
                Text(text = "${ticket.productCount} productos | $${ticket.total}", fontSize = 14.sp)
            }
            TextButton(onClick = onMarkAsPaid) {
                Text("Cobrar")
            }
        }
    }
}
