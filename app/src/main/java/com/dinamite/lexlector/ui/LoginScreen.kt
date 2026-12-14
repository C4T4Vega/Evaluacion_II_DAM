package com.dinamite.lexlector.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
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
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginExitoso: () -> Unit,
    onIrARegistro: () -> Unit
) {
    // La plantilla dibuja la tapa azul con el logo y la hoja crema donde va el formulario
    PlantillaAutenticacion(
        titulo = "Iniciar sesión",
        subtitulo = "Ingresa con tu correo para seguir leyendo"
    ) {
        // Campo Correo
        CampoLex(
            valor = viewModel.correoLogin,
            onCambio = { viewModel.correoLogin = it },
            etiqueta = "Correo",
            icono = Icons.Outlined.Email,
            tipoTeclado = KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Campo Contraseña (con botón para mostrar u ocultar)
        CampoLex(
            valor = viewModel.claveLogin,
            onCambio = { viewModel.claveLogin = it },
            etiqueta = "Contraseña",
            icono = Icons.Outlined.Lock,
            esClave = true
        )

        // Mensaje de error si falla
        if (viewModel.mensajeErrorLogin.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            MensajeErrorLex(texto = viewModel.mensajeErrorLogin)
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Botón Iniciar Sesión
        BotonLex(
            texto = "Ingresar",
            onClick = {
                if (viewModel.iniciarSesion()) {
                    onLoginExitoso()
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Enlace para ir al Registro
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "¿No tienes cuenta?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onIrARegistro) {
                Text(
                    text = "Regístrate",
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
