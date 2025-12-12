package com.example.apppanaderia.views.baker

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.apppanaderia.data.model.CustomOrder
import com.example.apppanaderia.views.orders.OrderViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrdersManagementScreen(viewModel: OrderViewModel) {
    // For simplicity, we fetch all non-completed orders or allow filtering.
    // Ideally we have tabs: Pendientes, Confirmados, Listos.
    // We'll use "pending" as default view for now.
    
    var selectedStatus by remember { mutableStateOf("pending") }
    val orders by viewModel.getOrdersByStatus(selectedStatus).collectAsState(initial = emptyList())

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Gestión de Pedidos",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Filter Tabs
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedStatus == "pending",
                onClick = { selectedStatus = "pending" },
                label = { Text("Pendientes") }
            )
            FilterChip(
                selected = selectedStatus == "confirmed",
                onClick = { selectedStatus = "confirmed" },
                label = { Text("Confirmados") }
            )
            FilterChip(
                selected = selectedStatus == "ready",
                onClick = { selectedStatus = "ready" },
                label = { Text("Listos") }
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(orders) { order ->
                OrderItemCard(
                    order = order,
                    onUpdateStatus = { statusWithPrice ->
                        // 🟢 Parse status and price
                        if (statusWithPrice.startsWith("confirmed:")) {
                            val price = statusWithPrice.substringAfter(":").toDoubleOrNull()
                            viewModel.updateStatus(order, "confirmed", finalPrice = price)
                            
                            // Update estimatedPrice in the order
                            if (price != null) {
                                viewModel.updateOrderPrice(order, price)
                            }
                        } else {
                            viewModel.updateStatus(order, statusWithPrice)
                        }
                    }
                )
            }
        }
        
        if (orders.isEmpty()) {
            Box(Modifier.fillMaxSize().weight(1f), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("No hay pedidos en estado: $selectedStatus", color = Color.Gray)
            }
        }
    }
}

@Composable
fun OrderItemCard(
    order: CustomOrder,
    onUpdateStatus: (String) -> Unit
) {
    var priceText by remember { mutableStateOf(order.estimatedPrice?.toString() ?: "") }
    
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Cliente: ${order.clientName}",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(order.createdAt)),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text("Descripción: ${order.description}")
            Text("Cantidad: ${order.quantity}")
            
            // 🟢 Campo de Precio
            if (order.status == "pending" || order.status == "confirmed") {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) priceText = it },
                    label = { Text("Precio Estimado ($)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            } else if (order.estimatedPrice != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Precio: $${order.estimatedPrice}", fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Actions based on status
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                when (order.status) {
                    "pending" -> {
                        Button(
                            onClick = { onUpdateStatus("cancelled") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.7f))
                        ) {
                            Text("Rechazar")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = { 
                            // 🟢 Save price if provided, then confirm
                            val price = priceText.toDoubleOrNull()
                            if (price != null && price > 0) {
                                // Update order with price
                                // This will be handled by updating the onUpdateStatus signature
                                onUpdateStatus("confirmed:$price")
                            } else {
                                onUpdateStatus("confirmed")
                            }
                        }) {
                            Text("Confirmar")
                        }
                    }
                    "confirmed" -> {
                        Button(onClick = { onUpdateStatus("ready") }) {
                            Text("Marcar Listo")
                        }
                    }
                    "ready" -> {
                        Button(
                            onClick = { onUpdateStatus("delivered") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                        ) {
                            Text("Entregado")
                        }
                    }
                }
            }
        }
    }
}
