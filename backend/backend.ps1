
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

switch ($Action) {

    "start" {
        Write-Host "Starting Aegis backend..." -ForegroundColor Cyan
        Invoke-Compose @("up", "-d", "--build")
        Invoke-Compose @("ps")
    }

    "stop" {
        Write-Host "Stopping Aegis backend..." -ForegroundColor Yellow
        Invoke-Compose @("down")
    }

    "restart" {
        Write-Host "Restarting Aegis backend..." -ForegroundColor Cyan
        Invoke-Compose @("restart")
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
        Write-Host "Building Aegis backend..." -ForegroundColor Cyan
        Invoke-Compose @("build")
    }
}
