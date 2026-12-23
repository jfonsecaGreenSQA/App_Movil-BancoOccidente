<#
.SYNOPSIS
  Levanta el túnel BrowserStack Local del proyecto ATM App BancoOccidente.

.DESCRIPTION
  Con --force-local todo el tráfico del celular de BrowserStack sale por este equipo (o por su VPN), cuya IP
  es la autorizada en el ambiente de pruebas. Descarga el binario oficial la primera vez en tools\.
  La Access Key se entrega en un archivo temporal (se borra al cerrar), nunca por línea de comandos.
  Deje esta ventana abierta durante la ejecución; Ctrl+C cierra el túnel.

.EXAMPLE
  powershell -ExecutionPolicy Bypass -File scripts\browserstack-tunel.ps1
#>
param(
    [string]$Identificador = "ATMBancoOccidente"
)

$ErrorActionPreference = "Stop"
. "$PSScriptRoot\browserstack-comun.ps1"
$credenciales = Obtener-CredencialesBrowserStack

$carpeta = Join-Path $script:RaizProyecto "tools\browserstack-local"
$binario = Join-Path $carpeta "BrowserStackLocal.exe"
if (-not (Test-Path $binario)) {
    New-Item -ItemType Directory -Force $carpeta | Out-Null
    $zip = Join-Path $carpeta "BrowserStackLocal-win32.zip"
    Write-Host "Descargando BrowserStack Local (binario oficial)..."
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    Invoke-WebRequest -UseBasicParsing "https://www.browserstack.com/browserstack-local/BrowserStackLocal-win32.zip" -OutFile $zip
    Expand-Archive -Force $zip $carpeta
    Remove-Item $zip
}

Write-Host "Iniciando túnel '$Identificador' con --force-local (todo el tráfico sale por este equipo)..."
# La Access Key va en un YAML temporal (tools\ está en .gitignore) para no exponerla en la lista de procesos
$configuracion = Join-Path $carpeta "local_testing.yml"
Set-Content -Path $configuracion -Value "key: $($credenciales.Llave)" -Encoding ASCII
try {
    & $binario --config-file $configuracion --force-local --local-identifier $Identificador --disable-dashboard
} finally {
    Remove-Item $configuracion -ErrorAction SilentlyContinue
}
