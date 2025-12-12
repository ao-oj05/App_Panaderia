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
fun EditarProductoScreen(navController: NavController, productId: Long, viewModel: ProductoViewModel) {

    // 1. Cargar el producto al iniciar la pantalla
    LaunchedEffect(productId) {
        viewModel.getProductById(productId)
    }

    val currentProduct by viewModel.currentProduct.collectAsState()

    // 3. Estados del formulario
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var stockText by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    // 🟢 Nuevos Estados
    var isPromotion by remember { mutableStateOf(false) }
    var discountText by remember { mutableStateOf("0") }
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

    // 4. Efecto para rellenar los campos cuando el producto carga
    LaunchedEffect(currentProduct) {
        currentProduct?.let { product ->
            name = product.name
            description = product.description
            category = product.category
            priceText = product.price.toString()
            stockText = product.stock.toString()
            // Si es la imagen por defecto, dejar el campo vacío para que no estorbe
            imageUrl = if (product.imageUrl == "default_url") "" else (product.imageUrl ?: "")
            
            // 🟢 Rellenar estados nuevos
            isPromotion = product.isPromotion
            discountText = product.discount.toString()
            isFresh = product.isFreshlyBaked
        }
    }

    // 5. Lógica de actualizar producto
    fun updateProduct() {
        if (currentProduct == null || name.isBlank() || priceText.isBlank() || stockText.isBlank()) {
            return
        }

        isSaving = true

        val updatedProduct = currentProduct!!.copy(
            name = name,
            description = description.takeIf { it.isNotBlank() } ?: "Descripción del producto",
            category = category.takeIf { it.isNotBlank() } ?: "General",
            price = priceText.toDoubleOrNull() ?: 0.0,
            stock = stockText.toIntOrNull() ?: 0,
            imageUrl = imageUrl.takeIf { it.isNotBlank() } ?: "default_url",
            
            // 🟢 Actualizar campos nuevos
            isPromotion = isPromotion,
            discount = discountText.toIntOrNull() ?: 0,
            isFreshlyBaked = isFresh
        )

        viewModel.updateProduct(updatedProduct)
        isSaving = false
        navController.popBackStack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Producto #$productId") },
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
        if (currentProduct == null && productId != 0L) {
            Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Mismos campos de formulario que NuevoProductoScreen
                CustomTextField(value = name, onValueChange = { name = it }, label = "Nombre", placeholder = "Ej: Pan Francés", modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(16.dp))
                CustomTextField(value = description, onValueChange = { description = it }, label = "Descripción", placeholder = "Descripción del producto", modifier = Modifier.fillMaxWidth(), singleLine = false, maxLines = 3)
                Spacer(modifier = Modifier.height(16.dp))

                // Dropdown de Categorías
                val categories = listOf("Donas", "Panes", "Pasteles", "Galletas")
                var expanded by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Categoría") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OrangePrimary,
                            cursorColor = OrangePrimary,
                            focusedLabelColor = OrangePrimary
                        ),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        categories.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    category = option
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    CustomTextField(value = priceText, onValueChange = { priceText = it }, label = "Precio", placeholder = "2.5", modifier = Modifier.weight(1f).padding(end = 8.dp), keyboardType = KeyboardType.Decimal)
                    CustomTextField(value = stockText, onValueChange = { stockText = it }, label = "Stock Disponible", placeholder = "0", modifier = Modifier.weight(1f).padding(start = 8.dp), keyboardType = KeyboardType.Number)
                }
                Spacer(modifier = Modifier.height(16.dp))

                CustomTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = "URL o Foto", placeholder = "URL o toma una foto", modifier = Modifier.fillMaxWidth())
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

                // 🟢 PROMOCIONES Y ESTADO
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

                // Botón Guardar Cambios
                CustomButton(
                    text = "Guardar Cambios",
                    onClick = ::updateProduct,
                    isLoading = isSaving,
                    modifier = Modifier.fillMaxWidth(),
                    color = OrangePrimary
                )
            }
        }
    }
}
