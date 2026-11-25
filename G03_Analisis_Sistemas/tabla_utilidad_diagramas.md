# Tabla de Utilidad de Diagramas UML (G03)

| Campo | Valor |
|---|---|
| Versión | v1.0 |
| Fecha | 2026-11-24 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | aprobado |

---

## Preguntas arquitectónicas y operacionales resueltas por cada diagrama

| Diagrama UML | Tipo de diagrama | Pregunta clave que responde | Decisión de diseño vinculada | Requisitos verificados |
|---|---|---|---|---|
| **Diagrama de Casos de Uso** (`casos_uso.svg`) | Estructural / Comportamiento | *¿Quién puede hacer qué en el sistema y qué procesos están fuera del alcance?* | Define claramente las fronteras del sistema, la separación estricta de privilegios entre Vendedor y Administrador, y la inclusión de validación de stock en pedidos. | **RF-01 al RF-10** |
| **Diagrama de Clases del Dominio** (`clases.svg`) | Estructural | *¿Cuáles son los objetos centrales del negocio, qué atributos poseen y cómo se estructura el software para pruebas?* | Establece el modelo orientado a objetos, las relaciones entre pedidos, detalles y productos, y el desacoplamiento de la capa `com.libreria.service` para alcanzar $\geq 80\%$ de cobertura de pruebas unitarias. | **RF-03, RF-05, RF-06, RNF-06** |
| **Diagrama de Secuencia** (`secuencia_pedido.svg`) | Comportamiento dinámico | *¿Cómo interactúan los componentes en el tiempo para confirmar un pedido sin permitir stock negativo ni vender el stock de seguridad?* | Detalla la ejecución transaccional: recepción de la petición HTTP, bloqueo pesimista `SELECT FOR UPDATE`, validación de la regla vendible (CC-01) y persistencia atómica. | **RF-06 (v1.1), RF-07, RNF-08** |
| **Diagrama Entidad-Relación** (`entidad_relacion.svg`) | Datos / Persistencia | *¿Cómo se almacenan físicamente las entidades y qué restricciones a nivel de motor SQL previenen la corrupción de datos?* | Define las 5 tablas relacionales normalizadas en 3FN, claves foráneas en cascada controlada y restricciones `CHECK (stock_fisico >= 0)`. | **RNF-03, RNF-05, RNF-08** |
| **Diagrama de Flujo de Estados de Requisitos** (`flujo_estados.svg` - G02) | Proceso de gestión | *¿Cuál es el ciclo de maduración de un requisito y bajo qué condiciones pasa a desarrollo o cierre?* | Asegura la trazabilidad formal desde el registro inicial hasta su aprobación formal en líneas base y control de cambios. | **G02 Transversal** |
