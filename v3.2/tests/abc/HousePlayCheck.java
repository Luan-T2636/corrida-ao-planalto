package abc;
import java.util.*;import static abc.Track.*;
/** Finishes actual races while the same live agents and cameras run. */
public class HousePlayCheck {
 static int direction(Race r){Race.Pilot p=r.racers[0];Cell next=p.to;
  if(next==null){
   class Node{Cell c;double cost;Node(Cell c,double cost){this.c=c;this.cost=cost;}}
   Map<Cell,Double> cost=new HashMap<>();Map<Cell,Cell> prev=new HashMap<>();PriorityQueue<Node> queue=new PriorityQueue<>((a,b)->Double.compare(a.cost,b.cost));cost.put(p.cell,0.);prev.put(p.cell,null);queue.add(new Node(p.cell,0));
   while(!queue.isEmpty()){Node node=queue.remove();if(node.cost>cost.get(node.c))continue;if(node.c==r.map.goal)break;
    for(Cell n:node.c.next)if(n!=null&&!r.map.pits.contains(n)){double risk=0;
     for(Security.Guard g:r.security.guards)if(Math.hypot(g.x()-p.x(),g.y()-p.y())<8){double distance=Math.hypot(n.x+.5-g.x(),n.y+.5-g.y());if(distance<3&&r.security.line(g.x(),g.y(),n.x+.5,n.y+.5))risk+=(3-distance)*20;}
     double value=node.cost+1+risk;if(value<cost.getOrDefault(n,Double.POSITIVE_INFINITY)){cost.put(n,value);prev.put(n,node.c);queue.add(new Node(n,value));}
    }
   }
   if(!prev.containsKey(r.map.goal))return -1;next=r.map.goal;while(prev.get(next)!=p.cell){next=prev.get(next);if(next==null)return -1;}
   boolean alreadySeen=false;for(Security.Guard g:r.security.guards)alreadySeen|=r.security.sees(g.x(),g.y(),g.heading,Security.GUARD_VIEW,Math.PI/4,p);
   if(r.security.chasing(0)==0&&!alreadySeen&&r.security.watched(next.x+.5,next.y+.5))return -1;
  }
  if(next==null)return -1;return next.x>p.cell.x?0:next.x<p.cell.x?2:next.y>p.cell.y?1:3;
 }
 public static void main(String[]args){
  for(int seed=1;seed<=5;seed++){Race r=new Race(8,seed,1);r.countdown=0;int falls=0;double wait=0;for(int i=0;i<60000&&!r.done;i++){if(r.racers[0].falls>falls){falls=r.racers[0].falls;wait=r.time+.4+falls%5*.35;}r.tick(.01,r.time<wait?-1:direction(r),false);}
   if(r.racers[0].finish<0)throw new AssertionError("Humano não concluiu Casa Branca, mapa "+seed+", capturas "+r.security.captures);
   System.out.printf("Mapa %d: humano chegou em %.2f s, %d retornos; %d alertas de câmera, %d renovações.%n",seed,r.racers[0].finish,r.racers[0].falls,r.security.cameraAlerts,r.security.renewals);
  }
  for(int seed=1;seed<=3;seed++){Race r=new Race(8,seed,1);r.countdown=0;for(int i=0;i<60000&&r.finished<1;i++)r.tick(.01,-1,false);boolean bot=false;for(int i=1;i<4;i++)bot|=r.racers[i].finish>=0;if(!bot)throw new AssertionError("Bots não conseguiram concluir com patrulhas, mapa "+seed);System.out.printf("Mapa %d: bot chegou em %.2f s, com agentes ativos.%n",seed,r.time);}
  System.out.println("OK: cinco corridas humanas e três corridas de bots concluídas com perseguições e câmeras reais.");
 }
}
