package com.tudominio.passwordmanager.feature.passwords.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ssmanager.core.domain.model.Password
import com.example.ssmanager.core.domain.model.PasswordCategories

/**
 * Pantalla para añadir o editar contraseñas. Esta pantalla maneja ambos casos
 * usando el mismo formulario, adaptándose según si recibe una contraseña existente o no.
 *
 * @param password La contraseña a editar (null para crear una nueva)
 * @param onSave Callback que se ejecuta cuando el usuario guarda la contraseña
 * @param onNavigateBack Callback para regresar a la pantalla anterior
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditPasswordScreen(
    password: Password? = null,
    onSave: (Password) -> Unit = {},
    onNavigateBack: () -> Unit = {}
) {
    // Estados para cada campo del formulario. Inicializamos con los valores
    // de la contraseña existente si estamos editando, o con valores vacíos si estamos creando
    var title by remember { mutableStateOf(password?.title ?: "") }
    var username by remember { mutableStateOf(password?.username ?: "") }
    var passwordText by remember { mutableStateOf(password?.password ?: "") }
    var url by remember { mutableStateOf(password?.url ?: "") }
    var notes by remember { mutableStateOf(password?.notes ?: "") }
    var category by remember { mutableStateOf(password?.category ?: PasswordCategories.GENERAL) }

    // Estados para la interfaz de usuario
    var isPasswordVisible by remember { mutableStateOf(false) }
    var showCategoryDropdown by remember { mutableStateOf(false) }

    // Estados para validación - nos ayudan a mostrar errores cuando el usuario
    // intenta guardar datos inválidos
    var titleError by remember { mutableStateOf<String?>(null) }
    var usernameError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    // Determinar si estamos en modo edición o creación basado en si recibimos una contraseña
    val isEditing = password != null
    val screenTitle = if (isEditing) "Editar Contraseña" else "Nueva Contraseña"

    // FocusManager para navegar entre campos del formulario cuando el usuario presiona "Siguiente"
    val focusManager = LocalFocusManager.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(screenTitle) },
                navigationIcon = {
                    // Botón para regresar a la pantalla anterior
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar"
                        )
                    }
                },
                actions = {
                    // Botón para guardar la contraseña
                    IconButton(
                        onClick = {
                            // Validar campos antes de guardar
                            val validation = validateFields(title, username, passwordText)
                            titleError = validation.titleError
                            usernameError = validation.usernameError
                            passwordError = validation.passwordError

                            // Si la validación es exitosa, crear y guardar la contraseña
                            if (validation.isValid) {
                                val newPassword = if (isEditing) {
                                    // Si estamos editando, mantener el ID y timestamps originales
                                    password!!.copy(
                                        title = title.trim(),
                                        username = username.trim(),
                                        password = passwordText,
                                        url = url.trim(),
                                        notes = notes.trim(),
                                        category = category,
                                        updatedAt = System.currentTimeMillis()
                                    )
                                } else {
                                    // Si estamos creando, usar un ID temporal (la base de datos asignará el real)
                                    Password(
                                        title = title.trim(),
                                        username = username.trim(),
                                        password = passwordText,
                                        url = url.trim(),
                                        notes = notes.trim(),
                                        category = category
                                    )
                                }
                                onSave(newPassword)
                            }
                        }
                    ) {
                        Icon(
                            Icons.Default.Done,
                            contentDescription = "Guardar"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        // Contenido principal del formulario con scroll para dispositivos pequeños
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Campo de título - obligatorio
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    // Limpiar error cuando el usuario empieza a escribir
                    if (titleError != null) titleError = null
                },
                label = { Text("Título *") },
                placeholder = { Text("ej: Gmail, Facebook, Banco") },
                modifier = Modifier.fillMaxWidth(),
                isError = titleError != null,
                supportingText = titleError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            // Campo de nombre de usuario - obligatorio
            OutlinedTextField(
                value = username,
                onValueChange = {
                    username = it
                    if (usernameError != null) usernameError = null
                },
                label = { Text("Usuario / Email *") },
                placeholder = { Text("tu_usuario o email@ejemplo.com") },
                modifier = Modifier.fillMaxWidth(),
                isError = usernameError != null,
                supportingText = usernameError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            // Campo de contraseña - obligatorio, con funcionalidad de mostrar/ocultar
            OutlinedTextField(
                value = passwordText,
                onValueChange = {
                    passwordText = it
                    if (passwordError != null) passwordError = null
                },
                label = { Text("Contraseña *") },
                modifier = Modifier.fillMaxWidth(),
                isError = passwordError != null,
                supportingText = passwordError?.let { { Text(it) } },
                visualTransformation = if (isPasswordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    // Botón para alternar visibilidad de la contraseña
                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                        Icon(
                            imageVector = if (isPasswordVisible) {
                                Icons.Default.VisibilityOff
                            } else {
                                Icons.Default.Visibility
                            },
                            contentDescription = if (isPasswordVisible) {
                                "Ocultar contraseña"
                            } else {
                                "Mostrar contraseña"
                            }
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            // Campo de URL - opcional
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("URL del sitio web") },
                placeholder = { Text("https://ejemplo.com") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            // Selector de categoría usando un menú desplegable
            ExposedDropdownMenuBox(
                expanded = showCategoryDropdown,
                onExpandedChange = { showCategoryDropdown = it }
            ) {
                OutlinedTextField(
                    value = category,
                    onValueChange = { },
                    readOnly = true,
                    label = { Text("Categoría") },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showCategoryDropdown) }
                )

                ExposedDropdownMenu(
                    expanded = showCategoryDropdown,
                    onDismissRequest = { showCategoryDropdown = false }
                ) {
                    PasswordCategories.allCategories.forEach { categoryOption ->
                        DropdownMenuItem(
                            text = { Text(categoryOption) },
                            onClick = {
                                category = categoryOption
                                showCategoryDropdown = false
                            }
                        )
                    }
                }
            }

            // Campo de notas - opcional, más grande para texto largo
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notas adicionales") },
                placeholder = { Text("Información adicional, recordatorios, etc.") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 4,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() }
                )
            )

            // Espaciado adicional para asegurar que el último campo sea visible
            // cuando aparece el teclado virtual
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * Clase de datos para encapsular los resultados de validación del formulario.
 * Esto hace que el código de validación sea más organizado y reutilizable.
 */
