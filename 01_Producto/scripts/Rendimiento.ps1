param(
    [string[]]$Perfiles = @('carga', 'estres', 'pico', 'estabilidad', 'ers'),
    [ValidateSet('antes','despues','diagnostico')][string]$Etapa,
    [Parameter(Mandatory)][string]$Revision,
    [Parameter(Mandatory)][string]$JMeter,
    [int]$Puerto = 18080,
    [Parameter(Mandatory)][int]$BackendPid
)

$ErrorActionPreference = 'Stop'
$raiz = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$guia = Join-Path $raiz 'G08_Pruebas_Rendimiento'
$destino = if ($Etapa -eq 'diagnostico') { Join-Path $raiz 'lab/diagnostico' } else { Join-Path $guia "resultados_$Etapa" }
$sistema = Get-CimInstance Win32_OperatingSystem
$equipo = Get-CimInstance Win32_ComputerSystem
foreach ($perfil in $Perfiles) {
    $plan = Join-Path $guia "jmx/$perfil.jmx"
    $directorio = Join-Path $destino "$perfil-r$Revision"
    if (Test-Path -LiteralPath $directorio) { throw "Ya existe $directorio. Conserva la evidencia y usa otro identificador." }
    New-Item -ItemType Directory -Path $directorio -Force | Out-Null
    [ordered]@{
        fecha = (Get-Date).ToString('o')
        version = '1.0.0'
        revision = $Revision
        etapa = $Etapa
        perfil = $perfil
        equipo = $equipo.Model
        procesadoresLogicos = $equipo.NumberOfLogicalProcessors
        memoriaBytes = $equipo.TotalPhysicalMemory
        sistema = $sistema.Caption
        red = 'HTTP loopback'
        base = 'H2 archivo, datos demo en copia aislada'
        carga = 'Catálogo y registro consecutivo de tres productos, pausa de 1 s por operación'
        jmeter = '5.6.3'
        comando = "jmeter -n -t $perfil.jmx -Jport=$Puerto -l resultados.jtl -e -o html"
    } | ConvertTo-Json | Set-Content -LiteralPath (Join-Path $directorio 'entorno.json') -Encoding utf8
    $monitor = Start-Job -ScriptBlock {
        param($Proceso, $Destino, $Nucleos)
        $anterior = $null
        do {
            $p = Get-Process -Id $Proceso -ErrorAction SilentlyContinue
            if (!$p) { break }
            $ahora = Get-Date
            $cpu = if ($anterior) {
                [Math]::Round(100 * ($p.CPU - $anterior.Cpu) / (($ahora - $anterior.Hora).TotalSeconds * $Nucleos), 2)
            } else { $null }
            [pscustomobject]@{ Fecha = $ahora.ToString('o'); CPU_Porcentaje = $cpu; Memoria_MiB = [Math]::Round($p.WS / 1MB, 1) } |
                Export-Csv -LiteralPath $Destino -Append -NoTypeInformation -Encoding utf8
            $anterior = @{ Cpu = $p.CPU; Hora = $ahora }
            Start-Sleep -Seconds 5
        } while ($true)
    } -ArgumentList $BackendPid,(Join-Path $directorio 'monitoreo.csv'),$equipo.NumberOfLogicalProcessors
    try {
        & $JMeter -n -t $plan "-Jport=$Puerto" -l (Join-Path $directorio 'resultados.jtl') -e -o (Join-Path $directorio 'html') -j (Join-Path $directorio 'jmeter.log') |
            Tee-Object -FilePath (Join-Path $directorio 'consola.txt')
        if ($LASTEXITCODE -ne 0) { throw "JMeter terminó con código $LASTEXITCODE" }
    } finally {
        Stop-Job $monitor
        Remove-Job $monitor
    }
}
