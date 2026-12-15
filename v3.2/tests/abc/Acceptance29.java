package abc;
import java.util.*;import java.io.*;import java.nio.file.*;import static abc.Track.*;
/** Rule-level acceptance for the approved plaza/jungle variants and test selection. */
public class Acceptance29 {
 static int checks;static void ok(boolean condition,String m){checks++;if(!condition)throw new AssertionError(m);}
 static void tick(Race r,double seconds){for(int n=0;n<(int)Math.ceil(seconds/.01)&&!r.done;n++)r.tick(.01,-1,false);}
 static void here(Race.Pilot p,Cell c){p.cell=c;p.to=null;p.progress=0;p.immunity=0;p.wx=c.x+.5;p.wy=c.y+.5;}
 static void freeze(Race r){Arrays.fill(r.human,true);r.countdown=0;}
 public static void main(String[]args)throws Exception{
  Path output=Paths.get(args[0]);Files.createDirectories(output);System.setProperty("planalto.profile",output.resolve("acceptance29-profile.properties").toString());
  int[] order={0,2,1,4,5,13,3,6,9,8,11,7,10,14,12};ok(Arrays.equals(order,StoryData.LEVELS),"Campanha mantém a ordem");
  for(int seed=1;seed<=16;seed++)for(int lv:new int[]{6,14}){
   Track t=Track.playable(lv,seed),original=Track.playable(0,seed);ok(t.width==54&&t.height==11,"Labirinto ampliado, não miniatura");
   ok(t.width==original.width&&t.height==original.height,"Mesma área do labirinto original");
   for(Cell c:t.cells)for(int d=0;d<4;d++){Cell old=original.at(c.x,c.y);ok((c.next[d]==null)==(old.next[d]==null),"Mesmas conexões de corredores");}
   ok(t.traps.isEmpty()&&t.pits.isEmpty()&&t.challenge==null,"Sem armadilhas antigas nos modos novos");
   ok(!t.path(t.start[0],t.goal,null).isEmpty(),"Caminho até a chegada");
   if(t.mines!=null){ok(t.mines.all.size()>40,"Bombas distribuídas na pista longa");
    for(Cell c:t.mines.safe)ok(!t.mines.armed(c),"Rota inicial segura");
    // Every departure from the guaranteed line is guarded, while the line winds vertically.
    int turns=0;List<Cell> path=t.path(t.start[0],t.goal,null);
    for(int i=1;i<path.size();i++)if(path.get(i).y!=path.get(i-1).y)turns++;
    ok(turns>20,"Rota não é reta");
    for(Cell c:t.mines.safe)for(Cell n:c.next)if(n!=null&&!t.mines.safe.contains(n))ok(t.mines.armed(n),"Bifurcações fora da rota contêm minas");
   }
  }
  Race r=new Race(6,91,1);freeze(r);Race.Pilot me=r.racers[0];MineField.Mine mine=r.map.mines.all.get(0);Cell cp=me.checkpoint;here(me,mine.cell);r.arrive(me);
  ok(me.cell==cp&&me.falls==1,"Retorno imediato ao último checkpoint");ok(!mine.armed&&r.map.mines.detonated==1,"Bomba consumida uma vez, compartilhada");ok(me.immunity>.5&&me.to==null,"Proteção de respawn sem travar o personagem");ok(r.blasts.size()==1,"Efeito rápido de explosão");
  Race.Pilot rival=r.racers[1];here(rival,mine.cell);r.arrive(rival);ok(rival.falls==0,"Rival usa o atalho liberado");ok(r.map.mines.detonated==1,"Atalho não explode novamente");
  int direction=-1;for(int d=0;d<4;d++)if(me.cell.next[d]!=null)direction=d;double x=me.x(),y=me.y();r.tick(.02,direction,false);ok(Math.hypot(me.x()-x,me.y()-y)>.001,"Jogador anda enquanto pisca");
  tick(r,.5);ok(r.blasts.isEmpty(),"Explosão termina em menos de meio segundo");
  Race reset=new Race(6,91,1);ok(reset.map.mines.armed(reset.map.at(mine.cell.x,mine.cell.y)),"Reinício rearma a bomba");
  // A protected runner cannot save a checkpoint on an armed mine and respawn in a loop.
  for(MineField.Mine m:r.map.mines.all)for(Sensor sensor:r.map.sensors)if(m.armed&&m.cell.room==sensor.room&&m.cell.u==sensor.column){here(me,m.cell);me.immunity=.5;int before=me.checkpointIndex;r.arrive(me);ok(me.checkpointIndex==before,"Checkpoint nunca salvo em bomba armada");}
  Race plaza=new Race(14,91,1);freeze(plaza);here(plaza.racers[0],plaza.map.goal);plaza.racers[0].cell=plaza.map.at(plaza.map.width-2,plaza.map.height/2);
  plaza.time=24.99;ok(!plaza.elimination.warning(plaza),"Sem alerta precoce");plaza.time=25;ok(plaza.elimination.warning(plaza),"Alerta nos cinco segundos finais");double cut=plaza.elimination.nextCut;
  int last=plaza.elimination.last(plaza);Race.Pilot loser=plaza.racers[last];here(loser,plaza.map.at(plaza.map.width-3,5));ok(plaza.elimination.nextCut==cut,"Ultrapassar não reinicia o relógio");
  last=plaza.elimination.last(plaza);plaza.time=30;plaza.elimination.tick(plaza);ok(plaza.racers[last].eliminated&&plaza.elimination.cuts==1,"Corta quem está em último");ok(plaza.racers[last].place==4,"Primeiro eliminado fica em quarto");Cell eliminatedAt=plaza.racers[last].cell;tick(plaza,.4);ok(plaza.racers[last].cell==eliminatedAt,"Eliminado não volta nem anda");
  plaza.time=55;plaza.elimination.tick(plaza);ok(plaza.elimination.alive(plaza)==2,"Dois sobreviventes disputam a chegada");plaza.time=200;plaza.elimination.tick(plaza);ok(plaza.elimination.cuts==2&&!plaza.elimination.warning(plaza),"Sem corte na dupla final");
  Race human=new Race(14,91,1);freeze(human);for(int i=1;i<4;i++)here(human.racers[i],human.map.at(human.map.width-2,i));human.time=30;human.elimination.tick(human);ok(human.racers[0].eliminated&&human.done,"Eliminação do humano encerra a tentativa");
  Race finish=new Race(14,91,1);freeze(finish);finish.time=29.99;here(finish.racers[1],finish.map.goal);finish.arrive(finish.racers[1]);ok(finish.done&&finish.elimination.winner==1,"Chegada antecipada vence sem esperar corte");
  for(int lv:new int[]{6,14}){
   Race src=new Race(lv,91,1),dst=new Race(lv,91,1);freeze(src);if(lv==6){here(src.racers[0],src.map.mines.all.get(0).cell);src.arrive(src.racers[0]);}else{src.time=30;src.elimination.tick(src);}
   ByteArrayOutputStream bytes=new ByteArrayOutputStream();Net.writeState(new DataOutputStream(bytes),src);Net.readState(new DataInputStream(new ByteArrayInputStream(bytes.toByteArray())),dst);
   ok(dst.time==src.time&&dst.blasts.size()==src.blasts.size(),"Snapshot sincroniza estado e efeitos");
   if(lv==6)for(int i=0;i<src.map.mines.all.size();i++)ok(src.map.mines.all.get(i).armed==dst.map.mines.all.get(i).armed,"Minas consumidas iguais em todos os clientes");
   else{ok(dst.elimination.cuts==1,"Corte sincronizado");for(int i=0;i<4;i++)ok(src.racers[i].eliminated==dst.racers[i].eliminated,"Eliminados sincronizados");}
  }
  Game g=new Game();g.setSize(Game.W,Game.H);g.banter.enabled=false;long coins=g.profile.coins();for(int chapter=0;chapter<15;chapter++){g.story.menuAction(chapter+4);ok(g.page==Game.Page.RACE&&g.race.map.level==order[chapter],"Seleção direta do capítulo "+(chapter+1));}
  ok(g.profile.coins()==coins,"Testes não alteram saldo");g.story.menuAction(17);g.race.countdown=0;for(int i=1;i<4;i++)here(g.race.racers[i],g.race.map.at(g.race.map.width-2,i));g.race.time=29.999;g.advance(.02);ok(g.page==Game.Page.RESULT,"Tela de eliminado aberta pelo controlador real");g.act(0);ok(g.page==Game.Page.RACE&&g.race.map.level==14,"Repetir volta à mesma praça");
  System.out.println("OK: "+checks+" verificações de regras, geometria, estado compartilhado, seleção livre e repetição.");System.exit(0);
 }
}
