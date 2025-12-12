package com.example.apppanaderia.views.productos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.apppanaderia.data.model.Product
import com.example.apppanaderia.views.components.CustomButton
import com.example.apppanaderia.views.components.CustomTextField
import com.example.apppanaderia.ui.theme.OrangePrimary
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import android.net.Uri

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevoProductoScreen(navController: NavController, viewModel: ProductoViewModel) {

    // 0. Inicializar el estado de edición a null (nuevo producto)
    LaunchedEffect(Unit) {
        viewModel.getProductById(0L)
    }

    // 1. Estados del formulario
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var stockText by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    // 🟢 PROMOCIONES Y ESTADO
    var isPromotion by remember { mutableStateOf(false) }
    var discountText by remember { mutableStateOf("") }
    var isFresh by remember { mutableStateOf(false) }

    val context = LocalContext.current
    var tempImageUri by remember { mutableStateOf<Uri?>(null) }
    
    // Función para crear archivo temporal
    fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
        val storageDir = context.getExternalFilesDir(null)
        return File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempImageUri != null) {
            imageUrl = tempImageUri.toString()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
             try {
                val file = createImageFile()
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                tempImageUri = uri
                cameraLauncher.launch(uri)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // 2. Lógica de guardar producto
    fun saveProduct() {
        if (name.isBlank() || priceText.isBlank() || stockText.isBlank()) {
            return
        }

        isSaving = true

        val newProduct = Product(
            id = 0,
            name = name,
            description = description.takeIf { it.isNotBlank() } ?: "Descripción del producto",
            category = category.takeIf { it.isNotBlank() } ?: "General",
            price = priceText.toDoubleOrNull() ?: 0.0,
            stock = stockText.toIntOrNull() ?: 0,
            imageUrl = imageUrl.takeIf { it.isNotBlank() } ?: "default_url",
            isPromotion = isPromotion,
            discount = discountText.toIntOrNull() ?: 0,
            isFreshlyBaked = isFresh
        )

        viewModel.addProduct(newProduct)
        isSaving = false
        navController.popBackStack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nuevo Producto") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OrangePrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Nombre del Producto
            CustomTextField(
                value = name,
                onValueChange = { name = it },
                label = "Nombre",
                placeholder = "Ej: Pan Francés",
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Descripción
            CustomTextField(
                value = description,
                onValueChange = { description = it },
                label = "Descripción",
                placeholder = "Descripción del producto",
                modifier = Modifier.fillMaxWidth(),
                singleLine = false,
                maxLines = 3
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Categoría
            CustomTextField(
                value = category,
                onValueChange = { category = it },
                label = "Categoría",
                placeholder = "Ej: Pan o Pastel",
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Precio
                CustomTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = "Precio",
                    placeholder = "2.5",
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    keyboardType = KeyboardType.Decimal 
                )

                // Stock Disponible
                CustomTextField(
                    value = stockText,
                    onValueChange = { stockText = it },
                    label = "Stock Disponible",
                    placeholder = "0",
                    modifier = Modifier.weight(1f).padding(start = 8.dp),
                    keyboardType = KeyboardType.Number 
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            // URL de Imagen (Opcional)
            CustomTextField(
                value = imageUrl,
                onValueChange = { imageUrl = it },
                label = "URL o Foto",
                placeholder = "URL o toma una foto",
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { 
                    permissionLauncher.launch(android.Manifest.permission.CAMERA)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
            ) {
                Text("📷 Tomar Foto")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            // 🟢 UI PROMOCIONES
             Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🥖 Recién Horneado", style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = isFresh,
                    onCheckedChange = { isFresh = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = OrangePrimary, checkedTrackColor = OrangePrimary.copy(alpha = 0.5f))
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🔥 Promoción Activa", style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = isPromotion,
                    onCheckedChange = { isPromotion = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Red, checkedTrackColor = Color.Red.copy(alpha = 0.5f))
                )
            }

            if (isPromotion) {
                Spacer(modifier = Modifier.height(8.dp))
                CustomTextField(
                    value = discountText, 
                    onValueChange = { if (it.all { char -> char.isDigit() }) discountText = it }, 
                    label = "Descuento (%)", 
                    placeholder = "Ej: 20", 
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Number
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))

            // Botón Agregar
            CustomButton(
                text = "Agregar Producto",
                onClick = ::saveProduct,
                isLoading = isSaving, 
                modifier = Modifier.fillMaxWidth(),
                color = OrangePrimary 
            )
        }
    }
}
