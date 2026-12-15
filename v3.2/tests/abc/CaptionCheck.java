package abc;
import java.awt.*;import java.awt.image.*;
public class CaptionCheck {
 public static void main(String[] args){
  Graphics2D g=new BufferedImage(1360,760,BufferedImage.TYPE_INT_RGB).createGraphics();int count=0;
  for(String[] scene:StoryData.LINES)for(String line:scene){for(int size:new int[]{18,25,30}){
   g.setFont(new Font("SansSerif",Font.PLAIN,size));int width=line.startsWith("CENTRAL")?1135:1220,n=1;String row="";
   for(String word:line.split(" ")){if(g.getFontMetrics().stringWidth(row+word)>width&&!row.isEmpty()){n++;row="";}row+=word+" ";}
   if(552+(n-1)*(size+4)+g.getFontMetrics().getDescent()>657)throw new AssertionError("Legenda fora do painel: "+line);
   count++;
  }}g.dispose();System.out.println("OK: "+count+" combinações de legenda e tamanho cabem no painel.");
 }
}