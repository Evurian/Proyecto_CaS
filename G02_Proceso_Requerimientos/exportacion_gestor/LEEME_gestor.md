# Exportación del gestor de seguimiento de requisitos

| Campo | Valor |
|---|---|
| Versión | v1.0 |
| Fecha | 2026-11-24 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | aprobado |

## 1. Justificación de equivalencia metodológica

En cumplimiento de las pautas de la guía G02 y la comparación de herramientas efectuada en `G01_Requerimientos/comparacion_herramientas.md`, el equipo adoptó una **Hoja de Seguimiento de Requisitos Estructurada (con exportación CSV y respaldo en Markdown)** como equivalente formal a gestores clásicos de escritorio (tales como REM u OSMRT):

1. **Interoperabilidad e independencia de plataforma:** Herramientas como REM presentan incompatibilidades severas en sistemas Windows de 64 bits contemporáneos, y OSMRT exige un servidor de base de datos relacional intermedio con alta fragilidad de instalación.
2. **Capacidad de auditoría:** El archivo `seguimiento_requisitos.csv` registra todos los metadatos requeridos por el ciclo de vida: identificador único, tipo, estado actual dentro del flujo de estados, fechas de transición, responsable nominal, versión de la ERS de origen y solicitudes de cambio asociadas.
3. **Control de versiones:** Al ser un formato plano en texto/CSV, se versiona de forma atómica en el sistema de gestión de configuración sin riesgo de corrupción binaria.
