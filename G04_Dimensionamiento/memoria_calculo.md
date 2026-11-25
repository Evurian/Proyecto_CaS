# Memoria de Cálculo de Dimensionamiento y Estimación (G04)

| Campo | Valor |
|---|---|
| Versión | v1.0 |
| Fecha | 2026-11-24 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | aprobado |

---

## 1. Introducción y fundamentos metodológicos

La presente memoria técnica detalla las hipótesis, fórmulas, procedimientos de cálculo y resultados obtenidos en el dimensionamiento y estimación del **Sistema de pedidos e inventario para una librería**. Se sustenta en el libro de trabajo auditable `estimacion.xlsx` y mantiene una estricta distinción entre cuatro magnitudes físicas y económicas independientes:
- **Tamaño funcional:** Expresado en Puntos de Función no ajustados (UFP) bajo NESMA y en Puntos de Función COSMIC (CFP).
- **Esfuerzo:** Expresado en Persona-Mes (PM) y en horas de trabajo efectivas.
- **Duración (Plazo):** Expresado en meses de calendario y semanas de proyecto.
- **Costo económico:** Expresado en moneda nacional (Soles - S/).

---

## 2. Medición funcional detallada — Método NESMA (ISO/IEC 24570)

### 2.1 Justificación del tipo de conteo
Se aplicó el **Conteo Detallado** (Detailed FPA) de la guía NESMA versión 2.2, justificado en la existencia de un modelo entidad-relación normalizado (SDD v1.0) y especificaciones detalladas de las transacciones (ERS v1.1).

### 2.2 Funciones de Datos (ILF y EIF)
Las funciones de datos corresponden a agrupaciones lógicas de información mantenidas por la aplicación:
1. `producto` (Catálogo, precios, stock físico y mínimo): 1 RET, 9 DET $\rightarrow$ **Complejidad Baja = 7 FP**.
2. `pedido_con_detalle` (Encabezado `pedido` y líneas `detalle_pedido`): 2 RET, 11 DET $\rightarrow$ **Complejidad Media = 10 FP**.
3. `usuario` (Credenciales hash, roles y estado): 1 RET, 7 DET $\rightarrow$ **Complejidad Baja = 7 FP**.
4. `ingreso_mercaderia` (Registro de reposición y proveedor): 1 RET, 8 DET $\rightarrow$ **Complejidad Baja = 7 FP**.
- **Subtotal ILF:** $7 + 10 + 7 + 7 = \mathbf{31\text{ FP}}$.
- **EIF (External Interface Files):** El sistema es autónomo y no referencia archivos de datos externos mantenidos por terceros $\rightarrow \mathbf{0\text{ FP}}$.

### 2.3 Funciones Transaccionales (EI, EO, EQ)
1. **Entradas Externas (EI):**
   - EI-01 Iniciar sesión / Autenticación (RF-01): 1 FTR, 3 DET $\rightarrow$ Baja = 3 FP.
   - EI-02 Registrar / Modificar producto (RF-03): 1 FTR, 8 DET $\rightarrow$ Media = 4 FP.
   - EI-03 Registrar pedido en mostrador (RF-05, RF-06): 2 FTR, 6 DET $\rightarrow$ Media = 4 FP.
   - EI-04 Confirmar / Rechazar pedido (RF-07): 2 FTR, 4 DET $\rightarrow$ Media = 4 FP.
   - EI-05 Registrar entrega / Anular pedido (RF-08): 2 FTR, 4 DET $\rightarrow$ Media = 4 FP.
   - EI-06 Registrar reposición de mercadería (RF-09): 2 FTR, 6 DET $\rightarrow$ Media = 4 FP.
   - *Subtotal EI:* $3 + 4 + 4 + 4 + 4 + 4 = \mathbf{23\text{ FP}}$.
2. **Salidas Externas (EO):**
   - EO-01 Reporte consolidado de ventas y stock mínimo (RF-10): 3 FTR, 8 DET $\rightarrow$ Media = 5 FP.
   - EO-02 Alerta de quiebre de stock vendible (RF-06 / CC-01): 1 FTR, 3 DET $\rightarrow$ Baja = 4 FP.
   - *Subtotal EO:* $5 + 4 = \mathbf{9\text{ FP}}$.
3. **Consultas Externas (EQ):**
   - EQ-01 Consultar catálogo con filtros (RF-04): 1 FTR, 6 DET $\rightarrow$ Baja = 3 FP.
   - EQ-02 Consultar bandeja de pedidos por estado (RF-07): 2 FTR, 5 DET $\rightarrow$ Baja = 3 FP.
   - *Subtotal EQ:* $3 + 3 = \mathbf{6\text{ FP}}$.

