package com.example.ssmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.ssmanager.core.domain.model.Password
import com.example.ssmanager.core.ui.theme.PasswordManagerTheme
import com.tudominio.passwordmanager.feature.passwords.ui.AddEditPasswordScreen
import com.tudominio.passwordmanager.feature.passwords.ui.PasswordsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Aplicar el tema de tu aplicación a todo el contenido
            PasswordManagerTheme {
                // Surface es el contenedor base que aplica el color de fondo del tema
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Por ahora, mostrar directamente la pantalla de contraseñas
                    // Más adelante esto será controlado por un sistema de navegación
                    PasswordManagerApp()
                }
            }
        }
    }
}

sealed class Screen {
    object PasswordsList : Screen()
    object AddPassword : Screen()
    data class EditPassword(val password: Password) : Screen()
}

@Preview(showBackground = true)
@Composable
fun PasswordManagerApp() {
    // Estado de navegación - controla qué pantalla se está mostrando actualmente
    var currentScreen by remember { mutableStateOf<Screen>(Screen.PasswordsList) }

    // Estado temporal para demostrar cómo se ve la pantalla con datos
    // Más adelante esto vendrá de un ViewModel y una base de datos real
    var passwords by remember { mutableStateOf(getSamplePasswords()) }

    // Función helper para navegar a diferentes pantallas
    // Centralizar esto hace que sea fácil añadir logging, animaciones, etc. más adelante
    fun navigateToScreen(screen: Screen) {
        currentScreen = screen
    }

    // Función para añadir una nueva contraseña
    fun addPassword(newPassword: Password) {
        // Generar un ID único para la nueva contraseña
        val maxId = passwords.maxOfOrNull { it.id } ?: 0
        val passwordWithId = newPassword.copy(id = maxId + 1)

        // Añadir a la lista existente
        passwords = passwords + passwordWithId

        // Navegar de vuelta a la lista
        navigateToScreen(Screen.PasswordsList)
    }

    fun updatePassword(updatedPassword: Password) {
        // Reemplazar la contraseña existente con la versión actualizada
        passwords = passwords.map { password ->
            if (password.id == updatedPassword.id) {
                updatedPassword
            } else {
                password
            }
        }

        // Navegar de vuelta a la lista
        navigateToScreen(Screen.PasswordsList)
    }

    when (val screen = currentScreen) {
        is Screen.PasswordsList -> {
            // Pantalla principal con la lista de contraseñas
            PasswordsScreen(
                passwords = passwords,
                onAddPassword = {
                    navigateToScreen(Screen.AddPassword)
                },
                onPasswordClick = { password ->
                    // Cuando el usuario toca una contraseña, navegar a editarla
                    navigateToScreen(Screen.EditPassword(password))
                }
            )
        }

        is Screen.AddPassword -> {
            // Pantalla para añadir nueva contraseña
            AddEditPasswordScreen(
                password = null, // null indica que estamos creando una nueva
                onSave = { newPassword ->
                    addPassword(newPassword)
                },
                onNavigateBack = {
                    navigateToScreen(Screen.PasswordsList)
                }
            )
        }

        is Screen.EditPassword -> {
            // Pantalla para editar contraseña existente
            AddEditPasswordScreen(
                password = screen.password, // pasamos la contraseña a editar
                onSave = { updatedPassword ->
                    updatePassword(updatedPassword)
                },
                onNavigateBack = {
                    navigateToScreen(Screen.PasswordsList)
                }
            )
        }
    }
}

private fun getSamplePasswords(): List<Password> {
    return listOf(
        Password(
            id = 1,
            title = "Gmail Personal",
            username = "mi.email@gmail.com",
            password = "mi_contraseña_super_segura_123",
            url = "https://accounts.google.com",
            category = "Email"
        ),
        Password(
            id = 2,
            title = "Facebook",
            username = "mi_usuario_facebook",
            password = "otra_contraseña_muy_segura_456",
            url = "https://www.facebook.com",
            category = "Redes Sociales"
        ),
        Password(
            id = 3,
            title = "Banco Nación",
            username = "12345678",
            password = "contraseña_bancaria_789",
            url = "https://hb.redlink.com.ar",
            category = "Bancos",
            notes = "Recordar cambiar la contraseña cada 3 meses"
        ),
        Password(
            id = 4,
            title = "Netflix",
            username = "mi_email@gmail.com",
            password = "netflix_password_2024",
            url = "https://www.netflix.com",
            category = "Entretenimiento"
        ),
        Password(
            id = 5,
            title = "Trabajo - Slack",
            username = "juan.perez@empresa.com",
            password = "slack_trabajo_contraseña",
            url = "https://empresa.slack.com",
            category = "Trabajo",
            notes = "Usar autenticación de dos factores"
        )
    )
}