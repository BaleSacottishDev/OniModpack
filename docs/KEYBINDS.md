# ปุ่มคีย์ลัดเริ่มต้นของแพ็ค

แพ็คใช้มอด **Default Options** ตั้งปุ่มเริ่มต้นใหม่จาก `pack/config/defaultoptions/keybindings.txt` เพื่อแก้ปุ่มมอดที่ชนกัน
(ผลสแกนปุ่มเริ่มต้นของทุกมอดอยู่ที่ `ci/keybinds-scan.tsv` สร้างจาก `tools/keybind_scan.py` ผ่าน workflow *Scan default key bindings*)

- ผู้เล่นใหม่ได้ปุ่มชุดนี้ทันที ปุ่มที่ผู้เล่นตั้งเองจะไม่ถูกทับ
- ผู้เล่นเดิมที่ยังใช้ปุ่มค่าเดิมของมอดจะถูกย้ายไปปุ่มใหม่ให้อัตโนมัติ ถ้ายังเห็นปุ่มชน กด Reset ในเมนู Controls > Key Binds
- ปุ่มที่ไม่ได้อยู่ในตารางยังเป็นค่าเดิมของมอด

| ชื่อปุ่ม (ภายใน) | ปุ่มใหม่ |
| --- | --- |
| `key.saveToolbarActivator` | (ไม่ตั้ง) |
| `key.loadToolbarActivator` | (ไม่ตั้ง) |
| `key.neoorigins.skill_1` | Z |
| `key.neoorigins.skill_2` | X |
| `key.neoorigins.skill_3` | C |
| `key.neoorigins.skill_4` | Y |
| `key.neoorigins.toggle_night_vision` | Alt+K |
| `key.block_factorys_bosses.dodge_roll` | G |
| `keys.vampirism.suck` | N |
| `keys.vampirism.action` | Alt+R |
| `keys.vampirism.vision` | Alt+N |
| `keys.vampirism.select_ammo` | Alt+C |
| `keys.bloodines.devour_soul` | Alt+F |
| `key.hazentouvelib.ability_1` | Alt+4 |
| `key.hazentouvelib.ability_2` | Alt+5 |
| `key.hazentouvelib.ability_3` | Alt+6 |
| `key.hazentouvelib.ability_4` | Alt+7 |
| `key.hazentouvelib.ability_5` | Alt+8 |
| `key.cataclysm.ability` | Alt+V |
| `key.cataclysm.helmet_ability` | Alt+H |
| `key.cataclysm.chestplate_ability` | Alt+Y |
| `key.cataclysm.boots_ability` | Alt+B |
| `key.dragon_fireAttack` | Alt+Z |
| `key.dragon_strike` | Alt+X |
| `key.dragon_down` | Alt+D |
| `key.aether.invisibility_toggle.desc` | Alt+I |
| `accessories.key.open_accessories_screen` | (ไม่ตั้ง) |
| `key.deep_aether.stratus_dash_ability.desc` | Alt+G |
| `key.deep_aether.slider_eye_ability` | Alt+S |
| `key.deep_aether.toggle_skyjade_transparency` | (ไม่ตั้ง) |
| `key.deeperdarker.boost` | Alt+E |
| `key.deeperdarker.transmit` | Alt+T |
| `key.curios.open.desc` | (ไม่ตั้ง) |
| `key.familiarslib.summoning_key` | J |
| `key.familiarslib.screen_key` | Alt+J |
| `key.recruits.command_screen_key` | U |
| `key.recruits.team_screen_key` | Alt+U |
| `key.recruits.map_screen_key` | Alt+M |
| `gui.xaero_waypoints_key` | Alt+W |
| `gui.xaero_new_waypoint` | Alt+Q |
| `gui.xaero_enlarge_map` | (ไม่ตั้ง) |
| `gui.xaero_minimap_settings` | (ไม่ตั้ง) |
| `key.shouldersurfing.swap_shoulder` | Alt+O |
| `key.shouldersurfing.free_look` | ` |
| `key.corpse.death_history` | Alt+P |
| `key.unionlib.open_union_inventory` | ' |
| `key.unionlib.test_bind` | (ไม่ตั้ง) |
| `iris.keybind.reload` | (ไม่ตั้ง) |
| `iris.keybind.toggleShaders` | (ไม่ตั้ง) |
| `iris.keybind.shaderPackSelection` | (ไม่ตั้ง) |
| `key.kubejs.kubedex` | (ไม่ตั้ง) |
| `key.sophisticatedbackpacks.inventory_interaction` | Alt+L |
| `key.touhou_little_maid.dismount.desc` | Alt+A |
| `key.touhou_little_maid.stt_chat.desc` | (ไม่ตั้ง) |
| `key.createrailwaysnavigator.route_overlay_options` | (ไม่ตั้ง) |
| `key.veil.editor` | (ไม่ตั้ง) |
| `treechop.key.open_settings_overlay` | (ไม่ตั้ง) |
| `key.ntgl.debug_x_add` | (ไม่ตั้ง) |
| `key.ntgl.debug_y_add` | (ไม่ตั้ง) |
| `key.ntgl.debug_z_add` | (ไม่ตั้ง) |
| `key.ntgl.debug_x_sub` | (ไม่ตั้ง) |
| `key.ntgl.debug_y_sub` | (ไม่ตั้ง) |
| `key.ntgl.debug_z_sub` | (ไม่ตั้ง) |
| `key.ntgl.debug_rx_add` | (ไม่ตั้ง) |
| `key.ntgl.debug_ry_add` | (ไม่ตั้ง) |
| `key.ntgl.debug_rz_add` | (ไม่ตั้ง) |
| `key.ntgl.debug_rx_sub` | (ไม่ตั้ง) |
| `key.ntgl.debug_ry_sub` | (ไม่ตั้ง) |
| `key.ntgl.debug_rz_sub` | (ไม่ตั้ง) |
| `key.ntgl.debug_zero` | (ไม่ตั้ง) |
| `key.ntgl.debug_show` | (ไม่ตั้ง) |
| `key.ntgl.debug_tuning_mode` | (ไม่ตั้ง) |
| `key.dragonfall_kingdoms.manage` | \ (หน้าจอบริหารอาณาจักร, ปุ่มของ addon เอง) |
| `key.dragonfall_kingdoms.army` | ; (หน้าจอกองทัพ: กลุ่ม เครื่องแบบ รายชื่อทหาร, ปุ่มของ addon เอง) |
| `key.lendersdelight.open_stat` | Alt+9 (เดิม G ชน dodge roll) |
| `key.legendary_monsters.*` (5 ปุ่มความสามารถของเกราะ/Skeloraptor) | ไม่ตั้ง (เดิม R / C / X ชนกับปุ่มอื่น) ผู้เล่นตั้งเองใน Controls |
| `key.ars_nouveau.open_book`, `selection_hud`, `next_slot`, `previous_slot`, `head_curio_hotkey` | ไม่ตั้ง (เดิม C / V / X / Z / G ชนกับ Iron's Spells และปุ่มอื่น) ผู้เล่นตั้งเองใน Controls |
| `key.theabyss.*` (ยกเว้น `dialog_continue`), `key.remnant_bosses.throw_shuriken_key_bind`, `key.remnant_ossukage.throw_shuriken_key_bind`, `key.astral_dimension.magma_wings_fly` | ไม่ตั้ง (กันชนกับปุ่มเดิม) ผู้เล่นตั้งเองใน Controls |
| `key.kingsandmonsters.view_anger_hud` (H), `open_backpack` (B), `summon_army` (R) | ไม่ตั้ง (ชน Neo Origins, Iron's Spells, Deeper and Darker ฯลฯ) ผู้เล่นตั้งเองใน Controls |

แก้ปุ่มเริ่มต้นเพิ่ม: แก้ไฟล์ keybindings.txt ได้ตรงๆ (รูปแบบ `key_<ชื่อปุ่ม>:key.keyboard.<ปุ่ม>[:ALT|CONTROL|SHIFT]`) หรือตั้งปุ่มในเกมแล้วพิมพ์ `/defaultoptions saveKeys`
