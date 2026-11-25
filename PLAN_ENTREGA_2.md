# PLAN_ENTREGA_2.md — Segundo entregable, alcance G01 a G04

> Documento para Claude Code. Léelo completo y ejecuta por fases, en orden. Detente en los puntos **[HUMANO]**. Continúa a `PLAN_ENTREGA_1.md`. Producto: **sistema de pedidos e inventario para una librería**.

## 0. Contexto y alcance

- Hoy es **martes 24-11-2026**. El segundo entregable es **mañana, miércoles 25-11-2026**. Tercer entregable (final y sustentación): 2-12-2026.
- **Alcance decidido por el equipo para esta entrega: solo las guías G01, G02, G03 y G04.** Las guías G05 a G09 (SVN, riesgos, pruebas unitarias, JMeter, Selenium) **quedan fuera** de este plan y se atienden después.
- Esta entrega es **documental y de análisis**: no se construye el producto. El código se desarrolla más adelante a partir del diseño que se entregue ahora.
- Lo que sí exige el enunciado en estas cuatro guías, y que el plan cubre:
  - **G01:** ERS versionada, instrumentos de elicitación, cronograma, roles, comparación de herramientas y lista de revisión.
  - **G02:** gestor de requisitos, flujo de estados, historial de 5 requisitos, 2 solicitudes de cambio con análisis de impacto, informe de seguimiento.
  - **G03:** SDD, UML (casos de uso, clases, un diagrama de comportamiento), 3 casos de uso detallados, mockups, arquitectura y modelo de datos, tabla de utilidad y revisión del SDD.
  - **G04:** libro editable con NESMA, COSMIC, COCOMO, escenarios de 1 y 3 personas, sensibilidad ±20 % y comparación con horas reales.

### Una limitación que hay que declarar

La guía G02 pide **implementar al menos un cambio aprobado** y actualizar "ERS, diseño, código y pruebas", y la G04 pide **confrontar la estimación con las horas reales**. Como en esta entrega no hay código, el plan hace lo que sí es posible: análisis completo y aprobación de los cambios, y actualización de ERS y diseño. La **implementación en código y la repetición de pruebas** de CC-01 y la comparación final contra horas reales **se declaran pendientes** para la siguiente entrega. No las des por hechas.

## 1. Reglas para Claude Code

1. **No inventes evidencia.** No escribas resultados de elicitación, horas trabajadas ni datos de usuarios que no existan. Si falta información real, deja `[por completar]` o declara **usuario representado**.
2. **Cada documento** lleva encabezado con versión, fecha, autores y estado (borrador, revisado, aprobado).
3. **Cada requisito** tiene ID, descripción, fuente, prioridad y **criterio de aceptación observable**.
4. Las cifras de los RNF y las cantidades mínimas del enunciado son **exigencias académicas propuestas**; decláralo en la ERS.
5. Mantén **coherencia de nombres** (roles, procesos, RF, RNF, estados, entidades) entre ERS, SDD, UML, mockups, matriz de trazabilidad y estimación.
6. En G04 usa **fórmulas reales de Excel** (no valores pegados), parámetros en celdas separadas, con unidades y fuentes visibles.
7. No escribas código del producto. No instales ni configures SVN en esta entrega (G05 queda fuera).
8. Versiona los documentos con su encabezado (`v0.2`, `v1.0`…) y haz copias de respaldo de la carpeta del proyecto.
9. Declara en `00_Informe/Declaracion_IA_terceros_limitaciones.md` qué se generó con asistencia de IA y qué verificó el equipo.
10. Sin credenciales ni datos personales reales en ningún archivo.
11. Al terminar cada fase, lista los archivos creados y los pendientes.

## 2. Fase 0 — Auditoría de estado (30 min)

1. Inspecciona la carpeta del proyecto y compárala con `PLAN_ENTREGA_1.md`.
2. Genera `ESTADO_ENTREGA_2.md`: tabla `Guía | Qué existe | Qué falta | Estado (hecho/parcial/falta)` solo para G01–G04.
3. **Si hay observaciones del docente a la entrega 1, incorpóralas primero**: genera `ERS_v0.2` y regístralas como primer cambio documentado.
4. Revisa qué resultados reales de elicitación existen. Si aún no hay, decide: aplicarlos hoy o declarar usuario representado en `05_declaracion_usuario.md`.
5. Revisa la hoja de horas reales y verifica que tenga datos; completa las horas ya trabajadas (con datos reales aportados por el equipo).
6. Congela la **línea base de requisitos** (10 RF y 8 RNF, salvo cambios por observaciones).

