package abc;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
/** Integration: click every visible runner, preserve purchases, and verify fixed vertical framing. */
public class FittingRoomCheck {
 static int checks;
 static void check(boolean b,String why){checks++;if(!b)throw new AssertionError(why);}
 static BufferedImage paint(Game game){BufferedImage im=new BufferedImage(Game.W,Game.H,BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();game.paint(g);g.dispose();return im;}
 public static void main(String[] args)throws Exception{
  Path out=Paths.get(args[0]);Files.createDirectories(out);Path profile=out.resolve("profile.properties");Files.deleteIfExists(profile);System.setProperty("planalto.profile",profile.toString());
  Game game=new Game();game.setSize(Game.W,Game.H);game.act(2);
  for(int i=0;i<ElectionTheme.PLAYABLE.length;i++){
   paint(game);Rectangle target=game.hits.get(18+i);check(!target.isEmpty(),"Runner visible "+i);
   for(int j=0;j<game.hits.size();j++)if(j!=18+i&&!game.hits.get(j).isEmpty())check(!target.intersects(game.hits.get(j)),"Runner click does not overlap another action");
   java.awt.event.MouseEvent e=new java.awt.event.MouseEvent(game,java.awt.event.MouseEvent.MOUSE_PRESSED,0,0,target.x+target.width/2,target.y+target.height/2,1,false);
   game.act(game.hit(e));int who=ElectionTheme.PLAYABLE[i];
   check(game.page==Game.Page.WARDROBE&&game.candidate==who,"Runner switches in place");
   check(new Profile(profile).character()==who,"Selection saved");
   game.shopOutfit=3;ImageIO.write(paint(game),"png",out.resolve("loja-"+who+".png").toFile());
  }
  for(int lv=0;lv<3;lv++){
   game.seeds[lv]=12;game.start(lv);game.race.animation=-1;game.banter.enabled=false;
   Race.Pilot p=game.race.racers[0];p.wy=.5;p.to=null;BufferedImage top=paint(game);
   p.wy=game.race.map.height-.5;BufferedImage bottom=paint(game);
   // A remote patch of track is identical when the player only moves vertically.
   for(int y=191;y<621;y++)for(int x=600;x<700;x++)check(top.getRGB(x,y)==bottom.getRGB(x,y),"No vertical camera drift, track "+lv);
   ImageIO.write(bottom,"png",out.resolve("camera-"+lv+".png").toFile());
  }
  System.out.println("OK: "+checks+" checks of visible selection, persistence and stable vertical framing.");
 }
}
