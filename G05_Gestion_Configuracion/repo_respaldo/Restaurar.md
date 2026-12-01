# Restaurar el repositorio SVN de Pliego

El archivo de publicación contiene el historial de trunk, branches y tags. El respaldo original de la etiqueta v1.0.0 se conserva para repetir el ensayo de la línea base. [Verificación del corte actual](../evidencias/verificacion_respaldo-entrega-final.json) · [Verificación de v1.0.0](../evidencias/verificacion_respaldo.json).

Requiere SVN 1.14, PowerShell 7 y espacio local libre para el dump descomprimido. Desde esta carpeta, selecciona un destino nuevo al margen del SVN existente.

```powershell
$etiqueta = 'entrega-final'
$archivo = "pliego-$etiqueta.svndump.gz"
Get-FileHash $archivo -Algorithm SHA256
$destino = Join-Path $PWD 'svn-recuperado'
$dump = Join-Path $PWD "pliego-$etiqueta.svndump"
if ((Test-Path $destino) -or (Test-Path $dump)) { throw 'Elige un destino nuevo.' }
$entrada = [IO.File]::OpenRead((Join-Path $PWD $archivo))
try {
    $gzip = [IO.Compression.GZipStream]::new($entrada, [IO.Compression.CompressionMode]::Decompress)
    try {
        $salida = [IO.File]::Create($dump)
        try { $gzip.CopyTo($salida) } finally { $salida.Dispose() }
    } finally { $gzip.Dispose() }
} finally { $entrada.Dispose() }
svnadmin create $destino
if ($LASTEXITCODE) { throw 'No se pudo crear el repositorio de destino.' }
svnadmin load $destino --file $dump
if ($LASTEXITCODE) { throw 'No se pudo restaurar el historial.' }
svnlook youngest $destino
svnlook tree $destino "tags/$etiqueta" --non-recursive
$url = ([uri]$destino).AbsoluteUri
svn export "$url/tags/$etiqueta" "./pliego-$etiqueta"
```

Para restaurar el ensayo histórico, sustituye el valor de `$etiqueta` por `v1.0.0` y elige otro destino. El directorio exportado permite iniciar el producto según su README. G08 contiene datos de carga y G09 capturas de una base aislada. La base de demostración se genera en cada entorno a partir de las fuentes.
