# Transiciones del Hito 3

Fecha de ejecución. 1 de diciembre de 2026. Autor técnico de las revisiones locales de esta fase. codex-local. La línea base previa se conserva en historial_requisitos.md y seguimiento_requisitos.csv.

| Requisito | Aprobado → implementado | Implementado → verificado en el Hito 3 |
|---|---|---|
| RF-05 | r4, PedidoService y ApiController. La lógica de importes permanece en Java. r6 agrupa la consulta de productos | PU-16/17 y PI-02 en verify r12. PW-04 y PW-05 en r11 |
| RF-06 | r4, ProductoService.vendible e InventarioService.validarDisponibilidad llamados en P1 y P2 | PU-01–03 y PU-08–10. PU-09 falla sin CC-01 y pasa después de restaurar. PI-03/04 y JMeter de confirmación r6 |
| RF-07 | r4, PedidoService.cambiar coordina estado, justificación y movimiento físico | PU-18/19, PI-03/05, PW-07 y plan RNF-08 |
| RF-09 | r4, InventarioService.reponer en la transacción del producto e ingreso | PU-11–13, PW-09 y persistencia H2 |
| RNF-08 | r4, bloqueos pesimistas y reserva. La optimización r6 se aplica a la lectura durante P1 | PI-03/04/05 y concurrencia JMeter r6. Una confirmación, nueve conflictos esperados, físico final 3 y vendible 0 |

Las revisiones de implementación, las fechas de prueba, los archivos originales y los comandos se consignan en el manifiesto. El cierre académico de los requisitos corresponde a la validación del Hito 3.

## Regresión de CC-01

Línea base v1.0, disponibilidad según stock físico. ERS v1.1, vendible = máx(0, físico − mínimo). Con físico 10 y mínimo 3, la cantidad 8 cruza la reserva. El defecto controlado reintrodujo la fórmula anterior en una exportación local r6 y PU-09 detectó el incumplimiento. Se restauró la fórmula, se ejecutó verify y se probó concurrencia con stock real. CC-01 queda verificada técnicamente. CC-02 conserva la decisión de rechazo. CC-03 se registra como decisión arquitectónica y se comprobó mediante las 11 ejecuciones Selenium sobre la integración real.
