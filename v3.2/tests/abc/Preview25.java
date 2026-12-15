package abc;
import java.awt.*;import java.awt.image.*;import java.nio.file.*;import javax.imageio.*;
/** Shared renderer for verification of the actual game panel. */
public class Preview25 {
 static void save(Game game,Path path)throws Exception{BufferedImage im=new BufferedImage(Game.W,Game.H,BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();game.paint(g);g.dispose();ImageIO.write(im,"png",path.toFile());}
}
