# Proyecto nativo de riesgos de Pliego

El 1 de diciembre de 2026 se ejecutó PILAR Basic 2026.1.1 con el CAR `BASIC_es.car` 2026.1 y la biblioteca INFOSEC incluida. El escenario corresponde a Pliego 1.0.0, código SVN r21, en una estación de demostración con H2 en archivo. Las valoraciones son supuestos del escenario académico.

## Archivos y resultados

- [Pliego.mgr](Pliego.mgr) conserva A01 a A08 y el dominio Base. A01, A02, A03, A04, A05 y A07 tienen valoración propia como activos esenciales. La estación y base H2 (A06, equipo personal) y la bitácora de accesos (A08, clase `D.log`) son activos de soporte. A08 materializa el registro usado por los controles de A03.
- [Exportación XML de valoración](domain_values.xml) contiene las seis valoraciones esenciales de A.2. La escala local 1–5 y la nativa se relacionaron para los niveles usados como 3 → 4 (medio), 4 → 5 (medio alto) y 5 → 7 (alto). Una dimensión sin prioridad se deja en blanco para este escenario.
- [Apertura nativa](../../00_Informe/figuras_final/g06-pilar-proyecto.jpg), [inventario de activos](../../00_Informe/figuras_final/g06-pilar-activos.jpg) y [valoración del dominio](../../00_Informe/figuras_final/g06-pilar-valoracion.jpg) muestran el proyecto y las ventanas A.1 y A.2.
- [Amenazas nativas](../../00_Informe/figuras_final/g06-pilar-amenazas.jpg) muestra once pares en dos activos. La biblioteca aplicó sus valores TSV de degradación y frecuencia. La asignación y los niveles de la [matriz operativa](../analisis_y_tratamiento.md#escenarios-y-salvaguardas) se documentan como estimaciones complementarias.
- [Riesgo potencial](../../00_Informe/figuras_final/g06-pilar-riesgo-potencial.jpg), [residual recomendado](../../00_Informe/figuras_final/g06-pilar-riesgo-residual.jpg) y [comparación por fases en disponibilidad](../../00_Informe/figuras_final/g06-pilar-riesgo-fases.jpg) proceden de A.6. El valor agregado de disponibilidad pasó de 5,4 en potencial a 2,4 en la fase de recomendación «PILAR». La recomendación predice el efecto de las salvaguardas sugeridas. La comparación de disponibilidad muestra 5,4 en actual y objetivo porque esas fases carecen de una evaluación de madurez propia.

| Activo | Pares verificados en A.4 |
|---|---|
| A01 Catálogo y stock | E.15 alteración, E.18 destrucción, A.5 suplantación, A.6 abuso de privilegios, A.11 acceso no autorizado y A.13 repudio |
| A03 Cuentas y sesiones | E.19 fuga, A.5 suplantación, A.6 abuso de privilegios, A.11 acceso no autorizado y A.13 repudio |

## Límite observado

En la evaluación, A.6 mostró las exportaciones HTML, CSV y XML y los controles de guardar e imprimir del mapa deshabilitados. A.2 permitió exportar el XML de valoración. Las capturas de A.6 conservan el cálculo nativo. La evaluación de madurez de actual y objetivo y el informe exportado requieren revisar cada salvaguarda con la licencia que habilite esas operaciones. Los controles de autorización, auditoría, validación y transacciones ya tienen pruebas propias en el producto. [Menú de exportación](../../00_Informe/figuras_final/g06-pilar-exportacion.jpg) · [Mapa en modo evaluación](../../00_Informe/figuras_final/g06-pilar-modo-evaluacion.jpg) · [Manual de informes](https://www.pilar-tools.com/doc/v2026/pilar_basic/help_es/Informestextuales.html)
