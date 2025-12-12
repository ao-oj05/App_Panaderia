package com.example.apppanaderia.views.productos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider // 🟢 Necesario para la Factory
import androidx.lifecycle.viewModelScope
import com.example.apppanaderia.data.model.Product
import com.example.apppanaderia.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProductoViewModel(private val repo: AppRepository) : ViewModel() {

    // 🟢 CORRECCIÓN: Se usa observeLocalProducts() que es el método correcto del repositorio.
    private val _products = repo.observeLocalProducts()
    val products: StateFlow<List<Product>> = _products.stateIn(
        scope = viewModelScope,
        started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Lógica de Favoritos (Local en memoria para el prototipo)
    private val _favorites = MutableStateFlow<Set<Long>>(emptySet())
    val favorites: StateFlow<Set<Long>> = _favorites

    fun toggleFavorite(productId: Long) {
        val currentFavorites = _favorites.value.toMutableSet()
        if (currentFavorites.contains(productId)) {
            currentFavorites.remove(productId)
        } else {
            currentFavorites.add(productId)
        }
        _favorites.value = currentFavorites
    }


    // Estado para el producto que se está editando o creando
    private val _currentProduct = MutableStateFlow<Product?>(null)
    val currentProduct: StateFlow<Product?> = _currentProduct

    // Obtener un producto por ID
    fun getProductById(productId: Long) = viewModelScope.launch {
        if (productId != 0L) {
            repo.getProductById(productId)?.let {
                _currentProduct.value = it
            }
        } else {
            _currentProduct.value = null // Para la pantalla de NuevoProducto
        }
    }

    // Funciones CRUD
    fun addProduct(product: Product) = viewModelScope.launch {
        repo.addProduct(product)
    }

    fun updateProduct(product: Product) = viewModelScope.launch {
        // Fetch old state to check for changes
        val oldProduct = repo.getProductById(product.id)
        
        repo.updateProduct(product)

        // Notify Promotion
        if (oldProduct != null && !oldProduct.isPromotion && product.isPromotion) {
             val notification = com.example.apppanaderia.data.model.Notification(
                title = "🔥 ¡Nueva Promoción!",
                message = "${product.discount}% de descuento en ${product.name}",
                type = "promotion",
                targetUserId = "ALL",
                relatedItemId = product.id
            )
            repo.addNotification(notification)
        }

        // Notify Fresh
        if (oldProduct != null && !oldProduct.isFreshlyBaked && product.isFreshlyBaked) {
            val notification = com.example.apppanaderia.data.model.Notification(
                title = "🥖 Pan Recién Horneado",
                message = "${product.name} acabado de salir del horno",
                type = "freshBaked",
                targetUserId = "ALL",
                relatedItemId = product.id
            )
            repo.addNotification(notification)
        }
    }

    fun deleteProduct(product: Product) = viewModelScope.launch {
        repo.deleteProduct(product)
    }

    // 🟢 V4: Promotion Logic
    fun togglePromotion(product: Product, isActive: Boolean, discount: Int = 0) = viewModelScope.launch {
        val updated = product.copy(isPromotion = isActive, discount = discount)
        repo.updateProduct(updated)
        
        if (isActive) {
            val notification = com.example.apppanaderia.data.model.Notification(
                title = "🔥 ¡Nueva Promoción!",
                message = "${discount}% de descuento en ${product.name}",
                type = "promotion",
                targetUserId = "ALL",
                relatedItemId = product.id
            )
            repo.addNotification(notification)
        }
    }

    // 🟢 V4: Fresh Logic
    fun toggleFreshlyBaked(product: Product, isFresh: Boolean) = viewModelScope.launch {
        val updated = product.copy(isFreshlyBaked = isFresh)
        repo.updateProduct(updated)
        
        if (isFresh) {
            val notification = com.example.apppanaderia.data.model.Notification(
                title = "🥖 Pan Recién Horneado",
                message = "${product.name} acabado de salir del horno",
                type = "freshBaked",
                targetUserId = "ALL",
                relatedItemId = product.id
            )
            repo.addNotification(notification)
        }
    }
}