private data class ValidationResult(
    val isValid: Boolean,
    val titleError: String? = null,
    val usernameError: String? = null,
    val passwordError: String? = null
)

/**
 * Función que valida todos los campos del formulario y devuelve los errores encontrados.
 * Separar la validación en su propia función hace que sea más fácil testear y modificar.
 */
private fun validateFields(
    title: String,
    username: String,
    password: String
): ValidationResult {
    val errors = mutableListOf<String>()
    var titleError: String? = null
    var usernameError: String? = null
    var passwordError: String? = null

    // Validar título
    when {
        title.isBlank() -> {
            titleError = "El título es obligatorio"
            errors.add(titleError)
        }
        title.length < 2 -> {
            titleError = "El título debe tener al menos 2 caracteres"
            errors.add(titleError)
        }
    }

    // Validar nombre de usuario
    when {
        username.isBlank() -> {
            usernameError = "El usuario o email es obligatorio"
            errors.add(usernameError)
        }
        username.length < 2 -> {
            usernameError = "El usuario debe tener al menos 2 caracteres"
            errors.add(usernameError)
        }
    }

    // Validar contraseña
    when {
        password.isBlank() -> {
            passwordError = "La contraseña es obligatoria"
            errors.add(passwordError)
        }
        password.length < 4 -> {
            passwordError = "La contraseña debe tener al menos 4 caracteres"
            errors.add(passwordError)
        }
    }

    return ValidationResult(
        isValid = errors.isEmpty(),
        titleError = titleError,
        usernameError = usernameError,
        passwordError = passwordError
    )
}

/**
 * Preview para modo creación - formulario vacío
 */
@Preview(showBackground = true)
@Composable
fun AddPasswordScreenPreview() {
    MaterialTheme {
        AddEditPasswordScreen(
            password = null
        )
    }
}

/**
 * Preview para modo edición - formulario con datos existentes
 */
@Preview(showBackground = true)
@Composable
fun EditPasswordScreenPreview() {
    MaterialTheme {
        AddEditPasswordScreen(
            password = Password(
                id = 1,
                title = "Gmail",
                username = "usuario@gmail.com",
                password = "mi_contraseña_segura",
                url = "https://gmail.com",
                category = "Email",
                notes = "Cuenta principal de trabajo"
            )
        )
    }
}