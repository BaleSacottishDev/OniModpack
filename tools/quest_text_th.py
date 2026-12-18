"""Thai quest text for tools/gen_quests.py -> pack/config/ftbquests/quests/lang/th_th.snbt.
QUESTS[key] = dict(t=title, s=subtitle, d=[description lines]); boss guide pages come from boss_guide_th.py.
Keep FTB Quests formatting codes (&6, &l, &r ...) and {@pagebreak} as in the English text. A missing entry shows English."""

FILE_TITLE = 'อาณาจักรมังกรเหล็ก'
GROUPS = {
 'building': 'สายสร้าง: อาณาจักรและเทคโนโลยี (ไม่บังคับ)',
 'early': 'ต้นเกม', 'mid': 'กลางเกม', 'late': 'เลทเกม',
 'trade': 'ค่าหัวและตลาด', 'world': 'เผ่า คลังอาวุธ และเวทมนตร์', 'explore': 'สำรวจและสารานุกรมอสูร', 'kingdom': 'อาณาจักร (ไม่บังคับ)',
}
CHAPTERS = {  # file: (title, subtitle)
 'act1_wanderer': ('Act 1: ผู้พเนจร', 'ตั้งหลัก เลือกเผ่า และบุกดันเจี้ยนแรก'),
 'act2_wilds': ('Act 2: อสูรแห่งพงไพร', 'รังบอสบนโลก: ชนเผ่า เยติ หนอนทราย โจรสลัด และเรือผี'),
 'act3_depths': ('Act 3: ใต้พิภพ', 'เมืองคนแคระ Undergarden, Deep Dark และ Otherside'),
 'act4_fire_sky': ('Act 4: ไฟและฟ้า', 'Aether เบื้องบน Nether เบื้องล่าง'),
 'era6_dragons': ('ล่ามังกร (ไม่บังคับ)', 'Ice and Fire: ปราบมังกรสามธาตุได้ทุกเมื่อที่พร้อม'),
 'boss_hunt': ('Act 5: วันสิ้นยุค', 'บอสสุดท้าย: Cataclysm, End และเงาของตัวเอง'),
 'era1_founding': ('อาณาจักร 1: ก่อตั้ง (ไม่บังคับ)', 'สายรอง: ลงหลักปักฐานและสร้างหมู่บ้านแรก'),
 'era2_cogs': ('อาณาจักร 2: ยุคเฟือง (ไม่บังคับ)', 'เครื่องจักร Create เครื่องแรก'),
 'era3_brass_arcane': ('อาณาจักร 3: ทองเหลืองและเวทมนตร์ (ไม่บังคับ)', 'Create พบกับเวทของ Iron\'s Spells'),
 'era4_steam_rail': ('อาณาจักร 4: ไอน้ำและราง (ไม่บังคับ)', 'พลังไอน้ำ รถไฟ และการค้า'),
 'era5_sky': ('อาณาจักร 5: ยุคเรือเหาะ (ไม่บังคับ)', 'Create Aeronautics: ขึ้นสู่ท้องฟ้า'),
 'era7_electric': ('อาณาจักร 6: ยุคไฟฟ้า (ไม่บังคับ)', 'ไฟฟ้า น้ำมัน และอุตสาหกรรมหนัก'),
 'era8_space': ('อาณาจักร 7: ยุคอวกาศ (ไม่บังคับ)', 'Creating Space: อาณาจักรมุ่งสู่ดวงดาว'),
 'factions': ('บทเสริม: เผ่าพันธุ์และฝ่าย', 'เผ่าของคุณ พันธมิตร และศัตรู ในโลกแฟนตาซีไซไฟ'),
 'armory': ('บทเสริม: คลังอาวุธ เวทมนตร์ และเพื่อนร่วมทาง', 'อาวุธ ชุดเกราะ addon เวท เมด และสัตว์หุ่นยนต์'),
 'bloodline': ('บทเสริม: สายเลือดแห่งรัตติกาล', 'เป็นแวมไพร์หรือล่าแวมไพร์: แวมไพร์ทุกตัวคือแวมไพร์ของ Vampirism'),
 'bounty_board': ('กระดานค่าหัว', 'ล่าและส่งของซ้ำได้ ได้เหรียญตอบแทน'),
 'market': ('ตลาด', 'ใช้เหรียญซื้อเสบียง ไอเทมชี้ทาง และของหายาก'),
 'realms': ('บทเสริม: อาณาจักรแห่งแผ่นดิน', 'อาณาจักร NPC สี่แห่ง: เยือน สาบานตน จ่ายภาษี ช่วยยามยาก เลื่อนเป็นขุนนาง ป้องกัน ทำสงคราม หรือยึดบัลลังก์'),
}
MANAGE_LINK = '{"text":"[เปิดหน้าจอบริหาร]","color":"gold","underlined":true,"clickEvent":{"action":"run_command","value":"/kingdoms manage"}}'
QUESTS = {
 # ---------------- Act 1 ----------------
 'welcome': dict(t='ยินดีต้อนรับสู่อาณาจักรมังกรเหล็ก', s='เริ่มต้นการผจญภัย', d=[
  'มังกรครองฟ้า อาณาจักรเก่าล่มสลาย และมอนสเตอร์ออกอาละวาดทั่วแผ่นดิน', '',
  'เรื่องของคุณคือการผจญภัย: บุกดันเจี้ยน มิติอื่น และรังอสูร แล้วปราบบอสที่ครองพวกมัน', '',
  'สายสร้างไม่บังคับและเปิดตั้งแต่เริ่มเกม: บทอาณาจักร (MineColonies, ทหาร) กับบทเทคโนโลยี (Create, เรือเหาะ, ไฟฟ้า, อวกาศ) ไม่ขึ้นต่อกัน', '',
  'กดเครื่องหมายถูกเพื่อเริ่ม']),
 'origin': dict(t='เลือกเผ่าพันธุ์', s='เผ่า Class และพร', d=[
  'ตอนเข้าเกมครั้งแรก Neo Origins จะให้เลือกเผ่า (Origin), Class และพร (Blessing)',
  'แต่ละเผ่ามีพลังและจุดอ่อนต่างกัน เลือกให้เข้ากับสไตล์การเล่น แล้วกดเครื่องหมายถูก',
  'เปลี่ยนเผ่าทีหลังได้ด้วย Orb of Origin']),
 'path': dict(t='รับพรของคุณ', s='พร 10 สาย พร้อมต้นสกิล', d=[
  'หลังเลือกเผ่าและ Class แล้ว Neo Origins จะให้เลือก &lพร&r: Blade, Bulwark, Hunt, Shadow, Arcana, Light, Command, Forge, Harvest หรือ Fortune',
  'พรให้ของเริ่มต้นและต้นสกิลของตัวเอง (กดปุ่ม Skills) ได้แต้มจากการเล่นสายนั้น และจากเควสใหญ่',
  'Class ไหนก็เลือกพรไหนได้ ถ้า Class ตรงกับพร จะปลดล็อกสกิล Mastery ด้วย',
  'ผู้เล่นแต่ละคนเลือกพรของตัวเอง ทีมจึงเติมส่วนที่ขาดให้กันได้ เลือกแล้วกดเครื่องหมายถูก']),
 'hunt_start': dict(t='สมาคมนักล่า', s='คอมโบและอาวุธ', d=[
  'Better Combat ทำให้ต่อคอมโบได้ อาวุธแต่ละประเภทมีท่าของตัวเอง',
  'Epic Knights, Simply Swords และ Iron\'s Spells ให้เครื่องมือครบ กดเครื่องหมายถูกเพื่อเข้าสมาคม']),
 'compass': dict(t='Explorer\'s Compass', s='เข็มทิศหาโครงสร้าง', d=[
  'Explorer\'s Compass ชี้ไปที่โครงสร้างได้ทุกแบบ: ดันเจี้ยนของ YUNG\'s, When Dungeons Arise, Towns and Towers, Dungeons and Taverns...',
  'Nature\'s Compass ทำแบบเดียวกันกับ biome']),
 'chaos_night': dict(t='ราตรีแห่งความโกลาหล', s='ล่า Decaying Zombie 10 ตัว', d=[
  'มอนสเตอร์ของ Born in Chaos ออกล่าในคืนมืด ปราบ Decaying Zombie 10 ตัว']),
 'graveyard': dict(t='สุสานผีสิง', s='ล่า Ghoul 5 ตัว', d=[
  'The Graveyard: สุสานและห้องเก็บศพเต็มไปด้วย Ghoul ปราบ Ghoul 5 ตัว']),
 'first_dungeon': dict(t='บุกดันเจี้ยน', s='เคลียร์ดันเจี้ยนแรก', d=[
  'ใช้เข็มทิศหาดันเจี้ยน (YUNG\'s Better Dungeons, When Dungeons Arise หรือ Dungeons and Taverns)',
  'เคลียร์ให้หมดแล้วเก็บของในหีบ จากนั้นกดเครื่องหมายถูก']),
 'bonescaller': dict(t='ผู้เรียกกระดูก', s='บอส: Supreme Bonescaller', d=['ปราบ Supreme Bonescaller']),
 'mutant': dict(t='มีตัวใหญ่กว่านั้น', s='บอส: Mutant Zombie', d=['Mutant Monsters: ปราบ Mutant Zombie']),
 'wroughtnaut': dict(t='อัศวินเหล็กใต้พิภพ', s='บอส: Ferrous Wroughtnaut', d=[
  'Ferrous Wroughtnaut เฝ้าห้องลับใต้ดิน', 'ปราบมันแล้วนำ Wrought Axe กลับมา']),
 'act1_done': dict(t='ชื่อหนึ่งในหมู่วีรชน', s='จบ Act 1', d=['ทั่วแผ่นดินเริ่มเล่าเรื่องของคุณ กดเครื่องหมายถูกเพื่อเดินทางต่อ']),
 # ---------------- Act 2 ----------------
 'wild_intro': dict(t='พ้นถนนออกไป', s='เริ่ม Act 2', d=['บอสซุ่มอยู่ในทุก biome ล่าตามลำดับไหนก็ได้']),
 'umvuthana': dict(t='ชนเผ่าสวมหน้ากากแห่งทุ่งหญ้า', s='หาหน้ากาก Umvuthana', d=[
  'ชนเผ่า Umvuthana (Mowzie\'s Mobs) เฝ้าทุ่ง savanna อย่างดุดัน', 'สวมหน้ากากของพวกเขาเพื่อแสดงว่าคุณพิสูจน์ตัวเองแล้ว']),
 'umvuthi': dict(t='หัวหน้าเผ่า Umvuthi', s='บอส: Umvuthi', d=['ท้าสู้หัวหน้าเผ่าแห่งดวงอาทิตย์']),
 'yeti': dict(t='Skor มนุษย์หิมะ', s='บอส: Yeti', d=['Bosses\'Rise: เยติยักษ์ครองยอดเขาน้ำแข็ง']),
 'frostmaw': dict(t='Frostmaw อสูรน้ำแข็ง', s='บอส: Frostmaw', d=['สัตว์โบราณแห่งดินแดนหิมะ หรือมันจะเป็นญาติห่าง ๆ ของมังกรน้ำแข็ง?']),
 'lich': dict(t='Night Lich', s='บอสไม่บังคับ: Night Lich', d=['บอสโบราณแห่งหิมะ ปราบมันแล้วเก็บ Ancient Anima']),
 'sandworm': dict(t='Sirok หนอนทราย', s='บอส: Sandworm', d=['Bosses\'Rise: มีอะไรใหญ่มากเคลื่อนไหวใต้ผืนทราย']),
 'corrupted_champion': dict(t='แชมป์เปี้ยนผู้แปดเปื้อน', s='บอสไม่บังคับ: Corrupted Champion', d=['The Graveyard: ปราบ Corrupted Champion ที่เฝ้าสุสานใหญ่']),
 'pirates': dict(t='กัปตันโจรสลัด', s='บุกเรือโจรสลัด', d=['Bosses\'Rise: บุกเรือโจรสลัดแล้วปราบกัปตัน']),
 'kraken': dict(t='Nerakyss คราเคน', s='บอส: Kraken', d=['Bosses\'Rise: คราเคนโผล่ขึ้นจากห้วงลึก']),
 'cornelia': dict(t='วิญญาณกัปตัน Cornelia', s='บอสไม่บังคับ: Captain Cornelia', d=['Aquamirae: หาเขาวงกตน้ำแข็งในมหาสมุทรเยือกแข็งแล้วปราบกัปตันผี']),
 'maze_mother': dict(t='มารดาแห่งเขาวงกต', s='บอสไม่บังคับ: Maze Mother', d=['Aquamirae: มารดาแห่งเขาวงกตน้ำแข็ง']),
 'dino_amber': dict(t='อำพันยุคดึกดำบรรพ์', s='เริ่มสายไดโนเสาร์', d=[
  'Archie\'s Dinosaurs: ไดโนเสาร์ที่กลายพันธุ์ตาม biome (Sculk, Coral, Lush, Obsidian, Chorus) เก็บอำพันชิ้นแรก']),
 'dino_raptor': dict(t='แร็พเตอร์แห่งความมืด', s='ล่า Sculkraptor', d=['Sculkraptor ล่าเป็นฝูงในที่ลึกใต้ดิน ปราบหนึ่งตัวแล้วนำกรงเล็บกลับมา']),
 'dino_tame': dict(t='พาหนะดึกดำบรรพ์', s='เลี้ยงและขี่ไดโนเสาร์', d=['ฝึกไดโนเสาร์แล้วขี่มัน (ดู Guidebook ของมอด) จากนั้นกดเครื่องหมายถูก']),
 'dino_armor': dict(t='เกราะหนามออบซิเดียน', s='ชุดจากเขา Obsidiceratops', d=['สวมเกราะอกที่ทำจากเขาของ Obsidiceratops']),
 'act2_done': dict(t='ผู้สยบพงไพร', s='จบ Act 2', d=['ปราบอสูรใหญ่แห่งโลก: Umvuthi, Frostmaw, Sandworm และ Kraken']),
 # ---------------- Act 3 ----------------
 'depths_intro': dict(t='ลงสู่เบื้องลึก', s='เริ่ม Act 3', d=['อันตรายที่เก่าแก่ที่สุดหลับใหลอยู่ใต้ดิน พกคบเพลิงไปด้วย']),
 'dwarf_city': dict(t='ที่ซึ่งหินขับขาน', s='หาเมืองคนแคระ', d=[
  'Dwarf\'s Tyranny: หาเมืองคนแคระใต้ดิน สร้างชื่อเสียงด้วยเควสและการค้า แล้วหา Mythril Ingot ชิ้นแรก',
  'ระวัง: ทำร้ายคนแคระแม้แต่คนเดียว ทั้งเมืองจะเป็นศัตรู']),
 'mythril_pick': dict(t='เครื่องมือคนแคระ', s='ตี Mythril Pickaxe', d=['ตีอีเต้อ Mythril']),
 'skeleton_king': dict(t='ราชาคนแคระโครงกระดูก', s='บอส: Skeleton Dwarf King', d=['หมู่บ้านคนแคระที่ล่มสลายถูกปกครองโดยราชาอันเดด ส่งเขาไปสู่สุคติ']),
 'undergarden': dict(t='Undergarden', s='มิติใต้ดิน', d=['สร้างประตูด้วย Stone Bricks แล้วจุดด้วย Catalyst เพื่อเข้าสู่ Undergarden']),
 'forgotten_guardian': dict(t='ผู้พิทักษ์ที่ถูกลืม', s='บอส: Forgotten Guardian', d=['ปราบ Forgotten Guardian แห่ง Catacombs']),
 'warden': dict(t='ความเงียบ', s='บอส: Warden', d=['Warden หลับอยู่ลึกใน Ancient City ปราบมัน']),
 'otherside': dict(t='Otherside', s='มิติหลัง Ancient City', d=['Deeper and Darker: เปิดประตูใน Ancient City แล้วก้าวผ่านไปยัง Otherside']),
 'stalker': dict(t='Stalker', s='บอส: Stalker', d=['Stalker ล่าด้วยเสียง ปราบมัน']),
 'void_blossom': dict(t='Void Blossom', s='บอส: Void Blossom', d=['ดอกไม้แห่งความว่างเปล่าใต้ดิน ปราบมันแล้วเก็บ Void Thorn']),
 'ancient_remnant': dict(t='Ancient Remnant แห่งทะเลทราย', s='บอสไม่บังคับ: Ancient Remnant', d=['L_Ender\'s Cataclysm: ปราบ Ancient Remnant ในสุสานใต้ทราย']),
 'maledictus': dict(t='Maledictus วิญญาณต้องสาป', s='บอส: Maledictus', d=['ปราบ Maledictus แล้วนำ Cursium Ingot กลับมา']),
 'act3_done': dict(t='เจ้าแห่งใต้พิภพ', s='จบ Act 3', d=['ใต้พิภพก้มหัวให้คุณ: Dwarf King, Forgotten Guardian, Warden และ Void Blossom พ่ายแพ้แล้ว']),
 # ---------------- Act 4 ----------------
 'fire_sky_intro': dict(t='สองโลก', s='เริ่ม Act 4', d=['จุดประตู Nether แล้วสร้างประตู Aether (กรอบ Glowstone เทน้ำด้วยถังน้ำ)']),
 'aether': dict(t='Aether', s='มิติเกาะลอยฟ้า', d=['เข้าสู่ Aether สวรรค์แห่งเกาะลอยฟ้า']),
 'slider': dict(t='Slider', s='บอส: Bronze Dungeon', d=['เคลียร์ Bronze Dungeon แล้วปราบ Slider']),
 'valkyrie_queen': dict(t='ราชินีวาลคิรี', s='บอส: Silver Dungeon', d=['เคลียร์ Silver Dungeon แล้วปราบ Valkyrie Queen']),
 'sun_spirit': dict(t='วิญญาณสุริยะ', s='บอส: Gold Dungeon', d=['เคลียร์ Gold Dungeon แล้วปราบ Sun Spirit']),
 'eye_storm': dict(t='ดวงตาแห่งพายุ', s='บอสไม่บังคับ: Eye of the Storm', d=['Deep Aether: ปราบ Eye of the Storm']),
 'netherite_monstrosity': dict(t='Netherite Monstrosity', s='บอส: Netherite Monstrosity', d=['ปราบ Netherite Monstrosity ใน Soul Black Smith']),
 'helvar': dict(t='Helvar อัศวินแห่งยมโลก', s='บอส: Underworld Knight', d=['Bosses\'Rise: อัศวินแห่งยมโลกรออยู่ในป้อมของเขา']),
 'ashlord': dict(t='Ashlord มังกรนรก', s='บอส: Infernal Dragon', d=['Bosses\'Rise: มังกรแห่งเถ้าและไฟ ฝึกมือก่อนล่ามังกรจริง']),
 'gauntlet': dict(t='Gauntlet', s='บอส: Gauntlet', d=['ถุงมือยักษ์แห่ง Nether ปราบมันแล้วเก็บ Blazing Eye']),
 'ignis': dict(t='Ignis อัศวินเปลวไฟ', s='บอส: Ignis', d=['ปราบ Ignis แล้วนำ Ignitium Ingot กลับมา']),
 'wither': dict(t='Wither', s='บอส: Wither', d=['เรียกและปราบ Wither']),
 'wildfire': dict(t='Wildfire', s='บอสไม่บังคับ: Wildfire', d=['Friends&Foes: Wildfire นำฝูง Blaze ใน Bastion']),
 'act4_done': dict(t='ระหว่างสวรรค์กับนรก', s='จบ Act 4', d=['ปราบ Sun Spirit, Ignis และ Ashlord']),

 # ---------------- Act 5 ----------------
 'dragon_intro': dict(t='ฤดูล่ามังกร', s='ไม่บังคับ ทำได้ทุกเมื่อ', d=['มังกรครองท้องฟ้าเกือบทั่วโลก พร้อมเมื่อไหร่ก็ถึงเวลาทวงคืน', 'ล่ามังกรสามธาตุแล้วตี Dragonsteel']),
 'dragon_book': dict(t='สมุดเวทหนังมังกร', s='Dragonskin Spell Book', d=['สมุดเวทที่ดีที่สุดที่จอมเวทจะมีได้']),
 'dragon_done': dict(t='ผู้พิชิตมังกร', s='จบการล่ามังกร', d=['ครอบครอง Dragonsteel ครบทั้งสามธาตุ']),
 # ---------------- Act 6 ----------------
 'hunt_end_intro': dict(t='การล่าครั้งสุดท้าย', s='เริ่ม Act 5', d=['เหลือเพียงภัยที่ยิ่งใหญ่ที่สุด แต่ละตัวเฝ้ารางวัลในตำนาน']),
 'pumpkinhead': dict(t='Lord Pumpkinhead', s='บอส: Lord Pumpkinhead', d=['ปราบ Lord Pumpkinhead ราชาแห่งคืนฮาโลวีน']),
 'doppelganger': dict(t='เงาของตัวเอง', s='บอส: Dark Doppelganger', d=[
  'Dark Doppelganger คือจอมเวทเงาที่ลอกเลียนแบบคุณ หาหรือคราฟต์ Summon Scroll แล้วเรียกมันออกมา', 'ชนะแล้วกดเครื่องหมายถูก']),
 'harbinger': dict(t='Harbinger เครื่องจักรวันสิ้นโลก', s='บอส: Harbinger', d=['เครื่องจักรสงครามล้างโลกจากอดีต', 'ปราบ Harbinger แล้วนำ Witherite Ingot กลับมา']),
 'leviathan': dict(t='Leviathan แห่งห้วงลึก', s='บอส: Leviathan', d=['ปราบ Leviathan ในเมืองใต้ทะเล']),
 'scylla': dict(t='Scylla ราชินีแห่งพายุ', s='บอส: Scylla', d=['ปราบ Scylla']),
 'ender_dragon': dict(t='Ender Dragon', s='บอส: Ender Dragon', d=['หา stronghold (YUNG\'s Better Strongholds) แล้วปราบ Ender Dragon']),
 'ender_guardian': dict(t='ผู้พิทักษ์แห่ง End', s='บอส: Ender Guardian', d=['ปราบ Ender Guardian แล้วนำ Void Core กลับมา']),
 'obsidilith': dict(t='Obsidilith', s='บอสไม่บังคับ: Obsidilith', d=['เสาออบซิเดียนที่มีชีวิตบนเกาะรอบนอกของ End ปราบมันแล้วเก็บ Obsidian Heart']),
 'slayer': dict(t='ผู้สังหารอสูรทั้งปวง', s='จบเส้นเรื่องหลัก', d=['ปราบบอสสุดท้ายทุกตัว ตำนานของคุณจะถูกเล่าขานตลอดไป']),
 # ---------------- Kingdom 1 ----------------
 'supply': dict(t='ค่ายเสบียง', s='เริ่มอาณาจักร', d=[
  'สายอาณาจักรไม่บังคับ: คราฟต์ Supply Camp (บนบก) หรือ Supply Ship (บนน้ำ) แล้ววางเพื่อเริ่มอาณานิคม',
  'อาณานิคมเป็นฐานที่ปลอดภัย มีทหารยาม อาหาร และอุปกรณ์ระหว่างที่คุณออกผจญภัย']),
 'townhall': dict(t='ศาลากลาง', s='หัวใจของอาณาจักร', d=['หัวใจของอาณาจักร วางแล้วตั้งชื่ออาณานิคม']),
 'builder': dict(t='ช่างก่อสร้างคนแรก', s='Builder\'s Hut', d=['สร้าง Builder\'s Hut แล้วให้ช่างสร้างศาลากลาง']),
 'food': dict(t='เลี้ยงปากท้องประชาชน', s='ชาวนาและร้านอาหาร', d=['ชาวนา (Farmer) และร้านอาหาร (Cook)']),
 'wood': dict(t='ไม้และหิน', s='คนตัดไม้และคนขุดแร่', d=['คนตัดไม้ (Lumberjack) และคนขุดแร่ (Miner)']),
 'guard': dict(t='ทหารยาม', s='Guard Tower', d=['กลางคืนอันตราย สร้าง Guard Tower อย่างน้อย 1 หลัง']),
 'warehouse': dict(t='คลังกลาง', s='Warehouse และ Courier', d=['Warehouse และ Courier ทำให้อาณาจักรเดินได้เอง']),
 # ---------------- Kingdom 2 ----------------
 'alloy': dict(t='Andesite Alloy', s='วัสดุพื้นฐานของ Create', d=['วัสดุพื้นฐานของทุกอย่างใน Create']),
 'wheel': dict(t='พลังจากสายน้ำ', s='พลังหมุนแรก', d=['กังหันน้ำหรือกังหันลมคือพลังหมุนแรกของคุณ']),
 'press': dict(t='Mechanical Press', s='ทำแผ่นเหล็ก', d=['ใช้ทำแผ่นเหล็ก (iron sheet)']),
 'mixer': dict(t='Mixer', s='เครื่องผสม', d=['Mixer + Basin ผสมสูตรได้สารพัด รวมถึง Arcane Essence สำหรับเวทของคุณ']),
 'millstone': dict(t='Millstone', s='โม่หิน', d=['บดแร่และพืช']),
 'belt': dict(t='สายพาน', s='ระบบขนส่งแรก', d=['ระบบขนส่งของชิ้นแรกของคุณ']),
 'blaze': dict(t='Blaze Burner', s='ให้ความร้อน', d=['ให้ความร้อนกับ Basin']),
 'stonemason': dict(t='ช่างหินและเครื่องจักร', s='Stonemason และ Sawmill', d=['Stonemason และ Sawmill']),
 'cogs_done': dict(t='คลังเฟือง', s='จบยุคเฟือง', d=['สะสมเฟืองไว้สำหรับโรงงานแรก']),
 # ---------------- Kingdom 3 ----------------
 'brass': dict(t='ทองเหลือง', s='Copper + Zinc', d=['ผสม Copper + Zinc ใน Mixer ที่มีความร้อน']),
 'precision': dict(t='Precision Mechanism', s='Sequenced Assembly แรก', d=['Sequenced Assembly ครั้งแรกของคุณ']),
 'tube': dict(t='Electron Tube', s='ชิ้นส่วนเครื่องทองเหลือง', d=['ใช้ในเครื่องจักรทองเหลืองหลายชนิด']),
 'essence': dict(t='Arcane Essence', s='เวทจากเครื่องจักร', d=['ในอาณาจักรนี้ เวทมนตร์ผลิตด้วยเครื่องจักร!',
  'Heated Mixing: Lapis + Amethyst Shard + Experience Nugget = Arcane Essence x2']),
 'ink': dict(t='หมึกเวท', s='Arcane Ink', d=['Mixing: Ink Sac + Arcane Essence + น้ำ 250mB']),
 'inscription': dict(t='Inscription Table', s='โต๊ะจารึกเวท', d=['ใช้จารึกเวทลงสมุดเวท']),
 'spellbook': dict(t='สมุดเวทเล่มแรก', s='จอมเวทประจำราชสำนัก', d=['จอมเวทประจำราชสำนักคนแรกของอาณาจักรถือกำเนิด']),
 'university': dict(t='มหาวิทยาลัย', s='University และ Blacksmith', d=['งานวิจัยปลดล็อกอาคารขั้นสูง: University และ Blacksmith']),
 # ---------------- Kingdom 4 ----------------
 'steam': dict(t='พลังไอน้ำ', s='Steam Engine', d=['โรงงานใหญ่ต้องใช้ไอน้ำ']),
 'crafter': dict(t='คราฟต์ด้วยเครื่องจักร', s='Mechanical Crafter', d=['Mechanical Crafter สำหรับสูตรขนาดใหญ่']),
 'rail': dict(t='ทางรถไฟ', s='รางและสถานี', d=['เชื่อมเมืองและเหมืองด้วยรถไฟ']),
 'train': dict(t='รถไฟขบวนแรก', s='วิ่งระหว่าง 2 สถานี', d=['ประกอบรถไฟด้วย Controls แล้ววิ่งระหว่าง 2 สถานี จากนั้นกดเครื่องหมายถูก']),
 'smeltery': dict(t='โรงหลอมของอาณาจักร', s='Smeltery', d=['ให้ประชาชนหลอมแร่ให้คุณ']),
 'coin': dict(t='เงินตราของอาณาจักร', s='Numismatics', d=['ตั้งระบบเงินตราด้วย Create: Numismatics']),
 'tavern': dict(t='โรงเตี๊ยม', s='Tavern', d=['ดึงดูดผู้คนใหม่ ๆ เข้าสู่อาณาจักร']),
 # ---------------- Kingdom 5 ----------------
 'sky_intro': dict(t='บินไปทำไม?', s='เริ่มสายเรือเหาะ', d=['เรือเหาะพาคุณ ของที่ปล้นมา และปืนใหญ่ไปถึงรังบอสและรังมังกรไกล ๆ',
  'เปิด JEI แล้วดูหมวด Create Aeronautics / Simulated']),
 'first_balloon': dict(t='บอลลูนลูกแรก', s='ลอยได้จริง', d=['สร้างบอลลูนหรือเรือเหาะลำเล็กที่ลอยได้จริง แล้วกดเครื่องหมายถูก', 'ฝึกในโลก Creative ก่อนได้']),
 'propulsion': dict(t='ใบพัดและการบังคับ', s='บินไปกลับ 500 บล็อก', d=['ติดใบพัดหรือเครื่องยนต์และที่บังคับ บินไปกลับ 500 บล็อก แล้วกดเครื่องหมายถูก']),
 'waystone': dict(t='ท่าเรือเหาะ', s='Waystone ที่ท่า', d=['Waystone ที่ท่าเรือของคุณ (ติดบนเรือได้ด้วย Waystones: Sable)']),
 'jetpack': dict(t='Jetpack', s='Backtank สู่ Jetpack', d=['ทำ Backtank แล้วอัปเกรดเป็น Jetpack (Create Jetpack)']),
 'cannon': dict(t='ปืนใหญ่ประจำเรือ', s='Create Big Cannons', d=['ติดปืนใหญ่ของ Create Big Cannons บนเรือเหาะ แล้วกดเครื่องหมายถูก']),
 'barracks': dict(t='กองทัพอากาศแห่งอาณาจักร', s='Barracks', d=['Barracks ฝึกกองกำลังพร้อมรบ']),
 # ---------------- Kingdom 6 ----------------
 'generator': dict(t='กระแสไฟแรก', s='ผลิตไฟฟ้า', d=['Create: New Age หรือ Crafts & Additions: เปลี่ยนแรงหมุนเป็นไฟฟ้า']),
 'wire': dict(t='เดินสายไฟในเมือง', s='สายไฟและขั้วต่อ', d=['เดินสายไฟระหว่างโรงงาน']),
 'motor': dict(t='มอเตอร์ไฟฟ้า', s='Electric Motor', d=['ไม่ต้องพึ่งกังหันน้ำอีกต่อไป']),
 'oil': dict(t='น้ำมันดิบ', s='Pumpjack', d=['หาแหล่งน้ำมันด้วย Oil Scanner แล้วตั้ง Pumpjack']),
 'diesel': dict(t='เครื่องยนต์ดีเซล', s='กลั่นน้ำมัน', d=['กลั่นน้ำมันเป็นดีเซล']),
 'magnet': dict(t='แม่เหล็กไฟฟ้า', s='Layered Magnet', d=['ชิ้นส่วนของเครื่องกำเนิดไฟฟ้าขั้นสูง']),
 'reactor': dict(t='พลังงานนิวเคลียร์ (ไม่บังคับ)', s='เตาปฏิกรณ์ New Age', d=['สร้างเตาปฏิกรณ์ของ New Age เพื่อพลังงานมหาศาล']),
 'university2': dict(t='มหาวิทยาลัยเต็มรูปแบบ', s='University ระดับ 3', d=['อัปเกรด University เป็นระดับ 3 แล้วกดเครื่องหมายถูก']),
 'electric_done': dict(t='อาณาจักรสว่างไสว', s='จบยุคไฟฟ้า', d=['ทุกเขตของอาณาจักรมีไฟฟ้าใช้ พร้อมแล้วกดเครื่องหมายถูก']),
 # ---------------- Kingdom 7 ----------------
 'space_intro': dict(t='ฝันถึงดวงดาว', s='เริ่มสายอวกาศ', d=['ปลายทางของสายเทคโนโลยี: สร้างจรวดด้วย Create แล้วเดินทางไปดวงจันทร์และดาวอังคาร',
  'เริ่มจาก Rocket Engineer Table เพื่อออกแบบเครื่องยนต์']),
 'oxygen': dict(t='ออกซิเจนเหลว', s='Air Liquefier', d=['Air Liquefier เปลี่ยนอากาศเป็นออกซิเจนเหลว เก็บใน Fluid Tank ของ Create แล้วกดเครื่องหมายถูก']),
 'fuel': dict(t='เชื้อเพลิงจรวด', s='ไฮโดรเจนเหลว', d=['Mechanical Electrolyzer ผลิตไฮโดรเจนเหลว (ต้องใช้ไฟฟ้า ดูบทไฟฟ้าและน้ำมัน) เก็บในถังแล้วกดเครื่องหมายถูก']),
 'engine': dict(t='เครื่องยนต์จรวด', s='ออกแบบเครื่องยนต์', d=['ออกแบบและประกอบเครื่องยนต์จรวด']),
 'suit': dict(t='ชุดอวกาศ', s='ชุดและถังออกซิเจน', d=['ชุดอวกาศและถังออกซิเจนสะพายหลัง']),
 'rocket': dict(t='จรวดลำแรก', s='Rocket Controls', d=['ประกอบจรวดด้วย Rocket Controls เครื่องยนต์ และถังเชื้อเพลิง']),
 'orbit': dict(t='วงโคจรโลก', s='ขึ้นสู่วงโคจร', d=['ส่งจรวดขึ้นสู่วงโคจรโลก']),
 'moon': dict(t='ก้าวแรกบนดวงจันทร์', s='ลงจอดบนดวงจันทร์', d=['ลงจอดบนดวงจันทร์แล้วเก็บดินดวงจันทร์กลับมา']),
 'moon_base': dict(t='ฐานบนดวงจันทร์', s='Oxygen Sealer', d=['สร้างฐานที่มีอากาศหายใจได้ (Oxygen Sealer) แล้วกดเครื่องหมายถูก']),
 'advanced_suit': dict(t='ชุดอวกาศขั้นสูง', s='สำหรับดาวที่โหดกว่า', d=['สำหรับดาวที่สภาพโหดกว่า']),
 'mars': dict(t='ดาวอังคาร', s='เดินทางสู่ดาวอังคาร', d=['เดินทางไปดาวอังคาร']),
 'kingdom_end': dict(t='อาณาจักรแห่งดวงดาว', s='จบสายอาณาจักร', d=[
  'ปักธงอาณาจักรบนดาวอังคาร: วาง Colony Banner และ Waystone ที่ฐานบนดาวอังคาร แล้วกดเครื่องหมายถูก', '',
  'จากค่ายเสบียงสู่ดวงดาว: คุณคือผู้ปกครองอาณาจักรมังกรเหล็ก!']),
 # ---------------- Bounty / Market intros ----------------
 'bounty_intro': dict(t='กระดานค่าหัว', s='เควสทำซ้ำได้ ได้เหรียญ', d=[
  'ทุกเควสในบทนี้จ่ายเป็น &6เหรียญ&r (Create: Numismatics) บอสก็ดรอปเหรียญ และมอนสเตอร์ธรรมดาบางครั้งก็ดรอป',
  'ใช้เหรียญในบท &6ตลาด&r 8 Spur = 1 Bevel, 2 Bevel = 1 Sprocket, 4 Sprocket = 1 Cog, 8 Cog = 1 Crown, 8 Crown = 1 Sun แลกขึ้นลงได้ในโต๊ะคราฟต์',
  'ค่าหัวด้านล่างทำซ้ำได้เรื่อย ๆ ค่าหัวใหม่จะเปิดเมื่อคุณจบแต่ละ Act ของเส้นเรื่องหลัก']),
 'market_intro': dict(t='ตลาด', s='ใช้เหรียญซื้อของ', d=[
  'แต่ละเควสในบทนี้คือสินค้าหนึ่งชิ้น ส่งเหรียญ (กด Submit) แล้วรับของ',
  'จ่ายด้วยเหรียญชนิดที่แสดงเท่านั้น แลกเหรียญในโต๊ะคราฟต์ได้: 8 Spur = 1 Bevel, 2 Bevel = 1 Sprocket, 4 Sprocket = 1 Cog, 8 Cog = 1 Crown']),

 # ---------------- Races and Factions ----------------
 'kobold': dict(t='พ่อค้าใต้พิภพ', s='ค้าขายกับ Kobold', d=['Kobold อาศัยในถ้ำใต้ป่า ชอบ Amethyst Shard และยินดีค้าขาย', 'หา Kobold Den แล้วค้าขายกับพวกมัน จากนั้นกดเครื่องหมายถูก']),
 'guards': dict(t='พันธมิตรหมู่บ้าน', s='Guard Villagers', d=['หมู่บ้านมีทหารยามคุ้มกัน (Guard Villagers) ช่วยป้องกันหมู่บ้านจากการบุกหนึ่งครั้ง แล้วกดเครื่องหมายถูก']),
 'illager_scout': dict(t='เงาของจักรวรรดิ Illager', s='ล่า Marauder 5 ตัว', d=['Illager (Illager Invasion) คือศัตรูหลักบนบก มีทั้ง Firecaller, Necromancer และ Sorcerer', 'ปราบ Marauder 5 ตัว']),
 'recruits': dict(t='กองทัพแห่งอาณาจักร', s='จ้างทหารคนแรก', d=['Villager Recruits: จ้างทหารด้วยมรกต ตั้งกองทัพ และยึดดินแดน', 'ทำ Recruit Block แล้วจ้างทหารอย่างน้อย 1 คน']),
 'invoker': dict(t='จอมเวท Illager', s='บอส: Invoker', d=['ปราบ Invoker ผู้นำจอมเวท Illager']),
 'starfolk': dict(t='ความลับของชาวดารา', s='ปิดตำนาน', d=['ตำนานเล่าว่ามังกรร่วงลงมาจากดวงดาว และ Dragonsteel คือโลหะจากอุกกาบาต', 'เมื่อคุณพิชิตมังกรแล้ว ความจริงอยู่ใกล้แค่เอื้อม กดเครื่องหมายถูกเพื่อปิดตำนาน']),
 # ---------------- Armory, Magic and Companions ----------------
 'maid': dict(t='เมดคนแรก', s='Touhou Little Maid', d=['Touhou Little Maid: เก็บ Power Point แล้วใช้ Hakurei Gohei กับแท่นบูชา (ดู JEI) เพื่อเรียกเมด', 'เมดทำไร่ เก็บของ และต่อสู้แทนคุณได้']),
 'maid_backpack': dict(t='กระเป๋าเมด', s='ให้เมดถือของได้มากขึ้น', d=['ให้กระเป๋ากับเมดเพื่อให้เธอถือของได้มากขึ้น']),
 'knight_steel': dict(t='เหล็กกล้าอัศวิน', s='Epic Knights', d=['Epic Knights: หลอม Steel Ingot เพื่อทำอาวุธและชุดเกราะยุคกลาง']),
 'bastard_sword': dict(t='ดาบสองมือ', s='Steel Bastard Sword', d=['คราฟต์ Steel Bastard Sword (Better Combat ให้ท่ากวาดกว้างโดนหลายเป้า)']),
 'knight_armor': dict(t='ชุดอัศวิน', s='Armet และ Knight Chestplate', d=['สวมหมวก Armet และ Knight Chestplate']),
 'katana': dict(t='คาตานะ', s='Simply Swords', d=['Simply Swords: คราฟต์ Iron Katana']),
 'glaive': dict(t='ง้าวเพชร', s='Diamond Glaive', d=['คราฟต์ Diamond Glaive อาวุธระยะเอื้อมยาว']),
 'runic': dict(t='อาวุธรูน', s='Runic Katana', d=['อาวุธรูนพบในหีบดันเจี้ยน หา Runic Katana']),
 'flintlock': dict(t='ปืนคาบศิลา', s='Create: Gunsmithing', d=['Create: Gunsmithing: ทำ Flintlock ด้วยเครื่องจักร Create']),
 'revolver': dict(t='ปืนลูกโม่ทองเหลือง', s='Revolver', d=['ทำปืนลูกโม่ (Revolver)']),
 'gatling': dict(t='ปืนกล Gatling', s='อาวุธหนักยุคไอน้ำ', d=['อาวุธหนักแห่งยุคไอน้ำ']),
 'hazen_steel': dict(t='คู่มือของ Hazen', s='Hazen \'n Stuff', d=['Hazen \'n Stuff เพิ่มชุดเกราะเวทและอุปกรณ์ใหม่ เริ่มจาก Hazen\'s Steel Ingot']),
 'zenalite': dict(t='Zenalite แห่งดวงดาว', s='โลหะเวทชั้นสูง', d=['โลหะเวทชั้นสูง']),
 'cosmic_orb': dict(t='Starkissed Zenalite', s='Zenalite ต้องแสงดาว', d=['Zenalite ที่ต้องแสงดาว เข้ากับยุคอวกาศพอดี']),
 'ignis_book': dict(t='สมุดเวท Ignis', s='Cataclysm: Spellbooks', d=['Cataclysm: Spellbooks: สมุดเวทที่ดึงพลังจาก Ignis']),
 'technomancy': dict(t='Technomancy Rune', s='เวทผสานเครื่องจักร', d=['เวทมนตร์ผสานเครื่องจักร หัวใจของธีมแฟนตาซีไซไฟ']),
 'east_magic': dict(t='เวทแห่งตะวันออก', s='ISS: Magic From The East', d=['ISS: Magic From The East เพิ่มสำนักเวทและคาถาแบบตะวันออก เรียนคาถาจากสำนักนี้ 1 บท แล้วกดเครื่องหมายถูก']),
 # ---------------- Bloodline of the Night ----------------
 'night_intro': dict(t='สายเลือดแห่งรัตติกาล', s='เลือกแวมไพร์หรือนักล่า', d=[
  'ในโลกนี้แวมไพร์ทุกตัวคือแวมไพร์ของ Vampirism: เกิดเป็นแวมไพร์ด้วยการเลือกเผ่า Vampire หรือติดคำสาปทีหลัง',
  'นักล่าก็เช่นกัน: เลือกเผ่า Vampire Hunter เพื่อเริ่มเป็นนักล่าของ Vampirism หรือสาบานตนทีหลัง',
  'เลือก &lหนึ่ง&r ในสองสาย: ท่องราตรีในฐานะแวมไพร์ หรือล่าพวกมันในฐานะนักล่าแวมไพร์',
  'แวมไพร์ดื่มเลือดแทนการกิน ไหม้ในแดด และได้สกิลแรง ๆ แพ็กนี้ทำให้แวมไพร์ไม่กระหายน้ำ ไม่มีอุณหภูมิร่างกาย และไม่เสียสตามินา (Survive)',
  '&cเมื่อทำเควสแรกของสายหนึ่งแล้ว อีกสายจะถูกล็อก&r']),
 'v_curse': dict(t='คำสาปโลหิต', s='กลายเป็นแวมไพร์', d=[
  'เลือกเผ่า Vampire ไว้แล้ว? คุณเป็นแวมไพร์อยู่แล้ว กดเครื่องหมายถูกได้เลย',
  'ไม่อย่างนั้นให้แวมไพร์กัด (ออกกลางคืนและใน Vampire Forest) หรือใช้เข็ม Sanguinare',
  'เมื่อผล Sanguinare Vampiris หมด คุณจะกลายเป็นแวมไพร์ แล้วกดเครื่องหมายถูก']),
 'v_blood': dict(t='รสแรก', s='ดื่มเลือด', d=['แถบความหิวกลายเป็นแถบเลือด กัดสัตว์หรือชาวบ้าน (ปุ่มเริ่มต้น: V) เพื่อดื่ม', 'เติม Blood Bottle (ดื่มจากสิ่งมีชีวิตตอนถือขวดแก้ว หรือใช้ Blood Grinder)']),
 'v_coffin': dict(t='นอนกลางวัน', s='โลงศพ', d=['แวมไพร์นอนเตียงไม่ได้ คราฟต์โลงศพ (Coffin) แล้วนอนผ่านกลางวันให้พ้นแดด']),
 'v_fang': dict(t='เขี้ยวของพวกพ้อง', s='Vampire Fang', d=['เก็บ Vampire Fang จากแวมไพร์ตัวอื่น']),
 'v_altar': dict(t='แท่นบูชาแรงบันดาลใจ', s='Altar of Inspiration', d=['เลื่อนเลเวลด้วย Altar of Inspiration: เติมเลือดแล้วใช้ตอนกลางคืน']),
 'v_infusion': dict(t='แท่นบูชาผสาน', s='Altar of Infusion', d=['เลเวลสูงขึ้นต้องใช้ Altar of Infusion, Pure Blood และโครงสร้างพิธี (ดู Vampire Book)']),
 'v_baron': dict(t='บารอนแวมไพร์', s='บอส: Vampire Baron', d=['Vampire Baron ครอง Vampire Forest และดรอป Pure Blood ปราบหนึ่งตัว']),
 'v_lord': dict(t='เจ้าแห่งรัตติกาล', s='จบสายแวมไพร์', d=['ไปถึงเลเวลแวมไพร์สูงสุดแล้วรับตำแหน่ง Lord แรก (lord task ของ Vampirism) จากนั้นกดเครื่องหมายถูก']),
 'h_oath': dict(t='คำสาบานนักล่า', s='กลายเป็นนักล่า', d=[
  'เลือกเผ่า Vampire Hunter ไว้แล้ว? คุณเป็นนักล่าอยู่แล้ว กดเครื่องหมายถูกได้เลย',
  'ไม่อย่างนั้นให้เป็นนักล่าแวมไพร์: คุยกับ Hunter Trainer ในค่ายนักล่า หรือใช้เข็ม Garlic',
  'เป็นทั้งแวมไพร์และนักล่าพร้อมกันไม่ได้ เป็นนักล่าแล้วกดเครื่องหมายถูก']),
 'h_garlic': dict(t='เก็บกระเทียม', s='Garlic', d=['กระเทียมทำร้ายแวมไพร์ ปลูกหรือหากระเทียม']),
 'h_table': dict(t='โต๊ะนักล่า', s='Hunter Table', d=['คราฟต์ Hunter Table เพื่อเลื่อนเลเวลนักล่า']),
 'h_stake': dict(t='หลักไม้', s='Wooden Stake', d=['หลักไม้ฆ่าแวมไพร์ที่อ่อนแรงได้ในทีเดียว']),
 'h_crossbow': dict(t='หน้าไม้นักล่า', s='Basic Crossbow', d=['คราฟต์ Basic Crossbow (Hunter Weapon Table)']),
 'h_slay': dict(t='ยามราตรี', s='ล่าแวมไพร์ 10 ตัว', d=['สังหารแวมไพร์ 10 ตัว']),
 'h_baron': dict(t='ผู้สังหารบารอน', s='บอส: Vampire Baron', d=['ตามล่าและปราบ Vampire Baron']),
 'h_lord': dict(t='นักล่าระดับปรมาจารย์', s='จบสายนักล่า', d=['ไปถึงเลเวลนักล่าสูงสุดแล้วรับตำแหน่ง Lord แรก (lord task ของ Vampirism) จากนั้นกดเครื่องหมายถูก']),
 # ---------------- Kingdoms of the Realm ----------------
 'realm_intro': dict(t='อาณาจักรแห่งแผ่นดิน', s='อาณาจักร NPC สี่แห่ง', d=[
  'มีสี่อาณาจักรครองบางส่วนของโลกอยู่แล้ว: Aldria (มนุษย์), Dwarven Federation, Night Dynasty และ Illager Horde',
  'พิมพ์ /kingdoms list เพื่อดูว่าแต่ละแห่งอยู่ไกลแค่ไหนและไปทางไหน แล้วเหยียบเข้าไปในดินแดนของอาณาจักรใดก็ได้', '',
  'กดปุ่ม backslash (\\) หรือคลิกด้านล่างเพื่อเปิดหน้าจอบริหาร: อาณาจักรของตระกูลคุณและอาณานิคม MineColonies', MANAGE_LINK]),
 'realm_aldria': dict(t='Aldria', s='อาณาจักรมนุษย์', d=['เยือนอาณาจักร Aldria (มนุษย์ ไร่นา)']),
 'realm_dwarves': dict(t='ใต้ขุนเขา', s='Dwarven Federation', d=['เยือน Dwarven Federation (นักขุดและช่างตีเหล็ก หิวตลอดเวลา)']),
 'realm_night': dict(t='ราชสำนักราตรี', s='Night Dynasty', d=['เยือน Night Dynasty (แวมไพร์ แวมไพร์กับนักล่าจะได้รับการต้อนรับต่างกันมาก)']),
 'realm_horde': dict(t='บุกค่าย Horde', s='Illager Horde', d=['หาค่ายของ Illager Horde มันไม่รับพลเมืองและปล้นเพื่อนบ้าน: ไปพร้อมอาวุธ']),
 'realm_citizen': dict(t='สาบานตน', s='เป็นพลเมือง', d=[
  'เพิ่มชื่อเสียงกับอาณาจักรหนึ่งให้ถึง 50 (ค้าขายกับพ่อค้า ช่วยเหลือ) แล้วสาบานตนที่บอร์ดประกาศข้างศาลากลาง',
  'พลเมืองจ่ายภาษี 8 spur ต่อวันที่เล่น และได้ราคายุติธรรม ไม่มีใครเตือน: เช็กยอดค้างและจ่ายที่บอร์ดประกาศ (ศาลากลางหรือชายเมือง)']),
 'realm_helper': dict(t='เพื่อนยามยาก', s='ช่วยอาณาจักรขาดแคลน', d=[
  'อาณาจักรอาจขาดอาหารหรือวัสดุ ส่งของที่ต้องการที่บอร์ดประกาศ หรือขายให้พ่อค้า ระหว่างที่เหตุการณ์ยังอยู่',
  'เหตุการณ์ที่กำลังเกิดติดอยู่บนบอร์ดประกาศ /kingdoms events แสดงทั้งหมด']),
 'realm_taxes': dict(t='พลเมืองตัวอย่าง', s='จ่ายภาษีครบ 7 วัน', d=['จ่ายภาษีครบ 7 วัน']),
 'realm_noble': dict(t='สายเลือดขุนนาง', s='เลื่อนเป็นขุนนาง', d=[
  'มีชื่อเสียง 800, แต้มรับใช้ 5 (ช่วยเหตุการณ์) และไม่ค้างภาษี แล้วยื่นคำร้องที่บอร์ดประกาศของศาลากลาง',
  'ขุนนางจ่ายภาษีครึ่งเดียว ได้ราคาถูกลง 15% และเบี้ยเลี้ยงรายวันจากคลังหลวง']),
 'realm_envoy': dict(t='ราชทูต', s='ส่งจดหมายข้ามอาณาจักร', d=[
  'รับจดหมายผนึกจากบอร์ดประกาศศาลากลาง ไปส่งที่บอร์ดประกาศของอีกอาณาจักร (วันละครั้ง)',
  'ทั้งสองอาณาจักรชอบคุณมากขึ้น และชอบกันเองมากขึ้นนิดหน่อย']),
 'realm_escort': dict(t='ถนนปลอดภัย', s='คุ้มกันกองคาราวาน', d=[
  'อาณาจักรที่เป็นมิตรกันส่งกองคาราวาน (ล่อบรรทุกของและทหาร) ไปตามถนนระหว่างเมือง',
  'เดินไปด้วยจนถึงปลายทาง ถ้าปล้นแทน จะเสียชื่อเสียง 150 กับเจ้าของ (เป็นศัตรูทันที) และ 30 กับพันธมิตรของเขา']),
 'realm_defend': dict(t='ตั้งรับ', s='ต้านการบุก', d=[
  'อาณาจักรที่เป็นศัตรูกันบุกปล้นกัน เมื่อแตรสงครามดังในเมืองที่คุณอยู่ ให้สู้ไล่ผู้บุก',
  'Illager Horde ยังบุกอาณานิคมผู้เล่นใกล้ค่ายของมัน ไม่เกิน 13 วันครั้ง และเฉพาะตอนมีคนอยู่ใกล้']),
 'realm_war': dict(t='สู่ชัยชนะ', s='ร่วมรบในสงคราม', d=[
  'เมื่ออาณาจักรของคุณอยู่ในสงคราม ลงชื่อเป็นทหารเกณฑ์ที่บอร์ดประกาศ แล้วเข้าดินแดนศัตรูเพื่อรบเคียงข้างทหาร',
  'ถ้าอาณาจักรของคุณชนะ ทหารเกณฑ์จะได้ค่าจ้าง']),
 'realm_conquer': dict(t='ผู้ชิงบัลลังก์', s='ยึดเมือง', d=[
  'ศัตรูของอาณาจักรที่ไปถึงใจกลางเมืองจะเริ่มการล้อม: ปราบทหาร 15 นาย แล้วยึดใจกลางเมืองไว้ 60 วินาที',
  'ผู้พิชิตปกครองเมือง: ตั้งภาษีและรับส่วนแบ่งรายได้ที่บอร์ดศาลากลางหรือในหน้าจอบริหาร การกบฏ การแพ้สงคราม หรือหายไปสองสัปดาห์ จะจบการปกครอง',
  'ฝ่าย (faction) ของ Recruits คือตระกูลของคุณ: สมาชิกทุกคนใช้ชื่อเสียงและการปกครองร่วมกับคุณ', MANAGE_LINK]),
}