## 3. Fase 1 — Cierre de G01 Requerimientos (~2 h)

### 1.1 ERS versionada

- Actualiza a `G01_Requerimientos/ERS_v1.0.md` (estructura IEEE 830 como referencia académica): propósito, alcance, contexto, interfaces, supuestos, restricciones, 10 RF, 8 RNF, apéndices.
- Incluye en la ERS: identificación del cliente, usuarios e interesados, y la **declaración de usuario representado** si aplica.
- Cada RF y RNF con ID, descripción, fuente, prioridad y criterio de aceptación.
- Indicadores medibles para rendimiento, seguridad, usabilidad e integridad (RNF-01 a RNF-08).
- Si ya se aplicaron las técnicas de elicitación, actualiza la columna **Fuente** con el hallazgo real (`H-01`, `H-02`…) que origina cada requisito. Si no, deja `Fuente: [pendiente de confirmar]`.

### 1.2 Elicitación

- Guarda en `elicitacion/` los instrumentos (guion de entrevista, cuestionario o ficha de observación) y los **resultados reales** (respuestas, notas, fecha, participantes o rol).
- Consolida `04_resultados.md` (tabla de hallazgos `ID | Fuente | Técnica | Hallazgo | Requisito derivado`).
- **[HUMANO]** Aportar las respuestas reales; Claude Code no las genera.

### 1.3 Conflictos, cronograma, roles y herramientas

- `conflictos_requisitos.md`: al menos 2 conflictos con descripción, requisitos involucrados, decisión y justificación (por ejemplo RNF-03 seguridad vs RNF-04 usabilidad; RF-06 rechazo estricto sin stock vs pedidos por encargo; RNF-04 rapidez vs validación completa).
- `cronograma.md`: actualizado hasta el 2-12-2026, con lo ya hecho, lo de hoy y lo pendiente (G05–G09 como etapas siguientes).
- `organigrama_roles.md`: los 4 roles (analista, desarrollador, responsable de configuración, evaluador de calidad) con responsable principal y suplente por guía; los nombres de personas los completa el equipo.
- `comparacion_herramientas.md`: **≥ 2 opciones por área** para las guías 1 y 2 (gestor de requisitos: REM, OSMRT, Gatherspace u otro) y 3 y 4 (modelado: PlantUML vs diagrams.net, mockups; estimación: Excel vs LibreOffice Calc), con criterios y elección justificada. Las áreas de G05 y G06 pueden quedar como borrador.
- `lista_revision_ERS.md`: revisión por requisito de **claridad, consistencia, completitud y verificabilidad**.

### 1.4 Aceptación de G01

Cada requisito tiene una condición observable de cumplimiento y se puede vincular con una prueba futura (columna de la matriz de trazabilidad).

## 4. Fase 2 — G02 Proceso de requerimientos (~2 h)

### 2.1 Gestor y flujo

- Configura el gestor elegido (o una **hoja de seguimiento** equivalente, justificando la equivalencia y **[HUMANO]** validándola con el docente). Exporta el contenido a `G02_Proceso_Requerimientos/exportacion_gestor/`.
- Diagrama del flujo: **registrado → analizado → aprobado o rechazado → implementado → verificado → cerrado** (`flujo_estados.puml` + exportación PNG/SVG).

### 2.2 Historial de al menos 5 requisitos

- Escoge 5 requisitos de G01 (por ejemplo RF-05, RF-06, RF-07, RF-09 y RNF-08).
- Para cada uno, `historial_requisitos.md` con cada transición: **fecha, responsable, evidencia**. Solo registra las transiciones que realmente ocurrieron (registrado, analizado, aprobado). **No marques "implementado" ni "verificado"** si no hay código ni pruebas; déjalos como pendientes.

### 2.3 Dos solicitudes de cambio (`solicitudes_cambio/`)

Cada una documentada con: motivo, impacto en **diseño, costo, plazo, riesgos y pruebas**, decisión, versión afectada.

- **CC-01 (a aprobar):** elegir una de estas, como ejemplo de regla de negocio que evoluciona:
  - **Stock de seguridad:** el sistema no permite vender el stock reservado como seguridad (afecta RF-06).
  - **Descuento por volumen:** reglas de descuento en el total del pedido (afecta RF-05).
