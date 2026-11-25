# Ficha de herramienta — Gestor de Requisitos Estructurado (CSV / Markdown)

| Campo | Valor |
|---|---|
| Versión | v1.0 |
| Fecha | 2026-11-24 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | aprobado |

| Campo técnico | Especificación detallada |
|---|---|
| **Nombre de la herramienta** | Hoja de Seguimiento de Requisitos Estructurada (Formato CSV / Markdown) |
| **Versión exacta utilizada** | Estándar RFC 4180 (CSV UTF-8) / Markdown GFM 2026 |
| **Finalidad en el proyecto** | Registrar y auditar el ciclo de vida de los 18 requisitos y solicitudes de cambio (G01–G02) |
| **Requisitos de instalación** | Ninguno; compatible con cualquier editor de texto plano o procesador de hojas de cálculo |
| **Procedencia y licencia** | Formato abierto sin restricciones de licenciamiento comercial |
| **Configuración aplicada** | Campos obligatorios: `ID_Requisito`, `Tipo`, `Nombre_Corto`, `Estado_Actual`, `Fecha_Registro`, `Fecha_Analisis`, `Fecha_Aprobacion`, `Responsable_Aprobacion`, `Version_ERS`, `Solicitud_Cambio_Asociada` |
| **Procedimiento de ejecución** | Apertura y edición estructurada en hojas de cálculo (Excel/Calc) y exportación directa a texto |
| **Archivos generados en proyecto** | `G02_Proceso_Requerimientos/exportacion_gestor/seguimiento_requisitos.csv` y `LEEME_gestor.md` |
| **Limitaciones y mitigaciones** | No posee interfaz gráfica nativa ni notificaciones automáticas; se mitiga vinculándolo al flujo de estados `flujo_estados.svg` e inspecciones formales del equipo. |
