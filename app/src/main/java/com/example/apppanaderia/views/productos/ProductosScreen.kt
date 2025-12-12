package com.example.apppanaderia.views.productos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.apppanaderia.data.model.Product
import com.example.apppanaderia.views.navigation.Routes

// Asumo que tienes este color definido, si no, usa un color naranja fijo
val OrangePrimary = Color(0xFFE65100)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductosScreen(
    viewModel: ProductoViewModel,
    onAddClick: () -> Unit,
    onEditClick: (Long) -> Unit,
    navController: NavController? = null // Mantener compatibilidad si se usa solo, pero preferible usar callbacks
) {

    // 1. Obtener la lista de productos del ViewModel
    val productList by viewModel.products.collectAsState(initial = emptyList())

    Scaffold(
        // Barra Superior
        topBar = {
            TopAppBar(
                title = { Text("Gestión de Productos") },
                // Back icon removed as it's a tab now, or optional
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OrangePrimary,
                    titleContentColor = Color.White
                )
            )
        },
        // Botón Flotante para Agregar Producto
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick, // 🟢 Callback
                containerColor = OrangePrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Agregar Producto")
            }
        }
    ) { paddingValues ->

        // 2. Contenido de la Lista
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 8.dp)
        ) {
            if (productList.isEmpty()) {
                item {
                    Text(
                        text = "No hay productos en el inventario. Agrega uno nuevo.",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                items(productList, key = { it.id }) { product ->
                    ProductListItem(
                        product = product,
                        onEdit = {
                            onEditClick(product.id)
                        },
                        onDelete = { viewModel.deleteProduct(product) }
                    )
                    Divider()
                }
            }
        }
    }
}



// --- Componente para cada ítem de la lista ---
@Composable
fun ProductListItem(product: Product, onEdit: () -> Unit, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit) // Editar al hacer clic en el ítem
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Columna de información del producto
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = product.name,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                text = "$${product.price} | Stock: ${product.stock}",
                color = Color.Gray,
                fontSize = 14.sp
            )
            Text(
                text = "Categoría: ${product.category}",
                color = Color.DarkGray,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Botón de eliminar
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = "Eliminar",
                tint = Color.Red
            )
        }
    }
}