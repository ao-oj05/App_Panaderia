package com.example.apppanaderia.data.firebase

import com.example.apppanaderia.data.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow


class FirebaseProductService {


    fun observeProducts(): Flow<List<Product>> = flow {
        emit(emptyList()) // placeholder
    }

    suspend fun pushProduct(product: Product) {
        // subir product a Firebase
    }

    suspend fun deleteProduct(productId: Long) {
        // borrar en Firebase
    }
}
