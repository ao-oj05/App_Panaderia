package com.example.apppanaderia.views.productos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apppanaderia.data.model.Product
import com.example.apppanaderia.data.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProductoViewModel(private val repo: AppRepository) : ViewModel() {

    // 🟢 CORRECCIÓN: Cambiado de observeAllProducts() a observeLocalProducts()
    val products: StateFlow<List<Product>> = repo.observeLocalProducts()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun addProduct(product: Product) {
        viewModelScope.launch { repo.addProduct(product) }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch { repo.updateProduct(product) }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch { repo.deleteProduct(product) }
    }
}