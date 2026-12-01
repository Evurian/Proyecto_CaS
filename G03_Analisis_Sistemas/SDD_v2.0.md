# Descripción de diseño de Pliego — SDD v2.0

Versión 2.0 · 1 de diciembre de 2026 · decisión DA-01 / CC-03. La versión 1.0 describe el diseño previo. La ERS v1.0 con el delta v1.1 conserva la autoridad funcional. IEEE 1016 se usa como estructura académica.

## 1. Interesados y vistas

| Interesado | Preocupación | Vista |
|---|---|---|
| Vendedor | Disponibilidad y registro ágil | Catálogo V-02 y pedido V-03 |
| Administrador | Stock, pedidos, reposición, conciliación | V-04 a V-07 |
| Equipo y evaluador | Reproducibilidad, seguridad, transacciones y pruebas | Despliegue, clases, secuencia, esquema y API |

## 2. Despliegue

El proxy Next.js usa rutas del mismo origen hacia Spring Boot en loopback. El frontend público de evaluación opera en http://127.0.0.1:3000 y el servicio Java en http://127.0.0.1:8080. H2 guarda un archivo local fuera del control de versiones. El despliegue de evaluación y el de carga usan archivos separados.

Next.js reenvía peticiones de mismo origen. Spring Security mantiene la sesión HTTP, exige CSRF para mutaciones, verifica permisos y la invalida mediante POST al cerrar sesión. La cookie de sesión es HttpOnly y SameSite Strict. El navegador obtiene el token CSRF de /api/auth/csrf para mutaciones y usa el token actualizado después de autenticar. El backend distingue 401, 403 y 409. En una publicación con TLS se configura la cookie Secure y se conserva el backend detrás del proxy.

## 3. Vista lógica y de datos

La presentación se divide en Next.js/App Router y REST con DTO. Servicios de Java concentran las reglas y transacciones. Persistencia Spring Data JPA, Hibernate y HikariCP. Leyendas, errores, importes y estados salen del contrato, salvo previsualizaciones en el cliente.

- **Usuario** conserva BCrypt, rol activo y nombre. **Producto** conserva código único, título, autor, editorial, categoría, stock físico, mínimo y baja lógica.
- **Pedido** guarda autor, fecha de registro, de confirmación y de última acción, motivo de rechazo, estado y total. **DetallePedido** mantiene cantidad, precio de registro y subtotal por producto. **IngresoMercaderia** guarda producto, proveedor, fecha, costo y responsable.
- P1 agrega cantidades por producto y toma precio de catálogo. P2 bloquea primero el pedido y luego los productos por ID ascendente. El cambio de estado y stock comparte la transacción. P3 bloquea el producto y persiste el ingreso y stock juntos.
- Reporte de ventas calcula por fecha de registro y filtros, sobre líneas históricas de confirmados y entregados. Físico igual o inferior al mínimo se expone como alerta para productos activos.

## 4. Trazabilidad y utilidad

| Fuente editable | Pregunta de diseño | Código y requisitos |
|---|---|---|
| despliegue_pliego.puml | Cómo se conectan UI, API y archivo relacional | next.config.ts, Seguridad, RF-01/02, RNF-03/05 |
| clases_pliego.puml | Qué objetos, relaciones y capas sostienen las reglas | model, service, RF-03/05–10 |
| er_pliego.puml | Qué tablas, relaciones y columnas implementan persistencia | schema.sql, RF-03/05–10, RNF-05 |
| secuencia_confirmacion_v2.puml | Cómo se evita confirmar dos veces o vender la reserva | PedidoService e InventarioService, RF-06/07/08 y RNF-08 |
| casos_uso_pliego.puml | Qué operaciones corresponden a cada rol | ApiController y vistas, RF-01–10 |

## 5. Revisión del diseño

| Criterio | Estado | Evidencia |
|---|---|---|
| Interesados y vistas | Cubierto | §§1–4 |
| Arquitectura, permisos, persistencia | Cubierto en diseño | Despliegue y esquema SQL |
| Comportamiento crítico | Cubierto en diseño | Secuencia de confirmación y casos CU-01 a CU-03 |
| Vistas y criterios | Cubierto en diseño | V-01 a V-07 y DESIGN.md |
| Verificación de producto | Consultar resultados | Matriz de trazabilidad y dictamen final |