- **CC-02:** otro cambio, que puede aprobarse o **rechazarse con sustento** (por ejemplo, aceptar pedidos por encargo sin stock, o agregar un rol de cliente que registre sus propios pedidos).
- Para CC-01 aprobado, **actualiza ahora ERS (nueva versión) y SDD**, y deja en el registro: *código y pruebas: pendiente para la siguiente entrega*. Sube la versión afectada de la ERS (por ejemplo `v1.1`).

### 2.4 Seguimiento

- `informe_seguimiento.md`: estado de los requisitos por etapa del flujo, cambios solicitados, aprobados y rechazados, y pendientes.
- Comparación breve de la herramienta elegida con una alternativa.

### 2.5 Aceptación de G02

Se reconstruye el recorrido de los 5 requisitos y el cambio aprobado tiene su análisis de impacto y su versión. La implementación en código queda **declarada como pendiente**.

## 5. Fase 3 — G03 Análisis de sistemas (~3 h)

### 3.1 SDD

`G03_Analisis_Sistemas/SDD_v1.0.md` (referencia IEEE 1016, sin declarar conformidad completa): interesados y preocupaciones, vistas (contexto, lógica, datos, interfaz), decisiones de diseño con su justificación y su vínculo a requisitos.

### 3.2 Diagramas (fuentes editables + exportación legible)

En `uml_fuentes/` (PlantUML o diagrams.net) y `uml_exportados/` (PNG o SVG):

- **Casos de uso:** actores Vendedor y Administrador; casos que cubren RF-01 a RF-10.
- **Clases:** `Usuario`, `Producto`, `Pedido`, `DetallePedido`, `IngresoMercaderia`, servicios de negocio (`PedidoService`, `InventarioService`, etc.).
- **Comportamiento (≥ 1, de un proceso crítico):** secuencia de *registrar y confirmar un pedido con descuento de stock*; opcionalmente, diagrama de estados del pedido (registrado → confirmado → entregado, ramas rechazado y anulado) y de actividad de reposición.

### 3.3 Casos de uso detallados

`casos_de_uso_detallados.md`, **3 casos** (uno por proceso): P1 registrar pedido, P2 confirmar o rechazar y entregar, P3 reponer inventario. Cada uno con actores, precondiciones, flujo principal, flujos alternativos, excepciones y poscondiciones, y los RF que cubre.

### 3.4 Arquitectura y datos

- Arquitectura por capas (presentación, servicio de negocio, persistencia) y decisión de que la lógica de negocio quede en un paquete propio (útil luego para medir cobertura).
- Modelo de datos con tablas y relaciones: `usuario`, `producto`, `pedido`, `detalle_pedido`, `ingreso_mercaderia`, con claves, tipos y restricciones (por ejemplo `stock ≥ 0`). Diagrama entidad-relación en PlantUML o diagrams.net.
- **Concurrencia:** documenta la decisión de diseño para que el stock nunca sea negativo (RNF-08): descuento atómico con bloqueo o versión optimista.
- Stack propuesto (Java, Spring Boot, base de datos con persistencia, etc.) como decisión de diseño; **[HUMANO]** pendiente de validación si se usa otra tecnología.

### 3.5 Mockups

En `mockups/` (fuente editable + exportación): login, catálogo con búsqueda y stock, registro de pedido, bandeja de pedidos del Administrador (confirmar, rechazar, entregar, anular), alta y edición de productos, ingreso de mercadería y reporte consolidado. Cada pantalla indica los RF que cubre.

### 3.6 Revisión y utilidad

- `tabla_utilidad_diagramas.md`: para qué sirve cada diagrama UML y qué pregunta responde.
- `revision_SDD.md`: criterios de la referencia adoptada con estado **cumplido / pendiente** y evidencia.

### 3.7 Trazabilidad

Actualiza `matriz_trazabilidad.xlsx`: RF/RNF → elemento de diseño (caso de uso, clase, tabla, pantalla). Las columnas de código y pruebas quedan pendientes.

### 3.8 Aceptación de G03

El diseño explica los tres procesos y sus elementos se pueden rastrear hacia los requisitos. Nombres coherentes entre reglas, clases, tablas y pantallas.

## 6. Fase 4 — G04 Dimensionamiento y estimación (~3 h)

Libro `G04_Dimensionamiento/estimacion.xlsx` con **pestañas separadas** y **fórmulas reales**. Mantén tamaño funcional, esfuerzo, duración y costo como **magnitudes distintas**.

