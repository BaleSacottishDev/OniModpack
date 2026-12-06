#!/usr/bin/env python3
"""Generates FTB Quests SNBT (8 eras) for Dragonfall Kingdom into pack/config/ftbquests/quests.
Edit the CHAPTERS data below and re-run:  python3 tools/gen_quests.py
(After that, you can also keep editing in-game with the FTB Quests editor.)"""
import hashlib, os, shutil

OUT = os.path.join(os.path.dirname(__file__), '..', 'pack', 'config', 'ftbquests', 'quests')

def qid(*parts):
    return hashlib.sha1('/'.join(parts).encode()).hexdigest()[:16].upper()

def s(v):  # snbt string
    return '"' + v.replace('\\', '\\\\').replace('"', '\\"') + '"'

def item(i, c=1):
    return '{ count: %d, id: %s }' % (c, s(i))

# task helpers -> (kind, data)
def I(i, c=1): return ('item', i, c)
def K(e, c=1): return ('kill', e, c)
def C(): return ('checkmark',)
def A(adv): return ('advancement', adv)

def task_snbt(t, tid):
    if t[0] == 'item':
        return '{ id: %s, type: "item", item: %s, count: %dL }' % (s(tid), item(t[1]), t[2])
    if t[0] == 'kill':
        return '{ id: %s, type: "kill", entity: %s, value: %dL }' % (s(tid), s(t[1]), t[2])
    if t[0] == 'advancement':
        return '{ id: %s, type: "advancement", advancement: %s, criterion: "" }' % (s(tid), s(t[1]))
    if t[0] == 'dimension':
        return '{ id: %s, type: "dimension", dimension: %s }' % (s(tid), s(t[1]))
    return '{ id: %s, type: "checkmark" }' % s(tid)

def reward_snbt(r, rid):
    if r[0] == 'xp':
        return '{ id: %s, type: "xp", xp: %d }' % (s(rid), r[1])
    if r[0] == 'levels':
        return '{ id: %s, type: "xp_levels", xp_levels: %d }' % (s(rid), r[1])
    return '{ id: %s, type: "item", item: %s }' % (s(rid), item(r[1], r[2] if len(r) > 2 else 1))

# Quest: key, title, icon, desc(list), tasks(list), rewards(list), deps(list of keys), x, y
def Q(key, title, icon, desc, tasks, rewards=(), deps=(), x=0, y=0, shape=None):
    return dict(key=key, title=title, icon=icon, desc=desc, tasks=tasks, rewards=list(rewards), deps=list(deps), x=x, y=y, shape=shape)

XP = lambda n: ('xp', n)
LV = lambda n: ('levels', n)
IT = lambda i, c=1: ('item', i, c)

def D(dim): return ('dimension', dim)

def TH(level):  # MineColonies Town Hall level gate (checked by the player)
    return Q('th%d' % level, 'ศาลาว่าการระดับ %d' % level, 'minecolonies:blockhuttownhall',
             ['อัปเกรด Town Hall ให้ถึงระดับ %d แล้วกด checkmark' % level,
              'อาณาจักรต้องโตไปพร้อมเทคโนโลยี: ยุคถัดไปจะเปิดเมื่อผ่านเควสนี้'], [C()], [LV(level * 2)])

def era(file, title, icon, sub, quests, final_key):
    return dict(file=file, title=title, icon=icon, sub=sub, quests=quests, final=final_key)

