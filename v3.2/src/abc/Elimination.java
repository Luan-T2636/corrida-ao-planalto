package abc;
import java.io.*;
/** Shared countdown; swapping last position cannot reset the clock. */
final class Elimination {
 static final double FIRST=30,INTERVAL=25,WARNING=5;
 double nextCut=FIRST;int cuts,winner=-1;
 int alive(Race r){int n=0;for(Race.Pilot p:r.racers)if(!p.eliminated&&p.finish<0)n++;return n;}
 double remaining(Race r){return Math.max(0,nextCut-r.time);}
 boolean warning(Race r){return !r.done&&winner<0&&alive(r)>2&&remaining(r)<=WARNING;}
 int last(Race r){Race.Pilot[] order=r.standings();for(int i=order.length-1;i>=0;i--)if(!order[i].eliminated&&order[i].finish<0)return order[i].id;return -1;}
 void tick(Race r){
  if(r.done||winner>=0||alive(r)<=2||r.time+1e-8<nextCut)return;
  int id=last(r);if(id<0)return;Race.Pilot p=r.racers[id];
  r.blasts.add(new Race.Blast(p.x(),p.y(),r.time,id,true));p.eliminated=true;p.eliminatedAt=r.time;p.walking=false;p.to=null;p.progress=0;
  p.place=4-cuts;cuts++;nextCut=r.time+INTERVAL;
  if(id==0&&!r.network)r.done=true;
 }
 void finish(Race r,Race.Pilot first){winner=first.id;first.place=1;
  int place=2;for(Race.Pilot p:r.standings())if(p!=first&&!p.eliminated)p.place=place++;
 }
 void write(DataOutputStream out)throws IOException{out.writeDouble(nextCut);out.writeInt(cuts);out.writeInt(winner);}
 void read(DataInputStream in)throws IOException{nextCut=in.readDouble();cuts=in.readInt();winner=in.readInt();}
}
