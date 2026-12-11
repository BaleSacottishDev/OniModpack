#!/usr/bin/env python3
"""Generate the approved v0.12.5 spawn overrides. Run with --verify-jar PATH to audit pinned Born in Chaos 1.7.6 inputs."""
from pathlib import Path
import argparse, json, math, zipfile
ROOT = Path(__file__).resolve().parents[1]
# Pinned mod's original weights/groups, retained for reproducible auditing.
RULES = [('baby_skeleton', 25, 1, 2, 'haunted'),
 ('baby_spider', 16, 3, 5, 'forest'),
 ('barrel_zombie', 25, 1, 1, 'haunted'),
 ('bloody_gadfly', 15, 1, 1, 'marsh'),
 ('bonescaller', 11, 1, 1, 'haunted'),
 ('corpse_fish', 7, 3, 5, 'water'),
 ('corpse_fly', 12, 1, 3, 'marsh'),
 ('dark_vortex', 14, 1, 1, 'haunted'),
 ('decaying_zombie', 30, 1, 1, 'marsh'),
 ('decrepit_skeleton', 20, 1, 1, 'haunted'),
 ('dire_hound_leader', 4, 1, 1, 'forest'),
 ('door_knight', 13, 1, 1, 'haunted'),
 ('dread_hound', 15, 3, 5, 'forest'),
 ('fallen_chaos_knight', 5, 1, 1, 'haunted'),
 ('glutton_fish', 2, 1, 1, 'water'),
 ('krampus', 2, 1, 1, 'cold'),
 ('krampus_henchman', 9, 2, 3, 'cold'),
 ('lifestealer', 3, 1, 1, 'haunted'),
 ('missioner', 4, 1, 1, 'haunted'),
 ('mother_spider', 13, 1, 1, 'forest'),
 ('mrs_pumpkin', 13, 1, 1, 'pumpkin'),
 ('mr_pumpkin', 15, 1, 3, 'pumpkin'),
 ('nightmare_stalker', 4, 1, 1, 'haunted'),
 ('phantom_creeper', 8, 1, 1, 'haunted'),
 ('pumpkin_bruiser', 10, 1, 1, 'pumpkin'),
 ('pumpkin_dunce', 16, 3, 3, 'pumpkin'),
 ('restless_spirit', 20, 1, 1, 'haunted'),
 ('senor_pumpkin', 10, 1, 2, 'pumpkin'),
 ('siamese_skeletons', 16, 1, 1, 'haunted'),
 ('sir_pumpkinhead', 4, 1, 1, 'pumpkin'),
 ('skeleton_demoman', 12, 1, 1, 'haunted'),
 ('skeleton_thrasher', 8, 1, 1, 'haunted'),
 ('spiritof_chaos', 8, 1, 1, 'haunted'),
 ('spirit_guide_assistant', 9, 2, 2, 'haunted'),
 ('spirit_guide', 16, 1, 1, 'haunted'),
 ('supreme_bonescaller', 1, 1, 1, 'haunted'),
 ('swarmer', 11, 1, 1, 'forest'),
 ('zombie_bruiser', 16, 1, 1, 'haunted'),
 ('zombie_clown', 8, 1, 1, 'haunted'),
 ('zombie_fisherman', 30, 1, 1, 'water'),
 ('zombie_lumberjack', 25, 1, 1, 'forest')]
STRONG = set("bonescaller supreme_bonescaller fallen_chaos_knight lifestealer missioner nightmare_stalker sir_pumpkinhead dire_hound_leader".split())
def optional(value):
    return {"id": value, "required": False}
HABITATS = {
    "forest": ["#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:dark_forest", optional("#c:is_forest")],
    "marsh": ["minecraft:swamp", "minecraft:mangrove_swamp", optional("#c:is_swamp")],
    "cold": ["minecraft:snowy_plains", "minecraft:ice_spikes", "minecraft:snowy_taiga", "minecraft:snowy_slopes", "minecraft:frozen_peaks", "minecraft:jagged_peaks", "minecraft:grove", optional("#c:is_snowy"), optional("#c:is_icy")],
    "water": ["#minecraft:is_river", "#minecraft:is_ocean", "minecraft:swamp", "minecraft:mangrove_swamp", optional("#c:is_swamp")],
    "pumpkin": ["#minecraft:is_forest", "minecraft:dark_forest", optional("#c:is_forest")],
    "haunted": ["minecraft:dark_forest", "minecraft:swamp", "minecraft:mangrove_swamp", "#minecraft:is_badlands", optional("#c:is_spooky"), optional("#c:is_swamp")],
    "bones": ["minecraft:dark_forest", "#minecraft:is_badlands", optional("biomesoplenty:ominous_woods"), optional("biomesoplenty:dead_forest")],
}
def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8", newline="\n")
def generate(jar=None):
    assert len(RULES) == 41 and len({r[0] for r in RULES}) == 41
    assert STRONG <= {r[0] for r in RULES}
    if jar:
        with zipfile.ZipFile(jar) as z:
            broad = {}
            for n in z.namelist():
                if "/biome_modifier/" in n and n.endswith(".json"):
                    a = json.loads(z.read(n))
                    if a.get("type") == "neoforge:add_spawns" and a.get("biomes") == {"type": "neoforge:any"}:
                        broad[a["spawners"]["type"].split(":")[1]] = a["spawners"]
            assert set(broad) == {r[0] for r in RULES}, "Pinned mod pool changed; review rules before regenerating"
            for name, weight, lo, hi, group in RULES:
                assert broad[name] == {"type": "born_in_chaos_v1:" + name, "weight": weight, "minCount": lo, "maxCount": hi}, name
    data = ROOT / "pack/kubejs/data"
    for name, weight, lo, hi, group in RULES:
        assert group in HABITATS
        spawner = {"type": "born_in_chaos_v1:" + name, "weight": 1 if name in STRONG else math.ceil(weight / 3), "minCount": 1, "maxCount": 1 if name in STRONG else min(hi, 2)}
        # AND prevents environmental tags from extending spawns into other dimensions.
        selection = {"type": "neoforge:and", "values": ["#minecraft:is_overworld", "#dragonfall:spawns/" + group]}
        write(data / "born_in_chaos_v1/neoforge/biome_modifier" / (name + "_biome_modifier.json"), {"type": "neoforge:add_spawns", "biomes": selection, "spawners": spawner})
    for group, values in HABITATS.items():
        write(data / "dragonfall/tags/worldgen/biome/spawns" / (group + ".json"), {"replace": False, "values": values})
    print("Generated 41 Born in Chaos modifiers and 7 habitat tags")
if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--verify-jar", type=Path)
    generate(parser.parse_args().verify_jar)
