package abc;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

/** Articulated runners; the simulation supplies distance actually travelled. */
final class RunnerArt {
    final BufferedImage[] heads=ElectionTheme.HEADS;
    static final Color INK=new Color(34,40,50);
    static final Color[] SKIN={new Color(232,157,115),new Color(224,151,109),new Color(222,155,114),new Color(220,152,110),new Color(225,161,120),new Color(233,167,111),new Color(227,162,114),new Color(220,154,110),new Color(225,174,141),new Color(222,168,117)};
    static final Color[] HAIR={new Color(220,216,209),new Color(66,44,34),new Color(65,61,65),new Color(51,35,28),new Color(214,159,124),new Color(224,183,85),new Color(116,62,31),new Color(58,41,31),new Color(151,132,107),new Color(43,38,36)};
    static final class Pose {
        double effort,lean,phase,stumble;
        int facing=1,falls=-1;
        void update(Race.Pilot p,double dt){
            if(falls>=0&&p.falls>falls)stumble=.34;
            falls=p.falls;stumble=Math.max(0,stumble-dt);
            double mix=1-Math.exp(-Math.max(0,dt)*14);
            effort+=(p.walking?1-effort:-effort)*mix;
            double desired=p.walking?(p.facing==0?.10:p.facing==2?-.10:0):0;
            lean+=(desired-lean)*mix;facing=p.facing;phase=p.travel*Math.PI*2/1.7;
        }
        static Pose preview(double time,boolean run){Pose p=new Pose();p.effort=run?1:0;p.phase=time*Math.PI*4;p.lean=run?.035:0;return p;}
    }
    void draw(Graphics2D original,int who,int outfit,Pose pose,double time,double boost,double slow,double returned){
        Graphics2D g=(Graphics2D)original.create();
        double stride=Math.cos(pose.phase)*pose.effort*(pose.facing==2?-1:1);
        double bob=-Math.abs(Math.cos(pose.phase))*pose.effort*.016+Math.sin(time*2.6+who)*.004*(1-pose.effort);
        double stretch=returned>0?Math.min(1,(1.2-returned)*5):1;
        g.setColor(new Color(24,37,35,62));g.fill(new Ellipse2D.Double(-.23,.33,.46,.12));
        if(boost>0&&pose.effort>.2){
            g.setColor(new Color(235,180,52,155));g.setStroke(new BasicStroke(.035f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            double side=pose.facing==2?1:-1;
            for(int i=0;i<3;i++)g.draw(new Line2D.Double(side*(.25+i*.035),.07+i*.085,side*(.42+i*.07),.07+i*.085));
        }
        g.translate(0,bob);g.scale(1,Math.max(.25,stretch));g.rotate(pose.lean*.45+(boost>0?pose.lean*.15:0)+Math.sin(pose.stumble/.34*Math.PI)*.18,0,.15);
        boolean back=pose.facing==3,side=pose.facing==0||pose.facing==2;
        double faceSign=pose.facing==2?-1:1;
        Color shirt=outfit==1?ElectionTheme.ACCENTS[who]:outfit==2?new Color(234,226,207):outfit==3?new Color(50,149,157):who==2?new Color(129,86,56):who==3?new Color(50,52,58):new Color(42,52,78);
        Color trousers=outfit==1?new Color(45,78,109):outfit==3?new Color(223,153,61):new Color(57,62,75);
        double depth=side?.86:1;
        g.scale(depth,1);
        // Opposite limbs alternate; knees flex during the recovery part of the step.
        leg(g,-.064,pose.phase,pose.effort,trousers,outfit==3,bob,side,faceSign);
        arm(g,.172,-stride,shirt,SKIN[who],outfit==3||outfit==1||outfit==0&&who==3);
        torso(g,shirt,outfit,who,back);
        leg(g,.064,pose.phase+Math.PI,pose.effort,trousers,outfit==3,bob,side,faceSign);
        arm(g,-.172,stride,shirt,SKIN[who],outfit==3||outfit==1||outfit==0&&who==3);
        g.scale(1/depth,1);
        Graphics2D head=(Graphics2D)g.create();head.translate(side?faceSign*.055:0,-.10);
        head.rotate(-pose.lean*.12+stride*.007);
        if(back){
            head.setColor(SKIN[who]);head.fill(new Ellipse2D.Double(-.32,-.22,.08,.13));head.fill(new Ellipse2D.Double(.24,-.22,.08,.13));
            head.fill(new RoundRectangle2D.Double(-.055,-.02,.11,.08,.025,.025));
            head.setColor(INK);head.fill(new Ellipse2D.Double(-.29,-.51,.58,.55));
            head.setPaint(new GradientPaint(-.19f,-.46f,HAIR[who].brighter(),.22f,.04f,HAIR[who].darker()));head.fill(new Ellipse2D.Double(-.27,-.49,.54,.51));
            head.setColor(HAIR[who].brighter());head.setStroke(new BasicStroke(.009f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            for(int i=0;i<9;i++){double x=-.20+i*.047;head.draw(new CubicCurve2D.Double(x,-.33,x-.03,-.43,x+.045,-.48,x+.08,-.38));}
        }else{
            BufferedImage image=heads[who];double width=side?.59:.66,height=.63;
            head.scale(faceSign*width/image.getWidth(),height/image.getHeight());
            head.drawImage(image,-image.getWidth()/2,-image.getHeight(),null);
        }
        head.dispose();
        if(slow>0){g.setColor(new Color(212,146,34,220));g.setStroke(new BasicStroke(.027f));g.draw(new Arc2D.Double(-.28,-.86,.56,.18,(time*250)%360,225,Arc2D.OPEN));}
        if(returned>0){g.setColor(new Color(46,153,110,(int)(150*Math.min(1,returned))));g.setStroke(new BasicStroke(.025f));g.draw(new Ellipse2D.Double(-.27-returned*.07,.33,.54+returned*.14,.13));}
        g.dispose();
    }
    private static void torso(Graphics2D g,Color shirt,int outfit,int who,boolean back){
        Path2D p=new Path2D.Double();p.moveTo(-.145,-.17);p.quadTo(0,-.20,.145,-.17);p.lineTo(.177,.16);p.quadTo(0,.22,-.177,.16);p.closePath();
        g.setColor(shirt);g.fill(p);g.setColor(INK);g.setStroke(new BasicStroke(.024f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(p);
        if(back)return;
        if(outfit==0&&who!=3||outfit==2){
            Path2D lapel=new Path2D.Double();lapel.moveTo(-.09,-.17);lapel.lineTo(0,.11);lapel.lineTo(.09,-.17);lapel.closePath();g.setColor(new Color(247,242,229));g.fill(lapel);
            Path2D tie=new Path2D.Double();tie.moveTo(-.023,-.10);tie.lineTo(.023,-.10);tie.lineTo(.04,.08);tie.lineTo(0,.12);tie.lineTo(-.04,.08);tie.closePath();g.setColor(outfit==2?new Color(179,139,49):ElectionTheme.ACCENTS[who]);g.fill(tie);
            g.setColor(shirt.darker());g.draw(new Line2D.Double(-.09,-.12,-.045,.08));g.draw(new Line2D.Double(.09,-.12,.045,.08));
        }else if(outfit==3){
            g.setColor(new Color(238,219,142));
            for(int i=0;i<3;i++){double x=-.10+i*.095,y=i%2==0?-.06:.04;g.draw(new Line2D.Double(x-.026,y,x+.026,y));g.draw(new Line2D.Double(x,y-.026,x,y+.026));}
        }else{g.setColor(shirt.brighter());g.draw(new Line2D.Double(-.035,-.14,0,-.08));g.draw(new Line2D.Double(0,-.08,.035,-.14));}
    }
    // Compact continuous silhouettes; a level contact sweep and raised recovery.
    private static void leg(Graphics2D g,double x,double phase,double effort,Color cloth,boolean bare,double bob,boolean side,double sign){
        double cycle=(phase/(Math.PI*2)%1+1)%1;
        // Contact: a level sweep backwards. Recovery: a small raised forward arc.
        double sweep=cycle<.5?.095-.38*cycle:-.095+.19*((cycle-.5)*2);
        double lift=cycle<.5?0:Math.sin((cycle-.5)*2*Math.PI)*.055;
        double footX=x+sweep*effort*(side?sign:.52);
        double footY=.315-lift*effort-bob;
        double kneeX=x+(footX-x)*.42+(side?sign:1)*lift*.32;
        double kneeY=.215-lift*.24-bob*.4;
        Path2D limb=new Path2D.Double();limb.moveTo(x,.126);limb.quadTo(kneeX,kneeY,footX,footY-.025);
        g.setStroke(new BasicStroke(.115f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.setColor(INK);g.draw(limb);
        g.setStroke(new BasicStroke(.083f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.setColor(cloth);g.draw(limb);
        if(bare){g.setColor(new Color(220,151,107));g.setStroke(new BasicStroke(.07f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(new Line2D.Double(kneeX,kneeY,footX,footY-.025));}
        double shoeX=footX-(side&&sign<0?.091:.046);
        g.setColor(INK);g.fill(new RoundRectangle2D.Double(shoeX,footY-.034,.142,.073,.055,.055));
        g.setColor(new Color(75,83,95));g.fill(new RoundRectangle2D.Double(shoeX+.014,footY-.021,.114,.041,.035,.035));
        g.setColor(new Color(225,225,208));g.fill(new RoundRectangle2D.Double(shoeX+.014,footY+.010,.114,.012,.01,.01));
    }
    private static void arm(Graphics2D g,double x,double step,Color sleeve,Color skin,boolean shortSleeve){
        double elbowX=x+step*.041,elbowY=.012-step*.022;
        double handX=x+step*.068,handY=.086-step*.057;
        Path2D limb=new Path2D.Double();limb.moveTo(x,-.103);limb.quadTo(elbowX,elbowY,handX,handY);
        g.setColor(INK);g.setStroke(new BasicStroke(.10f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(limb);
        g.setColor(sleeve);g.setStroke(new BasicStroke(.074f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(limb);
        if(shortSleeve){g.setColor(skin);g.setStroke(new BasicStroke(.058f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(new Line2D.Double(elbowX,elbowY,handX,handY));}
        g.setColor(INK);g.fill(new Ellipse2D.Double(handX-.045,handY-.03,.09,.08));g.setColor(skin);g.fill(new Ellipse2D.Double(handX-.033,handY-.019,.066,.055));
    }
}
