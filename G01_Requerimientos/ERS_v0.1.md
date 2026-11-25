# Especificación de Requisitos de Software (ERS) — estructura IEEE 830

| Campo | Valor |
|---|---|
| Versión | v0.1 |
| Fecha | 2026-11-10 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | borrador |


## 1. Introducción

### 1.1 Propósito
Especificar los requisitos del **Sistema de pedidos e inventario** para una librería, como base para la validación del alcance con el docente.

### 1.2 Alcance
El sistema gestiona catálogo, pedidos, stock, reposición y un reporte consolidado, con dos roles (Vendedor y Administrador). Fuera de alcance: pagos en línea, facturación electrónica real, integraciones externas, delivery, varias sucursales, aplicación móvil, encargos (ver `00_problema_y_alcance.md`).

### 1.3 Definiciones
| Término | Definición |
|---|---|
| ERS | Especificación de Requisitos de Software. |
| RF / RNF | Requisito funcional / no funcional. |
| Stock mínimo | Cantidad por debajo de la cual un producto se considera por reponer. |
| Stock disponible | Unidades de un producto que se pueden vender (stock físico registrado en el sistema). |
| Pedido | Solicitud de uno o más productos registrada por el Vendedor para un cliente. |
| p95 | Percentil 95 del tiempo de respuesta. |
| Usuario representado | Persona del equipo o conocida que actúa como la voz de los usuarios reales cuando no se consigue elicitación directa; debe declararse. |


### 1.4 Referencias
IEEE Std 830-1998; enunciado del Trabajo Final Integrador; `00_problema_y_alcance.md`; `conflictos_requisitos.md`.

### 1.5 Visión general
La sección 2 describe el producto; la 3 lista RF y RNF; los apéndices recogen conflictos y glosario.

> **Declaración de fuentes:** no hay aún resultados reales de elicitación. Todo requisito lleva `Fuente: pendiente de confirmar`. Los umbrales numéricos (p95 ≤ 2 s, error ≤ 1 %, cobertura ≥ 80 %, 10 usuarios, ≤ 3 min / ≤ 6 pasos) son **exigencias académicas propuestas por el equipo, no requisitos de las guías**.

## 2. Descripción general

### 2.1 Perspectiva del producto
Aplicación web autónoma, ejecutable localmente, con base de datos persistente. Sin integración con sistemas externos.

### 2.2 Funciones del producto
Procesos: **P1** Registrar un pedido; **P2** Confirmar o rechazar el pedido y registrar su entrega; **P3** Reponer inventario; más soporte (productos, autenticación) y reporte.

### 2.3 Usuarios
**Vendedor** (toma pedidos, consulta catálogo) y **Administrador** (gestiona productos, confirma/rechaza, entrega/anula, repone, reporta). Los clientes finales no usan el sistema.

### 2.4 Restricciones
Java, aplicación web local, persistencia entre reinicios, plazo 2-12-2026, equipo de 3.

### 2.5 Supuestos y dependencias
Un solo local; uso en Chrome; catálogo pequeño; los supuestos del negocio se validarán con la elicitación.

### 2.6 Reglas de negocio
1. No se puede registrar un pedido con cantidad mayor al stock disponible.
2. Solo el Administrador confirma pedidos, gestiona productos y repone inventario.
3. El stock nunca es negativo.
4. El total del pedido es la suma de precio × cantidad de sus ítems.
5. Estados del pedido: registrado → confirmado → entregado, con ramas rechazado (desde registrado) y anulado (desde registrado o confirmado).
6. Confirmar un pedido descuenta el stock; anularlo (confirmado) lo restituye.

## 3. Requisitos específicos

### 3.1 Interfaces
- **Usuario:** interfaz web en Chrome (última versión estable); pantallas: inicio de sesión, catálogo, pedido, gestión de pedidos, productos, reposición, reporte.
- **Software:** base de datos persistente (H2 en archivo o PostgreSQL; ver `stack_propuesto.md`).
- **Hardware / comunicación:** ninguna interfaz externa; ejecución local.

### 3.2 Requisitos funcionales

