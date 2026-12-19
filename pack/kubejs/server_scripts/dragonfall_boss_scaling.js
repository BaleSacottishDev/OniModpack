// Boss strength. Three layers, applied in this order (docs/BOSS_SCALING.md explains them):
//  1. tier floor: every boss in tools/boss_table.py has a tier (T1-T14, two per Act). Its base health, attack damage and
//     armor are raised to the tier's numbers if the mod's own values are lower (never lowered). Outpost bosses get half
//     the tier's health. The table reaches this script through the generated dragonfall_boss_data.js
//  2. server difficulty: Easy / Normal / Hard from the world difficulty, Hardcore = hard + the pack switch in
//     kubejs/config/dragonfall_difficulty.json (/dragonfall difficulty hardcore on|off). Set once, when the boss is first seen
//  3. player count: the more players near a boss, the more health it has and the harder it hits (1 player = x1)
// The game caps max health (1024 unless a mod raises it). Health above the cap is kept as damage reduction instead:
// a boss that should have 4x the cap has the cap as max health and takes 1/4 damage, which is the same fight.
// Player-count scaling, how it works:
// How it works:
//  - every 2 seconds, for each boss within RANGE blocks of a player, count the (non-spectator) players within RANGE of it
//  - health: a permanent max-health modifier (+HP_PER_PLAYER per extra player). The boss keeps the same % of its health,
//    so players joining or leaving mid-fight neither heal it nor hurt it. If everyone walks away it keeps its last value
//  - damage: every hit whose attacker is the boss (melee, its projectiles, spells that name it as the owner) is multiplied
//    by 1 + DMG_PER_PLAYER per extra player. Damage with no owner (some area effects) is not scaled

