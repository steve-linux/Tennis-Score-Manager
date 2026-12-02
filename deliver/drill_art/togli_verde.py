import sys, numpy as np
from PIL import Image
src,dst=sys.argv[1],sys.argv[2]
a=np.asarray(Image.open(src).convert('RGB')).astype(float)
b=np.concatenate([a[:8].reshape(-1,3),a[-8:].reshape(-1,3),a[:,:8].reshape(-1,3),a[:,-8:].reshape(-1,3)])
bg=np.median(b,axis=0)
d=np.linalg.norm(a-bg,axis=2)
# trasparenza morbida: sotto 28 sfondo, sopra 70 figura
alpha=np.clip((d-28)/(70-28),0,1)
# togli il riflesso verde sul contorno: il verde non supera la media di rosso e blu
rgb=a.copy()
g=rgb[:,:,1]; lim=np.maximum(rgb[:,:,0],rgb[:,:,2])
from PIL import ImageFilter
edge=np.asarray(Image.fromarray(((alpha<1)*255).astype('uint8')).filter(ImageFilter.MaxFilter(5)))>0
spill=edge&(g>lim)
rgb[:,:,1]=np.where(spill,lim,g)
# contorno un pixel più sottile
alpha=np.asarray(Image.fromarray((alpha*255).astype('uint8')).filter(ImageFilter.MinFilter(3))).astype(float)/255
o=Image.fromarray(np.dstack([np.clip(rgb,0,255),alpha*255]).astype('uint8'),'RGBA')
w=1024; h=round(o.height*w/o.width); o=o.resize((w,h),Image.LANCZOS)
c=Image.new('RGBA',(1024,1400),(0,0,0,0)); c.paste(o,(0,1400-h)); c.save(dst)
print(dst,'sfondo',bg,'trasparente %.1f%%'%(100*(alpha==0).mean()))
