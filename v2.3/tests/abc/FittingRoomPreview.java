package abc;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
/** Frames rendered from the running game UI, with deterministic selection inputs. */
public class FittingRoomPreview {
 static void frame(Game game,Path output)throws Exception{
  BufferedImage full=new BufferedImage(Game.W,Game.H,BufferedImage.TYPE_INT_RGB);Graphics2D g=full.createGraphics();game.paint(g);g.dispose();
  if(output.toString().endsWith("loja-provador.png")){ImageIO.write(full,"png",output.toFile());return;}
  BufferedImage small=new BufferedImage(1020,570,BufferedImage.TYPE_INT_RGB);g=small.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);g.drawImage(full,0,0,1020,570,null);g.dispose();ImageIO.write(small,"png",output.toFile());
 }
 public static void main(String[] args)throws Exception{
  Path out=Paths.get(args[0]),frames=out.resolve("frames");Files.createDirectories(frames);
  System.setProperty("planalto.profile",out.resolve("preview-profile.properties").toString());
  Game game=new Game();game.setSize(Game.W,Game.H);game.candidate=1;game.shopOutfit=3;game.change(Game.Page.WARDROBE);game.previewRun=false;
  frame(game,out.resolve("loja-provador.png"));
  for(int n=0;n<54;n++){
   game.uiTime=n/6.;game.previewRun=true;game.candidate=ElectionTheme.PLAYABLE[(n/6)%9];game.shopOutfit=n/3%4;
   frame(game,frames.resolve(String.format("%03d.png",n)));
  }
 }
}
