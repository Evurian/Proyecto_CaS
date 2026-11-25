# Informe de Seguimiento del Proceso de Requisitos (G02)

| Campo | Valor |
|---|---|
| Versión | v1.0 |
| Fecha | 2026-11-24 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | aprobado |

---

## 1. Estado de los requisitos por etapa del flujo

Siguiendo el flujo de estados formalizado en `flujo_estados.svg`:
$$\text{Registrado} \longrightarrow \text{Analizado} \longrightarrow \text{Aprobado} \longrightarrow [\text{Implementado}] \longrightarrow [\text{Verificado}] \longrightarrow [\text{Cerrado}]$$

La distribución cuantitativa del conjunto total de requisitos (10 RF y 8 RNF) a la fecha de corte de la Entrega 2 es la siguiente:

| Estado del flujo | Cantidad RF | Cantidad RNF | Total requisitos | Porcentaje (%) | Observaciones de avance |
|---|:---:|:---:|:---:|:---:|---|
| **Registrado** | 10 | 8 | 18 | 100% | Requisitos capturados formalmente en ERS v0.1. |
| **Analizado** | 10 | 8 | 18 | 100% | Evaluados en completitud y verificabilidad en `lista_revision_ERS.md`. |
| **Aprobado** | 10 | 8 | 18 | 100% | **Línea Base congelada v1.0** y posterior evolución a **v1.1**. |
| **Rechazado** | 0 | 0 | 0 | 0% | Ningún requisito base fue descartado; las exclusiones se gestionaron en el alcance. |
| **Implementado** | 0 | 0 | 0 | 0% | *Declarado formalmente pendiente para Hito 3 (sin construcción en Entrega 2).* |
| **Verificado** | 0 | 0 | 0 | 0% | *Declarado formalmente pendiente para Hito 3 (sin suites de pruebas en Entrega 2).* |
| **Cerrado** | 0 | 0 | 0 | 0% | Se cerrarán en la sustentación final tras validación docente. |

---

## 2. Resumen de solicitudes de cambio tramitadas

Durante la etapa de análisis se gestionaron formalmente dos solicitudes de cambio (CC) para simular la evolución controlada del software:

| Solicitud | Requisito afectado | Resumen del cambio | Decisión CCB | Versión ERS | Impacto y estado de implementación |
|---|---|---|:---:|:---:|---|
| **CC-01** | RF-06, RNF-08 | Reserva de stock de seguridad no vendible ($stock\_vendible = stock\_f\text{í}sico - stock\_m\text{í}nimo$). | **APROBADO** | v1.1 | Impacto bajo en arquitectura; ERS y SDD actualizados en Entrega 2. Código y pruebas pendientes para Hito 3. |
| **CC-02** | RF-05, RF-06, RF-07 | Permitir pedidos por encargo para títulos con stock en cero. | **RECHAZADO** | Mantiene v1.1 | Rechazado con sustento: alto impacto (+22 h), riesgo crítico de incumplir cronograma e introducir stock negativo. Postergado a v2.0. |

---

## 3. Comparación y justificación del gestor utilizado

| Criterio | Gestor adoptado (Hoja estructurada CSV/Markdown) | Herramienta alternativa (OSMRT / REM) |
|---|---|---|
| **Portabilidad y entorno** | 100% compatible en cualquier estación de trabajo, sin dependencias de motores SQL o versiones legadas de Windows. | REM requiere ejecutables de 32 bits obsoletos; OSMRT exige configuración compleja de BD MySQL local. |
| **Integración con control de versiones** | Texto plano (.csv, .md) integrable directamente en commits atómicos de Git/SVN. | Bases de datos binarias difíciles de versionar colaborativamente. |
| **Capacidad de auditoría** | Campos idénticos a los estándares de ingeniería de requisitos (ID, estado, fecha, responsable, solicitud). | Ofrece reportes similares pero con mayor costo de mantenimiento. |

*Conclusión:* La hoja de seguimiento estructurada cumple a cabalidad con la trazabilidad exigida por la guía G02, asegurando que cada transición cuente con evidencia formal, fecha y autoría verificable.
