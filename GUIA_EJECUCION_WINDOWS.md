# Guía de ejecución de Pliego en Windows 11

Cada integrante puede levantar su propia instancia local a partir del repositorio de GitHub. Pliego abre en el puerto 3000, usa Spring Boot en el 8080 y prepara automáticamente la base H2 con 40 productos, 30 pedidos y 26 ingresos sintéticos al iniciar por primera vez.

## 1. Preparar el equipo

| Herramienta | Qué instalar |
|---|---|
| Git para Windows | [Instalador oficial](https://git-scm.com/install/windows) |
| PowerShell 7 | [Instalación para Windows](https://learn.microsoft.com/powershell/scripting/install/install-powershell-on-windows) |
| JDK 17 | Elegir el paquete **JDK** de Windows para la arquitectura del equipo. [Eclipse Temurin 17](https://adoptium.net/temurin/releases/?version=17&os=windows) |
| Apache Maven 3.9.x | Descargar y extraer el ZIP binario. Agregar la carpeta `bin` de Maven a `Path`. [Instalación oficial](https://maven.apache.org/install.html) |
| Node.js 24 LTS | Preferir esta versión, que se verificó con Pliego. El instalador incluye npm. [Descargas oficiales](https://nodejs.org/en/download) |

En las variables de entorno de Windows, configura `JAVA_HOME` con la carpeta del JDK 17, por ejemplo `C:\Program Files\Java\jdk-17.0.18`. Agrega `%JAVA_HOME%\bin` a `Path`. Abre una terminal nueva de **PowerShell 7** y comprueba que las herramientas estén disponibles.

```powershell
$PSVersionTable.PSVersion
git --version
java -version
mvn.cmd -version
node --version
npm.cmd --version
```

`java -version` y la línea `Java version` de Maven deben indicar Java 17. Si aparece otra versión, corrige `JAVA_HOME` y el orden de las entradas de Java en `Path`, y vuelve a abrir la terminal.

## 2. Clonar desde GitHub

```powershell
New-Item -ItemType Directory -Path "$env:USERPROFILE\proyectos" -Force | Out-Null
Set-Location "$env:USERPROFILE\proyectos"
git clone https://github.com/Evurian/Proyecto_CaS.git
Set-Location Proyecto_CaS
```

Si GitHub solicita autenticación, utiliza la cuenta con acceso al repositorio. Los comandos siguientes se ejecutan desde la raíz del clon, donde está `README.md`.

## 3. Instalar y arrancar

```powershell
./01_Producto/scripts/Instalar.ps1
```

Espera a que termine la instalación. La primera ejecución necesita Internet para descargar dependencias de npm y Maven. El script compila el frontend y el backend y ejecuta las pruebas Java.

```powershell
./01_Producto/scripts/Iniciar.ps1
```

Cuando aparezca `Pliego disponible`, abre [http://127.0.0.1:3000](http://127.0.0.1:3000/) en el navegador. Usa estas cuentas de demostración para entrar al módulo **Inicio**.

| Rol | Usuario | Contraseña de demostración local |
|---|---|---|
| Administrador | `administrador` | `PliegoDemoAdmin2026` |
| Vendedor | `vendedor` | `PliegoDemoVenta2026` |

Administración muestra ventas, pedidos generales y alertas de stock. Vendedor ve sus propios pedidos y puede registrar uno desde **Nuevo pedido**.

## 4. Detener, reanudar y actualizar

Para detener ambos servicios, ejecuta lo siguiente.

```powershell
./01_Producto/scripts/Detener.ps1
```

Para reanudar el trabajo, ejecuta `./01_Producto/scripts/Iniciar.ps1` nuevamente. Los cambios de la base predeterminada quedan en `01_Producto/runtime/pliego.mv.db`. Una base anterior recibe el lote ampliado una sola vez. Para hacer pruebas con una base separada, detén la instancia y arranca con `./01_Producto/scripts/Iniciar.ps1 -Base pruebas`. Reutiliza el mismo nombre al reanudar esa base.

Cuando el equipo publique una actualización en GitHub, detén los servicios, actualiza tu rama con `git pull --ff-only`, ejecuta `Instalar.ps1` de nuevo y luego `Iniciar.ps1`. Si Git informa que hay cambios locales o que la rama divergió, resuélvelos antes de seguir.

## 5. Si algo falla

- **PowerShell indica que la ejecución de scripts está deshabilitada.** En el equipo personal, prueba `Set-ExecutionPolicy -Scope Process -ExecutionPolicy RemoteSigned` en esa terminal. En un equipo administrado, consulta al responsable de TI si una política de la organización bloquea el cambio.
- **El puerto 3000 o 8080 está ocupado.** Comprueba qué proceso lo usa con `Get-NetTCPConnection -State Listen -LocalPort 3000,8080 -ErrorAction SilentlyContinue`. Si corresponde a otra ejecución de Pliego, detenla desde su propio clon antes de continuar.
- **Aparece «Ya existe un registro de ejecución».** Ejecuta `Detener.ps1` desde el mismo clon y vuelve a iniciar.
- **Falla la instalación.** Revisa las versiones de la sección 1 y la primera causa que aparezca en la terminal. Si falla una descarga, comprueba el acceso a los repositorios de npm o Maven.
- **La página no carga después del arranque.** Verifica si el proxy responde y revisa los logs de los dos procesos.

```powershell
Invoke-RestMethod 'http://127.0.0.1:3000/api/estado'
Get-Content ./01_Producto/runtime/backend.log -Tail 30
Get-Content ./01_Producto/runtime/backend.err -Tail 30
Get-Content ./01_Producto/runtime/frontend.log -Tail 30
Get-Content ./01_Producto/runtime/frontend.err -Tail 30
```

La comprobación devuelve `estado: disponible` cuando ambos componentes están conectados. Si el problema continúa, comparte con el equipo el comando que falló y el primer mensaje de error.
