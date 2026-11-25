# Especificación de Requisitos de Software (ERS) — IEEE Std 830-1998 (Línea Base v1.0)

| Campo | Valor |
|---|---|
| Versión | v1.0 (Línea Base Congelada) |
| Fecha | 2026-11-24 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | aprobado |

---

## 1. Introducción

### 1.1 Propósito
El presente documento constituye la Especificación de Requisitos de Software (ERS) formal del **Sistema de pedidos e inventario para una librería**, desarrollada bajo los lineamientos del estándar IEEE Std 830-1998. Establece la línea base congelada (v1.0) para el diseño del sistema (G03), su dimensionamiento (G04) y el posterior aseguramiento de calidad (G05–G09).

### 1.2 Alcance del producto
El producto de software es una aplicación web autónoma de gestión comercial orientada a una librería y papelería minorista de un solo local.
- **Dentro del alcance:** Catálogo de productos (libros y útiles), registro de pedidos en mostrador, validación estricta de stock disponible, ciclo de confirmación, entrega y anulación por el administrador, registro de ingresos por reposición de mercadería y reporte consolidado de ventas y productos bajo stock mínimo.
- **Fuera del alcance explícito:** Pasarelas de pago electrónico en línea, facturación electrónica tributaria (SUNAT), integración telemática directa con distribuidoras, delivery/despacho a domicilio, gestión multisucursal, aplicación móvil nativa y pedidos por encargo sin stock (ver conflicto C-02).

### 1.3 Definiciones, acrónimos y abreviaturas
| Término | Definición |
|---|---|
| **ERS** | Especificación de Requisitos de Software. |
| **RF / RNF** | Requisito Funcional / Requisito No Funcional. |
| **Stock disponible** | Unidades físicas de un producto presentes en almacén y habilitadas para su venta inmediata. |
| **Stock mínimo** | Umbral de inventario fijado para un producto; cantidades iguales o inferiores activan alerta de reposición. |
| **p95** | Percentil 95: tiempo de respuesta en el cual el 95% de las solicitudes analizadas culminaron exitosamente. |
| **Usuario representado** | Técnica formal aplicada en ausencia de clientes presenciales directos, basada en perfiles representativos y necesidades estándar del negocio librero (ver `elicitacion/05_declaracion_usuario.md`). |
| **Paso operacional** | Interacción discreta del usuario en pantalla que involucra entrada de datos o activación de comando (clic en botón, selección o envío de formulario). |

### 1.4 Referencias
- IEEE Std 830-1998: *Recommended Practice for Software Requirements Specifications*.
- Enunciado del Trabajo Final Integrador de Calidad de Software (UNSA, 2026).
- `00_problema_y_alcance.md`, `conflictos_requisitos.md`, `elicitacion/04_resultados.md`.

### 1.5 Declaración metodológica sobre umbrales
> **Nota académica:** Las cifras de los RNF (p95 $\leq$ 2 s, error $\leq$ 1 %, cobertura $\geq$ 80 %, 10 usuarios concurrentes, tiempo $\leq$ 3 min / $\leq$ 6 pasos) constituyen **exigencias de calidad propuestas por el equipo de desarrollo** para garantizar un producto de alto estándar técnico y permitir la posterior ejecución de pruebas de carga (JMeter) y análisis de cobertura (JaCoCo).

---

## 2. Descripción general

### 2.1 Perspectiva del producto
Sistema de información transaccional web autónomo, ejecutable en entorno local/servidor con base de datos relacional persistente, sin dependencias de servicios externos en nube.

### 2.2 Funciones del producto (Procesos de negocio centrales)
1. **P1 — Registrar un pedido:** Realizado por el Vendedor en mostrador. Consulta catálogo, agrega ítems y verifica disponibilidad.
2. **P2 — Confirmar o rechazar el pedido y registrar su entrega:** Realizado por el Administrador. Revalida stock, descuenta inventario de forma atómica y gestiona la entrega o anulación.
3. **P3 — Reponer inventario:** Realizado por el Administrador. Registra recepción de mercadería de proveedores y actualiza el stock físico disponible.
4. **Soporte y control:** Autenticación por roles, administración de catálogo y emisión de reporte consolidado.

### 2.3 Características de los usuarios
- **Vendedor:** Personal de mostrador con conocimientos básicos de ofimática. Requiere agilidad, búsquedas intuitivas y prevención de errores de cálculo.
- **Administrador:** Responsable del almacén y gestión comercial. Posee privilegios totales sobre productos, inventario, confirmación de pedidos y analítica básica.
- *Los clientes finales no interactúan con el sistema; son atendidos presencialmente por el Vendedor.*

### 2.4 Restricciones generales
- Lenguaje de programación: Java 17+ (LTS) con framework Spring Boot.
- Persistencia relacional entre reinicios (RNF-05) mediante H2 Database (modo archivo) o PostgreSQL.
- Arquitectura por capas desacopladas (Presentación, Servicio de negocio, Acceso a datos).
- Plazo improrrogable de entrega final: 02 de diciembre de 2026.

