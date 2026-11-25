# Solicitud de Cambio CC-01 — Reserva de Stock de Seguridad No Vendible

| Campo | Valor |
|---|---|
| Identificador | **CC-01** |
| Fecha de solicitud | 2026-11-23 |
| Solicitante | Administrador (Usuario representado) / Equipo de Calidad |
| Responsable de análisis | Quispe Huaman Rodrigo Ferdinand |
| Requisitos afectados | **RF-06**, **RNF-08** |
| Estado / Decisión | **APROBADO** |
| Versión de ERS resultante | **v1.1** |

---

## 1. Descripción y motivo del cambio
En la línea base v1.0, el requisito RF-06 permitía la venta de un producto mientras su stock físico fuera mayor que cero ($stock > 0$). Sin embargo, en la operación comercial cotidiana de la librería, cuando un producto llega a su umbral de *stock mínimo*, vender las últimas unidades en mostrador genera desabastecimiento físico total antes de que el proveedor entregue el nuevo lote de reposición.
Se solicita modificar la regla de disponibilidad para que el sistema considere como **stock vendible** únicamente el remanente por encima del stock de seguridad:
$$\text{Stock Vendible} = \max(0, \text{Stock Físico} - \text{Stock Mínimo})$$

---

## 2. Análisis de impacto multidimensional

| Dimensión | Impacto evaluado | Severidad / Magnitud |
|---|---|---|
| **Impacto en Diseño (G03)** | Modificación de la firma y lógica del método `validarDisponibilidad(productoId, cantidad)` en la interfaz y servicio `InventarioService`. Se actualiza el diagrama de secuencia de confirmación de pedido y la vista de catálogo para mostrar claramente "Stock disponible para venta" frente a "Stock en almacén". | **Bajo** (cambio localizado en la capa de servicio de dominio). |
| **Impacto en Costo / Esfuerzo (G04)** | Se estima un esfuerzo adicional de **4,5 horas-persona** (0,5 h análisis y diseño, 2,0 h codificación de servicio, 2,0 h elaboración de pruebas unitarias). | **Muy bajo** (completamente absorbible por el equipo). |
| **Impacto en Plazo** | No altera la fecha de entrega final fijada para el 02-12-2026 (+0 días). | **Nulo**. |
| **Impacto en Riesgos (G06)** | Si el Administrador fija un stock mínimo excesivamente alto por error, se podrían bloquear ventas legítimas. Mitigación: incluir validación que impida que el stock mínimo supere el 50% de la capacidad estándar del ítem y permitir su edición inmediata con rol Administrador. | **Controlable**. |
| **Impacto en Pruebas (G07/G08)** | Se deberán agregar tres nuevos casos de prueba unitaria en JUnit 5: (1) Cantidad solicitada menor al stock vendible [Aceptado], (2) Cantidad solicitada mayor al stock vendible pero menor al stock físico total [Bloqueado por stock de seguridad], (3) Stock físico menor o igual al stock mínimo [Disponibilidad cero]. | **Bajo**. |

---

## 3. Resolución del Comité de Control de Cambios (CCB)
- **Decisión:** **APROBADO**.
- **Justificación:** El cambio refuerza la integridad del inventario, reduce reclamos por quiebre de stock y aporta mayor realismo comercial al sistema sin desviar el alcance ni el cronograma.
- **Acciones ejecutadas en Entrega 2:**
  - Actualización de la ERS a la versión **v1.1** (`G01_Requerimientos/ERS_v1.1.md`).
  - Actualización de las especificaciones de diseño en el SDD v1.0 y diagrama de secuencia en G03.
- **Declaración de limitaciones (Regla de entrega):** La **implementación en código Java** y la **ejecución de las pruebas unitarias automatizadas** asociadas a CC-01 se declaran formalmente como **pendientes para la entrega final (Hito 3 - 02-12-2026)**, dado que el alcance de la presente entrega es estrictamente documental y arquitectónico.
