package abc;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

/** Articulated costume textures. All front-facing garment pixels are the approved art. */
final class RunnerArt {
    static final Rig[][] RIGS=new Rig[10][6];
    static final Color[] HAIR={new Color(215,211,201),new Color(67,42,31),new Color(58,52,48),new Color(59,39,27),new Color(210,151,111),new Color(221,158,53),new Color(141,63,27),new Color(62,39,29),new Color(166,135,105),new Color(33,29,32)};
    static final class Pose {
        double effort,lean,phase,stumble,previousTravel;
        int facing=1,falls=-1;
        void update(Race.Pilot p,double dt){update(null,p,dt);}
        void update(Race race,Race.Pilot p,double dt){
            if(falls>=0&&p.falls>falls)stumble=.30;
            falls=p.falls;stumble=Math.max(0,stumble-dt);
            double mix=1-Math.exp(-Math.max(0,dt)*16);
            effort+=((p.walking&&p.finish<0?1:0)-effort)*mix;
            facing=p.facing;
            if(race!=null&&race.map.level==0&&race.animation>=0&&!p.cell.room.label.isEmpty()){
                double f=race.animation*race.animation*(3-2*race.animation);
                facing=(p.facing+(int)Math.round(f))%4;
            }
            double desired=p.walking?(facing==0?.08:facing==2?-.08:0):0;
            lean+=(desired-lean)*mix;
            // Only travelled distance advances the gait: blocked characters stop stepping.
            phase=p.travel*Math.PI*2/1.7;previousTravel=p.travel;
        }
        static Pose preview(double time,boolean run){Pose p=new Pose();p.effort=run?1:0;p.phase=time*Math.PI*4;return p;}
    }
    static final class Rig {
        final BufferedImage art,head,body,leftArm,rightArm,leftLeg,rightLeg,backHead,backBody;
        final int w,h;final double shoulder,hip;
        Rig(int who,int outfit){
            BufferedImage source=ReferenceArt.sprite(who,outfit);w=source.getWidth();h=source.getHeight();art=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);Graphics2D copy=art.createGraphics();copy.drawImage(source,0,0,null);copy.dispose();shoulder=h*.565;hip=h*.80;
            // The reference's printed ground shadow must not rotate with either foot.
            for(int y=(int)(h*.90);y<h;y++)for(int x=0;x<w;x++){int rgb=art.getRGB(x,y),rr=rgb>>16&255,gg=rgb>>8&255,bb=rgb&255;if(rr>115&&gg>115&&bb>100&&rr<211&&gg<211&&bb<211&&Math.max(rr,Math.max(gg,bb))-Math.min(rr,Math.min(gg,bb))<34)art.setRGB(x,y,0);}
            head=piece(0,0,w,h*.535);body=piece(w*.31,h*.515,w*.38,h*.30);
            leftArm=piece(0,h*.53,w*.32,h*.28);rightArm=piece(w*.68,h*.53,w*.32,h*.28);
            leftLeg=piece(0,hip,w*.501,h-hip);rightLeg=piece(w*.499,hip,w*.501,h-hip);
            backHead=back(head,HAIR[who],true);backBody=back(body,cloth(),false);
        }
        BufferedImage piece(double x,double y,double width,double height){
            BufferedImage p=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);Graphics2D g=p.createGraphics();
            g.clip(new Rectangle2D.Double(x,y,width,height));g.drawImage(art,0,0,null);g.dispose();return p;
        }
        Color cloth(){
            java.util.List<Color> colors=new java.util.ArrayList<>();
            for(int y=(int)(h*.61);y<h*.74;y++)for(int x=(int)(w*.32);x<w*.42;x++){
                int rgb=art.getRGB(x,y);if((rgb>>>24)<128)continue;int rr=rgb>>16&255,gg=rgb>>8&255,bb=rgb&255;
                if(rr+gg+bb<90)continue;colors.add(new Color(rr,gg,bb));
            }
            colors.sort((a,b)->Integer.compare(a.getRed()+a.getGreen()+a.getBlue(),b.getRed()+b.getGreen()+b.getBlue()));
            return colors.isEmpty()?Game.NAVY:colors.get(Math.min(colors.size()-1,colors.size()*9/10));
        }
        BufferedImage back(BufferedImage source,Color color,boolean hair){
            BufferedImage p=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);Graphics2D g=p.createGraphics();g.drawImage(source,0,0,null);
            g.setComposite(AlphaComposite.SrcAtop);
            Color light=new Color(Math.min(255,(int)(color.getRed()*1.13)),Math.min(255,(int)(color.getGreen()*1.13)),Math.min(255,(int)(color.getBlue()*1.13)));
            Color shade=new Color((int)(color.getRed()*.88),(int)(color.getGreen()*.88),(int)(color.getBlue()*.88));
            g.setPaint(new GradientPaint(w*.20f,h*.12f,light,w*.85f,h*.67f,shade));g.fillRect(0,0,w,h);
            // Keep the exact silhouette; directional backs omit the face and front tie.
            g.setColor(new Color(16,23,25,90));g.setStroke(new BasicStroke(Math.max(1,w*.011f)));
            if(hair){for(int i=1;i<8;i++){double x=w*(.15+i*.09);g.draw(new QuadCurve2D.Double(x,h*.08,x-w*.05,h*.22,x+w*.025,h*.36));}
                g.setColor(new Color(235,212,161,50));g.setStroke(new BasicStroke(Math.max(1,w*.017f)));
                for(int i=0;i<5;i++)g.draw(new Arc2D.Double(w*(.20+i*.08),h*.05,w*.20,h*.21,50,95,Arc2D.OPEN));
            }else {g.draw(new Line2D.Double(w*.5,h*.56,w*.5,h*.78));}
            if(hair){
                g.setComposite(AlphaComposite.Clear);g.fill(new Rectangle2D.Double(0,h*.435,w,h*.10));g.setComposite(AlphaComposite.SrcOver);
                g.setColor(new Color(41,36,31));g.fill(new RoundRectangle2D.Double(w*.37,h*.40,w*.26,h*.115,w*.04,h*.025));
                g.setColor(new Color(220,157,114));g.fill(new RoundRectangle2D.Double(w*.385,h*.405,w*.23,h*.10,w*.035,h*.02));
            }
            g.dispose();
            // Restore a dark outline along the actual silhouette, not a rectangle around the piece.
            for(int y=1;y<h-1;y++)for(int x=1;x<w-1;x++){
                int rgb=source.getRGB(x,y);if((rgb>>>24)<128)continue;
                boolean edge=(source.getRGB(x-1,y)>>>24)<128||(source.getRGB(x+1,y)>>>24)<128||(source.getRGB(x,y-1)>>>24)<128||(source.getRGB(x,y+1)>>>24)<128;
                if(edge&&(!hair||y<h*.43)&& (hair||x>w*.33&&x<w*.67))p.setRGB(x,y,0xFF292B29);
            }
            return p;
        }
    }
    static Rig rig(int who,int outfit){if(RIGS[who][outfit]==null)RIGS[who][outfit]=new Rig(who,outfit);return RIGS[who][outfit];}
    static double legSwing(double phase,double effort){return Math.sin(phase)*.22*effort;}
    static double armSwing(double phase,double effort){return -Math.sin(phase)*.34*effort;}
    void draw(Graphics2D original,int who,int outfit,Pose pose,double time,double boost,double slow,double returned){
        ClassicRunnerArt.draw(original,who,outfit,pose,time,boost,slow,returned);
    }
    static void arm(Graphics2D g,Rig r,boolean right,double phase,double effort){
        double x=r.w*(right?.68:.32),p=phase+(right?Math.PI:0),swing=armSwing(p,effort);
        // Whole sleeve and hand rotate as a linked limb, retaining fabric details.
        limb(g,right?r.rightArm:r.leftArm,x,r.shoulder,swing,Math.sin(p)*r.h*.009*effort,-Math.max(0,-Math.sin(p))*r.h*.018*effort);
    }
    static void limb(Graphics2D original,BufferedImage part,double x,double y,double angle,double dx,double dy){Graphics2D g=(Graphics2D)original.create();g.translate(dx,dy);g.rotate(angle,x,y);g.drawImage(part,0,0,null);g.dispose();}
}