// ===================== tuning =====================
const DF_SCALE = {
  RANGE: 64,             // blocks: players this close to a boss count toward its scaling
  MAX_PLAYERS: 4,        // players beyond this add nothing (4 players = the strongest version)
  HP_PER_PLAYER: 0.5,    // +50% max health per extra player  (4 players = x2.5)
  DMG_PER_PLAYER: 0.15,  // +15% damage per extra player      (4 players = x1.45)
  // lighter health scaling for these (huge health pools already, or dragons you also raise as pets)
  LIGHT_HP_PER_PLAYER: 0.3,
  LIGHT: ['minecraft:ender_dragon', 'iceandfire:fire_dragon', 'iceandfire:ice_dragon', 'iceandfire:lightning_dragon'],
  // bosses of the adventure acts; anything in the #c:bosses entity tag is scaled too
  BOSSES: [
    'born_in_chaos_v1:supreme_bonescaller', 'born_in_chaos_v1:lord_pumpkinhead', 'mutantmonsters:mutant_zombie',
    'mowziesmobs:ferrous_wroughtnaut', 'mowziesmobs:umvuthi', 'mowziesmobs:frostmaw',
    'block_factorys_bosses:yeti', 'block_factorys_bosses:sandworm', 'block_factorys_bosses:kraken',
    'block_factorys_bosses:underworld_knight', 'block_factorys_bosses:infernal_dragon',
    'bosses_of_mass_destruction:lich', 'bosses_of_mass_destruction:obsidilith', 'bosses_of_mass_destruction:gauntlet',
    'bosses_of_mass_destruction:void_blossom', 'graveyard:lich', 'friendsandfoes:wildfire',
    'aquamirae:captain_cornelia', 'aquamirae:maze_mother', 'dwarfs_tyranny:skeleton_dwarf_king',
    'undergarden:forgotten_guardian', 'deeperdarker:stalker', 'minecraft:warden', 'minecraft:wither', 'minecraft:ender_dragon',
    'aether:slider', 'aether:valkyrie_queen', 'aether:sun_spirit', 'deep_aether:eots_controller',
    'cataclysm:netherite_monstrosity', 'cataclysm:ignis', 'cataclysm:the_harbinger', 'cataclysm:the_leviathan',
    'cataclysm:ancient_remnant', 'cataclysm:maledictus', 'cataclysm:ender_guardian', 'cataclysm:scylla',
    'iceandfire:fire_dragon', 'iceandfire:ice_dragon', 'iceandfire:lightning_dragon', 'illagerinvasion:invoker',
    // PLAN-20261218-04 phase A: AO bosses from mods we already had, plus Archaion (Legendary Monsters tags its own #c:bosses)
    'cataclysm:ender_golem', 'cataclysm:ignited_revenant', 'iceandfire:hydra', 'born_in_chaos_v1:pumpkinhead',
    'born_in_chaos_v1:sir_pumpkinhead', 'born_in_chaos_v1:sir_the_headless', 'discerning_the_eldritch:ascended_one',
    'cataclysm_spellbooks:ancient_ancient_remnant', 'archaion:last_of_deepslate',
    // phase B (Unusual End and Ars Nouveau tag their own #c:bosses)
    'alexsmobs:void_worm', 'ftboceanmobs:rift_weaver',
    // phase C (Eternal Starlight, Mine Cells and Bumblezone tag their own #c:bosses)
    'astral_dimension:jailor', 'astral_dimension:tower_of_malice', 'astral_dimension:void_giant', 'astral_dimension:void_titan',
    'astral_dimension:void_visage', 'astral_dimension:angel_boss',
    'theabyss:crystal_golem', 'theabyss:elder', 'theabyss:nightblade_boss', 'theabyss:the_roka',
    'remnants:forgotten_watcher', 'remnants:gravebound_warden', 'remnants:hollow_sovereign', 'remnants:ossukage',  // entities use the 'remnants' namespace (mod id is remnant_bosses)
    'pasterdream:black_beetle_mother',
    // PLAN-20261219-04: Kings & Monsters (no #c:bosses tag in the mod)
    'kingsandmonsters:ogre_lord',
  ],
}
const DF_DIFF = {
  // [name, boss health multiplier, boss damage multiplier]; index 3 needs difficulty=hard and the hardcore switch
  LEVELS: [['Easy', 0.6, 0.7], ['Normal', 1.0, 1.0], ['Hard', 1.5, 1.3], ['Hardcore', 2.5, 1.8]],
  FILE: 'kubejs/config/dragonfall_difficulty.json', // server-side file, not part of the pack: {"hardcore": true}
}
// ==================================================

const DF_RL = Java.loadClass('net.minecraft.resources.ResourceLocation')
const DF_Registries = Java.loadClass('net.minecraft.core.registries.Registries')
const DF_BuiltIn = Java.loadClass('net.minecraft.core.registries.BuiltInRegistries')
const DF_TagKey = Java.loadClass('net.minecraft.tags.TagKey')
const DF_Attributes = Java.loadClass('net.minecraft.world.entity.ai.attributes.Attributes')
const DF_AttrMod = Java.loadClass('net.minecraft.world.entity.ai.attributes.AttributeModifier')
const DF_AttrOp = Java.loadClass('net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation')
const DF_LivingEntity = Java.loadClass('net.minecraft.world.entity.LivingEntity')

const DF_SCALE_ID = DF_RL.parse('dragonfall:player_scaling')
const DF_DIFF_ID = DF_RL.parse('dragonfall:difficulty')
// generated table (dragonfall_boss_data.js loads before this file); empty if it is missing so the rest still works
const DF_TABLE = typeof DF_BOSS_DATA === 'undefined' ? {} : DF_BOSS_DATA
const DF_TIERS = typeof DF_BOSS_TIERS === 'undefined' ? {} : DF_BOSS_TIERS
const DF_ACTS = typeof DF_BOSS_ACTS === 'undefined' ? [] : DF_BOSS_ACTS
const DF_BOSS_TAG = DF_TagKey.create(DF_Registries.ENTITY_TYPE, DF_RL.parse('c:bosses'))
const DF_BOSS_SET = {}
DF_SCALE.BOSSES.forEach(id => { DF_BOSS_SET[id] = true })
Object.keys(DF_TABLE).forEach(id => { DF_BOSS_SET[id] = true })
const DF_LIGHT_SET = {}
DF_SCALE.LIGHT.forEach(id => { DF_LIGHT_SET[id] = true })
let dfScaleTick = 0
let dfScaleFailed = false

