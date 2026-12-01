# CC-03 — Separar frontend y API

Fecha 1 de diciembre de 2026. Solicitada y autorizada por el usuario del proyecto en esta fase. Impacta el SDD v2.0 y el producto v1.0.0. Los criterios funcionales provienen de la ERS v1.0/v1.1.

| Dimensión | Impacto y tratamiento |
|---|---|
| Diseño | Next.js, React, TypeScript y Tailwind reemplazan Thymeleaf y Bootstrap. Spring Boot expone DTO y API REST. |
| Costo y plazo | Añade el toolchain Node, una compilación y pruebas integradas. El proxy mantiene un origen y reduce configuración. Se registrará esfuerzo humano disponible. |
| Riesgo | Separación de procesos, sesión y acceso a dependencias. Mitigación con cookie HttpOnly, CSRF, autorización de API, lockfile y scripts de Windows. |
| Pruebas | Selenium contra Next conectado a Spring, JMeter contra HTTP de Java, JUnit en servicios. Incluir 403 por rol y regresión sobre dos componentes. |

Resolución adoptada en DECISIONS.md. Conservar evidencia de implementación y pruebas en la trazabilidad y en el manifiesto final.
