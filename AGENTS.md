# Proyecto CaS

Sistema web local de pedidos e inventario para una librería y papelería. El [enunciado oficial](00_Informe/Enunciado_Trabajo_Final_Calidad_de_Software.pdf) rige la evaluación. La [ERS v1.0](G01_Requerimientos/ERS_v1.0.md) con [CC-01 en v1.1](G01_Requerimientos/ERS_v1.1.md) rige el alcance funcional. Consulta [DECISIONS.md](DECISIONS.md), [DESIGN.md](DESIGN.md) e [IMPLEMENTATION_PLAN.md](IMPLEMENTATION_PLAN.md) antes de cambiar el producto.

## Código y seguridad

- `01_Producto/backend` contiene Java 17, Maven, Spring Boot, API REST, DTO, validación y persistencia. La lógica del negocio pertenece a `com.libreria.service`. `01_Producto/frontend` contiene Next.js App Router, React, TypeScript y Tailwind. La UI usa la API de mismo origen. `db`, `docs` y `scripts` contienen los recursos reproducibles.
- H2 persistente en archivo para la demostración. Conserva precios históricos, bajas lógicas y transacciones de inventario. Bloquea primero el pedido cuando corresponda y después los productos afectados en orden ascendente. Valida el stock vendible al registrar y también dentro de la transacción de confirmación.
- Autoriza las operaciones en Spring Security. Usa BCrypt, sesión HTTP en cookie HttpOnly y CSRF en acciones mutables. Mantén secretos y bases locales fuera de Git y SVN. Usa cuentas de demostración únicamente en el perfil de demostración. Registra denegaciones sin valores sensibles.
- Conserva las líneas base históricas. Usa los IDs de la ERS en pruebas y evidencia. No agregues funciones fuera del alcance sin un cambio aprobado.

## Diseño y verificación

- Aplica Impeccable al flujo operativo, Taste Skill a dirección y composición, Emil a feedback y Apple Design a claridad y movimiento. Respeta los flujos V-01 a V-07. Usa los tokens de DESIGN.md y verifica Chrome, foco, teclado y resolución móvil.
- Ejecuta JUnit/JaCoCo, integración con H2, Selenium contra ambos componentes y JMeter no gráfico. Mide al menos 80 % de líneas en servicios y documenta todos los umbrales de la ERS. Anota fallos y limitaciones con versión, revisión, fecha y comando.
- Actualiza IMPLEMENTATION_PLAN.md tras cada fase y DECISIONS.md al adoptar una decisión. Marca implementado o verificado con evidencia identificable. Distingue horas humanas y asistencia de IA.

## Configuración

- SVN local en `lab/svn`, con trunk, branches y tags, para G05. Git conserva su historial y no debe recibir pushes sin autorización. Las revisiones SVN representan cambios reales. Excluye dependencias, bases, salidas de compilación y credenciales.
- Conserva los documentos históricos y genera versiones sucesoras. Verifica el código de la etiqueta final y el respaldo antes de liberar. Nunca registres evidencias, aprobaciones, contribuciones o resultados inexistentes.
