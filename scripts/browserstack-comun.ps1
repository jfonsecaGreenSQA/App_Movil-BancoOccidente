# Funciones comunes de los scripts de BrowserStack. Se carga con: . "$PSScriptRoot\browserstack-comun.ps1"
# Nunca imprime las credenciales.

$script:RaizProyecto = Split-Path -Parent $PSScriptRoot

function Leer-PropiedadBrowserStack([string]$clave) {
    $archivo = Join-Path $script:RaizProyecto "config\browserstack.local.properties"
    if (-not (Test-Path $archivo)) { return $null }
    $linea = Get-Content $archivo -Encoding UTF8 |
        Where-Object { $_ -match "^\s*$([regex]::Escape($clave))\s*=" } | Select-Object -First 1
    if ($linea) { return ($linea -split "=", 2)[1].Trim() }
    return $null
}

# Prioridad: variables de entorno (CI) y luego config\browserstack.local.properties
function Obtener-CredencialesBrowserStack {
    $usuario = if ($env:BROWSERSTACK_USERNAME) { $env:BROWSERSTACK_USERNAME } else { Leer-PropiedadBrowserStack "browserstack.userName" }
    $llave = if ($env:BROWSERSTACK_ACCESS_KEY) { $env:BROWSERSTACK_ACCESS_KEY } else { Leer-PropiedadBrowserStack "browserstack.accessKey" }
    if (-not $usuario -or -not $llave -or $usuario -eq "COMPLETAR" -or $llave -eq "COMPLETAR") {
        throw "Faltan las credenciales: complete config\browserstack.local.properties (copia de config\browserstack.plantilla.properties)."
    }
    return @{ Usuario = $usuario; Llave = $llave }
}
