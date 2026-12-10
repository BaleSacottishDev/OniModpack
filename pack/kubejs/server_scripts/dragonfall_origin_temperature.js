// Dragonfall: Neo Origins writes its race heat/cold tolerances for the Cold Sweat mod only (*_coldsweat_* powers,
// required_mods cold_sweat), and this pack uses Survive, so they did nothing. kubejs/data/neoorigins/origins/powers/
// replaces those 25 powers with Survive's own attributes (survive:generic.heat_resistance / cold_resistance,
// 2 by default = degrees C of tolerance around 37). Mapping: +0.25 -> +1, +0.5 -> +2, +0.75 -> +3, +1.0 -> +5
// (same as Fire Resistance), weakness -0.25 -> -0.5, -0.5 -> -1. Data only, nothing runs per tick.
// This script only checks at server start that the attributes exist and every power loaded.
const DF_TEMP_POWERS = ['abyssal_coldsweat_cold_resist', 'avian_coldsweat_cold_resist', 'blazeling_coldsweat_cold_weakness', 'blazeling_coldsweat_heat_resist', 'cave_dragon_coldsweat_heat_resist', 'cinderborn_coldsweat_cold_weakness', 'cinderborn_coldsweat_heat_resist', 'enderian_coldsweat_cold_resist', 'enderite_coldsweat_cold_resist', 'fire_mage_coldsweat_cold_weakness', 'fire_mage_coldsweat_heat_resist', 'frostborn_coldsweat_cold_resist', 'frostborn_coldsweat_heat_weakness', 'kraken_coldsweat_cold_resist', 'merling_coldsweat_cold_resist', 'piglin_coldsweat_cold_weakness', 'piglin_coldsweat_heat_resist', 'sculkborn_coldsweat_cold_resist', 'sea_dragon_coldsweat_cold_resist', 'sea_dragon_coldsweat_heat_weakness', 'siren_coldsweat_cold_resist', 'strider_coldsweat_cold_weakness', 'strider_coldsweat_heat_resist', 'warden_coldsweat_cold_resist', 'windwalker_coldsweat_cold_resist']

function dfCheckOriginTemperature() {
  const RL = Java.loadClass('net.minecraft.resources.ResourceLocation')
  const BuiltInRegistries = Java.loadClass('net.minecraft.core.registries.BuiltInRegistries')
  const Powers = Java.loadClass('com.cyberday1.neoorigins.data.PowerDataManager').INSTANCE
  let problems = []
  // 'survive' + ':' split so tools/gen_selfcheck.py does not read these as item ids
  ;['heat_resistance', 'cold_resistance'].forEach(name => {
    let id = 'survive' + ':generic.' + name
    if (!BuiltInRegistries.ATTRIBUTE.containsKey(RL.parse(id))) problems.push(`attribute ${id}`)
  })
  DF_TEMP_POWERS.forEach(name => {
    if (Powers.getPower(RL.parse('neoorigins:' + name)) == null) problems.push(`power ${name}`)
  })
  if (problems.length > 0) console.error(`[Dragonfall] origin temperature FAILED: not loaded: ${problems.join(', ')}`)
  else console.info(`[Dragonfall] origin temperature ok: ${DF_TEMP_POWERS.length} race tolerances use Survive`)
}

ServerEvents.loaded(event => {
  try {
    dfCheckOriginTemperature()
  } catch (e) {
    console.error(`[Dragonfall] origin temperature FAILED: ${e}`)
  }
})
