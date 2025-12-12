package com.example.apppanaderia.views.client

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.apppanaderia.data.model.Product
import com.example.apppanaderia.ui.theme.OrangePrimary
import com.example.apppanaderia.views.productos.ProductoViewModel

import com.example.apppanaderia.views.tickets.TicketViewModel

@Composable
fun ClientHomeScreen(
    viewModel: ProductoViewModel, 
    ticketViewModel: TicketViewModel,
    onLogout: () -> Unit // Parámetro añadido
) {
    val products by viewModel.products.collectAsState()
    var selectedCategory by remember { mutableStateOf("Todo") }
    val categories = listOf("Todo", "Pan", "Pasteles", "Donas", "Galletas")

    val filteredProducts = if (selectedCategory == "Todo") {
        products
    } else {
        products.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        
        Spacer(modifier = Modifier.height(24.dp))

        // Categorías
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                CategoryChip(
                    text = category,
                    isSelected = category == selectedCategory,
                    onClick = { selectedCategory = category }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Grid de Productos
        val favorites by viewModel.favorites.collectAsState()

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(filteredProducts) { product ->
                com.example.apppanaderia.views.client.components.ProductCard(
                    product = product,
                    isFavorite = favorites.contains(product.id),
                    onToggleFavorite = { viewModel.toggleFavorite(product.id) },
                    onAddToCart = { 
                        ticketViewModel.addToCart(product) 
                    }
                )
            }
        }
    }
}

@Composable
fun CategoryChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (isSelected) OrangePrimary else Color.LightGray.copy(alpha = 0.3f),
        shape = RoundedCornerShape(50),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.White else Color.Black,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            fontWeight = FontWeight.Medium
        )
    }
}

