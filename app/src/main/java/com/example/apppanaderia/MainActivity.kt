package com.example.apppanaderia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.apppanaderia.views.navigation.AppNavigation
import com.example.apppanaderia.ui.theme.AppPanaderiaTheme
import com.example.apppanaderia.data.AppContainer // 🟢 Importación necesaria

class MainActivity : ComponentActivity() {

    private lateinit var container: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        container = AppContainer(applicationContext)

        setContent {
            AppPanaderiaTheme {
                // 🛑 ESTA LÍNEA DEBE EXISTIR: Resuelve el error "No parameter with name 'repository' found"
                AppNavigation(
                    repository = container.appRepository,
                    authRepository = container.authRepository
                )
            }
        }
    }
}