# Comparación y selección de herramientas (G01 a G04)

| Campo | Valor |
|---|---|
| Versión | v1.0 |
| Fecha | 2026-11-24 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | aprobado |

Para satisfacer las pautas metodológicas de las guías G01 a G04, se evaluaron al menos dos opciones por área bajo criterios de: costo/licencia, curva de aprendizaje, exportación de evidencias legibles y compatibilidad en el entorno del equipo (Windows 11 / Java 17+).

---

## 1. Requisitos y gestión de cambios (G01 y G02)

| Herramienta | Costo / Licencia | Curva | Exportación de evidencias | Disponibilidad e instalación | Evaluación técnica |
|---|---|---|---|---|---|
| **OSMRT** (Open Source Requirements Mgt Tool) | Código abierto (GPL) | Media | Informes en texto / HTML | Requiere base de datos relacional y configuración local compleja. | Potente pero con riesgo de soporte en versiones modernas de Windows. |
| **REM** (Requirements Engineering Mgt) | Gratuito académico | Media-Alta | Formato XML / TXT | Herramienta clásica de investigación; interfaz rígida y problemas en 64 bits. | Descartada por dificultades de ejecución local estable. |
| **Gatherspace** | Comercial (Free trial limitado) | Baja | PDF / CSV | Servicio SaaS en la nube; requiere registro y conexión permanente. | Riesgo de caducidad de prueba durante el semestre. |
| **Hoja de seguimiento estructurada (Excel / Calc)** | Gratuito (LibreOffice) / Licencia académica | Baja | XLSX / PDF / CSV versionable | Disponibilidad inmediata sin dependencias externas. | **Opción adoptada como gestor primario.** Garantiza trazabilidad y exportación sin fallos. |

*Selección justificada:* Se adopta la **Hoja de seguimiento estructurada con respaldo en Markdown/CSV** como equivalente formal al gestor de requisitos, manteniendo el flujo formal de estados (registrado → analizado → aprobado/rechazado) sin riesgo de incompatibilidad de plataforma.

---

## 2. Modelado de sistemas y UML (G03)

| Herramienta | Costo / Licencia | Curva | Exportación de evidencias | Disponibilidad e instalación | Evaluación técnica |
|---|---|---|---|---|---|
| **PlantUML** | Código abierto (GPL) | Media (sintaxis textual) | PNG / SVG / EPS | Requiere Java y Graphviz; fuentes en texto plano (.puml). | **Opción adoptada.** Al ser código fuente, se versiona limpiamente en el control de versiones. |
| **diagrams.net** (Draw.io) | Gratuito / Código abierto | Baja (drag & drop) | PNG / SVG / PDF / XML | Aplicación web y de escritorio ejecutable sin configuración. | Excelente alternativa visual; adoptada como respaldo para wireframes. |

*Selección justificada:* **PlantUML** como herramienta principal de diagramación UML (casos de uso, clases, secuencia, entidad-relación) por permitir versionado atómico de código fuente en SVN/Git.

---

## 3. Mockups y prototipado de interfaz (G03)

| Herramienta | Costo / Licencia | Curva | Exportación de evidencias | Disponibilidad e instalación | Evaluación técnica |
|---|---|---|---|---|---|
| **Moqups** | Comercial freemium (límite de proyectos) | Baja | Exportación PNG/PDF restringida en cuenta free. | SaaS en la nube; requiere conectividad. | Buena usabilidad pero limitada en exportación no de pago. |
| **diagrams.net (UI Mockups library)** | Gratuito sin restricciones | Baja | PNG / SVG en alta resolución sin marcas de agua. | Escritorio / Web. | **Opción adoptada.** Permite componer pantallas web nítidas y exportar sin costos ni límites. |
| **Figma** | Freemium | Media | Exportación vectorial y prototipo interactivo. | En la nube, curva superior para diagramación rápida. | Alternativa de diseño visual más compleja de mantener en entregables estáticos. |

*Selección justificada:* **diagrams.net (librería Bootstrap/Mockup)** por su disponibilidad ilimitada, gratuidad y facilidad para generar especificaciones de pantalla legibles vinculadas a los RF.

---

## 4. Estimación y dimensionamiento de software (G04)

| Herramienta | Costo / Licencia | Curva | Exportación de evidencias | Disponibilidad e instalación | Evaluación técnica |
|---|---|---|---|---|---|
| **Microsoft Excel** | Licencia comercial / universitaria | Baja | XLSX estándar con soporte de fórmulas matriciales. | Amplia compatibilidad en estaciones Windows. | **Opción adoptada.** Permite modelado de fórmulas dinámicas, sensibilidad y escenarios. |
| **LibreOffice Calc** | Código abierto (LGPL) | Baja | ODS / XLSX nativo. | Multiplataforma, compatible al 100% con las fórmulas de Excel empleadas. | Verificada como alternativa totalmente interoperable. |

*Selección justificada:* **Microsoft Excel / LibreOffice Calc (formato abierto XLSX)** asegurando que todos los cálculos de NESMA, COSMIC y COCOMO se realicen mediante fórmulas vivas y auditables por el docente.
