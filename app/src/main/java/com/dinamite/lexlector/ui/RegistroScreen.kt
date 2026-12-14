package com.dinamite.lexlector.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dinamite.lexlector.ui.components.BotonLex
import com.dinamite.lexlector.ui.components.CampoLex
import com.dinamite.lexlector.ui.components.MensajeErrorLex
import com.dinamite.lexlector.ui.components.PlantillaAutenticacion
import com.dinamite.lexlector.viewmodel.AuthViewModel

@Composable
fun RegistroScreen(
    viewModel: AuthViewModel,
    onRegistroExitoso: () -> Unit,
    onVolverALogin: () -> Unit
) {
    PlantillaAutenticacion(
        titulo = "Crear cuenta",
        subtitulo = "Guarda tus apuntes y retoma tus lecturas"
    ) {
        // Nombre y apellido lado a lado para que el formulario se vea más corto
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                CampoLex(
                    valor = viewModel.nombreRegistro,
                    onCambio = { viewModel.nombreRegistro = it },
                    etiqueta = "Nombre",
                    icono = Icons.Outlined.Person
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                CampoLex(
                    valor = viewModel.apellidoRegistro,
                    onCambio = { viewModel.apellidoRegistro = it },
                    etiqueta = "Apellido",
                    icono = Icons.Outlined.Badge
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        CampoLex(
            valor = viewModel.correoRegistro,
            onCambio = { viewModel.correoRegistro = it },
            etiqueta = "Correo",
            icono = Icons.Outlined.Email,
            tipoTeclado = KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(14.dp))

        CampoLex(
            valor = viewModel.claveRegistro,
            onCambio = { viewModel.claveRegistro = it },
            etiqueta = "Contraseña",
            icono = Icons.Outlined.Lock,
            esClave = true
        )

        if (viewModel.mensajeRegistro.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            MensajeErrorLex(texto = viewModel.mensajeRegistro)
        }

        Spacer(modifier = Modifier.height(28.dp))

        BotonLex(
            texto = "Crear cuenta",
            onClick = {
                if (viewModel.registrar()) {
                    onRegistroExitoso()
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "¿Ya tienes cuenta?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onVolverALogin) {
                Text(
                    text = "Inicia sesión",
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
