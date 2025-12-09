package com.example.apppanaderia.views.productos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.apppanaderia.data.model.Product

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductosScreen(navController: NavController, viewModel: ProductoViewModel? = null) {
    Column {
        TopAppBar(title = { Text("Productos") })

        LazyColumn {
            item {
                Text(text = "Lista de productos (a implementar)")
            }
        }
        Button(onClick = { navController.navigate("nuevo_producto") }) {
            Text("Agregar Producto")
        }
    }
}