### 4.1 Frontera y línea base

Pestaña `Alcance`: frontera del sistema (qué queda dentro y fuera) y la lista de requisitos de la línea base que se mide (incluye si CC-01 entra o no en la medición; decláralo).

### 4.2 Conteo NESMA

Pestaña `NESMA`: declara el **tipo de conteo** (indicativo, estimado o detallado) y justifícalo. Para el conteo detallado clasifica: archivos lógicos internos (ILF: productos, pedidos con detalle, usuarios, ingresos), archivos de interfaz externa (EIF, si hay alguno simulado), entradas (EI), salidas (EO) y consultas (EQ), con su complejidad y peso. Documenta las reglas y las hipótesis. Verifica los pesos contra la guía o la fuente NESMA antes de usarlos. Resultado en **puntos de función NESMA**.

### 4.3 Medición COSMIC

Pestaña `COSMIC`: lista los **procesos funcionales** y, por cada uno, sus movimientos de datos **Entrada, Salida, Lectura y Escritura**; cada movimiento suma 1 CFP. Mismo alcance que NESMA, pero **unidades separadas** (CFP vs puntos de función). Resultado en **CFP**.

### 4.4 COCOMO

Pestaña `COCOMO`: declara la **variante** (básico, intermedio u otra) y el modo (orgánico, semiacoplado, empotrado) con su justificación. Parámetros en celdas con su fuente.
- Si usas la forma básica: Esfuerzo (persona-mes) = a × KLOC^b y Duración (meses) = c × Esfuerzo^d. Verifica los coeficientes de cada modo en la fuente que cites.
- Si conviertes **puntos de función a líneas de código**, **justifica el factor** (indica su fuente; verifícala antes de citarla) y haz un **análisis de sensibilidad** del factor (por ejemplo con 3 valores).

### 4.5 Costo y plazo, escenarios de 1 y 3 personas

Pestaña `Escenarios`:
- Parámetros explícitos: **dedicación** (%), **horas por mes**, **tarifa en soles por hora** (indica la fuente o el supuesto; es un parámetro del equipo, no inventes una cifra como si fuera oficial), y **sobrecosto por coordinación** para 3 personas.
- Separa **esfuerzo** (persona-mes) de **duración** (meses). **No dividas automáticamente el plazo entre tres:** modela la coordinación y las dependencias explícitamente.
- Calcula costo en soles y plazo para 1 y para 3 personas.

### 4.6 Comparación, sensibilidad y horas reales

Pestaña `Comparacion`:
- Cuadro comparativo de NESMA, COSMIC y COCOMO (qué mide cada uno, resultado, limitaciones).
- **Limitaciones de calibración** (COCOMO no está calibrado a este equipo ni al stack; los factores de conversión son aproximados).
- **Sensibilidad ±20 %** sobre un parámetro relevante (por ejemplo tamaño en KLOC o tarifa), con tabla de resultados.
- **Confrontación con horas reales:** usa `registro_horas_reales.xlsx` (datos reales registrados hasta hoy). Como el producto aún no está construido, declara que la comparación es **parcial** y se completa al final.

### 4.7 Memoria de cálculo

`memoria_calculo.md`: explica hipótesis, método, fórmulas, pasos y conclusiones. El docente debe poder recalcular. Nota del enunciado: no se asigna fórmula al término "wine"; no inventes una.

### 4.8 Aceptación de G04

El docente puede recalcular los valores y reconoce tamaño funcional, esfuerzo, duración y costo como magnitudes distintas.

## 7. Fase 5 — Integración y paquete (~1.5 h)

1. **Matriz de trazabilidad** hasta diseño: RF/RNF → diseño → (código, pruebas: pendiente).
2. **Registro de defectos:** plantilla vacía y definiciones de severidad (aún no hay pruebas).
3. **Manifiesto de evidencias:** archivo, guía, fecha, versión del documento, estado.
4. **Fichas de herramienta** para lo realmente usado (gestor de requisitos, PlantUML/diagrams.net, mockups, Excel/Calc): versión exacta, finalidad, instalación, procedencia, licencia, configuración, ejecución, archivos generados.
5. **Informe actualizado:** regenera el informe DOCX (`00_Informe/Informe_Entrega2_G01-G04.docx`, A4, español) con la estructura por guía: **objetivo, procedimiento realizado, resultados obtenidos, análisis y conclusiones**, más herramienta y versión, ubicación de evidencias, requisito vinculado y limitaciones. Para G05–G09 incluye solo una línea de estado: *"Fuera del alcance de esta entrega; se desarrollará en la siguiente etapa"*.
6. **Avance honesto** (`00_Informe/avance_entrega2.md`): tabla por guía con estado real (hecho, parcial, pendiente), evidencia disponible y qué falta para el 2-12 (incluye la implementación de CC-01 y la comparación final con horas reales).
7. Declaración de IA, terceros y limitaciones.

