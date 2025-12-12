package com.example.apppanaderia.views.tickets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.apppanaderia.data.model.Ticket
// 🟢 Asumimos que tienes un modelo para los items de producto dentro del ticket
// import com.example.apppanaderia.data.model.TicketItem
import com.example.apppanaderia.ui.theme.OrangePrimary
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketDetailScreen(
    navController: NavController,
    ticketId: Long,
    viewModel: TicketViewModel
) {
    var ticket by remember { mutableStateOf<Ticket?>(null) }
    var isLoading by remember { mutableStateOf(true) }


    LaunchedEffect(ticketId) {

        ticket = Ticket(
            id = ticketId,
            clientName = "Fátima",
            total = 17.00,
            status = "pending"
            // Nota: Aquí faltarían los items del ticket (productos) para listarlos
        )
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle Ticket #${ticketId}") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OrangePrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {

            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = OrangePrimary)
                }
            } else if (ticket == null) {
                Text("Error: Ticket no encontrado.", color = Color.Red)
            } else {
                TicketContent(ticket = ticket!!, viewModel = viewModel)
            }
        }
    }
}

@Composable
fun ColumnScope.TicketContent(ticket: Ticket, viewModel: TicketViewModel) {
    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale("es", "MX"))

    // Sección Cliente/Estado
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBE0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Cliente:", style = MaterialTheme.typography.titleSmall, color = Color.Gray)
            Text(ticket.clientName.takeIf { it.isNotBlank() } ?: "Cliente Anónimo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Estado:", style = MaterialTheme.typography.titleSmall, color = Color.Gray)
            Text(ticket.status.uppercase(Locale.ROOT), style = MaterialTheme.typography.titleMedium, color = if (ticket.status == "paid") Color(0xFF4CAF50) else OrangePrimary)
        }
    }

    Spacer(Modifier.height(16.dp))

    // Lista de Productos (Aquí deberías usar los ítems reales del ticket si los tienes en el modelo)
    Text("Productos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(8.dp))

    val simulatedItems = listOf(
        Pair("Pan Francés", 2 * 2.5),
        Pair("Croissant", 4 * 3.0)
    )

    LazyColumn(modifier = Modifier.weight(1f)) {
        items(simulatedItems) { (name, subtotal) ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(name)
                Text(currencyFormatter.format(subtotal))
            }
            Divider()
        }
    }

    // Pie de página (Total y Botón de Pago)
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(16.dp))

        // Total
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Total a Pagar:", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                currencyFormatter.format(ticket.total),
                style = MaterialTheme.typography.headlineMedium,
                color = OrangePrimary
            )
        }

        Spacer(Modifier.height(16.dp))

        // Botón (Solo si está pendiente)
        if (ticket.status == "pending") {
            Button(
                onClick = { viewModel.markAsPaid(ticket) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary)
            ) {
                Text("Marcar como Pagado", color = Color.White, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}