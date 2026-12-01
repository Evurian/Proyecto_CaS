# Informe final de Pliego

Universidad Nacional de San Agustín de Arequipa · Calidad de Software · Hito 3. Producto 1.0.0 · 01/12/2026. El enunciado oficial fija la sustentación para el 2 de diciembre de 2026.

Integrantes registrados. Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin y Salas Aguilar Juan Victor. Docente tutor. Ing. Jose Rafael Delgado Bastidas.

## 1. Problema, usuarios y alcance

Pliego registra pedidos de mostrador y controla las existencias de libros y papelería de un local. El objetivo es reducir cálculos manuales, evitar ventas por encima de la disponibilidad y facilitar reposiciones y rendición de ventas. Vendedor y Administrador son los dos actores del sistema. El cliente y el proveedor intervienen en la operación física. Se aplican los diez RF y ocho RNF de ERS v1.0 y v1.1. CC-02 mantiene los encargos fuera del alcance.

## 2. Objetivos y organización

La entrega integra requisitos, diseño, configuración, riesgos y verificación sobre un mismo producto. El organigrama de G01 identifica tres integrantes y distribuye responsabilidades de analista, desarrollador, configuración y calidad. El enunciado solicita cuatro participantes. La discrepancia y la rúbrica truncada quedan en el registro de validación docente. Las 72 horas aportadas corresponden a G01–G04.

## 3. Arquitectura y descripción del producto

Next.js App Router, React, TypeScript y Tailwind implementan las siete vistas. Spring Boot expone la API y aplica reglas de negocio, DTO, validación y roles. La aplicación de evaluación usa H2 persistente. El proxy conserva mismo origen, con cookie HttpOnly SameSite Strict, token CSRF y BCrypt. En P2 se bloquea el pedido y luego el conjunto de productos por ID, de modo que estado y débitos se guardan en una única transacción. La reserva de CC-01 se calcula con un mínimo de cero unidades vendibles.

![Bandeja de pedidos](../G09_Gestion_Calidad/reportes_y_capturas/r11/v04-pedidos.png)

## 4. Herramientas y configuración

Java 17.0.18, Maven 3.9.16, Spring Boot 3.5.16, H2 2.3.232, Node 24.14.1, Next.js 16.4.6, React 19.3.1 y Tailwind 4.3.5. Para la validación se utilizaron PlantUML 1.2025.10, SVN 1.14.5, JaCoCo 0.8.14, JMeter 5.6.3 y Selenium 4.40.0 con Chrome 158. La ficha transversal documenta procedencia, dependencias, ejecución, comparaciones y restricciones. Windows usa Webpack con Next.js por la incidencia de Turbopack observada en esta máquina.

## 5. Desarrollo de G01 a G09

### G01 · Requerimientos

Objetivo. Establecer criterios observables. Procedimiento. Revisar ERS y fuentes representadas, conflictos y roles. Resultado. 18 requisitos trazados. Análisis y conclusión. El corpus alcance v0.1, ERS v1.0 y delta v1.1 documenta la evolución. El cliente se modeló como usuario representado y permanecen pendientes las observaciones del docente. Evidencia en G01 y la matriz final.

### G02 · Seguimiento y cambios

Objetivo. Mantener una historia verificable. Procedimiento. Conservar CSV y solicitudes, registrar CC-03 y vincular revisiones. Resultado. RF-06 y RNF-08 incorporaron CC-01 en r4, con pruebas PU-08/09 y PI-03/04. Análisis y conclusión. El defecto controlado reproduce el comportamiento sin reserva y la regresión confirma la regla restaurada. CC-02 conserva su rechazo. CC-03 moderniza arquitectura sin ampliar los RF. Evidencia en los historiales, solicitudes y CSV actualizados.

### G03 · Análisis del sistema

Objetivo. Conectar interesados, arquitectura, clases y flujos. Procedimiento. Actualizar SDD y diagramas para la integración real, más las capturas de V-01–V-07. Resultado. SDD v2.0, fuentes PlantUML y SVG. Análisis y conclusión. Las rutas, clases, tablas y transacciones pueden seguirse al código y sus pruebas. El frontend utiliza el flujo definido en los mockups históricos. Evidencia en G03 y G09.

### G04 · Dimensionamiento

Objetivo. Estimar tamaño, esfuerzo, duración y costo. Procedimiento. Reconstruir los conteos y las fórmulas sin cambiar unidades ni supuestos. Resultado. 69 UFP, 40 CFP y 3,657 KLOC estimadas. COCOMO entrega 9,36 persona-mes. Para tres personas, 40,21 semanas y S/ 43 077,48 con dedicación parcial. Análisis y conclusión. El cálculo no es una medición de SLOC y la comparación de horas queda parcial. Evidencia en la memoria y libro editable v1.1.

### G05 · Configuración

Objetivo. Reconstruir versiones comprobables. Procedimiento. Crear SVN 1.14.5, importar línea base, usar checkout/update, rama y merge. Resultado. Lineamiento y log, conflicto real de texto en el SDD resuelto en r10 y exportación normal de r4. Análisis y conclusión. La etiqueta v1.0.0 se acompaña de un dump portable. SVN complementa al clon Git, cuyo historial se conserva. Evidencia en G05 y el manifiesto final.

### G06 · Riesgos

Objetivo. Tratar riesgos prioritarios. Procedimiento. Identificar siete activos, once escenarios, dimensiones, valoración, salvaguardas y residual previsto. Resultado. Autorización, validación, CSRF, consistencia transaccional y reinicio comprobados con JUnit, HTTP y Chrome. Análisis y conclusión. Se instaló PILAR Basic desde el fabricante y se comparó su propósito con RMAT mediante el manual. El estado del análisis en PILAR figura en G06. La matriz complementaria acompaña las pruebas PI-01 a PI-04.

