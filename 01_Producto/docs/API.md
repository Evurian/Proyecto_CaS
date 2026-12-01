# API REST de Pliego 1.0.0

Base de navegador `http://127.0.0.1:3000/api` y base local directa `http://127.0.0.1:8080/api`. Las solicitudes JSON y sus respuestas son UTF-8. Los importes son decimales en soles y las fechas de negocio usan America/Lima.

## Sesión

1. GET /auth/csrf devuelve los campos headerName y token y establece la sesión previa.
2. POST /auth/login recibe formulario URL-encoded con username y password y el encabezado CSRF indicado. Responde 204. Conserva la cookie de respuesta.
3. GET /auth/sesion devuelve username, nombre y rol. Obtén CSRF de nuevo tras el login para posteriores mutaciones.
4. POST /auth/logout con CSRF responde 204 e invalida la sesión.

| Método y ruta | Rol | Entrada o resultado |
|---|---|---|
| GET /estado | Público | Estado y versión para diagnóstico |
| GET /inicio | Ambos | `dias` entre 1 y 30, con 7 por defecto. Devuelve actividad diaria, totales por estado y hasta cinco pedidos recientes del período |
| GET /catalogo | Ambos | q, categoria, pagina, limite. Devuelve página de productos activos |
| GET /catalogo/categorias | Ambos | Categorías activas |
| POST /pedidos | Ambos | items con productoId y cantidad. Devuelve 201 y pedido completo |
| GET /admin/productos | Admin | q, pagina, limite. Incluye bajas |
| GET /admin/productos/opciones | Admin | incluirBajas opcional. Devuelve id, codigo, titulo |
| POST /admin/productos | Admin | codigo, titulo, autor, editorial, categoria, precio, stockInicial, stockMinimo. Devuelve 201 |
| PUT /admin/productos/{id} | Admin | Mismos campos editables, stock inicial se fija en el alta |
| DELETE /admin/productos/{id} | Admin | Baja lógica, 204 |
| GET /admin/pedidos | Admin | estado opcional, pagina, limite. Página y recuentos globales |
| GET /admin/pedidos/{id} | Admin | Fecha, estado, usuario, motivo, total y detalle |
| POST /admin/pedidos/{id}/confirmar | Admin | 200 con estado final, 409 por stock insuficiente |
| POST /admin/pedidos/{id}/rechazar | Admin | JSON con motivo obligatorio |
| POST /admin/pedidos/{id}/entregar | Admin | 200 si la transición es válida |
| POST /admin/pedidos/{id}/anular | Admin | 200 si el pedido está registrado o confirmado |
| GET /admin/ingresos | Admin | pagina, limite. Historial de mercadería |
| GET /admin/inventario/alertas | Admin | Productos activos con stock físico ≤ mínimo |
| POST /admin/ingresos | Admin | productoId, proveedor, cantidad y costoUnitario positivos. Devuelve 201 |
| GET /admin/reportes | Admin | desde, hasta (AAAA-MM-DD), productoId y estado opcionales. Entrega importes, unidades, pedidos y alertas |

Inicio toma como último día la fecha vigente de Lima e incluye días sin actividad. Para Vendedor, la cuenta autenticada delimita todos los recuentos y pedidos. Para Administrador, `administracion` contiene el total vendido de los confirmados y entregados registrados en el período, el total actual de productos activos en el mínimo o por debajo, y hasta cuatro alertas ordenadas por faltante.

Estados admitidos REGISTRADO, CONFIRMADO, RECHAZADO, ENTREGADO y ANULADO. Las páginas son de base 0. Los errores de dominio devuelven codigo, mensaje y campos. 400 indica entrada inválida, 401 sesión o credenciales, 403 permisos o CSRF, 404 entidad ausente y 409 conflicto de reglas, concurrencia o unicidad.
