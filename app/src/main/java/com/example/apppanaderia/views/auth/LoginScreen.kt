package com.example.apppanaderia.views.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.apppanaderia.ui.theme.OrangePrimary
import com.example.apppanaderia.views.components.CustomButton
import com.example.apppanaderia.views.components.CustomTextField
import com.example.apppanaderia.data.local.SessionManager

@Composable
fun LoginScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel()
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isClient by remember { mutableStateOf(true) } // true = Cliente, false = Panadería
    
    val authState by authViewModel.authState.collectAsState()
    
    // 🟢 Manejar estados de autenticación
    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.Success -> {
                // Guardar sesión localmente
                SessionManager.startSession(state.name, state.role)
                
                // Navegar según el rol
                if (state.role == "client") {
                    navController.navigate("client_home") {
                        popUpTo("login") { inclusive = true }
                    }
                } else {
                    navController.navigate("baker_home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
                
                // Resetear estado
                authViewModel.resetState()
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Logo y Título
        Text(
            text = "🥖",
            fontSize = 64.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Panadería",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = OrangePrimary
        )
        Text(
            text = "Bienvenido de vuelta",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(32.dp))

        // Campos de Texto
        CustomTextField(
            value = email,
            onValueChange = { email = it },
            label = "Correo Electrónico",
            placeholder = "ejemplo@correo.com"
        )
        Spacer(modifier = Modifier.height(16.dp))
        CustomTextField(
            value = password,
            onValueChange = { password = it },
            label = "Contraseña",
            placeholder = "Ingresa tu contraseña",
            visualTransformation = PasswordVisualTransformation()
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Selección de Rol
        Text(
            text = "Tipo de Usuario",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = { isClient = true },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isClient) OrangePrimary else Color.LightGray
                )
            ) {
                Text("Cliente")
            }
            Button(
                onClick = { isClient = false },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!isClient) OrangePrimary else Color.LightGray
                )
            ) {
                Text("Panadería")
            }
        }
        Spacer(modifier = Modifier.height(32.dp))

        // 🟢 Mensaje de Error desde Firebase
        if (authState is AuthState.Error) {
            Text(
                text = (authState as AuthState.Error).message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        // Botón Login
        CustomButton(
            text = "Iniciar Sesión",
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    return@CustomButton
                }
                
                // 🟢 Login con Firebase
                authViewModel.login(email, password)
            },
            isLoading = authState is AuthState.Loading,
            color = if (email.isNotBlank() && password.isNotBlank()) OrangePrimary else Color.Gray
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Link Registro
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("¿No tienes cuenta? ")
            Text(
                text = "Regístrate aquí",
                color = OrangePrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable {
                    navController.navigate("register")
                }
            )
        }
    }
}
