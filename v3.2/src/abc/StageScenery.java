package abc;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.*;
import static abc.Track.*;

/** World-space scenery. Props are confined to blocked cells or outside the course.
 * Every moving feature reads the exact state used by StageRules collisions. */
final class StageScenery {
    static final BufferedImage ATLAS=loadAtlas();
    static final BufferedImage[] PROPS=slice();
    static final Color STONE=Game.color("EAE2CA"), INK=Game.color("244039"), GOLD=Game.color("D6A94C");
    static final String[] LOCATIONS={"BRASÍLIA • CIRCUITO DE RUA","PLANALTO • ALA DE EVENTOS","AEROPORTO • EMBARQUE","A BORDO • ÁREA DE SERVIÇO","TRILHA • FLORESTA","CASA BRANCA • ENCONTRO"};
    static final int[] DEFAULT_CHAPTER={0,2,1,6,3,4,7,11,9,8,12,10,14,5,13};
    final Track map;
    final java.util.Map<String,BufferedImage> surfaces=new java.util.HashMap<>();
    final java.util.List<Prop> props=new ArrayList<>();
    static final class Prop {
        final int image;final double x,y,w,h;final boolean exterior;
        Prop(int image,double x,double y,double w,double h,boolean exterior){this.image=image;this.x=x;this.y=y;this.w=w;this.h=h;this.exterior=exterior;}
    }
    StageScenery(Track t){map=t;buildProps();}
    static BufferedImage loadAtlas(){try{
        java.net.URL url=StageScenery.class.getResource("/story/props-2.7.png");
        if(url==null)throw new IllegalStateException("Arte dos ambientes ausente");
        return javax.imageio.ImageIO.read(url);
    }catch(java.io.IOException e){throw new IllegalStateException("Não foi possível ler a arte dos ambientes",e);}}
    static BufferedImage[] slice(){BufferedImage[] result=new BufferedImage[24];int w=ATLAS.getWidth()/6,h=ATLAS.getHeight()/4;
        for(int i=0;i<24;i++)result[i]=ATLAS.getSubimage(i%6*w,i/6*h,w,h);return result;}
    static void sprite(Graphics2D g,int id,double x,double y,double w,double h){
        BufferedImage p=PROPS[id];AffineTransform a=AffineTransform.getTranslateInstance(x,y);a.scale(w/p.getWidth(),h/p.getHeight());g.drawImage(p,a,null);
    }
    static void apply(Track t,int chapter){
        t.chapter=chapter;t.environment=StoryData.ENV[chapter];t.scenery=new StageScenery(t);
    }
    static void defaults(Track t){apply(t,DEFAULT_CHAPTER[t.level]);}
    static Color ink(String c){return Game.color(c);}
    static Color floorColor(Track t){
        switch(t.environment){case 0:return t.chapter==13?ink("657078"):ink("73818A");case 1:return t.chapter==12?ink("D4DFDC"):ink("F0E9D6");case 2:return ink("DCE3DF");case 3:return ink("C7CFCE");case 4:return ink("B69B66");default:return ink("F1EBD8");}
    }
    static void label(Graphics2D g,String value,double x,double y,double size,Color color){Graphics2D z=(Graphics2D)g.create();z.setColor(color);z.setFont(new Font("SansSerif",Font.BOLD,12).deriveFont((float)size));z.drawString(value,(float)x,(float)y);z.dispose();}
    static void stroke(Graphics2D g,Color c,double x,double y,double xx,double yy,double width){g.setColor(c);g.setStroke(new BasicStroke((float)width,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(new Line2D.Double(x,y,xx,yy));}
    static boolean water(Track t){return t.environment==4&&t.chapter==8;}
    boolean blockedRectangle(int x,int y,int w,int h){
        if(x<0||y<0||x+w>map.width||y+h>map.height)return false;
        for(int b=y;b<y+h;b++)for(int a=x;a<x+w;a++){Cell c=map.at(a,b);if(c==null||Track.degree(c)>0)return false;}return true;
    }
    void buildProps(){
        int env=map.environment;int[] ids=env==0?new int[]{0,1,3,5,1,4}:env==1?new int[]{6,7,9,6,9,7}:env==2?new int[]{15,17,14,16,17,14}:env==3?new int[]{12,12,13,12,14,12}:env==4?new int[]{18,19,22,19,21,18}:new int[]{7,10,9,7,9,11};
        if(env==5&&map.chapter==10)ids=new int[]{3,7,19,4,22,5};
        if(env==5&&map.chapter==11)ids=new int[]{15,9,9,7,15,9};
        // Roofs, booths, windows and columns frame the course without using walkable floor.
        for(int x=0,index=0;x<map.width;x+=4,index++){
            if(env==3)continue;
            props.add(new Prop(ids[index%ids.length],x-.1,-1.13,2.05,1.05,true));
            props.add(new Prop(ids[(index+2)%ids.length],x+1,map.height+.05,1.75,1.05,true));
        }
        if(map.challenge==null)return;
        boolean[][] occupied=new boolean[map.height][map.width];
        for(int y=0;y+2<=map.height;y++)for(int x=6;x+2<=map.width-6;x++){
            if(!blockedRectangle(x,y,2,2))continue;
            boolean clear=true;for(int b=y;b<y+2;b++)for(int a=x;a<x+2;a++)if(occupied[b][a])clear=false;
            if(!clear)continue;
            int id;
            if(env==3)id=map.chapter==5?14:(x/3+y)%5==0?13:12;
            else if(env==4)id=water(map)?(x/4+y)%3==0?22:19:ids[(x+y)%ids.length];
            else id=ids[(x/3+y)%ids.length];
            props.add(new Prop(id,x+.08,y+.08,1.84,1.84,false));
            for(int b=y;b<y+2;b++)for(int a=x;a<x+2;a++)occupied[b][a]=true;
        }
    }
    static void ground(Graphics2D g,Track t,double time){
        int env=t.environment;Color base=env==3?ink("9CB4BF"):env==4?ink("3C8D89"):env==2?ink("ADBDBB"):env==1||env==5?ink("AFC2AB"):ink("91AA78");
        g.setColor(base);g.fill(new Rectangle2D.Double(-3,-2,t.width+8,t.height+4));
        if(env==0){
            g.setColor(ink("56636A"));g.fill(new Rectangle2D.Double(-2,-1.5,t.width+6,1.4));g.fill(new Rectangle2D.Double(-2,t.height+.1,t.width+6,1.4));
            for(int x=-1;x<t.width+4;x+=3){stroke(g,ink("EBCB68"),x,-.75,x+1,-.75,.045);stroke(g,ink("EBCB68"),x,t.height+.75,x+1,t.height+.75,.045);}
        }else if(env==4){
            g.setColor(new Color(188,232,217,100));g.setStroke(new BasicStroke(.025f));
            for(int x=-1;x<t.width+4;x+=3)for(double y:new double[]{-.8,t.height+.65})g.draw(new Arc2D.Double(x+Math.sin(time*.6)*.1,y,1.1,.2,0,180,Arc2D.OPEN));
        }else if(env==3){
            g.setColor(ink("E6ECEC"));g.fill(new RoundRectangle2D.Double(-.45,-.65,t.width+.9,t.height+1.3,1.1,1.1));
            for(int x=1;x<t.width;x+=3){g.setColor(ink("446477"));g.fill(new RoundRectangle2D.Double(x,-.42,.72,.30,.15,.15));g.fill(new RoundRectangle2D.Double(x,t.height+.12,.72,.30,.15,.15));g.setColor(ink("C6E7EE"));g.fill(new RoundRectangle2D.Double(x+.07,-.38,.55,.19,.1,.1));g.fill(new RoundRectangle2D.Double(x+.07,t.height+.17,.55,.19,.1,.1));}
            if(t.chapter==5){g.setColor(ink("66855A"));g.fill(new Rectangle2D.Double(-3,-2,t.width+8,.65));}
        }
        if(t.scenery!=null)for(Prop p:t.scenery.props)if(p.exterior)sprite(g,p.image,p.x,p.y,p.w,p.h);
        if(t.chapter==12){g.setColor(new Color(232,246,246,135));g.setStroke(new BasicStroke(.025f));for(int x=-1;x<t.width+3;x+=2){double yy=(time*1.4+x)%1.1;g.draw(new Line2D.Double(x,-1.15+yy,x-.12,-.85+yy));g.draw(new Line2D.Double(x,t.height+.05+yy,x-.12,t.height+.35+yy));}}
        // Signs are outside the floor and remain upright during a core rotation.
        g.setColor(ink("244D40"));g.fill(new RoundRectangle2D.Double(.10,-.45,5.9,.38,.07,.07));
        label(g,LOCATIONS[env],.24,-.18,.18,Color.WHITE);
    }
    static void tile(Graphics2D g,Track t,double x,double y,boolean moving){
        if(t.staticVariant()){ModernScenes.tile(g,t,x,y);return;}
        int env=t.environment,hash=Math.floorMod((int)x*31+(int)y*17,13);Color base=floorColor(t);
        if(env==0&&moving){base=ink("E5CD91");}
        if(env==1&&moving){base=hash%3==0?ink("9CB6A1"):ink("ACC3AC");}
        if(env==4)base=water(t)?ink("BB925D"):ink("B9A171");
        g.setColor(hash<3?base.darker().brighter():base);g.fill(new Rectangle2D.Double(x,y,1,1));
        g.setColor(new Color(63,78,57,env==4?40:22));g.setStroke(new BasicStroke(.018f));g.draw(new Rectangle2D.Double(x+.025,y+.025,.95,.95));
        if(env==0&&!moving){
            // Road paving, kerbs and subtle surface wear replace the bare rectangle.
            g.setColor(new Color(37,53,59,24));g.fill(new Ellipse2D.Double(x+.2,y+.17,.05,.03));g.fill(new Ellipse2D.Double(x+.7,y+.8,.04,.02));
            if(((int)x+(int)y)%4==0){stroke(g,new Color(245,215,121,90),x+.32,y+.50,x+.65,y+.50,.035);}
            if(hash==3){g.setColor(ink("88958C"));g.draw(new Ellipse2D.Double(x+.35,y+.36,.28,.28));g.draw(new Line2D.Double(x+.36,y+.5,x+.60,y+.5));}
        }else if(env==1||env==5){
            g.setColor(new Color(255,255,255,78));g.draw(new Line2D.Double(x+.12,y+.84,x+.83,y+.14));
            if(env==5&&hash==4){g.setColor(ink("C4B681"));g.fill(new Rectangle2D.Double(x+.45,y+.45,.1,.1));}
        }else if(env==3){
            g.setColor(new Color(255,255,255,60));g.draw(new Line2D.Double(x+.05,y+.12,x+.95,y+.12));
        }else if(env==4){
            if(water(t)||t.chapter==7){
                g.setColor(ink("8A663E"));for(double b=.18;b<1;b+=.24)g.draw(new Line2D.Double(x+.04,y+b,x+.96,y+b));
                g.fill(new Ellipse2D.Double(x+.12,y+.13,.04,.04));g.fill(new Ellipse2D.Double(x+.84,y+.84,.04,.04));
            }else {g.setColor(new Color(100,75,38,50));g.fill(new Ellipse2D.Double(x+.2,y+.3,.13,.07));g.fill(new Ellipse2D.Double(x+.7,y+.7,.09,.05));}
        }
    }
    static void wall(Graphics2D g,Track t,boolean moving,double x,double y,double xx,double yy){
        if(t.staticVariant()){ModernScenes.wall(g,t,x,y,xx,yy);return;}
        int env=t.environment;
        if(env==0||env==4||env==5&&t.chapter==10){
            stroke(g,ink("425A40"),x,y+.045,xx,yy+.045,.19);
            ElectionTheme.wall(g,moving,x,y,xx,yy,.077);
            if(env==0&&!moving){
                stroke(g,ink("DAD7C6"),x,y,xx,yy,.24);stroke(g,ink("6E766E"),x,y+.035,xx,yy+.035,.14);
                Color barrier=((int)(x+y)%3==0)?ink("CDA64E"):ink("57734F");stroke(g,barrier,x,y-.025,xx,yy-.025,.12);
                for(double a=.12;a<1;a+=.23){double px=x+(xx-x)*a,py=y+(yy-y)*a;stroke(g,new Color(251,242,207,180),px-.025,py-.045,px+.025,py+.015,.025);}
            }
        }else{
            Color shadow=env==3?ink("304655"):ink("7D8B7E"),face=env==3?ink("74899A"):moving?ink("B89C58"):ink("D9DDD0"),top=env==3?ink("A5B6BD"):ink("FDF9EB");
            stroke(g,shadow,x,y+.045,xx,yy+.045,.17);stroke(g,face,x,y,xx,yy,.13);stroke(g,top,x,y-.025,xx,yy-.025,.05);
            if(env==1||env==5)stroke(g,GOLD,x,y-.055,xx,yy-.055,.025);
            else if(env==2){for(double a=.2;a<1;a+=.3){double px=x+(xx-x)*a,py=y+(yy-y)*a;g.setColor(GOLD);g.fill(new Ellipse2D.Double(px-.045,py-.045,.09,.09));}}
        }
        MazeFurniture.draw(g,t,moving,x,y,xx,yy);
    }
    void surface(Graphics2D g,String key,double x,double y,double w,double h,java.util.function.Consumer<Graphics2D> paint){
        BufferedImage image=surfaces.get(key);int density=48;
        if(image==null){image=new BufferedImage((int)Math.ceil((w+.5)*density),(int)Math.ceil((h+.5)*density),BufferedImage.TYPE_INT_ARGB);
            Graphics2D z=image.createGraphics();z.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);z.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);z.scale(density,density);z.translate(.25-x,.25-y);paint.accept(z);z.dispose();surfaces.put(key,image);}
        AffineTransform a=AffineTransform.getTranslateInstance(x-.25,y-.25);a.scale(1./density,1./density);g.drawImage(image,a,null);
    }
    static void drawMap(Graphics2D g,Track t,double animation){
        if(t.scenery==null||t.level==1){drawMapRaw(g,t,animation);return;}
        if(t.challenge!=null){t.scenery.surface(g,"field",0,0,t.width,t.height,z->drawMapRaw(z,t,-1));return;}
        g.setColor(t.environment==1||t.environment==5?ink("BCC8B5"):ink("3F6345"));g.fill(new Rectangle2D.Double(0,0,t.width,t.height));
        for(int i=0;i<t.rooms.size();i++){
            Room r=t.rooms.get(i);int yy=r.y+t.offset(r,t.phase);Graphics2D z=(Graphics2D)g.create();Game.transform(z,t,r,animation);
            t.scenery.surface(z,i+":"+Math.floorMod(t.phase,4),r.x,yy,r.w,r.h,canvas->paintRoom(canvas,t,r));z.dispose();
        }
    }
    static void paintRoom(Graphics2D z,Track t,Room r){
        int yy=r.y+t.offset(r,t.phase);boolean moving=!r.label.isEmpty();
        for(int y=yy;y<yy+r.h;y++)for(int x=r.x;x<r.x+r.w;x++)tile(z,t,x,y,moving);
        for(Cell[] row:r.tile)for(Cell c:row)for(int d=0;d<4;d++)if(c.next[d]==null){double x=c.x+(d==0?1:0),y=c.y+(d==1?1:0);wall(z,t,moving,x,y,x+(d%2==1?1:0),y+(d%2==0?1:0));}
        if(moving){z.setColor(new Color(191,142,44,115));z.setStroke(new BasicStroke(.035f));z.draw(new Rectangle2D.Double(r.x+.02,yy+.02,r.w-.04,r.h-.04));}
    }
    static void drawMapRaw(Graphics2D g,Track t,double animation){
        int env=t.environment;
        g.setColor(water(t)?ink("347A79"):env==3?ink("567282"):env==1||env==5?ink("BCC8B5"):ink("3F6345"));g.fill(new Rectangle2D.Double(0,0,t.width,t.height));
        if(t.challenge!=null){
            for(Cell c:t.cells)if(Track.degree(c)>0)tile(g,t,c.x,c.y,false);
            if(water(t)){g.setColor(new Color(205,244,229,70));g.setStroke(new BasicStroke(.025f));for(int x=7;x<t.width-6;x+=3)for(int y=1;y<10;y+=3)if(Track.degree(t.at(x,y))==0)g.draw(new Arc2D.Double(x,y,.8,.2,0,180,Arc2D.OPEN));}
            // Draw each edge once: the same c.next graph defines physical walls.
            for(Cell c:t.cells)if(Track.degree(c)>0)for(int d=0;d<4;d++)if(c.next[d]==null){double x=c.x+(d==0?1:0),y=c.y+(d==1?1:0);wall(g,t,false,x,y,x+(d%2==1?1:0),y+(d%2==0?1:0));}
            if(t.scenery!=null)for(Prop p:t.scenery.props)if(!p.exterior)sprite(g,p.image,p.x,p.y,p.w,p.h);
            return;
        }
        if(t.level==1){drawBelts(g,t);return;}
        for(Room r:t.rooms){
            Graphics2D z=(Graphics2D)g.create();Game.transform(z,t,r,animation);int yy=r.y+t.offset(r,t.phase);boolean moving=!r.label.isEmpty();
            for(int y=yy;y<yy+r.h;y++)for(int x=r.x;x<r.x+r.w;x++)tile(z,t,x,y,moving);
            for(Cell[] row:r.tile)for(Cell c:row)for(int d=0;d<4;d++)if(c.next[d]==null){double x=c.x+(d==0?1:0),y=c.y+(d==1?1:0);wall(z,t,moving,x,y,x+(d%2==1?1:0),y+(d%2==0?1:0));}
            if(moving){z.setColor(new Color(191,142,44,115));z.setStroke(new BasicStroke(.035f));z.draw(new Rectangle2D.Double(r.x+.02,yy+.02,r.w-.04,r.h-.04));}
            z.dispose();
        }
        if(env==0){
            for(Cell s:t.start){g.setColor(new Color(255,251,222,95));g.fill(new Rectangle2D.Double(s.x+.13,s.y+.43,.65,.10));}
        }
    }
    static void drawBelts(Graphics2D g,Track t){
        for(Room r:t.rooms){boolean belt=!r.label.isEmpty();
            for(int y=0;y<r.h;y++)for(int x=r.x;x<r.x+r.w;x++)tile(g,t,x,y,false);
            if(belt){
                g.setColor(ink("49565D"));g.fill(new Rectangle2D.Double(r.x,0,r.w,r.h));
                for(double y=(t.slide%.42)-.42;y<r.h;y+=.42){stroke(g,ink("78888E"),r.x+.09,y,r.x+r.w-.09,y,.035);}
                for(double y=(t.slide%3)-3;y<r.h;y+=3){
                    // Suitcases are printed on moving closed wall sections, never in an opening.
                    for(int u=1;u<r.w-1;u+=2){Cell c=r.tile[(int)Math.floor((y-t.slide+r.h*10)%r.h)][u];
                        if(!c.inside[1]){g.setColor(new Color(184,135,39,85));g.fill(new Rectangle2D.Double(c.x+.18,y+.05,.64,.17));}}
                }
                stroke(g,GOLD,r.x+.04,0,r.x+.04,r.h,.07);stroke(g,GOLD,r.x+r.w-.04,0,r.x+r.w-.04,r.h,.07);
                for(double y=.2;y<r.h;y+=2.3){g.setColor(new Color(234,205,111,120));g.fill(new Rectangle2D.Double(r.x+.16,y,.25,.14));}
            }
        }
        for(Rectangle2D.Double w:t.walls()){
            g.setColor(ink("2D424A"));g.fill(new Rectangle2D.Double(w.x,w.y+.035,w.width,w.height));g.setColor(ink("9EAFAE"));g.fill(w);
            if(w.width>.3&&w.height<.2)MazeFurniture.draw(g,t,true,w.x,w.getCenterY(),w.getMaxX(),w.getCenterY());
            else if(w.height>.3&&w.width<.2)MazeFurniture.draw(g,t,true,w.getCenterX(),w.y,w.getCenterX(),w.getMaxY());
            if(w.width>.8&&w.height<.2&&(int)Math.floor(w.x+w.y)%5==0){
                boolean moving=false;for(Room r:t.rooms)if(!r.label.isEmpty()&&w.getCenterX()>r.x&&w.getCenterX()<r.x+r.w)moving=true;
                if(moving)sprite(g,14,w.x+.2,w.y-.20,.6,.4);
            }
        }
        for(Room r:t.rooms)if(!r.label.isEmpty()){
            g.setColor(ink("C65547"));g.fill(new Rectangle2D.Double(r.x,t.height-.12,r.w,.12));
            for(double x=r.x+.2;x<r.x+r.w;x+=.5){stroke(g,GOLD,x,t.height-.2,x+.15,t.height-.02,.045);}
            label(g,"ESTEIRA  ↓",r.x+.3,.5,.23,Color.WHITE);
        }
    }
    static void featureBase(Graphics2D g,StageRules.Feature f,Color c){g.setColor(c);g.fill(new Rectangle2D.Double(f.x,f.y,f.w,f.h));}
    static void planks(Graphics2D g,double x,double y,double w,double h){g.setColor(ink("BA8D51"));g.fill(new Rectangle2D.Double(x,y,w,h));g.setColor(ink("6D5030"));g.setStroke(new BasicStroke(.035f));for(double a=x+.15;a<x+w;a+=.32)g.draw(new Line2D.Double(a,y+.03,a,y+h-.03));stroke(g,ink("E4C894"),x,y+.08,x+w,y+.08,.035);}
    static void features(Graphics2D g,StageRules r,double time){
        Track t=r.map;Color gold=GOLD,dark=INK,red=ink("C75342");
        for(StageRules.Feature f:r.features){double x=f.x,y=f.y;
            switch(f.kind){
                case BRIDGE:
                    featureBase(g,f,ink("306F78"));
                    if(r.bridgeOpen(f,time)){planks(g,x,y+.08,f.w,.84);stroke(g,ink("F3D59B"),x,y+.04,x+f.w,y+.04,.06);stroke(g,ink("F3D59B"),x,y+.96,x+f.w,y+.96,.06);}
                    else {stroke(g,new Color(186,224,220,150),x+.2,y+.5,x+f.w-.2,y+.5,.035);}
                    g.setColor(r.bridgeOpen(f,time)?ink("51BA79"):red);g.fill(new Ellipse2D.Double(x-.15,y+.12,.18,.18));break;
                case PRESS:
                    double phase=(time+f.group*.7+f.lane*.85)%4.6;boolean shut=r.pressDown(f,time);double reach=shut?.48:phase>=1.8&&phase<2.5?.16:0;
                    g.setColor(new Color(shut?205:230,shut?90:189,61,shut?145:65));g.fill(new Rectangle2D.Double(x,y,f.w,1));
                    for(double px=x;px<x+f.w;px+=1){sprite(g,13,px+.05,y-.55+reach,.9,.7);sprite(g,13,px+.05,y+.84-reach,.9,.7);}
                    stroke(g,shut?red:gold,x,y+.03,x+f.w,y+.03,.045);stroke(g,shut?red:gold,x,y+.97,x+f.w,y+.97,.045);break;
                case WIND:
                    g.setColor(new Color(113,166,190,26));g.fill(new Rectangle2D.Double(x,y,f.w,f.h));
                    g.setColor(new Color(55,112,137,145));g.setStroke(new BasicStroke(.025f));
                    for(int i=0;i<15;i++){double xx=x+.4+i%5*(f.w-.8)/5,yy=y+((time*(f.lane==0?1.6:-1.6)+i*.7)%f.h+f.h)%f.h;double d=f.lane==0?1:-1;
                        g.draw(new QuadCurve2D.Double(xx,yy,xx+.22,yy+.25*d,xx,yy+.5*d));g.draw(new Line2D.Double(xx,yy+.5*d,xx-.1,yy+.37*d));}
                    break;
                case CRUMBLE:
                    boolean collapsed=r.collapsed(f,time);double age=time-f.triggered;
                    if(collapsed){g.setColor(ink("244F50"));g.fill(new Rectangle2D.Double(x+.02,y+.02,.96,.96));stroke(g,ink("579493"),x+.12,y+.6,x+.85,y+.6,.035);}
                    else {planks(g,x+.025,y+.025,.95,.95);g.setColor(age>=0&&age<.8?red:ink("785C39"));g.setStroke(new BasicStroke(age>=0&&age<.8?.06f:.03f));Path2D p=new Path2D.Double();p.moveTo(x+.2,y+.1);p.lineTo(x+.6,y+.45);p.lineTo(x+.4,y+.75);p.lineTo(x+.7,y+.95);g.draw(p);}break;
                case TRAM:
                    featureBase(g,f,ink("2C777E"));stroke(g,new Color(180,230,219,135),x,y+.52,x+f.w,y+.52,.03);
                    double px=r.platformX(f,time);sprite(g,23,px-.78,y+.06,1.56,.88);
                    for(double a:new double[]{x-.12,x+f.w+.02}){g.setColor(ink("997347"));g.fill(new Ellipse2D.Double(a,y+.13,.12,.18));g.fill(new Ellipse2D.Double(a,y+.75,.12,.18));}break;
                case ICE:
                    for(int yy=(int)y;yy<y+f.h;yy++)for(int xx=(int)x;xx<x+f.w;xx++){Cell c=t.at(xx,yy);if(c==null||Track.degree(c)==0)continue;
                        g.setColor(new Color(116,156,163,105));g.fill(new Rectangle2D.Double(xx+.06,yy+.06,.88,.88));stroke(g,new Color(245,251,244,155),xx+.15,yy+.75,xx+.75,yy+.25,.025);}
                    break;
                case SWEEPER:
                    double by=r.sweepY(f,time);g.setColor(new Color(123,159,89,35));g.fill(new Rectangle2D.Double(x,y,f.w,f.h));
                    stroke(g,new Color(126,193,205,75),x,by,x+f.w,by,.5);stroke(g,ink("5F5E3E"),x,by,x+f.w,by,.22);stroke(g,gold,x,by,x+f.w,by,.09);
                    g.setColor(ink("496B51"));g.fill(new Ellipse2D.Double(x-.12,by-.14,.28,.28));
                    for(double a=x+.2;a<x+f.w;a+=.4){stroke(g,new Color(126,193,205,130),a,by+.2,a+.08,by+.42,.025);}break;
                case PORTAL:
                    Color pc=new Color[]{ink("2C91AD"),ink("965BA2"),ink("CA8F35")}[f.group];g.setColor(new Color(pc.getRed(),pc.getGreen(),pc.getBlue(),50));g.fill(new Ellipse2D.Double(x-.08,y-.08,1.16,1.16));
                    stroke(g,ink("334D56"),x+.12,y+.12,x+.12,y+.88,.12);stroke(g,ink("334D56"),x+.88,y+.12,x+.88,y+.88,.12);stroke(g,pc,x+.12,y+.12,x+.88,y+.12,.12);stroke(g,pc,x+.18,y+.86,x+.82,y+.86,.05);
                    label(g,new String[]{"A","B","C"}[f.group],x+.34,y+.66,.43,pc);break;
                case LEVER:
                    g.setColor(ink("56715F"));g.fill(new RoundRectangle2D.Double(x+.1,y+.12,.8,.76,.12,.12));g.setColor(ink("F4E4BB"));g.fill(new Rectangle2D.Double(x+.2,y+.2,.6,.34));
                    stroke(g,INK,x+.5,y+.7,x+(r.toggled[f.group]?.72:.27),y+.3,.06);g.setColor(gold);g.fill(new Ellipse2D.Double(x+(r.toggled[f.group]?.63:.18),y+.2,.2,.2));label(g,"E",x+.4,y+.92,.23,Color.WHITE);break;
                case GATE:
                    if(r.gateClosed(f)){g.setColor(ink("F0E5CB"));g.fill(new Rectangle2D.Double(x,y,f.w,1));stroke(g,gold,x+.02,y+.07,x+.02,y+.93,.05);g.setColor(red);g.fill(new Ellipse2D.Double(x-.03,y+.44,.16,.12));}
                    else stroke(g,ink("4A9C70"),x,y+.05,x+.25,y+.05,.05);break;
                case CARGO:
                    double cx=r.cargoX(f,time);g.setColor(new Color(220,182,75,35));g.fill(new Rectangle2D.Double(x,y,f.w,1));g.setColor(new Color(82,62,38,115));g.fill(new RoundRectangle2D.Double(cx-.62,y+.02,1.24,.96,.12,.12));sprite(g,14,cx-.6,y+.08,1.2,.84);break;
                case SPOTLIGHT:
                    double sy=f.y+f.h/2+Math.sin(time*.8+f.group)*3.3;
                    g.setColor(new Color(255,223,122,85));g.fill(new Rectangle2D.Double(x,sy-.7,f.w,1.4));stroke(g,new Color(255,232,165,200),x,sy-.7,x+f.w,sy-.7,.035);stroke(g,new Color(255,232,165,200),x,sy+.7,x+f.w,sy+.7,.035);
                    g.setColor(ink("414D43"));g.fill(new Ellipse2D.Double(x-.30,sy-.16,.36,.32));g.setColor(gold);g.fill(new Ellipse2D.Double(x-.1,sy-.1,.16,.20));break;
            }
        }
        for(int s=0;s<3;s++)label(g,"DESVIO • PISO LENTO",8+s*22,10.82,.23,ink("52664C"));
    }
    static String motion(Track t){return new String[]{"Núcleo giratório","Divisórias móveis","Esteiras contínuas","Carrinhos de bordo","Balanço da cabine","Bagagens em trânsito","Pontes móveis","Tábuas frágeis","Balsas de apoio","Portas do evento","Varredores do jardim","Acessos A • B • C","Piso molhado","Holofotes da praça","Desafio final"}[t.chapter];}
    static String help(Track t){
        String s=t.level==0?"Observe o núcleo girar":t.level==1?"Atravesse a esteira e escape antes do fundo":"E na placa antecipa a troca das divisórias";
        return s+"  •  Semáforo verde salva retorno  •  WASD mover  •  Espaço sabotar  •  P pausa";
    }
    static void console(Graphics2D g,double x,double y,boolean active){
        g.setColor(ink("34594D"));g.fill(new RoundRectangle2D.Double(x+.13,y+.15,.74,.67,.10,.10));
        g.setColor(active?ink("F7E09B"):ink("C3C9B0"));g.fill(new Rectangle2D.Double(x+.23,y+.23,.54,.26));
        g.setColor(active?ink("53B881"):GOLD);g.fill(new Ellipse2D.Double(x+.50,y+.58,.16,.13));label(g,"E",x+.27,y+.75,.23,Color.WHITE);
    }
    static void checkpoint(Graphics2D g,Track t,Sensor sensor,boolean saved){
        Room r=sensor.room;double x=sensor.x()+.5;
        stroke(g,new Color(saved?75:180,saved?158:139,saved?95:58,50),x,r.y+.15,x,r.y+r.h-.15,.025);
        for(double y:new double[]{r.y+.03,r.y+r.h-.27}){
            g.setColor(ink("324D45"));g.fill(new RoundRectangle2D.Double(x-.20,y,.32,.25,.07,.07));g.setColor(saved?ink("59C581"):ink("E2A64D"));g.fill(new Ellipse2D.Double(x-.13,y+.06,.16,.13));
        }
    }
    static void finish(Graphics2D g,Track t){
        if(t.staticVariant()){ModernScenes.finish(g,t);return;}
        double x=t.width+.5,y=t.height/2.-1.3;int ch=t.chapter;
        if(ch==0){sprite(g,9,x,y,2.3,2);label(g,"PONTO DE ENCONTRO",x,y-.15,.20,INK);}
        else if(ch==1||ch==14){ElectionTheme.planalto(g,t);if(ch==14)sprite(g,8,x+.3,y+1.7,1.5,1.5);}
        else if(ch==2){sprite(g,17,x+.3,y+.4,1.8,1.8);label(g,"PORTÃO DE EMBARQUE",x,y-.12,.21,INK);}
        else if(ch==3){sprite(g,9,x,y,2.1,2.0);label(g,"PASTAS DO CIRCUITO",x,y-.12,.20,INK);}
        else if(ch==4){sprite(g,13,x+.2,y,1.7,1.7);label(g,"PONTO DE REUNIÃO",x,y-.12,.21,INK);}
        else if(ch==5){sprite(g,19,x+.3,y,2.0,2.0);label(g,"DESEMBARQUE",x,y-.12,.22,INK);}
        else if(ch==6){sprite(g,20,x,y,2.3,2.0);label(g,"PASSARELA",x,y-.12,.22,INK);}
        else if(ch==7){sprite(g,23,x,y,2.1,1.8);label(g,"BALSAS",x,y-.12,.22,INK);}
        else if(ch==8){sprite(g,21,x,y-1,2.4,2.4);sprite(g,20,x,y+1.8,2.3,1.8);label(g,"RÁDIO DE APOIO",x,y-.9,.20,INK);}
        else if(ch==9||ch==10){sprite(g,10,x,y,2.4,2.2);label(g,ch==9?"ENCONTRO":"PAVILHÃO",x,y-.12,.22,INK);}
        else if(ch==11){sprite(g,9,x,y,2.2,2.0);label(g,"RETORNO A BRASÍLIA",x,y-.12,.20,INK);}
        else if(ch==12){sprite(g,1,x,y,2.3,2.0);label(g,"PRAÇA FINAL",x,y-.12,.22,INK);}
        else {ElectionTheme.planalto(g,t);label(g,"GRANDE FINAL",x,y-.3,.22,INK);}
    }
}
