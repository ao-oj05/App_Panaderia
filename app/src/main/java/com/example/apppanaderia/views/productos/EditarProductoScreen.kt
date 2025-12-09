package com.example.apppanaderia.views.productos

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController

@Composable
fun EditarProductoScreen(navController: NavController, productId: Long, viewModel: ProductoViewModel? = null) {
    Column {
        Text("Editar Producto #$productId")
    }
}
