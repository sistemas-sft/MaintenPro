# Crea la cuenta de demostracion en la base local, si no existe.
# Enciende el backend si hace falta, registra la cuenta y lo vuelve a apagar.
# Las contrasenas se piden de forma oculta: no se guardan ni se muestran.
param(
    [string]$DbUrl = 'jdbc:mysql://localhost:3306/gestion_mantenimiento',
    [string]$DbUser = 'root'
)

$raiz = Split-Path -Parent $PSScriptRoot
$prueba = 'http://localhost:8080/v3/api-docs'

function Test-Backend {
    try { Invoke-WebRequest -UseBasicParsing $prueba -TimeoutSec 2 | Out-Null; return $true }
    catch { return $false }
}

if (Test-Backend) {
    Write-Host 'El backend ya esta encendido; se usa tal como esta.'
    & "$PSScriptRoot\crear-usuario-demo.ps1"
    return
}

$proceso = $null
$registro = Join-Path $env:TEMP 'maintenpro-backend.log'
try {
    Write-Host 'Compilando el backend...'
    Push-Location "$raiz\backend"
    & .\mvnw.cmd -q -DskipTests package
    $compilado = $LASTEXITCODE
    Pop-Location
    if ($compilado -ne 0) { Write-Host 'No se pudo compilar el backend.'; exit 1 }
    $jar = Get-ChildItem "$raiz\backend\target\*.jar" | Select-Object -First 1

    $clave = Read-Host "Contrasena de MySQL para el usuario $DbUser" -AsSecureString
    $env:DB_URL = $DbUrl
    $env:DB_USERNAME = $DbUser
    $env:DB_PASSWORD = (New-Object Net.NetworkCredential('', $clave)).Password
    $bytes = New-Object byte[] 32
    [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
    $env:APP_JWT_SECRET = [Convert]::ToBase64String($bytes)

    Write-Host 'Encendiendo el backend...'
    $proceso = Start-Process java -ArgumentList '-jar', "`"$($jar.FullName)`"" -PassThru -WindowStyle Hidden -RedirectStandardOutput $registro
    $listo = $false
    foreach ($intento in 1..60) {
        if (Test-Backend) { $listo = $true; break }
        if ($proceso.HasExited) { break }
        Start-Sleep -Seconds 1
    }
    if (-not $listo) {
        Write-Host "El backend no arranco. Revise la contrasena de MySQL y que exista la base. Detalle: $registro"
        exit 1
    }

    & "$PSScriptRoot\crear-usuario-demo.ps1"
}
finally {
    if ($proceso -and -not $proceso.HasExited) { Stop-Process -Id $proceso.Id -Force }
    $env:DB_URL = $null
    $env:DB_USERNAME = $null
    $env:DB_PASSWORD = $null
    $env:APP_JWT_SECRET = $null
}
