// Log spam fixes.
// Villager Recruits' "arrow cleaner" asks the world for entities inside an infinite box every few
// seconds. Sable (Create Aeronautics physics) refuses that query and prints an ERROR with a full
// stack trace each time, which floods logs/latest.log. Turning the cleaner off stops it.
// Side effect: arrows shot by recruits stay on the ground until they despawn normally (1 minute).
// (Copycats+ physics data naming removed blocks is overridden in kubejs/data/copycats/physics_block_properties.)
const DF_RECRUITS_CONFIG = Java.loadClass('com.talhanation.recruits.config.RecruitsServerConfig')

ServerEvents.loaded(event => {
  if (DF_RECRUITS_CONFIG.AllowArrowCleaning.get()) DF_RECRUITS_CONFIG.AllowArrowCleaning.set(false)
  console.info(`[Dragonfall] recruits arrow cleaning: ${DF_RECRUITS_CONFIG.AllowArrowCleaning.get()}`)
})
