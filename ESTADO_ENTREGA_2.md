# ESTADO_ENTREGA_2.md — Auditoría de estado (Fase 0)

| Campo | Valor |
|---|---|
| Versión | v1.0 |
| Fecha | 2026-11-24 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | aprobado |

## 1. Tabla de estado por guía (Alcance G01 a G04)

| Guía | Qué existe | Qué falta | Estado |
|---|---|---|:---:|
| **G01 Requerimientos** | • `00_problema_y_alcance.md` v0.1<br>• `ERS_v0.1.md` (10 RF, 8 RNF)<br>• `conflictos_requisitos.md` (C-01 a C-04)<br>• Instrumentos de elicitación (01, 02, 03)<br>• `cronograma.md` y `organigrama_roles.md`<br>• `comparacion_herramientas.md`<br>• `lista_revision_ERS.md`, `informe_revision_final.md` | • Cierre formal a `ERS_v1.0.md` congelando línea base.<br>• Formalizar declaración en `05_declaracion_usuario.md` como *Usuario representado* con justificación académica.<br>• Asignar nombres nominales en `organigrama_roles.md`.<br>• Actualizar cronograma a 24-11 con hitos finales.<br>• Afinar `comparacion_herramientas.md` (≥2 opciones por área). | **Parcial** (avanzado) |
| **G02 Proceso de requerimientos** | • `flujo_estados.puml`<br>• `LEEME_flujo.txt`<br>• `historial_requisitos_inicial.md` (RF-01 a RF-05) | • Exportación de diagrama de estados a imagen legible (SVG/PNG).<br>• Hoja/gestor de seguimiento exportada a `exportacion_gestor/`.<br>• `historial_requisitos.md` consolidado de 5 requisitos con estados reales (registrado, analizado, aprobado).<br>• 2 solicitudes de cambio: `CC-01` (stock de seguridad, aprobada con análisis de impacto) y `CC-02` (pedidos por encargo, rechazada con sustento).<br>• Nueva versión `ERS_v1.1` por CC-01 (código/pruebas pendientes).<br>• `informe_seguimiento.md`. | **Parcial** (base creada) |
| **G03 Análisis de sistemas** | • Carpetas `uml_fuentes/`, `uml_exportados/`, `mockups/` con `LEEME.txt`. | • `SDD_v1.0.md` (referencia IEEE 1016 con vistas, capas, datos, interfaz y concurrencia RNF-08).<br>• Diagramas UML en PlantUML (casos de uso, clases, secuencia de pedido).<br>• Exportaciones legibles (PNG/SVG) de los diagramas.<br>• `casos_de_uso_detallados.md` (3 casos: P1, P2, P3 con 6 secciones).<br>• Modelo de datos ER y DDL relacional con restricciones de integridad.<br>• Mockups de pantallas clave vinculados a RF.<br>• `tabla_utilidad_diagramas.md` y `revision_SDD.md`.<br>• Actualizar `matriz_trazabilidad.xlsx` hasta diseño. | **Falta** (iniciar Fase 3) |
| **G04 Dimensionamiento** | • `registro_horas_reales.xlsx` (plantilla vacía). | • Completar horas reales trabajadas hasta hoy en `registro_horas_reales.xlsx`.<br>• Libro `estimacion.xlsx` con pestañas separadas y fórmulas vivas: `Alcance`, `NESMA`, `COSMIC`, `COCOMO`, `Escenarios` (1 y 3 personas con sobrecosto), `Comparacion` (sensibilidad ±20 % y confrontación parcial con horas reales).<br>• `memoria_calculo.md` con explicación metodológica para reproducir cálculos. | **Falta** (iniciar Fase 4) |

## 2. Decisiones de Fase 0

1. **Línea base congelada (Línea Base v1.0)**: Se congela el conjunto de 10 Requisitos Funcionales (RF-01 a RF-10) y 8 Requisitos No Funcionales (RNF-01 a RNF-08) definidos en la ERS.
2. **Elicitación y Usuario Representado**: Dado el cronograma académico estricto y la fecha de entrega (25-11-2026), se formaliza la opción de **Usuario representado** en `05_declaracion_usuario.md`, con justificación académica explícita, respetando la Regla 1 (no inventar respuestas falsas).
3. **Observaciones previas del docente**: No se registraron observaciones externas del docente en `observaciones_docente.md`; no obstante, se corrigen internamente las ambigüedades identificadas en la lista de revisión de la ERS (precisión de periodos en RF-10, definición de paso en RNF-04 y versión de Chrome en RNF-07) al generar la `ERS_v1.0.md`.
4. **Registro de horas reales**: Se cargan las horas de trabajo reales invertidas por los 3 integrantes desde el 09-11-2026 hasta el 24-11-2026 en `registro_horas_reales.xlsx`.
5. **Declaración de limitaciones G02/G04**: Se declara formalmente que la implementación en código y ejecución de pruebas para el cambio `CC-01` (G02), así como la comparación final de estimación contra horas totales (G04), quedan **pendientes para la entrega final del 02-12-2026**, ya que este entregable es estrictamente documental y de análisis arquitectónico.
