@echo off
REM Dragonfall Kingdom dedicated server launcher (Windows)
REM Every start: check the published modpack, update mods/config if it changed
REM (after backing up the world), then start the server.
setlocal EnableExtensions EnableDelayedExpansion
cd /d "%~dp0"
findstr /b /c:"eula=true" eula.txt >nul 2>&1
if errorlevel 1 (
  echo You must accept the Minecraft EULA first: https://aka.ms/MinecraftEULA
  echo Then edit eula.txt and set eula=true
  if not exist eula.txt echo eula=false> eula.txt
  pause
  exit /b 1
)

REM ---------- auto update ----------
REM pack-url.txt holds the URL of the published pack.toml. Delete it (or set NO_UPDATE=1) to turn updates off.
set "PACK_URL="
if exist pack-url.txt set /p PACK_URL=<pack-url.txt
if "%NO_UPDATE%"=="1" set "PACK_URL="
if "%PACK_URL%"=="" goto run

echo [update] Checking for modpack updates...
curl.exe -fsSL -o pack-latest.toml "%PACK_URL%"
if errorlevel 1 (
  echo [update] Could not reach the update server. Starting the current version.
  goto run
)
fc /b pack-latest.toml pack-installed.toml >nul 2>&1
if not errorlevel 1 (
  echo [update] Modpack is up to date.
  goto run
)
for /f "tokens=2 delims==" %%v in ('findstr /b /c:"version = " pack-latest.toml') do set "NEWVER=%%v"
set "NEWVER=!NEWVER: =!"
set "NEWVER=!NEWVER:"=!"
echo [update] New modpack version !NEWVER! found.

REM back up the world first (keeps the 3 newest backups in backups\)
set "LEVEL=world"
for /f "usebackq tokens=1,* delims==" %%a in ("server.properties") do if "%%a"=="level-name" set "LEVEL=%%b"
if exist "!LEVEL!\" (
  for /f %%t in ('powershell -NoProfile -Command "Get-Date -Format yyyyMMdd-HHmmss"') do set "TS=%%t"
  echo [update] Backing up !LEVEL! to backups\!LEVEL!-!TS! ...
  robocopy "!LEVEL!" "backups\!LEVEL!-!TS!" /E /NFL /NDL /NJH /NJS /NP >nul
  if errorlevel 8 (
    echo [update] World backup FAILED, so the update was skipped. Starting the current version.
    goto run
  )
  powershell -NoProfile -Command "Get-ChildItem backups -Directory -Filter '!LEVEL!-*' | Sort-Object Name -Descending | Select-Object -Skip 3 | Remove-Item -Recurse -Force"
)

REM NeoForge itself is not part of the pack: install it if the pack asks for a new version
for /f "tokens=2 delims==" %%v in ('findstr /b /c:"neoforge = " pack-latest.toml') do set "NEO=%%v"
set "NEO=!NEO: =!"
set "NEO=!NEO:"=!"
if not "!NEO!"=="" if not exist "libraries\net\neoforged\neoforge\!NEO!\" (
  echo [update] Installing NeoForge !NEO! ...
  if exist user_jvm_args.txt copy /y user_jvm_args.txt user_jvm_args.keep >nul
  curl.exe -fsSL -o neoforge-installer.jar "https://maven.neoforged.net/releases/net/neoforged/neoforge/!NEO!/neoforge-!NEO!-installer.jar"
  if errorlevel 1 goto updatefailed
  java -jar neoforge-installer.jar --installServer . >nul
  if errorlevel 1 goto updatefailed
  del /q neoforge-installer.jar *installer*.log 2>nul
  if exist user_jvm_args.keep move /y user_jvm_args.keep user_jvm_args.txt >nul
)

REM download only the mods/config files that changed; removes mods that left the pack
java -jar packwiz-installer-bootstrap.jar --bootstrap-no-update --bootstrap-main-jar packwiz-installer.jar -g -s server "%PACK_URL%"
if errorlevel 1 goto updatefailed
copy /y pack-latest.toml pack-installed.toml >nul
echo [update] Updated to !NEWVER!.
goto run

:updatefailed
if exist user_jvm_args.keep move /y user_jvm_args.keep user_jvm_args.txt >nul
echo.
echo [update] The update did NOT finish (see the messages above). Mods may be half updated.
echo [update] Close this window and run start.bat again to retry,
echo [update] or press any key to start the server anyway.
pause >nul

:run
call run.bat nogui %*
pause
