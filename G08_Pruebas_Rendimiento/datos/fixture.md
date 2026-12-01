# Datos y perfiles de carga

Las mediciones conservadas de r4 y r6 usaron la base inicial de 16 productos, 2 cuentas, 2 ingresos y 6 pedidos. Para repetirlas con datos equivalentes se debe iniciar el código de su revisión. El perfil demo ampliado de r21 conserva los mismos códigos y precios para estos casos. Cada usuario virtual autentica al Vendedor, conserva la cookie y renueva CSRF después del login. Busca «cien» y comprueba LIB-001. Registra 1 LIB-001, 2 PAP-001 y 1 PAP-003. Se esperan HTTP 201, tres líneas, estado REGISTRADO y S/ 94,00. Se usa un archivo H2 exclusivo.

| Perfil | Horario |
|---|---|
| Carga | 10 usuarios, 300 s con rampa inicial de 30 s |
| Estrés | 10 usuarios de 0 a 540 s, 15 adicionales de 180 a 540 s y 25 adicionales de 360 a 540 s |
| Pico | 10 usuarios de 0 a 300 s y 40 adicionales de 60 a 180 s. Rampa de un segundo para cada grupo |
| Estabilidad | 10 usuarios durante 900 s con rampa inicial de 30 s |
| ERS | 10 usuarios durante 600 s, con rampa inicial de 30 s |
| Diagnóstico | Dos usuarios durante 20 s para comprobar el instrumento |

La tasa por transacción incluye cualquier fallo HTTP o de aserción. Se muestrea CPU del proceso Java normalizada por procesadores lógicos y memoria residente cada cinco segundos.
