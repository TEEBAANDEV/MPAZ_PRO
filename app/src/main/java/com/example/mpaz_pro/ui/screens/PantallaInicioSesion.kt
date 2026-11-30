package com.example.mpaz_pro.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mpaz_pro.viewmodel.AutenticacionViewModel

@Composable
fun PantallaInicioSesion(
    viewModel: AutenticacionViewModel,
    alIniciarSesionConExito: (String) -> Unit
) {
    val formulario by viewModel.formulario.collectAsState()
    val errores by viewModel.errores.collectAsState()
    val formRegistro by viewModel.formularioRegistro.collectAsState()
    val erroresRegistro by viewModel.erroresRegistro.collectAsState()
    val estadoUi by viewModel.estadoUi.collectAsState()

    var modoRegistro by remember { mutableStateOf(false) }
    val contexto = LocalContext.current
    val focusManager = LocalFocusManager.current
    val tecladoVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .systemBarsPadding()
            .imePadding(),
        contentAlignment = if (tecladoVisible) Alignment.TopCenter else Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (tecladoVisible) 10.dp else 16.dp)
        ) {
            AnimatedVisibility(visible = !tecladoVisible) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(72.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = "Escuela Marcela Paz",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }

                    Text(
                        text = "MPAZ PRO 2.º",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Escuela Marcela Paz (San Bernardo)\nApoyo Didáctico para Segundo Básico",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            TabRow(
                selectedTabIndex = if (modoRegistro) 1 else 0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = !modoRegistro,
                    onClick = { modoRegistro = false },
                    text = { Text("Iniciar Sesión", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = modoRegistro,
                    onClick = { modoRegistro = true },
                    text = { Text("Crear Cuenta", fontWeight = FontWeight.SemiBold) }
                )
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!modoRegistro) {
                        Text(
                            text = "¡Qué bueno verte de nuevo!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = formulario.rut,
                            onValueChange = { viewModel.alCambiarUsuario(it) },
                            label = { Text("Usuario / RUT") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            isError = errores.rut != null,
                            supportingText = { errores.rut?.let { Text(it) } },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = formulario.clave,
                            onValueChange = { viewModel.alCambiarClave(it) },
                            label = { Text("Contraseña") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            visualTransformation = PasswordVisualTransformation(),
                            isError = errores.clave != null,
                            supportingText = { errores.clave?.let { Text(it) } },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                    viewModel.iniciarSesion { rol ->
                                        Toast.makeText(
                                            contexto,
                                            "¡Bienvenido a MPAZ PRO!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        alIniciarSesionConExito(rol)
                                    }
                                }
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        AnimatedVisibility(visible = estadoUi.errorGeneral != null) {
                            Text(
                                text = estadoUi.errorGeneral ?: "",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Button(
                            onClick = {
                                viewModel.iniciarSesion { rol ->
                                    Toast.makeText(
                                        contexto,
                                        "¡Bienvenido a MPAZ PRO!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    alIniciarSesionConExito(rol)
                                }
                            },
                            enabled = !estadoUi.estaCargando,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (estadoUi.estaCargando) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text("Ingresar", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Text(
                            text = "Registro en Comunidad Escolar",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = formRegistro.nombreCompleto,
                            onValueChange = { viewModel.actualizarRegistroNombre(it) },
                            label = { Text("Nombre y Apellido") },
                            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                            isError = erroresRegistro.nombreCompleto != null,
                            supportingText = { erroresRegistro.nombreCompleto?.let { Text(it) } },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = formRegistro.usuario,
                            onValueChange = { viewModel.actualizarRegistroUsuario(it) },
                            label = { Text("Nombre de usuario") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            isError = erroresRegistro.usuario != null,
                            supportingText = { erroresRegistro.usuario?.let { Text(it) } },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = formRegistro.clave,
                            onValueChange = { viewModel.actualizarRegistroClave(it) },
                            label = { Text("Contraseña (mín. 4 caracteres)") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            visualTransformation = PasswordVisualTransformation(),
                            isError = erroresRegistro.clave != null,
                            supportingText = { erroresRegistro.clave?.let { Text(it) } },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Text("Perfil:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("ESTUDIANTE" to "Estudiante", "DOCENTE" to "Docente", "UTP" to "UTP").forEach { (rolId, rolLabel) ->
                                FilterChip(
                                    selected = formRegistro.rol == rolId,
                                    onClick = { viewModel.actualizarRegistroRol(rolId) },
                                    label = { Text(rolLabel) }
                                )
                            }
                        }

                        AnimatedVisibility(visible = estadoUi.errorGeneral != null) {
                            Text(
                                text = estadoUi.errorGeneral ?: "",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Button(
                            onClick = {
                                viewModel.registrarCuenta { rol ->
                                    Toast.makeText(
                                        contexto,
                                        "¡Cuenta creada con éxito!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    alIniciarSesionConExito(rol)
                                }
                            },
                            enabled = !estadoUi.estaCargando,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (estadoUi.estaCargando) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text("Crear Cuenta e Ingresar", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
