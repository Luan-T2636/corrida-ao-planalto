package abc;
import java.nio.file.*;import java.awt.*;import java.awt.event.KeyEvent;import java.awt.image.*;import javax.imageio.*;import java.util.*;import static abc.Track.*;
/** Automated demonstrations painted by the delivered Game, never an AI screenshot. */
public class Preview30 {
 static int frame;static Path root;
 static void save(Game g,Path p)throws Exception{BufferedImage im=new BufferedImage(1360,760,BufferedImage.TYPE_INT_RGB);Graphics2D z=im.createGraphics();g.paint(z);z.dispose();ImageIO.write(im,"png",p.toFile());}
 static int direct(Race r){Race.Pilot p=r.racers[0];Cell next=p.to;if(next==null){java.util.List<Cell> route=HouseCheck.safe(r.map,p.cell,r.map.goal);if(route.size()>1)next=route.get(1);}return next==null?-1:next.x>p.cell.x?0:next.x<p.cell.x?2:next.y>p.cell.y?1:3;}
 static void input(Game g,int d){g.held.clear();if(d>=0)g.held.add(new int[]{KeyEvent.VK_RIGHT,KeyEvent.VK_DOWN,KeyEvent.VK_LEFT,KeyEvent.VK_UP}[d]);}
 static void next(Game g,int d)throws Exception{input(g,d);g.advance(1./16);save(g,root.resolve("frames").resolve(String.format("frame-%03d.png",frame++)));}
 public static void main(String[]args)throws Exception{
  root=Paths.get(args[0]);Files.createDirectories(root.resolve("frames"));System.setProperty("planalto.profile",root.resolve("preview.properties").toString());Game g=new Game();g.setSize(Game.W,Game.H);g.profile.choose(1);g.seeds[8]=91;g.banter.enabled=false;g.start(8);g.race.countdown=0;
  for(int i=0;i<80;i++){next(g,direct(g.race));if(i==15)save(g,root.resolve("Patrulha-Casa-Branca-3.0.png"));}
  g.start(8);g.race.countdown=0;g.race.time=12;Race r=g.race;java.util.List<Cell> route=HouseCheck.safe(r.map,r.map.start[0],r.map.goal);int index=Math.min(30,route.size()/2);HouseCheck.here(r.racers[0],route.get(index));
  HouseCheck.guard(r.security.guards[0],route.get(index-4));HouseCheck.guard(r.security.guards[1],route.get(index-6));r.security.pursue(r.security.guards[0],0);r.security.pursue(r.security.guards[1],0);
  boolean captured=false;for(int i=0;i<112;i++){next(g,i<48?direct(r):-1);if(i==20)save(g,root.resolve("Perseguicao-Casa-Branca-3.0.png"));captured|=r.racers[0].falls>0;}
  if(!captured)throw new AssertionError("Demonstração não registrou captura real");save(g,root.resolve("Retorno-a-Largada-3.0.png"));
  System.out.println("Prévia: "+frame+" quadros reais; "+r.security.renewals+" renovações; "+r.security.captures+" capturas; humano voltou à largada sem encerrar a corrida.");
  g.start(8);g.race.countdown=0;HouseCheck.here(g.race.racers[0],g.race.map.at(49,5));g.advance(.02);save(g,root.resolve("Entrada-Casa-Branca-3.0.png"));g.change(Game.Page.STORY_MENU);save(g,root.resolve("Todas-as-Fases-3.0.png"));System.exit(0);
 }
}