CHAPTERS = [
 era('era1_founding', 'ยุคที่ 1: ยุคก่อตั้ง', 'minecolonies:supplycampdeployer', 'ตั้งรกรากและสร้างหมู่บ้านแรก', [
  Q('welcome', 'ยินดีต้อนรับสู่อาณาจักรมังกรเหล็ก', 'minecraft:filled_map',
    ['มังกรครองฟ้า หมู่บ้านเก่าล่มสลาย คุณคือผู้ก่อตั้งอาณาจักรใหม่', '',
     'อาณาจักรของคุณจะพัฒนาผ่าน 8 ยุค ตั้งแต่ค่ายเสบียงไปจนถึงการปักธงบนดาวอังคาร', '',
     'แต่ละยุคจะเปิดเมื่ออาณาจักร (Town Hall) โตพอ กด checkmark เพื่อเริ่มต้น'], [C()], [IT('minecraft:bread', 16), XP(50)], x=0, y=0, shape='gear'),
  Q('supply', 'ค่ายเสบียง', 'minecolonies:supplycampdeployer', ['คราฟต์ Supply Camp (บนบก) หรือ Supply Ship (ริมน้ำ) แล้ววางเพื่อเริ่มอาณานิคม'],
    [I('minecolonies:supplycampdeployer')], [XP(100)], ['welcome'], 2, 0),
  Q('townhall', 'ศาลาว่าการ', 'minecolonies:blockhuttownhall', ['หัวใจของอาณาจักร วางแล้วตั้งชื่ออาณานิคม'],
    [I('minecolonies:blockhuttownhall')], [IT('minecolonies:build_goggles'), XP(150)], ['supply'], 4, 0),
  Q('builder', 'ช่างก่อสร้างคนแรก', 'minecolonies:blockhutbuilder', ['สร้าง Builder\'s Hut แล้วสั่งสร้าง Town Hall'],
    [I('minecolonies:blockhutbuilder')], [XP(150)], ['townhall'], 6, -1),
  Q('food', 'ปากท้องของประชาชน', 'minecolonies:blockhutfarmer', ['ฟาร์มและร้านอาหาร (Cook)'],
    [I('minecolonies:blockhutfarmer'), I('minecolonies:blockhutcook')], [IT('farmersdelight:cooking_pot'), XP(200)], ['builder'], 8, -1),
  Q('wood', 'ไม้และหิน', 'minecolonies:blockhutlumberjack', ['คนตัดไม้ และ คนขุดเหมือง'],
    [I('minecolonies:blockhutlumberjack'), I('minecolonies:blockhutminer')], [XP(200)], ['builder'], 8, 1),
  Q('guard', 'ทหารยาม', 'minecolonies:blockhutguardtower', ['กลางคืนอันตราย สร้าง Guard Tower อย่างน้อย 1 หลัง'],
    [I('minecolonies:blockhutguardtower')], [IT('minecraft:shield'), XP(200)], ['townhall'], 6, 1),
  Q('warehouse', 'คลังกลาง', 'minecolonies:blockhutwarehouse', ['คลังสินค้า + คนส่งของ ทำให้อาณาจักรเดินได้เอง'],
    [I('minecolonies:blockhutwarehouse'), I('minecolonies:blockhutdeliveryman')], [XP(250)], ['food', 'wood'], 10, 0),
  dict(TH(2), deps=['warehouse', 'guard'], x=12, y=0, shape='hexagon'),
 ], 'th2'),
 era('era2_cogs', 'ยุคที่ 2: ยุคฟันเฟือง', 'create:cogwheel', 'เครื่องจักรกลชุดแรกของ Create', [
  Q('alloy', 'Andesite Alloy', 'create:andesite_alloy', ['วัสดุพื้นฐานของทุกอย่างใน Create'], [I('create:andesite_alloy', 16)], [XP(100)], [], 0, 0, 'gear'),
  Q('wheel', 'พลังงานจากสายน้ำ', 'create:water_wheel', ['กังหันน้ำหรือกังหันลม = พลังงานจลน์แรก'], [I('create:water_wheel')], [IT('create:shaft', 16), XP(100)], ['alloy'], 2, 0),
  Q('press', 'เครื่องอัด', 'create:mechanical_press', ['ใช้ทำแผ่นเหล็ก'], [I('create:mechanical_press'), I('create:iron_sheet', 8)], [XP(150)], ['wheel'], 4, -1),
  Q('mixer', 'หม้อผสม', 'create:mechanical_mixer', ['Mixer + Basin ใช้ผสมสูตรต่าง ๆ รวมถึงสูตรเวทในยุคหน้า'], [I('create:mechanical_mixer'), I('create:basin')], [XP(150)], ['wheel'], 4, 1),
  Q('millstone', 'โม่หิน', 'create:millstone', ['บดแร่และพืช'], [I('create:millstone')], [XP(100)], ['wheel'], 2, 2),
  Q('belt', 'สายพาน', 'create:belt_connector', ['ระบบลำเลียงแรก'], [I('create:belt_connector', 8)], [XP(100)], ['press'], 6, -1),
  Q('blaze', 'Blaze Burner', 'create:blaze_burner', ['ให้ความร้อนกับ Basin'], [I('create:blaze_burner')], [XP(200)], ['mixer'], 6, 1),
  Q('stonemason', 'ช่างหินกับเครื่องจักร', 'minecolonies:blockhutstonemason', ['Stonemason และ Sawmill'], [I('minecolonies:blockhutstonemason'), I('minecolonies:blockhutsawmill')], [XP(200)], ['belt'], 8, -1),
  Q('cogs_done', 'คลังฟันเฟือง', 'create:cogwheel', ['สะสมฟันเฟืองสำหรับโรงงานแห่งแรก'], [I('create:cogwheel', 32), I('create:large_cogwheel', 16)], [LV(3)], ['belt', 'blaze'], 8, 1),
  dict(TH(3), deps=['cogs_done', 'stonemason'], x=10, y=0, shape='hexagon'),
 ], 'th3'),
 era('era3_brass_arcane', 'ยุคที่ 3: ยุคทองเหลืองและมนตรา', 'irons_spellbooks:arcane_essence', 'Create พบกับเวทมนตร์ของ Iron\'s Spells', [
  Q('brass', 'Brass', 'create:brass_ingot', ['ผสม Copper + Zinc ใน Mixer ที่มีความร้อน'], [I('create:brass_ingot', 16)], [XP(200)], [], 0, 0, 'gear'),
  Q('precision', 'กลไกแม่นยำ', 'create:precision_mechanism', ['Sequenced Assembly ชิ้นแรก'], [I('create:precision_mechanism', 4)], [XP(300)], ['brass'], 2, -1),
  Q('tube', 'หลอดอิเล็กตรอน', 'create:electron_tube', ['ใช้ในเครื่องจักรทองเหลืองหลายชนิด'], [I('create:electron_tube', 8)], [XP(150)], ['brass'], 2, 1),
  Q('essence', 'แก่นเวท', 'irons_spellbooks:arcane_essence', ['เวทมนตร์ในอาณาจักรนี้ผลิตด้วยเครื่องจักร!', 'Heated Mixing: Lapis + Amethyst Shard + Experience Nugget = Arcane Essence x2'],
    [I('irons_spellbooks:arcane_essence', 16)], [XP(200)], ['brass'], 4, 0),
  Q('ink', 'หมึกเวท', 'irons_spellbooks:common_ink', ['Mixing: Ink Sac + Arcane Essence + น้ำ 250mB'], [I('irons_spellbooks:common_ink', 4)], [XP(150)], ['essence'], 6, -1),
  Q('inscription', 'โต๊ะจารึก', 'irons_spellbooks:inscription_table', ['ใช้จารึกคาถาลงสมุดเวท'], [I('irons_spellbooks:inscription_table')], [XP(200)], ['essence'], 6, 1),
  Q('spellbook', 'สมุดเวทเล่มแรก', 'irons_spellbooks:copper_spell_book', ['นักเวทประจำอาณาจักรถือกำเนิด'], [I('irons_spellbooks:copper_spell_book')], [IT('irons_spellbooks:scroll'), XP(300)], ['ink', 'inscription'], 8, 0),
  Q('university', 'มหาวิทยาลัย', 'minecolonies:blockhutuniversity', ['งานวิจัยปลดล็อกอาคารขั้นสูง: University และ Blacksmith'], [I('minecolonies:blockhutuniversity'), I('minecolonies:blockhutblacksmith')], [XP(300)], ['precision'], 4, -2),
  dict(TH(4), deps=['spellbook', 'university'], x=10, y=0, shape='hexagon'),
 ], 'th4'),
 era('era4_steam_rail', 'ยุคที่ 4: ยุคไอน้ำและราง', 'create:steam_engine', 'พลังไอน้ำ รถไฟ และการค้า', [
  Q('steam', 'พลังไอน้ำ', 'create:steam_engine', ['โรงงานใหญ่ต้องใช้ไอน้ำ'], [I('create:steam_engine', 2), I('create:fluid_tank', 9)], [XP(300)], [], 0, 0, 'gear'),
  Q('crafter', 'ช่างกล', 'create:mechanical_crafter', ['Mechanical Crafter สำหรับสูตรใหญ่'], [I('create:mechanical_crafter', 9)], [XP(200)], ['steam'], 2, -1),
  Q('rail', 'รางรถไฟ', 'create:track', ['เชื่อมเมืองและเหมืองด้วยรถไฟ'], [I('create:track', 64), I('create:track_station')], [XP(200)], ['steam'], 2, 1),
  Q('train', 'ขบวนแรก', 'create:controls', ['ประกอบรถไฟที่มี Controls แล้ววิ่งระหว่าง 2 สถานีได้ กด checkmark'], [I('create:controls'), C()], [XP(400)], ['rail'], 4, 1),
  Q('smeltery', 'โรงหลอมของอาณาจักร', 'minecolonies:blockhutsmeltery', ['ให้ชาวบ้านช่วยหลอมแร่'], [I('minecolonies:blockhutsmeltery')], [XP(200)], ['crafter'], 4, -1),
  Q('coin', 'เงินตราแห่งอาณาจักร', 'numismatics:bank_terminal', ['ตั้งระบบเงินด้วย Create: Numismatics'], [I('numismatics:bank_terminal')], [XP(300)], ['train'], 6, 1),
  Q('tavern', 'โรงเตี๊ยม', 'minecolonies:blockhuttavern', ['ดึงดูดผู้คนเข้ามาอยู่ในอาณาจักร'], [I('minecolonies:blockhuttavern')], [XP(200)], ['smeltery'], 6, -1),
  dict(TH(5), title='ศาลาว่าการระดับ 5', deps=['coin', 'tavern'], x=8, y=0, shape='hexagon'),
 ], 'th5'),
 era('era5_sky', 'ยุคที่ 5: ยุคเรือเหาะ', 'create:propeller', 'Create Aeronautics: ขึ้นสู่ท้องฟ้า', [
  Q('sky_intro', 'ทำไมต้องบิน', 'minecraft:feather', ['รังมังกรอยู่ไกลและสูง ทางเดียวที่จะไปถึงคือเรือเหาะ', 'เปิด JEI ดูหมวด Create Aeronautics / Simulated'], [C()], [XP(100)], [], 0, 0, 'gear'),
  Q('first_balloon', 'บอลลูนลูกแรก', 'minecraft:white_wool', ['สร้างบอลลูนหรือเรือเหาะเล็ก ๆ ที่ลอยได้จริง แล้วกด checkmark', 'ลองในโลก Creative ก่อนได้'], [C()], [XP(400)], ['sky_intro'], 2, 0),
  Q('propulsion', 'ใบพัดและการบังคับ', 'create:propeller', ['ใส่ใบพัด/เครื่องยนต์และระบบบังคับ บินไปกลับ 500 บล็อก แล้วกด checkmark'], [C()], [XP(400)], ['first_balloon'], 4, 0),
  Q('waystone', 'ท่าเรือเหาะ', 'waystones:waystone', ['Waystone ที่ท่าจอด (ติดบนเรือได้ด้วย Waystones: Sable)'], [I('waystones:waystone')], [XP(200)], ['first_balloon'], 4, -2),
  Q('jetpack', 'เป้ไอพ่น', 'create:copper_backtank', ['ทำ Backtank แล้วอัปเกรดเป็น Jetpack (Create Jetpack)'], [I('create:copper_backtank')], [XP(200)], ['sky_intro'], 2, 2),
  Q('cannon', 'ปืนใหญ่ประจำเรือ', 'minecraft:tnt', ['ติดปืนใหญ่ Create Big Cannons บนเรือเหาะ แล้วกด checkmark'], [C()], [XP(400)], ['propulsion'], 6, 0),
  Q('barracks', 'กองบินอาณาจักร', 'minecolonies:blockhutbarracks', ['Barracks ฝึกกองกำลังพร้อมรบ'], [I('minecolonies:blockhutbarracks')], [XP(400)], ['cannon'], 8, 0, 'hexagon'),
 ], 'barracks'),
]

