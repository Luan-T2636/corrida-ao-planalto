package abc;
import java.util.*;
import java.awt.geom.Rectangle2D;
import static abc.Track.*;

final class Race {
    static final double SHIFT_TIME=1.05, PLAYER_SPEED=5.7, RADIUS=.22, BELT_SPEED=.9;
    final Track map;
    final Pilot[] racers=new Pilot[4];
    final int[] characters=new int[4];
    final boolean[] human={true,false,false,false};
    boolean network;
    final Random random;
    final Map<Cell,Integer> raceDistance=new HashMap<>();
    double time, untilShift, animation=-1, itemCooldown, countdown=2.8, swapCooldown;
    int finished;
    boolean done;
    static final class Pilot {
        final int id;
        Cell cell,to,checkpoint,exploreTarget;
        final Set<Cell> known=new LinkedHashSet<>();
        final Set<Cell> learnedTraps=new HashSet<>();
        final Map<Cell,Integer> visits=new HashMap<>();
        final Map<Cell,Set<Cell>> passages=new LinkedHashMap<>();
        final Map<Cell,Integer> exitAttempts=new HashMap<>();
        double exitWaitUntil;
        double decisionWait;
        double progress,speed,boost,slow,cooldown,think,finish=-1,wx,wy,immunity,returnFlash;
        int place,checkpointIndex=-1,falls;
        boolean belt;
        double travel;
        int facing=1;
        boolean walking;
        Pilot(int id,Cell start){this.id=id;cell=checkpoint=start;wx=start.x+.5;wy=start.y+.5;}
        double x(){return belt?wx:cell.x+.5+(to==null?0:(to.x-cell.x)*progress);}
        double y(){return belt?wy:cell.y+.5+(to==null?0:(to.y-cell.y)*progress);}
    }
    Race(int level,long seed){this(level,seed,0);}
    Race(int level,long seed,int candidate){
        if(!ElectionTheme.playable(candidate))throw new IllegalArgumentException("Candidato inválido");
        map=Track.playable(level,seed);random=new Random(seed^0x51A7B07L);
        characters[0]=candidate;
        List<Integer> rivals=new ArrayList<>();
        for(int who:ElectionTheme.PLAYABLE)if(who!=candidate&&who!=3)rivals.add(who);
        Collections.shuffle(rivals,new Random(seed^0xCA57L));
        characters[1]=rivals.get(0);characters[2]=rivals.get(1);
        characters[3]=candidate==3?rivals.get(2):3;
        for(int i=0;i<racers.length;i++){racers[i]=new Pilot(i,map.start[i]);racers[i].belt=level==1;}
        untilShift=interval();
        buildRaceDistances();
    }
    double interval(){return 4;}
    double screenX(Pilot p){
        if(map.level!=0||animation<0||p.cell.room.label.isEmpty())return p.x();
        Room r=p.cell.room;double a=animation*animation*(3-2*animation)*Math.PI/2;
        double dx=p.x()-(r.x+r.w*.5),dy=p.y()-(r.y+r.h*.5);
        return r.x+r.w*.5+dx*Math.cos(a)-dy*Math.sin(a);
    }
    double screenY(Pilot p){
        if(animation<0||p.cell.room.label.isEmpty()||map.level==1)return p.y();
        Room r=p.cell.room;double f=animation*animation*(3-2*animation);
        if(map.level==2)return p.y()+f*(map.offset(r,map.phase+1)-map.offset(r,map.phase));
        double a=f*Math.PI/2,dx=p.x()-(r.x+r.w*.5),dy=p.y()-(r.y+r.h*.5);
        return r.y+r.h*.5+dx*Math.sin(a)+dy*Math.cos(a);
    }
    void tick(double dt,int direction,boolean sabotage){
        tickAll(dt,new int[]{direction,-1,-1,-1},new boolean[]{sabotage,false,false,false});
    }
    void tickAll(double dt,int[] directions,boolean[] sabotage){
        for(Pilot p:racers)p.walking=false;
        if(done)return;
        if(countdown>0){countdown-=dt;return;}
        time+=dt;itemCooldown=Math.max(0,itemCooldown-dt);
        swapCooldown=Math.max(0,swapCooldown-dt);
        for(Trap trap:map.traps)trap.tick(dt);
        if(map.level==1){tickBelt(dt,directions,sabotage);return;}
        if(animation>=0){
            animation+=dt/SHIFT_TIME;
            if(animation>=1){map.rebuild(map.phase+1);animation=-1;untilShift=interval();}
            
        }else untilShift-=dt;
        for(Pilot p:racers){
            if(p.finish>=0)continue;
            timers(p,dt,sabotage[p.id]);
            if(hazard(p))continue;
            if(p.to==null&&p.decisionWait<=0){
                int direction=directions[p.id];
                Cell next=human[p.id]?(direction<0?null:p.cell.next[localDirection(p,direction)]):botStep(p);
                if(next!=null&&(next.room==p.cell.room||(animation<0&&untilShift>0)))p.to=next;
                p.speed=speed(p);
            }
            if(p.to==null)continue;
            double travelled=Math.min(1-p.progress,dt*p.speed);
            recordMotion(p,p.to.x-p.cell.x,p.to.y-p.cell.y,travelled);
            p.progress+=dt*p.speed;
            if(p.progress>=1){p.cell=p.to;p.to=null;p.progress=0;arrive(p);}
        }
        if(untilShift<=0&&animation<0&&!done){
            boolean crossing=false;
            for(Pilot p:racers)crossing|=p.to!=null&&p.to.room!=p.cell.room;
            if(!crossing)animation=0;
        }
    }
    private int localDirection(Pilot p,int direction){
        if(map.level!=0||animation<0||p.cell.room.label.isEmpty())return direction;
        double f=animation*animation*(3-2*animation);
        return (direction-(int)Math.round(f)+4)%4;
    }
    private void timers(Pilot p,double dt,boolean sabotage){
        p.decisionWait=Math.max(0,p.decisionWait-dt);
        p.boost=Math.max(0,p.boost-dt);p.slow=Math.max(0,p.slow-dt);
        p.cooldown=Math.max(0,p.cooldown-dt);p.immunity=Math.max(0,p.immunity-dt);
        p.returnFlash=Math.max(0,p.returnFlash-dt);
        if(human[p.id]?sabotage:p.id==2&&time>5)pulse(p);
    }
    private double speed(Pilot p){return (human[p.id]?PLAYER_SPEED:3.6+(p.id==2?.2:0))*(p.boost>0?1.8:1)*(p.slow>0?.52:1);}
    private void recordMotion(Pilot p,double dx,double dy,double distance){
        if(distance<=.000001)return;
        p.walking=true;p.travel+=distance;
        p.facing=Math.abs(dx)>Math.abs(dy)?(dx>0?0:2):(dy>0?1:3);
    }
    boolean blocked(double x,double y,List<Rectangle2D.Double> walls){
        if(map.locate(x,y)==null)return true;
        if(x<RADIUS||x>map.width-RADIUS||y<RADIUS||y>map.height-RADIUS)return true;
        for(Rectangle2D.Double wall:walls)if(wall.intersects(x-RADIUS,y-RADIUS,RADIUS*2,RADIUS*2))return true;
        return false;
    }
    boolean canSwap(Pilot p){
        if(map.level!=2||countdown>0||done||animation>=0||swapCooldown>0||p.finish>=0)return false;
        for(Cell pad:map.switches)if(Math.hypot(p.x()-(pad.x+.5),p.y()-(pad.y+.5))<.8)return true;
        return false;
    }
    void requestSwap(int id){
        if(canSwap(racers[id])){untilShift=0;swapCooldown=4;}
    }
    private void tickBelt(double dt,int[] directions,boolean[] sabotage){
        map.slideTo(map.slide+BELT_SPEED*dt);
        List<Rectangle2D.Double> walls=map.walls();
        List<Rectangle2D.Double> movingWalls=map.walls(true);
        for(Pilot p:racers){
            if(p.finish>=0)continue;
            timers(p,dt,sabotage[p.id]);
            if(hazard(p))continue;
            // A descending wall pushes until the pilot can escape, or reaches
            // the bottom of that belt. Contact alone is not a death.
            Room beltRoom=null;
            for(Room r:map.rooms)if(!r.label.isEmpty()&&p.wx+RADIUS+.04>r.x&&p.wx-RADIUS-.04<r.x+r.w&&p.wy<r.y+r.h+RADIUS)beltRoom=r;
            if(beltRoom!=null){
                boolean pushed=false;
                for(Rectangle2D.Double wall:movingWalls)
                    if(wall.intersects(p.wx-RADIUS,p.wy-RADIUS,RADIUS*2,RADIUS*2))pushed=true;
                if(pushed){
                    // A rigid conveyor moves every wall by the same amount.
                    // Carry by that displacement, not by a wall's entire height.
                    p.wy+=BELT_SPEED*dt;
                    if(blocked(p.wx,p.wy,walls)){
                        double sign=p.wx<beltRoom.x+beltRoom.w*.5?-1:1;
                        for(double shift=.04;shift<=.56;shift+=.04){
                            if(!blocked(p.wx+sign*shift,p.wy,walls)){p.wx+=sign*shift;break;}
                            if(!blocked(p.wx-sign*shift,p.wy,walls)){p.wx-=sign*shift;break;}
                        }
                    }
                    p.to=null;
                }
                if(p.wy>=beltRoom.y+beltRoom.h-RADIUS){respawn(p);continue;}
            }
            Cell current=map.locate(p.wx,p.wy);
            if(current!=null&&current!=p.cell){p.cell=current;arrive(p);}
            if(p.finish>=0)continue;
            double dx=0,dy=0;
            int direction=directions[p.id];
            if(human[p.id]){if(direction>=0){dx=DX[direction];dy=DY[direction];}}
            else{
                if(p.decisionWait<=0&&(p.to==null||Math.hypot(p.wx-(p.to.x+.5),p.wy-(map.cellY(p.to)+.5))<.09))p.to=botStep(p);
                if(p.to!=null){
                    double tx=p.to.x+.5,ty=map.cellY(p.to)+.5;
                    if(p.to.room==p.cell.room&&p.to.u!=p.cell.u&&Math.abs(p.wy-(map.cellY(p.cell)+.5))>.06){
                        ty=map.cellY(p.cell)+.5;tx=p.wx;
                    }
                    dx=tx-p.wx;dy=ty-p.wy;
                    double length=Math.hypot(dx,dy);if(length>0){dx/=length;dy/=length;}
                }
            }
            double move=dt*speed(p);
            double oldX=p.wx,oldY=p.wy;
            if(!blocked(p.wx+dx*move,p.wy,walls))p.wx+=dx*move;
            if(!blocked(p.wx,p.wy+dy*move,walls))p.wy+=dy*move;
            recordMotion(p,p.wx-oldX,p.wy-oldY,Math.hypot(p.wx-oldX,p.wy-oldY));
            Cell reached=map.locate(p.wx,p.wy);
            if(reached!=null&&reached!=p.cell){p.cell=reached;arrive(p);}
            if(Math.abs(dx)+Math.abs(dy)>0&&blocked(p.wx+dx*move,p.wy+dy*move,walls))p.think+=dt;else p.think=0;
            if(p.think>1.6){p.to=null;p.think=0;}
        }
    }
    private void arrive(Pilot p){
        if(!human[p.id]&&Track.degree(p.cell)>2)p.decisionWait=.12+random.nextDouble()*.12;
        p.visits.put(p.cell,p.visits.getOrDefault(p.cell,0)+1);
        for(int i=0;i<map.sensors.size();i++){
            Sensor sensor=map.sensors.get(i);
            if(p.cell.room==sensor.room&&p.cell.u==sensor.column&&i>p.checkpointIndex){
                p.checkpoint=p.cell;p.checkpointIndex=i;p.returnFlash=1.2;
            }
        }
        if(p.cell==map.rocket&&itemCooldown==0){p.boost=4;itemCooldown=7;}
        if(hazard(p))return;
        if(!human[p.id]&&map.switches.contains(p.cell)&&random.nextDouble()<.5)requestSwap(p.id);
        if(p.cell.room==map.goal.room&&p.cell.u==map.goal.room.w-1){p.finish=time;p.place=++finished;if(p.id==0&&!network)done=true;}
    }
    private boolean hazard(Pilot p){
        if(p.immunity>0)return false;
        for(Trap trap:map.traps)if(trap.cell==p.cell){
            trap.trigger();p.learnedTraps.add(p.cell);respawn(p);return true;
        }
        return false;
    }
    private void respawn(Pilot p){
        p.cell=p.checkpoint;p.wx=p.cell.x+.5;p.wy=p.cell.y+.5;
        p.to=null;p.exploreTarget=null;p.progress=0;p.boost=0;p.immunity=.6;p.returnFlash=1.2;p.falls++;
    }
    private Cell botStep(Pilot p){
        p.known.add(p.cell);
        for(Cell n:p.cell.next)if(n!=null)p.known.add(n);
        if(map.level!=1)return memoryStep(p);
        Map<Cell,Cell> previous=new LinkedHashMap<>();
        Map<Cell,Integer> distance=new HashMap<>();
        ArrayDeque<Cell> queue=new ArrayDeque<>();
        queue.add(p.cell);previous.put(p.cell,null);distance.put(p.cell,0);
        while(!queue.isEmpty()){
            Cell c=queue.remove();
            for(Cell n:c.next)if(n!=null&&p.known.contains(n)&&!knownDanger(p,n)&&!previous.containsKey(n)){
                previous.put(n,c);distance.put(n,distance.get(c)+1);queue.add(n);
            }
        }
        Cell target=null;double best=Double.POSITIVE_INFINITY;
        for(Cell c:previous.keySet())if(c!=p.cell){
            double score=distance.get(c)*.7+(map.width-1-c.x)*.25+p.visits.getOrDefault(c,0)*3+random.nextDouble()*.65;
            if(c==map.goal)score=-100;
            if(score<best){best=score;target=c;}
        }
        if(target==null)return null;
        while(previous.get(target)!=p.cell)target=previous.get(target);
        return target;
    }
    private Cell memoryStep(Pilot p){
        // Keep only passages discovered through exploration. A remembered
        // connection may temporarily close and reopen after a section moves.
        for(Cell c:p.known){
            Set<Cell> links=p.passages.computeIfAbsent(c,k->new LinkedHashSet<>());
            for(Cell n:c.next)if(n!=null&&p.known.contains(n))links.add(n);
        }
        Map<Cell,Cell> previous=new LinkedHashMap<>();
        Map<Cell,Integer> distance=new HashMap<>();
        ArrayDeque<Cell> queue=new ArrayDeque<>();
        queue.add(p.cell);previous.put(p.cell,null);distance.put(p.cell,0);
        while(!queue.isEmpty()){
            Cell c=queue.remove();
            for(Cell n:p.passages.getOrDefault(c,Collections.emptySet()))
                if(!knownDanger(p,n)&&!previous.containsKey(n)){
                    previous.put(n,c);distance.put(n,distance.get(c)+1);queue.add(n);
                }
        }
        Cell target=p.exploreTarget;
        if(previous.containsKey(map.goal))target=map.goal;
        else if(target==null||p.visits.containsKey(target)||!previous.containsKey(target)||knownDanger(p,target)){
            target=null;double best=Double.POSITIVE_INFINITY;
            for(Cell c:previous.keySet())if(c!=p.cell&&!p.visits.containsKey(c)){
                double score=distance.get(c)*.7+(map.width-1-c.x)*.15+random.nextDouble()*.6;
                if(score<best){best=score;target=c;}
            }
            if(target==null){
                for(Cell c:previous.keySet()){
                    boolean portal=false,forwardSeen=false;
                    if(c.room.label.isEmpty())portal=c.port[0];
                    else for(boolean port:c.port)portal|=port;
                    for(Cell n:p.passages.getOrDefault(c,Collections.emptySet()))
                        forwardSeen|=n.room.x>c.room.x;
                    if(!portal||forwardSeen)continue;
                    double score=distance.get(c)*.3+p.exitAttempts.getOrDefault(c,0)*8+(map.width-c.room.x)*.6;
                    if(score<best){best=score;target=c;}
                }
                if(target==p.cell){
                    if(p.exitWaitUntil==0)p.exitWaitUntil=time+4*(interval()+SHIFT_TIME)+.2;
                    if(time>=p.exitWaitUntil){p.exitAttempts.put(target,p.exitAttempts.getOrDefault(target,0)+1);p.exitWaitUntil=0;}
                    return null;
                }
            }
        }
        p.exploreTarget=target;
        if(target==null||target==p.cell)return null;
        p.exitWaitUntil=0;
        while(previous.get(target)!=p.cell)target=previous.get(target);
        for(Cell n:p.cell.next)if(n==target)return target;
        return null;
    }
    private boolean knownDanger(Pilot p,Cell c){
        if(p.learnedTraps.contains(c))return true;
        for(Trap trap:map.traps)if(trap.cell==c&&trap.revealed)return true;
        return false;
    }
    // Ranking estimates remaining route through valid corridor connections.
    // Include each mechanism state so the ranking does not disappear when
    // an entrance temporarily closes. Checkpoints and finish order take priority.
    private void buildRaceDistances(){
        Map<Cell,Set<Cell>> links=new HashMap<>();
        for(Cell c:map.cells)links.put(c,new HashSet<>());
        int states=map.level==1?map.height*5:4;
        for(int state=0;state<states;state++){
            if(map.level==1)map.slideTo(state*.2);else map.rebuild(state);
            for(Cell c:map.cells)for(Cell n:c.next)if(n!=null){links.get(c).add(n);links.get(n).add(c);}
        }
        map.rebuild(0);if(map.level==1)map.slideTo(0);
        ArrayDeque<Cell> queue=new ArrayDeque<>();
        for(Cell[] row:map.goal.room.tile){Cell c=row[map.goal.room.w-1];queue.add(c);raceDistance.put(c,0);}
        while(!queue.isEmpty()){
            Cell c=queue.remove();
            for(Cell n:links.get(c))if(!raceDistance.containsKey(n)){
                raceDistance.put(n,raceDistance.get(c)+1);queue.add(n);
            }
        }
    }
    Pilot[] standings(){
        Pilot[] order=racers.clone();
        Arrays.sort(order,(a,b)->{
            if(a.finish>=0||b.finish>=0){
                if(a.finish<0)return 1;if(b.finish<0)return -1;return Integer.compare(a.place,b.place);
            }
            int checkpoint=Integer.compare(b.checkpointIndex,a.checkpointIndex);
            if(checkpoint!=0)return checkpoint;
            int d=Integer.compare(raceDistance.getOrDefault(a.cell,100000),raceDistance.getOrDefault(b.cell,100000));
            if(d!=0)return d;
            return Integer.compare(a.id,b.id);
        });
        return order;
    }
    private void pulse(Pilot p){
        if(p.cooldown>0)return;
        for(Pilot other:racers){
            if(other==p||other.finish>=0)continue;
            boolean near=other.cell==p.cell;
            for(Cell n:p.cell.next)near|=n==other.cell;
            if(near&&Math.hypot(p.x()-other.x(),p.y()-other.y())<1.4){other.slow=1.4;p.cooldown=5;}
        }
    }
}
