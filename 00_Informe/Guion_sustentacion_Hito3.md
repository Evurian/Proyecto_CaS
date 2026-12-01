# Sustentación de Pliego · 20 minutos

Distribución del enunciado oficial, §11. Preparar Chrome, servidor Next y API Spring con una base de demostración independiente. Abrir el informe, la matriz, los reportes y la etiqueta SVN. Usar las cuentas de demostración descritas en el README.

| Minutos | Demostración | Evidencia |
|---|---|---|
| 0–3 | Explicar el problema del mostrador, los dos roles, P1–P3 y el alcance. Mostrar la estructura Next.js, proxy y Spring Boot. | ERS v1.0/v1.1, SDD v2.0, V-01 y V-02 |
| 3–9 | Como Vendedor, registrar un pedido de tres productos y anotar el total e ID. Como Administrador, localizarlo, confirmarlo y entregarlo. Verificar existencias y registrar un ingreso con costo positivo. Buscar el pedido y el ingreso en Reportes. | V-03 a V-07, RF-04 a RF-10, PW-04/07/09/10 |
| 9–15 | Explicar CC-01 con físico 10 y mínimo 3. Mostrar el fallo de PU-09 y la suite restaurada. Demostrar la recuperación de r4 desde el respaldo a un destino separado. | CC-01, defecto controlado, JaCoCo, log y respaldo SVN |
| 15–20 | Explicar p95 de carga, la carrera de confirmaciones, persistencia, cobertura y la diferencia entre la traza SQL y la latencia medida. Mostrar los controles de riesgo y los asuntos pendientes que figuran en el dictamen. | G06, G07, G08, G09 y dictamen |

Ante una repetición de pruebas, definir primero la revisión y el alcance. Para una comprobación breve usar una prueba de negocio específica o el JMX `smoke`. Los cuatro perfiles completos conservan sus tiempos y resultados originales en G08.
