param([switch]$Web, [string]$Python = 'python.exe', [string]$Revision = 'local')

$ErrorActionPreference = 'Stop'
$producto = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
Push-Location (Join-Path $producto 'backend')
try {
    mvn.cmd -B verify
    if ($LASTEXITCODE) { throw 'Falló la suite Java o la cobertura.' }
} finally { Pop-Location }
Push-Location (Join-Path $producto 'frontend')
try {
    npm.cmd run typecheck
    if ($LASTEXITCODE) { throw 'Falló la comprobación de tipos.' }
} finally { Pop-Location }
if ($Web) {
    $raiz = Split-Path -Parent $producto
    $env:PLIEGO_TEST_REVISION = $Revision
    & $Python -B (Join-Path $raiz 'G09_Gestion_Calidad/selenium_suite/test_pliego.py')
    if ($LASTEXITCODE) { throw 'La regresión web registró fallos.' }
}
