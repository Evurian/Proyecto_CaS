# Especificación Detallada de Casos de Uso (G03)

| Campo | Valor |
|---|---|
| Versión | v1.0 |
| Fecha | 2026-11-24 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | aprobado |

Conforme a las directrices de la guía G03, se detallan exhaustivamente los tres casos de uso representativos de los procesos medulares del negocio: **CU-01 (Proceso P1)**, **CU-02 (Proceso P2)** y **CU-03 (Proceso P3)**.

---

## Caso de Uso 1: CU-01 Registrar Pedido (Proceso P1)

- **Actores:** Vendedor (iniciador), Administrador (puede ejecutarlo subsidiariamente).
- **Requisitos cubiertos:** RF-04, RF-05, RF-06 (v1.1 - CC-01), RNF-01, RNF-04.
- **Precondiciones:**
  1. El usuario ha iniciado sesión exitosamente con credenciales válidas (RF-01).
  2. Existen productos activos dados de alta en el catálogo.

### Flujo Principal (Camino Básico):
1. El Vendedor accede a la pantalla de "Nuevo Pedido".
2. El Vendedor busca un producto por título, autor o ISBN (RF-04).
3. El sistema muestra los productos coincidentes con su precio y **stock vendible** disponible actual ($stock\_vendible = stock\_f\text{í}sico - stock\_m\text{í}nimo$).
4. El Vendedor ingresa la cantidad deseada y hace clic en "Agregar al Pedido".
5. El sistema valida que la cantidad solicitada sea $\leq stock\_vendible$ (RF-06).
6. El sistema agrega la línea al detalle del pedido, calcula el subtotal y actualiza el total acumulado en pantalla (RF-05).
7. El Vendedor repite los pasos 2 a 6 para los demás productos solicitados por el cliente.
8. El Vendedor hace clic en "Guardar y Registrar Pedido".
9. El sistema valida nuevamente las disponibilidades de cada línea, genera un identificador único numérico, guarda el pedido en estado `REGISTRADO` y muestra mensaje de éxito con el resumen del pedido.

### Flujos Alternativos:
- **FA-1 (Modificar o eliminar ítem del pedido en borrador):** En el paso 6, el vendedor puede modificar la cantidad de una línea o eliminarla. El sistema recalcula inmediatamente subtotales y total general.

### Flujos de Excepción:
- **FE-1 (Cantidad solicitada excede stock vendible):** En el paso 5, si la cantidad ingresada supera el stock vendible disponible, el sistema no añade el ítem, resalta el campo en rojo y muestra el mensaje: *"Cantidad excede el stock vendible disponible (Disponible: X unidades)"*. El Vendedor puede ajustar la cantidad.
- **FE-2 (Pedido sin ítems):** En el paso 8, si el pedido no contiene líneas, el botón de guardado permanece deshabilitado o muestra la advertencia: *"Debe agregar al menos un producto al pedido"*.

### Poscondiciones:
- El pedido queda registrado en la base de datos en estado `REGISTRADO` con su monto total calculado.
- No se realiza descuento físico de inventario en este paso (el descuento formal ocurre en la confirmación).

---

## Caso de Uso 2: CU-02 Confirmar o Rechazar Pedido y Registrar Entrega (Proceso P2)

- **Actores:** Administrador (rol obligatorio, RF-02).
- **Requisitos cubiertos:** RF-06, RF-07, RF-08, RNF-08.
- **Precondiciones:**
  1. El Administrador ha iniciado sesión con rol de Administrador.
  2. Existe al menos un pedido en estado `REGISTRADO` o `CONFIRMADO` en el sistema.

### Flujo Principal A (Confirmación de Pedido):
1. El Administrador accede a la "Bandeja de Gestión de Pedidos".
2. El sistema lista los pedidos registrados con fecha, vendedor, cantidad de ítems y total.
3. El Administrador selecciona un pedido `REGISTRADO` y pulsa "Confirmar Pedido".
4. El sistema inicia una transacción de base de datos con bloqueo atómico sobre los productos involucrados (RNF-08).
5. El sistema verifica que las cantidades sigan siendo $\leq stock\_vendible$.
6. El sistema descuenta las cantidades del `stock_fisico` de cada producto.
7. El sistema actualiza el estado del pedido a `CONFIRMADO`, asocia el identificador del administrador y fecha de confirmación, y confirma la transacción.
8. El sistema muestra mensaje de confirmación y actualiza el badge a `CONFIRMADO`.

