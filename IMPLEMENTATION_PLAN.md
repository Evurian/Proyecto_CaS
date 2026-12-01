# Implementación y evidencias del Hito 3

Entrega académica del 2 de diciembre de 2026. El enunciado oficial consta de 10 páginas. Rige la evaluación y la ERS v1.0 con v1.1 determina los 10 RF y 8 RNF del producto.

| Fase | Dependencias, requisitos y actividades | Aceptación y evidencias | Estado, pruebas y SVN |
|---|---|---|---|
| 0. Línea base y configuración | Lectura integral del enunciado, G01–G05. Registrar la separación Next/Spring y preparar SVN antes del código. | Inventario, política, importación, checkout y línea base verificable. | Enunciado revisado. SVN r1 estructura, r2 importación. Checkout y update comprobados antes del código. |
| 1. Persistencia y seguridad | Fase 0. API y cinco entidades. H2 archivo, datos de evaluación, roles, sesiones, BCrypt, CSRF y 403. RF-01/02, RNF-03/05. | Arranque reproducible, login/logout y comprobación tras reinicio. | Implementado r3–r4. API y sesión comprobadas. Reinicio con muestra íntegra en r6. |
| 2. Catálogo, pedidos e ingresos | Fase 1. RF-03 a RF-09, CC-01, P1–P3 y RNF-08. CRUD, stock, estados y bloqueo transaccional. | Probar 10/3/7, 8 rechazado, rollback, confirmación repetida y restitución. | Implementado r4. JUnit, pruebas H2 y Selenium ejecutados. Optimización de lectura por lote en r6. |
| 3. Reporte e interfaz | Fases 1–2. RF-10, RNF-04/07. V-01 a V-07 responsive con Next.js y API real. | Cuadre por rango/producto/estado, teclado, Chrome, tres productos en seis pasos y ensayo humano ≤3 min. | Implementado r5/r11. Regresión r11 11/11. El handler del hook escaneó el CSS con una invocación PostToolUse de prueba. El despacho automático no quedó observado. Ensayo con vendedor nuevo pendiente. |
| 4. Pruebas y riesgos | Fases 1–3. G06–G09 y RNF-01/02/06/08. Preparar herramientas y casos desde la base. | ≥5 activos y ≥8 escenarios, 2 controles con pruebas, 15 unitarias sobre 3 clases, ≥80 % de líneas, defecto controlado, cuatro perfiles JMeter y regresión de ≥8 casos Selenium. | r12, 21 unitarias y 7 de integración aprobadas, 155/172 líneas de servicios. PU-09 detectó el defecto temporal. r11, 11 Selenium aprobadas. RNF-08, una confirmación y nueve conflictos esperados. Cuatro perfiles JMeter r6 y ensayo ERS completados con cero errores de transacción. Análisis nativo PILAR incompleto. |
| 5. Entrega | Fases 0–4. Reconstrucción desde SVN, trazabilidad, G04, manuales, API, informe, manifiesto y dictamen. | Etiqueta v1.0.0, dump verificable, 8 revisiones sustantivas, informe editable y PDF, paquete reproducible. | r13 evidencias Java, Chrome y persistencia. r14 cuatro perfiles y concurrencia. r15 procedimientos de entrega. r16 consolidación ERS, informe y trazabilidad. r17 etiqueta v1.0.0. La [verificación del respaldo](G05_Gestion_Configuracion/evidencias/verificacion_respaldo.json) se emite después de etiquetar. Dictamen apto con observaciones para evaluación local. |

## Exigencias y referencias del enunciado

