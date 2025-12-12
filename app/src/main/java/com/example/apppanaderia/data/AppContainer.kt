package com.example.apppanaderia.data

import android.content.Context
import com.example.apppanaderia.data.repository.AppRepository
import com.example.apppanaderia.data.repository.AuthRepository

// Contenedor que construye todas las dependencias
class AppContainer(private val context: Context) {

    // Repositorio de autenticación
    val authRepository: AuthRepository by lazy {
        AuthRepository()
    }

    // Repositorio principal de la app
    val appRepository: AppRepository by lazy {
        AppRepository()
    }
}