package abc;
import java.awt.*;import java.awt.image.*;import java.nio.file.*;import javax.imageio.ImageIO;import java.util.Arrays;
public class OriginalMovement32 {
 static BufferedImage sprite(int who,int outfit,int facing,double phase,double effort){
  BufferedImage im=new BufferedImage(240,240,BufferedImage.TYPE_INT_ARGB);Graphics2D g=im.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);g.translate(120,160);g.scale(190,190);
  RunnerArt.Pose p=new RunnerArt.Pose();p.facing=facing;p.phase=phase;p.effort=effort;new RunnerArt().draw(g,who,outfit,p,0,0,0,0);g.dispose();return im;
 }
 static int[] pixels(BufferedImage im){return im.getRGB(0,0,240,240,null,0,240);}
 public static void main(String[] args)throws Exception{
  Path out=Paths.get(args[0]);Files.createDirectories(out.resolve("frames"));int checked=0;
  for(int who:ElectionTheme.PLAYABLE)for(int outfit=0;outfit<Outfits.count(who);outfit++)for(int face=0;face<4;face++){
   if(Arrays.equals(pixels(sprite(who,outfit,face,.2,1)),pixels(sprite(who,outfit,face,1.4,1))))throw new AssertionError("Sem movimento: "+who+"/"+outfit+"/"+face);
   if(!Arrays.equals(pixels(sprite(who,outfit,face,.2,0)),pixels(sprite(who,outfit,face,1.4,0))))throw new AssertionError("Anda parado");checked++;
  }
  String[] dirs={"Frente","Direita","Costas","Esquerda"};int[] faces={1,0,3,2};
  for(int f=0;f<48;f++){
   BufferedImage im=new BufferedImage(840,800,BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();g.setColor(new Color(245,243,229));g.fillRect(0,0,840,800);g.setColor(new Color(20,65,53));g.setFont(new Font("SansSerif",Font.BOLD,24));g.drawString("3.2 • Movimento original • "+dirs[f/12],25,35);
   for(int i=0;i<ElectionTheme.PLAYABLE.length;i++){int who=ElectionTheme.PLAYABLE[i],x=i%3*280,y=95+i/3*224;g.drawImage(sprite(who,0,faces[f/12],f%12*Math.PI/6,1),x+20,y-25,null);g.setColor(new Color(20,65,53));g.setFont(new Font("SansSerif",Font.BOLD,17));g.drawString(ElectionTheme.PEOPLE[who],x+35,y+216);}
   g.dispose();ImageIO.write(im,"png",out.resolve("frames/"+String.format("%03d.png",f)).toFile());
  }
  System.out.println("OriginalMovement32 OK: "+checked+" combinações de corredor, roupa e direção; movimento alterna e para ao ficar imóvel.");
 }
}
