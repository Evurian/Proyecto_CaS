# Problema y alcance

| Campo | Valor |
|---|---|
| Versión | v0.1 |
| Fecha | 2026-11-10 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | borrador |


> Todo lo marcado como *supuesto a validar* no proviene de elicitación real; se confirmará con los resultados de `elicitacion/`.

## 1. Problema

En la librería la toma de pedidos y el control del inventario de libros y útiles se hace, *supuestamente*, de forma manual:

- Pedidos anotados en cuadernos, WhatsApp u hojas sueltas. *(supuesto a validar)*
- Ventas de títulos sin verificar el stock real. *(supuesto a validar)*
- Faltantes descubiertos tarde. *(supuesto a validar)*
- Errores al calcular totales. *(supuesto a validar)*
- Reposición tardía o sin registro de lo recibido de editoriales o distribuidores. *(supuesto a validar)*

## 2. Usuarios e interesados

| Interesado | Interacción con el sistema |
|---|---|
| Vendedor | Toma y registra pedidos; consulta catálogo y stock |
| Administrador / encargado de almacén | Gestiona productos, confirma pedidos, repone inventario, obtiene reportes |
| Dueño del negocio | Interesado en el reporte consolidado (puede coincidir con el Administrador) |
| Docente del curso | Valida el alcance y evalúa |
| Equipo de desarrollo | Construye y verifica el producto |

Los clientes finales **no** usan el sistema en esta versión; sus pedidos los registra el Vendedor.

## 3. Cliente

Una librería, sin un negocio con nombre identificado. **Declaración:** hasta tener resultados reales de elicitación el cliente es un *usuario representado* (ver `elicitacion/05_declaracion_usuario.md`).

Productos: libros (título, autor, editorial, ISBN, categoría) y útiles/papelería, con precio, stock y stock mínimo.

## 4. Beneficio esperado

- No vender más de lo disponible.
- Totales de pedido correctos.
- Trazabilidad de cada pedido.
- Stock actualizado tras cada confirmación o reposición.
- Alerta de productos bajo stock mínimo y reporte consolidado.

## 5. Procesos de negocio

- **P1** Registrar un pedido — rol: Vendedor
- **P2** Confirmar o rechazar el pedido y registrar su entrega — rol: Administrador
- **P3** Reponer inventario — rol: Administrador

Detalle (objetivo, rol, pasos, reglas, resultado) en la sección 3 del informe LaTeX (`00_Informe/Informe_Alcance_y_Requisitos_v0.1.pdf`) y en la ERS.

## 6. Roles

Vendedor y Administrador.

## 7. Reglas de negocio (borrador)

1. No se puede registrar un pedido con cantidad mayor al stock disponible.
2. Solo el Administrador confirma pedidos, gestiona productos y repone inventario.
3. El stock nunca es negativo.
4. El total del pedido es la suma de precio × cantidad de sus ítems.
5. Estados del pedido: registrado → confirmado → entregado, con ramas rechazado (desde registrado) y anulado (desde registrado o confirmado).
6. Confirmar un pedido descuenta el stock; anularlo (confirmado) lo restituye.

## 8. Alcance

**Dentro:** catálogo, pedidos, stock, reposición, reporte.

**Fuera (a confirmar con el docente y el cliente):** pagos en línea, facturación electrónica real, integración con editoriales, distribuidores o pasarelas, delivery y rutas, varias sucursales, aplicación móvil, pedidos por encargo (ver conflicto C-02). Si se simula algo (p. ej. un comprobante simple) se documentará como **servicio simulado**.

## 9. Restricciones

Aplicación web, ejecutable localmente, Java, persistencia entre reinicios, plazo 2-12-2026, equipo de 3 personas.

## 10. Supuestos y riesgos iniciales

- Supuesto: un solo local y un solo flujo de venta por pedido.
- Supuesto: el catálogo inicial es pequeño (cientos de productos).
- Riesgo: no conseguir usuarios reales a tiempo → declarar usuario representado.
- Riesgo: plazo corto (3 semanas) → mantener 10 RF y evitar inflar el alcance.
- Riesgo: concurrencia sobre el stock → RNF-08 y pruebas de concurrencia.
