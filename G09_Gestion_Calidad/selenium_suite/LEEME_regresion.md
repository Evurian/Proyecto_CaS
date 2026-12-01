# Regresión de navegador

Usar una base de demo aislada. Instalar requirements.txt con Python 3.12 y definir CHROME_DRIVER si Selenium Manager no está disponible. La ejecución de campo usa Selenium 4.40.0 con Chrome 158.0.8127.89 y ChromeDriver 158.0.8127.88. Con Next.js y Spring en ejecución, definir PLIEGO_TEST_REVISION y ejecutar `python G09_Gestion_Calidad/selenium_suite/test_pliego.py`.

| ID | Escenario y resultado esperado |
|---|---|
| PW-01 | Un Administrador válido llega a Inicio, ve los indicadores y puede acceder a Pedidos |
| PW-02 | Credenciales incorrectas muestran un error y conservan el acceso |
| PW-03 | Un Vendedor recibe 403 de la API y la interfaz restringe la vista |
| PW-04 | Tres productos producen un pedido con ID y total calculado |
| PW-05 | Un pedido vacío no permite guardado y el formulario bloquea costo cero |
| PW-06 | La búsqueda «cien» devuelve LIB-001 con datos reales |
| PW-07 | Un pedido real se confirma y el mismo pedido pasa a Entregado |
| PW-08 | Tras cerrar sesión, la API devuelve 401 y la interfaz muestra acceso |
| PW-09 | La reposición registra un proveedor único y se lista el ingreso |
| PW-10 | Catálogo administrativo y reporte muestran datos de integración |
| PW-11 | La bandeja abre a 390 px sin desbordamiento global |
| PW-12 | Vendedor ve sus indicadores, cambia el período a 30 días y recorre el gráfico con el teclado a 390 px |

Usar los JSON y las capturas producidas por el ejecutor. Con la misma base aislada, ejecutar `python G09_Gestion_Calidad/selenium_suite/medir_flujo.py` para registrar diez mediciones después de un calentamiento. El cronómetro comienza antes de abrir Nuevo pedido y termina al mostrarse el identificador. Se comprueban cinco acciones de alto nivel. En r21 se observaron 2,603 s de media, 2,572 s de mediana y un intervalo de 2,070 a 3,204 s. RNF-04 requiere además un ensayo cronometrado con un vendedor nuevo. [Mediciones de r21](../reportes_y_capturas/r21/medicion_selenium_rnf04.json)

UI-01 se detectó al revisar la captura preliminar. La columna Estado quedaba recortada en el área inicial de la tabla a 390 px aunque el desplazamiento global ya pasaba PW-11. El cambio prioriza pedido, estado y total en pantallas estrechas. [Antes](../reportes_y_capturas/diagnostico/ui-01-antes.png) · [Después, r11](../reportes_y_capturas/r11/v04-pedidos-movil.png)

Para realizar el ensayo humano, abrir una base aislada e iniciar sesión como Vendedor. Entregar los nombres y cantidades de tres productos que tengan stock vendible y pedir que se registre el pedido. Iniciar el cronómetro al entregar la consigna con la pantalla de nuevo pedido abierta. Detenerlo cuando se muestre el identificador del pedido guardado. Contar adiciones de productos, cambios de cantidad y envíos de formulario como acciones operativas, y anotar las selecciones o correcciones que el participante necesitó. Registrar fecha, versión, revisión, identificador de pedido, tiempo, número de acciones, resultado y observaciones. El criterio es un pedido correcto en un máximo de seis acciones y tres minutos.
