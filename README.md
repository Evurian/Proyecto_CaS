# Pliego · Pedidos e inventario para librería y papelería

Trabajo Final Integrador de Calidad de Software, UNSA. La aplicación local incluye Inicio por rol, catálogo, registro de pedidos, confirmación y entrega, reposición y reportes.

## Ejecutar en Windows

Instala Java 17, Maven 3.9, Node.js 22 o superior, PowerShell 7 y Chrome. Configura `JAVA_HOME` para Java 17. Desde la raíz, ejecuta:

```powershell
./01_Producto/scripts/Instalar.ps1
./01_Producto/scripts/Iniciar.ps1
```

Abre `http://127.0.0.1:3000`. El proxy de Next.js conecta con la API Spring en `127.0.0.1:8080`. El archivo H2 de la demo queda en `01_Producto/runtime`. Para reiniciar, ejecuta `Detener.ps1` e `Iniciar.ps1`. Los registros se conservan. `Iniciar.ps1 -Base otro_nombre` crea una base independiente.

Una base de demostración nueva se llena automáticamente con **40 productos, 30 pedidos y 26 ingresos sintéticos**. El lote ampliado agrega una sola vez sus registros a una base de demostración anterior y conserva las operaciones existentes. Sigue la [guía de ejecución para el equipo en Windows 11](GUIA_EJECUCION_WINDOWS.md).

| Cuenta de demo local | Contraseña de ejemplo | Rol |
|---|---|---|
| `administrador` | `PliegoDemoAdmin2026` | Administrador |
| `vendedor` | `PliegoDemoVenta2026` | Vendedor |

Las contraseñas son públicas para la evaluación local y se almacenan con BCrypt. Usar cuentas y configuración propias si se prepara un entorno compartido.

## Pruebas y documentación

- `./01_Producto/scripts/Pruebas.ps1` ejecuta JUnit, integración, JaCoCo y TypeScript. Para Selenium, abre una base de demo aislada y sigue [la guía de regresión](G09_Gestion_Calidad/selenium_suite/LEEME_regresion.md).
- [Manual de usuario](01_Producto/docs/Manual_usuario.md), [manual técnico](01_Producto/docs/Manual_tecnico.md) y [API REST](01_Producto/docs/API.md).
- [Enunciado oficial](00_Informe/Enunciado_Trabajo_Final_Calidad_de_Software.pdf), [plan y estado](IMPLEMENTATION_PLAN.md), [decisiones](DECISIONS.md) y [arquitectura](G03_Analisis_Sistemas/SDD_v2.0.md).
- [Política SVN](G05_Gestion_Configuracion/politica_v1.0.md) y [respaldos restaurables](G05_Gestion_Configuracion/repo_respaldo/Restaurar.md). La etiqueta de publicación es «entrega-final».
- [Informe final en LaTeX](00_Informe/Informe_Final_Pliego.tex), [proyecto completo para Overleaf](00_Informe/Informe_Final_Pliego_Overleaf.zip) y [manifiesto del Hito 3](MANIFIESTO_HITO3.md). El equipo incorporará el PDF de Overleaf a `00_Informe`.
- [Dictamen de liberación del corte actual](G09_Gestion_Calidad/Dictamen_liberacion.md).

## Contexto histórico del Hito 1

| Campo | Valor |
|---|---|
| Versión | v0.1 |
| Fecha | 2026-11-10 |
| Autores | Quispe Huaman Rodrigo Ferdinand, Quispe Marca Edysson Darwin, Salas Aguilar Juan Victor |
| Estado | borrador |


## Proyecto

Trabajo Final Integrador de Calidad de Software. Producto: **Sistema de pedidos e inventario** (aplicación web Java) para una librería.

## Integrantes

- Quispe Huaman Rodrigo Ferdinand
- Quispe Marca Edysson Darwin
- Salas Aguilar Juan Victor

## Estado del hito

**Primer entregable (11-11-2026): validación del alcance con el docente, antes de construir.**
Estado: documentación v0.1 en borrador. No hay código del producto en esta fase. Control de versiones (SVN, G05) fuera de este hito.

## Hitos

| Fecha | Hito |
|---|---|
| 2026-11-11 | Primer entregable: validación del alcance |
| 2026-11-25 | Segundo entregable |
| 2026-12-02 | Entrega final y sustentación |

## Convención de versiones

`vMAYOR.MENOR.PARCHE`. Los documentos usan `v0.1`, `v0.2`…; el producto final será `v1.0.0`.

## Índice de carpetas

| Carpeta | Contenido |
|---|---|
| `00_Informe/` | Informe en LaTeX (fuente .tex y PDF compilado), resumen de sustentación, preguntas al docente |
| `01_Producto/` | Código fuente, base de datos y documentación del producto (vacío en este hito) |
| `G01_Requerimientos/` | Alcance, elicitación, ERS, conflictos, cronograma, herramientas, stack |
| `G02_Proceso_Requerimientos/` | Flujo de estados, historial de requisitos, solicitudes de cambio |
| `G03_Analisis_Sistemas/` | UML y mockups |
| `G04_Dimensionamiento/` | Estimación y registro de horas reales |
| `G05_Gestion_Configuracion/` | Evidencias de SVN (etapa posterior) |
| `G06_Gestion_Riesgos/` | Proyecto PILAR y controles |
| `G07_Pruebas_Unitarias/` | Reportes de ejecución y cobertura |
| `G08_Pruebas_Rendimiento/` | Scripts y resultados JMeter |
| `G09_Gestion_Calidad/` | Suite Selenium y reportes |
| `transversales/` | Matriz de trazabilidad, registro de defectos, fichas de herramientas |