# ---- era 6: dragons (three parallel hunts) ----
dq = [Q('dragon_intro', 'ฤดูล่ามังกร', 'iceandfire:dragon_seeker',
        ['เรือเหาะพร้อมแล้ว ถึงเวลาเอาคืนท้องฟ้า', 'ล่ามังกรสามธาตุเพื่อหลอม Dragonsteel วัสดุที่ยุคอวกาศต้องใช้'], [C()], [XP(200)], [], 0, 0, 'gear')]
for i, (el, th, scale, biome) in enumerate([('fire', 'เพลิง', 'red', 'ทะเลทราย/ทุ่งหญ้าร้อน'), ('ice', 'น้ำแข็ง', 'white', 'ดินแดนหิมะ'), ('lightning', 'สายฟ้า', 'electric', 'แบดแลนด์/สะวันนา')]):
    y = (i - 1) * 3
    p = el + '_'
    dq += [
      Q(p+'slay', 'ปราบมังกร%s' % th, 'iceandfire:dragon_skull_' + el, ['มังกร%s มักทำรังใน%s' % (th, biome), 'ปืนใหญ่บนเรือเหาะและคาถาจาก Iron\'s Spells ช่วยได้มาก'],
        [K('iceandfire:%s_dragon' % el)], [LV(10)], ['dragon_intro'], 2, y),
      Q(p+'loot', 'เลือดและเกล็ดมังกร%s' % th, 'iceandfire:%s_dragon_blood' % el, ['ใช้ทำ Rune ธาตุ (Mixer) และสูตรพิเศษอื่น ๆ'],
        [I('iceandfire:%s_dragon_blood' % el), I('iceandfire:dragonscales_%s' % scale, 8)], [XP(300)], [p+'slay'], 4, y - 0.5),
      Q(p+'forge', 'เตาหลอมมังกร%s' % th, 'iceandfire:dragonforge_%s_core' % el, ['Dragonforge ใช้ไฟของมังกรที่คุณเลี้ยง'],
        [I('iceandfire:dragonforge_%s_core' % el)], [XP(400)], [p+'slay'], 4, y + 0.5),
      Q(p+'steel', 'Dragonsteel %s' % th, 'iceandfire:dragonsteel_%s_ingot' % el, ['โลหะที่แข็งแกร่งที่สุดในอาณาจักร'],
        [I('iceandfire:dragonsteel_%s_ingot' % el, 4)], [LV(10)], [p+'forge', p+'loot'], 6, y),
    ]
dq.append(Q('dragon_book', 'คัมภีร์หนังมังกร', 'irons_spellbooks:dragonskin_spell_book', ['สมุดเวทที่ดีที่สุดของนักเวทแห่งอาณาจักร'],
            [I('irons_spellbooks:dragonskin_spell_book')], [LV(10)], ['fire_steel'], 8, -3))
