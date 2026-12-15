package abc;
import java.awt.*;import java.awt.geom.*;import java.awt.image.BufferedImage;
/** Small rounded bodies and approved portrait heads, animated directly by the game. */
final class ClassicRunnerArt {
 static void shape(Graphics2D g,Shape s,Color c){g.setColor(c);g.fill(s);g.setColor(new Color(55,57,58));g.setStroke(new BasicStroke(.012f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(s);}
 static final Color SKIN=new Color(216,166,131),PANTS=new Color(73,88,103),SHOES=new Color(65,76,86);
 static void leg(Graphics2D original,double x,double phase,double effort,boolean shorts){Graphics2D g=(Graphics2D)original.create();g.rotate(Math.sin(phase)*.27*effort,x,.19);g.translate(0,-Math.max(0,Math.sin(phase))*.045*effort);shape(g,new RoundRectangle2D.Double(x-.042,.17,.084,.20,.025,.025),shorts?SKIN:PANTS);shape(g,new RoundRectangle2D.Double(x-.052,.337,.123,.055,.028,.025),SHOES);g.setColor(new Color(211,220,217));g.setStroke(new BasicStroke(.009f));g.draw(new Line2D.Double(x-.035,.378,x+.054,.378));g.dispose();}
 static void arm(Graphics2D original,double x,double phase,double effort,Color cloth){Graphics2D g=(Graphics2D)original.create();g.rotate(-Math.sin(phase)*.34*effort,x,-.04);shape(g,new RoundRectangle2D.Double(x-.034,-.055,.068,.225,.05,.04),cloth);shape(g,new Ellipse2D.Double(x-.036,.137,.072,.066),SKIN);g.dispose();}
 static void draw(Graphics2D original,int who,int outfit,RunnerArt.Pose pose,double time,double boost,double slow,double returned){
  Graphics2D g=(Graphics2D)original.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  double e=pose.effort,p=pose.phase;boolean back=pose.facing==3,side=pose.facing==0||pose.facing==2;
  g.setColor(new Color(35,49,42,45));g.fill(new Ellipse2D.Double(-.23,.36,.46,.085));g.translate(0,-Math.abs(Math.sin(p))*.023*e);g.rotate(pose.lean*.4+Math.sin(pose.stumble/.30*Math.PI)*.13,0,.25);
  if(side)g.scale(.90,1);if(pose.facing==2)g.scale(-1,1);
  Color cloth=outfit==0?(who==2?new Color(155,134,113):who==6?new Color(158,48,59):new Color(45,65,88)):RunnerArt.rig(who,outfit).cloth();
  String name=Outfits.name(who,outfit).toLowerCase(java.util.Locale.ROOT);boolean shorts=name.contains("praia")||name.contains("verão");
  leg(g,-.082,p,e,shorts);leg(g,.082,p+Math.PI,e,shorts);arm(g,-.188,p,e,cloth);
  Path2D torso=new Path2D.Double();torso.moveTo(-.15,-.08);torso.quadTo(0,-.15,.15,-.08);torso.lineTo(.176,.232);torso.quadTo(0,.27,-.176,.232);torso.closePath();shape(g,torso,cloth);
  if(!back&&(outfit==0||name.contains("gala")||name.contains("formal"))){g.setColor(new Color(235,236,218));Path2D shirt=new Path2D.Double();shirt.moveTo(-.05,-.09);shirt.lineTo(.05,-.09);shirt.lineTo(0,.17);shirt.closePath();g.fill(shirt);g.setColor(who==1?new Color(33,147,83):who==2||who==7?new Color(34,132,161):new Color(181,55,62));Path2D tie=new Path2D.Double();tie.moveTo(-.013,-.055);tie.lineTo(.013,-.055);tie.lineTo(.025,.13);tie.lineTo(0,.16);tie.lineTo(-.025,.13);tie.closePath();g.fill(tie);}
  if(name.contains("listrad")){g.setColor(new Color(225,225,213));for(double y=-.04;y<.22;y+=.07)g.fill(new Rectangle2D.Double(-.15,y,.30,.025));}
  arm(g,.188,p+Math.PI,e,cloth);
  Graphics2D head=(Graphics2D)g.create();head.rotate(Math.sin(p)*e*.009,0,-.11);BufferedImage image=back?RunnerArt.rig(who,outfit).backHead:ElectionTheme.HEADS[who];
  if(back){RunnerArt.Rig r=RunnerArt.rig(who,outfit);image=image.getSubimage(0,0,r.w,Math.max(1,(int)(r.h*.535)));}
  double h=.67,w=h*image.getWidth()/image.getHeight();head.translate(-w/2,-.735);head.scale(w/image.getWidth(),h/image.getHeight());head.drawImage(image,0,0,null);head.dispose();
  if(boost>0&&e>.1){g.setColor(new Color(229,173,42,180));g.setStroke(new BasicStroke(.02f));for(int i=0;i<3;i++)g.draw(new Line2D.Double(-.29,.08+i*.06,-.4,.08+i*.06));}
  if(slow>0){g.setColor(new Color(212,146,34,220));g.setStroke(new BasicStroke(.025f));g.draw(new Arc2D.Double(-.3,-.78,.6,.16,(time*250)%360,225,Arc2D.OPEN));}
  if(returned>0){g.setColor(new Color(46,153,110,150));g.setStroke(new BasicStroke(.025f));g.draw(new Ellipse2D.Double(-.28,.33,.56,.13));}g.dispose();
 }
}