# Act 5: the three elemental dragons (keys <el>_slay/_loot/_forge/_steel, built in a loop in gen_quests.py)
for _el, _th, _where in (('fire', 'ไฟ', 'ทะเลทรายและทุ่งหญ้าร้อน'), ('ice', 'น้ำแข็ง', 'ดินแดนหิมะ'), ('lightning', 'สายฟ้า', 'badlands และ savanna')):
    QUESTS[_el + '_slay'] = dict(t='ล่ามังกร%s' % _th, s='บอส: มังกร%s' % _th, d=[
        'มังกร%sมักทำรังใน%s' % (_th, _where), 'เวทของ Iron\'s Spells ชุดเกราะดี ๆ และธนูแรง ๆ ช่วยได้มาก'])
    QUESTS[_el + '_loot'] = dict(t='เลือดและเกล็ดมังกร%s' % _th, s='วัตถุดิบมังกร', d=['ใช้ทำ Rune ธาตุ (Mixer) และสูตรพิเศษอื่น ๆ'])
    QUESTS[_el + '_forge'] = dict(t='Dragonforge %s' % _th, s='เตาหลอมมังกร', d=['Dragonforge ใช้ไฟของมังกรที่คุณเลี้ยงเอง'])
    QUESTS[_el + '_steel'] = dict(t='Dragonsteel %s' % _th, s='โลหะที่แข็งที่สุด', d=['โลหะที่แข็งแกร่งที่สุดในแผ่นดิน'])