| ID | Descripción | Fuente | Prioridad | Criterio de aceptación | Proceso |
|---|---|---|---|---|---|
| RF-01 | El sistema debe autenticar usuarios con usuario y contraseña | Pendiente de confirmar (propuesta del equipo; sin elicitación real aún) | Alta | Con credenciales válidas el usuario accede a la pantalla de inicio; con credenciales inválidas se muestra un mensaje de error y no se crea sesión. | Transversal |
| RF-02 | El sistema debe restringir funciones según rol (Vendedor / Administrador) | Pendiente de confirmar (propuesta del equipo; sin elicitación real aún) | Alta | Un Vendedor que intenta abrir gestión de productos, confirmación, reposición o reportes recibe acceso denegado y el menú no le muestra esas opciones; el Administrador sí accede. | Transversal |
| RF-03 | El Administrador debe poder registrar, editar y dar de baja productos (título o nombre, ISBN o código, categoría, precio, stock inicial, stock mínimo) | Pendiente de confirmar (propuesta del equipo; sin elicitación real aún) | Alta | Un producto creado con los seis campos aparece en el catálogo con esos datos; tras editarlo, el cambio persiste; un producto dado de baja no se puede agregar a nuevos pedidos pero se conserva en pedidos históricos. | Soporte |
| RF-04 | El usuario debe poder consultar el catálogo con su stock disponible, con búsqueda por título, autor, ISBN o categoría | Pendiente de confirmar (propuesta del equipo; sin elicitación real aún) | Alta | Buscar por un texto devuelve solo productos que lo contienen en el campo elegido, mostrando su stock; si no hay coincidencias se muestra el mensaje «sin resultados». | P1 |
| RF-05 | El Vendedor debe poder registrar un pedido con uno o más productos y cantidades, y el sistema calcula el total | Pendiente de confirmar (propuesta del equipo; sin elicitación real aún) | Alta | Un pedido con 3 ítems muestra un total igual a la suma de precio × cantidad de cada ítem y queda en estado «registrado». | P1 |
| RF-06 | El sistema debe impedir registrar o confirmar un pedido cuando la cantidad pedida excede el stock disponible | Pendiente de confirmar (propuesta del equipo; sin elicitación real aún) | Alta | Con stock 5, pedir 6 es rechazado con un mensaje y no se crea el pedido; pedir 5 es aceptado; al confirmar se revalida el stock y, si ya no alcanza, la confirmación falla. | P1 |
| RF-07 | El Administrador debe poder confirmar o rechazar un pedido, con motivo si lo rechaza; al confirmar se descuenta el stock | Pendiente de confirmar (propuesta del equipo; sin elicitación real aún) | Alta | Al confirmar un pedido «registrado» pasa a «confirmado» y el stock baja en las cantidades pedidas; rechazar exige un motivo no vacío, deja el pedido «rechazado» y el stock sin cambio. | P2 |
| RF-08 | El Administrador debe poder registrar la entrega de un pedido confirmado y anular pedidos no entregados, restituyendo el stock | Pendiente de confirmar (propuesta del equipo; sin elicitación real aún) | Media | Registrar la entrega de un pedido «confirmado» lo pasa a «entregado»; anular un pedido «confirmado» lo pasa a «anulado» y restituye el stock; anular un pedido «entregado» es denegado. | P2 |
| RF-09 | El Administrador debe poder registrar el ingreso de mercadería (proveedor, producto, cantidad, costo) incrementando el stock | Pendiente de confirmar (propuesta del equipo; sin elicitación real aún) | Alta | Registrar el ingreso de 20 unidades a un producto con stock 5 deja el stock en 25 y guarda un registro con proveedor, cantidad, costo y fecha. | P3 |
| RF-10 | El Administrador debe poder obtener un reporte consolidado de ventas por periodo, producto y estado, y la lista de productos bajo stock mínimo | Pendiente de confirmar (propuesta del equipo; sin elicitación real aún) | Media | Al filtrar por un rango de fechas el reporte muestra cantidades y montos por producto y estado, cuyos totales coinciden con los pedidos del rango; la lista incluye todo producto con stock ≤ stock mínimo. | Reporte |


**Nota:** RF-06 se reserva para la regla de stock, candidata al cambio controlado **CC-01** (G02): (a) stock de seguridad no vendible, o (b) descuento por volumen. CC-01 **no** forma parte de la línea base v0.1.

### 3.3 Requisitos no funcionales

| ID | Atributo | Requisito medible | Fuente | Prioridad | Forma de verificación |
|---|---|---|---|---|---|
| RNF-01 | Rendimiento | Con 10 usuarios concurrentes, el p95 de consultar el catálogo y de registrar un pedido ≤ 2 s | Pendiente de confirmar (propuesta del equipo; sin elicitación real aún) | Alta | Prueba de carga JMeter (G08) |
| RNF-02 | Fiabilidad | Tasa de error ≤ 1 % en la prueba de carga esperada | Pendiente de confirmar (propuesta del equipo; sin elicitación real aún) | Alta | Prueba de carga JMeter (G08) |
| RNF-03 | Seguridad | Contraseñas almacenadas con hash; el 100 % de los accesos de un Vendedor a rutas exclusivas del Administrador son denegados | Pendiente de confirmar (propuesta del equipo; sin elicitación real aún) | Alta | Pruebas unitarias/Selenium (G07, G09) y revisión de la base de datos |
| RNF-04 | Usabilidad | Un vendedor nuevo registra un pedido de 3 productos en ≤ 3 minutos y ≤ 6 pasos sin ayuda | Pendiente de confirmar (propuesta del equipo; sin elicitación real aún) | Media | Prueba con usuario (Selenium para pasos, cronómetro para tiempo) |
| RNF-05 | Persistencia | El 100 % de los registros se conservan tras reiniciar la aplicación | Pendiente de confirmar (propuesta del equipo; sin elicitación real aún) | Alta | Prueba manual/Selenium: crear datos, reiniciar, comparar |
| RNF-06 | Mantenibilidad | Cobertura de líneas ≥ 80 % en el paquete de lógica de negocio | Pendiente de confirmar (propuesta del equipo; sin elicitación real aún) | Media | Reporte JaCoCo (G07) |
| RNF-07 | Portabilidad | Funciona en Chrome (última versión estable) ejecutado localmente | Pendiente de confirmar (propuesta del equipo; sin elicitación real aún) | Media | Suite Selenium en Chrome (G09) |
| RNF-08 | Integridad de datos | El stock nunca es negativo: 0 casos de stock negativo en la prueba con pedidos concurrentes sobre el mismo producto | Pendiente de confirmar (propuesta del equipo; sin elicitación real aún) | Alta | Pruebas unitarias y de concurrencia (G07/G08) |


Umbrales académicos propuestos (no provienen de las guías): RNF-01, RNF-02, RNF-06 y las cifras de RNF-04. RNF-08 se verificará con pruebas unitarias y de concurrencia.

## 4. Apéndices

### Apéndice A — Conflictos
Ver `conflictos_requisitos.md` (C-01 a C-04).

### Apéndice B — Glosario
Ver sección 1.3.
