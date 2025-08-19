package com.tudominio.passwordmanager.feature.passwords.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ssmanager.core.domain.model.Password


/**
 * Pantalla principal que muestra la lista de contraseñas guardadas.
 * Esta es la primera pantalla que ve el usuario después de autenticarse.
 *
 * @param passwords Lista de contraseñas a mostrar
 * @param onAddPassword Callback que se ejecuta cuando el usuario quiere añadir una nueva contraseña
 * @param onPasswordClick Callback que se ejecuta cuando el usuario toca una contraseña específica
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordsScreen(
    passwords: List<Password> = emptyList(),
    onAddPassword: () -> Unit = {},
    onPasswordClick: (Password) -> Unit = {}
) {
    // Scaffold proporciona la estructura básica de la pantalla con TopAppBar y FloatingActionButton
    Scaffold(
        topBar = {
            // La barra superior con el título de la aplicación
            TopAppBar(
                title = {
                    Text("Mis Contraseñas")
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            // Botón flotante para añadir nuevas contraseñas, siempre visible y accesible
            FloatingActionButton(
                onClick = onAddPassword,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Añadir nueva contraseña"
                )
            }
        }
    ) { paddingValues ->
        // El contenido principal de la pantalla, que cambia dependiendo de si hay contraseñas o no
        if (passwords.isEmpty()) {
            // Estado vacío: mensaje amigable cuando no hay contraseñas guardadas
            EmptyPasswordsContent(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
        } else {
            // Estado con datos: lista de contraseñas en un LazyColumn para rendimiento óptimo
            PasswordsList(
                passwords = passwords,
                onPasswordClick = onPasswordClick,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
        }
    }
}

/**
 * Composable que muestra un mensaje amigable cuando no hay contraseñas guardadas.
 * Esta pantalla debe motivar al usuario a añadir su primera contraseña.
 */
@Composable
private fun EmptyPasswordsContent(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icono grande para hacer la pantalla más visual
        Icon(
            Icons.Default.Add,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Título principal del estado vacío
        Text(
            text = "No tienes contraseñas guardadas",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Mensaje secundario con instrucción clara
        Text(
            text = "Toca el botón + para añadir tu primera contraseña",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
    }
}

/**
 * Composable que renderiza la lista de contraseñas usando LazyColumn para rendimiento óptimo.
 * LazyColumn solo renderiza los elementos visibles, crucial para listas grandes.
 */
@Composable
private fun PasswordsList(
    passwords: List<Password>,
    onPasswordClick: (Password) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(passwords) { password ->
            PasswordItem(
                password = password,
                onClick = { onPasswordClick(password) }
            )
        }
    }
}

/**
 * Composable que representa una contraseña individual en la lista.
 * Diseñada como una tarjeta elegante que muestra información esencial de forma clara.
 */
@Composable
private fun PasswordItem(
    password: Password,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Título principal: nombre del sitio o servicio
            Text(
                text = password.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Información secundaria: nombre de usuario
            Text(
                text = password.username,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Si hay URL, mostrarla también
            if (password.url.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = password.url,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
    }
}

/**
 * Preview para el estado vacío - útil para diseñar la experiencia cuando no hay datos
 */
//@Preview(showBackground = true)
@Composable
fun PasswordsScreenEmptyPreview() {
    MaterialTheme(
        colorScheme = darkColorScheme()
    ) {
        PasswordsScreen(
            passwords = emptyList()
        )
    }
}

/**
 * Preview con datos de ejemplo - crucial para visualizar cómo se ve con contenido real
 */
@Preview(showBackground = true)
@Composable
fun PasswordsScreenWithDataPreview() {
    MaterialTheme(
        colorScheme = darkColorScheme()
    ) {
        PasswordsScreen(
            passwords = listOf(
                Password(
                    id = 1,
                    title = "Gmail",
                    username = "usuario@gmail.com",
                    password = "contraseña_encriptada",
                    url = "https://gmail.com"
                ),
                Password(
                    id = 2,
                    title = "Facebook",
                    username = "mi_usuario",
                    password = "otra_contraseña_encriptada",
                    url = "https://facebook.com"
                ),
                Password(
                    id = 3,
                    title = "Banco Nacional",
                    username = "12345678",
                    password = "contraseña_super_segura",
                    url = "https://banconacional.com"
                )
            )
        )
    }
}