// KubeJS replaces Entity.getType() with one that returns the id string ("minecraft:wither");
// fall back to the registry key in case a plain EntityType comes back.
function dfTypeId(entity) {
  const t = entity.getType()
  const s = String(t)
  return s.indexOf(':') > 0 ? s : String(DF_BuiltIn.ENTITY_TYPE.getKey(t))
}

// A key that tells entities apart. KubeJS hides some getters behind properties (getStringUUID() was "not a
// function" in the tick), so try the forms in turn and fall back to the numeric entity id.
function dfEntityKey(e) {
  const tries = [
    () => e.getStringUUID(), () => e.stringUUID, () => e.getUUID(), () => e.uuid, () => e.UUID,
    () => e.getId(), () => e.id,
  ]
  for (let i = 0; i < tries.length; i++) {
    let v = null
    try { v = tries[i]() } catch (err) { v = null }
    if (v != null && String(v) !== 'undefined' && String(v) !== '') return String(v)
  }
  return 'unknown'
}

function dfIsBoss(entity) {
  if (entity.isPlayer()) return false
  return DF_BOSS_SET[dfTypeId(entity)] === true || DF_BuiltIn.ENTITY_TYPE.get(DF_RL.parse(dfTypeId(entity)))['is(net.minecraft.tags.TagKey)'](DF_BOSS_TAG) // explicit overload: Rhino finds is(TagKey) ambiguous
}

function dfApplyScale(boss, players) {
  const n = Math.min(Math.max(players, 1), DF_SCALE.MAX_PLAYERS)
  const data = boss.persistentData
  if (data.contains('df_scale_players') && data.getInt('df_scale_players') === n) return
  data.putInt('df_scale_players', n)
  const hpPer = DF_LIGHT_SET[dfTypeId(boss)] ? DF_SCALE.LIGHT_HP_PER_PLAYER : DF_SCALE.HP_PER_PLAYER
  const attr = boss.getAttribute(DF_Attributes.MAX_HEALTH)
  if (attr == null) return
  const oldMax = boss.getMaxHealth()
  const ratio = oldMax > 0 ? boss.getHealth() / oldMax : 1
  attr['removeModifier(net.minecraft.resources.ResourceLocation)'](DF_SCALE_ID) // explicit overload: Rhino finds the plain call ambiguous
  if (n > 1) attr.addPermanentModifier(new DF_AttrMod(DF_SCALE_ID, hpPer * (n - 1), DF_AttrOp.ADD_MULTIPLIED_TOTAL))
  boss.setHealth(Math.max(1, boss.getMaxHealth() * ratio))
}

// ---------- tier floor ----------
function dfRaiseBase(entity, attribute, floor) {
  var attr = entity.getAttribute(attribute)
  if (attr == null) return
  if (attr.getBaseValue() < floor) attr.setBaseValue(floor)
}

function dfApplyTier(boss, tier, kind) {
  var t = DF_TIERS[String(tier)]
  if (!t) return
  var oldMax = boss.getMaxHealth()
  var ratio = oldMax > 0 ? boss.getHealth() / oldMax : 1
  dfRaiseBase(boss, DF_Attributes.MAX_HEALTH, kind === 1 ? t[0] / 2 : t[0])
  dfRaiseBase(boss, DF_Attributes.ATTACK_DAMAGE, t[1])
  dfRaiseBase(boss, DF_Attributes.ARMOR, t[2])
  boss.setHealth(Math.max(1, boss.getMaxHealth() * ratio))
}

// ---------- server difficulty ----------
let dfHardcore = null // read from the file on first use, so /reload picks up a hand edit