### G07 · Pruebas Java

Objetivo. Verificar reglas y fallos. Procedimiento. Ejecutar con JUnit, Mockito y JaCoCo, incluyendo un defecto temporal. Resultado. 21 casos unitarios y 7 de integración, 0 fallos o errores en la ejecución de verificación y 90.12 % de líneas (155/172). Análisis y conclusión. PU-09 falló en la copia mutada y el código original se restauró. La cobertura se aplica a todos los servicios. Evidencia en los XML y el HTML de G07.

### G08 · Rendimiento

Objetivo. Medir catálogo y registro HTTP con autenticación y aserciones. Procedimiento. Ejecutar la carga base y los perfiles JMeter con H2 en archivo. Resultado. RNF-01 y RNF-02 se consignan en el dictamen. Análisis y conclusión. La traza midió 3 consultas de producto en r4 y 1 en r6 para tres líneas. La lectura por lote reduce consultas. Las cifras de latencia que se comparan son las observadas, con el mismo perfil y estación, y no demuestran capacidad fuera del entorno local.

- carga-r4 · RF-04 Consultar catálogo · 1414 muestras, p95 4 ms, error 0.00 %, 4.76 trans/s, CPU media del proceso 0.6 % y memoria pico 417.0 MiB.
- carga-r4 · RF-05 Registrar pedido · 1409 muestras, p95 8 ms, error 0.00 %, 4.76 trans/s, CPU media del proceso 0.6 % y memoria pico 417.0 MiB.
- carga-r6 · RF-04 Consultar catálogo · 1413 muestras, p95 5 ms, error 0.00 %, 4.767 trans/s, CPU media del proceso 0.98 % y memoria pico 404.6 MiB. p95 de 100 muestras con diez hilos 5 ms.
- carga-r6 · RF-05 Registrar pedido · 1408 muestras, p95 10 ms, error 0.00 %, 4.768 trans/s, CPU media del proceso 0.98 % y memoria pico 404.6 MiB. p95 de 100 muestras con diez hilos 11 ms.
- ers-r6 · RF-04 Consultar catálogo · 2903 muestras, p95 2 ms, error 0.00 %, 4.863 trans/s, CPU media del proceso 0.08 % y memoria pico 414.5 MiB.
- ers-r6 · RF-05 Registrar pedido · 2896 muestras, p95 2 ms, error 0.00 %, 4.862 trans/s, CPU media del proceso 0.08 % y memoria pico 414.5 MiB.
- estabilidad-r6 · RF-04 Consultar catálogo · 4386 muestras, p95 2 ms, error 0.00 %, 4.887 trans/s, CPU media del proceso 0.09 % y memoria pico 422.9 MiB.
- estabilidad-r6 · RF-05 Registrar pedido · 4379 muestras, p95 2 ms, error 0.00 %, 4.888 trans/s, CPU media del proceso 0.09 % y memoria pico 422.9 MiB.
- estres-r6 · RF-04 Consultar catálogo · 7552 muestras, p95 2 ms, error 0.00 %, 14.069 trans/s, CPU media del proceso 0.52 % y memoria pico 417.1 MiB.
- estres-r6 · RF-05 Registrar pedido · 7505 muestras, p95 4 ms, error 0.00 %, 14.034 trans/s, CPU media del proceso 0.52 % y memoria pico 417.1 MiB.
- pico-r6 · RF-04 Consultar catálogo · 3820 muestras, p95 2 ms, error 0.00 %, 13.009 trans/s, CPU media del proceso 0.33 % y memoria pico 418.0 MiB.
- pico-r6 · RF-05 Registrar pedido · 3800 muestras, p95 3 ms, error 0.00 %, 12.956 trans/s, CPU media del proceso 0.33 % y memoria pico 418.0 MiB.

### G09 · Calidad web

Objetivo. Automatizar aceptación y regresión sobre el producto integrado. Procedimiento. Usar selectores estables, esperas explícitas, credenciales sintéticas y base de regresión aislada con Selenium y Chrome. Resultado. 11/11 aprobados, capturas de las siete vistas y vista móvil. Análisis y conclusión. 5 acciones, 1.287 s en Selenium. El ensayo de usuario nuevo sigue siendo una evidencia independiente. El dictamen se conserva en G09.

## 6. Trazabilidad y resultados consolidados

La matriz de Hito 3 sigue requisitos ERS → diseño → código → pruebas → resultado. El reinicio con H2 en archivo comparó productos, pedidos, detalle, ingresos y autenticación de ambos roles con resultado aprobado. La prueba de reserva concurrente obtuvo resultado aprobado. Los reportes de herramientas preservan su revisión y fecha.

## 7. Evaluación y liberación

**Apto con observaciones para evaluación local.** Pendientes de evidencia académica en PILAR y ensayo humano de RNF-04. El dictamen de producto y el cierre académico se sujetan a la evidencia que se entrega.

## 8. Conclusiones y mejoras

El producto ejecuta P1, P2 y P3 sobre el mismo inventario. La reserva, las transiciones y los importes históricos son verificables. Quedan la revisión docente, la ejecución nativa de PILAR y el ensayo humano. Las mejoras futuras se registran con control de cambios.

## 9. Referencias y anexos

Enunciado del Trabajo Final Integrador, ERS v1.0/v1.1, SDD v1.0/v2.0, manuales del producto y fichas de herramientas. Consultar los cuestionarios, el manifiesto de evidencias, la matriz, el registro de defectos, el respaldo SVN y la declaración de componentes y asistencia de IA.
