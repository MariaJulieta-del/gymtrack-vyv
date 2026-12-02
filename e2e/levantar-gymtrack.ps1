# Levanta una copia de GymTrack SOLO para las pruebas de sistema (nunca toca producción):
#   base PostgreSQL local de prueba (gymtrack_vyv en el puerto 5440) + backend en modo demo en el puerto 8095.
# En modo demo el servidor recarga los datos de prueba cada vez que arranca, con las fechas corridas a hoy,
# así cada corrida de las pruebas empieza desde el mismo estado.
# La web se levanta aparte:  npm --prefix <mi-app>\gymtrack-frontend run dev -- --mode demolocal --port 5176
param(
  [string]$MiApp = "$env:USERPROFILE\Desktop\gymtrack\mi-app",
  [string]$PgBin = "C:\Program Files\PostgreSQL\17\bin",
  [string]$PgData = "$env:USERPROFILE\Desktop\gymtrack\mi-app\video\pg\data"
)
$ErrorActionPreference = 'Stop'

& "$PgBin\pg_isready.exe" -h localhost -p 5440 -q
if ($LASTEXITCODE -ne 0) {
  Start-Process -FilePath "$PgBin\pg_ctl.exe" -ArgumentList @('-D', $PgData, '-o', '"-p 5440"', '-l', "$PgData\..\server.log", 'start') -WindowStyle Hidden
  for ($i = 0; $i -lt 30; $i++) { Start-Sleep 1; & "$PgBin\pg_isready.exe" -h localhost -p 5440 -q; if ($LASTEXITCODE -eq 0) { break } }
}
$existe = & "$PgBin\psql.exe" -h localhost -p 5440 -U postgres -tAc "SELECT 1 FROM pg_database WHERE datname='gymtrack_vyv'"
if ($existe -ne '1') { & "$PgBin\psql.exe" -h localhost -p 5440 -U postgres -c "CREATE DATABASE gymtrack_vyv" | Out-Null }

$env:DB_URL = 'jdbc:postgresql://localhost:5440/gymtrack_vyv'
$env:DB_USERNAME = 'postgres'
$env:DB_PASSWORD = 'local'            # la base de prueba acepta conexiones locales sin clave
$env:PORT = '8095'
$env:DEMO_MODE = 'true'
$env:CORS_ORIGINS = 'http://localhost:5176'
$env:JWT_SECRET = -join ((1..48) | ForEach-Object { [char](Get-Random -Minimum 97 -Maximum 123) })   # nuevo en cada arranque

$jar = Get-ChildItem "$MiApp\gymtrack-backend\target\gymtrack-backend-*.jar" | Select-Object -First 1
if (-not $jar) { throw "Falta compilar el backend: cd $MiApp\gymtrack-backend; .\mvnw.cmd -DskipTests package" }
Write-Host "GymTrack de prueba: backend en http://localhost:8095 (base gymtrack_vyv, puerto 5440)" -ForegroundColor Green
& java -jar $jar.FullName
