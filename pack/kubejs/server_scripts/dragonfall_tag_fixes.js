// Dragonfall Kingdom: some mods ship tags that point at things from mods we do not have
// (an unused Create: Bionics item, a Magic From The East raw jade item).
// A tag with a missing required entry fails to load completely (KubeJS reports it as an error,
// and Medieval Buildings' structure biome tags failing means those buildings never spawn).
// Removing just the missing entries lets the rest of each tag load normally.
ServerEvents.tags('item', event => {
  event.remove('create:upright_on_belt', 'createbionics:replete_item')
  event.remove('c:raw_materials/jade', 'iss_magicfromtheeast:raw_jade')
  // Deeper and Darker: Spellbooks 1.3.3 tags 'darkermagic:whispers_staff', but the item is 'whisper_staff'.
  // The missing entry breaks minecraft:enchantable/equippable (and c:enchantables, which includes it).
  event.remove('minecraft:enchantable/equippable', 'darkermagic:whispers_staff')
  event.add('minecraft:enchantable/equippable', 'darkermagic:whisper_staff')
  // Reliquified: Iron's Spells 0.2.8 tags 'bloodied_voodoo_doll', but the item is 'bloody_voodoo_doll'.
  event.remove('relics:relics', 'reliquified_irons_spells_and_spellbooks:bloodied_voodoo_doll')
  event.add('relics:relics', 'reliquified_irons_spells_and_spellbooks:bloody_voodoo_doll')
})

// Medieval Buildings' structure biome tags (has_structure/tower, fort, house_1, house_2) list Terralith,
// Biomes We've Gone and Regions Unexplored biomes as required entries. They are overridden in
// kubejs/data/medieval_buildings/tags/worldgen/biome/has_structure/ with every modded biome marked optional.

// Unusual End 2.3.1b lists its gem items in Blueprint's trim material tag instead of its trim material ids,
// so blueprint:generates_overrides fails to load. Swap in the real trim materials.
ServerEvents.tags('trim_material', event => {
  try {
    event.remove('blueprint:generates_overrides', ['unusualend:prismalite_gem', 'unusualend:shiny_crystal', 'unusualend:citrine_chunk', 'unusualend:pearlescent_ingot'])
    event.add('blueprint:generates_overrides', ['unusualend:prismatic_material', 'unusualend:shiny_material', 'unusualend:citrine_material', 'unusualend:pearlescent_material'])
  } catch (e) {
    console.error('[Dragonfall] trim material tag fix failed: ' + e)
  }
})