function dfCfgFlag(cfg, key) {
  var v = null
  try { v = cfg[key] } catch (e) { v = null }
  if (v == null || String(v) === 'undefined') { try { v = cfg.get(key) } catch (e2) { v = null } }
  return String(v) === 'true'
}

function dfReadHardcore() {
  var cfg = JsonIO.read(DF_DIFF.FILE)
  if (cfg == null) {
    JsonIO.write(DF_DIFF.FILE, { hardcore: false })
    return false
  }
  return dfCfgFlag(cfg, 'hardcore')
}

function dfIsHardcore() {
  if (dfHardcore === null) {
    try {
      dfHardcore = dfReadHardcore()
    } catch (e) {
      dfHardcore = false
      console.error(`[Dragonfall] boss scaling: cannot read ${DF_DIFF.FILE}, hardcore switch off: ${e}`)
    }
  }
  return dfHardcore
}

function dfWorldDifficulty(server) {
  var key = ''
  try { key = String(server.getWorldData().getDifficulty().getKey()) } catch (e) { key = '' }
  if (key === '' || key === 'undefined') { try { key = String(server.overworld().getDifficulty()) } catch (e2) { key = 'normal' } }
  return key.toLowerCase()
}

// 0 Easy (and peaceful), 1 Normal, 2 Hard, 3 Hardcore
function dfDifficultyLevel(server) {
  var key = dfWorldDifficulty(server)
  if (key === 'peaceful' || key === 'easy') return 0
  if (key === 'hard') return dfIsHardcore() ? 3 : 2
  return 1
}

function dfDifficultyLine(server) {
  var lv = DF_DIFF.LEVELS[dfDifficultyLevel(server)]
  return `Boss difficulty: ${lv[0]} (health x${lv[1]}, damage x${lv[2]})`
}

function dfApplyDifficulty(boss, level) {
  var mult = DF_DIFF.LEVELS[level][1]
  var attr = boss.getAttribute(DF_Attributes.MAX_HEALTH)
  if (attr == null) return
  var oldMax = boss.getMaxHealth()
  var ratio = oldMax > 0 ? boss.getHealth() / oldMax : 1
  attr['removeModifier(net.minecraft.resources.ResourceLocation)'](DF_DIFF_ID)
  if (mult !== 1) attr.addPermanentModifier(new DF_AttrMod(DF_DIFF_ID, mult - 1, DF_AttrOp.ADD_MULTIPLIED_TOTAL))
  boss.setHealth(Math.max(1, boss.getMaxHealth() * ratio))
}

// Tier and difficulty are set once, the first time the boss is seen near a player ("df_diff" marks it).
function dfPrepareBoss(boss, level) {
  var data = boss.persistentData
  if (data.contains('df_diff')) return
  var row = DF_TABLE[dfTypeId(boss)]
  if (row) dfApplyTier(boss, row[1], row[2])
  dfApplyDifficulty(boss, level)
  data.putInt('df_diff', level)
}

// Health the game cannot show (above the max-health cap) becomes damage reduction: "df_hp_div" = wanted / real max health.
function dfSyncHealthCap(boss) {
  var attr = boss.getAttribute(DF_Attributes.MAX_HEALTH)
  if (attr == null) return
  var data = boss.persistentData
  var mult = 1
  if (data.contains('df_diff')) mult *= DF_DIFF.LEVELS[Math.min(Math.max(data.getInt('df_diff'), 0), 3)][1]
  var n = data.contains('df_scale_players') ? data.getInt('df_scale_players') : 1
  if (n > 1) mult *= 1 + (DF_LIGHT_SET[dfTypeId(boss)] ? DF_SCALE.LIGHT_HP_PER_PLAYER : DF_SCALE.HP_PER_PLAYER) * (n - 1)
  var real = boss.getMaxHealth()
  var div = real > 0 ? attr.getBaseValue() * mult / real : 1
  data.putDouble('df_hp_div', div > 1.01 ? div : 1)
}

