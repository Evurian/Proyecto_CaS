$ErrorActionPreference = 'Stop'
$archivo = Join-Path $PSScriptRoot '../runtime/procesos.json'
if (!(Test-Path -LiteralPath $archivo)) { Write-Output 'No hay una ejecución registrada.'; return }

foreach ($registro in (Get-Content -LiteralPath $archivo -Raw | ConvertFrom-Json)) {
    $proceso = Get-Process -Id $registro.Id -ErrorAction SilentlyContinue
    if ($proceso -and $proceso.ProcessName -eq $registro.Nombre -and $proceso.StartTime.ToFileTimeUtc() -eq $registro.Inicio) {
        Stop-Process -InputObject $proceso
        $proceso.WaitForExit(10000) | Out-Null
    }
}
Remove-Item -LiteralPath $archivo
Write-Output 'Procesos de Pliego detenidos.'
