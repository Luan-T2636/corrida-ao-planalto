package abc;

import java.util.*;
import java.awt.geom.Rectangle2D;
import static abc.Track.*;

public class RulesCheck {
    private static int checks;
    private static void check(boolean ok,String message){
        checks++;
        if(!ok)throw new AssertionError(message);
    }
    private static List<Cell> safePath(Track t,Cell start,Cell goal){
        Set<Cell> seen=new HashSet<>();
        ArrayDeque<Cell> queue=new ArrayDeque<>();
        queue.add(start);seen.add(start);
        while(!queue.isEmpty()){
            Cell c=queue.remove();
            if(c==goal)return Arrays.asList(start,goal);
            for(Cell n:c.next)if(n!=null&&!t.pits.contains(n)&&!isTrap(t,n)&&seen.add(n))queue.add(n);
        }
        return Collections.emptyList();
    }
    private static boolean isTrap(Track t,Cell c){
        for(Trap trap:t.traps)if(trap.cell==c)return true;
        return false;
    }
    public static void main(String[] args)throws Exception{
        java.lang.reflect.Constructor<Track> base=Track.class.getDeclaredConstructor(int.class,long.class,boolean.class);
        base.setAccessible(true);
        for(int level=0;level<3;level++)for(int seed=1;seed<=20;seed++){
            Race r=new Race(level,seed);r.countdown=0;Track t=r.map;
            Track original=base.newInstance(level,(long)seed,false);
            check(t.height==original.height+4,"Altura ampliada");
            for(int i=0;i<original.rooms.size();i++){
                Room old=original.rooms.get(i),grown=t.rooms.get(i);
                for(int y=0;y<old.h;y++)for(int x=0;x<old.w;x++)for(int d=0;d<4;d++){
                    int nx=x+DX[d],ny=y+DY[d];
                    if(nx<0||ny<0||nx>=old.w||ny>=old.h)continue;
                    boolean nearTrap=false;
                    for(Trap trap:t.traps)if(trap.cell.room==grown&&Math.abs(trap.cell.u-x)<=1&&Math.abs(trap.cell.v-y)<=1)nearTrap=true;
                    if(!nearTrap)check(old.tile[y][x].inside[d]==grown.tile[y][x].inside[d],"Corredor original preservado");
                }
            }
            for(int phase=0;phase<4;phase++){
                t.rebuild(phase);
                Set<Cell> placed=new HashSet<>();
                for(int y=0;y<t.height;y++)for(int x=0;x<t.width;x++)
                    check(t.at(x,y)!=null&&placed.add(t.at(x,y)),"Mapa preenchido, sem sobreposições");
                for(Cell c:t.start)check(!safePath(t,c,t.goal).isEmpty(),"Rota segura até a chegada");
                for(Room room:t.rooms)if(!room.label.isEmpty())
                    check((level==2?room.h*2:room.h)==t.height,"Peças móveis ocupam a altura");
            }
            t.rebuild(0);
            check(r.interval()==4,"Espera de quatro segundos");
            if(level!=1){
                for(boolean inside:new boolean[]{false,true}){
                    Race.Pilot p=r.racers[0];Room room=t.rooms.get(inside?1:0);
                    Cell from=null;int direction=0;
                    for(Cell[] row:room.tile)for(Cell c:row)for(int d=0;d<4;d++)
                        if(c.next[d]!=null&&c.next[d].room==room){from=c;direction=d;}
                    p.cell=from;p.to=null;p.progress=0;r.animation=.05;r.untilShift=0;
                    r.tick(.01,direction,false);
                    check(p.to!=null&&p.progress>0,"Movimento durante rotação/troca");
                }
                r.animation=-1;t.rebuild(0);
            }
            if(level==0){
                check(t.traps.size()>=8&&t.traps.size()<=12,"Quantidade moderada de armadilhas distribuídas");
                for(Trap trap:t.traps){
                    Race.Pilot p=r.racers[0];p.immunity=0;
                    trap.active=0;trap.revealed=false;
                    check(!trap.revealed,"Armadilha começa escondida");
                    Cell from=null;int direction=-1;
                    for(int d=0;d<4;d++)if(trap.cell.next[d]!=null&&trap.cell.next[d].room==trap.cell.room){from=trap.cell.next[d];direction=(d+2)%4;}
                    check(from!=null,"Entrada real da armadilha");
                    p.cell=from;p.to=null;p.progress=0;int falls=p.falls;
                    for(int step=0;step<40&&p.falls==falls;step++)r.tick(.01,direction,false);
                    check(trap.revealed&&trap.active>0&&p.falls==falls+1,"Espinho revela e retorna ao checkpoint");
                }
            }
            if(level==1){
                Race.Pilot p=r.racers[0];Room belt=t.rooms.get(1);
                t.slideTo(.4);boolean swept=false;
                for(Rectangle2D.Double wall:t.walls()){
                    if(wall.width<.9||wall.getCenterX()<belt.x+.3||wall.getCenterX()>belt.x+belt.w-.3||wall.getMaxY()>t.height-2)continue;
                    double x=wall.getCenterX(),y=wall.getMaxY()+Race.RADIUS+.004;
                    if(r.blocked(x,y,t.walls()))continue;
                    p.wx=x;p.wy=y;p.cell=t.locate(x,y);int falls=p.falls;
                    r.tick(.01,-1,false);
                    check(p.falls==falls&&p.wy>y,"Contato empurra sem matar");
                    swept=true;break;
                }
                check(swept,"Contato móvel exercitado");
                Sensor sensor=t.sensors.get(0);Cell safe=sensor.room.tile[3][sensor.column];
                p.checkpoint=safe;p.checkpointIndex=0;p.wx=belt.x+2.5;p.wy=t.height-.1;p.cell=belt.tile[t.height-1][2];int falls=p.falls;
                r.tick(.01,-1,false);
                check(p.falls==falls+1&&p.cell==safe,"Fundo retorna ao último sensor");
                t.slideTo(t.height-.001);r.tick(.01,-1,false);
                check(t.slide<.02,"Esteira recircula usando altura nova");
            }
            if(level==2){
                Race.Pilot p=r.racers[0];p.cell=t.switches.get(0);p.to=null;r.animation=-1;
                check(r.canSwap(p),"Placa disponível");
                r.requestSwap(0);r.tick(.01,-1,false);
                check(r.animation>=0,"E antecipa troca real");
                for(int i=0;i<120;i++)r.tick(.01,-1,false);
                check(t.phase>0,"Encaixes trocados no modelo");
                check(!r.canSwap(p),"Recarga bloqueia repetição imediata");
            }
            r.animation=-1;r.untilShift=100;t.rebuild(0);
            if(level==1)t.slideTo(0);
            Race.Pilot human=r.racers[0];
            human.checkpointIndex=-1;human.checkpoint=t.start[0];human.slow=0;human.boost=0;
            for(int index=0;index<t.sensors.size();index++){
                Sensor sensor=t.sensors.get(index);Cell entry=null,from=null;
                for(Cell[] row:sensor.room.tile){
                    Cell c=row[sensor.column];
                    if(c.next[2]!=null){entry=c;from=c.next[2];}
                }
                check(entry!=null,"Sensor intercepta corredor utilizável");
                human.cell=from;human.to=null;human.progress=0;human.immunity=0;
                if(level==1){human.wx=entry.x-.01;human.wy=entry.y+.5;}
                for(int step=0;step<40&&human.checkpointIndex<index;step++)r.tick(.01,0,false);
                check(human.checkpointIndex==index&&human.checkpoint.room==sensor.room,"Cruzar sensor salva retorno");
            }
            r.racers[2].finish=1;r.racers[2].place=1;
            r.racers[1].finish=2;r.racers[1].place=2;
            check(r.standings()[0].id==2&&r.standings()[1].id==1,"Ordem de chegada");
        }
        System.out.println("OK: "+checks+" verificações de geometria, rotas e regras.");
    }
}
