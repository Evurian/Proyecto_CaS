# Ficha de herramienta — Dimensionamiento y Estimación Paramétrica (Excel / Calc)

| Campo | Valor |
|---|---|
| Versión | v1.0 |
| Fecha | 2026-11-24 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | aprobado |

| Campo técnico | Especificación detallada |
|---|---|
| **Nombre de la herramienta** | Microsoft Excel / LibreOffice Calc (Motor de Hojas de Cálculo XLSX) |
| **Versión exacta utilizada** | Microsoft Excel 365 / LibreOffice Calc 24.x (OpenXML standard) |
| **Finalidad en el proyecto** | Conteo funcional NESMA/COSMIC, modelado COCOMO, simulación de escenarios y horas reales (G04) |
| **Requisitos de instalación** | Suite ofimática instalada localmente |
| **Procedencia y licencia** | Licencia educativa institucional UNSA / Software Libre LGPL |
| **Configuración aplicada** | Libro estructurado en 6 pestañas independientes con fórmulas dinámicas (`SUM`, `SUMIFS`, potencias) sin valores quemados en celdas de resultado |
| **Procedimiento de ejecución** | Apertura del libro `estimacion.xlsx` y `registro_horas_reales.xlsx`, auditoría de fórmulas y evaluación de sensibilidad |
| **Archivos generados en proyecto** | `G04_Dimensionamiento/estimacion.xlsx`, `registro_horas_reales.xlsx` y `memoria_calculo.md` |
| **Limitaciones y mitigaciones** | Riesgo de alteración accidental de celdas; se mitiga separando celdas de parámetros con rótulos claros y memoria de cálculo de respaldo. |
