@echo off
cd /d "%~dp0"
docker compose version >nul 2>&1
if errorlevel 1 (
 echo Install and start Docker Desktop with Compose first.
 pause
 exit /b 1
)
if not exist .env (
 powershell.exe -NoProfile -Command "$passwords=@(('INBOX_PASSWORD='+[guid]::NewGuid().ToString('N')),('DB_PASSWORD='+[guid]::NewGuid().ToString('N'))); Set-Content -Path .env -Value $passwords -Encoding ascii"
 if errorlevel 1 exit /b 1
)
echo Login as owner with INBOX_PASSWORD from the .env file.
echo After startup open http://localhost:8081
docker compose up --build
pause
