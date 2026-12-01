# Catálogo de pruebas Java · Pliego

Comando de evaluación `mvn -f 01_Producto/backend/pom.xml verify`. El archivo pom declara Java 17 y JaCoCo 0.8.14. Maven ejecuta JUnit Jupiter con Mockito. La meta aplica a todas las líneas del paquete com.libreria.service sin exclusiones particulares. Los XML de Surefire y el HTML/CSV/XML de JaCoCo se guardan en esta guía.

| ID | Unidad | Requisito / riesgo | Datos y resultado esperado |
|---|---|---|---|
| PU-01 | ProductoService | RF-06 / R-05 | Físico 10, mínimo 3 → vendible 7 |
| PU-02 | ProductoService | RF-06 / R-05 | Físico 2, mínimo 3 → 0 |
| PU-03 | ProductoService | RF-06 / R-05 | Físico 3 y mínimo 3 → 0 |
| PU-04 | ProductoService | RF-03 / R-02 | Normaliza código y conserva autor/editorial |
| PU-05 | ProductoService | RF-03 / R-02 | Repo indica repetido → excepción y ausencia de guardado |
| PU-06 | ProductoService | RF-03 / R-04 | Baja conserva identidad y existencias |
| PU-07 | ProductoService | RF-03 / R-05 | Ajustar mínimo modifica vendible y conserva físico |
| PU-08 | InventarioService | RF-06 / R-05 | Cantidad 7 aceptada en el límite |
| PU-09 | InventarioService | RF-06 / R-05 | Cantidad 8 con vendible 7 → excepción |
| PU-10 | InventarioService | RF-06 / R-04 | Cantidad cero → inválida |
| PU-11 | InventarioService | RF-09 / R-02 | Ingreso 12 × 5,25 → suma stock y costo 63,00 con fecha local |
| PU-12 | InventarioService | RF-09 / R-02 | Costo cero → bloqueado |
| PU-13 | InventarioService | RF-09 / R-02 | Producto inactivo → no acumula stock |
| PU-14 | InventarioService | RF-10 / R-06 | Alerta en igualdad con stock mínimo |
| PU-15 | InventarioService | RNF-08 / R-05 | Incremento del máximo entero → conflicto |
| PU-16 | PedidoService | RF-05 / R-04 | Dos líneas del mismo producto se consolidan, total 61,50 |
| PU-17 | PedidoService | RF-05 / R-04 | Pedido vacío → excepción |
| PU-18 | PedidoService | RF-07 / R-05 | Rechazo conserva motivo sin movimiento de inventario |
| PU-19 | PedidoService | RF-07 / R-05 | Motivo en blanco → excepción |
| PU-20 | PedidoService | RF-08 / R-05 | Entregado, anulado y rechazado son terminales |
| PU-21 | PedidoService | RF-07/08 / R-05 | Solo entrega desde confirmado |
| PI-01/02 | Spring MVC y Security | RF-01/02/05, RNF-03 / R-01/10 | Login, BCrypt, HTTP 403 por rol y CSRF, validación y P1 con ambos roles |
| PI-03/04 | Transacciones H2 | RF-06/07, RNF-08 / R-05 | Dos hilos compiten y una confirmación pasa. Rollback revierte las líneas anteriores |
| PI-05 | Transacciones H2 | RF-07/08 / R-05 | Descuenta y restituye una sola vez. Entrega sin nuevo débito |
| PI-06 | Reporte H2 | RF-10 / R-06 | Cuadre de fecha y producto contra precio histórico |
| PI-07 | Catálogo y pedidos | RF-03/05 / R-04 | Una baja conserva un pedido ya registrado y bloquea uno nuevo |

La prueba RNF-05 de reinicio de proceso usa H2 en archivo y se documenta en G06. Las pruebas PI usan una base H2 aislada en memoria para reproducir API y bloqueos.
