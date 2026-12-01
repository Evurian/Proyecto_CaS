"""Genera el estado del Hito 3 desde los resultados disponibles."""
from collections import defaultdict
import csv
from datetime import date
import json
from pathlib import Path
from xml.etree import ElementTree
from copy import copy

from openpyxl import load_workbook

DIRECTORIO = Path(__file__).resolve().parent
ROOT = DIRECTORIO.parent
JAVA = "01_Producto/backend/src/main/java/com/libreria/"
G07 = "G07_Pruebas_Unitarias"
G08 = "G08_Pruebas_Rendimiento"
G09 = "G09_Gestion_Calidad"
CONCURRENCIA = f"{G08}/resultados_despues/concurrencia-r6/verificacion.json"
REINICIO = "G06_Gestion_Riesgos/evidencia_controles/persistencia-r6/verificacion.json"
PERFIL_JAVA = f"{G07}/reportes_ejecucion/r21"
PERFIL_WEB = f"{G09}/reportes_y_capturas/r21/resultados.json"
FLUJO_MEDIDO = f"{G09}/reportes_y_capturas/r21/medicion_selenium_rnf04.json"

DATOS = {
    "RF-01": ("config/Seguridad.java", "PI-01", None, "PW-01/02/08"),
    "RF-02": ("config/Seguridad.java", "PI-01/02", None, "PW-03"),
    "RF-03": ("service/ProductoService.java", "PU-04–07, PI-07", None, "PW-10"),
    "RF-04": ("service/ProductoService.java", None, "RF-04 JTL", "PW-06"),
    "RF-05": ("service/PedidoService.java", "PU-16/17, PI-02", "RF-05 JTL", "PW-04/05"),
    "RF-06": ("service/InventarioService.java", "PU-01–03, PU-08–10, PI-03/04", "RNF-08 JTL", "PW-04"),
    "RF-07": ("service/PedidoService.java", "PU-18/19, PI-03/05", "RNF-08 JTL", "PW-07"),
    "RF-08": ("service/PedidoService.java", "PU-20/21, PI-05", None, "PW-07"),
    "RF-09": ("service/InventarioService.java", "PU-11–13", None, "PW-09"),
    "RF-10": ("service/ReporteService.java", "PU-14, PI-06", None, "PW-10"),
    "RNF-01": ("service/PedidoService.java", None, "RF-04/05 JTL", None),
    "RNF-02": ("controller/ErroresApi.java", None, "10 min ERS / JTL", None),
    "RNF-03": ("config/Seguridad.java", "PI-01/02", None, "PW-03/08"),
    "RNF-04": ("../frontend/src/components/mostrador.tsx", None, None, "PW-04 y medición Selenium r21. Ensayo humano pendiente."),
    "RNF-05": ("../../../../../resources/application.properties", "Reinicio HTTP + H2", None, None),
    "RNF-06": ("service/", "JaCoCo, líneas de servicio", None, None),
    "RNF-07": ("../frontend/src/app/globals.css", None, None, "PW-01–12"),
    "RNF-08": ("service/PedidoService.java", "PI-03–05", "RNF-08 JTL", None),
}


def cargar(relativa, default):
    path = ROOT / relativa
    return json.loads(path.read_text(encoding="utf-8-sig")) if path.is_file() else default


def tabla():
    web = cargar(PERFIL_WEB, {})
    selenium_ok = len(web.get("casos", [])) >= 8 and all(caso["estado"] == "aprobado" for caso in web["casos"])
    xmls = list((ROOT / PERFIL_JAVA).glob("TEST-*.xml"))
    unit_ok = len(xmls) >= 4 and all(
        not int(raiz.attrib.get("failures", "0")) and not int(raiz.attrib.get("errors", "0"))
        for raiz in map(lambda p: ElementTree.parse(p).getroot(), xmls)
    )
    cobertura_xml = ROOT / PERFIL_JAVA / "jacoco.xml"
    cobertura = None
    if cobertura_xml.is_file():
        dato = ElementTree.parse(cobertura_xml).find(".//package[@name='com/libreria/service']/counter[@type='LINE']").attrib
        cobertura = int(dato["covered"]) / (int(dato["covered"]) + int(dato["missed"]))
    cargados = defaultdict(list)
    for fila in cargar(f"{G08}/resultados_consolidados.json", []):
        cargados[fila["ensayo"]].append(fila)
    casos = cargados["carga-r6"]
    carga_ok = len(casos) == 2 and all(
        x["p95_100_con_10_usuarios_ms"] is not None and x["p95_100_con_10_usuarios_ms"] <= 2000
        and x["p95_ms"] <= 2000 and x["errores"] / x["muestras"] <= .01 for x in casos
    )
    casos = cargados["ers-r6"]
    estres_ok = len(casos) == 2 and all(100 * x["errores"] / x["muestras"] <= 1 for x in casos)
    concurrente_ok = cargar(CONCURRENCIA, {}).get("resultado") == "aprobado"
    persistencia_ok = cargar(REINICIO, {}).get("resultado") == "aprobado"
    for id, (codigo, java, jmeter, ui) in DATOS.items():
        ev = []
        if java and (unit_ok or (id == "RNF-05" and persistencia_ok)):
            ev.append(REINICIO if id == "RNF-05" else PERFIL_JAVA)
        if ui and selenium_ok:
            ev.append(PERFIL_WEB)
        if id == "RNF-04" and cargar(FLUJO_MEDIDO, {}).get("muestras"):
            ev.append(FLUJO_MEDIDO)
        if jmeter:
            ev.append(CONCURRENCIA if "RNF-08" in jmeter and concurrente_ok else f"{G08}/resultados_consolidados.json")
        logrado = unit_ok if java else selenium_ok
        if ui:
            logrado &= selenium_ok
        logrado = {
            "RNF-01": carga_ok, "RNF-02": estres_ok, "RNF-04": False,
            "RNF-05": persistencia_ok, "RNF-06": cobertura is not None and cobertura >= .80 and unit_ok,
            "RNF-08": unit_ok and concurrente_ok,
        }.get(id, logrado)
        if codigo.startswith("../frontend"):
            fuente = "01_Producto/frontend" + codigo.removeprefix("../frontend")
        elif id == "RNF-05":
            fuente = "01_Producto/backend/src/main/resources/application.properties"
        else:
            fuente = JAVA + codigo
        estado = "Verificado" if logrado else "Implementado · verificación parcial"
        yield id, fuente, java, jmeter, ui, estado, " | ".join(dict.fromkeys(ev))


