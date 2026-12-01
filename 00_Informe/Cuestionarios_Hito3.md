# Cuestionarios aplicados a Pliego

Respuestas al material complementario disponible para PRAC01–05 y PRAC07–09. Las guías de 2025B se usan como preguntas de apoyo. Los mínimos, fechas y evidencias vigentes se toman del enunciado oficial del Hito 3.

## G01. Elicitación

Las fuentes habituales son operadores, responsables de negocio, documentos y registros existentes, observación de tareas y normas aplicables. En Pliego se distinguieron vendedor, administrador y dueño. La entrevista también puede realizarse al encargado de almacén, patrocinador o experto de dominio. El cuestionario es el instrumento con preguntas y la encuesta es el proceso aplicado a una población. Para un mostrador pequeño, una entrevista y un cuestionario de tareas complementan la observación. La evidencia del proyecto declara usuario representado.

## G02. Gestión de requisitos

Las actividades utilizadas fueron identificar, analizar, priorizar, revisar, congelar, tramitar cambios y seguir la verificación por ID. Los documentos versionados conectan CC-01 con RF-06 y RNF-08. El gestor CSV/Markdown funciona con SVN y permite auditar fechas y responsables con poco despliegue. Un gestor colaborativo sería útil si crecieran el equipo o las notificaciones. La proporción de recursos para cambios depende de volatilidad y riesgo. En CC-01 se estimaron 4,5 h-persona para el cambio específico y se conservó la cifra como estimación.

## G03. Procesos e interesados

El mapeo identifica actor, insumo, decisión y salida. El AS-IS describe pedidos y stock manuales como hipótesis de negocio. El TO-BE organiza P1 para registrar, P2 para confirmar y entregar y P3 para reponer. El vendedor tiene alta frecuencia de uso, el administrador alto poder operativo y el docente alto poder sobre aceptación académica. La matriz poder/interés permite ajustar la comunicación según capacidad de decisión y uso o impacto. Su omisión puede causar permisos incorrectos, flujos lentos o una entrega evaluada con expectativas distintas. El SDD v2.0 y la trazabilidad permiten comprobar los cambios de arquitectura.

## G04. Dimensionamiento

Medir temprano ayuda a comparar alternativas y a separar alcance, esfuerzo, plazo y costo. NESMA permite expresar tamaño funcional desde datos y transacciones sin depender del lenguaje. COCOMO es una referencia paramétrica cuyos resultados dependen del tamaño, coeficientes y calibración. El equipo conservó escenarios y sensibilidad y contrasta con las 72 h humanas disponibles, que solo cubren análisis y diseño.

## G05. Configuración

Se recupera cualquier revisión presente en el historial retenido del repositorio o de un respaldo completo. En el proyecto, SVN exportó r4 en un directorio separado. La etiqueta se nombra vMAYOR.MENOR.PARCHE. El flujo ejecutado fue checkout y update, edición en rama, commit, edición en trunk, merge, conflicto, resolución, revisión integrada, y etiqueta de entrega.

## G06. Riesgos

El inventario distingue dependencias, dimensiones y responsables. El riesgo residual describe la exposición prevista después de la salvaguarda. PILAR calcula el riesgo del proyecto y RMAT mantiene perfiles de evaluación, amenazas y protecciones que amplían su biblioteca. Las preguntas particulares requieren el adjunto de G06. La equivalencia de una herramienta alternativa requiere confirmación académica. [Catálogo del fabricante](https://www.pilar-tools.com/es/tools/)

## G07. Pruebas unitarias

Las unitarias verifican comportamiento de una unidad y apoyan confiabilidad y mantenibilidad. En Pliego separan cálculo, stock, estados y validación del entorno HTTP. Son obligatorias para este hito y dan regresión reproducible. Pueden aportar evidencia a modelos que evalúan calidad interna, como los atributos de mantenibilidad y fiabilidad de ISO/IEC 25010. La cobertura localiza código ejecutado, y las aserciones comprueban el resultado.

## G08. Rendimiento

Se miden p95, tasa de error, muestras, transacciones por segundo, CPU y memoria. El protocolo fija versión, entorno y datos, ejecuta JMeter en modo no gráfico, verifica respuestas y compara distribuciones y errores por operación. Los perfiles representan carga esperada, escalada, pico y estabilidad. k6 ofrece una alternativa programable para planificar cargas y aserciones. El enunciado exige JMeter en este proyecto.

## G09. Calidad web

Selenium verifica acciones del operador, estados visibles y el backend integrado. La práctica disponible identifica un cuestionario sin preguntas visibles en el PDF, por lo que se documentan los casos, ejecución y análisis solicitados por el enunciado. Se diferencian regresión del navegador y ensayo humano de usabilidad.
