# Documento de Descripción de Diseño de Software (SDD) — Referencia IEEE Std 1016

| Campo | Valor |
|---|---|
| Versión | v1.0 |
| Fecha | 2026-11-24 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | aprobado |

---

## 1. Introducción y contexto arquitectónico

### 1.1 Propósito
Este documento describe el diseño arquitectónico y detallado del **Sistema de pedidos e inventario para una librería**, sirviendo de puente formal entre la especificación de requisitos (ERS v1.0 / v1.1) y la futura fase de construcción (Hito 3). Se toma como guía metodológica la norma IEEE Std 1016 (sin declarar conformidad total estricta).

### 1.2 Interesados y preocupaciones de diseño
- **Equipo de desarrollo:** Requiere un diseño altamente modular por capas y separación limpia de la lógica de negocio para alcanzar $\geq 80\%$ de cobertura de pruebas en JaCoCo (RNF-06).
- **Evaluador de calidad:** Requiere garantías de concurrencia para asegurar que el stock nunca sea negativo (RNF-08) y tiempos de respuesta sub-segundo bajo carga (RNF-01).
- **Usuarios finales (Vendedor / Administrador):** Precisan interfaces intuitivas de baja fricción cognitiva ($\leq 6$ pasos, RNF-04) y separación segura de funciones (RNF-03).

---

## 2. Vistas del diseño del sistema

### 2.1 Vista de contexto del sistema
El sistema opera de forma autónoma en una red local o estación de trabajo sobre el puerto HTTP 8080. No posee integraciones síncronas con servicios externos de pago o facturación en esta versión.

```
[ Navegador Web Google Chrome ]
              │ (HTTP/JSON - REST / Thymeleaf)
              ▼
┌────────────────────────────────────────────────────────┐
│     Sistema de Pedidos e Inventario (Spring Boot)      │
│  - Controladores Web & REST API                        │
│  - Servicios de Negocio (Transaccionales)              │
│  - Repositorios de Persistencia Spring Data JPA        │
└────────────────────────────────────────────────────────┘
              │ (JDBC Connection Pool HikariCP)
              ▼
[ Base de Datos Relacional: H2 en archivo / PostgreSQL ]
```

---

### 2.2 Vista lógica (Arquitectura en capas)
El software sigue una arquitectura estricta en 3 capas con inversión de dependencias:

1. **Capa de Presentación (`com.libreria.controller`, `com.libreria.dto`):**
   - Controladores web que exponen endpoints HTTP para renderizar vistas web o intercambiar DTOs JSON. Valida entradas mediante Jakarta Bean Validation (`@Valid`, `@NotNull`, `@Min`).
2. **Capa de Lógica de Negocio (`com.libreria.service`):**
   - **Aislamiento de paquete:** Contiene interfaces e implementaciones de servicios (`PedidoService`, `InventarioService`, `ProductoService`). En este paquete se medirá la meta de cobertura $\geq 80\%$ de JaCoCo (RNF-06). Maneja demarcación transaccional con `@Transactional`.
3. **Capa de Persistencia (`com.libreria.repository`, `com.libreria.model`):**
   - Entidades mapeadas con JPA/Hibernate (`Usuario`, `Producto`, `Pedido`, `DetallePedido`, `IngresoMercaderia`) e interfaces `JpaRepository`.

---

### 2.3 Vista de datos (Modelo relacional)
El modelo físico se compone de cinco tablas relacionales normalizadas en 3FN:
1. `usuario`: Credenciales con dispersión criptográfica BCrypt (`password_hash`), rol y estado.
2. `producto`: Catálogo con ISBN, descripción, precio, `stock_fisico` y `stock_minimo`. Restricción a nivel de base de datos: `CHECK (stock_fisico >= 0)` y `CHECK (stock_minimo >= 0)`.
3. `pedido`: Encabezado de orden con fecha, estado (`REGISTRADO`, `CONFIRMADO`, `ENTREGADO`, `RECHAZADO`, `ANULADO`), total y claves foráneas `vendedor_id` y `admin_id`.
4. `detalle_pedido`: Líneas del pedido con cantidad (`CHECK cantidad > 0`), precio unitario al momento de la venta y subtotal.
5. `ingreso_mercaderia`: Historial auditable de reposición con proveedor, costo unitario, costo total y usuario responsable.

---

### 2.4 Vista de interfaz de usuario
Compuesta por 7 pantallas web estándar estructuradas:
- `V-01 Login:` Formulario de credenciales con redirección según rol (RF-01, RF-02).
- `V-02 Catálogo:` Grilla con paginación, filtros en tiempo real y visualización del *stock vendible* (RF-04, RF-06).
- `V-03 Registro de Pedido:` Selector de ítems, adición dinámica con recálculo instantáneo y botón de guardado (RF-05, RNF-04).
- `V-04 Bandeja de Pedidos:` Tabla administrativa para confirmar (con descuento de stock), rechazar (con modal de motivo obligatorio), entregar o anular (RF-07, RF-08).
- `V-05 Gestión de Productos:` Modal CRUD para altas, bajas lógicas y ajuste de stock mínimo (RF-03).
- `V-06 Ingreso de Mercadería:` Formulario de recepción con proveedor, cantidad y costo (RF-09).
- `V-07 Reporte Consolidado:` Filtro de fecha Desde/Hasta con resumen de ventas y alerta de ítems bajo stock mínimo (RF-10).

---

## 3. Decisiones clave de diseño y justificación

| Decisión de diseño | Requisito vinculado | Justificación técnica |
|---|---|---|
| **Bloqueo pesimista en débito de stock** (`PESSIMISTIC_WRITE`) | **RNF-08, RF-07** | Ante pedidos concurrentes sobre el último ítem, una cláusula `SELECT FOR UPDATE` asegura atomicidad estricta y previene carreras críticas, garantizando $0$ casos de stock negativo sin sobrecargar el servidor (Conflicto C-04). |
| **Reserva de stock de seguridad** ($Stock Vendible = Stock F\text{í}sico - Stock M\text{í}nimo$) | **RF-06 (v1.1), CC-01** | Evita agotar existencias de mostrador antes de que arribe el lote de reposición; implementado en `InventarioService.validarDisponibilidad`. |
| **Desacoplamiento de paquete `service`** | **RNF-06** | Facilita pruebas unitarias puras con Mockito sin levantar el contexto completo de Spring ni base de datos real, alcanzando ejecución ultrarrápida y alta cobertura. |
| **Encriptación BCrypt con salt dinámico** | **RNF-03** | Estándar de la industria para almacenamiento irreversible de contraseñas. |
| **Cálculo de total en servidor y cliente** | **RF-05, RNF-04** | El cliente JavaScript calcula el total en pantalla para agilidad en mostrador (≤ 6 pasos); el servidor revalida el cálculo al persistir para prevenir manipulación. |

---

## 4. Stack tecnológico propuesto (Decisión de diseño)
- **Lenguaje:** Java 17 LTS.
- **Framework backend:** Spring Boot 3.x (Spring Web, Spring Security, Spring Data JPA).
- **Motor de persistencia:** H2 Database en modo archivo (desarrollo/evaluación) / PostgreSQL (producción).
- **Front-end:** HTML5, Bootstrap 5 (CSS responsive) y Thymeleaf.
- **Testing:** JUnit 5, Mockito, JaCoCo, Apache JMeter 5.6.3, Selenium WebDriver.