### 2.4 Tamaño Funcional Total NESMA
$$\text{UFP} = \text{ILF} + \text{EIF} + \text{EI} + \text{EO} + \text{EQ} = 31 + 0 + 23 + 9 + 6 = \mathbf{69\text{ Puntos de Función No Ajustados (UFP)}}$$

---

## 3. Medición funcional por movimientos de datos — Método COSMIC (ISO/IEC 19761)

Bajo la norma COSMIC v4.0.2, cada movimiento de datos entre la frontera funcional del usuario y el almacenamiento persistente suma exactamente **1 CFP**:
- **Entradas (E):** Datos ingresados por el usuario.
- **Salidas (X):** Datos emitidos hacia el usuario.
- **Lecturas (R):** Datos leídos del almacenamiento persistente.
- **Escrituras (W):** Datos escritos o actualizados en persistencia.

| ID Proceso | Proceso Funcional | E | X | R | W | Total CFP |
|---|---|:---:|:---:|:---:|:---:|:---:|
| FP-01 | Iniciar sesión / Autenticación (RF-01) | 1 | 2 | 1 | 0 | **4** |
| FP-02 | Consultar catálogo con filtros (RF-04) | 1 | 1 | 1 | 0 | **3** |
| FP-03 | Administrar producto en catálogo (RF-03) | 1 | 1 | 1 | 1 | **4** |
| FP-04 | Registrar pedido en mostrador (RF-05, RF-06) | 1 | 1 | 1 | 2 | **5** |
| FP-05 | Confirmar pedido y débito atómico de stock (RF-07, CC-01) | 1 | 1 | 3 | 2 | **7** |
| FP-06 | Anular pedido y restituir stock (RF-08) | 1 | 1 | 2 | 2 | **6** |
| FP-07 | Registrar reposición de mercadería (RF-09) | 1 | 1 | 1 | 2 | **5** |
| FP-08 | Emitir reporte consolidado de ventas y stock (RF-10) | 1 | 2 | 3 | 0 | **6** |
| **TOTAL** | **Consolidado de movimientos de datos** | **8** | **10** | **13** | **9** | **40 CFP** |

*Conclusión comparativa de tamaño:* El resultado de **40 CFP** refleja fielmente la alta densidad de lecturas ($R=13$) y escrituras ($W=9$) en el ciclo de pedidos y stock, manteniendo unidades desacopladas de NESMA ($69\text{ UFP}$ vs $40\text{ CFP}$).

---

## 4. Estimación paramétrica — COCOMO 81 (Modo Orgánico)

### 4.1 Selección y justificación del modo
Se adopta el **Modo Orgánico** de COCOMO 81 Básico:
- Equipo de desarrollo pequeño y cohesionado (3 integrantes).
- Dominio de aplicación comercial bien comprendido (gestión de librería).
- Entorno de ingeniería familiar y estandarizado (Java 17, Spring Boot, JPA).
- Ausencia de restricciones de hardware empotrado o interfaces críticas de tiempo real estricto.

Coeficientes del Modo Orgánico (Boehm, 1981):
$$a = 2.4 \quad|\quad b = 1.05 \quad|\quad c = 2.5 \quad|\quad d = 0.38$$

### 4.2 Conversión de Puntos de Función a Líneas de Código (Backfiring)
Se emplea el factor de conversión estandarizado por QSM / Capers Jones para el lenguaje **Java** (promedio: **53 LOC por Punto de Función**):
$$\text{LOC} = 69\text{ UFP} \times 53\text{ LOC/FP} = 3,657\text{ Líneas de Código} \implies \mathbf{3.657\text{ KLOC}}$$

### 4.3 Ecuaciones de Esfuerzo y Duración Nominal
1. **Esfuerzo Nominal:**
   $$\text{PM} = a \times (\text{KLOC})^b = 2.4 \times (3.657)^{1.05} \approx \mathbf{9.34\text{ Persona-Mes (PM)}}$$
2. **Duración Nominal de Desarrollo:**
   $$\text{TDEV} = c \times (\text{PM})^d = 2.5 \times (9.34)^{0.38} \approx \mathbf{5.86\text{ Meses}}$$
3. **Personal Promedio Teórico:**
   $$N = \frac{\text{PM}}{\text{TDEV}} = \frac{9.34}{5.86} \approx \mathbf{1.59\text{ Personas}}$$

---

## 5. Modelado de escenarios y estimación de costos

### 5.1 Parámetros declarados por el equipo
- **Jornada estándar:** 160 horas por Persona-Mes (PM).
- **Tarifa horaria:** **S/ 25.00 por hora** (supuesto del equipo para perfil de estudiante de últimos ciclos de Ingeniería de Sistemas en el mercado de Arequipa).
- **Dedicación académica a tiempo parcial:** 60 horas al mes por persona (15 horas semanales de carga de proyecto).
- **Sobrecosto de coordinación para 3 personas:** **+15 % (factor 1.15)** por comunicación, sincronización y control de cambios (Ley de Brooks).

