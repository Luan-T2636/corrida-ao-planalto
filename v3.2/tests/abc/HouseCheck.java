package abc;
import java.util.*;import java.io.*;import java.nio.file.*;import static abc.Track.*;
/** Behavioural tests for detection, cycle renewal, capture, routing, geometry and controller integration. */
public class HouseCheck {
 static int checks;static void ok(boolean b,String m){checks++;if(!b)throw new AssertionError(m);}
 static void here(Race.Pilot p,Cell c){p.cell=c;p.to=null;p.progress=0;p.wx=c.x+.5;p.wy=c.y+.5;p.immunity=0;p.finish=-1;}
 static void guard(Security.Guard g,Cell c){g.cell=c;g.to=null;g.progress=0;g.mode=Security.PATROL;g.target=-1;g.destination=null;g.route=Collections.emptyList();}
 static Race fresh(long seed){Race r=new Race(8,seed,1);r.countdown=0;Arrays.fill(r.human,true);for(int i=1;i<4;i++)r.racers[i].finish=999;for(Security.Camera c:r.security.cameras)c.cooldown=1e9;return r;}
 static List<Cell> safe(Track t,Cell from,Cell goal){Map<Cell,Cell> prev=new HashMap<>();ArrayDeque<Cell> q=new ArrayDeque<>();q.add(from);prev.put(from,null);while(!q.isEmpty()){Cell c=q.remove();if(c==goal)break;for(Cell n:c.next)if(n!=null&&!t.pits.contains(n)&&!prev.containsKey(n)){prev.put(n,c);q.add(n);}}if(!prev.containsKey(goal))return Collections.emptyList();LinkedList<Cell> route=new LinkedList<>();for(Cell c=goal;c!=null;c=prev.get(c))route.addFirst(c);return route;}
 public static void main(String[]args)throws Exception{
  for(int seed=1;seed<=12;seed++){Race r=fresh(seed);Track t=r.map,base=Track.playable(0,seed);
   ok(t.width==54&&t.height==11,"Labirinto ampliado preservado");ok(t.sensors.isEmpty(),"Nenhum checkpoint");ok(t.pits.size()==3&&t.traps.size()==3,"Poucos buracos, sem perigos antigos");
   for(Trap trap:t.traps)ok(trap.kind==Trap.Kind.HOLE&&trap.hint,"Buracos visíveis sem espinhos");
   for(Cell c:t.cells)for(int d=0;d<4;d++)ok((c.next[d]==null)==(base.at(c.x,c.y).next[d]==null),"Paredes e corredores originais");
   for(Cell start:t.start)ok(!safe(t,start,t.goal).isEmpty(),"Chegada alcançável sem cair");
   ok(r.security.guards.length==3&&r.racers.length==4,"Agentes separados dos quatro corredores");
   for(Security.Camera c:r.security.cameras)ok(c.cell.next[3]==null,"Câmera montada em parede real");
  }
  Race r=fresh(91);Security s=r.security;Security.Guard a=s.guards[0];Race.Pilot p=r.racers[0];Cell left=null,right=null;
  outer:for(Cell c:r.map.cells)if(c.x>8&&c.x<30)for(int d=0;d<4;d++){Cell n=r.map.at(c.x+DX[d],c.y+DY[d]);if(n!=null&&c.next[d]==null&&!r.map.pits.contains(c)&&!r.map.pits.contains(n)){left=c;right=n;break outer;}}
  ok(left!=null,"Parede para testar visão");guard(a,left);here(p,right);ok(!s.line(a.x(),a.y(),p.x(),p.y()),"Parede bloqueia detecção inicial");s.pursue(a,0);int before=s.renewals;
  for(int i=0;i<200;i++){a.to=a.cell;a.progress=0;r.time+=.01;s.tick(.01);if(i<199)ok(a.mode==Security.CHASE,"Não desiste ao virar uma esquina durante o ciclo");}
  ok(a.mode==Security.CHASE&&s.renewals==before+1&&a.remaining>1.99,"Renova aos dois segundos mesmo atrás da parede");
  here(p,r.map.at(a.cell.x+8,a.cell.y));a.remaining=.01;a.to=a.cell;a.progress=0;r.time+=.02;s.tick(.02);ok(a.mode==Security.PATROL&&a.target==-1,"Fora do raio volta à patrulha");
  // Identical cell integration must preserve the gap when both run straight.
  boolean straight=false;
  find:for(int seed=1;seed<=20;seed++){Race q=fresh(seed);for(Cell c:q.map.cells)if(c.x<30)for(int d=0;d<4;d++){
   List<Cell> row=new ArrayList<>();row.add(c);Cell n=c;for(int i=0;i<7;i++){n=n.next[d];if(n==null||q.map.pits.contains(n))break;row.add(n);}if(row.size()<7)continue;
   Security.Guard g=q.security.guards[0];guard(g,row.get(0));here(q.racers[0],row.get(2));q.security.pursue(g,0);double gap=Math.hypot(g.x()-q.racers[0].x(),g.y()-q.racers[0].y());
   for(int i=0;i<40;i++)q.tick(.01,d,false);
   ok(Math.abs(Math.hypot(g.x()-q.racers[0].x(),g.y()-q.racers[0].y())-gap)<.03,"Mesmo ritmo de corrida: sem ganho escondido do guarda");straight=true;break find;
  }}ok(straight,"Trecho reto de teste encontrado");
  r=fresh(91);s=r.security;p=r.racers[0];a=s.guards[0];Cell destination=r.map.at(15,5);here(p,destination);p.checkpoint=r.map.at(30,5);p.checkpointIndex=3;guard(a,destination);s.pursue(a,0);s.pursue(s.guards[1],0);s.contact(a);
  ok(p.cell==r.map.start[0]&&p.checkpoint==r.map.start[0]&&p.checkpointIndex== -1,"Captura sempre volta à largada");ok(p.immunity>0&&p.falls==1&&!r.done,"Respawn curto, corrida continua");ok(s.chasing(0)==0,"Todos os agentes soltam o alvo que retornou");
  int dir=0;while(p.cell.next[dir]==null)dir++;double x=p.x(),y=p.y();r.tick(.02,dir,false);ok(Math.hypot(p.x()-x,p.y()-y)>.01,"Pode andar enquanto protegido");
  r=fresh(91);p=r.racers[0];here(p,r.map.pits.get(0));r.arrive(p);ok(p.cell==r.map.start[0]&&p.falls==1,"Buraco também retorna à largada");
  // Same capture and base-speed rule for a bot and a human.
  r=fresh(91);r.human[2]=false;p=r.racers[2];here(p,r.map.at(22,5));a=r.security.guards[0];guard(a,p.cell);r.security.pursue(a,2);ok(Math.abs(r.normalSpeed(p)-3.8)<1e-8,"Perseguidor usa velocidade normal do alvo, sem copiar bônus");r.security.contact(a);ok(p.cell==r.map.start[2]&&p.falls==1,"Bot capturado também recomeça");
  // A camera signals a nearby agent; it does not itself respawn the player.
  r=fresh(91);s=r.security;Security.Camera camera=s.cameras[0];camera.cooldown=0;Cell seen=camera.cell;int direction=0;while(seen.next[direction]==null)direction++;here(r.racers[0],seen.next[direction]);r.time=0;for(int i=0;i<30;i++){r.time+=.01;s.tick(.01);}
  ok(s.cameraAlerts>0&&camera.alertUntil>0,"Câmera detecta pelo cone real");ok(r.racers[0].falls==0,"Câmera não captura instantaneamente");boolean investigating=false;for(Security.Guard g:s.guards)investigating|=g.mode!=Security.PATROL;ok(investigating,"Câmera mobiliza um agente próximo");
  // Agents cover multiple corridors and stay on connected edges, avoiding holes.
  r=fresh(91);s=r.security;for(Race.Pilot who:r.racers)who.finish=999;List<Set<Cell>> visited=new ArrayList<>();for(int i=0;i<3;i++)visited.add(new HashSet<>());
  for(int i=0;i<10000;i++){r.time+=.01;s.tick(.01);for(Security.Guard g:s.guards){visited.get(g.id).add(g.cell);ok(!r.map.pits.contains(g.cell),"Guarda contorna buracos");if(g.to!=null){boolean joined=false;for(Cell n:g.cell.next)joined|=n==g.to;ok(joined,"Guarda nunca atravessa parede");}}}
  for(Set<Cell> set:visited)ok(set.size()>20,"Patrulha circula por muitos corredores");
  // Alternative routes must be real graph alternatives, not teleports.
  r=fresh(91);s=r.security;boolean alternate=false;
  find:for(Cell c:r.map.cells)if(Track.degree(c)>=3)for(Cell goal:r.map.cells)if(Math.abs(c.x-goal.x)+Math.abs(c.y-goal.y)<8&&Math.abs(c.x-goal.x)+Math.abs(c.y-goal.y)>3){Security.Guard first=s.guards[0],second=s.guards[1];guard(first,c);guard(second,c);s.pursue(first,0);s.pursue(second,0);first.route=s.route(first,goal);List<Cell> other=s.route(second,goal);if(first.route.size()>2&&other.size()>2&&first.route.get(1)!=other.get(1)){alternate=true;break find;}}
  ok(alternate,"Dois agentes escolhem rotas distintas onde há alternativa");
  // New state survives the exact protocol used by clients.
  Race dst=new Race(8,91,1);s.pursue(s.guards[0],0);s.pursue(s.guards[1],0);s.guards[0].remaining=.53;s.cameras[0].alertUntil=3;s.captures=2;s.effects.add(new Security.Capture(10,4,0,0));
  ByteArrayOutputStream bytes=new ByteArrayOutputStream();Net.writeState(new DataOutputStream(bytes),r);Net.readState(new DataInputStream(new ByteArrayInputStream(bytes.toByteArray())),dst);ByteArrayOutputStream copy=new ByteArrayOutputStream();Net.writeState(new DataOutputStream(copy),dst);ok(Arrays.equals(bytes.toByteArray(),copy.toByteArray()),"Snapshot preserva agentes, alvos, ciclos, câmeras e efeitos");
  Path out=Paths.get(args[0]);Files.createDirectories(out);System.setProperty("planalto.profile",out.resolve("house-check.properties").toString());Game game=new Game();game.setSize(Game.W,Game.H);game.profile.choose(1);game.story.menuAction(13);ok(game.race.security!=null&&game.story.chapter==9,"Capítulo 10 selecionável sem desbloquear anteriores");
  System.out.println("OK: "+checks+" verificações da Casa Branca: geometria, 2 s, sensor, velocidade, captura, câmeras, patrulha, rotas, rede e seleção.");System.exit(0);
 }
}
