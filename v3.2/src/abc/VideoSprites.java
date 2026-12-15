package abc;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;

/** Real extracted animation frames. Missing costumes/views keep the existing rig. */
final class VideoSprites {
    static final Properties INDEX=new Properties();
    static final Map<String,Clip> CACHE=new HashMap<>();
    static {try(InputStream in=VideoSprites.class.getResourceAsStream("/animations/index.properties")){
        if(in!=null)INDEX.load(in);
    }catch(IOException e){throw new IllegalStateException("Índice de animações",e);}}
    static final class Clip {
        final BufferedImage[] frames; final double scale; final int idle;
        Clip(String key,int count)throws IOException{
            frames=new BufferedImage[count];int height=0,quiet=0,minWidth=Integer.MAX_VALUE;
            for(int i=0;i<count;i++){
                String path="/animations/"+key.replace('.','/')+"/"+String.format(java.util.Locale.ROOT,"%02d.png",i);
                try(InputStream in=VideoSprites.class.getResourceAsStream(path)){
                    if(in==null)throw new IOException("Quadro ausente: "+path);
                    BufferedImage im=frames[i]=ImageIO.read(in);if(im==null||im.getWidth()!=256||im.getHeight()!=256)throw new IOException("Quadro inválido: "+path);
                    int top=256,bottom=0,left=256,right=0;
                    for(int y=0;y<256;y++)for(int x=0;x<256;x++)if((im.getRGB(x,y)>>>24)>128){top=Math.min(top,y);bottom=Math.max(bottom,y);if(y>170){left=Math.min(left,x);right=Math.max(right,x);}}
                    height=Math.max(height,bottom-top+1);if(right-left<minWidth){minWidth=right-left;quiet=i;}
                }
            }
            scale=1.10/Math.max(1,height);idle=quiet;
        }
    }
    static boolean available(int who,int outfit,int direction){return INDEX.containsKey(who+"."+outfit+"."+direction);}
    static boolean hasAny(int who,int outfit){for(int d=0;d<4;d++)if(available(who,outfit,d))return true;return false;}
    static Clip clip(int who,int outfit,int direction){
        String key=who+"."+outfit+"."+direction;if(!INDEX.containsKey(key))return null;
        if(!CACHE.containsKey(key))try{CACHE.put(key,new Clip(key,Integer.parseInt(INDEX.getProperty(key))));}
        catch(IOException|RuntimeException e){throw new IllegalStateException("Animação inválida: "+key,e);}
        return CACHE.get(key);
    }
    static boolean draw(Graphics2D original,int who,int outfit,RunnerArt.Pose p,double time,double boost,double slow,double returned){
        int direction=p.facing;boolean mirror=false;Clip c=clip(who,outfit,direction);
        if(c==null&&(direction==0||direction==2)){c=clip(who,outfit,direction==0?2:0);mirror=c!=null;}
        if(c==null)return false;
        double phase=p.phase/(Math.PI*2);int index=p.effort>.15?(int)Math.floor((phase-Math.floor(phase))*c.frames.length):c.idle;
        Graphics2D g=(Graphics2D)original.create();
        g.setColor(new Color(35,49,42,48));g.fill(new Ellipse2D.Double(-.23,.345,.46,.09));
        if(boost>0&&p.effort>.1){g.setColor(new Color(229,173,42,170));g.setStroke(new BasicStroke(.025f));for(int i=0;i<3;i++)g.draw(new Line2D.Double(-.3,.05+i*.07,-.5,.05+i*.07));}
        Graphics2D art=(Graphics2D)g.create();
        art.translate(0,.40);art.rotate(Math.sin(p.stumble/.30*Math.PI)*.13);
        art.scale(mirror?-c.scale:c.scale,c.scale);art.translate(-128,-230);
        art.drawImage(c.frames[index],0,0,null);art.dispose();
        if(slow>0){g.setColor(new Color(212,146,34,220));g.setStroke(new BasicStroke(.025f));g.draw(new Arc2D.Double(-.3,-.78,.6,.16,(time*250)%360,225,Arc2D.OPEN));}
        if(returned>0){g.setColor(new Color(46,153,110,(int)(150*Math.min(1,returned))));g.setStroke(new BasicStroke(.025f));g.draw(new Ellipse2D.Double(-.28-returned*.07,.33,.56+returned*.14,.13));}
        g.dispose();return true;
    }
}
