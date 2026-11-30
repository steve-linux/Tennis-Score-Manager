import csv, glob, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, '/home/stefano/Immagini/esercizi-tsm/campo')
HALF_W,BASE,MX,MY=5.485,11.885,1.8,2.0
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
def make_court(srcfile, Hm, netquad, pad=400):
    at,px,H=proj(True,2048)
    a=np.asarray(Image.open(srcfile).convert('RGB')); ap=np.pad(a,((pad,pad),(pad,pad),(0,0)),mode='reflect'); src=Image.fromarray(ap)
    T=np.array([[1,0,pad],[0,1,pad],[0,0,1.0]])
    pts=[(-5.485,0.0),(5.485,0.0),(-5.485,11.885),(5.485,11.885)]
    Happ=homog(pts,[at(*p) for p in pts]); M=(T@Hm)@np.linalg.inv(Happ); M/=M[2,2]
    court=src.transform((2048,H),Image.PERSPECTIVE,tuple(M.flatten()[:8]),Image.BICUBIC).convert('RGBA')
    # la rete: piano verticale, dai pali (base e cima) della foto ai pali dell'app
    (lt,lb,rt,rb)=netquad
    dst=[at(-6.385,0,1.07),at(-6.385,0,0),at(6.385,0,1.07),at(6.385,0,0)]
    Hn=homog(dst,[lt,lb,rt,rb]); Hn/=Hn[2,2]
    net=Image.fromarray(a).transform((2048,H),Image.PERSPECTIVE,tuple(Hn.flatten()[:8]),Image.BICUBIC).convert('RGBA')
    mask=Image.new('L',(2048,H),0); ImageDraw.Draw(mask).polygon([dst[0],dst[2],dst[3],dst[1]],fill=255)
    court.paste(net,(0,0),mask)
    return court
P={('da dietro','dritto','giallo'):'03',('da dietro','rovescio','giallo'):'04',('di fronte','dritto','rosso'):'07',
   ('di fronte','rovescio','rosso'):'08',('di fronte','lancia','arancio'):'02',('da dietro','dritto','rosso'):'06',('di fronte','dritto','giallo'):'05'}
COL={'giallo':(255,214,0),'rosso':(229,57,53),'arancio':(255,152,0)}
def sprites():
    out={}
    for k,v in P.items():
        s=Image.open(glob.glob(f'nuove/pose_{v}_*.png')[0]).convert('RGBA'); bb=s.getchannel('A').point(lambda a:255 if a>20 else 0).getbbox()
        out[k]=(s,bb,1.78 if v=='02' else 1.55)
    return out
def compose(f,court,rows,sp_all):
    im=court.copy(); at,px,_=proj(True,im.width)
    im.alpha_composite(Image.open(OV+f).convert('RGBA').resize(im.size))
    for r in sorted([r for r in rows if r['file']==f], key=lambda r: float(r['y'])):
        x,y=float(r['x']),float(r['y']); sp,bb,hm=sp_all[(r['vista'],r['colpo'],r['colore'])]
        s=hm*px(1,y)*1.5/(bb[3]-bb[1]); spr=sp.resize((int(sp.width*s),int(sp.height*s)),Image.LANCZOS); fx,fy=at(x,y)
        L=Image.new('RGBA',im.size,(0,0,0,0)); ImageDraw.Draw(L).ellipse([fx-px(0.55,y),fy-px(0.12,y),fx+px(0.55,y),fy+px(0.12,y)],fill=(0,0,0,80)); im.alpha_composite(L)
        im.alpha_composite(spr,(int(fx-512*s),int(fy-bb[3]*s)))
        if r['chi']:
            side=(1 if y>0 else -1)*(1 if r['colpo']=='dritto' else -1); lx,ly=at(x-side*0.75,y,1.2); rr=max(px(0.36,y),9); dr=ImageDraw.Draw(im)
            dr.ellipse([lx-rr,ly-rr,lx+rr,ly+rr],fill=COL[r['colore']]+(255,),outline=(11,15,24,140),width=2)
            dr.text((lx,ly),r['chi'],fill=(0,0,0) if r['colore']=='giallo' else (255,255,255),font=ImageFont.truetype(F,int(rr*1.2)),anchor='mm')
    return im.convert('RGB')
if __name__=='__main__':
    srcfile,Hfile,tag=sys.argv[1],sys.argv[2],sys.argv[3]
    netquad=[(219,216),(219,300),(1046,216),(1046,300)]
    court=make_court(srcfile,np.load(Hfile),netquad); court.convert('RGB').save('prova-figure/'+tag+'-raddrizzato.png')
    rows=list(csv.DictReader(open('pose.csv'))); sp_all=sprites()
    files=sorted({r['file'] for r in rows if r['meta']=='true'})
    res=[compose(f,court,rows,sp_all) for f in files]
    for f,im in zip(files,res): im.save('prova-figure/'+tag+'-'+f.replace('.png','.jpg'),quality=88)
    w=600; a=[i.resize((w,int(i.height*w/i.width))) for i in res[:4]]
    Sh=Image.new('RGB',(w*2,a[0].height*2)); [Sh.paste(i,((k%2)*w,(k//2)*a[0].height)) for k,i in enumerate(a)]
    Sh.save('prova-figure/confronto-'+tag+'.png'); print('ok',files)
