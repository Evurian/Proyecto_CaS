"""Mide el flujo PW-04 con Selenium en una instancia de demostración aislada."""

from datetime import datetime
import json
from statistics import mean, median
from time import perf_counter

from test_pliego import BASE, DESTINO, REVISION, PliegoWeb


def main():
    caso = PliegoWeb()
    caso.setUpClass()
    try:
        caso.setUp()
        caso.entrar("vendedor")
        caso.pedido_valido()
        muestras = []
        for indice in range(1, 11):
            inicio = perf_counter()
            pedido = caso.pedido_valido()
            muestras.append({"muestra": indice, "pedido": pedido, "segundos": round(perf_counter() - inicio, 3)})
        tiempos = [fila["segundos"] for fila in muestras]
        evidencia = {
            "fecha": datetime.now().astimezone().isoformat(),
            "revision": REVISION,
            "url_local": BASE,
            "instrumento": "Selenium WebDriver en Chrome",
            "navegador": caso.navegador.capabilities["browserVersion"],
            "alcance": "Ejecución automatizada con datos sintéticos en una base aislada.",
            "calentamiento": 1,
            "acciones": ["Abrir Nuevo pedido", "Agregar LIB-001", "Agregar PAP-001", "Agregar PAP-003", "Registrar"],
            "inicio_medicion": "Antes de abrir Nuevo pedido",
            "fin_medicion": "Cuando el navegador confirma el registro y muestra el identificador",
            "promedio_segundos": round(mean(tiempos), 3),
            "mediana_segundos": round(median(tiempos), 3),
            "minimo_segundos": min(tiempos),
            "maximo_segundos": max(tiempos),
            "muestras": muestras,
        }
        (DESTINO / "medicion_selenium_rnf04.json").write_text(
            json.dumps(evidencia, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
        )
        print(json.dumps(evidencia, ensure_ascii=False))
    finally:
        caso.tearDownClass()


if __name__ == "__main__":
    main()
