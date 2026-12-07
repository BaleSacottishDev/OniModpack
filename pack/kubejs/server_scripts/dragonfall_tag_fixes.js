// Dragonfall Kingdom: some mods ship tags that point at things from mods we do not have
// (Terralith biomes, an unused Create: Bionics item, a Magic From The East raw jade item).
// A tag with a missing required entry fails to load completely (KubeJS reports it as an error,
// and Medieval Buildings' structure biome tags failing means those buildings never spawn).
// Removing just the missing entries lets the rest of each tag load normally.
ServerEvents.tags('item', event => {
  event.remove('create:upright_on_belt', 'createbionics:replete_item')
  event.remove('c:raw_materials/jade', 'iss_magicfromtheeast:raw_jade')
})

ServerEvents.tags('worldgen/biome', event => {
  const missing = ['terralith:ancient_sands', 'terralith:arid_highlands']
  ;['tower', 'fort', 'house_1', 'house_2'].forEach(s => event.remove(`medieval_buildings:has_structure/${s}`, missing))
})
