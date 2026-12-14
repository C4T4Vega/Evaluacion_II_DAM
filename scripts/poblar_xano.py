#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Script poblador de datos para LexLector en Xano (API REST).
Llena las tablas `leyes`, `usuarios` (cuentas sintéticas de demo) y `apuntes`
con legislación chilena vigente y mapas conceptuales completos.

Es idempotente: se puede ejecutar varias veces sin duplicar registros,
y repara registros vacíos de prueba si existen.

Uso:
    python poblar_xano.py
"""

import json
import time
import urllib.error
import urllib.request

BASE_URL = "https://x8ki-letl-twmt.n7.xano.io/api:C8WEkoLD/"

LEYES_CHILE = [
    {
        "nombre": "Código Civil",
        "autor": "Ministerio de Justicia",
        "anioPublicacion": "1855",
        "anioActual": "2024",
        "esReciente": True,
        "descripcion": "Cuerpo legal fundamental que regula el estado civil de las personas, los bienes, las obligaciones, los contratos y la sucesión por causa de muerte en Chile.",
    },
    {
        "nombre": "Código del Trabajo",
        "autor": "Ministerio del Trabajo",
        "anioPublicacion": "1994",
        "anioActual": "2024",
        "esReciente": True,
        "descripcion": "Regula las relaciones laborales entre empleadores y trabajadores, contratos, remuneraciones, reducción gradual a 40 horas, prevención del acoso y derechos sindicales.",
    },
    {
        "nombre": "Constitución Política de la República",
        "autor": "Estado de Chile",
        "anioPublicacion": "1980",
        "anioActual": "2024",
        "esReciente": True,
        "descripcion": "Norma fundamental que establece las bases de la institucionalidad, los derechos y deberes constitucionales, la nacionalidad y la organización de los poderes del Estado.",
    },
    {
        "nombre": "Código Penal",
        "autor": "Ministerio de Justicia",
        "anioPublicacion": "1874",
        "anioActual": "2024",
        "esReciente": True,
        "descripcion": "Tipifica los delitos y cuasidelitos, las circunstancias modificatorias de responsabilidad penal y las penas aplicables en el ordenamiento jurídico chileno.",
    },
    {
        "nombre": "Ley N.º 21.561 · Jornada de 40 Horas",
        "autor": "Ministerio del Trabajo",
        "anioPublicacion": "2023",
        "anioActual": "2024",
        "esReciente": True,
        "descripcion": "Modifica el Código del Trabajo para reducir gradualmente la jornada ordinaria laboral a 40 horas semanales, incorporando bandas horarias y compensación de horas.",
    },
    {
        "nombre": "Ley N.º 21.643 · Ley Karin",
        "autor": "Ministerio del Trabajo",
        "anioPublicacion": "2024",
        "anioActual": "2024",
        "esReciente": True,
        "descripcion": "Establece protocolos obligatorios de prevención, investigación y sanción del acoso laboral, acoso sexual y violencia en el trabajo bajo enfoque preventivo.",
    },
    {
        "nombre": "Ley N.º 19.496 · Derechos del Consumidor",
        "autor": "Ministerio de Economía",
        "anioPublicacion": "1997",
        "anioActual": "2024",
        "esReciente": True,
        "descripcion": "Normas sobre protección de los derechos de los consumidores, garantía legal, comercio electrónico, retracto, cláusulas abusivas y facultades del SERNAC.",
    },
    {
        "nombre": "Código Procesal Penal",
        "autor": "Ministerio de Justicia",
        "anioPublicacion": "2000",
        "anioActual": "2024",
        "esReciente": False,
        "descripcion": "Regula el procedimiento penal acusatorio oral y público, las garantías del imputado y la víctima, la investigación del Ministerio Público y los recursos procesales.",
    },
    {
        "nombre": "Código de Comercio",
        "autor": "Ministerio de Economía",
        "anioPublicacion": "1865",
        "anioActual": "2023",
        "esReciente": False,
        "descripcion": "Rige las obligaciones de los comerciantes en sus operaciones mercantiles, actos de comercio, sociedades comerciales, transporte, seguros y títulos de crédito.",
    },
    {
        "nombre": "Ley N.º 19.628 · Protección de Datos",
        "autor": "Ministerio Secretaría General",
        "anioPublicacion": "1999",
        "anioActual": "2024",
        "esReciente": False,
        "descripcion": "Regula el tratamiento de datos de carácter personal en registros o bancos de datos públicos y privados, derechos ARCO y deberes de confidencialidad.",
    },
    {
        "nombre": "Ley N.º 21.459 · Delitos Informáticos",
        "autor": "Ministerio del Interior",
        "anioPublicacion": "2022",
        "anioActual": "2024",
        "esReciente": False,
        "descripcion": "Actualiza la legislación chilena al Convenio de Budapest, sancionando el acceso ilícito, interceptación indebida, ataque a la integridad de datos y fraude informático.",
    },
    {
        "nombre": "Ley N.º 19.968 · Tribunales de Familia",
        "autor": "Ministerio de Justicia",
        "anioPublicacion": "2004",
        "anioActual": "2023",
        "esReciente": False,
        "descripcion": "Crea los Juzgados de Familia y regula sus procedimientos orales, mediación familiar previa, cuidado personal, alimentos y medidas de protección.",
    },
]

USUARIOS_DEMO = [
    {
        "nombre": "Vicente",
        "apellido": "Estudiante",
        "correo": "estudiante@lexlector.cl",
        "contrasena": "123456",
        "rol": "Estudiante",
    },
    {
        "nombre": "Camila",
        "apellido": "Abogada",
        "correo": "abogada@lexlector.cl",
        "contrasena": "123456",
        "rol": "Abogado",
    },
]

APUNTES_DEMO = [
    {
        "titulo": "Definición de la Ley (Art. 1)",
        "contenido": "La ley es una declaración de la voluntad soberana que, manifestada en la forma prescrita por la Constitución, manda, prohíbe o permite.",
        "leyNombre": "Código Civil",
        "conceptoPrincipal": "Ley (Art. 1 CC)",
        "subConcepto1": "Manda o Prohíbe",
        "subConcepto2": "Permite",
        "usuarioCorreo": "estudiante@lexlector.cl",
    },
    {
        "titulo": "Fuentes de las Obligaciones (Art. 1437)",
        "contenido": "Las obligaciones nacen del concurso real de voluntades (contratos), cuasicontratos, delitos, cuasidelitos y de la sola disposición de la ley.",
        "leyNombre": "Código Civil",
        "conceptoPrincipal": "Obligaciones",
        "subConcepto1": "Contratos",
        "subConcepto2": "Delitos y Ley",
        "usuarioCorreo": "estudiante@lexlector.cl",
    },
    {
        "titulo": "Reducción Gradual a 40 Horas",
        "contenido": "La jornada ordinaria baja de 45 a 44 horas en 2024, 42 horas en 2026 y 40 horas semanales en 2028, permitiendo distribución en 4x3.",
        "leyNombre": "Código del Trabajo",
        "conceptoPrincipal": "Jornada 40 Horas",
        "subConcepto1": "Gradualidad 2024-2028",
        "subConcepto2": "Esquema 4x3",
        "usuarioCorreo": "estudiante@lexlector.cl",
    },
    {
        "titulo": "Protocolo Preventivo Ley Karin",
        "contenido": "Elimina el requisito de reiteración en el acoso laboral: basta una sola conducta grave y obliga a contar con protocolo de prevención e investigación.",
        "leyNombre": "Ley N.º 21.643 · Ley Karin",
        "conceptoPrincipal": "Ley Karin 21.643",
        "subConcepto1": "Sin reiteración exigida",
        "subConcepto2": "Protocolo obligatorio",
        "usuarioCorreo": "estudiante@lexlector.cl",
    },
    {
        "titulo": "Garantía Legal 6 Meses (6x3)",
        "contenido": "Ante fallas de fábrica en productos nuevos, el consumidor elige libremente durante 6 meses entre reparación gratuita, cambio o devolución del dinero.",
        "leyNombre": "Ley N.º 19.496 · Derechos del Consumidor",
        "conceptoPrincipal": "Garantía Legal 6x3",
        "subConcepto1": "Cambio o Reparación",
        "subConcepto2": "Devolución dinero",
        "usuarioCorreo": "estudiante@lexlector.cl",
    },
    {
        "titulo": "Garantías del Art. 19 CPR",
        "contenido": "El artículo 19 asegura el derecho a la vida, igualdad ante la ley, debido proceso, privacidad y propiedad, tutelados por el Recurso de Protección.",
        "leyNombre": "Constitución Política de la República",
        "conceptoPrincipal": "Derechos Art. 19",
        "subConcepto1": "Igualdad y Debido Proceso",
        "subConcepto2": "Recurso de Protección",
        "usuarioCorreo": "curitolv@gmail.com",
    },
    {
        "titulo": "Contrato Individual (Art. 7 CT)",
        "contenido": "Elementos esenciales del contrato laboral: prestación de servicios personales, remuneración y vínculo de subordinación y dependencia.",
        "leyNombre": "Código del Trabajo",
        "conceptoPrincipal": "Contrato de Trabajo",
        "subConcepto1": "Subordinación",
        "subConcepto2": "Remuneración",
        "usuarioCorreo": "curitolv@gmail.com",
    },
    {
        "titulo": "Derechos ARCO del Titular",
        "contenido": "Toda persona tiene derecho a solicitar acceso, rectificación, cancelación y oposición sobre sus datos personales almacenados en registros.",
        "leyNombre": "Ley N.º 19.628 · Protección de Datos",
        "conceptoPrincipal": "Derechos ARCO",
        "subConcepto1": "Acceso y Rectificación",
        "subConcepto2": "Cancelación y Oposición",
        "usuarioCorreo": "c.vega@lexlector.cl",
    },
]


def peticion_json(metodo: str, ruta: str, cuerpo: dict | None = None):
    url = BASE_URL + ruta.lstrip("/")
    datos = None
    cabeceras = {"Accept": "application/json"}
    if cuerpo is not None:
        datos = json.dumps(cuerpo, ensure_ascii=False).encode("utf-8")
        cabeceras["Content-Type"] = "application/json; charset=utf-8"

    # El plan gratuito de Xano permite 10 peticiones cada 20 segundos:
    # espaciamos las escrituras y reintentamos automáticamente ante HTTP 429.
    if metodo != "GET":
        time.sleep(2.2)

    for intento in range(4):
        req = urllib.request.Request(url, data=datos, headers=cabeceras, method=metodo)
        try:
            with urllib.request.urlopen(req, timeout=15) as resp:
                texto = resp.read().decode("utf-8")
                return json.loads(texto) if texto else None
        except urllib.error.HTTPError as err:
            detalle = err.read().decode("utf-8", errors="replace")
            if err.code == 429 and intento < 3:
                print("    [Rate limit Xano: esperando 21s para continuar...]")
                time.sleep(21)
                continue
            raise RuntimeError(f"HTTP {err.code} en {metodo} {ruta}: {detalle}") from err


def poblar_leyes():
    print("\n[1/3] Sincronizando catálogo de leyes en Xano...")
    existentes = peticion_json("GET", "leyes") or []

    # Si el registro id=1 es el borrador de prueba ("aqui tenemos nueva ley"), lo actualizamos
    for item in existentes:
        if item.get("id") == 1 and (
            item.get("autor", "").strip().lower() == "vicente"
            or "nueva ley" in item.get("descripcion", "").lower()
        ):
            peticion_json("PATCH", "leyes/1", LEYES_CHILE[0])
            print("  ✓ Actualizada ley id=1 -> Código Civil")
            existentes = peticion_json("GET", "leyes") or []
            break

    nombres_actuales = {item.get("nombre", "").strip().lower() for item in existentes}

    creadas = 0
    for ley in LEYES_CHILE:
        clave = ley["nombre"].strip().lower()
        if clave in nombres_actuales:
            print(f"  · Ya existe: {ley['nombre']}")
            continue
        peticion_json("POST", "leyes", ley)
        nombres_actuales.add(clave)
        creadas += 1
        print(f"  + Creada: {ley['nombre']}")

    total = len(peticion_json("GET", "leyes") or [])
    print(f"  => Catálogo en Xano listo: {total} leyes totales ({creadas} nuevas).")


def poblar_usuarios():
    print("\n[2/3] Verificando usuarios sintéticos de demostración...")
    existentes = peticion_json("GET", "usuarios") or []
    correos_actuales = {u.get("correo", "").strip().lower() for u in existentes}

    for usuario in USUARIOS_DEMO:
        correo = usuario["correo"].strip().lower()
        if correo in correos_actuales:
            print(f"  · Ya existe cuenta demo: {usuario['correo']}")
            continue
        peticion_json("POST", "usuarios", usuario)
        print(f"  + Creada cuenta demo: {usuario['correo']} ({usuario['rol']})")


def normalizar_payload_apunte(apunte: dict) -> dict:
    # Incluye ambas variantes (subConcepto y subconcepto) para compatibilidad total Xano + Kotlin
    return {
        **apunte,
        "subconcepto1": apunte["subConcepto1"],
        "subconcepto2": apunte["subConcepto2"],
    }


def poblar_apuntes():
    print("\n[3/3] Sincronizando apuntes con mapas conceptuales en Xano...")
    existentes = peticion_json("GET", "apuntes") or []

    # Si id=1 es el apunte vacío de prueba ("juan"), lo convertimos en el primer apunte real
    for item in existentes:
        if item.get("id") == 1 and (
            item.get("titulo", "").strip().lower() == "juan"
            or not item.get("contenido", "").strip()
        ):
            peticion_json("PATCH", "apuntes/1", normalizar_payload_apunte(APUNTES_DEMO[0]))
            print("  ✓ Actualizado apunte vacío id=1 -> Definición de la Ley (Art. 1)")
            existentes = peticion_json("GET", "apuntes") or []
            break

    claves_actuales = {
        (a.get("titulo", "").strip().lower(), a.get("usuarioCorreo", "").strip().lower())
        for a in existentes
    }

    creados = 0
    for apunte in APUNTES_DEMO:
        clave = (apunte["titulo"].strip().lower(), apunte["usuarioCorreo"].strip().lower())
        if clave in claves_actuales:
            print(f"  · Ya existe apunte: {apunte['titulo']} ({apunte['usuarioCorreo']})")
            continue
        peticion_json("POST", "apuntes", normalizar_payload_apunte(apunte))
        claves_actuales.add(clave)
        creados += 1
        print(f"  + Creado apunte: {apunte['titulo']} -> {apunte['leyNombre']}")

    total = len(peticion_json("GET", "apuntes") or [])
    print(f"  => Apuntes en Xano listos: {total} apuntes totales ({creados} nuevos).")


if __name__ == "__main__":
    print("=== Poblador de Datos LexLector -> Xano ===")
    poblar_leyes()
    poblar_usuarios()
    poblar_apuntes()
    print("\n¡Listo! Xano quedó poblado y listo para la demostración.")