### 2.5 Reglas de negocio (Línea Base v1.0)
1. **RN-01 (Restricción de disponibilidad):** Ningún pedido puede registrarse ni confirmarse si la cantidad solicitada supera el stock disponible en ese momento.
2. **RN-02 (Separación de roles):** Únicamente el usuario con rol Administrador tiene autorización para confirmar pedidos, anularlos, registrar ingresos de mercadería, gestionar productos y consultar reportes.
3. **RN-03 (No negatividad del inventario):** El stock físico de cualquier producto es estrictamente mayor o igual a cero ($stock \geq 0$) bajo cualquier condición de concurrencia.
4. **RN-04 (Cálculo del importe):** El importe total de un pedido equivale a la sumatoria exacta de los subtotales de sus líneas: $\text{Total} = \sum (\text{precio\_unitario} \times \text{cantidad})$.
5. **RN-05 (Máquina de estados del pedido):** Todo pedido transita por: `registrado` $\rightarrow$ `confirmado` $\rightarrow$ `entregado`. Admite transición a `rechazado` (desde registrado) o `anulado` (desde registrado o confirmado).
6. **RN-06 (Efecto transaccional sobre el stock):** La confirmación de un pedido descuenta las unidades reservadas; la anulación de un pedido previamente confirmado restituye inmediatamente dichas unidades al stock disponible.

---

## 3. Requisitos específicos

### 3.1 Interfaces externas
- **Interfaz de usuario:** Interfaz web responsive HTML5/CSS/JavaScript renderizada para navegador Google Chrome (versión 120 o superior).
- **Interfaz de software:** Conexión JDBC estándar a motor de base de datos relacional compatible ANSI SQL.

### 3.2 Requisitos Funcionales (RF-01 a RF-10)

| ID | Descripción funcional | Fuente | Prior. | Criterio de aceptación observable | Proceso |
|---|---|---|---|---|---|
| **RF-01** | El sistema debe autenticar usuarios mediante nombre de usuario y contraseña encriptada. | Usuario representado (H-05) | Alta | Ingresar credenciales válidas redirige a la vista inicial según rol; credenciales inválidas muestran mensaje de error y no generan sesión activa. | Transversal |
| **RF-02** | El sistema debe restringir el acceso a funcionalidades y vistas según el rol asignado (Vendedor / Administrador). | Usuario representado (H-05) | Alta | La interfaz no muestra menús no autorizados al Vendedor; cualquier intento de acceder directamente por URL a rutas administrativas devuelve denegación de acceso (código 403) y se registra el evento. | Transversal |
| **RF-03** | El Administrador debe poder dar de alta, modificar y dar de baja lógica productos (título, autor, editorial, ISBN/código, categoría, precio, stock inicial, stock mínimo). | Usuario representado (H-03) | Alta | Un producto registrado aparece de inmediato en el catálogo; las modificaciones persisten tras guardarse; un producto dado de baja no puede seleccionarse en nuevos pedidos pero se mantiene en históricos. | Soporte |
| **RF-04** | El usuario debe poder consultar el catálogo de productos con su stock disponible en tiempo real, permitiendo filtros por título, autor, ISBN o categoría. | Usuario representado (H-04) | Alta | Ingresar un término de búsqueda filtra la grilla mostrando coincidencias parciales sin distinción de mayúsculas/minúsculas; muestra el stock disponible actual o el mensaje «Sin resultados». | P1 |
| **RF-05** | El Vendedor debe poder confeccionar un pedido agregando uno o varios productos con sus cantidades, calculando el sistema el importe total automáticamente. | Usuario representado (H-02) | Alta | Al agregar ítems al pedido, la pantalla calcula de inmediato subtotales y el total general sin desfase aritmético; al enviar, el pedido queda guardado con ID único en estado `registrado`. | P1 |
| **RF-06** | El sistema debe impedir registrar o confirmar un pedido cuando la cantidad demandada supere el stock físico disponible del producto. | Usuario representado (H-01) | Alta | Si un producto tiene stock 5 e intenta solicitarse 6, el sistema bloquea la acción con alerta explicativa; al momento de confirmar, se revalida la disponibilidad antes de efectuar el débito. | P1 / P2 |
| **RF-07** | El Administrador debe poder confirmar o rechazar pedidos en estado registrado, exigiendo motivo obligatorio en caso de rechazo y descontando el stock al confirmar. | Usuario representado (H-05) | Alta | Al pulsar confirmar sobre un pedido registrado, el estado pasa a `confirmado` y el inventario del producto disminuye exactamente en la cantidad pedida; rechazar exige texto de motivo no vacío y deja el pedido en `rechazado` sin alterar stock. | P2 |
| **RF-08** | El Administrador debe poder registrar la entrega física de un pedido confirmado y procesar la anulación de pedidos no entregados, restituyendo el stock cuando corresponda. | Usuario representado (H-05) | Media | Un pedido `confirmado` pasa a `entregado` al marcar entrega; anular un pedido `confirmado` lo pasa a `anulado` y repone el stock descontado previamente; pedidos ya entregados no admiten anulación. | P2 |
| **RF-09** | El Administrador debe poder registrar el ingreso de mercadería por reposición (proveedor, producto, cantidad ingresada, costo unitario de compra y fecha), incrementando el stock. | Usuario representado (H-03) | Alta | Registrar el ingreso de $N$ unidades ($N > 0$) sobre un producto con stock $S$ actualiza el inventario inmediatamente a $S + N$ y genera un registro auditable del lote recibido. | P3 |
| **RF-10** | El Administrador debe poder emitir un reporte consolidado de ventas por rango de fechas parametrizable (fecha inicio a fecha fin) filtrable por producto y estado, junto con la lista de ítems bajo stock mínimo. | Usuario representado (H-03) | Media | Al seleccionar un intervalo de fechas, el sistema consolida cantidades vendidas y montos facturados cuadrando al 100% con los pedidos confirmados/entregados del periodo; lista en sección destacada todo ítem con $stock \leq stock\_m\text{í}nimo$. | Reporte |

