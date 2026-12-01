# Conciliación de dimensionamiento · G04

Actualización del 1 de diciembre de 2026. La frontera funcional permanece definida por ERS v1.0 y CC-01. La separación del frontend y la API cambia la implementación, no los procesos medidos. Se conservan los conteos, métodos, hipótesis y fuentes de la memoria v1.0.

| Magnitud | Resultado reproducido | Cálculo |
|---|---:|---|
| NESMA detallado | 69 UFP | 31 ILF + 0 EIF + 23 EI + 9 EO + 6 EQ |
| COSMIC | 40 CFP | 8 entradas + 10 salidas + 13 lecturas + 9 escrituras |
| Tamaño de entrada COCOMO | 3,657 KLOC | 69 × 53 LOC/FP ÷ 1 000 |
| Esfuerzo nominal | 9,36 persona-mes | 2,4 × 3,657^1,05 |
| Duración nominal | 5,85 meses | 2,5 × esfuerzo^0,38 |
| Una persona, 60 h/mes | 1 498,35 h · 24,97 meses · S/ 37 458,68 | PM × 160 h, capacidad 60 h/mes, S/ 25/h |
| Tres personas, 60 h/mes cada una | 1 723,10 h · 9,57 meses · 40,21 semanas · S/ 43 077,48 | PM × 160 h × 1,15, capacidad 180 h/mes, S/ 25/h |
| Sensibilidad ±20 % de KLOC | S/ 34 079,62 a S/ 52 166,37 | Escenario de tres personas, mismos parámetros |

El modelo usa COCOMO básico orgánico, backfiring Java de 53 LOC/FP y los coeficientes declarados en la memoria original. Next.js introduce código TypeScript no representado por ese factor, por lo que los resultados se conservan como estimación de la línea base y no como medición de SLOC del producto. La duración por capacidad es una aproximación de dedicación, sin una ruta crítica medida.

El registro humano disponible suma 18,5 h en G01, 12 h en G02, 25 h en G03 y 16,5 h en G04. Son 72 horas frente a las 85 presupuestadas para análisis. Las horas posteriores del equipo quedan abiertas hasta que existan registros. La asistencia de IA se documenta por tareas.