// ---------- which Act is this boss ----------
const $DfBossQuestsAPI = Java.loadClass('dev.ftb.mods.ftbquests.api.FTBQuestsAPI')
let dfActQuests = null
let dfNoticed = {}
let dfNoticedCount = 0

// The Act the player's team is in: 1 + the number of Acts finished in a row (the last Act stays the last).
function dfPlayerAct(player) {
  var file = $DfBossQuestsAPI.api().getQuestFile(false)
  if (dfActQuests == null) {
    dfActQuests = {}
    file.forAllQuests(q => { dfActQuests[String(q.getCodeString())] = q })
  }
  var team = file.getOrCreateTeamData(player)
  var act = 1
  for (var i = 0; i < DF_ACTS.length; i++) {
    var quest = dfActQuests[DF_ACTS[i][0]]
    if (!quest || !team.isCompleted(quest)) break
    act = Math.min(i + 2, DF_ACTS.length)
  }
  return act
}

// First hit of a player on a boss from the table: say which Act and tier it belongs to (action bar),
// and warn in chat when that Act is above the player's own.
function dfBossNotice(player, boss) {
  if (boss == null) return
  var row = DF_TABLE[dfTypeId(boss)]
  if (!row) return
  var key = dfEntityKey(player) + '>' + dfEntityKey(boss)
  if (dfNoticed[key]) return
  if (++dfNoticedCount > 2000) { dfNoticed = {}; dfNoticedCount = 0 }
  dfNoticed[key] = true
  var label = `${row[3]} | Act ${row[0]} | Tier ${row[1]}` + (row[2] === 2 ? ' | optional boss' : '')
  player.displayClientMessage(Text.gold(label), true)
  var act = 0
  try { act = dfPlayerAct(player) } catch (e) { act = 0 }
  if (act > 0 && row[0] > act) {
    player.tell(Text.red('[Dragonfall] ').append(Text.white(`${row[3]} belongs to Act ${row[0]} and you are in Act ${act}. Expect a much harder fight. The kill still counts for its quest.`)))
  }
}

// Rhino reports const/let declared directly inside a try block as "redeclaration of var",
// so the try bodies live in their own functions.
function dfTierSelfTest(event) {
  var level = event.server.overworld()
  var mob = DF_BuiltIn.ENTITY_TYPE.get(DF_RL.parse('minecraft:zombie')).create(level)
  var keys = Object.keys(DF_TIERS)
  if (keys.length === 0) { mob.discard(); console.error('[Dragonfall] boss scaling tier self-test FAILED: no tier table (dragonfall_boss_data.js not loaded)'); return }
  var t = DF_TIERS['1']
  mob.setHealth(mob.getMaxHealth() / 2)
  dfApplyTier(mob, 1, 0)
  var okTier = Math.abs(mob.getMaxHealth() - t[0]) < 0.01 && Math.abs(mob.getHealth() - t[0] / 2) < 0.01 &&
    mob.getAttribute(DF_Attributes.ATTACK_DAMAGE).getBaseValue() >= t[1] && mob.getAttribute(DF_Attributes.ARMOR).getBaseValue() >= t[2]
  dfApplyDifficulty(mob, 3)
  var okDiff = Math.abs(mob.getMaxHealth() - t[0] * DF_DIFF.LEVELS[3][1]) < 0.01
  // a tier far above the max-health cap: the rest must come back as damage reduction
  dfApplyDifficulty(mob, 1)
  mob.persistentData.putInt('df_diff', 1)
  mob.getAttribute(DF_Attributes.MAX_HEALTH).setBaseValue(1000000)
  dfSyncHealthCap(mob)
  var cap = mob.getMaxHealth()
  var div = mob.persistentData.getDouble('df_hp_div')
  var okCap = Math.abs(div * cap - 1000000) < 1
  mob.discard()
  if (okTier && okDiff && okCap) console.info(`[Dragonfall] boss scaling tier self-test ok (max health cap ${cap})`)
  else console.error(`[Dragonfall] boss scaling tier self-test FAILED: tier ${okTier}, difficulty ${okDiff}, cap ${okCap} (cap ${cap}, div ${div})`)
}

