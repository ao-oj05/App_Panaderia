package com.example.apppanaderia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.apppanaderia.views.navigation.AppNavigation
import com.example.apppanaderia.ui.theme.AppPanaderiaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppPanaderiaTheme {
                AppNavigation()
            }
        }
    }
}
