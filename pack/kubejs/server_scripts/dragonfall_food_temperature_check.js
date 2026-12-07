// Checks that Survive picked up the warming/cooling food data from kubejs/data (tools/gen_food_temperature.py).
// A miss is logged as "[Dragonfall] missing ..." which fails the CI smoke test.
ServerEvents.loaded(event => {
  try {
    const DF_SurviveDataMaps = Java.loadClass('com.stereowalker.survive.world.DataMaps$Server')
    const DF_FoodRL = Java.loadClass('net.minecraft.resources.ResourceLocation')
    const dfFoodProbes = ['farmersdelight:beef_stew', 'farmersdelight:melon_popsicle', 'kaleidoscope_tavern:whiskey']
    dfFoodProbes.forEach(id => {
      if (!DF_SurviveDataMaps.consummableItem.containsKey(DF_FoodRL.parse(id))) console.error(`[Dragonfall] missing survive food data: ${id}`)
    })
    console.info(`[Dragonfall] survive food data: ${DF_SurviveDataMaps.consummableItem.size()} consumables loaded`)
  } catch (e) {
    console.error(`[Dragonfall] missing survive food data check: ${e}`)
  }
})
