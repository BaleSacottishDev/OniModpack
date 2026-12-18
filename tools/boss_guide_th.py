"""Thai boss guide pages (same keys as GUIDE / ACT_GUIDE in boss_guide.py), used by tools/gen_quests.py."""
import boss_guide as BG

H = lambda t: '&6&l' + t + '&r'
FIND, START, FIGHT, BRING = H('อยู่ที่: '), H('เริ่ม: '), H('วิธีสู้: '), H('เตรียม: ')
NOTE = '&7'

GUIDE = {
 # ---------------- Act 1 ----------------
 'bonescaller': [
  FIND + 'Born in Chaos: รออยู่บนยอดหอคอยมืด มอนสเตอร์ของ Born in Chaos ออกบ่อยขึ้นในคืนมืดด้วย',
  FIGHT + 'มันเรียกโครงกระดูกออกมา ฆ่าตัวที่เรียกมาใกล้ตัวก่อน แล้วพุ่งเข้าหา Bonescaller',
  BRING + 'ชุดเหล็ก โล่ ธนู และอาหาร'],
 'mutant': [
  FIND + 'Mutant Zombie เกิดแทนซอมบี้ปกติบางส่วนตอนกลางคืน เดินเล่นในที่โล่งตอนกลางคืน',
  FIGHT + 'มันทุบพื้น: กระโดดหรือถอยเมื่อมันยกแขน',
  '&cมันลุกขึ้นใหม่หลัง "ตาย"!&r จุดไฟเผาร่าง (Flint and Steel) ตอนมันนอนอยู่เพื่อจบให้สนิท',
  BRING + 'Flint and Steel, โล่, ดาบที่มี Smite ช่วยได้ (ซอมบี้เป็นอันเดด)'],
 'wroughtnaut': [
  FIND + 'ห้องเหล็กลับใต้ดินลึก Explorer\'s Compass: ค้น "wrought"',
  FIGHT + '&cโดนดาเมจจากด้านหลังเท่านั้น&r ตอนมันเพิ่งเหวี่ยงขวานเสร็จ ล่อให้มันเหวี่ยง หลบไปด้านข้าง วิ่งอ้อมไปด้านหลังแล้วฟัน',
  'ใจเย็นสำคัญกว่าอุปกรณ์: อย่าแลกดาเมจกับมันจากด้านหน้า',
  BRING + 'ชุดอะไรก็ได้ อาวุธที่ตีเร็ว รางวัล: Wrought Axe และ Wrought Helm ที่ไม่มีวันพัง'],
 # ---------------- Act 2 ----------------
 'umvuthana': [
  FIND + 'Umvuthana Grove ใน savanna Explorer\'s Compass: ค้น "umvuthana"',
  'ฆ่านักรบสวมหน้ากากเพื่อเอาหน้ากาก หรือสวมหน้ากากเพื่อให้ชนเผ่ามองว่าคุณเป็นพวกเดียวกัน'],
 'umvuthi': [
  FIND + 'บนบัลลังก์กลาง Umvuthana Grove',
  FIGHT + 'เคลียร์นักรบของเขาก่อน หลบออกจากจุดแสงแดดบนพื้น (Sunstrike) เมื่อเขาชาร์จแสงใหญ่ (Supernova) ให้วิ่งหนีไกล ๆ',
  BRING + 'ยา Fire Resistance, ธนู, ชุดเหล็กหรือเพชร'],
 'yeti': [
  FIND + 'Yeti Hideout ของ Bosses\'Rise ใน Snowy Plains Explorer\'s Compass: ค้น "yeti"',
  START + 'มันถูกแช่แข็งอยู่ในน้ำแข็ง: ทุบบล็อก Ice ธรรมดาที่อยู่ใกล้มัน มันใช้เวลาราว 10 วินาทีกว่าจะหลุดออกมา',
  FIGHT + '250 HP เป็นบอส Bosses\'Rise ที่ง่ายตัวหนึ่ง บอสไม่ฟื้นเลือดถ้าเราออกไป ถอยแล้วกลับมาได้',
  BRING + 'ชุดเหล็กหรือเพชร อาหาร'],
 'frostmaw': [
  FIND + 'biome หิมะ: อสูรสีขาวตัวใหญ่ มักหลับอยู่ข้าง Ice Crystal Explorer\'s Compass: ค้น "frostmaw"',
  FIGHT + 'ฝึกหลบการพุ่งชนและลมหายใจน้ำแข็งก่อน แล้วตีหลังมันพุ่งเสร็จ อย่ายืนหน้ามัน',
  BRING + 'โล่ ธนู ชุดเพชร รางวัล: Ice Crystal'],
 'lich': [
  NOTE + 'ไม่บังคับ (ไม่ต้องใช้จบ Act)&r',
  FIND + 'Lich Tower บนพื้นผิว biome หนาว &aโยน Soul Star (รางวัลเควส "พ้นถนนออกไป")&r มันจะลอยไปทางหอคอยที่ใกล้สุด และไม่แตก',
  START + 'จุดแท่นบูชาบนยอดหอด้วย Soul Star 4 อัน',
  FIGHT + 'มันอยู่ห่าง 15-30 บล็อกและปาดาวหางระเบิด ใช้ธนูและเคลื่อนที่ตลอด',
  BRING + 'ธนู + ลูกธนูเยอะ ๆ, ยา Fire Resistance'],
 'sandworm': [
  FIND + 'Sandworm Nest ของ Bosses\'Rise ในทะเลทราย Explorer\'s Compass: ค้น "sandworm"',
  START + 'จะมองไม่เห็นมัน: มันวนอยู่ใต้ทรายและโผล่ขึ้นมาหลังคำราม',
  FIGHT + '200 HP เคลื่อนที่ตลอดเมื่อทรายสั่น และตีตอนมันอยู่เหนือพื้น',
  BRING + 'ชุดเพชร ยารักษา golden apple'],
 'corrupted_champion': [
  NOTE + 'ไม่บังคับ และเตรียมนาน&r',
  FIND + 'Lich Prison เกาะลอยเหนือมหาสมุทร (Explorer\'s Compass: ค้น "lich")',
  START + 'รวม Ominous Bone Staff Fragment 3 ชิ้นจากซากปรักหักพังของ Graveyard, เติม Vial of Blood (ถือ Bone Dagger + ขวดแก้วมือรอง) แล้วตอนกลางคืนวางชิ้นส่วนหน้าแท่นบูชาและเทเลือดลงไป',
  FIGHT + 'เมื่อความมืดปกคลุม (ช่วงล่า) ให้หนีห่างจากมันแล้วรอ',
  BRING + 'ชุดเพชร ยารักษา ธนู'],
 'pirates': [
  FIND + 'Kraken Ship ของ Bosses\'Rise ในมหาสมุทรลึก Explorer\'s Compass: ค้น "kraken"',
  START + 'เดินเข้าใกล้ spawner หน้าเรือในระยะ 32 บล็อก: Pirate Captain และโจรสลัด 2 คนจะโผล่ ฆ่าครบ 3 คนจะเรียก Kraken',
  BRING + 'เรือ บล็อกไว้ทำแท่นยืน'],
 'kraken': [
  FIND + 'เรือ Kraken Ship ลำเดิม ทันทีหลังโจรสลัด 3 คนตาย',
  FIGHT + '500 HP บอสที่ยากสุดของ Act นี้: สู้จากดาดฟ้าเรือ ไม่ใช่ในน้ำ โจมตีระยะไกลปลอดภัยที่สุด',
  BRING + 'ยา Water Breathing ธนูหรือหน้าไม้กับลูกเยอะ ๆ ชุดเพชร golden apple'],
 'cornelia': [
  NOTE + 'ไม่บังคับ&r',
  FIND + 'Ice Maze ของ Aquamirae (มหาสมุทรเยือกแข็ง) Explorer\'s Compass: ค้น "ice_maze"',
  START + 'หา Shell Horn จาก Frozen Pirate Ship ในเขาวงกต แล้วเป่าในเขาวงกตใกล้น้ำเปิด',
  FIGHT + '&cระยะประชิดเท่านั้น&r: ธนูและตรีศูลไม่ได้ผล ดาบธรรมดาทำดาเมจแค่ 20% (ใช้ดาบของ Aquamirae) Smite ได้ผล เมื่อเลือดต่ำกว่า 20 นางจะฟื้นเลือด: ปา Splash Potion of Weakness',
  BRING + 'โล่ golden apple ยา Splash Potion of Weakness'],
 'maze_mother': [
  NOTE + 'ไม่บังคับ และต้องดวง&r',
  FIND + 'นางอาจโผล่มากับ Anglerfish ตอนว่ายผ่าน Ice Maze ไม่มีไอเทมเรียก: สำรวจเขาวงกตเยอะ ๆ เพื่อเพิ่มโอกาส',
  FIGHT + 'สร้างแท่นหินเล็ก ๆ (นางทุบน้ำแข็งได้) ตีตอนนางโผล่ขึ้นจากน้ำ',
  BRING + 'ยา Water Breathing, golden apple'],
 'dino_raptor': [
  FIGHT + 'พวกมันล่าเป็นฝูง: สู้ในทางเดินแคบให้มาถึงตัวทีละตัว'],
 # ---------------- Act 3 ----------------
 'dwarf_city': [
  FIND + 'เมืองคนแคระซ่อนอยู่ลึกใต้ดิน ถ้าเห็นกำแพงหิน Mosstone แปลว่าใกล้แล้ว',
  '&cอย่าตีคนแคระเด็ดขาด&r ทั้งเมืองจะเป็นศัตรู ค้าขายและทำเควสของพวกเขาเพื่อเก็บชื่อเสียง'],
 'skeleton_king': [
  FIND + 'หมู่บ้านคนแคระร้าง (อันเดด) ลึกใต้ดิน',
  FIGHT + 'เขาเรียกทหารโครงกระดูกและแข็งแกร่งขึ้นหลังเรียก: ฆ่าทหารให้ไว กระโดดข้ามหรือถอยหนีคลื่นกระแทกพื้น',
  BRING + 'ชุด Mythril หรือเพชร อาวุธที่มี Smite'],
 'undergarden': [
  START + 'ประตู: กรอบ Stone Bricks (แบบประตู Nether) จุดด้วย Catalyst (ดูสูตร Catalyst ใน JEI)'],
 'forgotten_guardian': [
  FIND + 'ใน Catacombs ของ Undergarden Explorer\'s Compass (ใช้ที่นั่นได้): ค้น "catacombs"',
  FIGHT + 'ช้าแต่ตีแรง: ตีแล้วถอย อย่ายืนนิ่งหน้ามัน',
  BRING + 'ชุดเพชรหรือ Mythril ยารักษา'],
 'warden': [
  FIND + 'Ancient City ใน Deep Dark (Explorer\'s Compass: ค้น "ancient_city")',
  FIGHT + 'ย่อตัวเดินเพื่อไม่ให้มันตื่น ระยะใกล้มันแรงมาก: อยู่ห่าง ๆ แล้วยิงธนู Sonic Boom ทะลุกำแพงและโล่ จึงต้องเคลื่อนไปด้านข้างให้พ้นแนวยิง',
  'มันดรอป Heart of the Deep ซึ่งต้องใช้เปิด Otherside',
  BRING + 'ธนู Power ลูกธนูเยอะ ๆ บล็อก ชุดเพชรขึ้นไป'],
 'otherside': [
  START + 'ใช้ Heart of the Deep (จาก Warden) กับกรอบ Reinforced Deepslate กลาง Ancient City'],
 'stalker': [
  FIND + 'ใน Otherside: Stalker พุ่งออกมาจากแจกันโบราณปลอม ทุบแจกันในวิหารแล้วเตรียมตัวให้พร้อม',
  FIGHT + 'มันล่าด้วยเสียง: สู้ในที่แคบแล้วตีต่อเนื่อง อย่าวิ่งไปมาทำเสียงดัง',
  BRING + 'ชุดเพชร ยารักษา อาวุธประชิดแรง ๆ'],
 'void_blossom': [
  FIND + 'โพรงลึกในชั้น deepslate &aปลูก Void Lily (รางวัลเควส "ลงสู่เบื้องลึก")&r ละอองเกสรจะลอยไปทางโพรง ปลูกใหม่เพื่อดูทิศอีกครั้ง',
  FIGHT + 'มันไม่ขยับ: ยิงธนูจากระยะไกล หนามของมันทะลุโล่ จึงต้องเคลื่อนที่ตลอด',
  BRING + 'ธนู + ลูกธนู ยา Night Vision อาหาร'],
 'ancient_remnant': [
  NOTE + 'ไม่บังคับ และยากระดับท้ายเกม (450 HP): เก็บไว้ทีหลัง&r',
  FIND + 'Cursed Pyramid ในทะเลทราย ฝังอยู่ครึ่งหนึ่ง &aโยน Eye of Desert (รางวัลเควส "ลงสู่เบื้องลึก")&r มันลอยไปทางพีระมิดและไม่หาย',
  START + 'ใช้แปรงปัด Suspicious Sand ข้างในเพื่อหา Necklace of the Desert แล้วยื่นให้ Remnant ที่หลับอยู่',
  FIGHT + 'เมื่อเกจโกรธเต็ม มันจะมึน: จังหวะนั้นยิงธนู',
  BRING + 'ชุด Netherite หรือ Mythril ธนู แปรง ยารักษา'],
 'maledictus': [
  NOTE + 'ไม่บังคับใน Act นี้ (420 HP ท้ายเกม) อยู่ในเส้นของ Act 5 จะทำตอนนั้นก็ได้&r',
  FIND + 'Frosted Prison ใน Snowy Plains &aโยน Eye of Curse (รางวัลเควส "ลงสู่เบื้องลึก")&r',
  START + 'Aptrgangr ในคุกดรอป Strange Key ที่เปิดประตูผนึกชั้นล่าง Cursed Tombstone ข้างหลังจะเรียกเขาออกมา',
  FIGHT + 'ทุกครั้งที่เขาตีโดน เขาจะแรงขึ้น ให้เน้นหลบมากกว่าแลกดาเมจ',
  BRING + 'ชุดระดับ Netherite โล่ golden apple'],
 # ---------------- Act 4 ----------------
 'aether': [
  START + 'ประตู: กรอบ Glowstone (แบบประตู Nether) ในโลกปกติ แล้วเทน้ำจากถังน้ำลงไป'],
 'slider': [
  FIND + 'Bronze Dungeon ซ่อนอยู่ในเนินเขาของ Aether',
  FIGHT + '&cทำดาเมจได้ด้วยอีเต้อเท่านั้น&r หลบตอนมันพุ่ง แล้วตีตอนมันหยุดนิ่ง ต้องอยู่ในห้อง',
  BRING + 'อีเต้อดี ๆ (Zanite หรือเพชร) ชุดของ Aether'],
 'valkyrie_queen': [
  FIND + 'Silver Dungeon บนเกาะเมฆขนาดใหญ่ใน Aether',
  START + 'ฆ่า Valkyrie ในดันเจี้ยนให้ได้ Victory Medal 10 อัน แล้วคุยกับราชินี',
  FIGHT + 'ตีประชิดแรงมาก: ชุด Zanite เต็มชุดขึ้นไปและยารักษา',
  BRING + 'ชุด Zanite หรือเพชร ยารักษา ดาบแรง ๆ'],
 'sun_spirit': [
  FIND + 'Gold Dungeon บนเกาะลอย (ตามเส้นทาง loot ของ Silver Key)',
  FIGHT + '&cตีธรรมดาไม่เข้า&r ตี Ice Crystal ของมันกลับไปใส่มัน มันจะแข็งไม่กี่วินาที แล้วรีบตี การแข็งแต่ละครั้งจะเกิด Fire Minion',
  BRING + 'ยา Fire Resistance ชุด Gravitite หรือ Zanite'],
 'eye_storm': [
  NOTE + 'ไม่บังคับ&r',
  FIND + 'Brass Dungeon ของ Deep Aether ในเขต Storm Cloud ของ Aether',
  FIGHT + 'พายุบินได้ที่ประกอบจากหลายท่อน ลมแรงจะผลักเรา: สู้บนพื้นแข็งแล้วตีที่ดวงตา',
  BRING + 'ยา Slow Falling หรือ Feather Falling ธนู'],
 'netherite_monstrosity': [
  FIND + 'Soul Forge (blackstone) ใน Nether &aโยน Eye of Monstrous (รางวัลเควส "สองโลก")&r',
  START + 'มันหลับในโพรงลาวาและตื่นเมื่อเราเข้าใกล้',
  FIGHT + '600 HP มันฟื้นเลือดด้วยการดูดลาวารอบตัว: ล่อมันออกห่างลาวา เลือดน้อยแล้วจะคลั่ง',
  BRING + 'ยา Fire Resistance (เยอะ ๆ) ชุดเพชรหรือ Netherite'],
 'helvar': [
  FIND + 'Underworld Arena ของ Bosses\'Rise ใน Nether Wastes หรือ Soul Sand Valley Explorer\'s Compass (ใช้ใน Nether ได้): ค้น "underworld"',
  START + 'เดินเข้าลาน: คัตซีนจะเริ่มและเคลียร์มอนตัวอื่น เหลือแค่เรากับเขา',
  BRING + 'ชุด Netherite หรือเพชร ยา Fire Resistance ยารักษา'],
 'ashlord': [
  FIND + 'Dragon Tower ของ Bosses\'Rise ในโลกปกติ (plains, jungle, swamp, savanna, windswept hills) Explorer\'s Compass: ค้น "dragon_tower"',
  START + 'ปีนหอคอย (มีทหารเฝ้าระหว่างทาง) แล้วเข้าใกล้ spawner บนยอด &cจะมีกำแพงปิดขังเรา&r เตรียมของให้พร้อมก่อนขึ้นยอด',
  FIGHT + '250 HP เกราะ 15 โจมตีด้วยไฟ: ต้องมี Fire Resistance',
  BRING + 'ยา Fire Resistance golden apple ธนู ชุดดี ๆ'],
 'gauntlet': [
  FIND + 'ลานผนึกลึกใน Nether (Y 15-40) มักอยู่ใต้ทะเลลาวา ขุดเข้าไปแถว Y 20',
  START + 'ทุบ Ancient Carved Blackstone บนเสากลางลาน',
  FIGHT + '&cโดนดาเมจแค่ดวงตาบนฝ่ามือ&r ซึ่งจะปิดตอนมันต่อย มันฟื้นเลือดเต็มในไม่ถึงนาที อย่าออกจากการต่อสู้กลางคัน',
  BRING + 'ชุดดี ๆ ยา Fire Resistance ธนูไว้ยิงตา'],
 'ignis': [
  FIND + 'Burning Arena ใน Nether Wastes &aโยน Eye of Flame (รางวัลเควส "สองโลก")&r',
  FIGHT + 'โล่ของเขากันการโจมตีด้านหน้า: &aตีลูกไฟสีฟ้า Abyss Fireball สะท้อนกลับใส่เขา 3 ครั้ง&r (ฟันด้วยดาบ) เพื่อทำลายโล่ การโจมตีของเขาเผาเกราะ อย่ายืนแลกดาเมจ',
  BRING + 'ยา Fire Resistance โล่ ชุด Netherite golden apple'],
 'wither': [
  NOTE + 'ไม่บังคับใน Act นี้ แต่ Harbinger ใน Act 5 ต้องใช้ Nether Star เพื่อตื่น จึงคุ้มที่จะทำ&r',
  FIGHT + 'เรียกมันใต้ดินในอุโมงค์แคบเพื่อไม่ให้บินไปมา Smite ได้ผลดี',
  BRING + 'นมแก้ผล Wither ดาบ Smite V ยารักษา'],
 'wildfire': [
  NOTE + 'ไม่บังคับ และค่อนข้างง่าย&r',
  FIND + 'ใน Nether ภายใน Bastion Remnant',
  FIGHT + 'ทุบโล่ Blaze ที่หมุนรอบตัวก่อน แล้วค่อยตี Wildfire',
  BRING + 'ยา Fire Resistance ก้อนหิมะหรือธนู'],
 # ---------------- Act 5 ----------------
 'fire_slay': [
  FIND + 'มังกรไฟทำรังในทะเลทรายและทุ่งหญ้าร้อน: มองหาพื้นไหม้และกองทอง Nature\'s Compass ช่วยหา biome',
  FIGHT + 'มังกรเด็ก (ตัวเล็ก stage 1-2) ง่ายกว่ามาก สู้จากที่กำบังแล้วยิงตอนมันลงพื้น',
  BRING + 'ยา Fire Resistance ธนู/หน้าไม้ อุปกรณ์ Dragonbone หรือ Netherite'],
 'ice_slay': [
  FIND + 'มังกรน้ำแข็งทำรังในดินแดนหิมะ บนธารน้ำแข็งและ ice spike',
  FIGHT + 'ลมหายใจของมันแช่แข็งเราให้ขยับไม่ได้: หลบหลังบล็อกให้พ้นแนวสายตา อาวุธ Dragonbone ไฟทำดาเมจเพิ่ม',
  BRING + 'ธนู อาหารอุ่น ๆ (Survive) ชุดดี ๆ'],
 'lightning_slay': [
  FIND + 'มังกรสายฟ้าทำรังใน badlands และ savanna',
  FIGHT + 'เคลื่อนที่ตลอดและหลบให้พ้นแนวสายตาตอนมันพ่น',
  BRING + 'ธนู golden apple ชุดดี ๆ'],
 # ---------------- Act 6 ----------------
 'pumpkinhead': [
  START + 'วาง Infernal Evil Pumpkin แล้วคลิกขวาด้วย Transmuting Elixir (ดูสูตรทั้งสองใน JEI) &cอย่าทุบฟักทอง&r เพราะจะเรียก Sir Pumpkinhead ที่อ่อนกว่ามาแทน',
  FIGHT + 'เฟส 1: การโจมตีของเขาติดไฟและน้ำดับไม่ได้ (Fire Resistance) เฟส 2: ฆ่าม้าของเขาก่อน เฟส 3: ตีหัวที่ลอยอยู่ มันวาร์ปและทิ้งระเบิดฟักทอง',
  BRING + 'ยา Fire Resistance โล่ พื้นที่โล่งเรียบ'],
 'doppelganger': [
  START + 'ดู Summon Scroll ใน JEI (กด R ที่ไอเทม) ว่าได้มายังไง แล้วเรียกบอส',
  FIGHT + 'มันลอกรูปลักษณ์ อุปกรณ์ และอาวุธของคุณ แล้วร่ายเวทและเรียกลูกสมุน ถ้าผลักมันตกโลก มันจะวาร์ปกลับมา',
  BRING + 'อุปกรณ์ที่ดีที่สุด (มันลอกไปอยู่ดี) ยามานา ยารักษา'],
 'harbinger': [
  FIND + 'Ancient Factory ใต้ดิน (ราว Y -30) &aโยน Eye of Mech (รางวัลเควส "การล่าครั้งสุดท้าย")&r เข้าทางด้านข้าง',
  START + '&cต้องใช้ Nether Star ปลุกมัน&r (ฆ่า Wither ก่อน)',
  FIGHT + 'เลือดต่ำกว่าครึ่ง ธนูจะใช้ไม่ได้: เปลี่ยนเป็นประชิด EMP ทำให้มันมึนและทำลาย Watcher ของมัน',
  BRING + 'Nether Star ชุด Netherite อาวุธประชิดแรง ๆ'],
 'leviathan': [
  FIND + 'Sunken City บนพื้นมหาสมุทรลึก &aโยน Eye of Abyss (รางวัลเควส "การล่าครั้งสุดท้าย")&r',
  START + 'วาง Abyssal Sacrifice บน Altar of Abyss ในลานที่น้ำท่วม',
  FIGHT + 'มันโดนดาเมจเฉพาะในน้ำ Blessed Amethyst Crab Meat กันผล Abyssal Burn และ Fear ของมัน',
  BRING + 'ยา Water Breathing (หรือ Conduit) Depth Strider ตรีศูลหรืออาวุธประชิด'],
 'scylla': [
  FIND + 'Acropolis ลอยสูงเหนือมหาสมุทรอุ่น &aโยน Eye of Storm (รางวัลเควส "การล่าครั้งสุดท้าย")&r',
  START + 'เคลียร์ทหารเฝ้า แล้วคลิกขวาที่นางกลางวิหาร',
  FIGHT + 'สายฟ้าของนางไม่สนโล่และเกราะ (Protection ยังช่วย) เคลื่อนที่ตลอด',
  BRING + 'ชุด Protection IV ยา Slow Falling golden apple'],
 'ender_dragon': [
  FIND + 'stronghold (YUNG\'s Better Strongholds): โยน Eye of Ender หรือค้น "stronghold" ใน Explorer\'s Compass',
  FIGHT + 'ยิง End Crystal บนเสาก่อน แล้วตีมังกรตอนมันลงเกาะบนประตู',
  BRING + 'ธนู บล็อก ยา Slow Falling ฟักทองไว้สวมกันเอนเดอร์แมน'],
 'ender_guardian': [
  FIND + 'Ruined Citadel บนเกาะรอบนอกของ End (หลังปราบมังกร) &aโยน Eye of Void (รางวัลเควส "การล่าครั้งสุดท้าย")&r',
  START + 'เดินเข้าใกล้ Altar of Void ชั้นล่างของป้อม ฆ่า Ender Golem 3 ตัวก่อนเพื่อเอา Void Core',
  FIGHT + 'ลูกธนูเด้งออกจนกว่าหมวกของมันจะแตกตอนเลือดครึ่ง เฟส 2 มันทุบพื้น: พกยา Slow Falling',
  BRING + 'ชุด Netherite ยา Slow Falling อาวุธประชิด แล้วตามด้วยธนู'],
 'obsidilith': [
  NOTE + 'ไม่บังคับ อยู่ใน End ซึ่งเปิดหลัง Act 4&r',
  FIND + 'ยอดแหลมสูงทำจาก End Stone Brick บนเกาะรอบนอกของ End มี Elytra จะหาเร็วขึ้นมาก',
  FIGHT + 'ทำดาเมจไม่ได้ตราบที่ Obsidian Rune ยังตั้งอยู่: ทุบรูนก่อน การโจมตีพื้นของมันทะลุโล่',
  BRING + 'ชุดระดับ Netherite ยา Slow Falling บล็อก'],
}
ACT_GUIDE = {
 'welcome': [
  H('คู่มือบอส'), '',
  'เควสบอสทุกข้อมี &eคู่มือบอส&r อยู่หน้าที่สอง: บอสอยู่ที่ไหน เริ่มสู้ยังไง ต้องระวังอะไร และควรเตรียมอะไรไป กดลูกศรด้านล่างเพื่อพลิกหน้า',
  '', H('วิธีหาบอส'),
  '&aExplorer\'s Compass&r (ได้จากรางวัลด้านล่าง): เปิดแล้วพิมพ์ชื่อโครงสร้างในช่องค้นหา เช่น "yeti" หรือ "sandworm" เข็มจะชี้ไปที่อันใกล้ที่สุด',
  '&aNature\'s Compass&r (ได้จากรางวัลด้านล่าง): หา biome ใช้หารังมังกรได้ดี',
  'เควสเปิดของแต่ละ Act ยังให้ไอเทมชี้ทางด้วย (Cataclysm Eye, Soul Star, Void Lily) โยน Eye แบบเดียวกับ Eye of Ender แล้วมันจะลอยไปทางบอส และไม่หายไป',
  '', H('เคล็ดลับทั่วไป'),
  'บอสหลายตัวไม่ฟื้นเลือดเมื่อเราเดินหนี ถอยไปรักษาตัวแล้วกลับมาสู้ต่อได้ คู่มือจะเตือนไว้ถ้าบอสตัวไหนฟื้นเลือด',
  'บอสที่ไม่บังคับมีเขียนไว้ในคู่มือ ถ้าสู้ยากเกินไปข้ามไปก่อน แล้วค่อยกลับมาตอนอุปกรณ์ดีขึ้น'],
 'hunt_start': [
  H('ลำดับของ Act 1'),
  '1. Supreme Bonescaller  2. Mutant Zombie (พก Flint and Steel ไปด้วย)  3. Ferrous Wroughtnaut  ตัวถัดไปเปิดเมื่อปราบตัวก่อนหน้าได้',
  H('อุปกรณ์'), 'ชุดเหล็ก + โล่ก็พอ อาวุธเหล็กกล้าของ Epic Knights เป็นอัปเกรดที่ดี'],
 'wild_intro': [
  H('Act 2: คู่มือบอส'),
  '&eต้องผ่านเพื่อจบ Act:&r Umvuthi, Frostmaw, Sandworm และ Kraken (รวมหน้ากาก Umvuthana, Skor the Yeti และโจรสลัดที่นำไปสู่บอสเหล่านี้)',
  '&7ไม่บังคับ:&r Night Lich, Corrupted Champion, Captain Cornelia, Maze Mother และไดโนเสาร์',
  '', H('ลำดับที่แนะนำ'),
  '1. Umvuthi (หลังได้หน้ากาก Umvuthana)  2. Skor the Yeti แล้วต่อด้วย Frostmaw  3. Sirok the Sandworm  4. โจรสลัด แล้วปิดท้ายด้วย Kraken (500 HP ยากสุด)  เควสเปิดตามลำดับนี้',
  '', H('อุปกรณ์'),
  'ชุดเพชร (หรือชุดอัศวินของ Epic Knights), โล่, ธนูกับลูกธนูเยอะ ๆ, golden apple, ยา Water Breathing สำหรับ Kraken',
  '', H('ไอเทมชี้ทาง'), 'รางวัล: Soul Star 4 อัน โยนหนึ่งอันเพื่อหาหอคอยของ Night Lich'],
 'depths_intro': [
  H('Act 3: คู่มือบอส'),
  '&eต้องผ่านเพื่อจบ Act:&r Skeleton Dwarf King, Forgotten Guardian, Stalker (หลัง Warden) และ Void Blossom',
  '&7ไม่บังคับ:&r Ancient Remnant และ Maledictus เป็นบอสท้ายเกมของ Cataclysm ข้ามไปก่อนได้ (Maledictus อยู่ในเส้นของ Act 5)',
  '', H('ลำดับที่แนะนำ'),
  '1. Skeleton Dwarf King  2. Forgotten Guardian  3. Void Blossom  4. Warden  5. Stalker  เควสเปิดตามลำดับนี้',
  '', H('อุปกรณ์'),
  'ชุด Mythril (จากคนแคระ) หรือชุดเพชร, ธนู, คบเพลิง, ยา Night Vision, บล็อกสำหรับก่อ',
  '', H('ไอเทมชี้ทาง'), 'รางวัล: Void Lily (ปลูกแล้วละอองเกสรจะลอยไปทาง Void Blossom), Eye of Desert และ Eye of Curse'],
 'fire_sky_intro': [
  H('Act 4: คู่มือบอส'),
  '&eต้องผ่านเพื่อจบ Act:&r Sun Spirit (หลัง Slider และ Valkyrie Queen), Ignis (หลัง Netherite Monstrosity และ Gauntlet) และ Ashlord (หลัง Helvar)',
  '&7ไม่บังคับ:&r Eye of the Storm, Wildfire และ Wither (แต่ควรฆ่า Wither สักครั้ง เพราะ Harbinger ใน Act 5 ต้องใช้ Nether Star)',
  '', H('ลำดับที่แนะนำ'),
  'เริ่มที่ Aether: Slider, Valkyrie Queen, Sun Spirit  แล้วไป Nether: Helvar, Ashlord, Netherite Monstrosity, Gauntlet, Ignis  เควสเปิดตามลำดับนี้',
  '', H('อุปกรณ์'),
  'ชุด Netherite หรือชุดของ Aether (Zanite/Gravitite), อีเต้อดี ๆ ไว้สู้ Slider, ยา Fire Resistance เยอะ ๆ, golden apple',
  '', H('ไอเทมชี้ทาง'), 'รางวัล: Eye of Flame (Ignis) และ Eye of Monstrous (Netherite Monstrosity) Explorer\'s Compass ใช้ใน Nether และ Aether ได้ด้วย'],
 'dragon_intro': [
  H('คู่มือล่ามังกร'),
  'การล่ามังกรไม่บังคับและเปิดตั้งแต่เริ่มเกม มังกรเกิดเกือบทั่วโลก พร้อมเมื่อไหร่ก็ล่าได้เลย',
  'มังกรเด็ก (stage 1-2) ง่ายกว่าตัวโตมาก มังกรธาตุที่ถูกต้องตัวไหนก็นับในเควสล่าได้',
  'Nature\'s Compass หา biome ที่ใช่: ทะเลทราย (ไฟ), ดินแดนหิมะ (น้ำแข็ง), badlands และ savanna (สายฟ้า)',
  'Dragonsteel ทำใน Dragonforge ที่ใช้ลมหายใจของมังกร (ดู JEI และ Bestiary) มังกรที่เลี้ยงเองช่วยได้มาก ขโมยไข่จากรังมาเลี้ยงตั้งแต่เนิ่น ๆ',
  '', H('อุปกรณ์'), 'ชุด Netherite หรือ Dragonbone, ธนูหรือหน้าไม้ดี ๆ, ยา Fire Resistance สำหรับมังกรไฟ, golden apple'],
 'hunt_end_intro': [
  H('Act 5: คู่มือบอส'),
  '&eบทสุดท้ายเป็นบอสเส้นเดียว:&r เควสถัดไปเปิดเมื่อปราบบอสตัวก่อนหน้าได้',
  '', H('ลำดับ'),
  '1. Lord Pumpkinhead  2. Dark Doppelganger  3. Harbinger (ต้องใช้ Nether Star)  4. Leviathan  5. Scylla  6. Maledictus  7. Ender Dragon  8. Ender Guardian',
  '&7ไม่บังคับ:&r Obsidilith บนเกาะรอบนอกของ End',
  'ถ้าเล่นบนเซิร์ฟเวอร์ ชวนเพื่อนไปด้วย บอสสุดท้ายทุกตัวง่ายขึ้นเมื่อไปสองคน',
  '', H('อุปกรณ์'),
  'ชุด Dragonsteel, Ignitium หรือ Cursium, ธนูดี ๆ, ยา Slow Falling, Water Breathing, golden apple',
  '', H('ไอเทมชี้ทาง'), 'รางวัล: Eye of Mech, Abyss, Storm และ Void แต่ละอันลอยไปหาบอส Cataclysm ของมัน'],
}

def extra(key):
    """Thai pages appended after the description, mirroring boss_guide.apply (falls back to English per page)."""
    act = ACT_GUIDE.get(key, BG.ACT_GUIDE.get(key, []))
    boss = ([H('คู่มือบอส')] + GUIDE[key]) if key in GUIDE else ([BG.H('Boss Guide')] + BG.GUIDE[key] if key in BG.GUIDE else [])
    return act + boss