---

## 3.3 Requisitos No Funcionales (RNF-01 a RNF-08)

| ID | Atributo de calidad | Requisito medible y umbral objetivo | Fuente | Prior. | Método e instrumento de verificación |
|---|---|---|---|---|---|
| **RNF-01** | Rendimiento | Con 10 usuarios concurrentes, el tiempo de respuesta $p_{95}$ para consultar catálogo y registrar pedido no debe superar los 2,0 segundos. | Propuesta de calidad | Alta | Prueba de carga con Apache JMeter (G08), evaluando percentil 95 sobre 100 muestras consecutivas. |
| **RNF-02** | Fiabilidad | Tasa de error de transacciones inferior o igual al 1,0 % durante una prueba de estrés de 10 minutos con carga nominal de 10 hilos concurrentes. | Propuesta de calidad | Alta | Monitor de transacciones y reporte de agregados en Apache JMeter (G08). |
| **RNF-03** | Seguridad | Contraseñas protegidas mediante algoritmo de dispersión criptográfica seguro (BCrypt/PBKDF2); 100 % de intentos de acceso no autorizado a rutas administrativas denegados. | Propuesta de calidad | Alta | Inspección de base de datos (ausencia de texto plano) y pruebas funcionales de denegación con Selenium/JUnit (G07, G09). |
| **RNF-04** | Usabilidad | Un vendedor nuevo debe completar el registro de un pedido de 3 productos en un tiempo $\leq 3,0$ minutos y en no más de 6 pasos operacionales (clics/envíos de formulario). | Propuesta de calidad | Media | Ensayo cronometrado de usabilidad y verificación automatizada de flujo de navegación en Selenium (G09). |
| **RNF-05** | Persistencia | El 100 % de los datos transaccionales y maestros se conservan íntegros tras reiniciar el servicio de aplicación y motor de datos. | Propuesta de calidad | Alta | Prueba automatizada: inserción de datos de prueba, parada y arranque del proceso, y verificación de paridad de registros. |
| **RNF-06** | Mantenibilidad | Cobertura de código en líneas de ejecución $\geq 80,0\,\%$ en el paquete de lógica de negocio (`com.libreria.service`). | Propuesta de calidad | Media | Generación y auditoría de reporte JaCoCo mediante Maven verify en pipeline local (G07). |
| **RNF-07** | Portabilidad | Compatibilidad y visualización correcta y funcional en navegador Google Chrome (versión 120 o superior) sobre sistema operativo de escritorio. | Propuesta de calidad | Media | Ejecución de suite Selenium WebDriver configurada sobre ChromeDriver versión 120+ (G09). |
| **RNF-08** | Integridad concurrente | Cero (0) incidencias de inconsistencia o saldo de inventario negativo ante peticiones de confirmación concurrentes sobre el mismo ítem. | Propuesta de calidad | Alta | Prueba unitaria multi-hilo en JUnit 5 con `ExecutorService` (G07) y prueba de concurrencia en JMeter (G08). |

---

## 4. Apéndices

### Apéndice A — Matriz de conflictos identificados
Refiérase al documento `conflictos_requisitos.md` para el desglose pormenorizado de los cuatro conflictos resueltos:
- **C-01:** Seguridad estricta vs. Usabilidad en mostrador.
- **C-02:** Rechazo estricto sin stock vs. Pedidos por encargo (resuelto dejando encargos fuera de alcance).
- **C-03:** Rapidez al registrar vs. Validación exhaustiva de disponibilidad.
- **C-04:** Integridad atómica del stock vs. Latencia de servicio.

### Apéndice B — Control de evolución (Línea Base congelada)
Esta versión **v1.0** representa la línea base congelada. Cualquier modificación posterior (como la regla de stock de seguridad) se tramita formalmente a través del procedimiento de Solicitud de Cambio (G02) dando origen a la versión **v1.1**.
