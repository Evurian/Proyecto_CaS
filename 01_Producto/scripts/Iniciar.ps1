param([string]$Base = 'pliego')

$ErrorActionPreference = 'Stop'
if ($Base -notmatch '^[a-zA-Z0-9_-]+$') { throw 'Usa un nombre de base con letras, números, guiones o guiones bajos.' }
$producto = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$runtime = Join-Path $producto 'runtime'
$archivo = Join-Path $runtime 'procesos.json'
New-Item -ItemType Directory -Path $runtime -Force | Out-Null
if (Test-Path -LiteralPath $archivo) { throw 'Ya existe un registro de ejecución. Usa Detener.ps1 antes de iniciar.' }
$backend = Join-Path $producto 'backend/target/pliego-1.0.0.jar'
$frontend = Join-Path $producto 'frontend'
if (!(Test-Path -LiteralPath $backend) -or !(Test-Path -LiteralPath (Join-Path $frontend '.next/BUILD_ID'))) {
    throw 'Ejecuta Instalar.ps1 primero.'
}
$java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/java.exe' } else { (Get-Command java.exe).Source }
$node = (Get-Command node.exe).Source
$db = ((Join-Path $runtime $Base) -replace '\\','/')
$jarEjecucion = Join-Path $runtime 'pliego-ejecutando.jar'
Copy-Item -LiteralPath $backend -Destination $jarEjecucion -Force
$env:NEXT_TELEMETRY_DISABLED = '1'
$command = '-Xmx512m -jar "{0}" --spring.profiles.active=demo "--spring.datasource.url=jdbc:h2:file:{1};LOCK_TIMEOUT=10000"' -f $jarEjecucion,$db
$procesos = @()
try {
    $procesos += Start-Process -WindowStyle Hidden -PassThru -FilePath $java -ArgumentList $command -WorkingDirectory $producto -RedirectStandardOutput (Join-Path $runtime 'backend.log') -RedirectStandardError (Join-Path $runtime 'backend.err')
    $procesos += Start-Process -WindowStyle Hidden -PassThru -FilePath $node -ArgumentList @('node_modules/next/dist/bin/next','start','--hostname','127.0.0.1') -WorkingDirectory $frontend -RedirectStandardOutput (Join-Path $runtime 'frontend.log') -RedirectStandardError (Join-Path $runtime 'frontend.err')
    $procesos | ForEach-Object { @{ Id = $_.Id; Inicio = $_.StartTime.ToFileTimeUtc(); Nombre = $_.ProcessName } } |
        ConvertTo-Json -AsArray | Set-Content -LiteralPath $archivo -Encoding utf8
    for ($intento = 0; $intento -lt 45; $intento++) {
        if ($procesos.Where({ $_.HasExited }).Count) { throw 'Un proceso terminó durante el arranque. Revisa los logs en runtime.' }
        try {
            $estado = Invoke-RestMethod 'http://127.0.0.1:3000/api/estado' -TimeoutSec 2
            if ($estado.estado -eq 'disponible') {
                Write-Output 'Pliego disponible en http://127.0.0.1:3000'
                return
            }
        } catch { Start-Sleep -Seconds 1 }
    }
    throw 'El proxy no respondió a tiempo. Revisa los logs en runtime.'
} catch {
    foreach ($proceso in $procesos) { if (!$proceso.HasExited) { Stop-Process -InputObject $proceso } }
    if (Test-Path -LiteralPath $archivo) { Remove-Item -LiteralPath $archivo }
    throw
}
