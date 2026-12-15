package abc;
import java.awt.*;import java.awt.geom.*;import java.awt.image.*;import javax.imageio.ImageIO;import static abc.Track.*;
/** Real courtyard rendering: scenery is attached to closed maze edges, never painted over fake routes. */
final class HouseScene {
 static final BufferedImage ATLAS=load("atlas-3.0.png"),BACKGROUND=load("casa-branca-aprovada.png");
 static final BufferedImage[] ART=slice();
 static BufferedImage load(String name){try{java.net.URL u=HouseScene.class.getResource("/security/"+name);if(u==null)throw new IllegalStateException("Arte da Casa Branca ausente: "+name);return ImageIO.read(u);}catch(java.io.IOException ex){throw new IllegalStateException(ex);}}
 static BufferedImage[] slice(){BufferedImage[] result=new BufferedImage[16];int w=ATLAS.getWidth()/4,h=ATLAS.getHeight()/4;
  for(int id=0;id<16;id++){int ox=id%4*w,oy=id/4*h,minx=w,maxx=0,miny=h,maxy=0;
   for(int y=0;y<h;y++){int count=0;for(int x=0;x<w;x++)if((ATLAS.getRGB(ox+x,oy+y)>>>24)>190)count++;if(count>4){miny=Math.min(miny,y);maxy=Math.max(maxy,y);}}
   for(int x=0;x<w;x++){int count=0;for(int y=0;y<h;y++)if((ATLAS.getRGB(ox+x,oy+y)>>>24)>190)count++;if(count>4){minx=Math.min(minx,x);maxx=Math.max(maxx,x);}}
   BufferedImage b=new BufferedImage(maxx-minx+1,maxy-miny+1,BufferedImage.TYPE_INT_ARGB);for(int y=miny;y<=maxy;y++)for(int x=minx;x<=maxx;x++){int rgba=ATLAS.getRGB(ox+x,oy+y);if((rgba>>>24)>100)b.setRGB(x-minx,y-miny,rgba);}result[id]=b;
  }return result;
 }
 static void sprite(Graphics2D g,int id,double x,double y,double w,double h){BufferedImage b=ART[id];AffineTransform a=AffineTransform.getTranslateInstance(x,y);a.scale(w/b.getWidth(),h/b.getHeight());g.drawImage(b,a,null);}
 static void backdrop(Graphics2D g,int x,int y,int w,int h){g.drawImage(BACKGROUND,x,y,x+w,y+h,0,129,BACKGROUND.getWidth(),260,null);}
 static void tile(Graphics2D g,double x,double y){g.setColor(Game.color("F0E4C6"));g.fill(new Rectangle2D.Double(x,y,1,1));sprite(g,12,x,y,1.01,1.01);}
 static void wall(Graphics2D g,double x,double y,double xx,double yy){Graphics2D z=(Graphics2D)g.create();z.translate(x,y);if(Math.abs(xx-x)<.01)z.rotate(Math.PI/2);
  z.setColor(new Color(53,72,38,100));z.setStroke(new BasicStroke(.28f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));z.draw(new Line2D.Double(0,.045,1,.045));ModernScenes.sprite(z,10,-.04,-.16,1.08,.30);
  if(Math.floorMod((int)(x*7+y*13),8)==0)sprite(z,13,.08,-.22,.84,.30);z.dispose();
 }
 static void props(Graphics2D g,Race r){
  for(Security.Prop p:r.security.props){Graphics2D z=(Graphics2D)g.create();boolean near=false;for(Race.Pilot runner:r.racers)if(Math.abs(runner.x()-(p.x+p.w*.5))<.7&&Math.abs(runner.y()-(p.y+p.h*.7))<.9)near=true;if(near&&p.h>.8)z.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,.38f));if(p.atlas)sprite(z,p.image,p.x,p.y,p.w,p.h);else ModernScenes.sprite(z,p.image,p.x,p.y,p.w,p.h);z.dispose();}
  // Vertical start marking, on the left edge inside the original outer boundary.
  for(int y=0;y<r.map.height*4;y++){g.setColor(y%2==0?Game.WHITE:Game.NAVY);g.fill(new Rectangle2D.Double(.06,y*.25,.13,.25));}
 }
 static void cone(Graphics2D g,Security s,double x,double y,double angle,double radius,double half,Color fill){Path2D p=new Path2D.Double();p.moveTo(x,y);for(int i=0;i<=32;i++){double a=angle-half+2*half*i/32,d=s.ray(x,y,a,radius);p.lineTo(x+Math.cos(a)*d,y+Math.sin(a)*d);}p.closePath();g.setColor(fill);g.fill(p);g.setColor(new Color(fill.getRed(),fill.getGreen(),fill.getBlue(),Math.min(160,fill.getAlpha()+35)));g.setStroke(new BasicStroke(.017f));g.draw(p);}
 static void vision(Graphics2D g,Race r){Security s=r.security;
  for(Security.Camera c:s.cameras)cone(g,s,c.x(),c.y(),c.angle,Security.CAMERA_VIEW,Math.PI/5,r.time<c.alertUntil?new Color(222,83,44,80):new Color(234,183,54,c.exposure>0?80:55));
  for(Security.Guard a:s.guards)if(a.mode!=Security.CHASE)cone(g,s,a.x(),a.y(),a.heading,Security.GUARD_VIEW,Math.PI/4,new Color(235,190,48,48));
 }
 static void actors(Graphics2D g,Race r){Security s=r.security;
  for(Security.Camera c:s.cameras){sprite(g,Math.cos(c.angle)>=0?8:9,c.cell.x+.27,c.cell.y-.84,.48,1.04);g.setColor(r.time<c.alertUntil?Game.color("E24B35"):Game.color("59A466"));g.fill(new Ellipse2D.Double(c.cell.x+.58,c.cell.y-.59,.065,.065));}
  for(Security.Guard a:s.guards){double x=a.x(),y=a.y();boolean chase=a.mode==Security.CHASE;g.setColor(new Color(20,35,28,55));g.fill(new Ellipse2D.Double(x-.23,y+.32,.46,.09));
   if(chase){g.setColor(Game.color("C94E37"));g.setStroke(new BasicStroke(.035f));g.draw(new Ellipse2D.Double(x-.27,y+.32,.54,.13));}
   int frame=a.walking?(int)(a.travel*2.4)%2:0;int index=a.facing==1?frame:a.facing==3?2+frame:a.facing==0?4+frame:6+frame;
   BufferedImage b=ART[index];double height=1.08,w=height*b.getWidth()/b.getHeight(),bob=a.walking?Math.abs(Math.sin(a.travel*6))*.025:0;sprite(g,index,x-w*.5,y+.39-height-bob,w,height);
   if(chase||r.time<a.alertUntil){g.setColor(chase?Game.color("C23F2B"):Game.ORANGE);g.fill(new Ellipse2D.Double(x-.12,y-.99,.24,.24));StageScenery.label(g,"!",x-.045,y-.80,.20,Color.WHITE);}
  }
  for(Security.Capture e:s.effects){double age=r.time-e.born;if(age<0||age>.38)continue;Graphics2D z=(Graphics2D)g.create();z.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,(float)(1-age/.38)));z.setColor(Game.CREAM);z.fill(new RoundRectangle2D.Double(e.x-1.02,e.y-.55,2.04,.42,.08,.08));StageScenery.label(z,"ACESSO NEGADO!",e.x-.9,e.y-.27,.20,Game.color("AD432E"));z.dispose();}
 }
 static void hole(Graphics2D g,Trap trap){double x=trap.cell.x+.5,y=trap.cell.y+.5;g.setColor(Game.color("BAAA8B"));g.fill(new Ellipse2D.Double(x-.32,y-.23,.64,.46));g.setColor(Game.color("EDE1C5"));g.fill(new Ellipse2D.Double(x-.29,y-.25,.58,.42));g.setColor(Game.color("292B24"));g.fill(new Ellipse2D.Double(x-.23,y-.18,.46,.32));g.setColor(Game.color("686456"));g.setStroke(new BasicStroke(.022f));for(int i=0;i<8;i++){double a=i*Math.PI/4;g.draw(new Line2D.Double(x+Math.cos(a)*.24,y+Math.sin(a)*.17,x+Math.cos(a)*.30,y+Math.sin(a)*.22));}}
 static void finish(Graphics2D g,Track t){double x=t.width+.25,y=t.height*.5;sprite(g,10,x,y-2.05,3.25,2.45);sprite(g,11,x+.65,y+.2,1.55,1.5);StageScenery.label(g,"ENTRADA",x+.5,y-2.27,.27,Game.NAVY);}
 static String status(Race r,int viewer){int n=r.security.chasing(viewer);if(n>0)return "ALERTA: "+n+(n==1?" SEGURANÇA":" SEGURANÇAS");for(Security.Camera c:r.security.cameras)if(r.time<c.alertUntil)return "CÂMERA EM ALERTA";for(Security.Guard g:r.security.guards)if(g.mode==Security.INVESTIGATE)return "AGENTE INVESTIGANDO";return r.security.chasing(-1)>0?"PÁTIO EM ALERTA":"SEGURANÇAS EM PATRULHA";}
}
