import csv, glob, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont
HALF_W,BASE,MX,MY=5.485,11.885,1.8,2.0
S='/tmp/claude-1000/-home-stefano-SwingSense/0a93f02a-9fe6-4d9c-af17-6d8abd517b07/scratchpad/'
OV='/home/stefano/AndroidStudioProjects/Tennis-Score-Manager/TennisScoreManager/app/build/drill-images/solo-segni/'
F='/usr/share/fonts/dejavu-sans-fonts/DejaVuSans-Bold.ttf'
def proj(half,W):
    minY=-1.2 if half else -BASE-MY-4.4; maxY=BASE+MY+0.6
    span=2*(HALF_W+MX); k=W/span; d0=1.38*(maxY-minY); d1=d0+(maxY-minY); H=(maxY-minY)*k*0.62
    d=lambda y:d0+(maxY-y); sc=lambda y:d0/d(y)
    def at(x,y,z=0):
        u=(1/d(y)-1/d1)/(1/d0-1/d1); return (W/2+x*k*sc(y), u*H - z*k*sc(y)*1.5)
    return at,(lambda m,y:m*k*sc(y)),int(round(H))
def homog(src,dst):
    A=[]
    for (x,y),(u,v) in zip(src,dst):
        A+= [[x,y,1,0,0,0,-u*x,-u*y,-u],[0,0,0,x,y,1,-v*x,-v*y,-v]]
    _,_,Vt=np.linalg.svd(np.array(A)); return Vt[-1].reshape(3,3)
def warp(srcfile,Hm,half=False,pad=400):
    a=np.asarray(Image.open(srcfile).convert('RGB'))
    a=np.pad(a,((pad,pad),(pad,pad),(0,0)),mode='edge'); src=Image.fromarray(a)
    T=np.array([[1,0,pad],[0,1,pad],[0,0,1.0]]); Hp=T@Hm
    at,px,H=proj(half,2048)
    pts=[(-5.485,-11.885),(5.485,-11.885),(-5.485,11.885),(5.485,11.885)]
    Happ=homog(pts,[at(*p) for p in pts]); M=Hp@np.linalg.inv(Happ); M=M/M[2,2]
    return src.transform((2048,H),Image.PERSPECTIVE,tuple(M.flatten()[:8]),Image.BICUBIC)
P={('da dietro','dritto','giallo'):'03',('da dietro','rovescio','giallo'):'04',('di fronte','dritto','rosso'):'07',
   ('di fronte','rovescio','rosso'):'08',('di fronte','lancia','arancio'):'02',('da dietro','dritto','rosso'):'06',('di fronte','dritto','giallo'):'05'}
COL={'giallo':(255,214,0),'rosso':(229,57,53),'arancio':(255,152,0)}
sprites={}
for k,v in P.items():
    s=Image.open(glob.glob(f'nuove/pose_{v}_*.png')[0]).convert('RGBA'); bb=s.getchannel('A').point(lambda a:255 if a>20 else 0).getbbox()
    sprites[k]=(s,bb,1.78 if v=='02' else 1.55)
rows=list(csv.DictReader(open('pose.csv')))
def compose(f,court):
    im=court.copy().convert('RGBA'); at,px,_=proj(False,im.width)
    ov=Image.open(OV+f).convert('RGBA').resize(im.size)
    im.alpha_composite(ov)
    for r in sorted([r for r in rows if r['file']==f], key=lambda r: float(r['y'])):
        x,y=float(r['x']),float(r['y']); sp,bb,hm=sprites[(r['vista'],r['colpo'],r['colore'])]
        s=hm*px(1,y)*1.5/(bb[3]-bb[1]); spr=sp.resize((int(sp.width*s),int(sp.height*s)),Image.LANCZOS); fx,fy=at(x,y)
        L=Image.new('RGBA',im.size,(0,0,0,0)); ImageDraw.Draw(L).ellipse([fx-px(0.55,y),fy-px(0.12,y),fx+px(0.55,y),fy+px(0.12,y)],fill=(0,0,0,80)); im.alpha_composite(L)
        im.alpha_composite(spr,(int(fx-512*s),int(fy-bb[3]*s)))
        if r['chi']:
            side=(1 if y>0 else -1)*(1 if r['colpo']=='dritto' else -1); lx,ly=at(x-side*0.75,y,1.2); rr=max(px(0.36,y),9); dr=ImageDraw.Draw(im)
            dr.ellipse([lx-rr,ly-rr,lx+rr,ly+rr],fill=COL[r['colore']]+(255,),outline=(11,15,24,140),width=2)
            dr.text((lx,ly),r['chi'],fill=(0,0,0) if r['colore']=='giallo' else (255,255,255),font=ImageFont.truetype(F,int(rr*1.2)),anchor='mm')
    return im.convert('RGB')
if __name__=='__main__':
    court=warp(sys.argv[1],np.load(sys.argv[2])); court.save(S+'campo-raddrizzato.png')
    res=[]
    for f in ['01-fh_cross.png','32-bh_first.png','58-tac_approach_pass-2.png']:
        im=compose(f,court); im.save('prova-figure/'+sys.argv[3]+'-'+f.replace('.png','.jpg'),quality=88); res.append(im)
    w=420; a=[i.resize((w,int(i.height*w/i.width))) for i in res]
    Sh=Image.new('RGB',(w*3,a[0].height)); [Sh.paste(i,(k*w,0)) for k,i in enumerate(a)]
    Sh.save('prova-figure/confronto-'+sys.argv[3]+'.png'); print('ok')
