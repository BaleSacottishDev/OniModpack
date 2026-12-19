"""The building line (PLAN-20261218-02): one chapter per system, like a tech tree. Colony and technology are
independent, no chapter gates another, and everything is open from the start.

The old Kingdom 1-7 quests keep their keys (quest ids and progress are kept) and move into these chapters.
A chapter is a root quest plus branches; a branch is a row of quests, each needing the one before it.
Branch entries: an existing quest key (str), or a new quest
  (key, item or [(item, count), ...] or None for a checkmark, English title, Thai title or None, English line, Thai line[, xp])."""

MC = 'minecolonies:blockhut'

def hut(key, name, en_t, th_t, en, th, xp=150):
    return (key, MC + name, en_t, th_t, en, th, xp)

CHAPTERS = [
 dict(file='build_colony', title='Colony: Build a Town', th=('อาณาจักร: สร้างเมือง', 'MineColonies: จากแคมป์เสบียงสู่เมืองที่ดูแลตัวเองได้'),
      icon='minecolonies:blockhuttownhall', sub='MineColonies: from a supply camp to a town that runs itself', root='supply', branches=[
  ('Getting started', 'เริ่มต้น', ['townhall', 'builder', 'wood', 'warehouse']),
  ('Citizens', 'ชาวเมือง', [
    hut('col_house', 'citizen', 'Residence', 'บ้านพัก', 'More beds mean more citizens: build a Residence', 'เตียงมากขึ้น ชาวเมืองก็มากขึ้น: สร้าง Residence'),
    'tavern',
    hut('col_hospital', 'hospital', 'Hospital', 'โรงพยาบาล', 'A Healer cures sick and wounded citizens', 'หมอรักษาชาวเมืองที่ป่วยและบาดเจ็บ'),
    hut('col_library', 'library', 'Library', 'ห้องสมุด', 'Citizens study here to raise their Intelligence', 'ชาวเมืองมาอ่านหนังสือเพื่อเพิ่ม Intelligence'),
    hut('col_school', 'school', 'School', 'โรงเรียน', 'Children learn here and grow into better workers', 'เด็กมาเรียนที่นี่แล้วโตเป็นแรงงานที่เก่งขึ้น'),
    hut('col_graveyard', 'graveyard', 'Graveyard', 'สุสาน', 'An Undertaker buries the fallen and may bring one back', 'สัปเหร่อฝังผู้ล่วงลับ และบางครั้งชุบชีวิตกลับมาได้')]),
  ('Food', 'อาหาร', [
    'food',
    hut('col_fisher', 'fisherman', "Fisher's Hut", 'กระท่อมชาวประมง', 'Fish for the kitchen. Build it next to water', 'ปลาสำหรับครัว สร้างติดน้ำ'),
    hut('col_cowboy', 'cowboy', "Cowhand's Hut", 'คอกวัว', 'Beef, leather and milk', 'เนื้อ หนัง และนม'),
    hut('col_shepherd', 'shepherd', "Shepherd's Hut", 'คอกแกะ', 'Wool and mutton', 'ขนแกะและเนื้อแกะ'),
    hut('col_chicken', 'chickenherder', "Chicken Farmer's Hut", 'เล้าไก่', 'Eggs, feathers and chicken', 'ไข่ ขนนก และเนื้อไก่'),
    hut('col_swine', 'swineherder', "Swineherd's Hut", 'คอกหมู', 'Pork for the cook', 'เนื้อหมูให้พ่อครัว'),
    hut('col_baker', 'baker', 'Bakery', 'ร้านขนมปัง', 'Turns wheat into bread and cakes', 'เปลี่ยนข้าวสาลีเป็นขนมปังและเค้ก'),
    hut('col_bees', 'beekeeper', 'Apiary', 'รังผึ้ง', 'Honey and honeycomb', 'น้ำผึ้งและรวงผึ้ง'),
    hut('col_plantation', 'plantation', 'Plantation', 'ไร่', 'Sugar cane, cactus, bamboo and more', 'อ้อย กระบองเพชร ไผ่ และอื่น ๆ', 200)]),
  ('Materials', 'วัสดุ', [
    'stonemason',
    hut('col_crusher', 'crusher', 'Crusher', 'โรงบด', 'Crushes cobblestone into gravel, sand and clay', 'บดหินเป็นกรวด ทราย และดินเหนียว'),
    hut('col_sifter', 'sifter', "Sifter's Hut", 'โรงร่อน', 'Sifts gravel and sand for ores and seeds', 'ร่อนกรวดและทรายหาแร่และเมล็ดพืช'),
    'smeltery',
    hut('col_stonesmelt', 'stonesmeltery', 'Stone Smeltery', 'เตาเผาหิน', 'Smelts stone, bricks and glass', 'เผาหิน อิฐ และแก้ว'),
    hut('col_glass', 'glassblower', "Glassblower's Hut", 'โรงเป่าแก้ว', 'Glass and panes for your builders', 'แก้วและกระจกให้ช่างก่อสร้าง'),
    hut('col_composter', 'composter', "Composter's Hut", 'โรงปุ๋ยหมัก', 'Compost makes your farms faster', 'ปุ๋ยหมักทำให้ฟาร์มโตเร็วขึ้น')]),
  ('Crafters', 'ช่าง', [
    hut('col_fletcher', 'fletcher', "Fletcher's Hut", 'ช่างธนู', 'Bows, arrows and leather armor for your guards', 'ธนู ลูกธนู และเกราะหนังให้ทหารยาม'),
    hut('col_mechanic', 'mechanic', "Mechanic's Hut", 'ช่างกล', 'Redstone parts, rails and lanterns', 'ชิ้นส่วนเรดสโตน ราง และโคม'),
    hut('col_dyer', 'dyer', "Dyer's Hut", 'ช่างย้อม', 'Dyes and coloured blocks', 'สีย้อมและบล็อกสี'),
    hut('col_concrete', 'concretemixer', 'Concrete Mixer', 'โรงผสมคอนกรีต', 'Concrete for big builds', 'คอนกรีตสำหรับงานก่อสร้างใหญ่'),
    hut('col_florist', 'florist', "Flower Shop", 'ร้านดอกไม้', 'Grows flowers for dyes and decoration', 'ปลูกดอกไม้ไว้ทำสีและตกแต่ง')]),
  ('Knowledge', 'ความรู้', [
    'university', 'university2',
    hut('col_enchanter', 'enchanter', "Enchanter's Tower", 'หอคอยลงมนตร์', 'Gathers experience from workers and makes enchanted books', 'เก็บ XP จากคนงานและทำหนังสือลงมนตร์', 250),
    hut('col_alchemist', 'alchemist', 'Alchemist Tower', 'หอนักเล่นแร่แปรธาตุ', 'Brews potions for the colony', 'ปรุงยาให้เมือง', 250),
    hut('col_mystic', 'mysticalsite', 'Mystical Site', 'สถานที่ศักดิ์สิทธิ์', 'Raises the happiness of the whole colony', 'เพิ่มความสุขของทั้งเมือง', 250)]),
  ('Defense', 'ป้องกัน', [
    'guard', 'barracks',
    hut('col_archery', 'archery', 'Archery', 'สนามยิงธนู', 'Trains your archers', 'ฝึกพลธนูของเมือง'),
    hut('col_combat', 'combatacademy', 'Combat Academy', 'โรงฝึกรบ', 'Trains your knights', 'ฝึกอัศวินของเมือง'),
    hut('col_gate', 'gatehouse', 'Gatehouse', 'ประตูเมือง', 'A defended gate for your walls', 'ประตูป้องกันสำหรับกำแพงเมือง', 200)]),
  ('Town Hall', 'ศาลากลาง', ['th2', 'th3', 'th4', 'th5']),
 ]),
 dict(file='build_army', title='Colony: Army and Rule', th=('อาณาจักร: กองทัพและการปกครอง', 'Villager Recruits, เงินตรา และอาณาจักร NPC'),
      icon='recruits:recruit_block', sub='Villager Recruits, currency and the NPC kingdoms', root='recruits', branches=[
  ('Soldiers', 'ทหาร', [
    ('army_shield', 'recruits:recruit_shield_block', 'Shieldmen', 'พลโล่', 'A Shieldman block lets villagers become front-line soldiers', 'บล็อกพลโล่ให้ชาวบ้านมาเป็นทหารแนวหน้า'),
    ('army_bow', 'recruits:bowman_block', 'Bowmen', 'พลธนู', 'Archers hold the line from behind', 'พลธนูยิงสนับสนุนจากแนวหลัง'),
    ('army_crossbow', 'recruits:crossbowman_block', 'Crossbowmen', 'พลหน้าไม้', 'Slower shots that hit harder', 'ยิงช้ากว่าแต่แรงกว่า'),
    ('army_horse', 'recruits:horseman_block', 'Horsemen', 'ทหารม้า', 'Fast cavalry for open ground', 'ทหารม้าเร็วสำหรับที่โล่ง', 200),
    ('army_nomad', 'recruits:nomad_block', 'Nomads', 'พลธนูขี่ม้า', 'Mounted archers', 'พลธนูบนหลังม้า', 200)]),
  ('Command', 'บัญชาการ', [
    ('army_hire', None, 'Your First Squad', 'หมู่แรกของคุณ', 'Hire 5 recruits with emeralds, then press the checkmark', 'จ้างทหาร 5 นายด้วยมรกต แล้วกดเครื่องหมายถูก', 200),
    ('army_orders', None, 'Giving Orders', 'การออกคำสั่ง', 'Open the command screen and order your squad to follow you and to hold a position, then press the checkmark', 'เปิดหน้าจอสั่งการ สั่งให้หมู่ทหารตามคุณและตรึงตำแหน่ง แล้วกดเครื่องหมายถูก', 200),
    ('army_banner', 'minecraft:white_banner', 'Banner', 'ธงประจำกอง', 'Craft a banner for your company: soldiers rally around their colours', 'คราฟต์ธงประจำกอง ทหารจะรวมพลใต้ธงของตัวเอง'),
    ('army_company', None, 'A Full Company', 'กองร้อย', 'Lead 15 recruits at once, feed and pay them, then press the checkmark', 'นำทหาร 15 นายพร้อมกัน ให้อาหารและค่าจ้าง แล้วกดเครื่องหมายถูก', 400)]),
  ('Currency', 'เงินตรา', [
    'coin',
    ('army_vendor', 'numismatics:vendor', 'Vendor', 'ตู้ขายของ', 'Sell goods to other players for coins', 'ขายของให้ผู้เล่นอื่นแลกเหรียญ'),
    ('army_depositor', 'numismatics:andesite_depositor', 'Depositor', 'ตู้รับเหรียญ', 'Takes coins and gives a redstone pulse: toll gates and paid doors', 'รับเหรียญแล้วส่งสัญญาณเรดสโตน ใช้ทำด่านเก็บเงินและประตูเสียเงิน')]),
  ('Rule', 'การปกครอง', [
    ('army_realms', None, 'Among the Kingdoms', 'ท่ามกลางอาณาจักร', 'Four NPC kingdoms share this world. Open the Realms chapter to meet them, then press the checkmark', 'โลกนี้มีอาณาจักร NPC อยู่สี่แห่ง เปิดบท Realms เพื่อไปทำความรู้จัก แล้วกดเครื่องหมายถูก', 100)]),
 ]),
 dict(file='build_create', title='Technology: Create Basics', th=('เทคโนโลยี: Create พื้นฐาน', 'พลังงานหมุน เครื่องจักรแรก และการขนของ'),
      icon='create:cogwheel', sub='Rotational power, your first machines and moving items', root='alloy', branches=[
  ('Power', 'พลังงาน', [
    'wheel',
    ('cr_crank', 'create:hand_crank', 'Hand Crank', None, 'Turn it by hand to test a machine', 'หมุนด้วยมือเพื่อทดสอบเครื่องจักร', 50),
    ('cr_windmill', [('create:windmill_bearing', 1), ('create:sail_frame', 8)], 'Windmill', 'กังหันลม', 'A Windmill Bearing with sails gives steady power anywhere', 'Windmill Bearing ติดใบพัด ให้พลังงานสม่ำเสมอได้ทุกที่'),
    ('cr_gearbox', 'create:gearbox', 'Gearbox', None, 'Turns rotation around corners', 'ส่งแรงหมุนเลี้ยวมุม', 50),
    'cogs_done']),
  ('Tools', 'เครื่องมือ', [
    ('cr_wrench', 'create:wrench', 'Wrench', None, 'Rotate and pick up Create blocks', 'หมุนและเก็บบล็อกของ Create', 50),
    ('cr_goggles', 'create:goggles', "Engineer's Goggles", None, 'See speed and stress of every machine', 'เห็นความเร็วและ stress ของเครื่องจักรทุกตัว', 50),
    ('cr_glue', 'create:super_glue', 'Super Glue', None, 'Glue blocks together so they move as one', 'ทากาวให้บล็อกเคลื่อนไปด้วยกัน', 50)]),
  ('Processing', 'แปรรูป', [
    'press', 'mixer', 'blaze', 'millstone',
    ('cr_fan', 'create:encased_fan', 'Encased Fan', None, 'Bulk washing, smelting and smoking', 'ล้าง หลอม และรมควันทีละมาก ๆ'),
    ('cr_saw', 'create:mechanical_saw', 'Mechanical Saw', None, 'Cuts logs and stone, and fells trees', 'ตัดไม้ ตัดหิน และโค่นต้นไม้'),
    ('cr_drill', 'create:mechanical_drill', 'Mechanical Drill', None, 'Breaks the block in front of it', 'ขุดบล็อกที่อยู่ตรงหน้า'),
    ('cr_deployer', 'create:deployer', 'Deployer', None, 'A mechanical hand: places blocks and uses items', 'มือกล: วางบล็อกและใช้ไอเท็มแทนคุณ', 150),
    ('cr_slicer', 'sliceanddice:slicer', 'Slicer', 'เครื่องหั่น', "Slice and Dice: automates the Farmer's Delight cutting board", "Slice and Dice: ทำเขียงของ Farmer's Delight ให้อัตโนมัติ", 150)]),
  ('Moving items', 'ขนของ', [
    'belt',
    ('cr_depot', 'create:depot', 'Depot', None, 'A resting place for items between machines', 'จุดพักของระหว่างเครื่องจักร', 50),
    ('cr_funnel', [('create:andesite_funnel', 4)], 'Andesite Funnel', None, 'Puts items into and takes them out of inventories', 'ใส่ของเข้าและดึงของออกจากช่องเก็บของ'),
    ('cr_chute', [('create:chute', 4)], 'Chute', None, 'Drops items straight down', 'ปล่อยของลงแนวดิ่ง', 50),
    ('cr_tunnel', [('create:andesite_tunnel', 2)], 'Andesite Tunnel', None, 'Splits and merges belts', 'แยกและรวมสายพาน'),
    ('cr_ejector', 'create:weighted_ejector', 'Weighted Ejector', None, 'Throws items across a gap', 'ดีดของข้ามช่องว่าง')]),
  ('Contraptions', 'สิ่งประดิษฐ์เคลื่อนที่', [
    ('cr_bearing', 'create:mechanical_bearing', 'Mechanical Bearing', None, 'Spins a whole glued structure', 'หมุนสิ่งก่อสร้างที่ทากาวไว้ทั้งชิ้น'),
    ('cr_piston', 'create:mechanical_piston', 'Mechanical Piston', None, 'Pushes a structure along a line', 'ดันสิ่งก่อสร้างไปตามแนวเส้น'),
    ('cr_pulley', 'create:rope_pulley', 'Rope Pulley', None, 'Lifts and lowers: a simple elevator', 'ยกขึ้นลง: ลิฟต์อย่างง่าย'),
    ('cr_harvester', [('create:mechanical_harvester', 4)], 'Mechanical Harvester', None, 'Mount it on a contraption for an automatic farm', 'ติดบนสิ่งประดิษฐ์เพื่อทำฟาร์มอัตโนมัติ'),
    ('cr_plough', 'create:mechanical_plough', 'Mechanical Plough', None, 'Tills soil and clears the way', 'ไถดินและเคลียร์ทาง', 50)]),
  ('Fluids', 'ของเหลว', [
    ('cr_pipe', [('create:fluid_pipe', 8)], 'Fluid Pipes', None, 'Carry water, lava and more', 'ส่งน้ำ ลาวา และของเหลวอื่น'),
    ('cr_pump', 'create:mechanical_pump', 'Mechanical Pump', None, 'Pushes fluid through pipes', 'ดันของเหลวไปตามท่อ'),
    ('cr_tank', [('create:fluid_tank', 4)], 'Fluid Tank', None, 'Stores fluids. Stack them for a bigger tank', 'เก็บของเหลว ต่อกันเป็นถังใหญ่ได้'),
    ('cr_spout', 'create:spout', 'Spout', None, 'Fills bottles, buckets and recipes on a belt', 'เติมขวด ถัง และสูตรบนสายพาน'),
    ('cr_drain', 'create:item_drain', 'Item Drain', None, 'Empties buckets and bottles', 'เทของเหลวออกจากถังและขวด', 50),
    ('cr_hose', 'create:hose_pulley', 'Hose Pulley', None, 'Drains or fills a whole lake', 'สูบหรือเติมทั้งบ่อ', 150)]),
 ]),
 dict(file='build_brass', title='Technology: Brass, Steam and Rail', th=('เทคโนโลยี: ทองเหลือง ไอน้ำ และรถไฟ', 'เครื่องจักรอัจฉริยะ พัสดุ ไอน้ำ และรถไฟ'),
      icon='create:brass_ingot', sub='Smart machines, packages, steam power and trains', root='brass', branches=[
  ('Parts', 'ชิ้นส่วน', [
    'tube', 'precision', 'crafter',
    ('br_speed', 'create:rotation_speed_controller', 'Rotation Speed Controller', None, 'Set the exact speed of a machine', 'ตั้งความเร็วของเครื่องจักรได้ตามต้องการ'),
    ('br_sequenced', 'create:sequenced_gearshift', 'Sequenced Gearshift', None, 'Program a contraption: turn, wait, turn back', 'ตั้งโปรแกรมให้สิ่งประดิษฐ์: หมุน รอ แล้วหมุนกลับ')]),
  ('Smart logistics', 'ขนของอัจฉริยะ', [
    ('br_funnel', [('create:brass_funnel', 4)], 'Brass Funnel', None, 'A funnel with a filter and a stack size', 'กรวยที่ตั้งตัวกรองและจำนวนได้'),
    ('br_tunnel', [('create:brass_tunnel', 2)], 'Brass Tunnel', None, 'Sorts and balances items across belts', 'คัดแยกและกระจายของข้ามสายพาน'),
    ('br_chute', 'create:smart_chute', 'Smart Chute', None, 'A chute with a filter', 'รางที่มีตัวกรอง', 50),
    ('br_arm', 'create:mechanical_arm', 'Mechanical Arm', None, 'Moves items between any machines within reach', 'ย้ายของระหว่างเครื่องจักรในระยะแขน', 200),
    ('br_vault', [('create:item_vault', 4)], 'Item Vault', None, 'Bulk storage that can ride on a contraption', 'คลังของขนาดใหญ่ที่ติดไปกับสิ่งประดิษฐ์ได้')]),
  ('Packages', 'พัสดุ', [
    ('br_packager', 'create:packager', 'Packager', None, 'Packs items into packages and unpacks them', 'แพ็กของเป็นพัสดุและแกะพัสดุ'),
    ('br_frogport', 'create:package_frogport', 'Package Frogport', None, 'Sends packages along chain conveyors', 'ส่งพัสดุไปตามสายพานโซ่'),
    ('br_link', 'create:stock_link', 'Stock Link', None, 'Connects a storage to your logistics network', 'เชื่อมคลังเข้ากับเครือข่ายขนส่ง'),
    ('br_ticker', 'create:stock_ticker', 'Stock Ticker', None, 'Order anything in your network from one place', 'สั่งของทุกอย่างในเครือข่ายจากจุดเดียว', 200),
    ('br_requester', 'create:redstone_requester', 'Redstone Requester', None, 'Orders a set of items on a redstone pulse', 'สั่งของชุดหนึ่งเมื่อได้สัญญาณเรดสโตน'),
    ('br_gauge', 'create:factory_gauge', 'Factory Gauge', None, 'Keeps a stock level and orders crafting on its own', 'รักษาระดับสต็อกและสั่งผลิตเอง', 200)]),
  ('Steam', 'ไอน้ำ', [
    'steam',
    ('br_whistle', 'create:steam_whistle', 'Steam Whistle', None, 'Let the whole town hear your boiler', 'ให้ทั้งเมืองได้ยินเสียงหม้อไอน้ำ', 50)]),
  ('Rail', 'รถไฟ', [
    'rail', 'train',
    ('br_signal', [('create:track_signal', 2)], 'Train Signals', None, 'Keep trains from crashing into each other', 'กันรถไฟชนกัน'),
    ('br_schedule', 'create:schedule', 'Train Schedule', None, 'Give a conductor a route to run on its own', 'ให้พนักงานขับรถไฟวิ่งตามเส้นทางเอง'),
    ('br_door', 'create:train_door', 'Train Door', None, 'Doors that open at stations', 'ประตูที่เปิดเองเมื่อถึงสถานี', 50)]),
  ('Enchanting', 'ลงมนตร์', [
    ('br_grind', 'create_enchantment_industry:mechanical_grindstone', 'Mechanical Grindstone', None, 'Create: Enchantment Industry: grinds enchantments back into experience', 'Create: Enchantment Industry: บดมนตร์กลับเป็น XP'),
    ('br_printer', 'create_enchantment_industry:printer', 'Printer', None, 'Copies enchanted books with liquid experience', 'คัดลอกหนังสือลงมนตร์ด้วย XP เหลว', 200),
    ('br_enchanter', 'create_enchantment_industry:blaze_enchanter', 'Blaze Enchanter', None, 'Enchants items on a Blaze Burner', 'ลงมนตร์ไอเท็มบน Blaze Burner', 250)]),
 ]),
 dict(file='build_sky', title='Technology: Airships', th=('เทคโนโลยี: เรือเหาะ', 'Create Aeronautics: ลอยตัว ขับเคลื่อน บังคับ และลงจอด'),
      icon='aeronautics:wooden_propeller', sub='Create Aeronautics: lift, thrust, steering and landing', root='sky_intro', branches=[
  ('Lift', 'ลอยตัว', [
    ('sky_envelope', [('aeronautics:white_envelope', 16)], 'Envelope', 'ผ้าบอลลูน', 'Envelope blocks make the balloon that holds hot air', 'บล็อก Envelope ใช้ทำบอลลูนเก็บอากาศร้อน'),
    ('sky_burner', 'aeronautics:adjustable_burner', 'Adjustable Burner', None, 'Heats the air inside the envelope', 'ทำให้อากาศใน Envelope ร้อน'),
    ('sky_assembler', 'simulated:physics_assembler', 'Physics Assembler', None, 'Turns your build into a ship that really moves', 'เปลี่ยนสิ่งก่อสร้างของคุณเป็นเรือที่เคลื่อนที่ได้จริง', 200),
    'first_balloon']),
  ('Thrust', 'ขับเคลื่อน', [
    ('sky_bearing', 'aeronautics:propeller_bearing', 'Propeller Bearing', None, 'Spins a propeller you build from sails', 'หมุนใบพัดที่ต่อจากใบเรือ'),
    ('sky_prop', 'aeronautics:wooden_propeller', 'Wooden Propeller', None, 'A ready-made small propeller', 'ใบพัดสำเร็จรูปขนาดเล็ก'),
    ('sky_prop2', 'aeronautics:andesite_propeller', 'Andesite Propeller', None, 'A stronger propeller for heavier ships', 'ใบพัดที่แรงขึ้นสำหรับเรือที่หนักขึ้น', 150),
    'propulsion']),
  ('Steering', 'บังคับ', [
    ('sky_wheel', 'simulated:steering_wheel', 'Steering Wheel', None, 'Steer the ship from the helm', 'บังคับเรือจากพังงา'),
    ('sky_throttle', 'simulated:throttle_lever', 'Throttle Lever', None, 'Set how hard the engines push', 'ปรับแรงของเครื่องยนต์'),
    ('sky_nav', 'simulated:navigation_table', 'Navigation Table', None, 'Shows where the ship is heading', 'บอกว่าเรือกำลังมุ่งไปทางไหน', 150)]),
  ('Landing', 'ลงจอด', [
    ('sky_legs', 'legworks:simple_leg_mount', 'Landing Legs', 'ขาลงจอด', 'Legs that keep the ship level on rough ground', 'ขาที่ทำให้เรือตั้งตรงบนพื้นขรุขระ'),
    ('sky_dock', 'simulated:docking_connector', 'Docking Connector', None, 'Locks the ship to a dock and passes items across', 'ล็อกเรือกับท่าและส่งของข้ามได้', 150),
    'waystone']),
  ('Drive train', 'ส่งกำลัง', [
    ('sky_cardan', 'sable_kardanwelle:cardan_connector', 'Cardan Shaft', None, 'Carries rotation between parts that move against each other', 'ส่งแรงหมุนระหว่างชิ้นส่วนที่ขยับสวนกัน', 150)]),
  ('Flight gear', 'อุปกรณ์นักบิน', [
    ('sky_goggles', 'aeronautics:aviators_goggles', "Aviator's Goggles", None, 'See your altitude and speed', 'ดูความสูงและความเร็ว', 50),
    'jetpack']),
  ('Guns', 'ปืนใหญ่', [
    ('sky_mount', 'createbigcannons:cannon_mount', 'Cannon Mount', None, 'Create Big Cannons: aim a cannon you built', 'Create Big Cannons: ฐานเล็งปืนใหญ่ที่คุณสร้าง', 200),
    ('sky_shot', [('createbigcannons:solid_shot', 8)], 'Solid Shot', 'กระสุนตัน', 'The simplest cannon ammunition', 'กระสุนปืนใหญ่แบบง่ายที่สุด'),
    'cannon']),
 ]),
 dict(file='build_power', title='Technology: Electricity and Oil', th=('เทคโนโลยี: ไฟฟ้าและน้ำมัน', 'กระแสไฟ มอเตอร์ น้ำมัน และพลังงานนิวเคลียร์'),
      icon='create_new_age:basic_motor', sub='Current, motors, oil and nuclear power', root='generator', branches=[
  ('Wiring', 'เดินสาย', [
    'wire',
    ('pw_rolling', 'createaddition:rolling_mill', 'Rolling Mill', None, 'Rolls ingots into rods and wire', 'รีดแท่งโลหะเป็นแท่งกลมและลวด'),
    ('pw_battery', 'createaddition:modular_accumulator', 'Accumulator', 'แบตเตอรี่', 'Stores electricity for later', 'เก็บไฟฟ้าไว้ใช้ทีหลัง', 200),
    ('pw_tesla', 'createaddition:tesla_coil', 'Tesla Coil', None, 'Charges items and zaps whatever stands on it', 'ชาร์จไอเท็ม และช็อตสิ่งที่ยืนอยู่บนมัน', 200)]),
  ('Motors', 'มอเตอร์', [
    'motor', 'magnet',
    ('pw_coil', [('create_new_age:generator_coil', 4)], 'Generator Coils', None, 'Create: New Age: coils around spinning magnets make power', 'Create: New Age: ขดลวดรอบแม่เหล็กหมุนผลิตไฟฟ้า'),
    ('pw_energiser', 'create_new_age:basic_energiser', 'Energiser', None, 'Charges items with electricity for new recipes', 'อัดไฟฟ้าใส่ไอเท็มเพื่อสูตรใหม่', 200),
    'electric_done']),
  ('Oil', 'น้ำมัน', [
    ('pw_scanner', 'createdieselgenerators:oil_scanner', 'Oil Scanner', None, 'Shows how much oil lies under a chunk', 'บอกว่าใต้ chunk มีน้ำมันมากแค่ไหน'),
    'oil',
    ('pw_distill', 'createdieselgenerators:distillation_controller', 'Distillation Tower', 'หอกลั่น', 'Refines crude oil into diesel and gasoline', 'กลั่นน้ำมันดิบเป็นดีเซลและแก๊สโซลีน', 200),
    'diesel',
    ('pw_large', 'createdieselgenerators:large_diesel_engine', 'Large Diesel Engine', None, 'Much more power from the same fuel', 'ได้พลังงานมากขึ้นมากจากเชื้อเพลิงเท่าเดิม', 300)]),
  ('Heat and atoms', 'ความร้อนและนิวเคลียร์', [
    ('pw_solar', 'create_new_age:basic_solar_heating_plate', 'Solar Heating Plate', None, 'Free heat from the sun', 'ความร้อนฟรีจากดวงอาทิตย์'),
    ('pw_stirling', 'create_new_age:stirling_engine', 'Stirling Engine', None, 'Turns heat into rotation', 'เปลี่ยนความร้อนเป็นแรงหมุน', 200),
    'reactor']),
 ]),
 dict(file='build_space', title='Technology: Space', th=('เทคโนโลยี: อวกาศ', 'Creating Space: จรวด ดวงจันทร์ และดาวอังคาร'),
      icon='creatingspace:rocket_engine', sub='Creating Space: rockets, the Moon and Mars', keep='era8_space'),
]
MAGIC = ['essence', 'ink', 'inscription', 'spellbook']  # Iron's Spells quests of the old Kingdom 3 move to Magic and Spells


