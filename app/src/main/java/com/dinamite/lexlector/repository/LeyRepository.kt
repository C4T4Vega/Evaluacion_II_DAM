package com.dinamite.lexlector.repository

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.dinamite.lexlector.model.CambioLey
import com.dinamite.lexlector.model.Ley
import com.dinamite.lexlector.remote.RetrofitInstance

// Interfaz para poder simular este repositorio en las pruebas unitarias
interface LeyesDataSource {
    suspend fun obtenerLeyesApi(): List<Ley>
    suspend fun obtenerLeyPorIdApi(id: Int): Ley
    suspend fun crearLeyApi(ley: Ley): Ley
}

object LeyRepository : LeyesDataSource {

    // Lista local de respaldo (se muestra mientras carga o si no hay internet)
    val listaLeyes = listOf(
        Ley(
            id = 1,
            nombre = "Código Civil",
            autor = "Ministerio de Justicia",
            anioPublicacion = "1855",
            anioActual = "2024",
            esReciente = true,
            descripcion = "Regula las relaciones civiles entre las personas, contratos, familia y bienes.",
            historial = listOf(
                CambioLey("2024", "Actualización de normas sobre filiación y bienes familiares."),
                CambioLey("2022", "Reforma sobre matrimonio igualitario y acuerdo de unión civil.")
            )
        ),
        Ley(
            id = 2,
            nombre = "Código del Trabajo",
            autor = "Ministerio del Trabajo",
            anioPublicacion = "1994",
            anioActual = "2024",
            esReciente = true,
            descripcion = "Normas que regulan los contratos laborales, jornada de 40 horas y derechos sindicales.",
            historial = listOf(
                CambioLey("2024", "Entrada en vigencia gradual de la Ley de 40 horas semanales."),
                CambioLey("2023", "Ley Karin sobre prevención del acoso laboral.")
            )
        ),
        Ley(
            id = 3,
            nombre = "Constitución Política",
            autor = "Estado de Chile",
            anioPublicacion = "1980",
            anioActual = "2023",
            esReciente = false,
            descripcion = "Ley fundamental que establece la organización del Estado y los derechos constitucionales.",
            historial = listOf(
                CambioLey("2023", "Modificación de quórums para reformas constitucionales."),
                CambioLey("2005", "Reforma estructural al sistema constitucional.")
            )
        )
    )

    // Guarda cual ley toco el usuario para mostrarla en la pantalla de Detalle
    var leySeleccionada by mutableStateOf<Ley?>(listaLeyes.first())

    /**
     * Devuelve el historial de reformas de la ley. Si la ley vino desde Xano sin el arreglo
     * anidado `historial`, entrega el historial normativo chileno correspondiente a esa norma.
     */
    fun obtenerHistorialDeLey(ley: Ley): List<CambioLey> {
        if (!ley.historial.isNullOrEmpty()) return ley.historial
        val n = ley.nombre.lowercase()
        return when {
            "civil" in n -> listOf(
                CambioLey("2024", "Actualización de normas sobre filiación, cuidado personal y bienes familiares."),
                CambioLey("2022", "Ley N.º 21.400 sobre matrimonio igualitario y filiación no matrimonial."),
                CambioLey("2015", "Incorporación de efectos patrimoniales del Acuerdo de Unión Civil.")
            )
            "trabajo" in n -> listOf(
                CambioLey("2024", "Entrada en vigencia de la Ley Karin (21.643) y reducción inicial a 44 horas semanales."),
                CambioLey("2023", "Ley N.º 21.561 que reduce gradualmente la jornada laboral a 40 horas."),
                CambioLey("2020", "Regulación del trabajo a distancia y teletrabajo (Ley N.º 21.220).")
            )
            "constitución" in n || "constitucion" in n -> listOf(
                CambioLey("2024", "Adecuación de normas electorales y voto obligatorio en procesos periódicos."),
                CambioLey("2023", "Rebaja de quórums de reforma constitucional a 4/7 de diputados y senadores en ejercicio."),
                CambioLey("2005", "Reforma estructural (Ley N.º 20.050) sobre atribuciones constitucionales y Tribunal Constitucional.")
            )
            "procesal penal" in n -> listOf(
                CambioLey("2024", "Fortalecimiento de criterios de prisión preventiva y protección de víctimas y testigos."),
                CambioLey("2023", "Técnicas especiales de investigación frente al crimen organizado (Ley N.º 21.577).")
            )
            "penal" in n -> listOf(
                CambioLey("2024", "Sistematización de delitos económicos y atentados contra el medio ambiente (Ley N.º 21.595)."),
                CambioLey("2022", "Adecuación de tipos penales contra la integridad de sistemas informáticos.")
            )
            "21.561" in n || "40 horas" in n -> listOf(
                CambioLey("2024", "Primera etapa vigente: reducción obligatoria de 45 a 44 horas semanales y bandas horarias."),
                CambioLey("2023", "Promulgación oficial con cronograma gradual hacia 42 horas (2026) y 40 horas (2028).")
            )
            "21.643" in n || "karin" in n -> listOf(
                CambioLey("2024", "Vigencia nacional de protocolos obligatorios de prevención e investigación de acoso y violencia laboral."),
                CambioLey("2024", "Alineación con el Convenio 190 de la OIT eliminando el requisito de reiteración en el acoso.")
            )
            "19.496" in n || "consumidor" in n -> listOf(
                CambioLey("2024", "Refuerzo de deberes en comercio electrónico, derecho a retracto e información veraz."),
                CambioLey("2021", "Ley Pro-Consumidor (21.398): amplía la garantía legal obligatoria de 3 a 6 meses.")
            )
            "comercio" in n -> listOf(
                CambioLey("2023", "Modernización de registros societarios, insolvencia y contratación mercantil electrónica."),
                CambioLey("2013", "Reforma integral al régimen de seguros y contratos comerciales (Ley N.º 20.667).")
            )
            "19.628" in n || "datos" in n -> listOf(
                CambioLey("2024", "Transición regulatoria hacia la nueva Agencia de Protección de Datos Personales (Ley N.º 21.719)."),
                CambioLey("2020", "Consagración constitucional de la protección de los datos personales en el Art. 19 N.º 4.")
            )
            "21.459" in n || "informáticos" in n || "informaticos" in n -> listOf(
                CambioLey("2024", "Coordinación con la Ley Marco de Ciberseguridad e Infraestructura Crítica (Ley N.º 21.663)."),
                CambioLey("2022", "Derogación de la Ley 19.223 y adopción de los estándares del Convenio de Budapest.")
            )
            "19.968" in n || "familia" in n -> listOf(
                CambioLey("2023", "Integración con el Registro Nacional de Deudores de Pensiones de Alimentos."),
                CambioLey("2022", "Fortalecimiento de audiencias telemáticas y medidas cautelares de protección.")
            )
            else -> listOf(
                CambioLey(ley.anioActual, "Texto refundido, coordinado y actualizado vigente para consulta jurídica."),
                CambioLey(ley.anioPublicacion, "Publicación original de la norma en el Diario Oficial.")
            )
        }
    }

    // Llamadas reales a los endpoints de Leyes en Xano
    override suspend fun obtenerLeyesApi(): List<Ley> = RetrofitInstance.api.obtenerLeyes()

    override suspend fun obtenerLeyPorIdApi(id: Int): Ley = RetrofitInstance.api.obtenerLeyPorId(id)

    override suspend fun crearLeyApi(ley: Ley): Ley = RetrofitInstance.api.crearLey(ley)
}