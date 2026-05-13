package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.myapplication.model.UserModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    // Estados para la UI
    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message

    private val _isLoggedIn = MutableStateFlow<Boolean?>(null) // null significa "cargando"
    val isLoggedIn: StateFlow<Boolean?> = _isLoggedIn

    private val _loggedUserEmail = MutableStateFlow("")
    val loggedUserEmail: StateFlow<String> = _loggedUserEmail

    init {
        checkSession()
    }

    // Verificar si hay una sesión activa con Firebase
    private fun checkSession() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            _isLoggedIn.value = true
            _loggedUserEmail.value = currentUser.email ?: ""
        } else {
            _isLoggedIn.value = false
            _loggedUserEmail.value = ""
        }
    }

    // Registro de usuario con Firebase mejorado para detectar errores
    fun register(user: UserModel) {
        if (user.email.isEmpty() || user.password.isEmpty()) {
            _message.value = "Por favor, completa todos los campos"
            return
        }
        
        if (!user.email.contains("@")) {
            _message.value = "Error: Formato de correo inválido"
            return
        }

        if (user.password.length < 6) {
            _message.value = "Error: La contraseña debe tener al menos 6 caracteres"
            return
        }

        auth.createUserWithEmailAndPassword(user.email, user.password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _message.value = "Usuario registrado correctamente"
                    // Después de registrar exitosamente, actualizamos el estado de sesión
                    val firebaseUser = auth.currentUser
                    _isLoggedIn.value = true
                    _loggedUserEmail.value = firebaseUser?.email ?: ""
                } else {
                    val errorMsg = task.exception?.localizedMessage ?: "Error desconocido"
                    _message.value = "Error en Registro: $errorMsg"
                }
            }
    }

    // Inicio de sesión con Firebase
    fun login(user: UserModel, onSuccess: () -> Unit) {
        if (user.email.isEmpty() || user.password.isEmpty()) {
            _message.value = "Por favor, completa todos los campos"
            return
        }

        auth.signInWithEmailAndPassword(user.email, user.password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = auth.currentUser
                    _isLoggedIn.value = true
                    _loggedUserEmail.value = firebaseUser?.email ?: ""
                    _message.value = "Bienvenido"
                    onSuccess()
                } else {
                    // Si el login falla porque no existe el usuario o datos incorrectos
                    val errorMsg = task.exception?.localizedMessage ?: "Credenciales incorrectas"
                    _message.value = "Error en Login: $errorMsg"
                }
            }
    }

    // Cierre de sesión con Firebase
    fun logout(onSuccess: () -> Unit) {
        auth.signOut()
        _isLoggedIn.value = false
        _loggedUserEmail.value = ""
        onSuccess()
    }

    fun clearMessage() {
        _message.value = ""
    }
}
