# Solicitud de Cambio CC-02 — Admisión de Pedidos por Encargo sin Stock

| Campo | Valor |
|---|---|
| Identificador | **CC-02** |
| Fecha de solicitud | 2026-11-23 |
| Solicitante | Vendedor (Usuario representado) |
| Responsable de análisis | Salas Aguilar Juan Victor / Quispe Marca Edysson Darwin |
| Requisitos afectados | **RF-05**, **RF-06**, **RF-07**, **RNF-08**, Procesos P1 y P2 |
| Estado / Decisión | **RECHAZADO CON SUSTENTO** |
| Versión de ERS resultante | Mantiene **v1.1** (sin alteración) |

---

## 1. Descripción y motivo del cambio
El rol Vendedor solicita permitir que, cuando un libro no cuente con stock disponible en tienda ($stock = 0$), el sistema permita de todos modos registrar el pedido bajo la modalidad de **"Pedido por Encargo"**, manteniéndolo en espera hasta que llegue un lote de reposición de la editorial o distribuidora.

---

## 2. Análisis de impacto multidimensional

| Dimensión | Impacto evaluado | Severidad / Magnitud |
|---|---|---|
| **Impacto en Diseño (G03)** | Requiere reestructurar profundamente el modelo de datos relacional: incorporar una nueva entidad `PedidoEncargo`, crear estados intermedios en el pedido (`pendiente_reposicion`, `asignado`), modificar la máquina de estados del pedido y programar un algoritmo de asignación automática de stock entrante por FIFO al ingresar mercadería (RF-09). | **Crítico** (afecta el núcleo de persistencia y procesos centrales). |
| **Impacto en Costo / Esfuerzo (G04)** | Incremento estimado en **+22,0 horas-persona** de desarrollo, pruebas y refactorización del modelo. | **Inasumible** para el tiempo restante. |
| **Impacto en Plazo** | Supera la capacidad de entrega del equipo antes del 02-12-2026; generaría un retraso estimado de al menos 4 días hábiles, arriesgando la entrega final. | **Inaceptable**. |
| **Impacto en Riesgos (G06)** | Introduce alta probabilidad de fallas de concurrencia y carreras críticas al intentar asignar stock de un lote recibido simultáneamente a pedidos en mostrador y pedidos por encargo; eleva el riesgo de stock negativo violando **RNF-08**. Además, no se cuenta con clientes reales para validar la política de devoluciones o pagos adelantados de encargos. | **Muy Alto**. |
| **Impacto en Pruebas (G07/G09)** | Exigiría diseñar suites complejas de pruebas de integración asíncrona y orquestación de eventos. | **Alto**. |

---

## 3. Resolución del Comité de Control de Cambios (CCB)
- **Decisión:** **RECHAZADO CON SUSTENTO TÉCNICO Y DE GESTIÓN**.
- **Justificación:**
  1. **Principio de contención del alcance:** La admisión de pedidos por encargo desvirtúa la frontera funcional congelada en la ERS y en el informe de alcance validado con el docente en el Hito 1 (Conflicto C-02).
  2. **Viabilidad temporal:** El plazo improrrogable del curso finaliza el 02-12-2026. Priorizar un flujo complejo de pedidos diferidos comprometería la calidad de las pruebas unitarias (G07), rendimiento (G08) y automatización Selenium (G09).
  3. **Disposición final:** Se archiva la solicitud CC-02 como una iniciativa de mejora funcional para ser considerada en una futura versión mayor (v2.0) posterior al cierre del curso académico.
