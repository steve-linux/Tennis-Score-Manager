import sys, numpy as np
from PIL import Image, ImageDraw, ImageFilter
src,dst=sys.argv[1],sys.argv[2]
im=Image.open(src).convert('RGB'); a=np.asarray(im).astype(float); m=a.max(axis=2)
cand=Image.fromarray(((m<=16)*255).astype('uint8')).copy()
for p in [(0,0),(im.width-1,0),(0,im.height-1),(im.width-1,im.height-1)]:
    ImageDraw.floodfill(cand,p,100)
bg=np.asarray(cand)==100
# anche le zone di nero puro chiuse (dentro la racchetta, tra braccio e corpo), se abbastanza grandi
filled=np.asarray(cand).copy()
H,W=filled.shape
for y in range(0,H,3):
    for x in range(0,W,3):
        if filled[y,x]==255:
            reg=Image.fromarray(filled).copy(); ImageDraw.floodfill(reg,(x,y),50)
            r=np.asarray(reg)==50; n=r.sum()
            strict=r & (m<=12)
            if n>400 and strict.sum()>0.8*n: bg=bg|r
            filled[r]=0
# fascia di contorno: 3 pixel attorno allo sfondo
near=np.asarray(Image.fromarray((bg*255).astype('uint8')).filter(ImageFilter.MaxFilter(7)))>0
alpha=np.where(bg,0.0,1.0)
band=near&~bg
alpha[band]=np.clip((m[band]-10)/40.0,0,1)
rgb=a.copy()
nz=band&(alpha>0.02)
rgb[nz]=np.clip(a[nz]/alpha[nz][:,None],0,255)
out=np.dstack([rgb,alpha*255]).astype('uint8')
o=Image.fromarray(out,'RGBA')
w=1024; h=round(o.height*w/o.width); o=o.resize((w,h),Image.LANCZOS)
c=Image.new('RGBA',(1024,1400),(0,0,0,0)); c.paste(o,(0,1400-h))
c.save(dst); print(dst, 'trasparente %.1f%%'%(100*bg.mean()))
