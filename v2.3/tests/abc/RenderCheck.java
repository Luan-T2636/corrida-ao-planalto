package abc;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import javax.imageio.ImageIO;
import java.io.File;
public class RenderCheck {
 public static void main(String[] args)throws Exception{
  Game game=new Game();game.setSize(Game.W,Game.H);
  for(int level=0;level<3;level++){
   game.seeds[level]=12;game.start(level);game.race.countdown=0;
   for(int i=0;i<480;i++)game.race.tick(.01,-1,false);
   BufferedImage image=new BufferedImage(Game.W,Game.H,BufferedImage.TYPE_INT_RGB);
   Graphics2D g=image.createGraphics();game.paint(g);g.dispose();
   ImageIO.write(image,"png",new File(args[0]+"/map-"+level+".png"));
  }
 }
}
