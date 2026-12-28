
param(
    [ValidateSet("start", "stop", "restart", "status", "logs", "build")]
    [string]$Action = "start",

    [string]$Service = ""
)

$ErrorActionPreference = "Stop"

Set-Location $PSScriptRoot

$ComposeFile = Join-Path $PSScriptRoot "docker-compose.yml"

if (-not (Test-Path $ComposeFile)) {
    throw "docker-compose.yml not found."
}

function Invoke-Compose {
    param([string[]]$Arguments)

    & docker compose -f $ComposeFile @Arguments

    if ($LASTEXITCODE -ne 0) {
        throw "Docker Compose command failed."
    }
}

function Start-Stack {
    param([string[]]$Options = @())

    # Order: postgres, catalog + payments, orders, BFF, UI. Each waits until
    # the one before it is healthy, and --wait returns once all of them are.
    Invoke-Compose (@("up", "-d", "--wait") + $Options)
    Invoke-Compose @("ps")
    Write-Host "Aegis Store is ready: http://localhost:5173" -ForegroundColor Green
    Write-Host "Logs and traces:      http://localhost:3000" -ForegroundColor Green
}

switch ($Action) {

    "start" {
        Write-Host "Starting Aegis..." -ForegroundColor Cyan
        Start-Stack @("--build")
    }

    "stop" {
        Write-Host "Stopping Aegis (containers and data are kept)..." -ForegroundColor Yellow
        Invoke-Compose @("stop")
    }

    "restart" {
        Write-Host "Restarting Aegis..." -ForegroundColor Cyan
        Invoke-Compose @("stop")
        Start-Stack
    }

    "status" {
        Invoke-Compose @("ps")
    }

    "logs" {
        if ($Service) {
            Invoke-Compose @("logs", "-f", "--tail=200", $Service)
        }
        else {
            Invoke-Compose @("logs", "-f", "--tail=200")
        }
    }

    "build" {
        Write-Host "Building Aegis..." -ForegroundColor Cyan
        Invoke-Compose @("build")
    }
}
