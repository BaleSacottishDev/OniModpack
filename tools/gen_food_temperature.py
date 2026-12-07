#!/usr/bin/env python3
"""Generates Survive food data in pack/kubejs/data/<mod>/survive_modifiers/consumables/items/<item>.json
so some foods warm the player (Survive's Heated effect) and some cool them down (Chilled effect).
Survive reads these files as normal datapack data; KubeJS loads kubejs/data as a datapack.
Edit the lists below, then run:  python3 tools/gen_food_temperature.py"""
import json, os, glob
ROOT = os.path.join(os.path.dirname(__file__), '..')
OUT = os.path.join(ROOT, 'pack', 'kubejs', 'data')

# kind -> (thirst, hydration, thirst_chance)  [hydration must stay 1.0-4.0]
FOOD = (0, 1.0, 0.0)       # solid food: no water
SOUP = (2, 1.0, 0.0)       # soups and stews give a little water
COLD_DRINK = (4, 2.0, 0.0) # juices, iced tea, ice cream drinks
ALCOHOL = (1, 1.0, 0.3)    # spirits: barely quench and can make you thirsty

WARM = {
    SOUP: [
        'minecraft:mushroom_stew', 'minecraft:rabbit_stew',
        'farmersdelight:hot_cocoa', 'farmersdelight:beef_stew', 'farmersdelight:chicken_soup',
        'farmersdelight:vegetable_soup', 'farmersdelight:fish_stew', 'farmersdelight:pumpkin_soup',
        'farmersdelight:baked_cod_stew', 'farmersdelight:noodle_soup', 'farmersdelight:onion_soup',
        'farmersdelight:bone_broth',
        'mynethersdelight:spicy_hoglin_stew', 'mynethersdelight:spicy_noodle_soup', 'mynethersdelight:strider_stew',
        'dungeonsdelight:ghoulash', 'dungeonsdelight:spider_bisque', 'dungeonsdelight:sinigang',
        'dungeonsdelight:salt_soaked_stew',
    ],
    FOOD: [
        'mynethersdelight:spicy_curry', 'mynethersdelight:hot_wings', 'mynethersdelight:spicy_skewer',
        'mynethersdelight:bullet_pepper',
        'dungeonsdelight:arcane_chili',
        'endersdelight:chicken_curry', 'endersdelight:amberveiled_curry', 'endersdelight:veil_of_flames_risotto',
    ],
    ALCOHOL: [
        'kaleidoscope_tavern:brandy', 'kaleidoscope_tavern:whiskey', 'kaleidoscope_tavern:rum',
        'kaleidoscope_tavern:vodka',
        'kaleidoscope_world_liquor:maotai', 'kaleidoscope_world_liquor:jack_daniel',
        'kaleidoscope_world_liquor:johnnie_walker', 'kaleidoscope_world_liquor:absolut_vodka',
        'kaleidoscope_world_liquor:skyy_vodka', 'kaleidoscope_world_liquor:smirnoff_red_vodka',
        'kaleidoscope_world_liquor:spiryt_vodka',
    ],
}
COOL = {
    COLD_DRINK: [
        'farmersdelight:melon_juice', 'farmersdelight:apple_cider',
        'kaleidoscope_tavern:watermelon_juice', 'kaleidoscope_tavern:mojito', 'kaleidoscope_tavern:ice_wine',
        'kaleidoscope_world_liquor:ice_tea', 'kaleidoscope_world_liquor:cool_tea',
        'kaleidoscope_world_liquor:long_island_iced_tea', 'kaleidoscope_world_liquor:cola',
        'kaleidoscope_world_liquor:tonic_water', 'kaleidoscope_world_liquor:highball',
        'kaleidoscope_world_liquor:gin_tonic', 'kaleidoscope_world_liquor:pina_colada',
        'dungeonsdelight:trial_freakshake', 'dungeonsdelight:spider_bubble_tea', 'dungeonsdelight:taro_milk_tea',
    ],
    FOOD: [
        'farmersdelight:melon_popsicle', 'farmersdelight:fruit_salad', 'farmersdelight:mixed_salad',
        'mynethersdelight:tear_popsicle', 'mynethersdelight:plate_of_cold_striderloaf',
        'dungeonsdelight:aurora_ice_cream', 'dungeonsdelight:breeze_cream_cone',
        'dungeonsdelight:soft_serve_sniffer_egg',
        'kaleidoscope_twilight:liangshan_ice_cone',
    ],
}

# remove files this script wrote before, so items taken off the lists lose their data
for f in glob.glob(os.path.join(OUT, '*', 'survive_modifiers', 'consumables', 'items', '*.json')):
    os.remove(f)
n = 0
for heated, groups in ((True, WARM), (False, COOL)):
    for (thirst, hydration, chance), ids in groups.items():
        for i in ids:
            ns, name = i.split(':')
            d = os.path.join(OUT, ns, 'survive_modifiers', 'consumables', 'items')
            os.makedirs(d, exist_ok=True)
            data = {'thirst': thirst, 'hydration': hydration, 'thirst_chance': chance, 'energy': 0,
                    'gives_chilled_effect': not heated, 'gives_heated_effect': heated,
                    'gives_energizing_effect': False}
            json.dump(data, open(os.path.join(d, name + '.json'), 'w'), indent=2)
            n += 1
print('food temperature: %d items' % n)
