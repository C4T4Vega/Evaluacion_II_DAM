package com.dinamite.lexlector.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dinamite.lexlector.model.Ley
import com.dinamite.lexlector.ui.theme.DoradoBrillante
import com.dinamite.lexlector.ui.theme.FuenteTitulos

private const val MAX_CARACTERES_TITULO = 34 //Limita el texto que se ve en pantalla
private const val MAX_CARACTERES_AUTOR = 24

// Colores de "encuadernación" como en una biblioteca jurídica real.
// Cada ley toma uno según su id, así el catálogo se ve como un estante de libros.
private val coloresTapa = listOf(
    Color(0xFF1B2A4A), // azul marino
    Color(0xFF6B2737), // burdeo
    Color(0xFF24493D), // verde inglés
    Color(0xFF4A3426), // café cuero
    Color(0xFF2F3E5C)  // azul pizarra
)

fun colorTapaLey(ley: Ley): Color = coloresTapa[Math.floorMod(ley.id, coloresTapa.size)]

/** Toma las iniciales o número de la norma: "Código Civil" -> "CC", "Código Procesal Penal" -> "CPP", "Ley N.º 21.561" -> "21.561". */
fun inicialesLey(nombre: String): String {
    val n = nombre.trim()
    if (n.lowercase().startsWith("constitución") || n.lowercase().startsWith("constitucion")) {
        return "CPR"
    }
    if (n.lowercase() == "código de comercio" || n.lowercase() == "codigo de comercio") {
        return "CCo"
    }
    val ignorar = setOf("de", "del", "la", "las", "el", "los", "y", "en", "para", "sobre", "n°", "nº", "n.º", "·")
    val palabras = n.split(" ", "-").filter { it.isNotBlank() && it.lowercase() !in ignorar }
    val numero = palabras.firstOrNull { p -> p.any { it.isDigit() } }
    return if (numero != null && palabras.firstOrNull()?.lowercase()?.startsWith("ley") == true) {
        numero.filter { it.isDigit() || it == '.' }.take(6)
    } else {
        val maxLetras = if (palabras.firstOrNull()?.lowercase()?.startsWith("código") == true) 3 else 2
        palabras.take(maxLetras).joinToString("") { it.first().uppercase() }.ifBlank { "L" }
    }
}

/**
 * Portada dibujada con código (sin imagen): tapa de color, lomo oscuro, filetes dorados
 * y las iniciales de la ley en dorado con letra con serifa.
 */
@Composable
fun PortadaLey(ley: Ley, modifier: Modifier = Modifier) {
    val tapa = colorTapaLey(ley)
    BoxWithConstraints(
        modifier = modifier
            .background(
                Brush.linearGradient(listOf(tapa, tapa.copy(alpha = 0.88f).compositeOver(Color.Black)))
            )
    ) {
        val ancho = maxWidth
        val tamanoIniciales = (ancho.value * 0.30f).coerceIn(14f, 40f)

        // Lomo del libro
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(ancho * 0.08f)
                .background(Color.Black.copy(alpha = 0.22f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = ancho * 0.14f, end = ancho * 0.08f, top = ancho * 0.12f, bottom = ancho * 0.12f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(DoradoBrillante.copy(alpha = 0.8f)))
            Text(
                text = inicialesLey(ley.nombre),
                fontFamily = FuenteTitulos,
                fontWeight = FontWeight.Bold,
                fontSize = tamanoIniciales.sp,
                color = DoradoBrillante,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false
            )
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(DoradoBrillante.copy(alpha = 0.8f)))
        }
    }
}

private fun Color.compositeOver(fondo: Color): Color {
    val a = alpha
    return Color(
        red = red * a + fondo.red * (1 - a),
        green = green * a + fondo.green * (1 - a),
        blue = blue * a + fondo.blue * (1 - a),
        alpha = 1f
    )
}

@Composable
fun TarjetaLibro(
    ley: Ley,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compacta: Boolean = false
) {
    Column(
        modifier = modifier.clickable { onClick() }
    ) {
        // Portada del documento
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(if (compacta) 0.72f else 0.75f), //Mantiene proporcion entre ancho y alto
            shape = RoundedCornerShape(topStart = 3.dp, bottomStart = 3.dp, topEnd = 10.dp, bottomEnd = 10.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)//Añade sombra
        ) {
            PortadaLey(ley = ley, modifier = Modifier.fillMaxSize())
        }

        Spacer(modifier = Modifier.height(if (compacta) 6.dp else 8.dp))

        // Titulo con cantidad máxima de letras y siempre dos líneas para que todas las tarjetas midan igual.
        Text(
            text = limitarTexto(ley.nombre, MAX_CARACTERES_TITULO),
            fontSize = if (compacta) 10.sp else 13.sp,
            lineHeight = if (compacta) 12.sp else 16.sp,
            fontWeight = FontWeight.SemiBold,
            minLines = 2,//Asegura que el documento tenga dos lineas de texto
            maxLines = 2,
            overflow = TextOverflow.Ellipsis, //Corta el texto y añade "..."
            color = MaterialTheme.colorScheme.onBackground
        )

        // Autor en una sola línea para mantener prolija la grilla.
        Text(
            text = limitarTexto(ley.autor, MAX_CARACTERES_AUTOR),
            fontSize = if (compacta) 9.sp else 11.sp,
            minLines = 1,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun limitarTexto(texto: String, maximo: Int): String {
    return if (texto.length <= maximo) texto else texto.take(maximo).trimEnd() + "…"
}
//Funcion que evalua si un texto supera el limite de caracteres para cortarlos
