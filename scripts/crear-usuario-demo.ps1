# Crea la cuenta de demostracion a traves de la API (el backend la cifra con BCrypt).
# La contrasena se pide de forma oculta: no se guarda ni se muestra.
param(
    [string]$ApiUrl = 'http://localhost:8080/api',
    [string]$Email = 'prueba4@maintenpro.com',
    [string]$Nombre = 'Usuario de prueba'
)

$secreta = Read-Host "Contrasena para $Email (8 a 72 caracteres)" -AsSecureString
$puntero = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secreta)
try {
    $cuerpo = @{
        nombre   = $Nombre
        email    = $Email
        password = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($puntero)
    } | ConvertTo-Json

    Invoke-RestMethod -Method Post -Uri "$ApiUrl/auth/register" `
        -ContentType 'application/json; charset=utf-8' `
        -Body ([Text.Encoding]::UTF8.GetBytes($cuerpo)) | Out-Null

    Write-Host "Cuenta $Email creada correctamente."
}
catch {
    $codigo = $null
    if ($_.Exception.Response) { $codigo = [int]$_.Exception.Response.StatusCode }
    if ($codigo -eq 409) { Write-Host "La cuenta $Email ya existe. No se modifico." }
    elseif ($codigo -eq 400) { Write-Host "Datos invalidos: revise la longitud de la contrasena." }
    else { Write-Host "No se pudo crear la cuenta. Verifique que el backend este activo en $ApiUrl." ; exit 1 }
}
finally {
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($puntero)
    $cuerpo = $null
}
