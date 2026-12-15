package abc;
import java.util.*;import java.io.*;import static abc.Track.*;
/** Server-owned courtyard rules: 1 cell = 1 game metre. Detection and movement share Track.next. */
final class Security {
 static final double CYCLE=2,GUARD_VIEW=5,CAMERA_VIEW=6,SENSOR=5,CAMERA_CALL=8,PATROL_SPEED=2.2,CAPTURE=.38;
 static final int PATROL=0,CHASE=1,INVESTIGATE=2;
 final Race race;final Track map;final Random random;
 final Guard[] guards=new Guard[3];final Camera[] cameras=new Camera[4];
 final List<Capture> effects=new ArrayList<>();final List<Prop> props=new ArrayList<>();
 int captures,renewals,cameraAlerts;
 static final class Guard {
  final int id;Cell cell,to,destination;List<Cell> route=Collections.emptyList();
  double progress,travel,heading,remaining,alertUntil,investigateUntil;int target=-1,mode=PATROL,facing;boolean walking;
  Guard(int id,Cell c){this.id=id;cell=c;facing=id%4;heading=facing*Math.PI/2;}
  double x(){return cell.x+.5+(to==null?0:(to.x-cell.x)*progress);}
  double y(){return cell.y+.5+(to==null?0:(to.y-cell.y)*progress);}
 }
 static final class Camera {
  final int id;final Cell cell;final double base;double angle,alertUntil,cooldown,exposure;int suspect=-1;
  Camera(int id,Cell c,double a){this.id=id;cell=c;base=angle=a;}
  double x(){return cell.x+.5;}double y(){return cell.y+.18;}
 }
 static final class Capture {final double x,y,born;final int pilot;Capture(double x,double y,double born,int pilot){this.x=x;this.y=y;this.born=born;this.pilot=pilot;}}
 static final class Prop {final int image;final boolean atlas;final double x,y,w,h;Prop(int image,boolean atlas,double x,double y,double w,double h){this.image=image;this.atlas=atlas;this.x=x;this.y=y;this.w=w;this.h=h;}}
 Security(Race r,long seed){race=r;map=r.map;random=new Random(seed^0xCA5A300L);
  for(int i=0;i<guards.length;i++)guards[i]=new Guard(i,nearest(10+i*16,4+i%3,false));
  for(int i=0;i<cameras.length;i++){Cell c=nearest(12+i*12,i%2==0?3:8,true);int d=0;while(d<4&&c.next[d]==null)d++;cameras[i]=new Camera(i,c,d*Math.PI/2);}
  buildProps();
 }
 Cell nearest(int x,int y,boolean mount){Cell best=null;double score=Double.POSITIVE_INFINITY;for(Cell c:map.cells)if(walkable(c)&&(!mount||c.next[3]==null)&&Track.degree(c)>=2){double d=Math.abs(c.x-x)*3+Math.abs(c.y-y);if(d<score){score=d;best=c;}}if(best==null)throw new IllegalStateException("Pátio sem passagem válida");return best;}
 boolean walkable(Cell c){return c!=null&&!map.pits.contains(c);}
 void buildProps(){
  for(Cell c:map.cells){if(c.next[3]!=null)continue;int n=Math.floorMod(c.x*47+c.y*19,97);double x=c.x+.5,y=c.y;
   if(n%17==2)props.add(new Prop(n%2==0?4:5,false,x-.5,y-1.1,1,1.2));
   else if(n%19==6)props.add(new Prop(3,false,x-.43,y-.4,.86,.45));
   else if(n%23==4)props.add(new Prop(2,false,x-.16,y-1.05,.32,1.14));
   else if(n%11==0)props.add(new Prop(13,true,x-.46,y-.23,.92,.32));
   // Fountain foot at a closed-wall junction; none of these props seals a floor connection.
   if(c.x>4&&c.x%11==5&&c.y%4==2&&c.next[2]==null)props.add(new Prop(1,false,c.x-.47,c.y-.55,.94,.75));
  }
 }
 boolean eligible(Race.Pilot p){return p.finish<0&&!p.eliminated&&p.immunity<=0;}
 double ray(double x,double y,double angle,double max){
  double dx=Math.cos(angle),dy=Math.sin(angle);Cell c=map.at((int)Math.floor(x),(int)Math.floor(y));if(c==null)return 0;
  int sx=dx>=0?1:-1,sy=dy>=0?1:-1;double tx=Math.abs(dx)<1e-9?Double.POSITIVE_INFINITY:((sx>0?c.x+1:c.x)-x)/dx;
  double ty=Math.abs(dy)<1e-9?Double.POSITIVE_INFINITY:((sy>0?c.y+1:c.y)-y)/dy;
  double stepx=Math.abs(dx)<1e-9?Double.POSITIVE_INFINITY:1/Math.abs(dx),stepy=Math.abs(dy)<1e-9?Double.POSITIVE_INFINITY:1/Math.abs(dy);
  for(int step=0;step<64;step++){
   if(Math.min(tx,ty)>=max)return max;
   if(Math.abs(tx-ty)<1e-8){int a=sx>0?0:2,b=sy>0?1:3;double d=tx;if(c.next[a]==null||c.next[b]==null)return Math.max(0,d-.04);Cell n=c.next[a];if(n.next[b]==null)return Math.max(0,d-.04);c=n.next[b];tx+=stepx;ty+=stepy;}
   else if(tx<ty){double d=tx;int dir=sx>0?0:2;if(c.next[dir]==null)return Math.max(0,d-.04);c=c.next[dir];tx+=stepx;}
   else{double d=ty;int dir=sy>0?1:3;if(c.next[dir]==null)return Math.max(0,d-.04);c=c.next[dir];ty+=stepy;}
  }return max;
 }
 boolean line(double x,double y,double xx,double yy){double d=Math.hypot(xx-x,yy-y);return d<.001||ray(x,y,Math.atan2(yy-y,xx-x),d+.01)>=d-.015;}
 boolean sees(double x,double y,double angle,double range,double half,Race.Pilot p){if(!eligible(p))return false;double dx=p.x()-x,dy=p.y()-y,d=Math.hypot(dx,dy);return d<=range&&Math.cos(Math.atan2(dy,dx)-angle)>=Math.cos(half)&&line(x,y,p.x(),p.y());}
 int visible(double x,double y,double angle,double range,double half){int id=-1;double best=Double.POSITIVE_INFINITY;for(Race.Pilot p:race.racers)if(sees(x,y,angle,range,half,p)){double d=Math.hypot(p.x()-x,p.y()-y);if(d<best){best=d;id=p.id;}}return id;}
 void pursue(Guard g,int target){g.mode=CHASE;g.target=target;g.remaining=CYCLE;g.destination=null;g.route=Collections.emptyList();g.alertUntil=race.time+.65;}
 void patrol(Guard g){g.mode=PATROL;g.target=-1;g.remaining=0;g.destination=null;g.route=Collections.emptyList();}
 void returned(Race.Pilot p){for(Guard g:guards)if(g.target==p.id)patrol(g);}
 void tick(double dt){
  if(race.done)return;effects.removeIf(e->race.time-e.born>.38);
  for(Camera c:cameras){c.angle=c.base+Math.sin(race.time*.55+c.id)*.72;
   if(race.time<c.cooldown)continue;int id=visible(c.x(),c.y(),c.angle,CAMERA_VIEW,Math.PI/5);
   if(id<0){c.suspect=-1;c.exposure=0;continue;}
   if(c.suspect!=id){c.suspect=id;c.exposure=0;}c.exposure+=dt;
   if(c.exposure>=.25){c.exposure=0;c.alertUntil=race.time+1.25;c.cooldown=race.time+2;cameraAlerts++;
    Guard chosen=null;double best=Double.POSITIVE_INFINITY;for(Guard g:guards)if(g.mode==PATROL){double d=Math.hypot(g.x()-c.x(),g.y()-c.y());if(d<=CAMERA_CALL&&d<best){best=d;chosen=g;}}
    if(chosen!=null){chosen.mode=INVESTIGATE;chosen.destination=race.racers[id].cell;chosen.investigateUntil=race.time+5;chosen.alertUntil=race.time+.6;}
   }
  }
  for(Guard g:guards){g.walking=false;
   if(g.mode==CHASE){Race.Pilot p=race.racers[g.target];if(!eligible(p)){patrol(g);}else{g.remaining-=dt;if(g.remaining<=1e-8){if(Math.hypot(p.x()-g.x(),p.y()-g.y())<=SENSOR){do{g.remaining+=CYCLE;renewals++;}while(g.remaining<=1e-8);}else patrol(g);}}}
   if(g.mode!=CHASE){int id=visible(g.x(),g.y(),g.heading,GUARD_VIEW,Math.PI/4);if(id>=0)pursue(g,id);}
   if(contact(g))continue;
   if(g.mode==INVESTIGATE&&(race.time>=g.investigateUntil||g.cell==g.destination&&g.to==null))patrol(g);
   if(g.to==null){
    if(g.mode==CHASE)g.destination=race.racers[g.target].cell;
    else if(g.destination==null||g.cell==g.destination){g.destination=patrolTarget(g);}
    List<Cell> path=route(g,g.destination);g.route=path;
    if(path.size()>1)g.to=path.get(1);
    else if(g.mode!=CHASE){g.destination=null;}
   }
   if(g.to!=null){double speed=g.mode==CHASE?race.normalSpeed(race.racers[g.target]):PATROL_SPEED;double moved=Math.min(1-g.progress,dt*speed);
    g.travel+=moved;g.walking=moved>0;double dx=g.to.x-g.cell.x,dy=g.to.y-g.cell.y;g.facing=dx>0?0:dx<0?2:dy>0?1:3;g.heading=g.facing*Math.PI/2;g.progress+=dt*speed;
    // The racers use this same cell-progress integration, including its boundary timing.
    if(g.progress>=1){g.cell=g.to;g.to=null;g.progress=0;}
   }
   contact(g);
  }
 }
 boolean contact(Guard g){for(Race.Pilot p:race.racers)if(eligible(p)&&Math.hypot(p.x()-g.x(),p.y()-g.y())<=CAPTURE&&line(g.x(),g.y(),p.x(),p.y())){
   effects.add(new Capture(p.x(),p.y(),race.time,p.id));captures++;race.respawn(p);g.alertUntil=race.time+.35;return true;
  }return false;}
 Cell patrolTarget(Guard g){List<Cell> options=new ArrayList<>();int centre=10+g.id*16;for(Cell c:map.cells)if(walkable(c)&&c.x>=5&&Math.abs(c.x-centre)<11&&Math.abs(c.x-g.cell.x)+Math.abs(c.y-g.cell.y)>5)options.add(c);
  return options.isEmpty()?g.cell:options.get(random.nextInt(options.size()));}
 List<Cell> route(Guard g,Cell goal){
  if(goal==null||!walkable(goal))return Collections.emptyList();
  Map<Cell,Double> cost=new HashMap<>();Map<Cell,Cell> prev=new HashMap<>();
  class Node{Cell c;double d;Node(Cell c,double d){this.c=c;this.d=d;}}
  PriorityQueue<Node> queue=new PriorityQueue<>((a,b)->Double.compare(a.d,b.d));cost.put(g.cell,0.);prev.put(g.cell,null);queue.add(new Node(g.cell,0));
  Set<Cell> occupied=new HashSet<>();if(g.mode==CHASE)for(Guard other:guards)if(other.id<g.id&&other.mode==CHASE&&other.target==g.target)occupied.addAll(other.route);
  while(!queue.isEmpty()){Node node=queue.remove();if(node.d>cost.get(node.c)+1e-8)continue;if(node.c==goal)break;
   for(Cell n:node.c.next)if(walkable(n)){double d=node.d+1+(n!=goal&&occupied.contains(n)?3:0);if(d<cost.getOrDefault(n,Double.POSITIVE_INFINITY)){cost.put(n,d);prev.put(n,node.c);queue.add(new Node(n,d));}}
  }
  if(!prev.containsKey(goal))return Collections.emptyList();LinkedList<Cell> path=new LinkedList<>();for(Cell c=goal;c!=null;c=prev.get(c))path.addFirst(c);return path;
 }
 boolean watched(double x,double y){
  for(Guard g:guards){double d=Math.hypot(x-g.x(),y-g.y());if(d<.85&&line(g.x(),g.y(),x,y))return true;if(g.mode!=CHASE&&d<=GUARD_VIEW&&Math.cos(Math.atan2(y-g.y(),x-g.x())-g.heading)>=Math.cos(Math.PI/4)&&line(g.x(),g.y(),x,y))return true;}
  for(Camera c:cameras)if(Math.hypot(x-c.x(),y-c.y())<=CAMERA_VIEW&&Math.cos(Math.atan2(y-c.y(),x-c.x())-c.angle)>=Math.cos(Math.PI/5)&&line(c.x(),c.y(),x,y))return true;return false;
 }
 Cell botChoice(Race.Pilot p,Cell next){
  if(next==null||chasing(p.id)>0||watched(p.x(),p.y())||!watched(next.x+.5,next.y+.5)){p.securityWait=0;return next;}
  // Local observation only: a racer may wait briefly behind cover, then risk crossing.
  if(p.securityWait<1.2){p.securityWait+=.12;p.decisionWait=.12;return null;}p.securityWait=0;return next;
 }
 int chasing(int pilot){int n=0;for(Guard g:guards)if(g.mode==CHASE&&(pilot<0||g.target==pilot))n++;return n;}
 int index(Cell c){return c==null?-1:c.y*map.width+c.x;}
 Cell cell(int i)throws IOException{if(i== -1)return null;Cell c=map.at(i%map.width,i/map.width);if(i<0||c==null)throw new IOException("Agente fora do mapa");return c;}
 void write(DataOutputStream out)throws IOException{
  out.writeInt(guards.length);for(Guard g:guards){out.writeInt(index(g.cell));out.writeInt(index(g.to));out.writeInt(index(g.destination));out.writeDouble(g.progress);out.writeDouble(g.travel);out.writeDouble(g.heading);out.writeDouble(g.remaining);out.writeDouble(g.alertUntil);out.writeDouble(g.investigateUntil);out.writeInt(g.target);out.writeInt(g.mode);out.writeInt(g.facing);out.writeBoolean(g.walking);}
  out.writeInt(cameras.length);for(Camera c:cameras){out.writeDouble(c.angle);out.writeDouble(c.alertUntil);out.writeDouble(c.cooldown);out.writeDouble(c.exposure);out.writeInt(c.suspect);}
  out.writeInt(captures);out.writeInt(renewals);out.writeInt(cameraAlerts);out.writeInt(effects.size());for(Capture e:effects){out.writeDouble(e.x);out.writeDouble(e.y);out.writeDouble(e.born);out.writeInt(e.pilot);}
 }
 void read(DataInputStream in)throws IOException{
  if(in.readInt()!=guards.length)throw new IOException("Patrulha incompatível");for(Guard g:guards){g.cell=cell(in.readInt());g.to=cell(in.readInt());g.destination=cell(in.readInt());g.progress=in.readDouble();g.travel=in.readDouble();g.heading=in.readDouble();g.remaining=in.readDouble();g.alertUntil=in.readDouble();g.investigateUntil=in.readDouble();g.target=in.readInt();g.mode=in.readInt();g.facing=in.readInt();g.walking=in.readBoolean();if(g.cell==null||g.target< -1||g.target>3||g.mode<0||g.mode>2)throw new IOException("Agente inválido");}
  if(in.readInt()!=cameras.length)throw new IOException("Câmeras incompatíveis");for(Camera c:cameras){c.angle=in.readDouble();c.alertUntil=in.readDouble();c.cooldown=in.readDouble();c.exposure=in.readDouble();c.suspect=in.readInt();}
  captures=in.readInt();renewals=in.readInt();cameraAlerts=in.readInt();effects.clear();int n=in.readInt();if(n<0||n>32)throw new IOException("Efeito de captura inválido");for(int i=0;i<n;i++)effects.add(new Capture(in.readDouble(),in.readDouble(),in.readDouble(),in.readInt()));
 }
}
