# Stack tecnológico propuesto (solo propuesta; no implementado)

| Campo | Valor |
|---|---|
| Versión | v0.1 |
| Fecha | 2026-11-10 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | borrador |

| Tecnología | Justificación |
|---|---|
| Java (LTS, p. ej. 17 o 21) | Exigido por el enunciado |
| Spring Boot | Aplicación web con poca configuración; seguridad por rol (Spring Security) y acceso a datos |
| Maven | Construcción y gestión de dependencias; integra JUnit y JaCoCo |
| H2 en archivo o PostgreSQL | Persistencia entre reinicios (RNF-05). H2 en archivo es más simple para ejecución local |
| JUnit 5 + Mockito + JaCoCo | Pruebas unitarias y cobertura ≥ 80 % (RNF-06), pruebas de concurrencia de stock (RNF-08) |
| Apache JMeter | Pruebas de rendimiento (RNF-01, RNF-02) antes/después |
| Selenium WebDriver | Suite de calidad en Chrome (RNF-04, RNF-07) |

**Pregunta abierta al docente:** ¿se acepta este stack o se prefiere otra tecnología Java (p. ej. Jakarta EE, Thymeleaf vs. SPA)? Sin implementación hasta recibir validación.
