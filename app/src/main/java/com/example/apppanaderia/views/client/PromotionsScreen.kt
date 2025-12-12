package com.example.apppanaderia.views.client

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.apppanaderia.views.productos.ProductoViewModel
import com.example.apppanaderia.views.tickets.TicketViewModel
import com.example.apppanaderia.views.client.components.ProductCard

@Composable
fun PromotionsScreen(
    viewModel: ProductoViewModel,
    ticketViewModel: TicketViewModel
) {
    val products by viewModel.products.collectAsState()
    val favorites by viewModel.favorites.collectAsState()

    // Filtros
    val promoProducts = products.filter { it.isPromotion && it.isActive }
    val freshProducts = products.filter { it.isFreshlyBaked && it.isActive }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (freshProducts.isNotEmpty()) {
            Text(
                text = "🥖 Recién Horneado",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE65100) // Dark Orange
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.heightIn(max = 300.dp) // Limit height or let it scroll?
            ) {
                items(freshProducts) { product ->
                    ProductCard(
                        product = product,
                        isFavorite = favorites.contains(product.id),
                        onToggleFavorite = { viewModel.toggleFavorite(product.id) },
                        onAddToCart = { ticketViewModel.addToCart(product) },
                        showDiscount = true // 🟢 Mostrar descuento
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (promoProducts.isNotEmpty()) {
            Text(
                text = "🔥 Ofertas Especiales",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.Red
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                items(promoProducts) { product ->
                    ProductCard(
                        product = product,
                        isFavorite = favorites.contains(product.id),
                        onToggleFavorite = { viewModel.toggleFavorite(product.id) },
                        onAddToCart = { ticketViewModel.addToCart(product) },
                        showDiscount = true // 🟢 Mostrar descuento
                    )
                }
            }
        }
        
        if (freshProducts.isEmpty() && promoProducts.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("No hay promociones activas por el momento.", color = Color.Gray)
            }
        }
    }
}
