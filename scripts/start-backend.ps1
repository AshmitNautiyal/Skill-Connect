<#
.SYNOPSIS
  Starts all SkillConnect backend services, each in its own PowerShell window.

.EXAMPLE
  # PostgreSQL (default). Set your database password first:
  $env:DB_PASSWORD = "your-postgres-password"
  .\scripts\start-backend.ps1

.EXAMPLE
  # No database needed - in-memory H2 (data is lost on restart):
  .\scripts\start-backend.ps1 -SpringProfile h2
#>
param(
    [string]$SpringProfile = ""
)

$backend = Join-Path $PSScriptRoot "..\backend" | Resolve-Path
$mvn = if (Get-Command mvn -ErrorAction SilentlyContinue) { "mvn" } else { throw "Maven (mvn) was not found on PATH. Install Maven 3.9+ first." }

Write-Host "Building shared module..." -ForegroundColor Cyan
Push-Location $backend
& $mvn -q -DskipTests install
if ($LASTEXITCODE -ne 0) { Pop-Location; throw "Build failed" }
Pop-Location

$profileArg = if ($SpringProfile) { "-Dspring-boot.run.profiles=$SpringProfile" } else { "" }
$services = @("auth-service", "course-service", "enrollment-service", "api-gateway")

foreach ($svc in $services) {
    $dir = Join-Path $backend $svc
    Write-Host "Starting $svc ..." -ForegroundColor Green
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$host.UI.RawUI.WindowTitle='$svc'; Set-Location '$dir'; mvn spring-boot:run $profileArg"
    Start-Sleep -Seconds 3
}

Write-Host ""
Write-Host "Services are starting:" -ForegroundColor Cyan
Write-Host "  API Gateway         http://localhost:8080"
Write-Host "  Auth Service        http://localhost:8081"
Write-Host "  Course Service      http://localhost:8082"
Write-Host "  Enrollment Service  http://localhost:8083"
Write-Host "Then run the frontend:  cd frontend; npm install; npm run dev   ->  http://localhost:5173"
