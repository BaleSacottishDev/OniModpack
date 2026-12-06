@echo off
REM Dragonfall Kingdom dedicated server launcher (Windows)
cd /d "%~dp0"
findstr /b /c:"eula=true" eula.txt >nul 2>&1
if errorlevel 1 (
  echo You must accept the Minecraft EULA first: https://aka.ms/MinecraftEULA
  echo Then edit eula.txt and set eula=true
  if not exist eula.txt echo eula=false> eula.txt
  pause
  exit /b 1
)
call run.bat nogui %*
pause
