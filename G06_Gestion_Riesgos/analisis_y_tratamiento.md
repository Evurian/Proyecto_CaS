# Evaluación de riesgos de Pliego · G06

Inventario y escenarios de preparación para MAGERIT. Las estimaciones son del escenario académico local, con prioridad inicial y residual **previsto**. La escala de esta matriz complementaria no acredita una ejecución de PILAR.

## Activos y dependencias

| ID | Activo | Dependencias | Dimensiones prioritarias y valor 1–5 |
|---|---|---|---|
| A01 | Catálogo y stock | H2, Java, operador | I 5, D 4, T 3 |
| A02 | Pedidos y líneas | A01, identidad, H2 | I 5, D 4, T 5 |
| A03 | Cuentas y sesiones | Spring Security, navegador, datos de usuario | C 5, A 5, T 4 |
| A04 | API y servicios de negocio | Java, red loopback, HikariCP, A01–A03 | D 5, I 5, A 4 |
| A05 | Reposición y reportes | A01, A02, A04 | I 4, T 5, D 3 |
| A06 | Estación y base H2 | Windows, almacenamiento, usuario del equipo | D 5, I 5, C 4 |
| A07 | Fuentes, SVN y evidencias | A06, permisos NTFS y respaldo | I 5, D 4, T 5 |

C confidencialidad, I integridad, D disponibilidad, A autenticidad y T trazabilidad. Valor 1 pérdida menor a 5 impacto grave en operación o evidencia. Frecuencia estimada de 1 excepcional a 5 diaria bajo operación. Degradación de 1 parcial a 5 pérdida total de utilidad en la dimensión seleccionada. Impacto simplificado = valor × degradación / 5. Riesgo = impacto × frecuencia. Prioridad alta desde 12, media desde 6. Residual = mismo cálculo suponiendo la eficacia prevista del tratamiento.

## Escenarios y salvaguardas

| Riesgo, activo y amenaza | V / F / degr. | Impacto / riesgo | Tratamiento, dueño y esfuerzo estimado | Indicador y residual previsto |
|---|---|---|---|---|
| R-01 A03, acceso administrativo indebido | 5 / 3 / 5 | 5 / 15 | Roles y registro de denegación. Administración, 2 h | 100 % de denegaciones en matriz, residual 5 |
| R-02 A05, ingreso con datos inválidos | 4 / 4 / 4 | 3,2 / 12,8 | Validar monto y cantidad en servidor. Desarrollo, 2 h | Cero ingresos inválidos en casos, residual 3,2 |
| R-03 A04, saturación por consultas | 5 / 3 / 4 | 4 / 12 | Medir pool, búsqueda y registro. Calidad, 3 h | p95 y tasa de error de ERS, residual previsto 8 |
| R-04 A02, errores de cantidades o cálculo | 5 / 3 / 4 | 4 / 12 | Cálculo decimal y validación por producto. Desarrollo, 2 h | Cuadre de total y líneas, residual 4 |
| R-05 A01, confirmación concurrente | 5 / 4 / 5 | 5 / 20 | Bloqueo y rollback transaccional. Desarrollo, 4 h | Cero saldo negativo y cero invasión de reserva, residual 5 |
| R-06 A05, conciliación por fecha o producto errónea | 4 / 3 / 4 | 3,2 / 9,6 | Precio de registro y prueba de filtros. Calidad, 2 h | Totales de muestra al 100 %, residual 3,2 |
| R-07 A06, fallo de disco o parada | 5 / 2 / 5 | 5 / 10 | Respaldo fuera del proceso y ensayo de restauración. Configuración, 2 h | Retener registros al reinicio y restauración, residual 5 |
| R-08 A04, regla de negocio sin una prueba útil | 5 / 3 / 4 | 4 / 12 | JUnit, JaCoCo y defecto controlado. Calidad, 3 h | Detectar DC-01 y mantener ≥80 % de líneas, residual 4 |
| R-09 A04, incompatibilidad navegador–proxy | 5 / 2 / 3 | 3 / 6 | ChromeDriver fijado y pruebas de sesión integrada. Calidad, 2 h | Regresión sobre Chrome, residual 3 |
| R-10 A03, uso de sesión en solicitudes cruzadas | 5 / 3 / 5 | 5 / 15 | Token CSRF y cookie HttpOnly SameSite Strict. Desarrollo, 2 h | POST sin token recibe 403, residual 5 |
| R-11 A07, pérdida o divergencia de la línea base | 5 / 3 / 4 | 4 / 12 | SVN, etiqueta y dump verificado. Configuración, 2 h | Checkout y restauración con revisión comprobada, residual 4 |

