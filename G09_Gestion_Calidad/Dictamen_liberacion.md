# Dictamen de liberación

**Apto con observaciones para evaluación local.** Producto 1.0.0 · 01/12/2026. La etiqueta SVN `entrega-final` reúne el código probado de r21 y las evidencias. Se conserva la etiqueta histórica `v1.0.0` y el ensayo sobre esa copia restaurada.

- Java en r21. 21 casos unitarios y 10 de integración, 0 fallos o errores, 91,54 % de líneas de servicios (184/201). [XML originales](../G07_Pruebas_Unitarias/reportes_ejecucion/r21)
- Chrome en r21. 12 de 12 casos aprobados, incluidos los tres procesos. Diez registros de tres productos en cinco acciones dieron una media automatizada de 2,603 s. [Resultados y capturas](reportes_y_capturas/r21)
- Persistencia. Se comprobó el reinicio de la línea base y la carga idempotente del conjunto ampliado de datos en el corte actual.
- Rendimiento y confirmaciones concurrentes. RNF-01, RNF-02 y RNF-08 cumplen en las condiciones medidas del código r6.
- Observaciones académicas. PILAR calculó riesgo potencial y residual recomendado. La exportación de riesgo y la madurez de las fases actual y objetivo siguen pendientes. RNF-04 cuenta con medición automatizada y mantiene pendiente el criterio con un vendedor nuevo.

La conclusión se limita a la estación local, los datos de demostración y los ensayos realizados. El estado de cada guía y sus rutas figuran en el informe, la matriz y el manifiesto.
