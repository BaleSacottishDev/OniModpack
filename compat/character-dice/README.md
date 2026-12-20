# Dragonfall Character Dice

NeoForge 1.21.1 companion mod for the pack's pinned Neo Origins 2.2.44.
Install the same JAR on clients and dedicated servers. Existing characters and
Orb/admin reselection keep the original Neo Origins picker.

First-time players see two dice side by side (v1.3.0): the race die and the Class die. Each side is
settled on its own, either by rolling its die or by choosing by hand in the original Neo Origins picker:

- Race die: 2 rolls. Class die: 4 rolls. Each button press rolls one die only. A new roll replaces the
  result on the table and needs a second click to confirm.
- "Choose myself" opens the Neo Origins picker for that layer only. It is offered while that die has never
  been rolled; once a die is rolled, that layer can no longer be chosen by hand (the server refuses the
  choose-origin packet for it), and a layer chosen by hand cannot be rolled.
- The race is settled before the Class, because the Class pool can depend on the race. Re-rolling the race
  keeps a rolled Class when the new race still allows it; otherwise the Class result is cleared and that
  roll is handed back.
- Mixing is allowed: race by hand + Class by die, or race by die + Class by hand. Choosing the Class by hand
  after rolling the race locks in the rolled race first (second click to confirm).
- "Accept Fate" commits the rolled results through Neo Origins' own selection handler, preserving equipment,
  power application, first-selection events and spawn handling.

The server chooses and persists every roll before responding. Results and the consumed rolls survive
disconnects and respawns. It rejects extra rolls, premature acceptance, and hand-made choices for a rolled
layer. Existing characters and Orb/admin reselection keep the original Neo Origins picker.

The random tables use every eligible entry of the Origin and Class layers in datapack order, without a size cap. Disabled, unchoosable and excluded-from-random entries are filtered first. The dice labels and result numbers use the actual server pool size (currently 56 Origins and 20 Classes with this pack's defaults: Neo Origins' three dragon origins need Dragon Survival, which the pack does not include, and Farmer/Rancher are classic-mode only). Each die is drawn with exactly as many faces as its pool (an icosahedron for 20, otherwise a convex hull with that many triangular faces; an odd pool gets one extra face whose number wraps). Normal selection retains all available options.
Unique-origin servers require reservation support and currently refuse Random
with an explanatory message rather than allow duplicate claims.

The supplied audio is converted to Ogg Vorbis. Dice stop at 3 seconds, gently
lift and rock between 4 and 6 seconds, then highlight the same saved result at
6 seconds. Rejoining shows the saved pair and remaining budget.

## Build and development

Requires JDK 21 and Gradle 8.10.2 or newer:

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

## v1.3.0 two dice

Race and Class are rolled separately (race 2 rolls, Class 4 rolls) and either one can be chosen by hand
instead; see the top of this file. Network protocol "3": the reply carries both roll counters, both reveal
times and whether each layer is already committed. Player data keys under `dragonfall_character_dice`:
`originRolls`, `classRolls`, `origin`, `class`, `originRoll`, `classRoll`, `originCount`, `classCount`,
`originRevealAt`, `classRevealAt`, `mode` (`done` when finished). Data saved by 1.2.x (`rolls`) is ignored.

The Gradle artifact keeps the file name `dragonfall_character_dice-1.2.2.jar` because the pack build
workflow copies the jar by that name; the mod itself reports version 1.3.2.

Validation for v1.3.0: Java 21 Gradle build passed. Not run in a game yet: the full flow (roll race twice,
roll Class four times, hand-made race + rolled Class, rolled race + hand-made Class, reconnect during a roll,
refusal of a hand-made choice after a roll, existing character) needs the client smoke test and an in-game
check.

## v1.3.1 race by hand leads to the Class picker

After a race is chosen by hand in the Neo Origins picker, the server opens the picker for the Class layer
right away (once per character) instead of returning to the fate screen. Back or Random in that picker
returns to the fate screen, where the Class die can still be rolled. Asked for in the v0.19.6 test (B1:
"only a Confirm button, no Class choice"). Built by CI only; not run in a game yet.

## v1.3.2 race and Class in one picker

v1.3.1 did not work in the v0.19.10 test (B5 to B7: after Confirm on the race page there was still no Class
choice). Cause, read from the Neo Origins 2.2.44 client: a picker opened for the race alone closes after
Confirm, and `PickerCloseBehaviour.onPickerClosed` then sends `neoorigins:class_nitwit` for the Class layer
whenever the player has a race but no Class. The player became a Nitwit before the Class picker could be offered.

Now "choose the race myself" opens the picker for both layers (`[origin, class]`), so Neo Origins turns the
page from race to Class itself and only closes once the Class is chosen. The server stays silent after the
race choice so the fate screen does not replace the Class page. Back or Random on either page still returns to
the fate screen, where the Class die can be rolled instead. If the Class die was already rolled, the picker
is opened for the race alone as before: the guard refuses the automatic Nitwit and the fate screen returns.
Java 21 Gradle build passed; not run in a game yet.
