package abc;
import java.nio.file.*;import java.awt.*;import java.awt.image.*;import javax.imageio.*;
/** Short frames from the actual controller and character renderer. */
public class Preview28{
 public static void main(String[]args)throws Exception{
  Path out=Paths.get(args[0]);Files.createDirectories(out);System.setProperty("planalto.profile",out.resolve("preview.properties").toString());Game g=new Game();g.setSize(Game.W,Game.H);g.profile.choose(1);g.candidate=1;g.start(0);g.race.countdown=0;g.race.untilShift=.8;g.race.human[0]=false;g.banter.enabled=false;
  Track.Room core=g.race.map.rooms.get(1);Race.Pilot me=g.race.racers[0];me.cell=core.tile[core.h/2][core.w/2];me.checkpoint=g.race.map.start[0];
  for(int f=0;f<48;f++){
   g.advance(1./16);BufferedImage image=new BufferedImage(1020,570,BufferedImage.TYPE_INT_RGB);Graphics2D z=image.createGraphics();z.scale(.75,.75);g.paint(z);z.dispose();ImageIO.write(image,"png",out.resolve(String.format("race-%03d.png",f)).toFile());
   image=new BufferedImage(1000,340,BufferedImage.TYPE_INT_RGB);z=image.createGraphics();z.setColor(Game.PAPER);z.fillRect(0,0,1000,340);z.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);z.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
   Game.text(z,"MESMA ARTE DO JOGO • BRAÇOS E PERNAS ARTICULADOS",30,34,20,true,Game.NAVY);
   String[] label={"DIREITA","FRENTE","ESQUERDA","COSTAS"};
   for(int d=0;d<4;d++){Graphics2D p=(Graphics2D)z.create();p.translate(125+d*250,224);p.scale(175,175);RunnerArt.Pose pose=RunnerArt.Pose.preview(f/16.,true);pose.facing=d;g.runnerArt.draw(p,1,3,pose,f/16.,0,0,0);p.dispose();Game.text(z,label[d],75+d*250,325,16,true,Game.NAVY);}
   z.dispose();ImageIO.write(image,"png",out.resolve(String.format("motion-%03d.png",f)).toFile());
  }
  System.out.println("OK: 48 quadros da corrida real e 48 quadros da mesma animação ampliada.");
 }
}
