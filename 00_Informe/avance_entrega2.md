# Estado de Avance Honesto — Segundo Entregable (25-11-2026)

| Campo | Valor |
|---|---|
| Versión | v1.0 |
| Fecha | 2026-11-24 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | aprobado |

---

## 1. Matriz de estado real por guía de laboratorio (G01 a G09)

En cumplimiento de las reglas de transparencia y fidelidad técnica (Regla 1 del plan de entrega), se presenta el balance real del trabajo ejecutado para la Entrega 2 y la proyección hacia la sustentación final del 02-12-2026:

| Guía | Área de conocimiento | Estado en Entrega 2 | Evidencias generadas y verificables | Qué falta para la entrega final (02-12-2026) |
|---|---|:---:|---|---|
| **G01** | **Requerimientos de Software** | **HECHO (100%)** | • `ERS_v1.0.md` y `ERS_v1.1.md`<br>• `elicitacion/05_declaracion_usuario.md`<br>• `elicitacion/04_resultados.md`<br>• `cronograma_y_roles/organigrama_roles.md`<br>• `comparacion_herramientas.md`<br>• `lista_revision_ERS.md` | Mantener trazabilidad si surge alguna observación menor durante la revisión docente. |
| **G02** | **Proceso de Requerimientos** | **HECHO (100% alcance documental)** | • `flujo_estados.puml` y `flujo_estados.svg`<br>• `exportacion_gestor/seguimiento_requisitos.csv`<br>• `historial_requisitos.md` (5 requisitos)<br>• `solicitudes_cambio/CC-01_stock_seguridad.md` (Aprobada)<br>• `solicitudes_cambio/CC-02_pedidos_encargo.md` (Rechazada)<br>• `informe_seguimiento.md` | **Implementación en código Java de CC-01** y ejecución de pruebas unitarias asociadas en Hito 3 *(declarado pendiente)*. |
| **G03** | **Análisis de Sistemas** | **HECHO (100%)** | • `SDD_v1.0.md` (IEEE 1016)<br>• Diagramas UML en `uml_fuentes/` y `uml_exportados/` (`casos_uso`, `clases`, `secuencia_pedido`, `entidad_relacion`)<br>• `casos_de_uso_detallados.md` (CU-01, CU-02, CU-03)<br>• `mockups/mockups_pantallas.md` y mockups SVG<br>• `tabla_utilidad_diagramas.md`<br>• `revision_SDD.md` | Traducir el diseño a código fuente en Spring Boot respetando la estructura de entidades y servicios modelados. |
| **G04** | **Dimensionamiento y Estimación** | **HECHO (100% alcance documental)** | • Libro `estimacion.xlsx` (6 pestañas dinámicas con fórmulas vivas: Alcance, NESMA, COSMIC, COCOMO, Escenarios, Comparacion)<br>• `registro_horas_reales.xlsx` (72.0 h reales)<br>• `memoria_calculo.md` con análisis de sensibilidad $\pm 20\%$ | **Confrontación final integral contra horas totales** tras concluir la construcción del software en el Hito 3 *(declarado pendiente)*. |
| **G05** | **Gestión de Configuración** | *Fuera de alcance Entrega 2* | No aplica para esta entrega; estructura base en repositorio local SVN. | Configuración formal de repositorio SVN, líneas base, tags y registro de revisiones de código en Hito 3. |
| **G06** | **Gestión de Riesgos** | *Fuera de alcance Entrega 2* | Herramienta PILAR disponible en `D:\2026_B\Cas\PilarBasic_2026.1`. | Proyecto PILAR formal, matriz Magerit de amenazas, salvaguardas y evaluación de impacto residual. |
| **G07** | **Pruebas Unitarias** | *Fuera de alcance Entrega 2* | Estructura en `01_Producto/src/` preparada. | Suite JUnit 5 + Mockito, reporte JaCoCo $\geq 80\%$ y documentación de defecto controlado. |
| **G08** | **Pruebas de Rendimiento** | *Fuera de alcance Entrega 2* | Apache JMeter 5.6.3 instalado en `D:\2026_B\Cas`. | Planes de prueba `.jmx`, medición de $p_{95} \leq 2\,\text{s}$ y tasa de error $\leq 1\%$ antes y después de optimización. |
| **G09** | **Gestión de la Calidad** | *Fuera de alcance Entrega 2* | ChromeDriver y Selenium planificados. | Suite de automatización Selenium en Chrome (portabilidad y usabilidad $\leq 6$ pasos). |

---

## 2. Síntesis ejecutiva de limitaciones y trabajo pendiente
1. **Ausencia de código en Entrega 2:** Este entregable es 100% documental, arquitectónico y de estimación. No se construyó código prematuro para evitar retrabajo antes de validar el diseño.
2. **Cambio CC-01:** La solicitud CC-01 (stock de seguridad) está plenamente aprobada y reflejada en la ERS v1.1 y en el SDD v1.0; su codificación y pruebas unitarias se abordarán en el Hito 3.
3. **Confrontación de horas:** Las 72.0 horas reales registradas hasta hoy cubren el 100% del esfuerzo de análisis y diseño (G01 a G04). La confrontación total del esfuerzo de desarrollo y pruebas se cerrará el 02-12-2026.
