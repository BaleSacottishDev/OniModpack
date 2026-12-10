# Dragonfall Character Dice

NeoForge 1.21.1 companion mod for the pack's pinned Neo Origins 2.2.44.
Install the same JAR on clients and dedicated servers. Existing characters and
Orb/admin reselection keep the original Neo Origins picker.

First-time players choose Normal (the original picker) or Random. Random consumes
one of two full Origin + Class rolls. The second pair replaces the first; a
confirmation click is required. Normal can return to the mode chooser until an Origin is confirmed. The original Random button routes into the same server-limited dice flow. Normal cannot be selected after rolling.

The server chooses and persists the pair before responding. Choices and the
consumed budget survive disconnects and respawns. It rejects a third roll,
premature acceptance, and the ordinary choose-origin packet while Random is active.
Acceptance uses Neo Origins' own selection handler, preserving equipment,
power application, first-selection events and spawn handling.

The random tables use every eligible entry of the Origin and Class layers in datapack order, without a size cap. Disabled, unchoosable and excluded-from-random entries are filtered first. The dice labels and result numbers use the actual server pool size (currently 56 Origins and 20 Classes with this pack's defaults: Neo Origins' three dragon origins need Dragon Survival, which the pack does not include, and Farmer/Rancher are classic-mode only). Each die is drawn with exactly as many faces as its pool (an icosahedron for 20, otherwise a convex hull with that many triangular faces; an odd pool gets one extra face whose number wraps). Normal selection retains all available options.
Unique-origin servers require reservation support and currently refuse Random
with an explanatory message rather than allow duplicate claims.

The supplied audio is converted to Ogg Vorbis. Dice stop at 3 seconds, gently
lift and rock between 4 and 6 seconds, then highlight the same saved result at
6 seconds. Rejoining shows the saved pair and remaining budget.

## Build and development

Requires JDK 21 and Gradle 8.10.2:

```sh
gradle --no-daemon build
gradle --no-daemon runClient
```

`runClient` downloads the pinned Neo Origins dependency to the isolated dev
`run/mods/` folder. JCodec 0.2.5 is embedded as a library for client-side video decoding.
The Java sources and generated pack-made JAR are tracked in this repository.

Manual validation: new world -> Random -> first roll -> second roll -> accept;
reconnect during a roll; verify third-roll refusal; respawn; new world -> Normal;
verify an existing character does not enter this flow. A dedicated server and
the full pack's client smoke test are still required before treating a build
as fully multiplayer-validated.

## Validation recorded for 0.11.0

- Gradle build passed on Java 21.
- Isolated Minecraft client with Neo Origins 2.2.44 loaded successfully.
- Visually verified crisp dice, text and names after disabling the inherited screen blur.
- First roll, confirmation, final roll, disabled third-roll button, persistence across two client restarts, and acceptance into the world passed.
- Dedicated-server/full-pack multiplayer validation remains assigned to CI and in-game testing.

## v0.11.1

At the six-second reveal, Origin and Class summaries slide in from opposite sides over 0.8 seconds. Actions unlock after the panels settle. Full details reuse Neo Origins' own scrollable powers/keybind panel; Back to Results preserves the pair and budget. On a reroll the summaries slide away before the new roll request is sent.

New players no longer receive a free Origin Orb from the first-login script. Existing inventories and purchased orbs are not altered.

Validation for v0.11.1: Java 21 build passed; isolated Minecraft verified Normal -> Back, Normal's Random -> shared dice flow, both full detail pages and return without spending a chance, final reroll, exhausted budget and acceptance. Checked the compact result layout after restart. The updated starter override registers no login item grant. Full-pack and dedicated-server CI remain required.

## v0.11.2 main-menu video

The supplied 55-second clip loops behind the original main-menu controls. Its soundtrack loops on the Music channel, respecting the player's Music and Master sliders. Vanilla menu music is suppressed only on the title screen. Opening another screen stops playback; returning restarts it. Gameplay music is unchanged. Decode runs on a background thread and drops late frames to follow the soundtrack clock. Failed playback falls back to the vanilla panorama and music.

The source clip was converted with FFmpeg to 960x540, 30 fps baseline H.264 (libx264 CRF 18, no audio) and its soundtrack to stereo Ogg Vorbis quality 5. Both converted assets are bundled, so playback works offline without external software. JCodec is distributed under its BSD license; see the bundled license notice.

Validation: Java 21 build passed. Isolated NeoForge client loaded the menu video and soundtrack without decoder errors, with the original buttons intact. Full-pack client and dedicated-server smoke checks are requested through CI.

## v0.11.3 integration

Merged main v0.10.15 without dropping its Vampire, Vampire Hunter, temperature or enchantment changes. Random selection and acceptance both use uncapped eligible layer pools. Saved pairs and the two-roll budget are unchanged.

Video recompressed at the same 960x540/30 fps baseline H.264 format (CRF 26), reducing the source asset from 17,736,785 to 6,114,606 bytes. The soundtrack and duration are unchanged. Modrinth searches for the companion's title and mod ID returned no artifact. The pack-made JAR remains bundled: current sync-mods only resolves published Modrinth/CurseForge IDs, and referencing a same-release JAR before that release exists would break clean installs. Publishing a standalone mod is separate work.
