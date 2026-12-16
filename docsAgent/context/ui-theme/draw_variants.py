from PIL import Image, ImageDraw
import random, math
W,H=200,176
def px(d,x,y,c): d.point((x,y),fill=c)
def rect(d,x0,y0,x1,y1,c): d.rectangle((x0,y0,x1,y1),fill=c)
def bevel(d,x0,y0,x1,y1,base,hi,lo):
    rect(d,x0,y0,x1,y1,base); d.line((x0,y0,x1,y0),fill=hi); d.line((x0,y0,x0,y1),fill=hi)
    d.line((x0,y1,x1,y1),fill=lo); d.line((x1,y0,x1,y1),fill=lo)
def slots(d,ox,oy,cols,rows,bg,lo,hi):
    for r in range(rows):
        for c in range(cols):
            x=ox+c*18;y=oy+r*18
            rect(d,x,y,x+17,y+17,bg); d.line((x,y,x+16,y),fill=lo); d.line((x,y,x,y+16),fill=lo)
            d.line((x+1,y+17,x+17,y+17),fill=hi); d.line((x+17,y+1,x+17,y+17),fill=hi)
def banner(d,x,y,w,h,cloth,dark,trim,crest):
    rect(d,x-2,y-2,x+w+1,y,trim)  # rod
    pts=[(x,y),(x+w-1,y),(x+w-1,y+h),(x+w//2,y+h-5),(x,y+h)]
    d.polygon(pts,fill=cloth); d.line((x,y,x,y+h),fill=dark); d.line((x+w-1,y,x+w-1,y+h),fill=dark)
    d.line((x+1,y+2,x+w-2,y+2),fill=trim)
    # crest: small iron dragon head (own design: wedge head + horn + eye)
    cx=x+w//2; cy=y+h//2-2
    d.polygon([(cx-4,cy+3),(cx+4,cy-1),(cx+4,cy+2),(cx-1,cy+5)],fill=crest)
    d.line((cx+1,cy-1,cx-2,cy-5),fill=crest); d.line((cx+3,cy-1,cx+1,cy-4),fill=crest)
    px(d,cx+2,cy+1,cloth)
def title(d,x,y,txt,c):
    d.text((x,y),txt,fill=c)
def layout(d,slot_bg,slot_lo,slot_hi):
    slots(d,19,26,9,3,slot_bg,slot_lo,slot_hi)
    slots(d,19,92,9,3,slot_bg,slot_lo,slot_hi)
    slots(d,19,150,9,1,slot_bg,slot_lo,slot_hi)
random.seed(3)
# ---------- A: Iron Forge ----------
def variant_a():
    im=Image.new('RGBA',(W,H),(0,0,0,0));d=ImageDraw.Draw(im)
    IRON=(46,48,54);IRON_HI=(84,88,98);IRON_LO=(22,23,27);RIVET=(120,124,132)
    COP=(176,104,52);COP_HI=(226,156,88);COP_LO=(110,58,28)
    bevel(d,8,4,W-9,H-5,IRON,IRON_HI,IRON_LO)
    rect(d,10,6,W-11,H-7,IRON)
    for i in range(260):  # forge marks
        x=random.randint(11,W-12);y=random.randint(7,H-8);c=random.choice([(40,42,47),(52,54,60)]);px(d,x,y,c)
    for x in range(14,W-12,12):  # rivets
        for y in (8,H-9): px(d,x,y,RIVET); px(d,x+1,y+1,IRON_LO)
    # copper claw corners
    for (cx,cy,sx,sy) in [(8,4,1,1),(W-9,4,-1,1),(8,H-5,1,-1),(W-9,H-5,-1,-1)]:
        for k in range(3):
            d.line((cx+sx*(2+k*4),cy, cx+sx*(k*4),cy+sy*9),fill=COP)
            px(d,cx+sx*(k*4),cy+sy*9,COP_HI); px(d,cx+sx*(k*4),cy+sy*10,(240,230,200))
        rect(d,min(cx,cx+sx*5),min(cy,cy+sy*5),max(cx,cx+sx*5),max(cy,cy+sy*5),COP)
        px(d,cx+sx*2,cy+sy*2,COP_HI); px(d,cx+sx*4,cy+sy*4,COP_LO)
    # divider
    d.line((14,84,W-15,84),fill=IRON_LO); d.line((14,85,W-15,85),fill=IRON_HI)
    title(d,19,13,"Iron Chest",(214,190,140)); title(d,19,82-3,"",(0,0,0))
    layout(d,(28,29,33),(14,14,17),(70,73,82))
    banner(d,0,20,9,40,(122,24,28),(80,14,18),(200,160,70),(200,160,70))
    banner(d,W-9,20,9,40,(122,24,28),(80,14,18),(200,160,70),(200,160,70))
    return im
# ---------- B: Kingdom Ledger (wood + parchment, matches kingdoms board) ----------
def variant_b():
    im=Image.new('RGBA',(W,H),(0,0,0,0));d=ImageDraw.Draw(im)
    WOOD=(59,36,20);WL=(92,58,32);WE=(36,21,11);PAPER=(234,219,184);PD=(217,197,154);PE=(181,155,106)
    bevel(d,6,2,W-7,H-3,WOOD,WL,WE)
    for y in range(4,H-4,3): d.line((7,y,W-8,y),fill=random.choice([WOOD,(66,41,23),(54,33,18)]))
    bevel(d,12,8,W-13,H-9,PAPER,(245,235,211),PE)
    for i in range(300):
        x=random.randint(13,W-14);y=random.randint(9,H-10);px(d,x,y,PD)
    # iron corner brackets with red pin
    for (cx,cy,sx,sy) in [(6,2,1,1),(W-7,2,-1,1),(6,H-3,1,-1),(W-7,H-3,-1,-1)]:
        d.line((cx,cy,cx+sx*12,cy),fill=(70,72,78),width=3); d.line((cx,cy,cx,cy+sy*12),fill=(70,72,78),width=3)
        px(d,cx+sx*2,cy+sy*2,(179,36,36)); px(d,cx+sx*3,cy+sy*2,(220,70,60))
    title(d,19,13,"Kingdom Coffer",(58,42,26))
    d.line((16,85,W-17,85),fill=PE)
    layout(d,(196,176,134),(150,126,84),(246,236,212))
    banner(d,0,16,7,34,(138,46,32),(96,28,18),(190,150,80),(234,219,184))
    banner(d,W-7,16,7,34,(138,46,32),(96,28,18),(190,150,80),(234,219,184))
    return im
# ---------- C: Dragon Scale ----------
def variant_c():
    im=Image.new('RGBA',(W,H),(0,0,0,0));d=ImageDraw.Draw(im)
    SL=(32,34,42);SH=(58,62,76);SLO=(16,17,22);GOLD=(196,158,72);GH=(240,208,120);GL=(120,90,36);RED=(150,30,36)
    bevel(d,6,3,W-7,H-4,SL,SH,SLO)
    # scale border band
    for y in range(3,H-3,4):
        for x in list(range(6,14,4))+list(range(W-15,W-7,4)):
            d.arc((x,y,x+4,y+4),0,180,fill=SH)
    for x in range(6,W-7,4):
        for y in list(range(3,10,4))+list(range(H-11,H-4,4)):
            d.arc((x,y,x+4,y+4),0,180,fill=SH)
    bevel(d,14,10,W-15,H-12,(24,26,32),(44,47,58),(10,10,14))
    # gold trim lines
    d.rectangle((13,9,W-14,H-11),outline=GOLD)
    # top gem crest
    cx=W//2; d.polygon([(cx-7,3),(cx+7,3),(cx,12)],fill=GOLD); d.polygon([(cx-3,4),(cx+3,4),(cx,9)],fill=RED); px(d,cx-1,5,(230,90,90))
    # horn corners
    for (cx2,cy,sx,sy) in [(6,3,1,1),(W-7,3,-1,1),(6,H-4,1,-1),(W-7,H-4,-1,-1)]:
        d.polygon([(cx2,cy),(cx2+sx*9,cy),(cx2,cy+sy*9)],fill=GOLD)
        d.line((cx2+sx*1,cy+sy*1,cx2+sx*6,cy+sy*1),fill=GH); px(d,cx2+sx*2,cy+sy*2,RED)
    title(d,19,14,"Dragon Hoard",(230,200,130))
    d.line((16,85,W-17,85),fill=GL)
    layout(d,(18,19,24),(8,8,10),(60,64,78))
    return im
out=[]
for f,n in [(variant_a,"A"),(variant_b,"B"),(variant_c,"C")]:
    im=f(); big=im.resize((W*3,H*3),Image.NEAREST); big.save(f"/tmp/uitheme/variant_{n}.png"); out.append(big)
# contact sheet
bg=(20,18,16); sheet=Image.new('RGB',(W*3*3+80,H*3+90),bg); d=ImageDraw.Draw(sheet)
labels=["A  Iron Forge (black iron + copper claws)","B  Kingdom Ledger (wood + parchment)","C  Dragon Scale (slate + gold horns)"]
for i,im in enumerate(out):
    x=20+i*(W*3+20); sheet.paste(im,(x,60),im); d.text((x,25),labels[i],fill=(230,210,170))
sheet.save("/tmp/uitheme/variants_sheet.png")
