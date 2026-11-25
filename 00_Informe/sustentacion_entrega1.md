# Resumen de sustentación — Entrega 1

| Campo | Valor |
|---|---|
| Versión | v0.1 |
| Fecha | 2026-11-10 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | borrador |


## Diapositiva 1 — Problema, usuarios y beneficio
- Librería que gestiona pedidos e inventario a mano (cuadernos, WhatsApp): ventas sin stock real, totales erróneos, reposición sin registro *(supuestos a validar)*.
- Usuarios: Vendedor y Administrador; cliente: una librería (usuario representado).
- Beneficio: no vender más de lo disponible, totales correctos, trazabilidad, alerta de stock mínimo, reporte.

## Diapositiva 2 — Alcance
- 3 procesos: P1 Registrar un pedido · P2 Confirmar o rechazar el pedido y registrar su entrega · P3 Reponer inventario.
- 2 roles: Vendedor, Administrador.
- Reglas: cantidad ≤ stock; solo el Administrador confirma; stock nunca negativo; total = Σ precio × cantidad.
- Dentro: catálogo, pedidos, stock, reposición, reporte. Fuera: pagos, facturación real, integraciones, delivery, sucursales, móvil, encargos.

## Diapositiva 3 — Requisitos
- 10 RF (autenticación, roles, productos, catálogo, pedido, regla de stock RF-06, confirmar/rechazar, entrega/anulación, reposición, reporte).
- 8 RNF medibles: p95 ≤ 2 s con 10 usuarios, error ≤ 1 %, hash de contraseñas y 100 % de denegaciones, ≤ 3 min / ≤ 6 pasos, persistencia 100 %, cobertura ≥ 80 %, Chrome, stock nunca negativo (RNF-08).
- Umbrales = exigencias académicas propuestas. 4 conflictos documentados y resueltos.

## Diapositiva 4 — Herramientas, stack y cronograma
- Herramientas (provisional): OSMRT/REM, PlantUML, Moqups, Calc/Excel, SVN (obligatorio), PILAR.
- Stack propuesto: Java, Spring Boot, Maven, H2/PostgreSQL, JUnit 5 + Mockito + JaCoCo, JMeter, Selenium.
- Cronograma: 11-11 alcance · 25-11 segundo entregable · 2-12 entrega final.