### Flujo Principal B (Registro de Entrega):
1. El cliente acude a recoger los productos del pedido confirmado.
2. El Administrador ubica el pedido `CONFIRMADO` y pulsa "Registrar Entrega".
3. El sistema cambia el estado a `ENTREGADO` (estado final terminal). El stock ya fue descontado previamente; no se altera el inventario.

### Flujos Alternativos:
- **FA-1 (Rechazo de Pedido Registrado):** En el paso 3 del flujo A, el Administrador pulsa "Rechazar Pedido". El sistema despliega un diálogo modal exigiendo el motivo de rechazo (RF-07). El Administrador digita el motivo (ej. "Cliente canceló solicitud en mostrador") y confirma. El pedido pasa a `RECHAZADO` y el stock permanece intacto.
- **FA-2 (Anulación de Pedido Confirmado):** Si un pedido en estado `CONFIRMADO` no es retirado o es cancelado antes de la entrega, el Administrador pulsa "Anular Pedido". El sistema abre una transacción, restituye el stock físico de cada ítem del pedido, marca el estado en `ANULADO` y registra la anulación (RF-08).

### Flujos de Excepción:
- **FE-1 (Quiebre de stock por concurrencia durante confirmación):** En el paso 5 del flujo A, si otro pedido concurrente agotó el stock antes de esta confirmación, la transacción se revierte (`rollback`), el pedido se mantiene en `REGISTRADO` y el sistema alerta: *"No se puede confirmar: Stock insuficiente para el producto [Título] debido a una venta simultánea"*.
- **FE-2 (Intento de rechazo sin motivo):** En el FA-1, si el Administrador deja el motivo en blanco, el sistema bloquea el envío indicando: *"El motivo de rechazo es obligatorio"*.
- **FE-3 (Intento de anulación sobre pedido entregado):** Si el Administrador intenta anular un pedido que ya está en estado `ENTREGADO`, la acción es rechazada por el sistema: *"Un pedido entregado no puede anularse"*.

### Poscondiciones:
- El pedido transita a su nuevo estado (`CONFIRMADO`, `ENTREGADO`, `RECHAZADO` o `ANULADO`).
- El stock físico se reduce atómicamente si fue confirmado, o se restituye si fue anulado desde confirmado.

---

## Caso de Uso 3: CU-03 Reponer Inventario / Ingreso de Mercadería (Proceso P3)

- **Actores:** Administrador.
- **Requisitos cubiertos:** RF-03, RF-09, RF-10.
- **Precondiciones:**
  1. El Administrador ha iniciado sesión con privilegios administrativos.
  2. El producto a reponer está registrado en el catálogo (si es nuevo, se da de alta previamente mediante CU-05).

### Flujo Principal:
1. El Administrador ingresa al módulo de "Reposición e Ingreso de Mercadería".
2. Opcionalmente, consulta la lista de "Productos bajo stock mínimo" para identificar faltantes críticos (RF-10).
3. El Administrador selecciona el producto a reponer mediante búsqueda por título o ISBN.
4. El Administrador ingresa el nombre/razón social del proveedor, la cantidad de unidades recibidas ($N > 0$) y el costo unitario de compra (RF-09).
5. El sistema calcula automáticamente el costo total del lote: $\text{Costo Total} = N \times \text{Costo Unitario}$.
6. El Administrador verifica los datos y pulsa "Registrar Ingreso de Mercadería".
7. El sistema genera una transacción:
   - Incrementa el `stock_fisico` del producto en $N$ unidades ($stock\_f\text{í}sico = stock\_f\text{í}sico + N$).
   - Inserta un registro en la tabla `ingreso_mercaderia` con fecha/hora actual, proveedor, cantidad, costos e ID del administrador.
8. El sistema muestra mensaje de confirmación y el nuevo stock físico y vendible resultante.

### Flujos Alternativos:
- **FA-1 (Ingreso de producto nuevo no existente en catálogo):** En el paso 3, si el libro recibido es una nueva edición o título no registrado, el Administrador pulsa "Nuevo Producto", completa los 6 campos maestros (RF-03) y continúa de inmediato con el registro de reposición.

### Flujos de Excepción:
- **FE-1 (Cantidad o costo inválido):** En el paso 4, si se ingresa una cantidad $\leq 0$ o costo negativo, el sistema bloquea la acción indicando: *"La cantidad y el costo deben ser valores estrictamente positivos"*.

### Poscondiciones:
- El stock físico disponible del producto se incrementa en la cantidad exacta recibida.
- Queda registrado un comprobante interno auditable del ingreso en la base de datos.
