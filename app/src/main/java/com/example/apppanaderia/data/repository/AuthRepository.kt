package com.example.apppanaderia.data.repository

/**
 * Repositorio para manejar autenticación en memoria
 */
class AuthRepository {
    
    // Lista de usuarios en memoria (email -> Triple(password, name, role))
    private val users = mutableMapOf<String, Triple<String, String, String>>()
    
    // Usuario actual (email)
    private var currentUserEmail: String? = null
    
    init {
        // Usuarios de prueba pre-cargados
        users["aliciaocana49@gmail.com"] = Triple("123456", "Alicia Ocaña", "client")
        users["panadero@gmail.com"] = Triple("123456", "Panadero Principal", "baker")
        users["cliente@gmail.com"] = Triple("123456", "Cliente Demo", "client")
    }
    
    /**
     * Registrar nuevo usuario
     * @param email Correo electrónico
     * @param password Contraseña
     * @param name Nombre del usuario
     * @param role Rol: "client" o "baker"
     * @return Result con email si es exitoso, o error
     */
    suspend fun register(
        email: String, 
        password: String, 
        name: String,
        role: String
    ): Result<String> {
        return try {
            if (users.containsKey(email)) {
                throw Exception("El correo ya está registrado")
            }
            
            users[email] = Triple(password, name, role)
            Result.success(email)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Iniciar sesión
     * @param email Correo electrónico
     * @param password Contraseña
     * @return Result con Triple(email, role, name) si es exitoso
     */
    suspend fun login(email: String, password: String): Result<Triple<String, String, String>> {
        return try {
            val userData = users[email] ?: throw Exception("Usuario no encontrado")
            val (storedPassword, name, role) = userData
            
            if (storedPassword != password) {
                throw Exception("Contraseña incorrecta")
            }
            
            currentUserEmail = email
            Result.success(Triple(email, role, name))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Cerrar sesión
     */
    fun logout() {
        currentUserEmail = null
    }
    
    /**
     * Obtener usuario actual
     */
    fun getCurrentUserId(): String? {
        return currentUserEmail
    }
    
    /**
     * Verificar si hay un usuario autenticado
     */
    fun isUserLoggedIn(): Boolean {
        return currentUserEmail != null
    }
}
