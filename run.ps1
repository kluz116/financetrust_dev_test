param([switch]$Local, [switch]$Test)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

if ($Test) {
    & .\mvnw.cmd test
    exit $LASTEXITCODE
}

if ($Local) {
    & .\mvnw.cmd spring-boot:run
    exit $LASTEXITCODE
}

Write-Host 'Swagger: http://localhost:8585/swagger-ui.html'
docker compose up --build
exit $LASTEXITCODE