def generar():
    items = {row[0]: row for row in tabla()}
    matriz = load_workbook(DIRECTORIO / "matriz_trazabilidad.xlsx")
    hoja = matriz["Trazabilidad"]
    hoja["M1"] = "Evidencia reproducible"
    hoja["M1"]._style = copy(hoja["L1"]._style)
    hoja.column_dimensions["M"].width = 42
    for fila in range(2, 20):
        id = hoja.cell(fila, 1).value
        _, fuente, junit, jmeter, web, estado, evidencia = items[id]
        for col, valor in zip((6, 7, 8, 9, 11, 13), (fuente, junit, jmeter, web, estado, evidencia)):
            hoja.cell(fila, col, valor or "N/A")
        hoja.cell(fila, 13)._style = copy(hoja.cell(fila, 6)._style)
    hoja["C7"] = "RF-06 v1.1. Valida al registrar y confirmar contra máx(0, físico − mínimo)."
    hoja["C19"] = "RNF-08 v1.1. Cero stocks negativos y cero invasiones de reserva bajo concurrencia."
    hoja["C23"] = "Hito 3. Estados sustentados en las ejecuciones disponibles. RNF-04 requiere ensayo humano."
    hoja.auto_filter.ref = "A1:M19"
    matriz.save(DIRECTORIO / "matriz_trazabilidad_hito3.xlsx")

    gestor = ROOT / "G02_Proceso_Requerimientos" / "exportacion_gestor"
    with (gestor / "seguimiento_requisitos.csv").open(encoding="utf-8-sig", newline="") as archivo:
        reader = csv.DictReader(archivo)
        filas = list(reader)
    campos = list(filas[0]) + ["Fecha_Verificacion", "Evidencia_Hito3"]
    for fila in filas:
        info = items[fila["ID_Requisito"]]
        fila["Estado_Actual"] = info[5]
        fila["Fecha_Verificacion"] = date.today().isoformat() if info[5] == "Verificado" else ""
        fila["Evidencia_Hito3"] = info[6]
    with (gestor / "seguimiento_hito3.csv").open("w", encoding="utf-8", newline="") as salida:
        writer = csv.DictWriter(salida, fieldnames=campos)
        writer.writeheader()
        writer.writerows(filas)

    defectos = load_workbook(DIRECTORIO / "registro_defectos.xlsx")
    hoja = defectos["Defectos"]
    hoja.append(["DC-01", "2026-12-01", "1.0.0 r6, copia aislada", "RF-06",
                 "Ejecutar PU-09 con stock físico usado como vendible", "Físico 10, mínimo 3, cantidad 8",
                 "Debe lanzar STOCK_INSUFICIENTE", "La aserción falló porque admitía 8",
                 "Crítico", "Alta", "Desarrollo", "Restaurado", "Recuperar max(0, físico − mínimo)", "G07, PU-09 y verify r12"])
    hoja.append(["UI-01", "2026-12-01", "1.0.0 r5", "RNF-07",
                 "Abrir Pedidos en Chrome con viewport de 390 px", "Pedido de demo",
                 "El estado queda en el área inicial de la tabla", "Las columnas secundarias llevaban estado fuera del ancho visible",
                 "Menor", "Media", "Desarrollo", "Verificado", "Priorizar ID, estado y total en pantalla estrecha",
                 "Diagnóstico ui-01-antes.png, PW-11 y captura r11"])
    hoja.append(["QA-01", "2026-12-01", "1.0.0 r6", "RNF-06",
                 "Ejecutar verify tras aplicar la consulta de catálogo por lote", "Dos líneas con el mismo ID",
                 "PU-16 ejecuta la aserción de importe", "Mockito rechazó un doble List para el Set real",
                 "Menor", "Alta", "Calidad", "Verificado", "El doble representa un Set y conserva aserción", "verify r12"])
    hoja.auto_filter.ref = "A1:N4"
    defectos.save(DIRECTORIO / "registro_defectos_hito3.xlsx")


if __name__ == "__main__":
    generar()