dq.append(Q('dragon_done', 'ผู้พิชิตมังกร', 'iceandfire:dragonsteel_fire_block', ['ครอบครอง Dragonsteel ครบสามธาตุ'],
            [I('iceandfire:dragonsteel_fire_ingot', 8), I('iceandfire:dragonsteel_ice_ingot', 8), I('iceandfire:dragonsteel_lightning_ingot', 8)],
            [LV(15)], ['fire_steel', 'ice_steel', 'lightning_steel'], 8, 0, 'hexagon'))
CHAPTERS.append(era('era6_dragons', 'ยุคที่ 6: ยุคล่ามังกร', 'iceandfire:dragon_skull_fire', 'Ice and Fire: ปราบมังกรสามธาตุ', dq, 'dragon_done'))

CHAPTERS += [
 era('era7_electric', 'ยุคที่ 7: ยุคไฟฟ้า', 'create_new_age:basic_motor', 'ไฟฟ้า น้ำมัน และอุตสาหกรรมหนัก', [
  Q('generator', 'ไฟฟ้ากระแสแรก', 'create_new_age:generator_coil', ['Create: New Age หรือ Crafts & Additions: เปลี่ยนแรงหมุนเป็นไฟฟ้า'], [I('createaddition:alternator')], [XP(300)], [], 0, 0, 'gear'),
  Q('wire', 'สายไฟทั่วเมือง', 'createaddition:copper_spool', ['เดินสายไฟเชื่อมโรงงาน'], [I('createaddition:copper_spool', 4), I('createaddition:connector', 8)], [XP(200)], ['generator'], 2, -1),
  Q('motor', 'มอเตอร์ไฟฟ้า', 'createaddition:electric_motor', ['ไม่ต้องพึ่งกังหันน้ำอีกต่อไป'], [I('createaddition:electric_motor', 2)], [XP(300)], ['generator'], 2, 1),
  Q('oil', 'น้ำมันดิบ', 'createdieselgenerators:pumpjack_head', ['หาแหล่งน้ำมันด้วย Oil Scanner แล้วตั้ง Pumpjack'], [I('createdieselgenerators:crude_oil_bucket')], [XP(300)], ['motor'], 4, 1),
  Q('diesel', 'เครื่องยนต์ดีเซล', 'createdieselgenerators:diesel_engine', ['กลั่นน้ำมันเป็นดีเซล'], [I('createdieselgenerators:diesel_engine'), I('createdieselgenerators:diesel_bucket')], [XP(400)], ['oil'], 6, 1),
  Q('magnet', 'แม่เหล็กไฟฟ้า', 'create_new_age:layered_magnet', ['ส่วนประกอบของเครื่องกำเนิดไฟฟ้าขั้นสูง'], [I('create_new_age:layered_magnet', 4)], [XP(300)], ['wire'], 4, -1),
  Q('reactor', 'พลังงานนิวเคลียร์ (ทางเลือก)', 'create_new_age:reactor_rod', ['สร้างเตาปฏิกรณ์ของ New Age เพื่อพลังงานมหาศาล'], [I('create_new_age:reactor_rod')], [XP(500)], ['magnet'], 6, -1),
  Q('university2', 'นักวิจัยเต็มมหาวิทยาลัย', 'minecolonies:blockhutuniversity', ['อัปเกรด University ถึงระดับ 3 แล้วกด checkmark'], [C()], [XP(300)], ['generator'], 0, 2),
  Q('electric_done', 'อาณาจักรติดไฟ', 'create_new_age:basic_motor', ['ทุกเขตในอาณาจักรมีไฟฟ้าใช้ กด checkmark เมื่อพร้อม'], [I('create_new_age:basic_motor', 2), C()], [LV(10)], ['diesel', 'magnet', 'university2'], 8, 0, 'hexagon'),
 ], 'electric_done'),
 era('era8_space', 'ยุคที่ 8: ยุคอวกาศ', 'creatingspace:rocket_engine', 'Creating Space: อาณาจักรสู่ดวงดาว', [
  Q('space_intro', 'ฝันถึงดวงดาว', 'creatingspace:rocket_engineer_table', ['ยุคสุดท้ายของอาณาจักร: สร้างจรวดด้วย Create แล้วไปดวงจันทร์และดาวอังคาร', 'เริ่มจาก Rocket Engineer Table สำหรับออกแบบเครื่องยนต์'],
    [I('creatingspace:rocket_engineer_table')], [XP(300)], [], 0, 0, 'gear'),
  Q('oxygen', 'ออกซิเจนเหลว', 'creatingspace:air_liquefier', ['Air Liquefier แยกอากาศเป็นออกซิเจนเหลว เก็บลงถังของ Create (Fluid Tank) แล้วกด checkmark'], [I('creatingspace:air_liquefier'), C()], [XP(300)], ['space_intro'], 2, -1),
  Q('fuel', 'เชื้อเพลิงจรวด', 'creatingspace:mechanical_electrolyzer', ['Mechanical Electrolyzer ทำไฮโดรเจนเหลว (ใช้ไฟฟ้าจากยุคที่ 7) เก็บลงถังแล้วกด checkmark'], [I('creatingspace:mechanical_electrolyzer'), C()], [XP(300)], ['space_intro'], 2, 1),
  Q('engine', 'เครื่องยนต์จรวด', 'creatingspace:rocket_engine', ['ออกแบบและประกอบเครื่องยนต์จรวด'], [I('creatingspace:rocket_engine')], [XP(400)], ['oxygen', 'fuel'], 4, 0),
  Q('suit', 'ชุดอวกาศ', 'creatingspace:basic_spacesuit_helmet', ['ชุดอวกาศ + ถังออกซิเจน'],
    [I('creatingspace:basic_spacesuit_helmet'), I('creatingspace:basic_spacesuit_leggings'), I('creatingspace:basic_spacesuit_boots'), I('creatingspace:copper_oxygen_backtank')], [XP(300)], ['space_intro'], 2, 3),
  Q('rocket', 'จรวดลำแรก', 'creatingspace:rocket_controls', ['ประกอบจรวดด้วย Rocket Controls + เครื่องยนต์ + ถังเชื้อเพลิง'], [I('creatingspace:rocket_controls')], [XP(400)], ['engine', 'suit'], 6, 1),
  Q('orbit', 'วงโคจรโลก', 'minecraft:ender_eye', ['ปล่อยจรวดขึ้นสู่วงโคจรโลก'], [D('creatingspace:earth_orbit')], [LV(10)], ['rocket'], 8, 1),
  Q('moon', 'ก้าวแรกบนดวงจันทร์', 'creatingspace:moon_regolith', ['ลงจอดบนดวงจันทร์ แล้วเก็บดินดวงจันทร์กลับมา'], [D('creatingspace:the_moon'), I('creatingspace:moon_regolith', 16)], [LV(15)], ['orbit'], 10, 0),
  Q('moon_base', 'ฐานบนดวงจันทร์', 'creatingspace:oxygen_sealer', ['สร้างฐานที่มีออกซิเจน (Oxygen Sealer) แล้วกด checkmark'], [I('creatingspace:oxygen_sealer'), C()], [XP(500)], ['moon'], 12, -1),
  Q('advanced_suit', 'ชุดอวกาศขั้นสูง', 'creatingspace:advanced_spacesuit_helmet', ['สำหรับดาวที่โหดกว่า'], [I('creatingspace:advanced_spacesuit_helmet')], [XP(400)], ['moon'], 12, 1),
  Q('mars', 'ดาวอังคาร', 'creatingspace:mars_regolith', ['เดินทางสู่ดาวอังคาร'], [D('creatingspace:mars'), I('creatingspace:mars_regolith', 16)], [LV(20)], ['advanced_suit', 'moon_base'], 14, 0),
  Q('kingdom_end', 'อาณาจักรแห่งดวงดาว', 'iceandfire:dragonsteel_fire_block',
    ['ปักธงอาณาจักรบนดาวอังคาร: ตั้ง Colony Banner และ Waystone ที่ฐานดาวอังคาร แล้วกด checkmark', '', 'จากค่ายเสบียงสู่ดวงดาว — คุณคือราชาแห่งอาณาจักรมังกรเหล็ก!'],
    [I('minecolonies:colony_banner'), C()], [LV(30)], ['mars'], 16, 0, 'hexagon'),
 ], 'kingdom_end'),
]

