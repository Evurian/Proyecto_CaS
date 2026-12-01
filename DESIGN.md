# Sistema visual de Pliego

Pliego es la aplicación de operación interna de una librería y papelería. El personal de mostrador consulta disponibilidad y registra pedidos. Administración gestiona catálogo, pedidos, ingresos e indicadores.

## Identidad

Tablas y formularios de operación sobre un fondo de papel claro, línea fina y acento verde de tinta. Una barra lateral azul verdosa agrupa el trabajo diario. La marca combina el símbolo PNG suministrado por el equipo, a 64 px en el menú lateral y 104 px en el acceso, con el nombre «Pliego.» en Georgia y un punto verde. La claridad de inventario y estados guía la composición.

| Token | Valor y uso |
|---|---|
| Papel / superficie | `#F5F4EF` para el fondo, `#FFFFFF` para tablas y formularios |
| Tinta / navegación | `#172D28` para títulos, `#132A25` para navegación |
| Acento principal | `#00624C`, texto blanco y foco verde sobre superficies claras |
| Texto auxiliar / borde | `#52615B` para texto, `#DDE3DD` para delimitación |
| Estados | Verde para confirmado y entregado, ámbar para registrado, rojo para rechazado y gris para anulado. Mostrar texto además del color |
| Tipografía | Geist Sans de distribución local para la interfaz, Georgia para títulos puntuales de marca. Números tabulares en importes, cantidades y tablas |
| Ritmo | Unidad de 4 px. Usar 8, 12, 16, 24 y 32 px para separar acciones, filas y secciones |

## Estructura y comportamiento

- V-01 presenta el acceso y mensajes verificables. V-02 y V-03 comparten búsqueda de catálogo y disponibilidad. V-04 es la entrada administrativa. V-05, V-06 y V-07 se alcanzan desde la misma navegación.
- Alinear títulos, filtros y tablas en el mismo eje. Jerarquía de acción primaria y secundaria. Reservar tarjetas para información agrupada que el operador necesita comparar.
- El pedido permite agregar productos directamente desde el catálogo, editar cantidades, identificar una restricción de disponibilidad y continuar con la misma selección. Los totales se reconcilian al guardar.
- Usar etiquetas visibles, foco perceptible, formularios con mensajes junto al campo y avisos anunciados. Diálogos de acciones sensibles identifican el pedido y dejan claro el efecto de la confirmación.
- A 390 px la navegación pasa a un panel compacto y los formularios se apilan. Las tablas tienen un contenedor de desplazamiento localizado. Priorizar la consulta y el registro en escritorio y mantener todas las acciones operables en móvil.
- Transiciones de 120–180 ms en foco, hover y apertura. Los cambios de inventario conservan la estabilidad de la página. Aplicar `prefers-reduced-motion` a las animaciones no esenciales.

Impeccable guía la revisión operativa y el hook. Taste Skill aporta dirección, composición y voz. Emil Design Eng guía feedback y componentes interactivos. Apple Design orienta jerarquía, estabilidad espacial y reducción de movimiento. La ERS y el contrato de API determinan comportamientos y permisos.

## Inicio

La primera vista de ambos roles abre con el acceso a Nuevo pedido, un selector de período y una sola banda de indicadores. El gráfico de actividad ocupa la superficie verde principal y la distribución por estado conserva una leyenda numérica. Los pedidos recientes y las alertas aparecen debajo. La composición se apila en móvil y el gráfico puede desplazarse dentro de su región al consultar rangos largos.

La fecha seleccionada se refleja en el recuento visible y en el foco de una sola barra. Flechas, Inicio y Fin permiten recorrer la serie. La animación se concentra en el trazo inicial de los gráficos y respeta la preferencia de movimiento reducido.
