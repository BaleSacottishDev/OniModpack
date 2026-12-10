// Dragonfall: the Neo Origins "Vampire" race makes the player a Vampirism vampire.
// The race itself has no Neo Origins powers (kubejs/data/neoorigins/origins/origins/vampire.json replaces the
// mod's definition), so the two vampire systems never stack. This script reacts to Neo Origins' own
// originChanged event (fired for the normal picker, the character dice, the Orb of Origin and admin commands);
// nothing polls players.
//  - Race set to Vampire: join the Vampirism vampire faction at level 1. A player who is already a vampire
//    keeps their level. A vampire hunter is refused: the race is cleared and they get an Orb of Origin back.
//  - Race changed from Vampire to another race: back to human, but only if the Vampire race made them a
//    vampire (tag in persistent data). The Orb of Origin first clears the race (no new race yet), so the
//    tag is what remembers it.
//  - A player cured through Vampirism keeps the Vampire race label: that is the "born as" choice.
// APIs: com.cyberday1.neoorigins.api.NeoOriginsAPI#clearOrigin(ServerPlayer, layer),
//       de.teamlapen.vampirism.api.VampirismAPI#factionPlayerHandler(Player) -> IFactionPlayerHandler.
const DF_VAMPIRE_RACE = 'neoorigins' + ':vampire' // split so tools/gen_selfcheck.py does not read it as an item id
const DF_ORIGIN_LAYER = 'neoorigins' + ':origin'
const DF_VAMPIRE_RACE_TAG = 'dragonfall_vampire_race'
let DF_NeoOriginsAPI = null
let DF_VampirismAPI = null
let DF_VReference = null

try {
  DF_NeoOriginsAPI = Java.loadClass('com.cyberday1.neoorigins.api.NeoOriginsAPI')
  DF_VampirismAPI = Java.loadClass('de.teamlapen.vampirism.api.VampirismAPI')
  DF_VReference = Java.loadClass('de.teamlapen.vampirism.api.VReference')
} catch (e) {
  DF_VampirismAPI = null
  console.error(`[Dragonfall] vampire origin bridge FAILED: API not found: ${e}`)
}

function dfVampireText(player, msg) {
  player.tell(Text.gold('[Dragonfall] ').append(Text.white(msg)))
}

// Rhino reports const/let declared directly inside a try block as "redeclaration of var" on the second call,
// so each try body lives in its own function (same fix as dragonfall_coins.js).
function dfBecomeVampire(player) {
  let handler = DF_VampirismAPI.factionPlayerHandler(player)
  let vampire = DF_VReference.VAMPIRE_FACTION
  if (handler.isInFaction(vampire)) {
    player.persistentData.putBoolean(DF_VAMPIRE_RACE_TAG, true)
    return
  }
  if (handler.getCurrentFaction() != null) {
    // A hunter picked the Vampire race (Orb of Origin). Don't throw away their hunter levels: give the pick back.
    player.server.scheduleInTicks(1, () => dfRefuseVampireRace(player))
    return
  }
  if (!handler.setFactionAndLevel(vampire, 1)) throw new Error('setFactionAndLevel(vampire, 1) returned false')
  player.persistentData.putBoolean(DF_VAMPIRE_RACE_TAG, true)
  dfVampireText(player, 'You were born to the night: you are now a vampire (Vampirism level 1). ' +
    'Drink blood, avoid the sun and sleep in a coffin. See the side chapter "Bloodline of the Night".')
  console.info(`[Dragonfall] vampire origin: ${player.username} became a Vampirism vampire`)
}

function dfRefuseVampireRace(player) {
  try {
    DF_NeoOriginsAPI.clearOrigin(player, DF_ORIGIN_LAYER)
    player.give('neoorigins:orb_of_origin')
    dfVampireText(player, 'A vampire hunter cannot be born a vampire. Leave the hunters first (or pick another race with the Orb of Origin you just got back).')
    console.info(`[Dragonfall] vampire origin: refused the Vampire race for hunter ${player.username}`)
  } catch (e) {
    console.error(`[Dragonfall] vampire origin bridge FAILED: ${e}`)
  }
}

function dfLeaveVampireRace(player) {
  player.persistentData.remove(DF_VAMPIRE_RACE_TAG)
  let handler = DF_VampirismAPI.factionPlayerHandler(player)
  if (!handler.isInFaction(DF_VReference.VAMPIRE_FACTION)) return // already cured
  if (!handler.setFactionAndLevel(null, 0)) throw new Error('setFactionAndLevel(null, 0) returned false')
  dfVampireText(player, 'Your new race is not of the night: you are human again.')
  console.info(`[Dragonfall] vampire origin: ${player.username} left the Vampire race and is human again`)
}

function dfOnOriginChanged(event) {
  if (String(event.layerId) !== DF_ORIGIN_LAYER) return
  let player = event.player
  let next = event.newOriginId == null ? null : String(event.newOriginId)
  if (next === DF_VAMPIRE_RACE) dfBecomeVampire(player)
  else if (next != null && player.persistentData.getBoolean(DF_VAMPIRE_RACE_TAG)) dfLeaveVampireRace(player)
  // next == null: the race was only cleared (Orb of Origin, reset); wait for the new pick.
}

// A world created before v0.10.11 has `vampire = false` in <world>/serverconfig/neoorigins/content.toml (copied from
// defaultconfigs back when the race was hidden), and that per-world file wins over config/. Turn it back on once at
// server start so old worlds show the race without editing files by hand. The value is set before anyone joins, so
// the config NeoForge syncs to clients already has it.
function dfEnableVampireRaceInWorld() {
  let toggle = Java.loadClass('com.cyberday1.neoorigins.config.ContentTogglesConfig').ORIGIN_TOGGLES.get('vampire')
  if (toggle == null || toggle.get()) return
  toggle.set(true)
  toggle.save()
  console.info('[Dragonfall] vampire origin: turned the Vampire race back on in this world (serverconfig content.toml)')
}

ServerEvents.loaded(event => {
  try {
    dfEnableVampireRaceInWorld()
  } catch (e) {
    console.error(`[Dragonfall] vampire origin bridge FAILED: could not turn the Vampire race on in this world: ${e}`)
  }
})

if (DF_VampirismAPI) {
  if (typeof NeoOriginsEvents === 'undefined') {
    console.error('[Dragonfall] vampire origin bridge FAILED: NeoOriginsEvents (Neo Origins KubeJS events) not found')
  } else {
    NeoOriginsEvents.originChanged(event => {
      try {
        dfOnOriginChanged(event)
      } catch (e) {
        console.error(`[Dragonfall] vampire origin bridge FAILED: ${e}`)
      }
    })
    ServerEvents.loaded(event => console.info('[Dragonfall] vampire origin bridge loaded'))
  }
}
