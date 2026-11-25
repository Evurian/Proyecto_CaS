# Lista de revisión formal de la ERS — Línea Base v1.0

| Campo | Valor |
|---|---|
| Versión | v1.0 |
| Fecha | 2026-11-24 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | aprobado |

Criterios de evaluación formal basados en IEEE 830: **Claridad** (sin ambigüedades), **Consistencia** (no contradictorio), **Completitud** (posee todos sus elementos formales y fuentes declaradas) y **Verificabilidad** (admite prueba cuantificable).

| ID Requisito | Claridad | Consistencia | Completitud | Verificabilidad | Evidencia de verificación prevista |
|---|:---:|:---:|:---:|:---:|---|
| **RF-01** | ✔ | ✔ | ✔ | ✔ | Prueba funcional de inicio de sesión con credenciales válidas e inválidas. |
| **RF-02** | ✔ | ✔ | ✔ | ✔ | Prueba de control de acceso por URL directa con rol Vendedor (código 403 esperado). |
| **RF-03** | ✔ | ✔ | ✔ | ✔ | Prueba CRUD de catálogo y verificación de baja lógica en base de datos. |
| **RF-04** | ✔ | ✔ | ✔ | ✔ | Búsqueda por filtros en catálogo contrastada con registros físicos de stock. |
| **RF-05** | ✔ | ✔ | ✔ | ✔ | Prueba de registro de pedido con 3 ítems y cálculo aritmético de subtotales/total. |
| **RF-06** | ✔ | ✔ | ✔ | ✔ | Intento de registro con cantidad > stock arrojando bloqueo observable. |
| **RF-07** | ✔ | ✔ | ✔ | ✔ | Confirmación de pedido con decremento atómico de stock y rechazo con motivo. |
| **RF-08** | ✔ | ✔ | ✔ | ✔ | Flujo completo de entrega física y anulación con restitución de inventario. |
| **RF-09** | ✔ | ✔ | ✔ | ✔ | Registro de lote de ingreso con incremento aritmético en tabla de productos. |
| **RF-10** | ✔ | ✔ | ✔ | ✔ | Emisión de reporte por rango Desde/Hasta cuadrado con historial de ventas. |
| **RNF-01** | ✔ | ✔ | ✔ | ✔ | Plan de prueba en JMeter con 10 hilos: medición de percentil 95 $\leq 2,0\,\text{s}$. |
| **RNF-02** | ✔ | ✔ | ✔ | ✔ | Reporte de agregados JMeter: tasa de error transaccional $\leq 1,0\,\%$. |
| **RNF-03** | ✔ | ✔ | ✔ | ✔ | Inspección de hashes en tabla de usuarios y pruebas de seguridad en endpoints. |
| **RNF-04** | ✔ | ✔ | ✔ | ✔ | Medición de pasos operacionales ($\leq 6$) y tiempo de ejecución ($\leq 3\,\text{min}$) con Selenium. |
| **RNF-05** | ✔ | ✔ | ✔ | ✔ | Verificación de persistencia reiniciando el servicio de base de datos y backend. |
| **RNF-06** | ✔ | ✔ | ✔ | ✔ | Reporte JaCoCo generado con meta de cobertura de líneas $\geq 80,0\,\%$. |
| **RNF-07** | ✔ | ✔ | ✔ | ✔ | Suite de pruebas automatizadas Selenium ejecutadas sobre Chrome 120+. |
| **RNF-08** | ✔ | ✔ | ✔ | ✔ | Prueba de estrés con hilos paralelos sobre el mismo ítem verificando stock $\geq 0$. |

### Conclusión de la revisión formal
La ERS v1.0 satisface plenamente los cuatro criterios del estándar IEEE 830. Al formalizarse la declaración de *Usuario Representado* (`05_declaracion_usuario.md`) y consolidarse los hallazgos en `04_resultados.md`, la completitud alcanza el 100% de cumplimiento para la línea base congelada.
