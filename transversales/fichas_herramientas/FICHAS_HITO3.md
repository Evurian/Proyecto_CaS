# Fichas y comparaciones del Hito 3

Las fichas históricas mantienen la selección y procedimientos de G01 a G04. Esta actualización registra los componentes y las versiones observadas en el Hito 3.

| Área y herramienta | Versión y procedencia | Instalación y ejecución | Salida y límites |
|---|---|---|---|
| G01–G02 CSV + Markdown | CSV UTF-8, RFC 4180, editor de texto | Sin instalación especial. Actualizar estados y conciliar IDs del historial | Seguimiento CSV y solicitudes versionadas. Aceptación docente de la equivalencia pendiente |
| G03 PlantUML | 1.2025.10 desde Maven Central, GPL/Apache según distribución | JDK 17. Ejecutar java -jar plantuml.jar -charset UTF-8 -tsvg sobre fuentes; usar layout Smetana en diagramas estructurales | SVG y fuentes. Comparar diagrams.net para edición visual |
| G04 Excel/Calc | Las fichas de Entrega 2 documentan Excel 365 y Calc 24.x. Reconciliación con openpyxl del runtime Codex | Abrir XLSX y recalcular. El guion reconciliar.py conserva fórmulas | Libro editable. Resultados comprobados de forma independiente con los parámetros documentados |
| G05 SVN y TortoiseSVN | Subversion 1.14.5, Apache 2.0 y cliente Windows GPL | svnadmin create y svn import, checkout, update, merge, export, dump y load | Evidencias y respaldo portable. La GUI TortoiseSVN está instalada, las operaciones se ejecutaron con su CLI SVN |
| G06 PILAR Basic | 2026.1.1 del fabricante, firma OpenPGP de distribución comprobada | Java 8+, instalador Windows, fichero CAR y licencia o evaluación | Inventario complementario, controles verificados y estado de ejecución en G06 |
| G07 JUnit y JaCoCo | JUnit Jupiter 5.12.2, ejecutor Surefire 3.5.6, JaCoCo 0.8.14 | JDK 17 y Maven 3.9.16. Ejecutar verify | XML de Surefire y HTML/CSV/XML de cobertura |
| G08 Apache JMeter | 5.6.3, binario oficial Apache con SHA-512 comprobado | Java 17. Rendimiento.ps1 ejecuta jmeter -n y monitorea proceso Java en PowerShell | JMX, JTL, reporte HTML, estadísticas y CSV de CPU/memoria |
| G09 Selenium / Chrome | Selenium 4.40.0, Chrome 158.0.8127.89 y ChromeDriver 158.0.8127.88 | Python y WebDriver compatibles. requirements.txt y test_pliego.py | JSON de ejecución, capturas y dictamen |

## Opciones por guía

| Guía | Opción adoptada o prevista | Alternativa evaluada |
|---|---|---|
| G01 | ERS Markdown versionada y criterios observables | REM, herramienta especializada con interfaz propia y exportación |
| G02 | Hoja de seguimiento CSV/Markdown, historial y solicitudes por ID | OSMRT, gestor con motor de datos y mayor instalación |
| G03 | PlantUML editable con SVG, mockups y vistas Next verificadas en Chrome | diagrams.net y Moqups para edición visual y prototipos |
| G04 | Excel/Calc interoperables para fórmulas | Excel tiene soporte institucional declarado y Calc ofrece alternativa local libre. openpyxl automatiza conciliación y debe complementarse con recálculo verificable |
| G05 | SVN obligatorio, centralizado y con revisión global | Git como VCS distribuido y GitHub como alojamiento. Evidencia en la política y log SVN |
| G06 | PILAR, dependencias y cálculo de riesgo MAGERIT | RMAT prepara los perfiles EVL, TSV y KB. Pirani y RiskyProject requieren demostrar equivalencia en dependencias, degradación y exportación |

Entorno del producto. Java 17.0.18, Spring Boot 3.5.16, Hibernate 6.6.53.Final, H2 2.3.232 y HikariCP gestionado por el BOM. Node.js 24.14.1, npm 11.11.0, Next.js 16.4.6, React 19.3.1 y Tailwind 4.3.5. Los manifiestos fijan las dependencias. Se emplea Webpack para Next.js en Windows tras el error repetido de Turbopack al crear el proceso de PostCSS.