# Town Hall gates (th2..th5), bounties and market goods follow a pattern: translate them from the English quest
BUY_TH = {
 'bread': 'ขนมปัง x16', 'torches': 'คบเพลิง x64', 'arrows': 'ลูกธนู x64', 'name_tag': 'ป้ายชื่อ', 'saddle': 'อานม้า',
 'golden_apple': 'Golden Apple', 'ender_pearls': 'Ender Pearl x4', 'xp_bottles': 'ขวดประสบการณ์ x16', 'arcane_essence': 'Arcane Essence x8',
 'natures_compass': 'Nature\'s Compass', 'explorers_compass': 'Explorer\'s Compass', 'diamonds': 'เพชร x2', 'waystone': 'Waystone',
 'upgrade_orb': 'Upgrade Orb', 'orb_of_origin': 'Orb of Origin (เปลี่ยนเผ่า)', 'netherite_template': 'Netherite Upgrade Template',
 'totem': 'Totem of Undying', 'enchanted_apple': 'Enchanted Golden Apple',
}
BOUNTY_TH = {  # key: (title, first line)
 'zombies': ('ค่าหัว: ซอมบี้', 'ฆ่าซอมบี้ 20 ตัว'), 'skeletons': ('ค่าหัว: โครงกระดูก', 'ฆ่าโครงกระดูก 20 ตัว'),
 'spiders': ('ค่าหัว: แมงมุม', 'ฆ่าแมงมุม 15 ตัว'), 'creepers': ('ค่าหัว: ครีปเปอร์', 'ฆ่าครีปเปอร์ 10 ตัว'),
 'chaos': ('ค่าหัว: ราตรีแห่งความโกลาหล', 'ฆ่า Decaying Zombie 15 ตัว (Born in Chaos)'),
 'flesh': ('ส่งของ: เนื้อเน่า', 'ส่งเนื้อเน่า 64 ชิ้น'), 'bones': ('ส่งของ: กระดูก', 'ส่งกระดูก 32 ชิ้น'),
 'gunpowder': ('ส่งของ: ดินปืน', 'ส่งดินปืน 16 ชิ้น'), 'pillagers': ('ค่าหัว: Pillager', 'ฆ่า Pillager 15 ตัว'),
 'marauders': ('ค่าหัว: Marauder', 'ฆ่า Marauder 10 ตัว (Illager Invasion)'), 'endermen': ('ค่าหัว: เอนเดอร์แมน', 'ฆ่าเอนเดอร์แมน 8 ตัว'),
 'ghouls': ('ค่าหัว: Ghoul', 'ฆ่า Ghoul 20 ตัว (The Graveyard)'), 'witches': ('ค่าหัว: แม่มด', 'ฆ่าแม่มด 5 ตัว'),
 'blazes': ('ค่าหัว: Blaze', 'ฆ่า Blaze 10 ตัว'), 'wither_skeletons': ('ค่าหัว: Wither Skeleton', 'ฆ่า Wither Skeleton 10 ตัว'),
 'ghasts': ('ค่าหัว: Ghast', 'ฆ่า Ghast 5 ตัว'), 'shulkers': ('ค่าหัว: Shulker', 'ฆ่า Shulker 5 ตัว'),
}

