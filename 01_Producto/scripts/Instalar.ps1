param([switch]$SinPruebas)

$ErrorActionPreference = 'Stop'
$producto = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$env:NEXT_TELEMETRY_DISABLED = '1'
foreach ($nombre in 'java.exe','mvn.cmd','node.exe','npm.cmd') {
    if (!(Get-Command $nombre -ErrorAction SilentlyContinue)) { throw "Falta $nombre en PATH." }
}
Push-Location (Join-Path $producto 'frontend')
try {
    npm.cmd ci --no-audit --no-fund
    if ($LASTEXITCODE) { throw 'npm ci falló.' }
    npm.cmd run build
    if ($LASTEXITCODE) { throw 'La compilación de Next.js falló.' }
} finally { Pop-Location }
Push-Location (Join-Path $producto 'backend')
try {
    if ($SinPruebas) { mvn.cmd -B -DskipTests package }
    else { mvn.cmd -B verify }
    if ($LASTEXITCODE) { throw 'La construcción Maven falló.' }
} finally { Pop-Location }
