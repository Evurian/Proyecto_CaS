# Resultados consolidados de elicitación — Usuario representado

| Campo | Valor |
|---|---|
| Versión | v1.0 |
| Fecha | 2026-11-24 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | aprobado |

## Resumen de hallazgos (Técnica: Usuario Representado)

Conforme a la declaración establecida en `05_declaracion_usuario.md`, los hallazgos descritos a continuación representan las necesidades operacionales fundamentales del negocio de librería minorista obtenidas mediante la aplicación de los instrumentos de elicitación.

| ID Hallazgo | Fuente | Técnica | Hallazgo operacional / Necesidad detectada | Requisito derivado |
|---|---|---|---|---|
| **H-01** | Usuario representado (Administrador) | Entrevista estructurada (`01_guion`) | La venta de títulos agotados ocasiona reclamos y pérdida de clientes; es imperativo que el sistema impida confirmar un pedido cuando no haya unidades físicas disponibles. | **RF-06, RNF-08** |
| **H-02** | Usuario representado (Vendedor) | Cuestionario (`02_cuestionario`) | Los vendedores en mostrador requieren registrar un pedido rápidamente (≤ 3 minutos) y que el sistema calcule automáticamente subtotales y total general sin errores manuales. | **RF-05, RNF-04** |
| **H-03** | Usuario representado (Administrador) | Entrevista estructurada (`01_guion`) | Es imprescindible supervisar los productos que caen por debajo del stock de seguridad (mínimo) y registrar los ingresos de mercadería con proveedor y costo para planificar reposiciones. | **RF-03, RF-09, RF-10** |
| **H-04** | Usuario representado (Vendedor) | Cuestionario (`02_cuestionario`) | Al atender clientes, la búsqueda de libros por título, autor, ISBN o categoría debe arrojar el stock disponible de forma instantánea ($p_{95} \leq 2\,\text{s}$). | **RF-04, RNF-01** |
| **H-05** | Usuario representado (Administrador / Vendedor) | Entrevista estructurada (`01_guion`) | Debe existir separación estricta de responsabilidades: el vendedor solo toma el pedido; únicamente el administrador puede confirmar, rechazar, anular, ingresar mercadería y ver reportes. | **RF-01, RF-02, RF-07, RF-08, RNF-03** |
