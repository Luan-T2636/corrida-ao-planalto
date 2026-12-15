package abc;
import java.awt.*;import java.awt.geom.*;import java.awt.image.*;import javax.imageio.ImageIO;import static abc.Track.*;
/** Production scenery for the two approved variants. All walls come from Track.next. */
final class ModernScenes {
 static final BufferedImage ATLAS=load("atlas-2.9.png"),PLAZA=load("praca-aprovada.png");
 static final BufferedImage[] ART=slice();
 static BufferedImage load(String name){try{java.net.URL u=ModernScenes.class.getResource("/scenery/"+name);if(u==null)throw new IllegalStateException("Cenário ausente: "+name);return ImageIO.read(u);}catch(java.io.IOException ex){throw new IllegalStateException(ex);}}
 static BufferedImage[] slice(){BufferedImage[] a=new BufferedImage[24];int w=ATLAS.getWidth()/6,h=ATLAS.getHeight()/4;
  for(int id=0;id<24;id++){int x0=id%6*w,y0=id/6*h,minX=w,minY=h,maxX=0,maxY=0;
   for(int y=0;y<h;y++)for(int x=0;x<w;x++)if((ATLAS.getRGB(x0+x,y0+y)>>>24)>170){minX=Math.min(minX,x);maxX=Math.max(maxX,x);minY=Math.min(minY,y);maxY=Math.max(maxY,y);}
   BufferedImage b=new BufferedImage(maxX-minX+1,maxY-minY+1,BufferedImage.TYPE_INT_ARGB);
   for(int y=minY;y<=maxY;y++)for(int x=minX;x<=maxX;x++){int c=ATLAS.getRGB(x0+x,y0+y);if((c>>>24)>100)b.setRGB(x-minX,y-minY,c);}
   a[id]=b;
  }return a;
 }
 static void sprite(Graphics2D g,int id,double x,double y,double w,double h){BufferedImage b=ART[id];AffineTransform a=AffineTransform.getTranslateInstance(x,y);a.scale(w/b.getWidth(),h/b.getHeight());g.drawImage(b,a,null);}
 static Color c(String hex){return Game.color(hex);}
 static void backdrop(Graphics2D g,Track t,int x,int y,int w,int h,double camera,double time){
  if(t.level==8){HouseScene.backdrop(g,x,y,w,h);return;}
  Shape clip=g.getClip();g.clipRect(x,y,w,h);
  if(t.level==14){
   // The approved artwork itself forms the distant skyline, rather than a substitute drawing.
   g.drawImage(PLAZA,x,y,x+w,y+h,0,138,PLAZA.getWidth(),267,null);
   g.setColor(new Color(35,75,35,40));g.fillRect(x,y+h-4,w,4);
  }else{
   g.setPaint(new GradientPaint(x,y,c("194D34"),x,y+h,c("648A43")));g.fillRect(x,y,w,h);
   for(int i=-1;i<12;i++){double xx=x+i*137-camera*2%137;Graphics2D z=(Graphics2D)g.create();sprite(z,i%3==0?12:16,xx,y-6,155,122);z.dispose();}
   g.setColor(c("183D2F"));g.fillRoundRect(x+18,y+12,320,33,10,10);Game.text(g,"SELVA • QUEM PISA DESCOBRE",x+31,y+35,16,true,Color.WHITE);
  }g.setClip(clip);
 }
 static void tile(Graphics2D g,Track t,double x,double y){
  if(t.level==8){HouseScene.tile(g,x,y);return;}
  g.setColor(c(t.level==14?"E9DDAD":"DBB676"));g.fill(new Rectangle2D.Double(x,y,1,1));
  sprite(g,t.level==14?11:17,x,y,1.01,1.01);
  if(t.level==6){g.setColor(new Color(119,91,46,24));g.fill(new Ellipse2D.Double(x+.16,y+.27,.08,.035));}
 }
 static void wall(Graphics2D g,Track t,double x,double y,double xx,double yy){
  if(t.level==8){HouseScene.wall(g,x,y,xx,yy);return;}
  boolean vertical=Math.abs(x-xx)<.01;Graphics2D z=(Graphics2D)g.create();z.translate(x,y);if(vertical)z.rotate(Math.PI/2);
  // Narrow textured barriers retain the original corridor clearance.
  z.setColor(new Color(31,57,25,100));z.setStroke(new BasicStroke(.27f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));z.draw(new Line2D.Double(0,.035,1,.035));
  sprite(z,t.level==14?10:21,-.04,-.16,1.08,.30);
  if(t.level==14&&Math.floorMod((int)(x*5+y*11),9)==0)sprite(z,9,.08,-.21,.82,.28);
  z.dispose();
 }
 static void props(Graphics2D g,Race r){
  if(r.security!=null){HouseScene.props(g,r);return;}
  Track t=r.map;if(!t.staticVariant())return;
  // Tall props sit on closed wall edges. They fade near racers; no new collision shapes.
  for(Cell cell:t.cells){int hash=Math.floorMod(cell.x*47+cell.y*19,113);if(cell.next[3]!=null)continue;
   int id=-1;double w=.6,h=.5;
   if(t.level==14){if(hash%29==3){id=2;w=.34;h=1.28;}else if(hash==20){id=3;w=.82;h=.48;}else if(hash==65){id=4;w=.85;h=.94;}}
   else if(hash==3||hash==42){id=13;w=.7;h=.45;}else if(hash==20){id=12;w=.75;h=.85;}
   if(id<0)continue;double px=cell.x+.5,py=cell.y;
   float alpha=1;for(Race.Pilot p:r.racers)if(!p.eliminated&&Math.abs(p.x()-px)<.9&&Math.abs(p.y()-(py-.2))<1.1)alpha=.28f;
   Graphics2D z=(Graphics2D)g.create();z.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,alpha));sprite(z,id,px-w*.5,py-h+.1,w,h);z.dispose();
  }
 }
 static void finish(Graphics2D g,Track t){if(t.level==8){HouseScene.finish(g,t);return;}double x=t.width+.25;
  if(t.level==14){sprite(g,1,x,t.height/2.-1.1,2.1,1.6);sprite(g,3,x,t.height/2.+1,2,.9);}
  else{sprite(g,16,x,t.height/2.-2,2.2,2.3);sprite(g,13,x,t.height/2.+.5,1.8,1);}
  StageScenery.label(g,"CHEGADA",x,t.height/2.-1.3,.23,c("173E36"));
 }
 static String status(Race r){if(r.security!=null)return HouseScene.status(r,0);if(r.map.mines!=null)return r.map.mines.detonated+" bombas desarmadas";
  if(r.done)return "Corrida encerrada";
  if(r.elimination.alive(r)<=2)return "RETA FINAL • 2 CORREDORES";
  int seconds=(int)Math.ceil(r.elimination.remaining(r));return (seconds<=5?"ELIMINAÇÃO EM ":"Próximo corte: ")+String.format(java.util.Locale.ROOT,"%02d s",seconds);
 }
 static String help(Race r){if(r.security!=null)return "Capturado ou caiu: volta à largada";return r.map.mines!=null?"Bombas ocultas • explodiu, abriu atalho para todos":"Último lugar é eliminado • disputa final com 2";}
 static void effects(Graphics2D g,Race r){
  if(!r.map.staticVariant())return;
  if(r.map.mines!=null)for(MineField.Mine m:r.map.mines.all)if(!m.armed){
   g.setColor(new Color(81,55,29,90));g.fill(new Ellipse2D.Double(m.cell.x+.27,m.cell.y+.36,.46,.26));
   g.setColor(new Color(58,42,25,95));g.setStroke(new BasicStroke(.025f));g.draw(new Line2D.Double(m.cell.x+.34,m.cell.y+.44,m.cell.x+.63,m.cell.y+.50));
  }
  for(Race.Blast b:r.blasts){double age=r.time-b.born;if(age<0||age>.38)continue;double a=age/.38;
   Graphics2D z=(Graphics2D)g.create();z.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,(float)(1-a)));z.translate(b.x,b.y);
   if(!b.cut){
    for(int i=0;i<9;i++){double angle=i*2*Math.PI/9,rr=.14+a*.6,rad=.14+.12*a;z.setColor(i%2==0?c("F8AE32"):c("E75A28"));z.fill(new Ellipse2D.Double(Math.cos(angle)*rr-rad,Math.sin(angle)*rr-rad,rad*2,rad*2));}
    z.setColor(c("FFF0A5"));z.fill(new Ellipse2D.Double(-.2-a*.12,-.2-a*.12,.4+a*.24,.4+a*.24));
    z.setColor(new Color(77,70,58,140));for(int i=0;i<4;i++)z.fill(new Ellipse2D.Double(-.32+i*.18,-.4-a*.6,.25,.25));
   }else {for(int i=0;i<12;i++){double q=i*2*Math.PI/12;z.setColor(i%2==0?c("E3B854"):c("B64F32"));z.fill(new Rectangle2D.Double(Math.cos(q)*a*.9,Math.sin(q)*a*.9,.09,.09));}}
   z.dispose();
  }
 }
}
