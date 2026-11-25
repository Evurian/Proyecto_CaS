# Conflictos entre requisitos y su resolución

| Campo | Valor |
|---|---|
| Versión | v0.1 |
| Fecha | 2026-11-10 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | borrador |

## C-01 — Seguridad estricta vs. usabilidad

- **Requisitos involucrados:** RNF-03, RNF-04, RF-01
- **Descripción:** Exigir autenticación fuerte (contraseñas largas, cierre de sesión corto) agrega pasos y fricción, lo que dificulta cumplir «≤ 6 pasos / ≤ 3 min» al registrar un pedido.
- **Decisión:** El inicio de sesión no cuenta dentro de los 6 pasos del pedido; la sesión se mantiene durante la jornada y se cierra por inactividad prolongada. La restricción por rol (RNF-03) no se relaja.
- **Justificación:** Mantiene el 100 % de denegaciones sin añadir pasos al flujo de venta.

## C-02 — Rechazo estricto sin stock vs. pedidos por encargo

- **Requisitos involucrados:** RF-06, RF-05, RF-07
- **Descripción:** RF-06 rechaza cualquier pedido que exceda el stock, pero una librería suele recibir encargos de títulos agotados que llegarán con reposición.
- **Decisión:** Decisión provisional: en v0.1 los encargos quedan FUERA de alcance y RF-06 se aplica de forma estricta. Si la elicitación demuestra que son necesarios, se tratará como solicitud de cambio en G02.
- **Justificación:** Evita inflar el alcance y mantiene RF-06 verificable y reservada para CC-01. Pendiente de confirmar con el administrador.

## C-03 — Rapidez al registrar vs. validación completa

- **Requisitos involucrados:** RNF-04, RNF-01, RF-06, RF-05
- **Descripción:** Validar stock y recalcular precios por cada ítem consume tiempo y pasos; la rapidez perseguida por RNF-04 podría sacrificarse.
- **Decisión:** Se valida cada ítem al agregarlo (retroalimentación inmediata) y el total se recalcula en el servidor al guardar; no se piden confirmaciones adicionales. La revalidación pesada ocurre solo al confirmar (RF-07).
- **Justificación:** La validación es de una consulta por ítem, compatible con p95 ≤ 2 s.

## C-04 — Integridad bajo concurrencia vs. rendimiento

- **Requisitos involucrados:** RNF-08, RNF-01
- **Descripción:** Bloquear el stock para impedir valores negativos con pedidos simultáneos puede aumentar los tiempos de respuesta.
- **Decisión:** La actualización de stock será atómica sobre el producto afectado (descuento condicional en una sola operación) y no se bloquearán otros productos. Si hay choque, prevalece RNF-08.
- **Justificación:** La integridad del dato tiene prioridad sobre la latencia; se medirá en G08.

