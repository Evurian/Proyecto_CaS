# Defecto controlado DC-01

Base r6 y producto 1.0.0. En una exportación aislada de SVN, sustituir la fórmula de ProductoService.vendible por el stock físico sin reserva. Ejecutar el comando Maven con el selector InventarioServiceTest#pu09BloqueaReservaAunqueAlcanceElFisico. Los datos usan físico 10, mínimo 3 y cantidad 8.

La prueba registró un fallo de aserción porque no se lanzó la excepción exigida. El log falla-pu09.txt y el XML TEST-pu09-fallo.xml conservan el fallo. Restaurar los bytes originales y ejecutar verify. Una primera repetición en r6 detectó además una incompatibilidad del doble de Mockito con el tipo Set usado por la consulta por lotes. Conservar su log junto a la ejecución posterior. La revisión de prueba corrige la representación de la entrada del doble, conserva la aserción de importe y vuelve a ejecutar las 28 pruebas.

No se incorporó la mutación al historial SVN. La evidencia documenta deliberadamente una ejecución inválida y la regresión sobre el código de entrega.