# ---- side chapter: races & factions of the world (unlocks alongside the eras) ----
FACTIONS = dict(file='factions', title='ภาคเสริม: เผ่าและฝ่ายต่าง ๆ', icon='mowziesmobs:umvuthana_mask_fury', side=True,
  sub='เผ่าของคุณ พันธมิตร และศัตรูในโลกแฟนตาซี-ไซไฟ', final=None, quests=[
  Q('origin', 'เลือกเผ่าของคุณ', 'neoorigins:orb_of_origin',
    ['ตอนเข้าเกมครั้งแรก Neo Origins จะให้เลือก "เผ่า" (Origin) และ "สายอาชีพ" (Class)',
     'แต่ละเผ่ามีพลังและจุดอ่อนต่างกัน เลือกให้เข้ากับสไตล์การเล่น แล้วกด checkmark',
     'เปลี่ยนเผ่าภายหลังได้ด้วย Orb of Origin'], [C()], [XP(100)], ['welcome'], 0, 0, 'gear'),
  Q('kobold', 'พ่อค้าใต้พิภพ', 'kobolds:kobold_iron_pickaxe',
    ['เผ่าโคบอลด์อาศัยในถ้ำใต้ป่า พวกเขาชอบ Amethyst Shard และยินดีค้าขาย',
     'หา Kobold Den แล้วแลกเปลี่ยนสินค้า จากนั้นกด checkmark'], [C()], [IT('minecraft:amethyst_shard', 8), XP(200)], ['origin', 'th2'], 2, -2),
  Q('guards', 'พันธมิตรหมู่บ้าน', 'minecraft:iron_sword',
    ['หมู่บ้านชาวบ้านมียาม (Guard Villagers) ปกป้องอยู่ ปกป้องหมู่บ้านหนึ่งจากการโจมตีแล้วกด checkmark'], [C()], [XP(200)], ['origin'], 2, 0),
  Q('illager_scout', 'เงาของจักรวรรดิอิลเลเจอร์', 'illagerinvasion:horn_of_sight',
    ['ฝ่ายอิลเลเจอร์ (Illager Invasion) คือศัตรูหลักบนแผ่นดิน มีทั้ง Firecaller, Necromancer, Sorcerer',
     'ปราบ Marauder 5 ตัว'], [K('illagerinvasion:marauder', 5)], [XP(300)], ['guards', 'th3'], 4, 0),
  Q('recruits', 'กองทัพของอาณาจักร', 'recruits:recruit_block',
    ['Villager Recruits: จ้างทหารด้วยมรกต จัดทัพ และบุกยึดดินแดน', 'สร้าง Recruit Block แล้วจ้างทหารอย่างน้อย 1 นาย'],
    [I('recruits:recruit_block')], [IT('minecraft:emerald', 16), XP(300)], ['illager_scout', 'th4'], 6, 0),
  Q('invoker', 'จอมเวทอิลเลเจอร์', 'illagerinvasion:hallowed_gem', ['ปราบ Invoker ผู้นำฝ่ายเวทของอิลเลเจอร์'],
    [K('illagerinvasion:invoker')], [LV(10)], ['recruits'], 8, 0),
  Q('umvuthana', 'เผ่าหน้ากากแห่งสะวันนา', 'mowziesmobs:umvuthana_mask_fury',
    ['เผ่า Umvuthana (Mowzie\'s Mobs) ปกป้องดินแดนสะวันนาอย่างดุดัน', 'สวมหน้ากากของพวกเขาเพื่อแสดงว่าคุณผ่านการพิสูจน์แล้ว'],
    [I('mowziesmobs:umvuthana_mask_fury')], [XP(300)], ['origin', 'th3'], 4, 2),
  Q('umvuthi', 'หัวหน้าเผ่า Umvuthi', 'mowziesmobs:sol_visage', ['ท้าดวลหัวหน้าเผ่าแห่งดวงอาทิตย์'],
    [K('mowziesmobs:umvuthi')], [LV(10)], ['umvuthana', 'th5'], 6, 2),
  Q('wroughtnaut', 'อัศวินเหล็กใต้ดิน', 'mowziesmobs:wrought_axe', ['Ferrous Wroughtnaut เฝ้าห้องลับใต้ดิน', 'ปราบแล้วนำ Wrought Axe กลับมา'],
    [K('mowziesmobs:ferrous_wroughtnaut'), I('mowziesmobs:wrought_axe')], [LV(5)], ['kobold'], 4, -2),
  Q('frostmaw', 'อสูรน้ำแข็ง Frostmaw', 'mowziesmobs:ice_crystal', ['สิ่งมีชีวิตโบราณแห่งดินแดนหิมะ ญาติห่าง ๆ ของมังกรน้ำแข็งหรือไม่?'],
    [K('mowziesmobs:frostmaw')], [LV(10)], ['wroughtnaut', 'barracks'], 6, -2),
  Q('starfolk', 'ความลับของเผ่าดวงดาว', 'creatingspace:moon_regolith',
    ['ตำนานเล่าว่ามังกรตกลงมาจากดวงดาว และ Dragonsteel คือโลหะจากอุกกาบาต',
     'เมื่อคุณเหยียบดวงจันทร์ได้ ความจริงก็อยู่ไม่ไกล — กด checkmark เพื่อปิดตำนาน'], [C()], [LV(20)], ['moon', 'invoker', 'umvuthi', 'frostmaw'], 10, 0, 'hexagon'),
 ])

