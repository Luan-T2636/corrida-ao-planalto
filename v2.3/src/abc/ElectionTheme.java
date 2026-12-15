package abc;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

/** Cosmetic artwork only. All passable cells remain owned by Track. */
final class ElectionTheme {
    // Keep legacy IDs so existing wardrobes and saved profiles remain valid.
    static final String[] PEOPLE={"Lula","Bolsonaro","Augusto Cury","Renan Santos","Xandão","Donald Trump","Dilma Rousseff","Flávio Bolsonaro","Vladimir Putin","Xi Jinping"};
    static final int[] PLAYABLE={0,1,2,3,5,6,7,8,9};
    static final String[] COUNTRIES={"Brasil","Brasil","Brasil","Brasil","Brasil","Estados Unidos","Brasil","Brasil","Rússia","China"};
    static final String[] STAGES={"Praça da Virada","Avenida da Campanha","Plenário dos Atalhos"};
    static final Color[] ACCENTS={c("C64747"),c("267F4B"),c("287B94"),c("B78A27"),c("48516A"),c("385D95"),c("A93850"),c("3C7548"),c("636E91"),c("9F362F")};
    static final Color GRASS=c("B8CCA5"),HEDGE=c("365D42"),GOLD=c("AE792C");
    static final BufferedImage[] HEADS=loadHeads();
    static boolean playable(int who){for(int n:PLAYABLE)if(n==who)return true;return false;}
    static int freeCharacter(boolean[] used,boolean preferRenan){
        if(preferRenan&&!used[3])return 3;
        for(int who:PLAYABLE)if(!used[who])return who;
        throw new IllegalStateException("Sem personagem livre");
    }
    static BufferedImage[] loadHeads(){
        BufferedImage[] heads=new BufferedImage[PEOPLE.length];
        BufferedImage original=Game.image("cabecas");
        for(int i=0;i<4;i++){
            BufferedImage atlas=original;
            int columns=2,index=i;
            int w=atlas.getWidth()/columns,h=atlas.getHeight()/2;
            BufferedImage cell=atlas.getSubimage(index%columns*w,index/columns*h,w,h);
            int l=w,r=-1,t=h,b=-1;
            for(int y=0;y<h;y++)for(int x=0;x<w;x++)if((cell.getRGB(x,y)>>>24)>35){l=Math.min(l,x);r=Math.max(r,x);t=Math.min(t,y);b=Math.max(b,y);}
            if(r<l||b<t)throw new IllegalStateException("Retrato ausente: "+PEOPLE[i]);
            heads[i]=cell.getSubimage(l,t,r-l+1,b-t+1);
        }
        // Use the exact five approved portraits. Keep the original four assets unchanged.
        BufferedImage approved=Game.image("cabecas-aprovadas");
        for(int i=0;i<5;i++){
            int left=i*approved.getWidth()/5,right=(i+1)*approved.getWidth()/5;
            heads[i+5]=isolatedPortrait(approved,left,0,right-left,approved.getHeight());
        }
        // The original announcer is retained from the first character sheet.
        BufferedImage legacy=Game.image("candidatos");
        BufferedImage announcer=new BufferedImage(245,268,BufferedImage.TYPE_INT_ARGB);
        Graphics2D ag=announcer.createGraphics();
        Path2D outline=new Path2D.Double();
        outline.moveTo(120,2);outline.curveTo(58,0,14,30,17,109);
        outline.lineTo(5,119);outline.lineTo(12,161);outline.lineTo(29,171);
        outline.curveTo(36,222,69,256,122,262);
        outline.curveTo(174,261,211,225,216,172);
        outline.lineTo(231,160);outline.lineTo(240,119);outline.lineTo(225,109);
        outline.curveTo(226,36,185,2,120,2);outline.closePath();
        ag.clip(outline);ag.drawImage(legacy,-638,-517,null);ag.dispose();heads[4]=announcer;
        return heads;
    }
    // Rendering import: discard only the connected white background, without redrawing pixels.
    static BufferedImage isolatedPortrait(BufferedImage source,int sx,int sy,int w,int h){
        BufferedImage cell=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=cell.createGraphics();g.drawImage(source,-sx,-sy,null);g.dispose();
        boolean[] outside=new boolean[w*h];int[] queue=new int[w*h];int count=0,at=0;
        for(int y=0;y<h;y++)for(int x=0;x<w;x++)if(x==0||y==0||x==w-1||y==h-1){
            int rgb=cell.getRGB(x,y);if(whiteBackdrop(rgb)){outside[y*w+x]=true;queue[count++]=y*w+x;}
        }
        while(at<count){int index=queue[at++],x=index%w,y=index/w;
            for(int d=0;d<4;d++){int nx=x+(d==0?1:d==1?-1:0),ny=y+(d==2?1:d==3?-1:0);
                if(nx<0||ny<0||nx>=w||ny>=h)continue;int n=ny*w+nx;
                if(!outside[n]&&whiteBackdrop(cell.getRGB(nx,ny))){outside[n]=true;queue[count++]=n;}
            }
        }
        int l=w,r=-1,t=h,b=-1;
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            if(outside[y*w+x])cell.setRGB(x,y,0);
            else {l=Math.min(l,x);r=Math.max(r,x);t=Math.min(t,y);b=Math.max(b,y);}
        }
        if(r<l)throw new IllegalStateException("Retrato aprovado vazio");
        return cell.getSubimage(l,t,r-l+1,b-t+1);
    }
    static boolean whiteBackdrop(int rgb){return ((rgb>>16)&255)>215&&((rgb>>8)&255)>215&&(rgb&255)>215;}
    static String shortName(int who){return new String[]{"Lula","Bolsonaro","A. Cury","Renan","Alexandre","Trump","Dilma","Flávio","Putin","Xi"}[who];}
    static Color c(String s){return Game.color(s);}
    void person(Graphics2D g,int who,int x,int y,int w,int h){
        BufferedImage image=HEADS[who];double scale=Math.min(w/(double)image.getWidth(),h/(double)image.getHeight());
        int iw=(int)(image.getWidth()*scale),ih=(int)(image.getHeight()*scale);
        g.drawImage(image,x+(w-iw)/2,y+(h-ih)/2,iw,ih,null);
    }
    static void star(Graphics2D g,double x,double y,double r,double angle){
        Path2D p=new Path2D.Double();
        for(int i=0;i<10;i++){double a=angle+i*Math.PI/5,rr=i%2==0?r:r*.39;double xx=x+Math.cos(a)*rr,yy=y+Math.sin(a)*rr;if(i==0)p.moveTo(xx,yy);else p.lineTo(xx,yy);}
        p.closePath();g.fill(p);
    }
    static void flag(Graphics2D original,int who,double x,double y,double height){
        Graphics2D g=(Graphics2D)original.create();g.translate(x,y);g.scale(height/20,height/20);
        if(who==5){
            g.setColor(Color.WHITE);g.fill(new Rectangle2D.Double(0,0,30,20));g.setColor(c("B52338"));
            for(int i=0;i<13;i+=2)g.fill(new Rectangle2D.Double(0,i*20./13,30,20./13));
            g.setColor(c("254875"));g.fill(new Rectangle2D.Double(0,0,13,20.*7/13));g.setColor(Color.WHITE);
            for(int row=0;row<9;row++)for(int col=0;col<(row%2==0?6:5);col++)star(g,1.1+col*2.15+(row%2)*1.05,1+row*1.05,.43,-Math.PI/2);
        }else if(who==8){
            g.setColor(Color.WHITE);g.fill(new Rectangle2D.Double(0,0,30,20));g.setColor(c("2456A1"));g.fill(new Rectangle2D.Double(0,20./3,30,20./3));g.setColor(c("C83A42"));g.fill(new Rectangle2D.Double(0,40./3,30,20./3));
        }else if(who==9){
            g.setColor(c("D22D31"));g.fill(new Rectangle2D.Double(0,0,30,20));g.setColor(c("FFDE50"));star(g,5,5,3,-Math.PI/2);
            for(double[] point:new double[][]{{10,2},{12,4},{12,7},{10,9}})star(g,point[0],point[1],1,Math.atan2(5-point[1],5-point[0]));
        }else{
            g.setColor(c("237F43"));g.fill(new Rectangle2D.Double(0,0,30,20));g.setColor(c("F6D34D"));
            Path2D diamond=new Path2D.Double();diamond.moveTo(15,2);diamond.lineTo(28,10);diamond.lineTo(15,18);diamond.lineTo(2,10);diamond.closePath();g.fill(diamond);
            g.setColor(c("255B9B"));g.fill(new Ellipse2D.Double(9.5,4.5,11,11));g.setColor(Color.WHITE);g.setStroke(new BasicStroke(1));g.draw(new QuadCurve2D.Double(10,8,15,7,20,11));
        }
        g.setColor(new Color(30,45,40,80));g.setStroke(new BasicStroke(.6f));g.draw(new Rectangle2D.Double(0,0,30,20));g.dispose();
    }
    static void name(Graphics2D g,int who,double x,double baseline,int size,boolean bold,Color color){
        double height=Math.max(11,size*.68);flag(g,who,x,baseline-height+1,height);
        Game.text(g,PEOPLE[who],x+height*1.5+7,baseline,size,bold,color);
    }
    static void ground(Graphics2D g,Track t){
        g.setColor(GRASS);g.fill(new Rectangle2D.Double(-1,-1,t.width+6,t.height+2));
        for(int x=-1;x<t.width+5;x+=2){
            bush(g,x+.25,-.35,.37);bush(g,x+.8,t.height+.32,.36);
        }
    }
    static void bush(Graphics2D g,double x,double y,double r){
        g.setColor(HEDGE);g.fill(new Ellipse2D.Double(x-r,y-r,2*r,2*r));
        g.setColor(c("709767"));g.fill(new Ellipse2D.Double(x-r*.65,y-r*.85,1.1*r,1.05*r));
    }
    static void floor(Graphics2D g,int x,int y,int w,int h,boolean moving){
        g.setColor(moving?c("F1D399"):c("EEE5CE"));g.fillRect(x,y,w,h);
        g.setStroke(new BasicStroke(.018f));
        for(int row=0;row<h;row++)for(int col=0;col<w;col++){
            double xx=x+col,yy=y+row;
            int hash=Math.floorMod((x+col)*31+(y+row)*17,13);
            g.setColor(moving?c("E4C489"):hash<3?c("E3DAC3"):c("E9E0CB"));
            g.fill(new Rectangle2D.Double(xx+.025,yy+.025,.95,.95));
            g.setColor(moving?c("D8B16A"):c("D3CAB3"));
            g.draw(new Rectangle2D.Double(xx+.025,yy+.025,.95,.95));
            if(!moving&&hash==5){
                Graphics2D p=(Graphics2D)g.create();p.translate(xx+.68,yy+.66);p.rotate(-.3);
                p.setColor(c("FAF7EC"));p.fill(new Rectangle2D.Double(-.12,-.17,.24,.32));
                p.setColor(c("B5BAA6"));p.setStroke(new BasicStroke(.018f));
                p.draw(new Line2D.Double(-.07,-.07,.06,-.07));p.draw(new Line2D.Double(-.07,0,.06,0));p.dispose();
            }
        }
    }
    static void wall(Graphics2D g,boolean moving,double x,double y,double xx,double yy,double thick){
        g.setStroke(new BasicStroke((float)(thick+.075),BasicStroke.CAP_SQUARE,BasicStroke.JOIN_MITER));
        g.setColor(moving?c("855B24"):c("264331"));g.draw(new Line2D.Double(x,y,xx,yy));
        g.setStroke(new BasicStroke((float)(thick+.018),BasicStroke.CAP_BUTT,BasicStroke.JOIN_MITER));
        g.setColor(moving?c("C89A49"):c("5D8451"));g.draw(new Line2D.Double(x,y,xx,yy));
        if(!moving){
            g.setColor(c("92AA6C"));g.setStroke(new BasicStroke(.032f));
            for(double a=.18;a<.9;a+=.33){
                double px=x+(xx-x)*a,py=y+(yy-y)*a;
                g.draw(new Line2D.Double(px-.025,py-.025,px+.025,py+.025));
            }
        }
    }
    static void ballotBox(Graphics2D g,double x,double y,double size,boolean active){
        Graphics2D z=(Graphics2D)g.create();z.translate(x,y);z.scale(size,size);
        z.setColor(c("304437"));z.fill(new RoundRectangle2D.Double(-.42,-.36,.84,.7,.09,.09));
        z.setColor(c("F7F5E9"));z.fill(new RoundRectangle2D.Double(-.37,-.32,.74,.61,.07,.07));
        z.setColor(active?c("2F9867"):c("B38D40"));z.fill(new Rectangle2D.Double(-.28,-.22,.31,.24));
        z.setColor(c("7F8B7C"));
        for(int i=0;i<3;i++)for(int j=0;j<3;j++)z.fill(new Rectangle2D.Double(.12+i*.058,-.2+j*.07,.035,.035));
        z.setColor(active?c("53AE73"):c("D4BC70"));z.fill(new Rectangle2D.Double(-.28,.09,.55,.1));
        z.dispose();
    }
    static void planalto(Graphics2D g,Track t){
        double x=t.width+.35,y=t.height*.35,w=3.1,h=2.8;
        g.setColor(c("BACBAD"));g.fill(new RoundRectangle2D.Double(x-.1,y-.35,w+.3,h+.85,.3,.3));
        g.setColor(c("7799A0"));g.fill(new Rectangle2D.Double(x,y+.35,w,h*.62));
        g.setColor(c("F8F6E9"));g.fill(new Rectangle2D.Double(x-.12,y+.18,w+.24,.16));
        g.fill(new Rectangle2D.Double(x-.12,y+2.15,w+.24,.14));
        for(int i=0;i<5;i++){
            double px=x+.15+i*.6;
            Path2D column=new Path2D.Double();column.moveTo(px,y+.3);
            column.curveTo(px+.27,y+.9,px+.27,y+1.5,px,y+2.18);
            column.lineTo(px+.16,y+2.18);column.curveTo(px+.5,y+1.5,px+.5,y+.9,px+.16,y+.3);
            column.closePath();g.fill(column);
        }
        g.setColor(c("D2C09C"));g.fill(new Rectangle2D.Double(x+.3,y+2.3,w-.6,.18));
        g.fill(new Rectangle2D.Double(x+.1,y+2.5,w-.2,.18));
        g.setColor(c("386F4B"));g.fill(new Rectangle2D.Double(x+1.3,y-.57,.55,.3));
        g.setColor(c("E6C253"));Path2D flag=new Path2D.Double();
        flag.moveTo(x+1.36,y-.42);flag.lineTo(x+1.57,y-.54);flag.lineTo(x+1.78,y-.42);flag.lineTo(x+1.57,y-.3);flag.closePath();g.fill(flag);
    }
    void candidateCard(Graphics2D g,int who,int x,int y,int w,boolean selected,String role){
        g.setColor(selected?ACCENTS[who]:c("D5D7C6"));g.fillRoundRect(x,y,w,114,12,12);
        g.setColor(selected?c("FFF1D0"):c("FAF8EE"));g.fillRoundRect(x+2,y+2,w-4,110,10,10);
        person(g,who,x+2,y+4,101,101);
        Game.text(g,PEOPLE[who],x+100,y+41,who==2||who==3?13:16,true,Game.NAVY);
        Game.text(g,role,x+100,y+66,12,true,ACCENTS[who]);
        if(who<3)Game.text(g,selected?"SELECIONADO":"TECLA "+(who+4),x+100,y+91,10,true,Game.MUTED);
    }
}
