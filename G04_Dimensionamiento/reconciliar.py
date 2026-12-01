"""Concilia la línea base de G04 sin reemplazar el libro histórico."""
from pathlib import Path
from collections import Counter
from openpyxl import load_workbook

ROOT = Path(__file__).resolve().parent
libro = load_workbook(ROOT / "estimacion.xlsx")
registro = load_workbook(ROOT / "registro_horas_reales.xlsx", read_only=True, data_only=True)
horas = Counter()
for fecha, persona, rol, guia, actividad, cantidad, *_ in registro["Horas"].iter_rows(min_row=2, values_only=True):
    if guia and isinstance(cantidad, (int, float)):
        horas[guia] += cantidad
registro.close()

cosmic = libro["COSMIC"]
for fila, columna, etiqueta in zip(range(17, 21), "CDEF", ("Entradas", "Salidas", "Lecturas", "Escrituras")):
    cosmic.cell(fila, 1, f'="{etiqueta}"&" ("&{columna}14&" CFP)"')
libro["COCOMO"]["D19"] = "Duración nominal del modelo, independiente de la dedicación y dotación de escenarios"
escenarios = libro["Escenarios"]
escenarios["A14"] = "Duración nominal COCOMO"
escenarios["D27"] = "Duración por capacidad efectiva. No se ha medido la ruta crítica de tareas."
comparacion = libro["Comparacion"]
for fila, guia in enumerate(("G01", "G02", "G03", "G04"), 20):
    comparacion[f"B{fila}"] = horas[guia]
comparacion["B25"] = None
comparacion["B26"] = "=SUM(B24:B25)"
comparacion["E25"] = "Horas de Hito 3 pendientes de evidencia del equipo. Celda en blanco."
comparacion["C25"] = "=Escenarios!B20-C24"
comparacion["D26"] = "Comparación parcial de horas humanas"
comparacion["D13"] = "Duración nominal (meses)"
for worksheet, cells in ((libro["COCOMO"], ("C18", "C19")), (escenarios, ("B13", "B20", "B23", "B24"))):
    for celda in cells:
        worksheet[celda].number_format = "#,##0.00"
libro.save(ROOT / "estimacion_v1.1.xlsx")