def auto(q):
    """Thai text for pattern quests (Town Hall gates, bounties, market goods), or None."""
    import re
    k = q['key']
    m = re.match(r'th(\d)$', k)
    if m:
        return dict(t='ศาลากลางระดับ %s' % m.group(1), s='ศาลากลาง', d=[
            'อัปเกรดศาลากลางเป็นระดับ %s แล้วกดเครื่องหมายถูก' % m.group(1),
            'ศาลากลางที่ใหญ่ขึ้นทำให้อาคารอื่นทุกหลังอัปเกรดได้สูงขึ้น'])
    if k.startswith('bounty_') and k[7:] in BOUNTY_TH:
        title, line = BOUNTY_TH[k[7:]]
        return dict(t=title, s='ทำซ้ำได้', d=[line, '&7ทำซ้ำได้: ส่งกี่ครั้งก็ได้&r'])
    if k.startswith('buy_') and k[4:] in BUY_TH:
        m = re.match(r'Price: (\d+) (\w+?)s?$', q['desc'][0])
        return dict(t=BUY_TH[k[4:]], s='ราคา %s %s' % (m.group(1), m.group(2)), d=[
            'ราคา: %s %s' % (m.group(1), m.group(2)), '&7ซื้อซ้ำได้: ซื้อกี่ครั้งก็ได้&r'])
    return None
