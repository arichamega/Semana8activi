package com.example.myapplication

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.myapplication.navigation.AppNavigation
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Inicializamos el ViewModel pasando la Application
        val authViewModel = AuthViewModel(application as Application)
        //
        setContent {
            MyApplicationTheme {
                // Iniciamos la navegación de la app
                AppNavigation(authViewModel)
            }
        }//
    }
}
