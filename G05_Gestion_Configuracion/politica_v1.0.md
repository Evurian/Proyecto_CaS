# Política de configuración del Hito 3

Aplicación del enunciado oficial, §8. SVN 1.14.5 y cliente TortoiseSVN en Windows. El repositorio central local reside en `lab/svn` y el checkout de `trunk` comparte la raíz del clon Git. `branches` conserva líneas de cambio identificadas y `tags` contiene etiquetas de publicación inmutables por política. GitHub mantiene el repositorio histórico y sirve para comparación.

| Elemento | Fuente controlada |
|---|---|
| Requisitos y cambios | G01, G02, ERS y solicitudes versionadas |
| Diseño y planificación | G03, G04, fuentes UML, hojas editables y decisiones |
| Producto | frontend Next, backend Spring, esquema, scripts, documentación y lockfile |
| Calidad | G06 a G09, suites, catálogos, controles y resultados fechados |
| Publicación | README, informe, trazabilidad, manifiesto y dictamen |

- Cada revisión registra un hito verificable o un cambio identificado. Los autores observados en el log se conservan. La cuenta local `codex-local` identifica la asistencia en esta ejecución.
- Identificar ramas por cambio, por ejemplo `cc01-criterio`. Etiqueta del producto `vMAYOR.MENOR.PARCHE`.
- Para el acceso local mediante `file:` aplican los permisos de escritura NTFS del propietario sobre el repositorio y del operador sobre su checkout. La publicación de acceso compartido requiere un servidor SVN con autenticación y reglas de escritura por grupo. La etiqueta solo se crea desde una revisión aprobada y se trata como inmutable.
- Excluir archivos personales, `node_modules`, `.next`, `target`, resultados temporales, claves y bases locales. Versionar como evidencia solo los resultados reproducibles que se citan.
- Recuperar revisiones en un directorio separado con `svn export -r REV URL/trunk destino`. El respaldo portable se obtiene mediante `svnadmin dump` y se valida mediante `svnadmin load` en un repositorio descartable.

| Alternativa | Modelo y encaje |
|---|---|
| SVN | Centralizado, revisión global, ramas y tags por copia versionada. Elegido para ejecutar G05 y restaurar la entrega académica. |
| Git | Distribuido, preparado para trabajo desconectado. El commit inicial del clon documenta el origen del proyecto. |
| GitHub | Plataforma de alojamiento y colaboración para repositorios Git. El proyecto conserva el remoto histórico. |

Para el manifiesto, registrar la revisión de cambios y la última revisión de contenido en la etiqueta, junto con la fecha, la herramienta y el procedimiento.