# ---- side chapter: boss hunt (Cataclysm, Bosses of Mass Destruction, Born in Chaos, Dark Doppelganger) ----
BOSSES = dict(file='boss_hunt', title='ภาคเสริม: ล่าบอส', icon='cataclysm:ignitium_ingot', side=True,
  sub='มอนสเตอร์และบอสทั่วอาณาจักร ยิ่งอาณาจักรโต ศัตรูก็ยิ่งแข็ง', final=None, quests=[
  Q('hunt_start', 'กิลด์นักล่า', 'minecraft:iron_sword',
    ['โลกนี้มีทั้งมอนสเตอร์สยองขวัญ (Born in Chaos) ดันเจี้ยนบอส (L_Ender\'s Cataclysm) และบอสโบราณ (Bosses of Mass Destruction)',
     'ใช้ Better Combat ฟันเป็นคอมโบได้ อาวุธต่างชนิดมีท่าต่างกัน กด checkmark เพื่อเปิดกิลด์'], [C()], [XP(100)], ['guard'], 0, 0, 'gear'),
  Q('chaos_night', 'คืนแห่งความโกลาหล', 'minecraft:carved_pumpkin',
    ['มอนสเตอร์ของ Born in Chaos ออกล่าในคืนมืด ปราบ Decaying Zombie 10 ตัว'],
    [K('born_in_chaos_v1:decaying_zombie', 10)], [XP(200)], ['hunt_start'], 2, -2),
  Q('bonescaller', 'ผู้เรียกกระดูก', 'minecraft:bone', ['ปราบ Supreme Bonescaller'],
    [K('born_in_chaos_v1:supreme_bonescaller')], [LV(5)], ['chaos_night', 'th3'], 4, -2),
  Q('pumpkinhead', 'ลอร์ดหัวฟักทอง', 'minecraft:jack_o_lantern', ['ปราบ Lord Pumpkinhead ราชาแห่งคืนฮาโลวีน'],
    [K('born_in_chaos_v1:lord_pumpkinhead')], [LV(8)], ['bonescaller', 'th4'], 6, -2),
  Q('lich', 'Night Lich', 'bosses_of_mass_destruction:ancient_anima', ['บอสโบราณแห่งหิมะ ปราบแล้วเก็บ Ancient Anima'],
    [K('bosses_of_mass_destruction:lich'), I('bosses_of_mass_destruction:ancient_anima')], [LV(10)], ['hunt_start', 'th4'], 2, 0),
  Q('obsidilith', 'Obsidilith', 'bosses_of_mass_destruction:obsidian_heart', ['เสาหินออบซิเดียนมีชีวิต ปราบแล้วเก็บ Obsidian Heart'],
    [K('bosses_of_mass_destruction:obsidilith'), I('bosses_of_mass_destruction:obsidian_heart')], [LV(10)], ['lich'], 4, 0),
  Q('gauntlet', 'Gauntlet', 'bosses_of_mass_destruction:blazing_eye', ['ถุงมือยักษ์แห่งเนเธอร์ ปราบแล้วเก็บ Blazing Eye'],
    [K('bosses_of_mass_destruction:gauntlet'), I('bosses_of_mass_destruction:blazing_eye')], [LV(10)], ['obsidilith'], 6, 0),
  Q('void_blossom', 'Void Blossom', 'bosses_of_mass_destruction:void_thorn', ['ดอกไม้แห่งความว่างเปล่าใต้ดิน ปราบแล้วเก็บ Void Thorn'],
    [K('bosses_of_mass_destruction:void_blossom'), I('bosses_of_mass_destruction:void_thorn')], [LV(10)], ['gauntlet'], 8, 0),
  Q('netherite_monstrosity', 'อสูรเนเธอไรต์', 'minecraft:netherite_ingot', ['ปราบ Netherite Monstrosity ใน Soul Black Smith'],
    [K('cataclysm:netherite_monstrosity')], [LV(10)], ['hunt_start', 'th5'], 2, 2),
  Q('ignis', 'Ignis อัศวินเพลิง', 'cataclysm:ignitium_ingot', ['ปราบ Ignis แล้วนำ Ignitium Ingot กลับมา'],
    [K('cataclysm:ignis'), I('cataclysm:ignitium_ingot')], [LV(15)], ['netherite_monstrosity'], 4, 2),
  Q('harbinger', 'Harbinger จักรกลวันสิ้นโลก', 'cataclysm:witherite_ingot',
    ['หุ่นจักรกลมหาประลัยจากอดีต พิสูจน์ว่าเครื่องจักรของอาณาจักรเหนือกว่า', 'ปราบ The Harbinger แล้วนำ Witherite Ingot กลับมา'],
    [K('cataclysm:the_harbinger'), I('cataclysm:witherite_ingot')], [LV(15)], ['ignis', 'electric_done'], 6, 2),
  Q('ender_guardian', 'ผู้พิทักษ์แห่ง End', 'cataclysm:void_core', ['ปราบ Ender Guardian แล้วนำ Void Core กลับมา'],
    [K('cataclysm:ender_guardian'), I('cataclysm:void_core')], [LV(15)], ['ignis'], 6, 4),
  Q('leviathan', 'Leviathan แห่งห้วงลึก', 'minecraft:heart_of_the_sea', ['ปราบ The Leviathan ในเมืองที่จมใต้ทะเล'],
    [K('cataclysm:the_leviathan')], [LV(20)], ['harbinger'], 8, 2),
  Q('ancient_remnant', 'ซากโบราณแห่งทะเลทราย', 'minecraft:sand', ['ปราบ Ancient Remnant'],
    [K('cataclysm:ancient_remnant')], [LV(15)], ['netherite_monstrosity'], 4, 4),
  Q('maledictus', 'Maledictus วิญญาณต้องสาป', 'cataclysm:cursium_ingot', ['ปราบ Maledictus แล้วนำ Cursium Ingot กลับมา'],
    [K('cataclysm:maledictus'), I('cataclysm:cursium_ingot')], [LV(20)], ['ancient_remnant'], 6, 6),
  Q('scylla', 'Scylla ราชินีพายุ', 'minecraft:trident', ['ปราบ Scylla'],
    [K('cataclysm:scylla')], [LV(20)], ['leviathan'], 10, 2),
  Q('doppelganger', 'เงาของตัวเอง', 'darkdoppelganger:summon_scroll',
    ['Dark Doppelganger คือจอมเวทเงาที่ลอกแบบคุณ หาหรือคราฟต์ Summon Scroll แล้วอัญเชิญมันออกมา',
     'ชนะแล้วกด checkmark'], [I('darkdoppelganger:summon_scroll'), C()], [LV(15)], ['hunt_start', 'th5'], 2, 4),
  Q('dino_amber', 'อำพันดึกดำบรรพ์', 'ec_ad:amber',
    ["Archie's Dinosaurs: ไดโนเสาร์กลายพันธุ์ตามไบโอม (Sculk, Coral, Lush, Obsidian, Chorus) เก็บ Amber ชิ้นแรก"],
    [I('ec_ad:amber')], [XP(200)], ['hunt_start'], 0, 8),
  Q('dino_raptor', 'แร็พเตอร์แห่งความมืด', 'ec_ad:raptor_talon', ['Sculkraptor ล่าเป็นฝูงใต้ดินลึก ปราบแล้วนำกรงเล็บกลับมา'],
    [K('ec_ad:sculkraptor'), I('ec_ad:raptor_talon')], [LV(5)], ['dino_amber', 'th3'], 2, 8),
  Q('dino_tame', 'สัตว์พาหนะยุคโบราณ', 'ec_ad:lushsaur_spawn_egg', ['ฝึกไดโนเสาร์ให้เชื่องแล้วขี่มัน (ดูวิธีใน Guidebook ของมอด) แล้วกด checkmark'],
    [C()], [XP(300)], ['dino_amber'], 2, 10),
  Q('dino_armor', 'เกราะหนามออบซิเดียน', 'ec_ad:obsidiceratops_chestplate', ['สวมเสื้อเกราะจากเขาของ Obsidiceratops'],
    [I('ec_ad:obsidiceratops_chestplate')], [LV(10)], ['dino_raptor', 'th4'], 4, 8),
  Q('slayer', 'ผู้พิชิตอสูรทั้งปวง', 'minecraft:nether_star', ['ปราบบอสครบทุกตัวในบทนี้'], [C()], [LV(30)],
    ['pumpkinhead', 'void_blossom', 'scylla', 'ender_guardian', 'maledictus', 'doppelganger'], 12, 2, 'hexagon'),
 ])

