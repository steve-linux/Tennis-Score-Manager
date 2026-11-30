import numpy as np, sys
from PIL import Image
im=np.asarray(Image.open(sys.argv[1]).convert('RGB')).astype(int)
H,W,_=im.shape
white=(im.min(axis=2)>185)
def runs(y):
    xs=np.where(white[int(y)])[0]
    if len(xs)==0: return []
    r=[];s=xs[0];p=xs[0]
    for x in xs[1:]:
        if x>p+2: r.append(((s+p)/2,p-s)); s=x
        p=x
    r.append(((s+p)/2,p-s)); return [c for c,w in r if w<14]
def rowy(y0,x0,x1):
    ys,xs=np.where(white[y0-8:y0+9,x0:x1]); return y0-8+ys.mean()
near=rowy(int(sys.argv[3]),500,760); serv=rowy(int(sys.argv[4]),450,800)
y0,y1=int(sys.argv[5]),int(near)-6
samples={k:[] for k in range(4)}
for y in range(y0,y1,4):
    r=[c for c in runs(y) if abs(c-W/2)>W*0.02]
    if len(r)==4:
        for k in range(4): samples[k].append((y,r[k]))
for k,v in samples.items():
    f=np.polyfit([y for y,_ in v],[x for _,x in v],1); f2=np.polyfit([y for y,_ in v],[x for _,x in v],2)
    res=np.array([x-np.polyval(f,y) for y,x in v])
    print('laterale',k,'campioni',len(v),'scarto max dritta %.1f px, curvatura %.5f'%(abs(res).max(),f2[0]))
fit={k:np.polyfit([y for y,_ in v],[x for _,x in v],1) for k,v in samples.items()}
X=lambda k,y: np.polyval(fit[k],y)
def homog(src,dst):
    A=[]
    for (x,y),(u,v) in zip(src,dst):
        A+= [[x,y,1,0,0,0,-u*x,-u*y,-u],[0,0,0,x,y,1,-v*x,-v*y,-v]]
    _,_,Vt=np.linalg.svd(np.array(A)); return Vt[-1].reshape(3,3)
# metà vicina: angoli doppio al fondo + angoli singolo sulla linea del servizio
src=[(-5.485,11.885),(5.485,11.885),(-4.115,6.4),(4.115,6.4)]
dst=[(X(0,near),near),(X(3,near),near),(X(1,serv),serv),(X(2,serv),serv)]
Hm=homog(src,dst); P=lambda x,y:(lambda p:p[:2]/p[2])(Hm@[x,y,1])
print('fondo %.1f servizio %.1f'%(near,serv))
for k,xm in [(0,-5.485),(3,5.485)]:
    u,v=P(xm,6.4); print('doppio %+.3f alla linea servizio: previsto x=%.1f misurato %.1f'%(xm,u,X(k,v)))
for k,xm in [(1,-4.115),(2,4.115)]:
    u,v=P(xm,11.885); print('singolo %+.3f al fondo: previsto x=%.1f misurato %.1f'%(xm,u,X(k,v)))
print('base rete prevista y=%.1f; pali previsti a x=%.1f e %.1f'%(P(0,0)[1],P(-6.385,0)[0],P(6.385,0)[0]))
Hi=np.linalg.inv(Hm)
for (u,v) in [(W/2,0),(0,near),(W-1,near),(W/2,H-1)]:
    p=Hi@[u,v,1]; print('pixel (%d,%d) -> campo (%.2f, %.2f)'%(u,v,p[0]/p[2],p[1]/p[2]))
np.save(sys.argv[2],Hm)