// Base values each mod gives its boss, next to the tier floor (read in the CI log to tune tools/boss_table.py).
function dfLogBossStats() {
  var DefaultAttributes = Java.loadClass('net.minecraft.world.entity.ai.attributes.DefaultAttributes')
  var read = (sup, a) => sup.hasAttribute(a) ? Math.round(sup.getBaseValue(a) * 10) / 10 : '-'
  Object.keys(DF_TABLE).forEach(id => {
    var row = DF_TABLE[id]
    var line = ''
    try {
      var sup = DefaultAttributes.getSupplier(DF_BuiltIn.ENTITY_TYPE.get(DF_RL.parse(id)))
      line = `hp=${read(sup, DF_Attributes.MAX_HEALTH)} atk=${read(sup, DF_Attributes.ATTACK_DAMAGE)} armor=${read(sup, DF_Attributes.ARMOR)}`
    } catch (e) {
      line = 'no default attributes'
    }
    var t = DF_TIERS[String(row[1])] || [0, 0, 0]
    console.info(`[Dragonfall] boss stats ${id} Act ${row[0]} T${row[1]}: mod ${line}, floor hp=${row[2] === 1 ? t[0] / 2 : t[0]} atk=${t[1]} armor=${t[2]}`)
  })
}

function dfBossSelfTest(event) {
  const level = event.server.overworld()
  const boss = DF_BuiltIn.ENTITY_TYPE.get(DF_RL.parse('minecraft:wither')).create(level)
  const base = boss.getMaxHealth()
  boss.setHealth(base / 2)
  dfApplyScale(boss, 3)
  const okUp = Math.abs(boss.getMaxHealth() - base * (1 + 2 * DF_SCALE.HP_PER_PLAYER)) < 0.01 && Math.abs(boss.getHealth() - boss.getMaxHealth() / 2) < 0.01
  dfApplyScale(boss, 1)
  const okSolo = Math.abs(boss.getMaxHealth() - base) < 0.01 && Math.abs(boss.getHealth() - base / 2) < 0.01
  // a plain mob goes through the #c:bosses tag check and the UUID key, like the per-tick scan does
  const mob = DF_BuiltIn.ENTITY_TYPE.get(DF_RL.parse('minecraft:zombie')).create(level)
  const mobBoss = dfIsBoss(mob)
  const mobKey = dfEntityKey(mob)
  const okMob = String(mobBoss) === 'false' && mobKey !== 'unknown' && mobKey !== dfEntityKey(boss)
  mob.discard()
  if (okUp && okSolo && okMob && dfIsBoss(boss)) console.info('[Dragonfall] boss scaling self-test ok')
  else console.error(`[Dragonfall] boss scaling self-test FAILED: base ${base}, up ${okUp}, solo ${okSolo}, plain mob ${okMob} (zombie counted as boss: ${mobBoss}, key ${mobKey})`)
  boss.discard()
}

// KubeJS does not expose Object.equals on game objects ("Cannot find function equals in object ServerLevel"),
// so players are matched to a boss by the id of the dimension they stand in.
function dfDimId(level) {
  var tries = [() => level.dimension, () => level.getDimension(), () => level.dimension().location(), () => level.dimension()]
  for (var i = 0; i < tries.length; i++) {
    var v = null
    try { v = tries[i]() } catch (err) { v = null }
    if (v != null && typeof v !== 'function' && String(v) !== 'undefined' && String(v) !== '') return String(v)
  }
  return 'unknown'
}

