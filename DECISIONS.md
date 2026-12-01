# Decisiones vigentes

## DA-01 — Aplicación web separada

**Adoptada el 1 de diciembre de 2026 por autorización del usuario del proyecto.** Se retira Thymeleaf y Bootstrap de la implementación nueva. Next.js App Router, React, TypeScript y Tailwind consumen una API REST de Spring Boot. Un proxy de mismo origen mantiene el navegador en un único origen. El backend conserva validación, transacciones y autorizaciones. API y navegador pueden probarse de forma independiente con JMeter y Selenium.

Se evaluaron plantillas del servidor y una SPA independiente con CORS. Las plantillas estaban definidas históricamente en SDD v1.0. La separación autorizada permite un frontend tipado y mantiene las reglas Java bajo JUnit. Un único origen simplifica cookies y CSRF frente a permitir orígenes cruzados. Se registra como cambio arquitectónico actual en G02, sin reemplazar CC-01 ni modificar los criterios funcionales de la ERS.

## DA-02 — Entorno reproducible

Java 17 LTS y Maven preservan la ruta académica. H2 en archivo simplifica la evaluación local y satisface persistencia. PostgreSQL queda como alternativa de despliegue. La fecha local de operación es America/Lima. El servidor Java escucha en loopback y el navegador accede al proxy Next.js. El despliegue fuera de loopback requiere TLS y cookies seguras.

## DF-01 — Catálogo y pedidos

Adoptar max(0, físico − mínimo), cantidades acumuladas por producto y transacción con bloqueo del pedido y productos ordenados por ID. Ambos roles pueden registrar y se conserva el autor real. El precio se fija al registrar y se recalcula en Java. La baja lógica excluye nuevos pedidos y preserva el histórico. La ERS no define el límite del 50 % de capacidad, y CC-02 deja los encargos fuera.

## DF-02 — Reposición y reportes

Un ingreso exige costo y cantidad positivos. Se conserva fecha de confirmación cuando ocurre. El reporte usa fecha de registro para los cinco estados y rango inclusivo en hora local, dado que todos tienen esa fecha. El importe vendido agrega líneas de confirmados y entregados, con el filtro de producto aplicado al detalle. La alerta incluye físico igual al mínimo.

## Validación académica

El enunciado oficial, p. 1, pide cuatro participantes y los documentos históricos acreditan tres. La rúbrica de pp. 8–9 está truncada. G06 compara PILAR y RMAT según la documentación del fabricante. La aprobación de una alternativa a PILAR y las observaciones al gestor se registrarán si el docente las comunica.

## DF-03 — Inicio por rol

El 1 de diciembre de 2026 el usuario solicitó incorporar un panel de inicio al menú lateral. El panel abre para ambos roles y consulta un resumen de lectura. Vendedor recibe pedidos de su propia cuenta. Administrador recibe los totales generales y las alertas. Se reutilizan los criterios de venta e inventario y la fecha de registro de los reportes. Los rangos terminan en la fecha vigente de Lima. La versión histórica de la entrega permanece en la etiqueta r17.
