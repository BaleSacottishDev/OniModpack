#!/usr/bin/env python3
"""Generates FTB Quests SNBT for Dragonfall Kingdom into pack/config/ftbquests/quests.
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

CHAPTERS = [
 dict(file='ch0_landfall', title='บทนำ: แผ่นดินใหม่', icon='minecolonies:supplycampdeployer', sub='ก่อตั้งอาณาจักรของคุณ', quests=[
  Q('welcome', 'ยินดีต้อนรับสู่ Dragonfall Kingdom', 'minecraft:filled_map',
    ['มังกรกลับมาครองฟ้าอีกครั้ง หมู่บ้านต่าง ๆ ล่มสลาย', '',
     'หน้าที่ของคุณคือก่อตั้งอาณาจักรใหม่ สร้างเครื่องจักรจาก Create และวันหนึ่งขึ้นไปล่ามังกรถึงรังของมัน', '',
     'กด checkmark เพื่อเริ่มต้น'], [C()], [IT('minecraft:bread', 16), XP(50)], x=0, y=0, shape='gear'),
  Q('supply', 'ค่ายเสบียง', 'minecolonies:supplycampdeployer',
    ['คราฟต์ Supply Camp (บนบก) หรือ Supply Ship (ริมน้ำ) แล้ววางเพื่อเริ่มต้นอาณานิคม'],
    [I('minecolonies:supplycampdeployer')], [XP(100)], ['welcome'], 2, 0),
  Q('townhall', 'ศาลาว่าการ', 'minecolonies:blockhuttownhall',
    ['หัวใจของอาณาจักร วางแล้วเปิด GUI เพื่อตั้งชื่ออาณานิคม'],
    [I('minecolonies:blockhuttownhall')], [IT('minecolonies:build_goggles'), XP(150)], ['supply'], 4, 0),
  Q('builder', 'ช่างก่อสร้างคนแรก', 'minecolonies:blockhutbuilder',
    ['ไม่มีช่างก่อสร้าง ก็ไม่มีอาณาจักร', 'สร้าง Builder\'s Hut และสั่งให้สร้างศาลาว่าการ'],
    [I('minecolonies:blockhutbuilder')], [XP(150)], ['townhall'], 6, -1),
  Q('food', 'ปากท้องของประชาชน', 'minecolonies:blockhutfarmer',
    ['ชาวบ้านต้องกิน สร้างฟาร์มและร้านอาหาร (Cook)'],
    [I('minecolonies:blockhutfarmer'), I('minecolonies:blockhutcook')], [IT('farmersdelight:cooking_pot'), XP(200)], ['builder'], 8, -1),
  Q('wood', 'ไม้และหิน', 'minecolonies:blockhutlumberjack',
    ['ให้ชาวบ้านช่วยหาวัตถุดิบ: คนตัดไม้ และ คนขุดเหมือง'],
    [I('minecolonies:blockhutlumberjack'), I('minecolonies:blockhutminer')], [XP(200)], ['builder'], 8, 1),
  Q('guard', 'ทหารยาม', 'minecolonies:blockhutguardtower',
    ['กลางคืนอันตราย และวันหนึ่งมังกรจะมาเยือน', 'สร้าง Guard Tower อย่างน้อย 1 หลัง'],
    [I('minecolonies:blockhutguardtower')], [IT('minecraft:shield'), XP(200)], ['townhall'], 6, 1),
  Q('warehouse', 'คลังกลาง', 'minecolonies:blockhutwarehouse',
    ['คลังสินค้า + คนส่งของ ทำให้อาณาจักรเดินได้เอง'],
    [I('minecolonies:blockhutwarehouse'), I('minecolonies:blockhutdeliveryman')], [XP(250)], ['food', 'wood'], 10, 0, 'hexagon'),
 ]),
 dict(file='ch1_cogs', title='บทที่ 1: ฟันเฟืองแรก', icon='create:cogwheel', sub='ยุค Andesite ของ Create', quests=[
  Q('alloy', 'Andesite Alloy', 'create:andesite_alloy', ['วัสดุพื้นฐานของทุกอย่างใน Create'], [I('create:andesite_alloy', 16)], [XP(100)], [], 0, 0, 'gear'),
  Q('wheel', 'พลังงานจากสายน้ำ', 'create:water_wheel', ['สร้างกังหันน้ำ (หรือกังหันลม) เพื่อเริ่มต้นพลังงานจลน์'], [I('create:water_wheel')], [IT('create:shaft', 16), XP(100)], ['alloy'], 2, 0),
  Q('press', 'เครื่องอัด', 'create:mechanical_press', ['ใช้ทำแผ่นเหล็ก (Iron Sheet)'], [I('create:mechanical_press'), I('create:iron_sheet', 8)], [XP(150)], ['wheel'], 4, -1),
  Q('mixer', 'หม้อผสม', 'create:mechanical_mixer', ['Mixer + Basin ใช้ทำสูตรผสม รวมถึงสูตรเวทมนตร์ในบทหน้า'], [I('create:mechanical_mixer'), I('create:basin')], [XP(150)], ['wheel'], 4, 1),
  Q('millstone', 'โม่หิน', 'create:millstone', ['บดแร่และพืช'], [I('create:millstone')], [XP(100)], ['wheel'], 2, 2),
  Q('depot', 'สายพาน', 'create:belt_connector', ['ระบบลำเลียงแรกของคุณ'], [I('create:belt_connector', 8)], [XP(100)], ['press'], 6, -1),
  Q('blaze', 'Blaze Burner', 'create:blaze_burner', ['ให้ความร้อนกับ Basin', 'เคล็ดลับ: ในแพ็คนี้ Fire Dragon Blood + Gunpowder ผสมเป็น Blaze Powder ได้'], [I('create:blaze_burner')], [XP(200)], ['mixer'], 6, 1),
  Q('stonemason', 'ช่างหินกับเครื่องจักร', 'minecolonies:blockhutstonemason', ['อาณาจักรเติบโตไปพร้อมโรงงาน สร้าง Stonemason และ Sawmill'], [I('minecolonies:blockhutstonemason'), I('minecolonies:blockhutsawmill')], [XP(200)], ['depot'], 8, -1),
  Q('cogs_done', 'ยุคฟันเฟือง', 'create:cogwheel', ['สะสมฟันเฟืองให้พอสำหรับโรงงานแห่งแรก'], [I('create:cogwheel', 32), I('create:large_cogwheel', 16)], [LV(5)], ['depot', 'blaze'], 8, 1, 'hexagon'),
 ]),
 dict(file='ch2_brass_arcane', title='บทที่ 2: ทองเหลืองและมนตรา', icon='irons_spellbooks:arcane_essence', sub='Create พบกับเวทมนตร์ของ Iron\'s Spells', quests=[
  Q('brass', 'Brass', 'create:brass_ingot', ['ผสม Copper + Zinc ใน Mixer ที่มีความร้อน'], [I('create:brass_ingot', 16)], [XP(200)], [], 0, 0, 'gear'),
  Q('precision', 'กลไกแม่นยำ', 'create:precision_mechanism', ['Sequenced Assembly ชิ้นแรก'], [I('create:precision_mechanism', 4)], [XP(300)], ['brass'], 2, -1),
  Q('tube', 'หลอดอิเล็กตรอน', 'create:electron_tube', [''], [I('create:electron_tube', 8)], [XP(150)], ['brass'], 2, 1),
  Q('essence', 'แก่นเวท (Arcane Essence)', 'irons_spellbooks:arcane_essence',
    ['เวทมนตร์ในอาณาจักรนี้ผลิตด้วยเครื่องจักร!', 'Heated Mixing: Lapis + Amethyst Shard + Experience Nugget = Arcane Essence x2'],
    [I('irons_spellbooks:arcane_essence', 16)], [XP(200)], ['brass'], 4, 0),
  Q('ink', 'หมึกเวท', 'irons_spellbooks:common_ink', ['Mixing: Ink Sac + Arcane Essence + น้ำ 250mB'], [I('irons_spellbooks:common_ink', 4)], [XP(150)], ['essence'], 6, -1),
  Q('inscription', 'โต๊ะจารึก', 'irons_spellbooks:inscription_table', ['ใช้จารึกคาถาลงในสมุดเวท'], [I('irons_spellbooks:inscription_table')], [XP(200)], ['essence'], 6, 1),
  Q('spellbook', 'สมุดเวทเล่มแรก', 'irons_spellbooks:copper_spell_book', [''], [I('irons_spellbooks:copper_spell_book')], [IT('irons_spellbooks:scroll'), XP(300)], ['ink', 'inscription'], 8, 0),
  Q('university', 'มหาวิทยาลัยแห่งอาณาจักร', 'minecolonies:blockhutuniversity', ['งานวิจัยปลดล็อกอาคารขั้นสูง', 'สร้าง University และ Blacksmith'], [I('minecolonies:blockhutuniversity'), I('minecolonies:blockhutblacksmith')], [XP(300)], ['precision'], 4, -2),
  Q('steam', 'พลังไอน้ำ', 'create:steam_engine', ['โรงงานใหญ่ต้องใช้พลังไอน้ำ'], [I('create:steam_engine', 2), I('create:fluid_tank', 9)], [LV(5)], ['precision'], 4, 2, 'hexagon'),
 ]),
 dict(file='ch3_skyward', title='บทที่ 3: สู่ท้องฟ้า', icon='create:propeller', sub='Create Aeronautics: เรือเหาะลำแรก', quests=[
  Q('sky_intro', 'ทำไมต้องบิน', 'minecraft:feather',
    ['รังมังกรอยู่ไกลและสูง ทางเดียวที่จะไปถึงคือเรือเหาะ', 'เปิด JEI แล้วดูหมวด Create Aeronautics / Simulated เพื่อดูบล็อกที่ใช้สร้างเรือเหาะ'],
    [C()], [XP(100)], [], 0, 0, 'gear'),
  Q('first_balloon', 'บอลลูนลูกแรก', 'minecraft:white_wool',
    ['สร้างบอลลูนหรือเรือเหาะขนาดเล็กที่ลอยได้จริง แล้วกด checkmark', 'เคล็ดลับ: ไม่ต้องกลัวพัง ทดลองในโลก Creative ก่อนได้'],
    [C()], [XP(400)], ['sky_intro'], 2, 0),
  Q('propulsion', 'ใบพัดและการบังคับ', 'create:propeller',
    ['ใส่ใบพัด/เครื่องยนต์และระบบบังคับทิศ บินไปกลับระยะ 500 บล็อกแล้วกด checkmark'],
    [C()], [XP(400)], ['first_balloon'], 4, 0),
  Q('waystone', 'ท่าเรือเหาะ', 'waystones:waystone', ['สร้าง Waystone ที่ท่าจอดเรือเหาะ (Waystones ติดเรือเหาะได้ด้วย Waystones: Sable)'], [I('waystones:waystone')], [XP(200)], ['first_balloon'], 4, -2),
  Q('jetpack', 'เป้ไอพ่น', 'create:copper_backtank', ['สำหรับเดินบนดาดฟ้าเรืออย่างปลอดภัย: ทำ Backtank แล้วอัปเกรดเป็น Jetpack (Create Jetpack)'], [I('create:copper_backtank')], [XP(200)], ['sky_intro'], 2, 2),
  Q('cannon', 'ปืนใหญ่ประจำเรือ', 'minecraft:tnt', ['มังกรไม่ยอมให้คุณบินผ่านง่าย ๆ ติดตั้งปืนใหญ่จาก Create Big Cannons บนเรือเหาะแล้วกด checkmark'], [C()], [XP(400)], ['propulsion'], 6, 0, 'hexagon'),
  Q('airship_colony', 'กองบินอาณาจักร', 'minecolonies:blockhutbarracks', ['ค่ายทหาร (Barracks) ฝึกกองกำลังพร้อมรบทั้งบนบกและบนฟ้า'], [I('minecolonies:blockhutbarracks')], [XP(400)], ['cannon'], 8, 0),
 ]),
]

DRAGONS = [
 ('fire', 'เพลิง', 'red', 'ทะเลทราย/ทุ่งหญ้าร้อน', 'ch4_fire', 'บทที่ 4: มังกรเพลิง'),
 ('ice', 'น้ำแข็ง', 'white', 'ดินแดนหิมะ', 'ch5_ice', 'บทที่ 5: มังกรน้ำแข็ง'),
 ('lightning', 'สายฟ้า', 'electric', 'แบดแลนด์/ป่าสะวันนา', 'ch6_lightning', 'บทที่ 6: มังกรสายฟ้า'),
]
for i, (el, th, scale, biome, file, title) in enumerate(DRAGONS):
    p = el + '_'
    qs = [
      Q(p+'seek', 'ตามรอยมังกร%s' % th, 'iceandfire:dragon_seeker' if i == 0 else 'iceandfire:epic_dragon_seeker',
        ['มังกร%s มักทำรังใน%s' % (th, biome), 'ใช้ Dragon Seeker หรือส่งเรือเหาะออกสำรวจ แล้วกด checkmark เมื่อพบรัง'],
        [C()], [XP(300)], [], 0, 0, 'gear'),
      Q(p+'slay', 'ปราบมังกร%s' % th, 'iceandfire:dragon_skull_' + el,
        ['ปราบมังกร%s 1 ตัว ปืนใหญ่บนเรือเหาะและคาถาจาก Iron\'s Spells จะช่วยได้มาก' % th],
        [K('iceandfire:%s_dragon' % el)], [LV(10)], [p+'seek'], 2, 0),
      Q(p+'loot', 'ของรางวัลจากมังกร', 'iceandfire:%s_dragon_blood' % el,
        ['เก็บเลือดและเกล็ดมังกร'],
        [I('iceandfire:%s_dragon_blood' % el), I('iceandfire:dragonscales_%s' % scale, 8)], [XP(300)], [p+'slay'], 4, -1),
      Q(p+'heart', 'หัวใจมังกร%s' % th, 'iceandfire:%s_dragon_heart' % el, [''], [I('iceandfire:%s_dragon_heart' % el)], [XP(300)], [p+'slay'], 4, 1),
      Q(p+'forge', 'เตาหลอมมังกร%s' % th, 'iceandfire:dragonforge_%s_core' % el,
        ['Dragonforge ใช้ไฟของมังกรที่คุณเลี้ยง หลอม Dragonsteel'],
        [I('iceandfire:dragonforge_%s_core' % el)], [XP(400)], [p+'heart'], 6, 1),
      Q(p+'steel', 'Dragonsteel %s' % th, 'iceandfire:dragonsteel_%s_ingot' % el,
        ['โลหะที่แข็งแกร่งที่สุดในอาณาจักร'],
        [I('iceandfire:dragonsteel_%s_ingot' % el, 4)], [LV(10)], [p+'forge', p+'loot'], 8, 0, 'hexagon'),
    ]
    if el == 'fire':
        qs.append(Q('fire_blaze', 'เลือดมังกรสู่เตาไฟ', 'minecraft:blaze_powder', ['สูตรพิเศษ: Mixing Fire Dragon Blood + Gunpowder = Blaze Powder x4'], [I('minecraft:blaze_powder', 16)], [XP(150)], ['fire_loot'], 6, -1))
        qs.append(Q('fire_orb', 'ลูกแก้วเพลิง', 'irons_spellbooks:fire_upgrade_orb', ['ใช้เวทไฟให้แรงขึ้น'], [I('irons_spellbooks:fire_upgrade_orb')], [XP(300)], ['fire_loot'], 6, -2))
    if el == 'ice':
        qs.append(Q('ice_orb', 'ลูกแก้วน้ำแข็ง', 'irons_spellbooks:ice_upgrade_orb', [''], [I('irons_spellbooks:ice_upgrade_orb')], [XP(300)], ['ice_loot'], 6, -1))
    if el == 'lightning':
        qs.append(Q('lightning_orb', 'ลูกแก้วสายฟ้า', 'irons_spellbooks:lightning_upgrade_orb', [''], [I('irons_spellbooks:lightning_upgrade_orb')], [XP(300)], ['lightning_loot'], 6, -1))
    CHAPTERS.append(dict(file=file, title=title, icon='iceandfire:dragon_skull_' + el, sub='ล่ามังกร%s เพื่อปลดล็อก Dragonsteel' % th, quests=qs))

CHAPTERS.append(dict(file='ch7_kingdom', title='บทสุดท้าย: อาณาจักรมังกรเหล็ก', icon='iceandfire:dragonsteel_fire_block', sub='รวมทุกพลังเข้าด้วยกัน', quests=[
  Q('all_steel', 'สามธาตุมังกร', 'iceandfire:dragonsteel_lightning_ingot', ['รวบรวม Dragonsteel ครบทั้งสามธาตุ'],
    [I('iceandfire:dragonsteel_fire_ingot', 8), I('iceandfire:dragonsteel_ice_ingot', 8), I('iceandfire:dragonsteel_lightning_ingot', 8)], [LV(20)], [], 0, 0, 'gear'),
  Q('legendary_ink', 'หมึกในตำนาน', 'irons_spellbooks:legendary_ink', [''], [I('irons_spellbooks:legendary_ink')], [XP(500)], ['all_steel'], 2, -1),
  Q('dragon_book', 'คัมภีร์หนังมังกร', 'irons_spellbooks:dragonskin_spell_book', ['สมุดเวทที่ดีที่สุดสำหรับนักเวทแห่งอาณาจักร'], [I('irons_spellbooks:dragonskin_spell_book')], [LV(15)], ['legendary_ink'], 4, -1),
  Q('townhall5', 'ศาลาว่าการระดับ 5', 'minecolonies:blockhuttownhall', ['อัปเกรด Town Hall ถึงระดับ 5 แล้วกด checkmark'], [C()], [LV(15)], ['all_steel'], 2, 1),
  Q('bank', 'คลังหลวง', 'numismatics:bank_terminal', ['ตั้งระบบเงินตราของอาณาจักรด้วย Create: Numismatics'], [I('numismatics:bank_terminal')], [XP(300)], ['townhall5'], 4, 1),
  Q('flagship', 'เรือธงมังกรเหล็ก', 'iceandfire:dragonsteel_fire_block',
    ['สร้างเรือธงขนาดใหญ่: ลำตัวเสริมเกราะ, ปืนใหญ่, ห้องเวท และ Waystone บนเรือ', 'บินรอบอาณาจักรแล้วกด checkmark — คุณคือราชาแห่ง Dragonfall Kingdom!'],
    [C()], [LV(30)], ['dragon_book', 'bank'], 6, 0, 'hexagon'),
]))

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
    prev_chapter_last = None
    for ci, ch in enumerate(CHAPTERS):
        keys = {q['key'] for q in ch['quests']}
        lines = ['{', '\tdefault_hide_dependency_lines: false', '\tdefault_quest_shape: ""',
                 '\tfilename: %s' % s(ch['file']), '\tgroup: ""', '\ticon: %s' % item(ch['icon']),
                 '\tid: %s' % s(qid('chapter', ch['file'])), '\torder_index: %d' % ci, '\tquest_links: [ ]',
                 '\tsubtitle: [%s]' % s(ch['sub']), '\ttitle: %s' % s(ch['title']), '\tquests: [']
        for q in ch['quests']:
            deps = [qid('quest', d) for d in q['deps']]
            for d in q['deps']:
                assert any(d == qq['key'] for c in CHAPTERS for qq in c['quests']), d
            # first quest of a chapter depends on the final quest of the previous chapter
            if not q['deps'] and prev_chapter_last and ci > 0:
                deps.append(qid('quest', prev_chapter_last))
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
        # chapters are unlocked in order: dragons chapters all unlock after ch3
        last = [q for q in ch['quests'] if q['shape'] == 'hexagon']
        if ch['file'] in ('ch0_landfall', 'ch1_cogs', 'ch2_brass_arcane', 'ch3_skyward'):
            prev_chapter_last = last[-1]['key']
        elif ch['file'] == 'ch6_lightning':
            prev_chapter_last = 'fire_steel'  # final chapter needs at least the first dragonsteel
    print('wrote %d chapters, %d quests -> %s' % (len(CHAPTERS), total, os.path.normpath(OUT)))

if __name__ == '__main__':
    write()