function dfBossScaleTick(event) {
  const all = event.server.getPlayerList().getPlayers()
  const players = []
  for (let i = 0; i < all.size(); i++) { let p = all.get(i); if (!p.isSpectator() && p.isAlive()) players.push(p) }
  if (players.length === 0) return
  const seen = {}
  const level = dfDifficultyLevel(event.server)
  const r2 = DF_SCALE.RANGE * DF_SCALE.RANGE
  const dims = players.map(p => dfDimId(p.level))
  players.forEach((p, pi) => {
    let near = p.level.getEntitiesOfClass(DF_LivingEntity, p.getBoundingBox().inflate(DF_SCALE.RANGE))
    for (let i = 0; i < near.size(); i++) {
      let e = near.get(i)
      let key = dfEntityKey(e)
      if (seen[key] || !e.isAlive() || !dfIsBoss(e)) continue
      seen[key] = true
      let count = 0
      // e was found in p's level, so "same level as e" is "same dimension as p"
      players.forEach((q, qi) => { if (dims[qi] === dims[pi] && q.distanceToSqr(e) <= r2) count++ })
      dfPrepareBoss(e, level)
      dfApplyScale(e, count)
      dfSyncHealthCap(e)
    }
  })
}

ServerEvents.loaded(event => {
  const unknown = DF_SCALE.BOSSES.filter(id => !DF_BuiltIn.ENTITY_TYPE.containsKey(DF_RL.parse(id)))
  unknown.forEach(id => console.error(`[Dragonfall] missing entity: ${id} (boss scaling)`))
  Object.keys(DF_TABLE).filter(id => !DF_BuiltIn.ENTITY_TYPE.containsKey(DF_RL.parse(id)))
    .forEach(id => console.error(`[Dragonfall] missing entity: ${id} (boss table, tools/boss_table.py)`))
  try {
    dfTierSelfTest(event)
  } catch (e) {
    console.error(`[Dragonfall] boss scaling tier self-test FAILED: ${e}`)
  }
  try {
    dfLogBossStats()
  } catch (e) {
    console.error(`[Dragonfall] boss scaling stats failed: ${e}`)
  }
  try {
    if (event.server.isHardcore()) console.warn('[Dragonfall] boss scaling WARNING: server.properties has hardcore=true (permadeath). The pack\'s Hardcore level does not need it: use difficulty=hard and /dragonfall difficulty hardcore on')
    console.info(`[Dragonfall] boss scaling difficulty: ${dfDifficultyLine(event.server)}, world difficulty ${dfWorldDifficulty(event.server)}, hardcore switch ${dfIsHardcore() ? 'on' : 'off'}, ${Object.keys(DF_TABLE).length} bosses in the tier table`)
  } catch (e) {
    console.error(`[Dragonfall] boss scaling difficulty FAILED: ${e}`)
  }
  // self-test on a boss that is created but never added to the world: 3 players -> x2 health, same health %
  try {
    dfBossSelfTest(event)
  } catch (e) {
    console.error(`[Dragonfall] boss scaling self-test FAILED: ${e}`)
  }
  console.info(`[Dragonfall] boss scaling loaded: ${DF_SCALE.BOSSES.length} bosses + #c:bosses, range ${DF_SCALE.RANGE}, +${DF_SCALE.HP_PER_PLAYER * 100}% HP / +${DF_SCALE.DMG_PER_PLAYER * 100}% damage per extra player, max ${DF_SCALE.MAX_PLAYERS}`)
})

ServerEvents.tick(event => {
  if (dfScaleFailed || ++dfScaleTick % 40 !== 0) return
  try {
    dfBossScaleTick(event)
  } catch (e) {
    dfScaleFailed = true // log once instead of every 2 seconds
    console.error(`[Dragonfall] boss scaling failed: ${e}`)
  }
})

// KubeJS wraps DamageSource: the attacker is source.actual (getActual()), not getEntity().
function dfAttacker(source) {
  if (typeof source.getActual === 'function') return source.getActual()
  if (typeof source.getEntity === 'function') return source.getEntity()
  return null
}

