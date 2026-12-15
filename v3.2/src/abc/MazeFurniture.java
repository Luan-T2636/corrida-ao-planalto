package abc;
import java.awt.*;
import java.awt.geom.*;
import static abc.Track.*;

/** Environmental walls: furniture follows the very same closed edge as the collision. */
final class MazeFurniture {
 static Color c(String hex){return Game.color(hex);}
 static void box(Graphics2D g,Color color,double x,double y,double w,double h,double arc){g.setColor(color);g.fill(new RoundRectangle2D.Double(x,y,w,h,arc,arc));}
 static int internalCount(Track t){int n=0;for(Cell a:t.cells)if(t.challenge==null||Track.degree(a)>0)for(int d:new int[]{0,1})if(a.next[d]==null&&a.x>1&&a.x<t.width-2&&a.y>1&&a.y<t.height-2)n++;return n;}
 static void draw(Graphics2D original,Track t,boolean moving,double x,double y,double xx,double yy){
  double length=Math.hypot(xx-x,yy-y);if(length<.3)return;
  Graphics2D g=(Graphics2D)original.create();g.translate((x+xx)/2,(y+yy)/2);g.rotate(Math.atan2(yy-y,xx-x));g.scale(length,1);
  int env=t.environment,index=Math.floorMod((int)(x*17+y*11),4);
  // Width across the passage stays within the existing wall's visual kerb.
  if(env==0){
   if(index==0){box(g,c("52654A"),-.39,-.105,.78,.21,.08);box(g,c("718A52"),-.35,-.075,.70,.15,.06);
    for(int i=0;i<4;i++){g.setColor(c(i%2==0?"B5BB70":"829B57"));g.fill(new Ellipse2D.Double(-.30+i*.17,-.06,.12,.12));}}
   else if(index==1){box(g,c("314B46"),-.36,-.10,.72,.20,.05);for(int i=0;i<3;i++)box(g,c("C4A270"),-.32,-.065+i*.05,.64,.035,.02);}
   else {box(g,c("C7B77F"),-.42,-.08,.84,.16,.04);for(int i=0;i<4;i++){g.setColor(c(i%2==0?"4A6958":"E8DAA5"));g.fill(new Rectangle2D.Double(-.38+i*.20,-.065,.15,.13));}}
  }else if(env==1||env==5){
   box(g,c("EBE7D5"),-.44,-.08,.88,.16,.04);box(g,c(moving?"B19C61":"A0AE8A"),-.37,-.05,.74,.10,.03);
   for(double a=-.35;a<.45;a+=.35){box(g,c("FFFAE8"),a-.035,-.105,.07,.21,.04);box(g,c("CFAD58"),a-.04,-.02,.08,.04,.02);}
   if(index==0){box(g,c("486F4D"),-.19,-.09,.38,.18,.10);box(g,c("719454"),-.14,-.07,.28,.14,.08);}
  }else if(env==2){
   box(g,c("72898C"),-.45,-.075,.9,.15,.05);
   for(double a=-.32;a<.4;a+=.32){box(g,c(index%2==0?"6C8693":"B3884E"),a-.12,-.09,.24,.18,.04);box(g,c("CED2BB"),a-.10,-.02,.20,.025,.01);box(g,c("354F57"),a-.07,-.115,.14,.04,.02);}
  }else if(env==3){
   box(g,c("3B536A"),-.44,-.09,.88,.18,.04);
   for(double a=-.30;a<.4;a+=.30){box(g,c("668697"),a-.12,-.09,.24,.18,.06);box(g,c("B5C3BE"),a-.09,-.04,.18,.03,.02);}
  }else{
   box(g,c("765936"),-.48,-.075,.96,.15,.07);box(g,c("BA925A"),-.43,-.045,.86,.045,.03);
   for(double a=-.31;a<.4;a+=.28){g.setColor(c("436A45"));g.fill(new Ellipse2D.Double(a-.085,-.105,.17,.21));g.setColor(c("799751"));g.fill(new Ellipse2D.Double(a-.045,-.075,.09,.15));}
  }
  g.dispose();
 }
}
