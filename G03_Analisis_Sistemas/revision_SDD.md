# Lista de Revisión Formal del SDD (IEEE Std 1016)

| Campo | Valor |
|---|---|
| Versión | v1.0 |
| Fecha | 2026-11-24 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | aprobado |

Criterios de inspección basados en la norma IEEE Std 1016 para la descripción de diseño de software:

| Criterio de revisión | Estado | Evidencia en el SDD y diagramas |
|---|:---:|---|
| **1. Identificación de interesados y preocupaciones** | **Cumplido** | Sección 1.2 del SDD: se detallan las preocupaciones del equipo de desarrollo (cobertura JaCoCo), evaluador de calidad (concurrencia y latencia) y usuarios finales. |
| **2. Vista de contexto del sistema** | **Cumplido** | Sección 2.1: diagrama de bloques de contexto describiendo protocolo HTTP, Spring Boot, pool HikariCP y motor de datos relacional. |
| **3. Vista lógica y arquitectura por capas** | **Cumplido** | Sección 2.2 y `clases.svg`: se formaliza la separación en capas (Controller, Service, Repository) y el aislamiento del paquete `com.libreria.service`. |
| **4. Vista de datos y restricciones de integridad** | **Cumplido** | Sección 2.3 y `entidad_relacion.svg`: esquema de 5 tablas relacionales con tipos de datos, PK, FK y restricciones `CHECK (stock_fisico >= 0)`. |
| **5. Modelado dinámico de procesos críticos** | **Cumplido** | `secuencia_pedido.svg` y `casos_de_uso_detallados.md`: descripción paso a paso del proceso P2 con bloqueo pesimista y regla de stock vendible (CC-01). |
| **6. Vista de interfaz y experiencia de usuario** | **Cumplido** | `mockups_pantallas.md`, `mockup_registro_pedido.svg` y `mockup_bandeja_pedidos.svg`: especificación de las 7 pantallas del sistema vinculadas a RF. |
| **7. Trazabilidad hacia requisitos** | **Cumplido** | Sección 3 del SDD y tabla de utilidad: cada elemento de diseño cuenta con enlace explícito a su RF o RNF correspondiente. |

### Conclusión de la revisión
El documento SDD v1.0 y sus diagramas asociados satisfacen íntegramente las pautas arquitectónicas requeridas para la Entrega 2, proveyendo un diseño robusto y listo para iniciar la codificación en el Hito 3.
