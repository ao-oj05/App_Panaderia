package com.example.apppanaderia.data.local

object SessionManager {
    var currentUserName: String = ""
    var currentUserRole: String = "" // "client" or "baker"

    // 🟢 BASE DE DATOS MOCK DE USUARIOS
    private val users = mutableListOf<UserMock>()

    data class UserMock(val username: String, val pass: String, val role: String)

    fun register(username: String, pass: String, role: String): Boolean {
        if (users.any { it.username == username }) return false // Usuario existe
        users.add(UserMock(username, pass, role))
        return true
    }

    fun login(username: String, pass: String): UserMock? {
        return users.find { it.username == username && it.pass == pass }
    }

    fun startSession(name: String, role: String) {
        currentUserName = name
        currentUserRole = role
    }

    fun clearSession() {
        currentUserName = ""
        currentUserRole = ""
    }
}
