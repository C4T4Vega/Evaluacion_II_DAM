package com.dinamite.lexlector.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import com.dinamite.lexlector.ui.components.esTemaOscuro
import com.dinamite.lexlector.ui.theme.FuenteTitulos
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import com.dinamite.lexlector.R
import com.dinamite.lexlector.viewmodel.LeyViewModel

private data class ArticuloLectura(
    val numero: String,
    val titulo: String,
    val contenido: String
)

//Devuelve artículos jurídicos según la ley seleccionada
private fun obtenerArticulos(nombreLey: String): List<ArticuloLectura> {
    val n = nombreLey.lowercase()
    return when {
        "civil" in n -> listOf(
            ArticuloLectura(
                "1",
                "Definición de la ley",
                "La ley es una declaración de la voluntad soberana que, manifestada en la forma prescrita por la Constitución, manda, prohíbe o permite."
            ),
            ArticuloLectura(
                "2",
                "Valor de la costumbre",
                "La costumbre no constituye derecho sino en los casos en que la ley se remite a ella."
            ),
            ArticuloLectura(
                "1437",
                "Fuentes de las obligaciones",
                "Las obligaciones nacen, ya del concurso real de las voluntades de dos o más personas, como en los contratos o convenciones; ya de un hecho voluntario de la persona que se obliga."
            )
        )
        "trabajo" in n -> listOf(
            ArticuloLectura(
                "1",
                "Ámbito de aplicación",
                "Las relaciones laborales entre los empleadores y los trabajadores se regularán por este Código y por sus leyes complementarias."
            ),
            ArticuloLectura(
                "7",
                "Contrato individual de trabajo",
                "Contrato individual de trabajo es una convención por la cual el empleador y el trabajador se obligan recíprocamente, éste a prestar servicios personales bajo dependencia y subordinación del primero, y aquél a pagar por estos servicios una remuneración determinada."
            ),
            ArticuloLectura(
                "22",
                "Duración de la jornada ordinaria",
                "La duración de la jornada ordinaria de trabajo no excederá de cuarenta horas semanales, conforme a la implementación gradual establecida en la Ley N.º 21.561."
            )
        )
        "constitución" in n || "constitucion" in n -> listOf(
            ArticuloLectura(
                "1",
                "Bases de la institucionalidad",
                "Las personas nacen libres e iguales en dignidad y derechos. La familia es el núcleo fundamental de la sociedad y el Estado está al servicio de la persona humana."
            ),
            ArticuloLectura(
                "5",
                "Soberanía y derechos esenciales",
                "La soberanía reside esencialmente en la Nación. El ejercicio de la soberanía reconoce como limitación el respeto a los derechos esenciales que emanan de la naturaleza humana."
            ),
            ArticuloLectura(
                "19",
                "Garantías constitucionales",
                "La Constitución asegura a todas las personas el derecho a la vida, la igualdad ante la ley, la igual protección en el ejercicio de sus derechos y la libertad de conciencia."
            )
        )
        "21.561" in n || "40 horas" in n -> listOf(
            ArticuloLectura(
                "1",
                "Reducción gradual de jornada",
                "Establécese la reducción progresiva de la jornada ordinaria de trabajo desde 45 horas semanales a 44 horas en el primer año, 42 horas al tercer año y 40 horas al quinto año de vigencia."
            ),
            ArticuloLectura(
                "22 bis",
                "Promedio semanal en ciclos",
                "Se podrá acordar que la jornada ordinaria de cuarenta horas se cumpla en un promedio de hasta cuatro semanas, con un tope máximo de cuarenta y cinco horas en una semana."
            ),
            ArticuloLectura(
                "27",
                "Bandas horarias para cuidadores",
                "Las madres y padres trabajadores de niños y niñas de hasta doce años tendrán derecho a una banda de dos horas en total para anticipar o retrasar el inicio de sus labores."
            )
        )
        "21.643" in n || "karin" in n -> listOf(
            ArticuloLectura(
                "2",
                "Relaciones laborales libres de violencia",
                "Las relaciones laborales deberán siempre fundarse en un trato libre de violencia, compatible con la dignidad de la persona y con perspectiva de género."
            ),
            ArticuloLectura(
                "211-A",
                "Acoso laboral sin exigencia de reiteración",
                "Constituye acoso laboral toda conducta que constituya agresión u hostigamiento ejercida por el empleador o por uno o más trabajadores, ya sea que se manifieste una sola vez o de manera reiterada."
            ),
            ArticuloLectura(
                "211-B bis",
                "Protocolo obligatorio de prevención",
                "Las empresas deberán elaborar y poner a disposición de los trabajadores un protocolo de prevención respecto del acoso sexual, laboral y la violencia en el trabajo."
            )
        )
        "19.496" in n || "consumidor" in n -> listOf(
            ArticuloLectura(
                "3",
                "Derechos y deberes del consumidor",
                "Son derechos básicos del consumidor la libre elección del bien o servicio, el acceso a una información veraz y oportuna sobre los bienes ofrecidos, su precio y condiciones de contratación."
            ),
            ArticuloLectura(
                "3 bis",
                "Derecho a retracto electrónico",
                "El consumidor podrá poner término unilateralmente al contrato en el plazo de diez días contados desde la recepción del producto en compras celebradas por medios electrónicos."
            ),
            ArticuloLectura(
                "20",
                "Garantía legal de seis meses",
                "Cuando el producto no sea apto para el uso normal a que está destinado, el consumidor podrá optar durante los seis meses siguientes entre la reparación gratuita, su reposición o la devolución de la cantidad pagada."
            )
        )
        "procesal penal" in n -> listOf(
            ArticuloLectura(
                "1",
                "Juicio previo y única persecución",
                "Ninguna persona podrá ser condenada o penada, ni sometida a una de las medidas de seguridad establecidas en este Código, sino en virtud de una sentencia fundada, dictada por un tribunal imparcial."
            ),
            ArticuloLectura(
                "4",
                "Presunción de inocencia",
                "Ninguna persona será considerada culpable ni tratada como tal en tanto no fuere condenada por una sentencia firme."
            ),
            ArticuloLectura(
                "83",
                "Actuaciones autónomas de la policía",
                "Corresponderá a los funcionarios policiales prestar auxilio a la víctima, practicar la detención en los casos de flagrancia y resguardar el sitio del suceso."
            )
        )
        "penal" in n -> listOf(
            ArticuloLectura(
                "1",
                "Concepto legal de delito",
                "Es delito toda acción u omisión voluntaria penada por la ley. Las acciones u omisiones penadas por la ley se reputan siempre voluntarias, a no ser que conste lo contrario."
            ),
            ArticuloLectura(
                "10",
                "Eximentes de responsabilidad penal",
                "Están exentos de responsabilidad criminal quien obra en defensa de su persona o derechos, siempre que concurran agresión ilegítima, necesidad racional del medio empleado y falta de provocación suficiente."
            ),
            ArticuloLectura(
                "11",
                "Circunstancias atenuantes",
                "Son circunstancias atenuantes la irreprochable conducta anterior, procurar con celo reparar el mal causado o colaborar sustancialmente al esclarecimiento de los hechos."
            )
        )
        "19.628" in n || "datos" in n -> listOf(
            ArticuloLectura(
                "4",
                "Consentimiento en datos personales",
                "El tratamiento de los datos personales sólo puede efectuarse cuando esta ley u otras disposiciones legales lo autoricen o el titular consienta expresamente en ello."
            ),
            ArticuloLectura(
                "12",
                "Derechos de acceso, modificación y bloqueo",
                "Toda persona tiene derecho a exigir a quien sea responsable de un banco de datos que se dedique en forma pública o privada al tratamiento de datos personales, información sobre los datos relativos a su persona."
            ),
            ArticuloLectura(
                "16",
                "Procedimiento de habeas data",
                "Si el responsable del registro o banco de datos no se pronuncia sobre la solicitud del requirente dentro de dos días hábiles, el titular podrá recurrir ante el juez civil competente."
            )
        )
        else -> listOf(
            ArticuloLectura(
                "1",
                "Objeto y alcance de la norma",
                "La presente normativa establece las disposiciones generales, derechos y deberes aplicables dentro de su ámbito de regulación vigente."
            ),
            ArticuloLectura(
                "2",
                "Principios generales",
                "Las autoridades y particulares deberán interpretar y aplicar estas disposiciones conforme al principio de legalidad, transparencia y buena fe."
            ),
            ArticuloLectura(
                "3",
                "Vigencia y cumplimiento",
                "El seguimiento de modificaciones históricas permite verificar la versión vigente de cada artículo antes de su estudio o aplicación."
            )
        )
    }
}

