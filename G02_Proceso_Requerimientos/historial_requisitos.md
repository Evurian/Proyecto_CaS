# Historial de ciclo de vida de requisitos (Muestra de 5 requisitos)

| Campo | Valor |
|---|---|
| Versión | v1.0 |
| Fecha | 2026-11-24 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | aprobado |

Conforme a la guía G02, se documenta la trayectoria completa de transiciones de estado para cinco requisitos representativos del sistema (RF-05, RF-06, RF-07, RF-09 y RNF-08).

> **Declaración de fidelidad técnica (Regla 1):** Solo se registran las transiciones efectivamente ocurridas hasta la fecha (`registrado`, `analizado`, `aprobado`). Las transiciones a `implementado` y `verificado` se declaran **formalmente pendientes para el Hito 3** debido a que en el presente entregable no se construye código ejecutable ni se ejecutan suites de pruebas.

---

## 1. Registro detallado de transiciones

| Requisito | Estado anterior | Estado nuevo | Fecha | Responsable | Justificación / Evidencia |
|---|---|---|---|---|---|
| **RF-05** (Registro de pedido) | — | `registrado` | 2026-11-10 | Salas Aguilar Juan Victor | ERS v0.1 inicial; formulación preliminar del proceso P1. |
| **RF-05** | `registrado` | `analizado` | 2026-11-15 | Quispe Marca Edysson Darwin | Análisis de interfaz y cálculo aritmético en `lista_revision_ERS.md`. |
| **RF-05** | `analizado` | `aprobado` | 2026-11-24 | Quispe Huaman Rodrigo Ferdinand | Aprobación formal en Línea Base v1.0 (`ERS_v1.0.md`). |
| **RF-05** | `aprobado` | `implementado` | *Pendiente* | *Por asignar* | *Pendiente Hito 3: Codificación de `PedidoService.java`.* |
| **RF-05** | `implementado` | `verificado` | *Pendiente* | *Por asignar* | *Pendiente Hito 3: Suite de pruebas unitarias JUnit 5.* |
| **RF-06** (Regla de stock) | — | `registrado` | 2026-11-10 | Salas Aguilar Juan Victor | ERS v0.1 inicial; restricción estricta de no vender sin stock. |
| **RF-06** | `registrado` | `analizado` | 2026-11-15 | Quispe Huaman Rodrigo Ferdinand | Análisis del conflicto C-02 y preparación para cambio evolutivo. |
| **RF-06** | `analizado` | `aprobado` | 2026-11-24 | Salas Aguilar Juan Victor | Aprobación en Línea Base v1.0; posterior evolución a v1.1 por CC-01. |
| **RF-06** | `aprobado` | `implementado` | *Pendiente* | *Por asignar* | *Pendiente Hito 3: Lógica de validación con stock de seguridad.* |
| **RF-06** | `implementado` | `verificado` | *Pendiente* | *Por asignar* | *Pendiente Hito 3: Casos de prueba de frontera en JUnit 5.* |
| **RF-07** (Confirmar pedido) | — | `registrado` | 2026-11-10 | Quispe Huaman Rodrigo Ferdinand | ERS v0.1 inicial; definición del proceso P2 y rol Administrador. |
| **RF-07** | `registrado` | `analizado` | 2026-11-15 | Quispe Marca Edysson Darwin | Especificación de obligatoriedad de motivo de rechazo en ERS. |
| **RF-07** | `analizado` | `aprobado` | 2026-11-24 | Quispe Huaman Rodrigo Ferdinand | Aprobación en Línea Base v1.0 (`ERS_v1.0.md`). |
| **RF-07** | `aprobado` | `implementado` | *Pendiente* | *Por asignar* | *Pendiente Hito 3: Método transaccional `@Transactional confirmarPedido`.* |
| **RF-07** | `implementado` | `verificado` | *Pendiente* | *Por asignar* | *Pendiente Hito 3: Pruebas con Mockito simulando stock.* |
| **RF-09** (Ingreso mercadería) | — | `registrado` | 2026-11-10 | Quispe Marca Edysson Darwin | ERS v0.1 inicial; definición del proceso P3 de reposición. |
| **RF-09** | `registrado` | `analizado` | 2026-11-15 | Salas Aguilar Juan Victor | Definición de campos requeridos (proveedor, costo, cantidad). |
| **RF-09** | `analizado` | `aprobado` | 2026-11-24 | Quispe Marca Edysson Darwin | Aprobación en Línea Base v1.0 (`ERS_v1.0.md`). |
| **RF-09** | `aprobado` | `implementado` | *Pendiente* | *Por asignar* | *Pendiente Hito 3: Servicio de reposición e incremento de stock.* |
| **RF-09** | `implementado` | `verificado` | *Pendiente* | *Por asignar* | *Pendiente Hito 3: Prueba de persistencia y consistencia en BD.* |
| **RNF-08** (Integridad concurrente)| — | `registrado` | 2026-11-10 | Quispe Huaman Rodrigo Ferdinand | ERS v0.1 inicial; identificación de riesgo de concurrencia. |
| **RNF-08** | `registrado` | `analizado` | 2026-11-15 | Salas Aguilar Juan Victor | Resolución del conflicto C-04: actualización atómica a nivel BD. |
| **RNF-08** | `analizado` | `aprobado` | 2026-11-24 | Quispe Huaman Rodrigo Ferdinand | Aprobación en Línea Base v1.0 (`ERS_v1.0.md`). |
| **RNF-08** | `aprobado` | `implementado` | *Pendiente* | *Por asignar* | *Pendiente Hito 3: Bloqueo pesimista o cláusula condicional SQL.* |
| **RNF-08** | `implementado` | `verificado` | *Pendiente* | *Por asignar* | *Pendiente Hito 3: Test multi-hilo en JUnit 5 y JMeter.* |
