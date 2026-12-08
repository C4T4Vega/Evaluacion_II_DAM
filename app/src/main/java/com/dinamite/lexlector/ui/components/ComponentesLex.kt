package com.dinamite.lexlector.ui.components

import android.app.Activity
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dinamite.lexlector.R
import com.dinamite.lexlector.ui.theme.AzulMarino
import com.dinamite.lexlector.ui.theme.DoradoBrillante
import com.dinamite.lexlector.ui.theme.FuenteTitulos
import com.dinamite.lexlector.ui.theme.NocheSuperficie
import com.dinamite.lexlector.ui.theme.PapelCrema

/** Devuelve true si el tema actual es oscuro (fondo con poca luminosidad). */
@Composable
fun esTemaOscuro(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

/** Color de la "tapa" de marca: azul marino en modo claro, azul noche en modo oscuro. */
@Composable
fun colorTapa(): Color = if (esTemaOscuro()) NocheSuperficie else AzulMarino

/**
 * Mientras la pantalla esté visible, pone blancos los íconos de la barra de estado
 * (para que se lean sobre la tapa azul). Al salir, los deja como estaban.
 */
@Composable
fun IconosBarraEstadoClaros() {
    val view = LocalView.current
    val temaOscuro = esTemaOscuro()
    if (view.isInEditMode) return
    DisposableEffect(temaOscuro) {
        val window = (view.context as Activity).window
        val controlador = WindowCompat.getInsetsController(window, view)
        controlador.isAppearanceLightStatusBars = false
        onDispose { controlador.isAppearanceLightStatusBars = !temaOscuro }
    }
}

/**
 * Plantilla de las pantallas de Login y Registro:
 * arriba una "tapa de libro" azul marino con el logo dorado y abajo una hoja con el formulario.
 */
@Composable
fun PlantillaAutenticacion(
    titulo: String,
    subtitulo: String,
    contenido: @Composable () -> Unit
) {
    IconosBarraEstadoClaros()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorTapa())
            .imePadding()
    ) {
        // ----- Tapa con la marca -----
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 36.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LogoLex(tamano = 76)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "LexLector",
                fontFamily = FuenteTitulos,
                style = MaterialTheme.typography.headlineMedium,
                color = PapelCrema
            )
            Spacer(modifier = Modifier.height(10.dp))
            FiletDorado()
        }

        // ----- Hoja con el formulario -----
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState()) // si el teclado tapa, la hoja se desplaza
                .padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))
            contenido()
        }
    }
}

/** Logo de LexLector (libro con balanza dorada) recortado con esquinas suaves. */
@Composable
fun LogoLex(tamano: Int) {
    Image(
        painter = painterResource(id = R.drawable.lexlector),
        contentDescription = "Logo de LexLector",
        modifier = Modifier
            .size(tamano.dp)
            .clip(RoundedCornerShape((tamano / 4).dp))
    )
}

/** Línea dorada con un rombo al centro: imita el filete dorado grabado en los lomos de libros. */
@Composable
fun FiletDorado(color: Color = DoradoBrillante) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.width(36.dp).height(1.dp).background(color))
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Box(modifier = Modifier.width(36.dp).height(1.dp).background(color))
    }
}

/** Campo de texto con ícono, esquinas redondeadas y botón de "ver contraseña". */
@Composable
fun CampoLex(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    icono: ImageVector,
    esClave: Boolean = false,
    tipoTeclado: KeyboardType = KeyboardType.Text
) {
    var verClave by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        singleLine = true,
        leadingIcon = { Icon(icono, contentDescription = null) },
        trailingIcon = if (esClave) {
            {
                IconButton(onClick = { verClave = !verClave }) {
                    Icon(
                        imageVector = if (verClave) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (verClave) "Ocultar contraseña" else "Mostrar contraseña"
                    )
                }
            }
        } else null,
        visualTransformation = if (esClave && !verClave) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (esClave) KeyboardType.Password else tipoTeclado),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            focusedLeadingIconColor = MaterialTheme.colorScheme.secondary,
            unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            cursorColor = MaterialTheme.colorScheme.primary
        )
    )
}

/** Botón principal grande y fácil de tocar. */
@Composable
fun BotonLex(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colorFondo: Color = MaterialTheme.colorScheme.primary,
    colorTexto: Color = MaterialTheme.colorScheme.onPrimary
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = colorFondo, contentColor = colorTexto)
    ) {
        Text(text = texto, style = MaterialTheme.typography.labelLarge)
    }
}

/** Aviso de error con ícono, en vez de un simple texto rojo. */
@Composable
fun MensajeErrorLex(texto: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.10f))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = texto,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Start
        )
    }
}
