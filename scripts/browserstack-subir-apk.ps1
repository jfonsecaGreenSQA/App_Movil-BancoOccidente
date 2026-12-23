<#
.SYNOPSIS
  Sube el APK a BrowserStack App Automate con el custom_id del proyecto ATM App BancoOccidente.

.DESCRIPTION
  Lee las credenciales de config/browserstack.local.properties (o de las variables de entorno
  BROWSERSTACK_USERNAME / BROWSERSTACK_ACCESS_KEY). Nunca imprime ni pasa las credenciales por línea
  de comandos. Las ejecuciones usan browserstack.app=<custom_id>, es decir, siempre la última versión subida.

.EXAMPLE
  powershell -ExecutionPolicy Bypass -File scripts\browserstack-subir-apk.ps1 -Apk .\20261202-regressions-RX-5390-google.apk
#>
param(
    [Parameter(Mandatory = $true)][string]$Apk,
    [string]$CustomId = "ATMBancoOccidente"
)

$ErrorActionPreference = "Stop"
. "$PSScriptRoot\browserstack-comun.ps1"
$credenciales = Obtener-CredencialesBrowserStack
$usuario = $credenciales.Usuario
$llave = $credenciales.Llave

$rutaApk = (Resolve-Path $Apk).Path
Write-Host "Subiendo $(Split-Path -Leaf $rutaApk) ($([math]::Round((Get-Item $rutaApk).Length / 1MB, 1)) MB) con custom_id '$CustomId'..."

Add-Type -AssemblyName System.Net.Http
$cliente = New-Object System.Net.Http.HttpClient
$cliente.Timeout = [TimeSpan]::FromMinutes(15)
$basico = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("${usuario}:${llave}"))
$cliente.DefaultRequestHeaders.Authorization = New-Object System.Net.Http.Headers.AuthenticationHeaderValue("Basic", $basico)

$contenido = New-Object System.Net.Http.MultipartFormDataContent
$flujo = [System.IO.File]::OpenRead($rutaApk)
try {
    $archivo = New-Object System.Net.Http.StreamContent($flujo)
    $archivo.Headers.ContentType = [System.Net.Http.Headers.MediaTypeHeaderValue]::Parse("application/vnd.android.package-archive")
    $contenido.Add($archivo, "file", (Split-Path -Leaf $rutaApk))
    $contenido.Add((New-Object System.Net.Http.StringContent($CustomId)), "custom_id")

    $respuesta = $cliente.PostAsync("https://api-cloud.browserstack.com/app-automate/upload", $contenido).Result
    $cuerpo = $respuesta.Content.ReadAsStringAsync().Result
} finally {
    $flujo.Dispose()
    $cliente.Dispose()
}

if (-not $respuesta.IsSuccessStatusCode) {
    throw "BrowserStack rechazó la subida (HTTP $([int]$respuesta.StatusCode)): $cuerpo"
}
$resultado = $cuerpo | ConvertFrom-Json
Write-Host "APK subido. app_url: $($resultado.app_url) | custom_id: $($resultado.custom_id)"
Write-Host "Las ejecuciones con -Dejecucion=browserstack usan browserstack.app=$CustomId (última versión subida)."