## 8. Fase 6 — Verificación y entrega (miércoles 25, mañana)

- **Coherencia:** barrido de nombres de roles, procesos, RF, RNF, estados y entidades en todos los documentos.
- **Completitud:** cada RF/RNF con los cinco campos; los 3 casos de uso con sus seis secciones; los 5 historiales; las 2 solicitudes con su análisis de impacto; el libro de G04 con todas las pestañas.
- **Libro G04:** abre y recalcula las fórmulas; confirma que no haya celdas con errores y que no haya valores pegados donde debía haber fórmulas.
- **Archivos:** los diagramas tienen fuente editable y exportación; el informe DOCX se abre correctamente (convertir a PDF/imagen y revisar tablas y numeración).
- Actualiza el manifiesto con los archivos finales.
- **[HUMANO]** Entregar y registrar las observaciones del docente en `observaciones_docente_entrega2.md`.

### Preguntas para el docente (enviar hoy)

1. ¿Confirma que el segundo entregable cubre solo G01 a G04? ¿Qué formato y hora de entrega espera?
2. ¿Acepta una hoja de seguimiento como equivalente al gestor de requisitos (REM, OSMRT, Gatherspace)?
3. Como aún no hay código, ¿acepta que la implementación de CC-01 y la comparación final contra horas reales se entreguen en la siguiente etapa?
4. ¿Qué tipo de conteo NESMA espera (indicativo, estimado o detallado)?
5. ¿Hay observaciones a la entrega 1 que debamos incorporar?

## 9. Cronograma de hoy y mañana

| Bloque | Trabajo | Paralelizable con |
|---|---|---|
| 1 | Fase 0 auditoría y línea base; enviar preguntas al docente | — |
| 2 | Fase 1 (G01 cierre) | Fase 3 (diagramas), plantilla de G04 |
| 3 | Fase 2 (G02: flujo, historial, CC-01 y CC-02) | Fase 3 |
| 4 | Fase 3 (G03: SDD, UML, casos de uso, modelo de datos, mockups) | Fase 4 |
| 5 | Fase 4 (G04: NESMA, COSMIC, COCOMO, escenarios, sensibilidad) | Fase 3 |
| 6 | Fase 5 (integración, informe DOCX, avance honesto) | — |
| 7 (mañana) | Fase 6 (verificación y entrega) | — |

G03 y G04 dependen de que los requisitos estén congelados; hacer primero el bloque 1 y el 2.

## 10. Riesgos y mitigación

| Riesgo | Mitigación |
|---|---|
| Falta de resultados reales de elicitación | Declarar usuario representado; no inventar respuestas |
| G02 pide implementar un cambio y aún no hay código | Aprobar y analizar CC-01, actualizar ERS y SDD, declarar implementación y pruebas pendientes |
| Estimación sin horas reales suficientes | Usar las horas registradas hasta hoy, declarar comparación parcial |
| Tarifa en soles sin fuente | Tratarla como parámetro del equipo, con supuesto declarado y sensibilidad ±20 % |
| Incoherencia entre documentos | Barrido de nombres en la Fase 6 |
| Tiempo corto | Priorizar G01 y G03 (base de todo), luego G02 y G04; lo que no alcance se marca "pendiente con fecha" |
| Mezclar NESMA y COSMIC | Pestañas y unidades separadas |

## 11. Definición de terminado

El hito está terminado cuando: G01 a G04 tienen su carpeta con evidencia real; la ERS está versionada y revisada; el flujo, el historial de 5 requisitos y las 2 solicitudes de cambio están documentados con la implementación declarada como pendiente; el SDD, los diagramas, los 3 casos de uso y los mockups explican los tres procesos y son rastreables a los requisitos; el libro de G04 recalcula sin errores y distingue tamaño, esfuerzo, duración y costo; y el equipo puede explicar qué se hizo y qué falta.