def build(old_chapters, all_chapters, Q, C, I, XP):
    """Returns the building chapters. old_chapters are the Kingdom 1-7 chapter dicts; quests found by key anywhere in all_chapters."""
    by_key, home = {}, {}
    for ch in all_chapters:
        for q in ch['quests']:
            by_key[q['key']], home[q['key']] = q, ch
    def take(key):
        q = by_key[key]
        if q in home[key]['quests']: home[key]['quests'].remove(q)
        return q
    out, used_old = [], set()
    for spec in CHAPTERS:
        ch = dict(file=spec['file'], title=spec['title'], icon=spec['icon'], sub=spec['sub'], th=spec['th'],
                  final=None, side=True, group='building', quests=[])
        if spec.get('keep'):  # the chapter keeps its quests, order and layout
            src = next(c for c in old_chapters if c['file'] == spec['keep'])
            ch['quests'] = list(src['quests'])
            used_old |= {q['key'] for q in src['quests']}
            src['quests'] = []
            out.append(ch)
            continue
        root = take(spec['root'])
        root['deps'], root['x'], root['y'], root['shape'] = [], 0, 0, 'gear'
        used_old.add(root['key'])
        ch['quests'].append(root)
        n = len(spec['branches'])
        for bi, (en_sub, th_sub, entries) in enumerate(spec['branches']):
            y, prev = (bi - (n - 1) / 2) * 1.5, root['key']
            for xi, e in enumerate(entries):
                x = 2 + xi * 1.5
                if isinstance(e, str):
                    q = take(e)
                    used_old.add(e)
                    q['deps'], q['x'], q['y'] = [prev], x, y
                else:
                    key, what, en_t, th_t, en, th = e[:6]
                    xp = e[6] if len(e) > 6 else 100
                    assert key not in by_key, key
                    tasks = [C()] if what is None else [I(i, c) for i, c in (what if isinstance(what, list) else [(what, 1)])]
                    icon = 'minecraft:writable_book' if what is None else tasks[0][1]
                    q = Q(key, en_t, icon, [en], tasks, [XP(xp)], [prev], x, y, sub=en_sub, th=dict(t=th_t or en_t, s=th_sub, d=[th]))
                    by_key[key] = q
                ch['quests'].append(q)
                prev = q['key']
        out.append(ch)
    return out, used_old
