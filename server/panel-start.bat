@echo off
REM Non-interactive launcher for web panels (MCSManager, Crafty...).
REM Runs NeoForge directly with java (no pause) so the panel's console,
REM "stop" command and restart button talk straight to the server.
REM Accept the EULA first: set eula=true in eula.txt (the panel's file manager can do it).
cd /d "%~dp0"
set "ARGS="
for /d %%d in (libraries\net\neoforged\neoforge\*) do if exist "%%d\win_args.txt" set "ARGS=%%d\win_args.txt"
if not defined ARGS (
  echo NeoForge libraries not found - run this from the server folder
  exit /b 1
)
java @user_jvm_args.txt @%ARGS% nogui %*
