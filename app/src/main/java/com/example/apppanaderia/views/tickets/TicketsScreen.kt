package com.example.apppanaderia.views.tickets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.apppanaderia.data.model.Ticket
import com.example.apppanaderia.ui.theme.OrangePrimary // Importación correcta del color
import com.example.apppanaderia.views.components.EmptyState // Importación de componente para estado vacío
import com.example.apppanaderia.views.navigation.Routes
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketsScreen(navController: NavController, viewModel: TicketViewModel) { // 🟢 View Model ya no es nullable

    // Observar el estado de la UI del ViewModel
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Tickets") },
                // Botón de Cerrar Sesión / Cerrar Caja (o ir a login, según la ruta)
                actions = {
                    IconButton(onClick = { /* Lógica de cerrar sesión / ir a login */ }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar Sesión", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OrangePrimary,
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            // Asumiendo que esta pantalla es parte de un BottomBar,
            // la navegación ya la maneja el componente principal (ej: el DashboardScreen si usas un BottomBar anidado)
        }
    ) { paddingValues ->

        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = OrangePrimary)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // --- 1. TICKETS PENDIENTES ---
            item {
                Text("Pendientes", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
            }

            if (uiState.pendingTickets.isEmpty()) {
                item {
                    EmptyState(message = "No tienes tickets pendientes.")
                }
            } else {
                items(uiState.pendingTickets) { ticket ->
                    TicketItemCard(
                        ticket = ticket,
                        onClick = { navController.navigate(Routes.TicketDetail.createRoute(ticket.id)) },
                        onMarkAsPaid = { viewModel.markAsPaid(it) }
                    )
                }
            }

            // --- 2. TICKETS PAGADOS ---
            item {
                Spacer(Modifier.height(16.dp))
                Text("Pagados", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
            }

            if (uiState.paidTickets.isEmpty()) {
                item {
                    EmptyState(message = "No tienes tickets pagados.")
                }
            } else {
                items(uiState.paidTickets) { ticket ->
                    TicketItemCard(
                        ticket = ticket,
                        isPaid = true,
                        onClick = { navController.navigate(Routes.TicketDetail.createRoute(ticket.id)) }
                    )
                }
            }
        }
    }
}

// ------------------------------------------------
// Componente Reutilizable para mostrar un Ticket
// ------------------------------------------------

@Composable
fun TicketItemCard(
    ticket: Ticket,
    isPaid: Boolean = false,
    onClick: (Ticket) -> Unit,
    onMarkAsPaid: ((Ticket) -> Unit)? = null // Solo presente si no está pagado
) {
    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale("es", "MX")) // Formato de moneda

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 100.dp),
        onClick = { onClick(ticket) },
        colors = CardDefaults.cardColors(
            containerColor = if (isPaid) Color(0xFFF0F0F0) else Color(0xFFFFFBE0) // Color de fondo claro para Pendientes
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Fila Superior: Número y Total
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ticket #${ticket.id}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = currencyFormatter.format(ticket.total),
                    style = MaterialTheme.typography.headlineSmall,
                    color = if (isPaid) Color.DarkGray else OrangePrimary
                )
            }
            Spacer(Modifier.height(4.dp))

            // Estado y Detalles
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Asumo que el modelo Ticket tiene una propiedad 'userName' o similar
                Text(
                    text = ticket.clientName.takeIf { it.isNotBlank() } ?: "Cliente Anónimo",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                Spacer(Modifier.width(8.dp))
                if (!isPaid) {
                    // Botón para marcar como pagado (Solo visible si está pendiente)
                    Button(
                        onClick = { onMarkAsPaid?.invoke(ticket) },
                        colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.offset(y = (-2).dp)
                    ) {
                        Text("Esperando pago", color = Color.White)
                    }
                } else {
                    Text(
                        text = "Pagado",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF4CAF50) // Verde para pagado
                    )
                }
            }
        }
    }
}