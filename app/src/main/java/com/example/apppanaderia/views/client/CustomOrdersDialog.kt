package com.example.apppanaderia.views.client

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.apppanaderia.data.model.CustomOrder
import com.example.apppanaderia.views.orders.OrderViewModel

@Composable
fun CustomOrdersDialog(
    viewModel: OrderViewModel,
    clientId: String,
    clientName: String,
    onDismiss: () -> Unit
) {
    // Note: Ideally we observe orders for this client. 
    // Assuming ViewModel has a way to get them or we pass a flow.
    // For now, let's assume we can fetch them or we implement a simple local list for demo 
    // if ViewModel doesn't expose by Client ID yet. 
    // UPDATE: OrderViewModel doesn't expose by ClientID yet. 
    // We should fix that OR just show empty list + Create Form for now.
    
    // Let's implement the Create Form primarily.
    
    var showCreateForm by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pedidos Personalizados",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }

                if (!showCreateForm) {
                    Button(
                        onClick = { showCreateForm = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6))
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Nuevo Pedido")
                    }
                    
                    Text(
                        text = "Aquí aparecerá tu historial de pedidos (Próximamente)",
                        modifier = Modifier.padding(top = 16.dp),
                        color = Color.Gray
                    )
                } else {
                    CreateOrderForm(
                        onSubmit = { desc, qty ->
                            viewModel.createOrder(clientId, clientName, desc, qty, null)
                            showCreateForm = false
                        },
                        onCancel = { showCreateForm = false }
                    )
                }
            }
        }
    }
}

@Composable
fun CreateOrderForm(
    onSubmit: (String, Int) -> Unit,
    onCancel: () -> Unit
) {
    var description by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }

    Column {
        Text("Describe tu pedido:", fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            placeholder = { Text("Ej: Pastel de chocolate para 20 personas con decoración de Frozen") }
        )
        Spacer(modifier = Modifier.height(8.dp))
        
        Text("Cantidad:", fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = quantity,
            onValueChange = { if (it.all { char -> char.isDigit() }) quantity = it },
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onCancel,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancelar")
            }
            Button(
                onClick = { 
                    val qty = quantity.toIntOrNull() ?: 1
                    if (description.isNotBlank()) {
                        onSubmit(description, qty)
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Enviar")
            }
        }
    }
}