| Referencia | Exigencia que debe quedar demostrada |
|---|---|
| §§1–5, pp. 1–3 | Mismo producto para nueve guías. Mínimo 10 RF, 5 RNF, 2 roles y 3 procesos. Elicitación y alcance aprobado. Fichas con versión exacta y dos alternativas por área G01–G06. El proyecto conserva los ocho RNF de su ERS. |
| §§6–7, pp. 3–4 | ERS revisada y versionada. Gestor con cinco historiales y dos cambios. Código, revisión y regresión de CC-01. SDD, tres CU, UML editable/exportado y mockups. NESMA, COSMIC, COCOMO, escenarios 1 y 3, sensibilidad ±20 %, horas reales disponibles. |
| §8, p. 5 | SVN obligatorio con ≥8 revisiones, rama, integración, conflicto, recuperación, tag y respaldo. MAGERIT con PILAR o alternativa validada, dos controles implantados, residual previsto y comparación RMAT/PILAR. |
| §9, p. 6 | Catálogo de ≥15 pruebas en ≥3 componentes, cobertura de líneas, fallo controlado real y ejecución posterior. |
| §10, p. 7 | JMeter con carga 10/5 min, rampa 30 s, estrés 10/25/50 × 3 min, pico 10→50→10 y estabilidad 10/15 min. Agregar ensayo ERS de 10 min y concurrencia. Registrar entorno, errores, p95, rendimiento, CPU/memoria y antes/después. Selenium ≥8 casos, tres procesos y dictamen. |
| §§11–13, pp. 8–10 | Informe con nueve secciones y anexos, producto y datos ejecutables, manuales, documentación de cambios/defectos/evidencias con fecha y versión, defensa de 20 min. |

## Validaciones y dependencias externas

- El enunciado p. 1 indica cuatro alumnos. El equipo histórico documenta tres. Registrar la confirmación del docente cuando exista, sin atribuir actividades a otras personas.
- La rúbrica y el ejemplo de trazabilidad aparecen truncados en las pp. 8–9. Faltan los adjuntos con cuestionarios de las guías y las respuestas del docente sobre la equivalencia del gestor.
- PILAR Basic 2026.1.1 instalado desde el fabricante con firma verificada. Se guardó el modelo, se exportó la valoración y se evaluaron el riesgo potencial y el residual recomendado. La licencia de evaluación deshabilitó las exportaciones de riesgo. [Proyecto, capturas y límites](G06_Gestion_Riesgos/proyecto_PILAR/Estado_proyecto.md)
- Documentar las horas humanas posteriores solo con datos aportados por el equipo.

## Mejora posterior a la etiqueta v1.0.0

Inicio se añadió al menú de ambos roles como primera vista tras iniciar sesión. La API calcula series diarias, estados y pedidos recientes. En Administración añade ventas y alertas de inventario. Se verificaron 30 pruebas Java y 12 Selenium, incluida la navegación del gráfico con teclado y el período de 30 días a 390 px. Las evidencias históricas de la entrega r17 se conservan en su etiqueta.

La marca PNG suministrada por el equipo y el nombre «Pliego.» en Georgia se muestran juntos en el acceso y en el menú lateral. La compilación de Next.js y la revisión en Chrome comprobaron la presentación en escritorio y móvil. El enlace de la marca en el menú conduce a Inicio.

## Corte de publicación

| Actividad | Resultado y evidencia |
|---|---|
| Lote de demostración, r21 | Spring genera 40 productos, 30 pedidos y 26 ingresos en una base nueva. El lote añade 24 de cada tipo a una base anterior en una transacción y se aplica una vez. |
| Regresión Java r21 | 31 pruebas aprobadas y 91,54 % de cobertura de líneas de servicios. [XML de Surefire y JaCoCo](G07_Pruebas_Unitarias/reportes_ejecucion/r21) |
| Regresión web r21 | 12 casos aprobados en Chrome 158. Diez mediciones automatizadas de cinco acciones, media de 2,603 s. RNF-04 sigue parcial. [Resultados, mediciones y capturas](G09_Gestion_Calidad/reportes_y_capturas/r21) |
| Control de riesgos | La matriz conserva siete activos y once escenarios con tratamientos verificados. En PILAR se modelaron ocho activos, se constataron once pares propios de la biblioteca y se calculó riesgo potencial y residual recomendado. [Ejecución nativa](G06_Gestion_Riesgos/proyecto_PILAR/Estado_proyecto.md) |
| Documentación y respaldo | [Informe LaTeX y paquete Overleaf](00_Informe/Informe_Final_Pliego_Overleaf.zip), [manifiesto](MANIFIESTO_HITO3.md) y [verificación del respaldo entrega-final](G05_Gestion_Configuracion/evidencias/verificacion_respaldo-entrega-final.json). El equipo incorporará el PDF exportado desde Overleaf. |
