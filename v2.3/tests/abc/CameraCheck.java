package abc;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
public class CameraCheck {
 public static void main(String[] args)throws Exception{
  Game g=new Game();g.setSize(Game.W,Game.H);
  for(int lv=0;lv<3;lv++){
   g.seeds[lv]=12;g.start(lv);g.race.countdown=0;
   Race.Pilot p=g.race.racers[0];p.cell=g.race.map.goal;p.wx=p.cell.x+.5;p.wy=p.cell.y+.5;
   BufferedImage img=new BufferedImage(Game.W,Game.H,BufferedImage.TYPE_INT_RGB);
   java.awt.Graphics2D graphics=img.createGraphics();g.paint(graphics);graphics.dispose();
   ImageIO.write(img,"png",new File(args[0]+"/finish-"+lv+".png"));
  }
 }
}
