"""Construye el informe editable y el dictamen leyendo las evidencias originales."""
from datetime import datetime
from pathlib import Path
from xml.etree import ElementTree
import json

DIR = Path(__file__).resolve().parent
RAIZ = DIR.parent
G07 = RAIZ / "G07_Pruebas_Unitarias"
G08 = RAIZ / "G08_Pruebas_Rendimiento"
G09 = RAIZ / "G09_Gestion_Calidad"
G06 = RAIZ / "G06_Gestion_Riesgos"


def json_de(path):
    return json.loads(path.read_text(encoding="utf-8-sig")) if path.is_file() else {}


def java():
    resultados = sorted((G07 / "reportes_ejecucion").glob("TEST-*.xml"))
    unitarias = integracion = fallos = 0
    for archivo in resultados:
        atributos = ElementTree.parse(archivo).getroot().attrib
        if archivo.stem.endswith("IntegracionTest"):
            integracion += int(atributos["tests"])
        else:
            unitarias += int(atributos["tests"])
        fallos += int(atributos["failures"]) + int(atributos["errors"])
    informe = G07 / "reporte_cobertura/jacoco-r12/jacoco.xml"
    proporcion = 0
    if informe.is_file():
        lineas = ElementTree.parse(informe).find(".//package[@name='com/libreria/service']/counter[@type='LINE']").attrib
        cubiertas, total_lineas = int(lineas["covered"]), int(lineas["covered"]) + int(lineas["missed"])
        proporcion = cubiertas / total_lineas
        cobertura = f"{100 * proporcion:.2f} % de líneas ({cubiertas}/{total_lineas})"
    else:
        cobertura = "Cobertura pendiente de comprobación"
    return unitarias, integracion, fallos, proporcion, cobertura


def filas_jmeter():
    filas = json_de(G08 / "resultados_consolidados.json") or []
    tabla = []
    for dato in filas:
        error_pct = 100 * dato["errores"] / dato["muestras"]
        cpu = dato["cpu_media_pct"]
        memoria = dato["memoria_pico_mib"]
        nominal = dato["p95_100_con_10_usuarios_ms"]
        nota_nominal = f" p95 de 100 muestras con diez hilos {nominal} ms." if dato["ensayo"] == "carga-r6" and nominal is not None else ""
        tabla.append(f"- {dato['ensayo']} · {dato['transaccion']} · {dato['muestras']} muestras, "
                     f"p95 {dato['p95_ms']} ms, error {error_pct:.2f} %, {dato['transacciones_segundo']} trans/s, "
                     f"CPU media del proceso {cpu} % y memoria pico {memoria} MiB.{nota_nominal}")
    nombres = {r["ensayo"] for r in filas}
    faltan = sorted({"carga-r4", "carga-r6", "estres-r6", "pico-r6", "estabilidad-r6", "ers-r6"} - nombres)
    return "\n".join(tabla), faltan, filas