# ---- side chapter: armory, magic addons and companions ----
ARMORY = dict(file='armory', title='ภาคเสริม: คลังอาวุธ เวท และผู้ช่วย', icon='simplyswords:iron_katana', side=True,
  sub='อาวุธ ชุดเกราะ ส่วนเสริมเวทมนตร์ เมด และสัตว์หุ่นยนต์', final=None, quests=[
  Q('maid', 'เมดคนแรก', 'touhou_little_maid:hakurei_gohei',
    ['Touhou Little Maid: เก็บ Power Point แล้วใช้ Hakurei Gohei กับแท่นบูชา (ดูวิธีใน JEI) เพื่ออัญเชิญเมด',
     'เมดช่วยทำฟาร์ม เก็บของ และต่อสู้ได้'], [I('touhou_little_maid:hakurei_gohei')], [IT('touhou_little_maid:power_point', 8), XP(150)], ['th2'], 0, 0, 'gear'),
  Q('maid_backpack', 'กระเป๋าของเมด', 'touhou_little_maid:maid_backpack_small', ['ให้เมดสะพายกระเป๋าเพื่อขนของได้มากขึ้น'],
    [I('touhou_little_maid:maid_backpack_small')], [XP(150)], ['maid'], 2, -1),
  Q('knight_steel', 'เหล็กกล้าของอัศวิน', 'magistuarmory:steel_ingot', ['Epic Knights: หลอม Steel Ingot เพื่อทำอาวุธและเกราะยุคกลาง'],
    [I('magistuarmory:steel_ingot', 4)], [XP(150)], ['th2'], 0, 3),
  Q('bastard_sword', 'ดาบสองมือ', 'magistuarmory:steel_bastardsword', ['คราฟต์ Steel Bastard Sword (Better Combat ให้ท่าฟันกว้างหลายเป้า)'],
    [I('magistuarmory:steel_bastardsword')], [XP(200)], ['knight_steel'], 2, 3),
  Q('knight_armor', 'ชุดเกราะอัศวิน', 'magistuarmory:armet', ['สวมหมวก Armet และเสื้อเกราะ Knight Chestplate'],
    [I('magistuarmory:armet'), I('magistuarmory:knight_chestplate')], [XP(300)], ['knight_steel', 'th3'], 2, 5),
  Q('katana', 'คาตานะ', 'simplyswords:iron_katana', ['Simply Swords: คราฟต์ Iron Katana'], [I('simplyswords:iron_katana')], [XP(150)], ['th2'], 0, 7),
  Q('glaive', 'ง้าวเพชร', 'simplyswords:diamond_glaive', ['คราฟต์ Diamond Glaive อาวุธระยะเอื้อมยาว'], [I('simplyswords:diamond_glaive')], [XP(250)], ['katana', 'th3'], 2, 7),
  Q('runic', 'อาวุธรูน', 'simplyswords:runic_katana', ['อาวุธรูนพบได้จากหีบในดันเจี้ยน หา Runic Katana ให้ได้'],
    [I('simplyswords:runic_katana')], [LV(10)], ['glaive', 'th4'], 4, 7),
  Q('flintlock', 'ปืนคาบศิลา', 'cgs:flintlock', ['Create: Gunsmithing: ผลิต Flintlock ด้วยเครื่องจักร Create'],
    [I('cgs:flintlock')], [XP(200)], ['th3'], 4, 3),
  Q('revolver', 'ลูกโม่ทองเหลือง', 'cgs:revolver', ['ผลิต Revolver'], [I('cgs:revolver')], [XP(300)], ['flintlock', 'th4'], 6, 3),
  Q('gatling', 'ปืนกลแกตลิง', 'cgs:gatling', ['อาวุธหนักของยุคไอน้ำ'], [I('cgs:gatling')], [LV(10)], ['revolver', 'th5'], 8, 3),
  Q('bionics', 'สัตว์หุ่นยนต์', 'createbionics:robot_builder',
    ['Create: Bionics: สร้าง Robot Builder แล้วประกอบสัตว์หุ่นยนต์ตัวแรก (เช่น Anole)'],
    [I('createbionics:robot_builder')], [XP(250)], ['th3'], 4, -3),
  Q('oxhauler', 'วัวเหล็กลากของ', 'createbionics:oxhauler_head_item', ['ประกอบ Oxhauler หุ่นยนต์ขนส่งตัวใหญ่ เริ่มจากหัวของมัน'],
    [I('createbionics:oxhauler_head_item')], [LV(10)], ['bionics', 'th4'], 6, -3),
  Q('hazen_steel', 'ตำราของ Hazen', 'hazennstuff:steel_ingot',
    ['Hazen \'n Stuff เพิ่มชุดเกราะเวทและอุปกรณ์ใหม่ เริ่มจาก Steel Ingot ของ Hazen'], [I('hazennstuff:steel_ingot', 4)], [XP(200)], ['th3'], 4, 9),
  Q('zenalite', 'Zenalite แห่งดวงดาว', 'hazennstuff:zenalite_ingot', ['โลหะเวทระดับสูง'], [I('hazennstuff:zenalite_ingot')], [LV(10)], ['hazen_steel', 'th5'], 6, 9),
  Q('cosmic_orb', 'ดาวตกแห่ง Zenalite', 'hazennstuff:starkissed_zenalite', ['Zenalite ที่ต้องแสงดาว เข้ากับยุคอวกาศพอดี'], [I('hazennstuff:starkissed_zenalite')], [LV(15)], ['zenalite', 'electric_done'], 8, 9),
  Q('ignis_book', 'คัมภีร์แห่ง Ignis', 'cataclysm_spellbooks:ignis_spell_book', ['Cataclysm: Spellbooks: คัมภีร์ที่ได้จากพลังของ Ignis'],
    [I('cataclysm_spellbooks:ignis_spell_book')], [LV(15)], ['ignis'], 6, 11),
  Q('technomancy', 'รูนเทคโนแมนซี', 'cataclysm_spellbooks:technomancy_rune', ['เวทมนตร์ผสานเครื่องจักร หัวใจของแนวคิดแฟนตาซี×ไซไฟ'],
    [I('cataclysm_spellbooks:technomancy_rune')], [LV(15)], ['harbinger'], 8, 11),
  Q('east_magic', 'เวทแห่งตะวันออก', 'irons_spellbooks:inscription_table',
    ['ISS: Magic From The East เพิ่มสายเวทและคาถาจากตะวันออก ลองเรียนคาถาจากสายนี้ 1 บทแล้วกด checkmark'], [C()], [XP(300)], ['th4'], 4, 13),
 ])
