#!/usr/bin/env pwsh
# Health check script for LISS-4 services

Write-Host "LISS-4 Service Health Check" -ForegroundColor Cyan
Write-Host "============================" -ForegroundColor Cyan
Write-Host ""

$endpoints = @(
    @{Name="Spring Boot"; URL="http://localhost/api/health"},
    @{Name="FastAPI"; URL="http://localhost/ml/health"},
    @{Name="GeoServer"; URL="http://localhost:8081/geoserver/web/"}
)

$allOk = $true

foreach ($endpoint in $endpoints) {
    Write-Host "Checking $($endpoint.Name)..." -NoNewline
    
    try {
        $response = Invoke-WebRequest -Uri $endpoint.URL -TimeoutSec 5 -UseBasicParsing -ErrorAction Stop
        
        if ($response.StatusCode -eq 200) {
            Write-Host " OK" -ForegroundColor Green
            if ($endpoint.Name -ne "GeoServer") {
                $content = $response.Content | ConvertFrom-Json
                Write-Host "  Response: $($content | ConvertTo-Json -Compress)" -ForegroundColor Gray
            }
        } else {
            Write-Host " FAILED (Status: $($response.StatusCode))" -ForegroundColor Red
            $allOk = $false
        }
    }
    catch {
        Write-Host " FAILED" -ForegroundColor Red
        Write-Host "  Error: $($_.Exception.Message)" -ForegroundColor Red
        $allOk = $false
    }
    
    Write-Host ""
}

Write-Host "============================" -ForegroundColor Cyan
if ($allOk) {
    Write-Host "All services are healthy!" -ForegroundColor Green
    exit 0
} else {
    Write-Host "Some services failed health checks!" -ForegroundColor Red
    exit 1
}
