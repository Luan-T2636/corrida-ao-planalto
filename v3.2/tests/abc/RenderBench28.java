package abc;
import java.nio.file.*;import java.awt.*;import java.awt.image.*;import java.util.*;
public class RenderBench28{
 public static void main(String[]a)throws Exception{
  Path out=Paths.get(a[0]);Files.createDirectories(out);System.setProperty("planalto.profile",out.resolve("bench.properties").toString());Game game=new Game();game.setSize(Game.W,Game.H);BufferedImage image=new BufferedImage(Game.W,Game.H,BufferedImage.TYPE_INT_RGB);
  for(int level=0;level<15;level++){
   game.start(level);game.race.countdown=0;game.race.untilShift=.3;
   long[] timing=new long[90];
   for(int i=-20;i<90;i++){long start=System.nanoTime();game.advance(1./60);Graphics2D g=image.createGraphics();game.paint(g);g.dispose();if(i>=0)timing[i]=(System.nanoTime()-start)/1000000;}
   Arrays.sort(timing);System.out.println((level+1)+" median="+timing[45]+"ms p95="+timing[85]+"ms");
  }
 }
}
