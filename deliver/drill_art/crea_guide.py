import sys
from PIL import Image, ImageDraw, ImageFont
HALF_W,BASE,SERVICE,SINGLES,MX,MY=5.485,11.885,6.40,4.115,1.8,2.0
OUT=sys.argv[1]
def proj(half,W):
    minY=-1.2 if half else -BASE-MY-4.4
    maxY=BASE+MY+0.6
    span=2*(HALF_W+MX); k=W/span; d0=1.38*(maxY-minY); d1=d0+(maxY-minY); H=(maxY-minY)*k*0.62
    def d(y): return d0+(maxY-y)
    def sc(y): return d0/d(y)
    def at(x,y,z=0):
        u=(1/d(y)-1/d1)/(1/d0-1/d1); return (W/2+x*k*sc(y), u*H - z*k*sc(y)*1.5)
    return at, int(round(H))
try: F=ImageFont.truetype('/usr/share/fonts/dejavu-sans-fonts/DejaVuSans-Bold.ttf',34)
except Exception: F=ImageFont.load_default()
for half,name in [(False,'intero'),(True,'mezzo')]:
    W=2048; at,H=proj(half,W)
    top=0 if half else -BASE
    for kind in ['guida','linee']:
        im=Image.new('RGBA',(W,H),(128,128,128,255) if kind=='guida' else (0,0,0,0))
        dr=ImageDraw.Draw(im)
        if kind=='guida':
            # area del campo (fino a 1 m fuori dalle linee laterali, come nell'app)
            poly=[at(-HALF_W-1,top-0.8),at(HALF_W+1,top-0.8),at(HALF_W+1,BASE+1.2),at(-HALF_W-1,BASE+1.2)]
            dr.polygon(poly,fill=(170,170,170,255))
        col=(255,0,255,255); lw=4
        def ln(x1,y1,x2,y2): dr.line([at(x1,y1),at(x2,y2)],fill=col,width=lw)
        ln(-HALF_W,top,HALF_W,top); ln(-HALF_W,BASE,HALF_W,BASE)
        for x in (-HALF_W,-SINGLES,SINGLES,HALF_W): ln(x,top,x,BASE)
        for y in ([SERVICE] if half else [SERVICE,-SERVICE]): ln(-SINGLES,y,SINGLES,y)
        ln(0,0 if half else -SERVICE,0,SERVICE)
        # rete (la disegna l'app): base e altezza tratteggiate in azzurro
        netc=(0,200,255,255)
        a,b=at(-HALF_W-0.9,0),at(HALF_W+0.9,0); dr.line([a,b],fill=netc,width=3)
        a2,b2=at(-HALF_W-0.9,0,0.95),at(HALF_W+0.9,0,0.95)
        for t in range(0,40,2):
            p=lambda u:(a2[0]+(b2[0]-a2[0])*u,a2[1]+(b2[1]-a2[1])*u)
            dr.line([p(t/40),p((t+1)/40)],fill=netc,width=3)
        # pali della rete: verticali azzurri ai due lati
        for x in (-HALF_W-0.9, HALF_W+0.9):
            dr.line([at(x,0),at(x,0,1.07)],fill=netc,width=6)
        if kind=='guida':
            # croci sugli angoli del campo da doppio, per raddrizzare dopo
            for (x,y) in [(-HALF_W,top),(HALF_W,top),(-HALF_W,BASE),(HALF_W,BASE)]:
                cx,cy=at(x,y); r=22
                dr.line([(cx-r,cy),(cx+r,cy)],fill=(255,255,0,255),width=4); dr.line([(cx,cy-r),(cx,cy+r)],fill=(255,255,0,255),width=4)
        im.save(f'{OUT}/{kind}-campo-{name}.png')
        print(name,kind,W,H)