def main():
    fecha = datetime.now().astimezone().strftime("%d/%m/%Y")
    unitarias, integracion, fallos, proporcion, cobertura = java()
    web = json_de(G09 / "reportes_y_capturas/r11/resultados.json")
    pasos_web = json_de(G09 / "reportes_y_capturas/r11/ensayo_automatizado_rnf04.json")
    casos_web = web.get("casos", [])
    web_ok = sum(t["estado"] == "aprobado" for t in casos_web)
    persistencia = json_de(G06 / "evidencia_controles/persistencia-r6/verificacion.json")
    concurrencia = json_de(G08 / "resultados_despues/concurrencia-r6/verificacion.json")
    sql_antes = json_de(G08 / "monitoreo/sql-r4.json")
    sql_despues = json_de(G08 / "monitoreo/sql-r6.json")
    filas_carga, pendientes, datos = filas_jmeter()
    esperada = [x for x in datos if x["ensayo"] == "carga-r6"]
    fiabilidad = [x for x in datos if x["ensayo"] == "ers-r6"]
    cumple_carga = len(esperada) == 2 and all(
        x["p95_ms"] <= 2000 and x["p95_100_con_10_usuarios_ms"] is not None and
        x["p95_100_con_10_usuarios_ms"] <= 2000 and x["errores"] / x["muestras"] <= .01 for x in esperada
    )
    cumple_fiabilidad = len(fiabilidad) == 2 and all(x["errores"] / x["muestras"] <= .01 for x in fiabilidad)
    suficientes = (unitarias >= 15 and integracion > 0 and fallos == 0 and proporcion >= .80
                   and web_ok >= 8 and web_ok == len(casos_web)
                   and persistencia.get("resultado") == "aprobado"
                   and concurrencia.get("resultado") == "aprobado" and cumple_carga and cumple_fiabilidad and not pendientes)
    decision = "Apto con observaciones para evaluación local" if suficientes else "No apto para cierre de la validación"
    observacion = "Pendientes de evidencia académica en PILAR y ensayo humano de RNF-04."
    if pendientes:
        observacion += " Perfiles sin informe final: " + ", ".join(pendientes) + "."
    usabilidad = (f"{pasos_web.get('pasos', 'sin registro')} acciones, "
                  f"{pasos_web.get('tiempo_automatizado_segundos', 'sin registro')} s en Selenium.")
    rnf01 = "Cumple en las condiciones medidas" if cumple_carga else "Pendiente o incumplido en los datos disponibles"
    rnf02 = "Cumple en las condiciones medidas" if cumple_fiabilidad else "Pendiente o incumplido en los datos disponibles"
    (G09 / "Dictamen_liberacion.md").write_text(f"""# Dictamen de liberación

**{decision}.** Producto 1.0.0 · {fecha}. Backend funcional de r6, interfaz de r11 y regresión Java de r12. La etiqueta SVN v1.0.0 empaqueta esas fuentes y sus evidencias.

- Java. {unitarias} casos unitarios y {integracion} de integración, {fallos} fallos o errores, {cobertura}.
- Chrome. {web_ok} de {len(casos_web)} casos aprobados. {usabilidad}
- Persistencia. {persistencia.get("resultado", "sin ejecución registrada")}. Carrera de confirmaciones JMeter. {concurrencia.get("resultado", "sin ejecución registrada")}.
- Rendimiento. RNF-01 {rnf01.lower()}. RNF-02 {rnf02.lower()}.
- {observacion} La fecha y el resultado de la validación docente se registrarán mediante evidencia del equipo.

La conclusión se limita a la estación local, los datos de demostración y los ensayos realizados. El estado de cada guía y sus rutas figuran en el informe, la matriz y el manifiesto.
""", encoding="utf-8")
    texto = f"""# Informe final de Pliego

Universidad Nacional de San Agustín de Arequipa · Calidad de Software · Hito 3. Producto 1.0.0 · {fecha}. El enunciado oficial fija la sustentación para el 2 de diciembre de 2026.

Integrantes registrados. Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin y Salas Aguilar Juan Victor. Docente tutor. Ing. Jose Rafael Delgado Bastidas.

## 1. Problema, usuarios y alcance

Pliego registra pedidos de mostrador y controla las existencias de libros y papelería de un local. El objetivo es reducir cálculos manuales, evitar ventas por encima de la disponibilidad y facilitar reposiciones y rendición de ventas. Vendedor y Administrador son los dos actores del sistema. El cliente y el proveedor intervienen en la operación física. Se aplican los diez RF y ocho RNF de ERS v1.0 y v1.1. CC-02 mantiene los encargos fuera del alcance.

## 2. Objetivos y organización

La entrega integra requisitos, diseño, configuración, riesgos y verificación sobre un mismo producto. El organigrama de G01 identifica tres integrantes y distribuye responsabilidades de analista, desarrollador, configuración y calidad. El enunciado solicita cuatro participantes. La discrepancia y la rúbrica truncada quedan en el registro de validación docente. Las 72 horas aportadas corresponden a G01–G04.

## 3. Arquitectura y descripción del producto

Next.js App Router, React, TypeScript y Tailwind implementan las siete vistas. Spring Boot expone la API y aplica reglas de negocio, DTO, validación y roles. La aplicación de evaluación usa H2 persistente. El proxy conserva mismo origen, con cookie HttpOnly SameSite Strict, token CSRF y BCrypt. En P2 se bloquea el pedido y luego el conjunto de productos por ID, de modo que estado y débitos se guardan en una única transacción. La reserva de CC-01 se calcula con un mínimo de cero unidades vendibles.

![Bandeja de pedidos](../G09_Gestion_Calidad/reportes_y_capturas/r11/v04-pedidos.png)

## 4. Herramientas y configuración

Java 17.0.18, Maven 3.9.16, Spring Boot 3.5.16, H2 2.3.232, Node 24.14.1, Next.js 16.4.6, React 19.3.1 y Tailwind 4.3.5. Para la validación se utilizaron PlantUML 1.2025.10, SVN 1.14.5, JaCoCo 0.8.14, JMeter 5.6.3 y Selenium 4.40.0 con Chrome 158. La ficha transversal documenta procedencia, dependencias, ejecución, comparaciones y restricciones. Windows usa Webpack con Next.js por la incidencia de Turbopack observada en esta máquina.

## 5. Desarrollo de G01 a G09

### G01 · Requerimientos

Objetivo. Establecer criterios observables. Procedimiento. Revisar ERS y fuentes representadas, conflictos y roles. Resultado. 18 requisitos trazados. Análisis y conclusión. El corpus alcance v0.1, ERS v1.0 y delta v1.1 documenta la evolución. El cliente se modeló como usuario representado y permanecen pendientes las observaciones del docente. Evidencia en G01 y la matriz final.

### G02 · Seguimiento y cambios

Objetivo. Mantener una historia verificable. Procedimiento. Conservar CSV y solicitudes, registrar CC-03 y vincular revisiones. Resultado. RF-06 y RNF-08 incorporaron CC-01 en r4, con pruebas PU-08/09 y PI-03/04. Análisis y conclusión. El defecto controlado reproduce el comportamiento sin reserva y la regresión confirma la regla restaurada. CC-02 conserva su rechazo. CC-03 moderniza arquitectura sin ampliar los RF. Evidencia en los historiales, solicitudes y CSV actualizados.

### G03 · Análisis del sistema

Objetivo. Conectar interesados, arquitectura, clases y flujos. Procedimiento. Actualizar SDD y diagramas para la integración real, más las capturas de V-01–V-07. Resultado. SDD v2.0, fuentes PlantUML y SVG. Análisis y conclusión. Las rutas, clases, tablas y transacciones pueden seguirse al código y sus pruebas. El frontend utiliza el flujo definido en los mockups históricos. Evidencia en G03 y G09.

### G04 · Dimensionamiento

Objetivo. Estimar tamaño, esfuerzo, duración y costo. Procedimiento. Reconstruir los conteos y las fórmulas sin cambiar unidades ni supuestos. Resultado. 69 UFP, 40 CFP y 3,657 KLOC estimadas. COCOMO entrega 9,36 persona-mes. Para tres personas, 40,21 semanas y S/ 43 077,48 con dedicación parcial. Análisis y conclusión. El cálculo no es una medición de SLOC y la comparación de horas queda parcial. Evidencia en la memoria y libro editable v1.1.

### G05 · Configuración

Objetivo. Reconstruir versiones comprobables. Procedimiento. Crear SVN 1.14.5, importar línea base, usar checkout/update, rama y merge. Resultado. Lineamiento y log, conflicto real de texto en el SDD resuelto en r10 y exportación normal de r4. Análisis y conclusión. La etiqueta v1.0.0 se acompaña de un dump portable. SVN complementa al clon Git, cuyo historial se conserva. Evidencia en G05 y el manifiesto final.

### G06 · Riesgos

Objetivo. Tratar riesgos prioritarios. Procedimiento. Identificar siete activos, once escenarios, dimensiones, valoración, salvaguardas y residual previsto. Resultado. Autorización, validación, CSRF, consistencia transaccional y reinicio comprobados con JUnit, HTTP y Chrome. Análisis y conclusión. Se instaló PILAR Basic desde el fabricante y se comparó su propósito con RMAT mediante el manual. El estado del análisis en PILAR figura en G06. La matriz complementaria acompaña las pruebas PI-01 a PI-04.

### G07 · Pruebas Java

Objetivo. Verificar reglas y fallos. Procedimiento. Ejecutar con JUnit, Mockito y JaCoCo, incluyendo un defecto temporal. Resultado. {unitarias} casos unitarios y {integracion} de integración, {fallos} fallos o errores en la ejecución de verificación y {cobertura}. Análisis y conclusión. PU-09 falló en la copia mutada y el código original se restauró. La cobertura se aplica a todos los servicios. Evidencia en los XML y el HTML de G07.

### G08 · Rendimiento

Objetivo. Medir catálogo y registro HTTP con autenticación y aserciones. Procedimiento. Ejecutar la carga base y los perfiles JMeter con H2 en archivo. Resultado. RNF-01 y RNF-02 se consignan en el dictamen. Análisis y conclusión. La traza midió {sql_antes.get('consultas_producto', '—')} consultas de producto en r4 y {sql_despues.get('consultas_producto', '—')} en r6 para tres líneas. La lectura por lote reduce consultas. Las cifras de latencia que se comparan son las observadas, con el mismo perfil y estación, y no demuestran capacidad fuera del entorno local.

{filas_carga}

### G09 · Calidad web

Objetivo. Automatizar aceptación y regresión sobre el producto integrado. Procedimiento. Usar selectores estables, esperas explícitas, credenciales sintéticas y base de regresión aislada con Selenium y Chrome. Resultado. {web_ok}/{len(casos_web)} aprobados, capturas de las siete vistas y vista móvil. Análisis y conclusión. {usabilidad} El ensayo de usuario nuevo sigue siendo una evidencia independiente. El dictamen se conserva en G09.

## 6. Trazabilidad y resultados consolidados

La matriz de Hito 3 sigue requisitos ERS → diseño → código → pruebas → resultado. El reinicio con H2 en archivo comparó productos, pedidos, detalle, ingresos y autenticación de ambos roles con resultado {persistencia.get('resultado', 'pendiente')}. La prueba de reserva concurrente obtuvo resultado {concurrencia.get('resultado', 'pendiente')}. Los reportes de herramientas preservan su revisión y fecha.

## 7. Evaluación y liberación

**{decision}.** {observacion} El dictamen de producto y el cierre académico se sujetan a la evidencia que se entrega.

## 8. Conclusiones y mejoras

El producto ejecuta P1, P2 y P3 sobre el mismo inventario. La reserva, las transiciones y los importes históricos son verificables. Quedan la revisión docente, la ejecución nativa de PILAR y el ensayo humano. Las mejoras futuras se registran con control de cambios.

## 9. Referencias y anexos

Enunciado del Trabajo Final Integrador, ERS v1.0/v1.1, SDD v1.0/v2.0, manuales del producto y fichas de herramientas. Consultar los cuestionarios, el manifiesto de evidencias, la matriz, el registro de defectos, el respaldo SVN y la declaración de componentes y asistencia de IA.
"""
    (DIR / "Informe_Final_Hito3.md").write_text(texto, encoding="utf-8")


if __name__ == "__main__":
    main()
