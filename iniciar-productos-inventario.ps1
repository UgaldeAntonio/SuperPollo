
# SuperPollo - Modulo de productos e inventario

param(
    [string]$Servidor = "127.0.0.1",
    [int]$Puerto = 3307,
    [string]$BaseDatos = "superpollo_inventario_3fn",
    [string]$Usuario = "superpollo_app"
)

Clear-Host

Write-Host "====================================" -ForegroundColor Cyan
Write-Host "          SUPERPOLLO" -ForegroundColor Cyan
Write-Host "    Productos e inventario" -ForegroundColor Cyan
Write-Host "====================================" -ForegroundColor Cyan

$urlAnterior = $env:SUPERPOLLO_DB_URL
$usuarioAnterior = $env:SUPERPOLLO_DB_USER
$passwordAnterior = $env:SUPERPOLLO_DB_PASSWORD

Push-Location $PSScriptRoot

try {

    $env:SUPERPOLLO_DB_URL = "jdbc:mariadb://${Servidor}:${Puerto}/${BaseDatos}"

    $env:SUPERPOLLO_DB_USER = $Usuario

    $env:SUPERPOLLO_DB_PASSWORD = [System.Net.NetworkCredential]::new(
        "",
        (Read-Host "Introduce la clave de MariaDB" -AsSecureString)
    ).Password

    Write-Host "Compilando el proyecto..." -ForegroundColor Yellow

    mvn -DskipTests compile

    if ($LASTEXITCODE -ne 0) {
        throw "No se pudo compilar el proyecto."
    }

    Write-Host "Iniciando SuperPollo..." -ForegroundColor Green

    mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java "-Dexec.mainClass=com.superpollo.vista.ProductosInventarioApp"

    if ($LASTEXITCODE -ne 0) {
        throw "No se pudo iniciar SuperPollo."
    }

}
finally {

    $env:SUPERPOLLO_DB_URL = $urlAnterior
    $env:SUPERPOLLO_DB_USER = $usuarioAnterior
    $env:SUPERPOLLO_DB_PASSWORD = $passwordAnterior

    Pop-Location
}
