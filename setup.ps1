param([switch]$Local)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

if ($Local) {
    & .\mvnw.cmd clean test package
    exit $LASTEXITCODE
}

if (-not (Get-Command docker -ErrorAction Ignore)) {
    Write-Error 'Docker is required.'
}

docker info *> $null
if ($LASTEXITCODE -ne 0) { Write-Error 'Docker is installed but not running.' }

docker build -t small-stats-api .
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
Write-Host 'Setup complete. Run .\run.ps1'
