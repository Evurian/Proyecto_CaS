"""Resume datos medidos sin alterar archivos nativos de JMeter."""
from collections import defaultdict
import csv
import json
import math
from pathlib import Path
import statistics

GUIA = Path(__file__).resolve().parent
TRANSACCIONES = ("RF-04 Consultar catálogo", "RF-05 Registrar pedido")


def p95(valores):
    return sorted(valores)[math.ceil(len(valores) * 0.95) - 1]


def resultados(path):
    datos = defaultdict(list)
    with (path / "resultados.jtl").open(newline="", encoding="utf-8-sig") as archivo:
        for fila in csv.DictReader(archivo):
            if fila["label"] in TRANSACCIONES:
                datos[fila["label"]].append(fila)
    with (path / "monitoreo.csv").open(newline="", encoding="utf-8-sig") as archivo:
        monitor = list(csv.DictReader(archivo))
    cpu = [float(r["CPU_Porcentaje"].replace(",", ".")) for r in monitor if r["CPU_Porcentaje"]]
    memoria = [float(r["Memoria_MiB"].replace(",", ".")) for r in monitor]
    filas = []
    for transaccion, samples in sorted(datos.items()):
        duraciones = [int(r["elapsed"]) for r in samples]
        nominales = [int(r["elapsed"]) for r in samples if int(r["allThreads"]) == 10]
        inicio = min(int(r["timeStamp"]) for r in samples)
        fin = max(int(r["timeStamp"]) + int(r["elapsed"]) for r in samples)
        filas.append({
            "ensayo": path.name,
            "transaccion": transaccion,
            "muestras": len(samples),
            "errores": sum(r["success"] != "true" for r in samples),
            "p95_ms": p95(duraciones),
            "p95_primeras_100_ms": p95(duraciones[:100]) if len(duraciones) >= 100 else None,
            "p95_100_con_10_usuarios_ms": p95(nominales[:100]) if len(nominales) >= 100 else None,
            "transacciones_segundo": round(len(samples) / max((fin - inicio) / 1000, 1), 3),
            "cpu_media_pct": round(statistics.mean(cpu), 2) if cpu else None,
            "cpu_pico_pct": max(cpu) if cpu else None,
            "memoria_pico_mib": max(memoria) if memoria else None,
        })
    return filas


if __name__ == "__main__":
    rows = [row for fase in ("resultados_antes", "resultados_despues")
            for directorio in sorted((GUIA / fase).glob("*-r*"))
            if (directorio / "html" / "statistics.json").is_file() and (directorio / "monitoreo.csv").is_file()
            for row in resultados(directorio)]
    (GUIA / "resultados_consolidados.json").write_text(json.dumps(rows, ensure_ascii=False, indent=2), encoding="utf-8")
    for r in rows:
        print(r)