### 5.2 Escenario A — 1 Persona (Desarrollador Único)
- **Esfuerzo:** $9.34\text{ PM} \times 160\text{ h/PM} = \mathbf{1,494.4\text{ horas}}$.
- **Duración nominal a tiempo completo:** $\mathbf{5.86\text{ meses}}$.
- **Duración a tiempo parcial (60 h/mes):** $1,494.4 / 60 \approx \mathbf{24.9\text{ meses}}$ (inviable académicamente).
- **Costo económico total:** $1,494.4\text{ h} \times \text{S/ } 25.00 = \mathbf{S/\ 37,360.00}$.

### 5.3 Escenario B — 3 Personas (Realidad del Proyecto en Equipo)
- **Esfuerzo coordinado (+15%):** $9.34\text{ PM} \times 1.15 = \mathbf{10.74\text{ Persona-Mes}}$.
- **Esfuerzo total en horas:** $10.74\text{ PM} \times 160\text{ h/PM} = \mathbf{1,718.4\text{ horas}}$.
- **Capacidad conjunta del equipo:** $3 \text{ personas} \times 60\text{ h/mes} = \mathbf{180\text{ horas/mes}}$.
- **Duración efectiva:**
  $$\text{Plazo (Meses)} = \frac{1,718.4\text{ h}}{180\text{ h/mes}} \approx \mathbf{9.55\text{ meses}} \implies \mathbf{40.1\text{ semanas}}$$
- **Costo económico total del proyecto:**
  $$\text{Costo Total} = 1,718.4\text{ h} \times \text{S/ } 25.00 = \mathbf{S/\ 42,960.00}$$
- **Costo / Retribución estimada por integrante:** $\mathbf{S/\ 14,320.00}$.

> **Nota metodológica sobre la duración:** No se divide el tiempo nominal simplemente entre 3 ($5.86 / 3 = 1.95$). Se modela explícitamente el sobrecosto de coordinación (+15%), la dedicación real a tiempo parcial de los estudiantes y las dependencias seriales entre el diseño, la codificación y las pruebas automatizadas.

---

## 6. Análisis de sensibilidad ($\pm 20\%$)

Se evaluó la sensibilidad del modelo ante variaciones del $\pm 20\%$ en el tamaño estimado de software (KLOC):

| Escenario | KLOC | Esfuerzo (PM) | Duración 1 pers (Meses) | Duración 3 pers (Semanas) | Costo 3 pers (S/) |
|---|:---:|:---:|:---:|:---:|:---:|
| **-20 % (Tamaño Reducido)** | 2.926 | 7.40 | 5.34 | 31.8 sem | S/ 34,047.88 |
| **Caso Base (Nominal)** | **3.657** | **9.34** | **5.86** | **40.1 sem** | **S/ 42,960.00** |
| **+20 % (Tamaño Ampliado)** | 4.388 | 11.31 | 6.32 | 48.6 sem | S/ 52,028.98 |

*Interpretación:* Una reducción del 20% en código (por ejemplo, mediante reutilización intensiva de Spring Data JPA) reduce el costo del proyecto en S/ 8,912.12; un incremento del 20% elevaría el costo a S/ 52,028.98.

---

## 7. Confrontación con horas reales trabajadas

De acuerdo con el archivo [registro_horas_reales.xlsx](file:///d:/2026_B/Cas/Proyecto/proyecto-calidad/G04_Dimensionamiento/registro_horas_reales.xlsx), el equipo ha registrado un total acumulado de **72.0 horas reales de trabajo** distribuidas en las cuatro guías del Hito 2:
- **G01 Requerimientos:** 18.5 horas reales (frente a 20.0 h presupuestadas).
- **G02 Proceso de requerimientos:** 12.0 horas reales (frente a 15.0 h presupuestadas).
- **G03 Análisis de sistemas:** 25.0 horas reales (frente a 30.0 h presupuestadas).
- **G04 Dimensionamiento:** 16.5 horas reales (frente a 20.0 h presupuestadas).
- **Subtotal Entrega 2:** **72.0 horas reales** vs 85.0 horas presupuestadas para la fase de análisis.

> **Declaración formal de limitación:** Dado que en la Entrega 2 el producto de software **no se construye** y las guías G05 a G09 quedan fuera de este entregable, la confrontación contra horas reales es necesariamente **PARCIAL**. La confrontación final integral se realizará en el Hito 3 tras culminar la implementación y las pruebas unitarias y de rendimiento.
