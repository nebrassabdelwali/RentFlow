$ErrorActionPreference = 'Stop'
$mysqlCommand = Get-Command mysql -ErrorAction Stop
$migrations = @(
    (Join-Path $PSScriptRoot 'migrations\001_chat_contracts_notifications.sql'),
    (Join-Path $PSScriptRoot 'migrations\002_vehicle_photos_and_demo_cars.sql'),
    (Join-Path $PSScriptRoot 'migrations\003_business_features_foundation.sql'),
    (Join-Path $PSScriptRoot 'migrations\004_real_vehicle_photos.sql'),
    (Join-Path $PSScriptRoot 'migrations\005_invoice_location_unique.sql'),
    (Join-Path $PSScriptRoot 'migrations\006_local_vehicle_photos.sql')
)
foreach ($file in $migrations) { if (-not (Test-Path -LiteralPath $file)) { throw ('Migration missing: ' + $file) } }
Write-Host 'RentFlow PRO - migration check OK' -ForegroundColor Cyan
Push-Location $PSScriptRoot
try {
    foreach ($file in $migrations) {
        Write-Host ('Application: ' + [IO.Path]::GetFileName($file)) -ForegroundColor Yellow
        & $mysqlCommand.Source --default-character-set=utf8mb4 -u root -p rentflow --execute ('source ' + $file)
        if ($LASTEXITCODE -ne 0) { throw ('Migration failed: ' + $file) }
    }
} finally { Pop-Location }
Write-Host 'Migrations finished. Check database rentflow.' -ForegroundColor Green
