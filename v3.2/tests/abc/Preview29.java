package abc;
import java.nio.file.*;import java.awt.*;import java.awt.event.KeyEvent;import java.awt.image.*;import javax.imageio.*;import java.util.*;import static abc.Track.*;
/** Frames are painted by Game after its real input/physics controller advances. */
public class Preview29 {
 static void save(Game g,Path p)throws Exception{BufferedImage im=new BufferedImage(1360,760,BufferedImage.TYPE_INT_RGB);Graphics2D z=im.createGraphics();g.paint(z);z.dispose();ImageIO.write(im,"png",p.toFile());}
 static void steer(Game g,Cell target){Race.Pilot p=g.race.racers[0];Cell to=p.to;if(to==null){java.util.List<Cell> path=g.race.map.path(p.cell,target,null);if(path.size()>1)to=path.get(1);}
  g.held.clear();if(to!=null){int dx=to.x-p.cell.x,dy=to.y-p.cell.y;g.held.add(dx>0?KeyEvent.VK_RIGHT:dx<0?KeyEvent.VK_LEFT:dy>0?KeyEvent.VK_DOWN:KeyEvent.VK_UP);}
 }
 public static void main(String[]args)throws Exception{
  Path root=Paths.get(args[0]);Files.createDirectories(root);System.setProperty("planalto.profile",root.resolve("preview.properties").toString());Game g=new Game();g.setSize(Game.W,Game.H);g.profile.choose(1);g.banter.enabled=false;
  for(int lv:new int[]{6,14}){Path dir=root.resolve(lv==6?"selva":"praca");Files.createDirectories(dir);g.seeds[lv]=91;g.start(lv);g.race.countdown=0;
   Cell target=g.race.map.goal;
   if(lv==6){int best=99999;for(MineField.Mine m:g.race.map.mines.all){int d=g.race.map.path(g.race.racers[0].cell,m.cell,null).size();if(d<best){best=d;target=m.cell;}}}
   int frames=0;double begin=lv==14?25:0,end=lv==14?33:9;
   while(g.race.time<end&&g.page==Game.Page.RACE){
    if(lv==6&&g.race.racers[0].falls>0)target=g.race.map.goal;
    // Wait near the start for the first portion of the plaza; then run for position.
    if(lv!=14||g.race.time>11)steer(g,target);else g.held.clear();
    g.advance(1./16);
    if(g.race.time>=begin){save(g,dir.resolve(String.format("frame-%03d.png",frames++)));if(frames==30)save(g,root.resolve(lv==6?"Campo-Minado-2.9.png":"Praca-da-Disputa-2.9.png"));}
   }
   save(g,root.resolve(lv==6?"Selva-estado-final.png":"Praca-estado-final.png"));
   System.out.println(Track.NAMES[lv]+": "+frames+" quadros; t="+g.race.time+"; explosões="+g.race.racers[0].falls+"; cortes="+(g.race.elimination==null?0:g.race.elimination.cuts)+"; tela="+g.page);
  }
  g.change(Game.Page.STORY_MENU);save(g,root.resolve("Todas-as-Fases-2.9.png"));System.exit(0);
 }
}