La fecha objetivo de tratamientos es 2 de diciembre de 2026. Los esfuerzos son supuestos técnicos, no horas trabajadas. Controles implantados verificables según PI-01, PI-02, PI-03 y PI-04 y los resultados de G07. El registro de accesos de la aplicación real muestra 401 para un visitante y 403 para Vendedor al consultar pedidos administrativos. Los indicadores de carga y respaldo se evalúan con las evidencias G08 y G05. [Auditoría de roles](evidencia_controles/auditoria_roles.json)

## PILAR y comparación

PILAR Basic modela los activos, dependencias, amenazas y salvaguardas de un sistema y calcula el riesgo por fase. RMAT 5.5 prepara personalizaciones reutilizables para la biblioteca de PILAR. EVL y EVL+ organizan salvaguardas en perfiles de evaluación, TSV fija valores típicos de frecuencia y degradación por clase de activo y amenaza, y KB añade detalle a las protecciones. La comparación corresponde a las funciones documentadas por el proveedor. Pirani es una alternativa de gestión de riesgos e incidencias cuya equivalencia académica requiere validación.

La ruta histórica `D:\2026_B\Cas\PilarBasic_2026.1` no está disponible. El enlace abreviado de CCN devolvió un error de cadena y nombre de certificado. Se obtuvo PILAR Basic 2026.1.1 directamente del fabricante con HTTPS y se verificó la firma OpenPGP con la huella publicada `4A300953F62C234A0E371CDC189A5FB7D48D125B`. El manual indica cargar el fichero CAR y activar por código, archivo LIC o evaluación de 30 días. Para reproducir el análisis nativo se debe registrar la configuración CAR, ingresar los activos y sus dependencias, asignar valoración y amenazas MAGERIT, definir salvaguardas actuales y objetivo, y guardar tanto el proyecto como los informes de riesgo y riesgo residual.

El 1 de diciembre se modeló el código r21 con Java 17, PILAR Basic 2026.1.1, `BASIC_es.car` y la biblioteca INFOSEC de la instalación. Se guardaron ocho activos en el dominio Base, incluidas la estación H2 y una bitácora técnica adicional. La herramienta seleccionó los pares de amenaza según las clases y los parámetros TSV de su biblioteca. Se extrajo la valoración a XML y se ejecutaron el cálculo potencial y la fase de recomendación PILAR. El modo evaluación deshabilitó la exportación de resultados de riesgo a HTML, CSV y XML, y mostró el mapa gráfico cubierto por la marca de evaluación con sus controles de copia, guardado e impresión deshabilitados. [Proyecto, resultados y límites](proyecto_PILAR/Estado_proyecto.md) · [Registro de instalación](evidencia_controles/procedencia_pilar.json)

Para reproducir el cálculo y obtener la exportación de riesgo completa:

1. Abrir `proyecto_PILAR/Pliego.mgr` con el mismo CAR. Para usar los controles de exportación de riesgo, activar una licencia autorizada que los habilite.
2. En A.1 y A.2, revisar activos, clases, dominio y valoración. Las relaciones operativas se detallan en el inventario de esta guía.
3. En A.4, contrastar los pares de la biblioteca y revisar la frecuencia y degradación sugeridas. La matriz local documenta los escenarios de operación y sus supuestos.
4. En A.5, evaluar la madurez actual y objetivo de las salvaguardas verificadas. En A.6, comparar potencial, actual, objetivo y recomendación. Seleccionar los activos y exportar CSV o un informe textual cuando los controles estén habilitados.
5. Anexar la exportación en G06 y guardar la captura `g06-pilar-riesgo-exportado.png` en `00_Informe/figuras_final`. Registrar fecha, revisión y versión de herramienta.

El procedimiento sigue las opciones de la edición instalada. [Identificación](https://www.pilar-tools.com/doc/v2026/pilar_basic/help_es/ActivosIdentificacion.html) · [Valoración](https://www.pilar-tools.com/doc/v2026/pilar_basic/help_es/ActivosValoracion.html) · [Informes](https://www.pilar-tools.com/doc/v2026/pilar_basic/help_es/Informestextuales.html)

Fuentes metodológicas. [MAGERIT v3, Libro I](https://pilar.ccn-cert.cni.es/docman/documentos/1-magerit-v3-libro-i-metodo/file) · [Distribución de PILAR Basic](https://www.pilar-tools.com/es/tools/pilar_basic/download.html) · [Licencia de PILAR Basic 2026](https://www.pilar-tools.com/doc/v2026/pilar_basic/help_es/Licencia.html) · [Manual RMAT 5.5, sección 1](https://www.pilar-tools.com/doc/rmat/v55/help_en_e_2017-01-02.pdf#page=4)