SIDES = [FACTIONS, BOSSES, ARMORY]

def write():
    if os.path.isdir(OUT): shutil.rmtree(OUT)
    os.makedirs(os.path.join(OUT, 'chapters'))
    with open(os.path.join(OUT, 'data.snbt'), 'w', encoding='utf-8') as f:
        f.write('{\n\tdefault_autoclaim_rewards: "disabled"\n\tdefault_consume_items: false\n\tdefault_quest_disable_jei: false\n'
                '\tdefault_quest_shape: "circle"\n\tdefault_reward_team: false\n\tdisable_gui: false\n\tgrid_scale: 0.5d\n'
                '\ticon: %s\n\tlock_message: ""\n\tprogression_mode: "linear"\n\ttitle: "Dragonfall Kingdom"\n\tversion: 13\n}\n'
                % item('iceandfire:dragon_skull_fire'))
    with open(os.path.join(OUT, 'chapter_groups.snbt'), 'w', encoding='utf-8') as f:
        f.write('{\n\tchapter_groups: [ ]\n}\n')
    total = 0
    prev_final = None
    for ci, ch in enumerate(CHAPTERS + SIDES):
        lines = ['{', '\tdefault_hide_dependency_lines: false', '\tdefault_quest_shape: ""',
                 '\tfilename: %s' % s(ch['file']), '\tgroup: ""', '\ticon: %s' % item(ch['icon']),
                 '\tid: %s' % s(qid('chapter', ch['file'])), '\torder_index: %d' % ci, '\tquest_links: [ ]',
                 '\tsubtitle: [%s]' % s(ch['sub']), '\ttitle: %s' % s(ch['title']), '\tquests: [']
        for q in ch['quests']:
            for d in q['deps']:
                assert any(d == qq['key'] for c in CHAPTERS + SIDES for qq in c['quests']), d
            deps = [qid('quest', d) for d in q['deps']]
            if not q['deps'] and prev_final and not ch.get('side'):  # era gate: first quest needs previous era's final quest
                deps.append(qid('quest', prev_final))
            ql = ['\t\t{', '\t\t\tid: %s' % s(qid('quest', q['key'])), '\t\t\ttitle: %s' % s(q['title']),
                  '\t\t\ticon: %s' % item(q['icon']), '\t\t\tx: %.1fd' % q['x'], '\t\t\ty: %.1fd' % q['y']]
            if q['shape']: ql.append('\t\t\tshape: %s' % s(q['shape']))
            ql.append('\t\t\tdescription: [%s]' % ', '.join(s(d) for d in q['desc']))
            ql.append('\t\t\tdependencies: [%s]' % ', '.join(s(d) for d in deps))
            ql.append('\t\t\ttasks: [%s]' % ', '.join(task_snbt(t, qid('task', q['key'], str(n))) for n, t in enumerate(q['tasks'])))
            ql.append('\t\t\trewards: [%s]' % ', '.join(reward_snbt(r, qid('reward', q['key'], str(n))) for n, r in enumerate(q['rewards'])))
            ql.append('\t\t}')
            lines += ql
            total += 1
        lines += ['\t]', '}', '']
        with open(os.path.join(OUT, 'chapters', ch['file'] + '.snbt'), 'w', encoding='utf-8') as f:
            f.write('\n'.join(lines))
        if not ch.get('side'): prev_final = ch['final']
    print('wrote %d chapters, %d quests -> %s' % (len(CHAPTERS) + len(SIDES), total, os.path.normpath(OUT)))

if __name__ == '__main__':
    write()
