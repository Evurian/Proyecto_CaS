# Especificación de Mockups y Vistas de Interfaz (G03)

| Campo | Valor |
|---|---|
| Versión | v1.0 |
| Fecha | 2026-11-24 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | aprobado |

---

## 1. Mapa de navegación del sistema

```
[ V-01 Inicio de Sesión ] (Público)
         │
         ├── Si Rol = VENDEDOR ────────► [ V-02 Catálogo de Libros y Stock ]
         │                                       │
         │                                       ▼
         │                               [ V-03 Nuevo Pedido en Mostrador ]
         │
         └── Si Rol = ADMINISTRADOR ───► [ V-04 Bandeja de Gestión de Pedidos ]
                                                 │
                                                 ├──► [ V-05 Gestión de Productos (CRUD) ]
                                                 ├──► [ V-06 Reposición e Ingreso de Mercadería ]
                                                 └──► [ V-07 Reporte Consolidado de Ventas y Stock Mínimo ]
```

---

## 2. Catálogo de vistas y cobertura de requisitos funcionales

| Código Vista | Nombre de la pantalla | Rol de acceso | Requisitos cubiertos | Descripción y elementos de diseño |
|---|---|---|---|---|
| **V-01** | Inicio de Sesión | Público | RF-01, RF-02, RNF-03 | Formulario central con campos `Usuario` y `Contraseña`. Alerta visual de error ante credenciales inválidas. Redirección automática según rol. |
| **V-02** | Catálogo de Productos | Vendedor / Admin | RF-04, RF-06 (v1.1) | Barra de búsqueda reactiva por título, autor, ISBN o categoría. Tabla con columnas: ISBN, Título, Autor, Categoría, Precio, Stock Físico y **Stock Vendible** (badge verde si $>0$, badge rojo si $=0$). |
| **V-03** | Registro de Pedido | Vendedor | RF-05, RF-06, RNF-04 | Panel dividido: selector de productos con autocompletado y tabla de líneas de pedido. Permite ajustar cantidad con botones (+/-). Recálculo aritmético instantáneo en cliente. Flujo optimizado en $\leq 6$ pasos y $\leq 3$ min. |
| **V-04** | Bandeja de Gestión de Pedidos | Administrador | RF-07, RF-08, RNF-08 | Grilla de pedidos con filtros por estado (`REGISTRADO`, `CONFIRMADO`, `ENTREGADO`, `RECHAZADO`, `ANULADO`). Botones de acción contextuales: "Confirmar" (descuenta stock atómicamente), "Rechazar" (abre modal de motivo obligatorio), "Entregar" y "Anular". |
| **V-05** | Mantenimiento de Productos | Administrador | RF-03 | Tabla con opciones de Alta, Edición y Baja Lógica. Modal emergente con los 6 campos normativos: ISBN, Título, Categoría, Precio, Stock Inicial y Stock Mínimo (seguridad). |
| **V-06** | Ingreso de Mercadería | Administrador | RF-09 | Formulario transaccional de reposición: selección de producto, nombre del proveedor, cantidad recibida y costo de compra. Muestra nuevo stock proyectado antes de confirmar. |
| **V-07** | Reporte Consolidado | Administrador | RF-10 | Selectores de rango de fecha (Fecha Desde - Fecha Hasta). Tarjetas KPI de total vendido y pedidos completados. Gráfica/tabla de ventas por estado y tabla de alerta crítica: *Productos bajo stock mínimo*. |
