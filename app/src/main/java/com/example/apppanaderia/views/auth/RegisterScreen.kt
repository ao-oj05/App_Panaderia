package com.example.apppanaderia.views.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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

@Composable
fun RegisterScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel()
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isClient by remember { mutableStateOf(true) }
    var storeCode by remember { mutableStateOf("") }
    
    val authState by authViewModel.authState.collectAsState()
    
    // 🟢 Manejar estados de autenticación
    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Success -> {
                // Navegar al login después de registro exitoso
                navController.navigate("login") {
                    popUpTo("register") { inclusive = true }
                }
                authViewModel.resetState()
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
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
            text = "Crear Cuenta",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = OrangePrimary
        )
        Text(
            text = "Únete a nuestra panadería",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(32.dp))

        // Campos de Texto
        CustomTextField(
            value = name,
            onValueChange = { name = it },
            label = "Nombre",
            placeholder = "Tu nombre completo"
        )
        Spacer(modifier = Modifier.height(16.dp))
        CustomTextField(
            value = email,
            onValueChange = { email = it },
            label = "Correo",
            placeholder = "tu@email.com"
        )
        Spacer(modifier = Modifier.height(16.dp))
        CustomTextField(
            value = password,
            onValueChange = { password = it },
            label = "Contraseña",
            placeholder = "Crea una contraseña",
            visualTransformation = PasswordVisualTransformation()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Spacer(modifier = Modifier.height(16.dp))
        CustomTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = "Confirmar Contraseña",
            placeholder = "Confirma tu contraseña",
            visualTransformation = PasswordVisualTransformation()
        )
        
        // Campo Código de Panadería (Solo para Panaderos)
        if (!isClient) {
            Spacer(modifier = Modifier.height(16.dp))
            CustomTextField(
                value = storeCode,
                onValueChange = { storeCode = it },
                label = "Código de Sucursal",
                placeholder = "Ingresa el código de autorización"
            )
        }
        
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

        // Botón Registrar
        CustomButton(
            text = "Crear Cuenta",
            onClick = {
                if (name.isBlank() || email.isBlank() || password.isBlank()) {
                    return@CustomButton
                }
                if (password.length < 6) {
                    return@CustomButton
                }
                if (password != confirmPassword) {
                    return@CustomButton
                }

                // Validar código de tienda para panaderos
                if (!isClient) {
                    val codeRegex = "^(?=.*[0-9].*[0-9].*[0-9])(?=.*[a-zA-Z].*[a-zA-Z].*[a-zA-Z])[a-zA-Z0-9]{6}$".toRegex()
                    if (!storeCode.matches(codeRegex)) {
                        return@CustomButton
                    }
                }
                
                // 🟢 Registrar con Firebase
                val role = if (isClient) "client" else "baker"
                authViewModel.register(email, password, name, role)
            },
            isLoading = authState is AuthState.Loading,
            color = OrangePrimary
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Link Login
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("¿Ya tienes cuenta? ")
            Text(
                text = "Inicia sesión aquí",
                color = OrangePrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable {
                    navController.navigate("login")
                }
            )
        }
    }
}
