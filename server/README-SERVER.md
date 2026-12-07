# Dragonfall Kingdom - Dedicated server

1. Install Java 21 (e.g. Temurin 21).
2. Open `eula.txt`, read https://aka.ms/MinecraftEULA and set `eula=true`.
3. Start: `./start.sh` (Linux/macOS) or `start.bat` (Windows). `RESTART=1 ./start.sh` restarts after a crash.
4. Memory is set in `user_jvm_args.txt` (default 8 GB).
5. Open port 25565/TCP if friends connect over the internet.

`allow-flight=true` is already set in `server.properties` because airships and jetpacks need it.
Client-only mods (shaders, minimap, Sodium/Iris...) are NOT in this server folder on purpose.

## Web admin panel (optional)
Use MCSManager (free, has a Thai UI) to start/stop/restart, use the console, schedule restarts and manage files from a browser.
In the panel set the start command to `panel-start.bat` (Windows) or `bash panel-start.sh` (Linux) and the stop command to `stop`.
Do not use `start.bat` there: its `pause` blocks the panel. Full guide (Thai): docs/ADMIN-PANEL.md in the repo.
