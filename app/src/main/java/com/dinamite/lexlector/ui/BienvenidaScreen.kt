package com.dinamite.lexlector.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import com.dinamite.lexlector.ui.components.BotonLex
import com.dinamite.lexlector.ui.components.FiletDorado
import com.dinamite.lexlector.ui.components.IconosBarraEstadoClaros
import com.dinamite.lexlector.ui.components.LogoLex
import com.dinamite.lexlector.ui.components.colorTapa
import com.dinamite.lexlector.ui.theme.AzulMarino
import com.dinamite.lexlector.ui.theme.DoradoBrillante
import com.dinamite.lexlector.ui.theme.FuenteTitulos
import com.dinamite.lexlector.ui.theme.PapelCrema

@Composable
fun BienvenidaScreen(
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    IconosBarraEstadoClaros()

    // Única animación de entrada: el logo y el título aparecen suavemente al abrir la app
    val aparicion = remember { Animatable(0f) }
    LaunchedEffect(Unit) { aparicion.animateTo(1f, tween(durationMillis = 900)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorTapa())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .alpha(aparicion.value)
                .graphicsLayer { translationY = (1f - aparicion.value) * 40f }
        ) {
            LogoLex(tamano = 112)

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "LexLector",
                fontFamily = FuenteTitulos,
                style = MaterialTheme.typography.displaySmall,
                color = PapelCrema
            )

            Spacer(modifier = Modifier.height(14.dp))
            FiletDorado()
            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Lee las leyes de Chile, toma apuntes\ny estudia desde tu celular.",
                style = MaterialTheme.typography.bodyLarge,
                color = PapelCrema.copy(alpha = 0.78f),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Botón dorado: la acción principal
            BotonLex(
                texto = "Iniciar sesión",
                onClick = onLoginClick,
                colorFondo = DoradoBrillante,
                colorTexto = AzulMarino
            )

            // Botón con borde: acción secundaria
            OutlinedButton(
                onClick = onRegisterClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, PapelCrema.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PapelCrema)
            ) {
                Text("Crear cuenta", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