let dfHurtFailed = false
let dfNoticeFailed = false
function dfBossHurt(event) {
  var mult = 1
  // health above the game's cap, kept as damage reduction on the boss
  const victim = event.getEntity()
  if (victim != null && !victim.isPlayer()) {
    var vdata = victim.persistentData
    if (vdata.contains('df_hp_div')) {
      var div = vdata.getDouble('df_hp_div')
      if (div > 1) mult /= div
    }
  }
  const attacker = dfAttacker(event.source)
  if (attacker != null && attacker.isPlayer()) {
    if (!dfNoticeFailed) {
      try {
        dfBossNotice(attacker, victim)
      } catch (e) {
        dfNoticeFailed = true // log once
        console.error(`[Dragonfall] boss scaling Act notice failed: ${e}`)
      }
    }
  } else if (attacker != null) {
    var adata = attacker.persistentData
    if (adata.contains('df_scale_players')) {
      var n = adata.getInt('df_scale_players')
      if (n > 1) mult *= 1 + DF_SCALE.DMG_PER_PLAYER * (n - 1)
    }
    if (adata.contains('df_diff')) mult *= DF_DIFF.LEVELS[Math.min(Math.max(adata.getInt('df_diff'), 0), 3)][2]
  }
  if (mult !== 1) event.setDamage(event.getDamage() * mult)
}

EntityEvents.beforeHurt(event => {
  if (dfScaleFailed || dfHurtFailed) return
  try {
    dfBossHurt(event)
  } catch (e) {
    dfHurtFailed = true // log once
    console.error(`[Dragonfall] missing boss damage scaling: ${e}`)
  }
})

// ---------- /dragonfall difficulty ----------
// Everyone can read the level; only ops (permission 2) can flip the Hardcore switch. Bosses already spawned keep their level.
function dfDifficultyCmd(ctx, set) {
  try {
    var server = ctx.source.server
    if (set !== null) {
      dfHardcore = set
      JsonIO.write(DF_DIFF.FILE, { hardcore: set })
      console.info(`[Dragonfall] boss scaling: hardcore switch ${set ? 'on' : 'off'}`)
    }
    ctx.source.sendSystemMessage(Text.gold('[Dragonfall] ' + dfDifficultyLine(server)))
    if (dfIsHardcore() && dfDifficultyLevel(server) !== 3) {
      ctx.source.sendSystemMessage(Text.white('The Hardcore switch is on, but it only counts when the world difficulty is hard (/difficulty hard, or difficulty=hard in server.properties).'))
    }
  } catch (e) {
    console.error(`[Dragonfall] boss scaling difficulty command failed: ${e}`)
  }
  return 1
}

ServerEvents.commandRegistry(event => {
  const { commands: Commands } = event
  event.register(Commands.literal('dragonfall')
    .then(Commands.literal('difficulty')
      .executes(ctx => dfDifficultyCmd(ctx, null))
      .then(Commands.literal('hardcore')
        .requires(src => src.hasPermission(2))
        .then(Commands.literal('on').executes(ctx => dfDifficultyCmd(ctx, true)))
        .then(Commands.literal('off').executes(ctx => dfDifficultyCmd(ctx, false))))))
})

// Tell each player the level when they join, and send it to the client (channel "dragonfall_difficulty") for the HUD.
function dfDifficultyLogin(event) {
  var player = event.player
  var level = dfDifficultyLevel(player.server)
  player.tell(Text.gold('[Dragonfall] ' + dfDifficultyLine(player.server)))
  try {
    player.sendData('dragonfall_difficulty', { level: level, name: DF_DIFF.LEVELS[level][0] })
  } catch (e) {
    // the HUD part is optional; the chat line above already told the player
  }
}

let dfLoginFailed = false
PlayerEvents.loggedIn(event => {
  if (dfLoginFailed) return
  try {
    dfDifficultyLogin(event)
  } catch (e) {
    dfLoginFailed = true // log once
    console.error(`[Dragonfall] boss scaling difficulty notice failed: ${e}`)
  }
})
