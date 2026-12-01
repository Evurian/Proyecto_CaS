# Manual técnico · Pliego

Java 17 y Maven 3.9, Node.js 22 o superior y npm. Windows PowerShell y Chrome de escritorio. El backend escucha en loopback en 8080. El frontend escucha en 3000 y reenvía /api a Spring. El esquema ejecutado al arrancar está en db/schema.sql. Hibernate valida el esquema. El perfil demo crea 40 productos, 30 pedidos y 26 ingresos sintéticos en H2. La tabla técnica `demo_lote` registra la aplicación del lote ampliado dentro de la misma transacción. Una base anterior recibe el lote una vez y conserva sus registros.

## Operación

Desde la raíz del proyecto, ejecutar los scripts Instalar.ps1, Iniciar.ps1, Pruebas.ps1 y Detener.ps1 de 01_Producto/scripts. Los procesos y las bases locales se guardan en 01_Producto/runtime. Separa la base de Selenium, la de JMeter y la que se usa para demostrar. Para copiar un respaldo H2, detener Java primero, copiar el archivo y probar el arranque con la copia en otro directorio.

El servidor usa PLIEGO_DB_PATH, PLIEGO_DB_PASSWORD, PLIEGO_API_PORT y PLIEGO_SECURE_COOKIE. PLIEGO_API_ORIGIN se aplica al compilar el frontend si cambia el proxy. Las credenciales de ejemplo solo se siembran en el perfil demo. Usa secretos externos y TLS al preparar un despliegue compartido.

## Estructura y soporte

G07 contiene el catálogo y resultados JUnit/JaCoCo. G08 conserva el plan y perfil de carga y G09 contiene la regresión Selenium. Los permisos y códigos de respuesta se describen en API.md. Si el puerto está ocupado, comprueba qué aplicación lo utiliza antes de iniciar una segunda copia.
