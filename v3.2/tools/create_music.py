"""Original small instrumental loops, synthesized offline without third-party samples."""
import math, random, struct, wave
from pathlib import Path
root=Path(__file__).resolve().parents[1]/'resources/music';root.mkdir(exist_ok=True)
rate=22050

def save(name,data):
 peak=max(abs(v)for v in data)or 1
 with wave.open(str(root/(name+'.wav')),'wb')as out:
  out.setparams((1,2,rate,0,'NONE','not compressed'))
  out.writeframes(b''.join(struct.pack('<h',int(v/peak*20000))for v in data))
def compose(name,bpm,notes):
 beat=60/bpm;n=int(rate*beat*32);data=[0.0]*n;rng=random.Random(290)
 def tone(start,length,midi,volume,kind=0):
  count=int(length*rate);offset=int(start*rate);freq=440*2**((midi-69)/12)
  for j in range(count):
   if offset+j>=n:break
   t=j/rate;env=min(1,t/.008)*math.exp(-t/(length*.42))
   phase=2*math.pi*freq*t
   value=(math.sin(phase)+.24*math.sin(phase*2))if kind==0 else math.sin(phase)*math.exp(-t*7)
   data[offset+j]+=value*env*volume
 for b in range(32):
  tone(b*beat,.45*beat,notes[(b//8)%4]-24,.32,1)
  if b%2: tone(b*beat,.35*beat,notes[(b//8)%4]-12,.12)
  for off in [0,.5]:
   for j in range(int(.035*rate)):
    pos=int((b+off)*beat*rate)+j
    if pos<n:data[pos]+=(rng.random()*2-1)*.045*math.exp(-j/(rate*.009))
  melody=[0,4,7,12,7,4,2,7][b%8];tone((b+.15)*beat,.55*beat,notes[b//8]+melody,.18)
 save(name,data)
compose('praca',112,[60,65,62,67]);compose('selva',108,[57,60,62,64])
data=[]
for i in range(rate):
 t=i/rate;v=math.sin(2*math.pi*880*t)*max(0,1-t/.11)if t<.11 else 0
 data.append(v*.5)
save('alerta',data)
print('Três trilhas originais WAV criadas.')
