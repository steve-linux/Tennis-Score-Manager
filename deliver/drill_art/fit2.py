import numpy as np, sys
from PIL import Image
im=np.asarray(Image.open(sys.argv[1]).convert('RGB')).astype(int)
H,W,_=im.shape
white=(im.min(axis=2)>185)
rows=white.sum(axis=1)
cand=[y for y in range(H) if rows[y]>W*0.17]
groups=[];cur=[]
for y in cand:
    if cur and y-cur[-1]>3: groups.append(cur); cur=[]
    cur.append(y)
if cur: groups.append(cur)
hl=[(np.mean(g),len(g)) for g in groups]
print('righe orizzontali:',[(round(y,1),n) for y,n in hl])
far,near=hl[0][0],hl[-1][0]
mid=[y for y,n in hl[1:-1]]
def runs(y):
    xs=np.where(white[int(y)])[0]
    if len(xs)==0: return []
    r=[];s=xs[0];p=xs[0]
    for x in xs[1:]:
        if x>p+2: r.append(((s+p)/2,p-s)); s=x
        p=x
    r.append(((s+p)/2,p-s)); return [c for c,w in r if w<12]
cx=W/2
samples={k:[] for k in range(4)}
ys=[y for y in range(int(far)+8,int(near)-8,6) if all(abs(y-m)>14 for m in mid)]
# escludi la fascia della rete: righe dove i bianchi sono troppi
for y in ys:
    r=[c for c in runs(y) if abs(c-cx)>W*0.03]
    if len(r)==4:
        for k in range(4): samples[k].append((y,r[k]))
fit={k:np.polyfit([y for y,_ in v],[x for _,x in v],1) for k,v in samples.items()}
for k,v in samples.items():
    res=np.array([x-np.polyval(fit[k],y) for y,x in v]); print('laterale',k,'campioni',len(v),'scarto max px %.1f'%abs(res).max())
X=lambda k,y: np.polyval(fit[k],y)
def homog(src,dst):
    A=[]
    for (x,y),(u,v) in zip(src,dst):
        A+= [[x,y,1,0,0,0,-u*x,-u*y,-u],[0,0,0,x,y,1,-v*x,-v*y,-v]]
    _,_,Vt=np.linalg.svd(np.array(A)); return Vt[-1].reshape(3,3)
src_m=[(-5.485,-11.885),(5.485,-11.885),(-5.485,11.885),(5.485,11.885)]
dst=[(X(0,far),far),(X(3,far),far),(X(0,near),near),(X(3,near),near)]
Hm=homog(src_m,dst)
P=lambda x,y:(lambda p:p[:2]/p[2])(Hm@[x,y,1])
print('fondo lontano %.1f vicino %.1f; altre righe %s'%(far,near,[round(m,1) for m in mid]))
print('servizio lontano previsto %.1f, vicino %.1f; base rete prevista %.1f'%(P(0,-6.4)[1],P(0,6.4)[1],P(0,0)[1]))
for k,xm,y in [(1,-4.115,-9),(2,4.115,9),(1,-4.115,9),(2,4.115,-9)]:
    u,v=P(xm,y); print('singolo %+.3f a y=%+d previsto x=%.1f misurato %.1f'%(xm,y,u,X(k,v)))
Hi=np.linalg.inv(Hm); p=Hi@[W/2,0,1]; print('in alto arriva a y campo %.2f m (servono -18.29)'%(p[1]/p[2]))
for xx in (0,W-1):
    p=Hi@[xx,near,1]; print('lato x=%d al fondo vicino: x campo %.2f m (servono ±7.29)'%(xx,p[0]/p[2]))
p=Hi@[W/2,H-1,1]; print('in basso arriva a y campo %.2f m (servono 14.49)'%(p[1]/p[2]))
np.save(sys.argv[2],Hm)
