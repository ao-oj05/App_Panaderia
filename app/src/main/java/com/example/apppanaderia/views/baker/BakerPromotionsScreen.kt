package com.example.apppanaderia.views.baker

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.apppanaderia.data.model.Product
import com.example.apppanaderia.ui.theme.OrangePrimary
import com.example.apppanaderia.views.productos.ProductoViewModel

@Composable
fun BakerPromotionsScreen(viewModel: ProductoViewModel) {
    val products by viewModel.products.collectAsState()
    val promotedProducts = products.filter { it.isPromotion }
    val freshProducts = products.filter { it.isFreshlyBaked }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Gestión de Promociones",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = OrangePrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Promociones Activas: ${promotedProducts.size + freshProducts.size}",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (promotedProducts.isEmpty() && freshProducts.isEmpty()) {
            // Estado vacío
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalOffer,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No hay promociones activas",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Activa promociones desde la vista de productos",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Sección Promociones
                if (promotedProducts.isNotEmpty()) {
                    item {
                        Text(
                            text = "🏷️ En Descuento",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(promotedProducts) { product ->
                        SimplePromotionCard(
                            product = product,
                            viewModel = viewModel,
                            isPromotion = true
                        )
                    }
                }

                if (freshProducts.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "🥖 Recién Horneado",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(freshProducts) { product ->
                        SimplePromotionCard(
                            product = product,
                            viewModel = viewModel,
                            isPromotion = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SimplePromotionCard(
    product: Product,
    viewModel: ProductoViewModel,
    isPromotion: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Stock: ${product.stock}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(4.dp))
                
                if (isPromotion) {
                    Text(
                        text = "Descuento: ${product.discount}%",
                        color = Color.Red,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    val discountedPrice = product.price * (1 - product.discount / 100.0)
                    Text(
                        text = "Precio: $${String.format("%.2f", discountedPrice)} (Antes $${String.format("%.2f", product.price)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.DarkGray
                    )
                } else {
                    Text(
                        text = "🔥 Recién Horneado",
                        color = OrangePrimary,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Precio: $${String.format("%.2f", product.price)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.DarkGray
                    )
                }
            }
            
            Button(
                onClick = {
                    val updatedProduct = if (isPromotion) {
                        product.copy(isPromotion = false, discount = 0)
                    } else {
                        product.copy(isFreshlyBaked = false)
                    }
                    viewModel.updateProduct(updatedProduct)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                modifier = Modifier.height(36.dp)
            ) {
                Text(
                    text = "Desactivar",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}
