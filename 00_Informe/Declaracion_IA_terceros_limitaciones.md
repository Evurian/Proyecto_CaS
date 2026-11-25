# Declaración de Uso de Inteligencia Artificial, Aportes de Terceros y Limitaciones

| Campo | Valor |
|---|---|
| Versión | v1.0 |
| Fecha | 2026-11-24 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | aprobado |

---

## 1. Declaración de uso ético de herramientas de Inteligencia Artificial

En estricta concordancia con las políticas académicas de la Universidad Nacional de San Agustín de Arequipa (UNSA) y las pautas metodológicas de la asignatura Calidad de Software, se detalla la asistencia de Inteligencia Artificial empleada en el desarrollo de la Entrega 2:

| Componente del proyecto | Asistencia de Inteligencia Artificial | Verificación y autoría del equipo humano |
|---|---|---|
| **Estructuración documental (IEEE 830 e IEEE 1016)** | Asistencia en la generación de plantillas normalizadas, formateo tipográfico en Markdown/DOCX y redacción formal de criterios de aceptación observables. | El equipo revisó, corrigió y aprobó cada requisito funcional (RF), requisito no funcional (RNF) y regla de negocio del dominio de la librería. |
| **Diagramas vectoriales UML (SVG)** | Generación del código vectorial SVG y sintaxis PlantUML a partir de las decisiones arquitectónicas especificadas por el equipo. | Los integrantes validaron la consistencia de actores, clases, multiplicidades y el flujo transaccional de confirmación de pedido con stock atómico. |
| **Modelado matemático y estimación (G04)** | Asistencia en la programación de fórmulas matriciales y verificación de sintaxis de funciones en el libro `estimacion.xlsx` (NESMA, COSMIC, COCOMO). | El equipo verificó los coeficientes de Boehm (1981), fijó los supuestos de tarifa horaria (S/ 25.00), dedicación mensual (60 h) y sobrecosto de coordinación (+15%). |
| **Elicitación y Usuario Representado** | Formateo del guion de entrevista y cuestionario operacional. | El equipo definió la justificación formal del Usuario Representado, garantizando que no se inventaran datos falsos de campo ni respuestas fraudulentas. |

---

## 2. Aportes de terceros y fuentes bibliográficas

- **IEEE Computer Society:** Estándares IEEE Std 830-1998 (*Software Requirements Specifications*) e IEEE Std 1016-2009 (*Systems and software engineering — Software design descriptions*).
- **NESMA (Netherlands Software Metrics Association):** Guía de medición de tamaño funcional versión 2.2 (ISO/IEC 24570).
- **COSMIC (Common Software Measurement International Consortium):** Manual de medición v4.0.2 (ISO/IEC 19761).
- **Boehm, Barry W. (1981):** *Software Engineering Economics*. Prentice-Hall (Coeficientes del modo orgánico COCOMO 81).
- **QSM / Capers Jones (2017):** Tablas de conversión promedio de Puntos de Función a Líneas de Código (Backfiring para lenguaje Java: 53 LOC/FP).

---

## 3. Declaración de limitaciones reconocidas en el entregable

1. **Entregable documental sin código:** Se reitera que para la Entrega 2 no se elaboró código ejecutable de la aplicación, priorizando la consolidación de la línea base de requisitos y el diseño arquitectónico.
2. **Confrontación parcial de estimación:** La confrontación entre la estimación COCOMO y las horas reales registradas (72.0 h en `registro_horas_reales.xlsx`) es necesariamente parcial y acotada a las guías G01-G04.
3. **Calibración de modelos:** Se declara que el modelo COCOMO 81 utiliza parámetros nominales de la literatura clásica; sus resultados se emplean como una referencia paramétrica y se someten a análisis de sensibilidad ($\pm 20\%$) en `estimacion.xlsx`.
