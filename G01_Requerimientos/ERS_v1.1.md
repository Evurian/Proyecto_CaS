# Especificación de Requisitos de Software (ERS) — IEEE Std 830-1998 (Versión v1.1)

| Campo | Valor |
|---|---|
| Versión | **v1.1 (Con cambio CC-01 incorporado)** |
| Fecha | 2026-11-24 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | aprobado |

---

## Historial de cambios del documento
| Versión | Fecha | Resumen de modificaciones | Solicitud asociada |
|---|---|---|---|
| v0.1 | 2026-11-10 | Borrador inicial de alcance y 18 requisitos preliminares para Hito 1. | — |
| v1.0 | 2026-11-24 | Línea base congelada. Formalización de Usuario Representado, criterios observables en 10 RF y 8 RNF. | — |
| **v1.1** | **2026-11-24** | **Incorporación de regla de Stock de Seguridad no vendible en RF-06 y actualización de criterio observable de disponibilidad.** | **CC-01 (Aprobada)** |

---

## 1. Introducción y alcance general
*(Mantiene íntegra la estructura, propósitos, actores y definiciones de la versión v1.0. Véase `ERS_v1.0.md` para el detalle de secciones 1 y 2).*

---

## 2. Requisitos específicos actualizados

A continuación se destacan los requisitos que evolucionan tras la aprobación formal del cambio **CC-01**:

### 2.1 Requisito Funcional RF-06 (Actualizado)

| ID | Descripción funcional actualizada | Fuente | Prior. | Criterio de aceptación observable | Proceso |
|---|---|---|---|---|---|
| **RF-06** *(v1.1)* | **El sistema debe impedir registrar o confirmar un pedido cuando la cantidad demandada exceda el stock vendible disponible del producto, reservando obligatoriamente el stock de seguridad.**<br>$$\text{Stock Vendible} = \max(0, \text{Stock F\text{í}sico} - \text{Stock M\text{í}nimo})$$ | Usuario representado / Solicitud CC-01 | Alta | Con stock físico de 10 unidades y stock mínimo (seguridad) de 3 unidades, el stock vendible es 7. Intentar solicitar 8 unidades es rechazado por el sistema con alerta explicativa; solicitar hasta 7 unidades es aceptado. Al confirmar el pedido, se revalida que el stock resultante no vulnere el stock de seguridad fijado. | P1 / P2 |

*(Los requisitos RF-01 a RF-05 y RF-07 a RF-10 mantienen sus criterios de la versión v1.0).*

---

### 2.2 Requisito No Funcional RNF-08 (Actualizado)

| ID | Atributo de calidad | Requisito medible y umbral objetivo | Fuente | Prior. | Método de verificación |
|---|---|---|---|---|---|
| **RNF-08** *(v1.1)* | Integridad concurrente | Cero (0) incidencias de saldo de inventario negativo y cero ventas que invadan el stock de seguridad ante peticiones de confirmación concurrentes sobre el mismo ítem. | Propuesta de calidad / CC-01 | Alta | Pruebas unitarias de concurrencia multi-hilo en JUnit 5 y plan de carga concurrente en JMeter (G07/G08). |

---

## 3. Estado de implementación
> **Declaración de estado para Entrega 2:** La aprobación de CC-01 actualiza la especificación formal en la presente ERS v1.1 y se traslada al diseño arquitectónico en el SDD v1.0 (G03). La **codificación en Java** y la **ejecución de pruebas unitarias/rendimiento** se declaran formalmente como **pendientes para la entrega final (Hito 3)**, en estricto cumplimiento del alcance documental de la Entrega 2.
