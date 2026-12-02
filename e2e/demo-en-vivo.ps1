# Deja todo listo para la demo en vivo: backend de prueba, web en modo demo y Playwright en modo UI.
# Uso (desde cualquier carpeta):  powershell -ExecutionPolicy Bypass -File <gymtrack-vyv>\e2e\demo-en-vivo.ps1
param([string]$MiApp = "$env:USERPROFILE\Desktop\gymtrack\mi-app")
$ErrorActionPreference = 'Stop'

function Test-Url($u) { try { (Invoke-WebRequest $u -UseBasicParsing -TimeoutSec 3).StatusCode -eq 200 } catch { $false } }

if (-not (Test-Url 'http://localhost:8095/api/v1/salud')) {
  Start-Process powershell -ArgumentList @('-NoExit', '-ExecutionPolicy', 'Bypass', '-File', "$PSScriptRoot\levantar-gymtrack.ps1", '-MiApp', $MiApp)
}
if (-not (Test-Url 'http://localhost:5176/')) {
  Start-Process powershell -ArgumentList @('-NoExit', '-Command', "npm --prefix '$MiApp\gymtrack-frontend' run dev -- --mode demolocal --port 5176 --strictPort")
}

Write-Host 'Esperando el backend y la web…' -ForegroundColor Yellow
for ($i = 0; $i -lt 60; $i++) {
  if ((Test-Url 'http://localhost:8095/api/v1/salud') -and (Test-Url 'http://localhost:5176/')) { break }
  Start-Sleep 2
}
if (-not (Test-Url 'http://localhost:8095/api/v1/salud')) { throw 'El backend no arrancó: mirá la ventana del backend.' }
Write-Host 'Listo. Abro Playwright en modo UI.' -ForegroundColor Green
Set-Location $PSScriptRoot
npx playwright test --ui
