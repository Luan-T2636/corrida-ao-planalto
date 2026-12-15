package abc;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;

/** Imports the supplied artwork. No body, face or garment is redrawn. */
final class ReferenceArt {
    static final BufferedImage SHOP=load("loja-aprovada.jpg");
    static final BufferedImage BRAZIL=load("colecao-brasileira.jpg");
    static final BufferedImage WORLD=load("colecao-nova.jpg");
    private static final BufferedImage[][] SPRITES=new BufferedImage[10][6];
    private static final BufferedImage[] PORTRAITS=new BufferedImage[10];
    private ReferenceArt(){}
    static BufferedImage load(String name){
        try(InputStream in=ReferenceArt.class.getResourceAsStream("/reference/"+name)){
            if(in!=null)return ImageIO.read(in);
        }catch(IOException e){throw new IllegalStateException(name,e);}
        try{return ImageIO.read(new File("resources/reference/"+name));}
        catch(IOException e){throw new IllegalStateException("Arte aprovada ausente: "+name,e);}
    }
    static BufferedImage portrait(int who){
        if(PORTRAITS[who]==null){
            int[] xs={84,230,377,522,663,805,947,1086,1227,1362};
            PORTRAITS[who]=importSprite(SHOP,xs[who],136,112,91);
        }
        return PORTRAITS[who];
    }
    static BufferedImage sprite(int who,int item){
        if(who<0||who>=10||item<0||item>=Outfits.count(who))throw new IllegalArgumentException("Figurino inexistente");
        if(SPRITES[who][item]!=null)return SPRITES[who][item];
        BufferedImage image;
        if(who==1){
            // These are the six exact figures in the chosen shop, including gala.
            int[][] r={{513,308,129,191},{1178,309,132,192},{1180,532,123,194},
                {141,298,274,447},{833,306,130,195},{835,530,121,197}};
            int[] q=r[item];image=importSprite(SHOP,q[0],q[1],q[2],q[3]);
        }else if(who<=4){
            int row=who==0?1:who==2?2:who==3?3:4;
            int[] top={95,354,614,855,1077},bottom={323,582,827,1045,1232};
            int[] left={179,387,588,808,1028},right={346,572,772,992,1225};
            image=importSprite(BRAZIL,left[item],top[row],right[item]-left[item],bottom[row]-top[row]);
        }else{
            int row=who-5;
            int[] top={109,354,598,831,1041},bottom={312,564,794,1002,1221};
            int left=20+(int)Math.round(item*206.5);
            image=importSprite(WORLD,left,top[row],179,bottom[row]-top[row]);
        }
        return SPRITES[who][item]=image;
    }
    // Texture import: a connected backdrop is discarded; all foreground RGB
    // pixels come directly from the JPEG supplied by the user.
    static BufferedImage importSprite(BufferedImage source,int sx,int sy,int w,int h){
        BufferedImage out=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=out.createGraphics();g.drawImage(source,-sx,-sy,null);g.dispose();
        boolean[] removed=new boolean[w*h];int[] queue=new int[w*h];int end=0,at=0;
        for(int y=0;y<h;y++)for(int x=0;x<w;x++)if(x==0||x==w-1||y==0||y==h-1){
            int i=y*w+x;if(backdrop(out.getRGB(x,y))&&!removed[i]){removed[i]=true;queue[end++]=i;}
        }
        while(at<end){int i=queue[at++],x=i%w,y=i/w;
            for(int d=0;d<4;d++){int a=x+Track.DX[d],b=y+Track.DY[d];
                if(a<0||b<0||a>=w||b>=h)continue;int n=b*w+a;
                if(!removed[n]&&backdrop(out.getRGB(a,b))){removed[n]=true;queue[end++]=n;}
            }
        }
        // Some reference cards have a thin grey rule immediately above the hair.
        // It belongs to the card, not to the character texture.
        for(int y=0;y<Math.min(16,h);y++){
            int grey=0;
            for(int x=0;x<w;x++){int rgb=out.getRGB(x,y),r=(rgb>>16)&255,gg=(rgb>>8)&255,b=rgb&255;
                if(r>120&&gg>120&&b>100&&r<222&&gg<222&&b<222&&Math.max(r,Math.max(gg,b))-Math.min(r,Math.min(gg,b))<45)grey++;}
            if(grey>w*.75)for(int x=0;x<w;x++)removed[y*w+x]=true;
        }
        // Discard card borders and neighbouring labels, keeping the connected figure.
        int[] component=new int[w*h];int best=0,bestSize=0,number=0;
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            int start=y*w+x;if(removed[start]||component[start]!=0)continue;
            number++;at=0;end=1;queue[0]=start;component[start]=number;
            while(at<end){int i=queue[at++],a=i%w,b=i/w;
                for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){
                    int nx=a+dx,ny=b+dy;if(nx<0||nx>=w||ny<0||ny>=h)continue;int n=ny*w+nx;
                    if(!removed[n]&&component[n]==0){component[n]=number;queue[end++]=n;}
                }
            }
            if(end>bestSize){best=number;bestSize=end;}
        }
        for(int i=0;i<removed.length;i++)removed[i]|=component[i]!=best;
        int l=w,t=h,r=-1,b=-1;
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            if(removed[y*w+x])out.setRGB(x,y,0);
            else {l=Math.min(l,x);t=Math.min(t,y);r=Math.max(r,x);b=Math.max(b,y);}
        }
        if(r<l)throw new IllegalStateException("Recorte vazio da referência");
        return out.getSubimage(l,t,r-l+1,b-t+1);
    }
    private static boolean backdrop(int rgb){
        int r=(rgb>>16)&255,g=(rgb>>8)&255,b=rgb&255;
        return r>205&&g>200&&b>145&&Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))<110;
    }
    static void fit(Graphics2D g,BufferedImage image,double x,double y,double w,double h){
        double scale=Math.min(w/image.getWidth(),h/image.getHeight());
        int iw=(int)Math.round(image.getWidth()*scale),ih=(int)Math.round(image.getHeight()*scale);
        g.drawImage(image,(int)Math.round(x+(w-iw)/2),(int)Math.round(y+h-ih),iw,ih,null);
    }
}