@Composable
fun LectorScreen(
    viewModel: LeyViewModel,
    onVolver: () -> Unit
) {
    // Reutilizamos la ley elegida en el catálogo/detalle; no creamos otra selección independiente.
    val nombreLey = viewModel.leySeleccionada?.nombre ?: "Código Civil"

    // El índice representa la página actual. Se reinicia si cambia la ley seleccionada.
    var indiceArticulo by remember(nombreLey) { mutableIntStateOf(0) }
    val articulos = remember(nombreLey) { obtenerArticulos(nombreLey) }
    val articulo = articulos[indiceArticulo]
    val progreso = (indiceArticulo + 1).toFloat() / articulos.size.toFloat()

    //Ajustes de lectura
    var mostrarAjustes by remember { mutableStateOf(false) } //verifica si ajustes esta abierto

    val tamanoTexto = if (viewModel.letraGrande) 22.sp else 16.sp//tamaño de la letra
    val interlineado = if (viewModel.letraGrande) 34.sp else 26.sp //interlineado

    val oscuridadSistema = esTemaOscuro()
    val colorFondoExterior = if (viewModel.fondoSepia) Color(0xFFEBDDC0) else MaterialTheme.colorScheme.background
    val colorFondoTarjeta = if (viewModel.fondoSepia) Color(0xFFF4ECD8) else MaterialTheme.colorScheme.surface
    val colorTexto = if (viewModel.fondoSepia) Color(0xFF3E2F23) else MaterialTheme.colorScheme.onSurface
    val colorBordeTarjeta = if (viewModel.fondoSepia) Color(0xFFD6C3A0) else MaterialTheme.colorScheme.outlineVariant
    val colorTextoSecundario = if (viewModel.fondoSepia) Color(0xFF6B5340) else MaterialTheme.colorScheme.onSurfaceVariant

    //Ajusta el brillo
    val activity = LocalContext.current.buscarActivity()
    DisposableEffect(viewModel.brillo) {
        val ventana = activity?.window
        if (ventana != null && viewModel.brillo >= 0f){
            val params = ventana.attributes
            params.screenBrightness = viewModel.brillo
            ventana.attributes = params
        }
        onDispose {
            val v = activity?.window
            if(v != null) {
                val params = v.attributes
                params.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                v.attributes = params
            }
        }
    }


    Surface(modifier = Modifier.fillMaxSize(), color = colorFondoExterior) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Encabezado con botón de regreso y nombre del documento que estamos leyendo.
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver al detalle", tint = MaterialTheme.colorScheme.primary)
                }
                Icon(Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.padding(start = 10.dp).weight(1f)) {
                    Text(
                        "Lector de leyes",
                        fontFamily = FuenteTitulos,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colorTexto
                    )
                    Text(nombreLey, style = MaterialTheme.typography.bodyMedium, color = colorTextoSecundario)
                }
                // Engranaje: abre la ventana de ajustes de lectura
                IconButton(onClick = { mostrarAjustes = true }) {
                    Icon(Icons.Default.Settings, contentDescription = "Ajustes de lectura", tint = MaterialTheme.colorScheme.primary)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Indicador numerico y barra de progreso para ubicar al usuario dentro del documento.
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Artículo ${indiceArticulo + 1} de ${articulos.size}", fontWeight = FontWeight.SemiBold, color = colorTexto)
                Text("${((indiceArticulo + 1) * 100) / articulos.size}%", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progreso },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Cada pagina contiene un articulo. Si el texto es largo, solo esta tarjeta se desplaza.
            Card(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colorFondoTarjeta),
                border = BorderStroke(1.dp, colorBordeTarjeta),
                elevation = CardDefaults.cardElevation(defaultElevation = if (oscuridadSistema && !viewModel.fondoSepia) 0.dp else 2.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp)
                ) {
                    Text("ARTÍCULO ${articulo.numero}", color = MaterialTheme.colorScheme.secondary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        articulo.titulo,
                        fontFamily = FuenteTitulos,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorTexto
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    // Aqui se aplican el tamaño y color elegidos en los ajustes
                    Text(articulo.contenido, fontSize = tamanoTexto, lineHeight = interlineado, color = colorTexto)
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        "Fuente pública con fines académicos · MVP LexLector (Código CH).",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorTextoSecundario
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Anterior queda desactivado al principio y Siguiente al llegar al ultimo articulo.
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { if (indiceArticulo > 0) indiceArticulo-- },
                    enabled = indiceArticulo > 0,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    Text(" Anterior")
                }
                Button(
                    onClick = { if (indiceArticulo < articulos.lastIndex) indiceArticulo++ },
                    enabled = indiceArticulo < articulos.lastIndex,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Siguiente ")
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        }
    }

    //Ajustes para lectura
    if (mostrarAjustes) {
        AlertDialog(
            onDismissRequest = { mostrarAjustes = false },
            title = { Text("Ajustes de lectura", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    //Tamaño de letra: dos opciones
                    Text("Tamaño de letra", fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OpcionAjuste("Normal", !viewModel.letraGrande, Modifier.weight(1f)) { viewModel.letraGrande = false }
                        OpcionAjuste("Grande", viewModel.letraGrande, Modifier.weight(1f)) { viewModel.letraGrande = true }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    //Color de fondo: dos opciones
                    Text("Color", fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OpcionAjuste("Claro", !viewModel.fondoSepia, Modifier.weight(1f)) { viewModel.fondoSepia = false }
                        OpcionAjuste("Sepia", viewModel.fondoSepia, Modifier.weight(1f)) { viewModel.fondoSepia = true }
                    }


                    Spacer(modifier = Modifier.height(16.dp))

                    //Brillo: un slider para subir y bajar (mínimo 10% para no dejar la pantalla negra).
                    // Si aún no se ha tocado (-1f) el slider arranca en la mitad.
                    Text("Brillo", fontWeight = FontWeight.SemiBold)
                    Slider(
                        value = if (viewModel.brillo < 0f) 0.5f else viewModel.brillo,
                        onValueChange = { viewModel.brillo = it },
                        valueRange = 0.1f..1f
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarAjustes = false }) { Text("Listo") }
            }
        )
    }

}

//Botón de opción: relleno azul si está elegido, con borde si no. Se usa para tamaño y color.
@Composable
private fun OpcionAjuste(texto: String, seleccionado: Boolean, modifier: Modifier, onClick: () -> Unit) {
    if (seleccionado) {
        Button(
            onClick = onClick,
            modifier = modifier,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) { Text(texto) }
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier) { Text(texto) }
    }
}

//Un Context de Compose puede venir "envuelto"; vamos desenvolviéndolo hasta encontrar la Activity.
private fun Context.buscarActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

