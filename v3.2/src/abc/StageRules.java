package abc;

import java.awt.*;
import java.awt.geom.*;
import java.io.*;
import java.util.*;
import static abc.Track.*;

/** Ten different, deterministic course mechanics. The server owns their state. */
final class StageRules {
    enum Kind { BRIDGE, PRESS, WIND, CRUMBLE, PORTAL, LEVER, GATE, TRAM, ICE, SWEEPER, CARGO, SPOTLIGHT }
    static final class Feature {
        final Kind kind;final double x,y,w,h;final int group,lane;
        int partner=-1;double triggered=-100;
        Feature(Kind kind,double x,double y,double w,double h,int group,int lane){this.kind=kind;this.x=x;this.y=y;this.w=w;this.h=h;this.group=group;this.lane=lane;}
        boolean contains(double px,double py){return px>=x&&py>=y&&px<x+w&&py<y+h;}
    }
    double now;
    final Track map;
    final java.util.List<Feature> features=new ArrayList<>();
    final boolean[] toggled=new boolean[3];
    final double[] leverReady=new double[3];
    final java.util.List<Rectangle2D.Double> walls;
    StageRules(Track map){
        this.map=map;
        for(int group=0;group<3;group++){
            int b=8+group*22;
            switch(map.level){
                case 3:bridges(b,group);break;
                case 4:presses(b,group);break;
                case 5:wind(b,group);break;
                case 6:crumbles(b,group);break;
                case 7:portals(b,group);break;
                case 8:levers(b,group);break;
                case 9:trams(b,group);break;
                case 10:ice(b,group);break;
                case 11:sweepers(b,group);break;
                case 13:for(int lane=0;lane<3;lane++)add(Kind.CARGO,b+3,new int[]{2,5,8}[lane],12,1,group,lane);break;
                case 14:add(Kind.SPOTLIGHT,b+2,1,14,8,group,0);break;
                case 12:
                    if(group==0)bridges(b,group);
                    else if(group==1){add(Kind.WIND,b+1,1,3.6,8,group,group%2);ice(b,group);}
                    else {crumbles(b,group);sweepers(b,group);}
                    break;
                default:throw new IllegalArgumentException("Fase desconhecida");
            }
        }
        walls=map.walls();
    }
    private Feature add(Kind k,double x,double y,double w,double h,int group,int lane){Feature f=new Feature(k,x,y,w,h,group,lane);features.add(f);return f;}
    private void bridges(int b,int group){for(int lane=0;lane<3;lane++)add(Kind.BRIDGE,b+6,new int[]{2,5,8}[lane],3,1,group,lane);}
    private void presses(int b,int group){for(int lane=0;lane<3;lane++)for(int n=0;n<2;n++)add(Kind.PRESS,b+4+n*6,new int[]{2,5,8}[lane],2,1,group,lane+n);}
    private void wind(int b,int group){add(Kind.WIND,b+3,1,12,8,group,group%2);}
    private void crumbles(int b,int group){for(int y:new int[]{2,5,8})for(int x=b+3;x<b+15;x+=2)add(Kind.CRUMBLE,x,y,1,1,group,0);}
    private void portals(int b,int group){
        int i=features.size();Feature a=add(Kind.PORTAL,b+2,2,1,1,group,0),z=add(Kind.PORTAL,b+15,8,1,1,group,1);a.partner=i+1;z.partner=i;
    }
    private void levers(int b,int group){add(Kind.LEVER,b+2,5,1,1,group,0);add(Kind.GATE,b+9.4,5,.22,1,group,0);add(Kind.GATE,b+9.4,2,.22,1,group,1);}
    private void trams(int b,int group){for(int lane=0;lane<3;lane++)add(Kind.TRAM,b+7,new int[]{2,5,8}[lane],5,1,group,lane);}
    private void ice(int b,int group){for(int y:new int[]{2,5,8})add(Kind.ICE,b+2,y,14,2,group,0);}
    private void sweepers(int b,int group){add(Kind.SWEEPER,b+9,1,3,8,group,0);}
    double cargoX(Feature f,double time){return f.x+f.w*.5+Math.sin(time*.85+f.lane*2.1+f.group)*f.w*.44;}
    boolean spotlight(Feature f,double x,double y,double time){return f.contains(x,y)&&Math.abs(y-(f.y+f.h/2+Math.sin(time*.8+f.group)*3.3))<.7;}
    boolean bridgeOpen(Feature f,double time){return (time+f.group*.55+f.lane*2.7)%5.4<2.7;}
    boolean pressDown(Feature f,double time){double t=(time+f.group*.7+f.lane*.85)%4.6;return t>=2.5&&t<3.8;}
    boolean gateClosed(Feature f){return toggled[f.group]?(f.lane==1):(f.lane==0);}
    boolean collapsed(Feature f,double time){double t=time-f.triggered;return t>=.8&&t<5.2;}
    double platformX(Feature f,double time){double t=(time+f.lane*1.2+f.group*.8)%8;return f.x-.45+(t<4?t:8-t)/4*(f.w+.9);}
    boolean onPlatform(Feature f,double x,double y,double time){return Math.abs(x-platformX(f,time))<.78&&y>=f.y+.04&&y<=f.y+.96;}
    double sweepY(Feature f,double time){return f.y+f.h/2+Math.sin(time*1.25+f.group*1.8)*3;}
    private boolean dangerous(Feature f,double x,double y,double time){
        if(f.kind==Kind.CARGO)return Math.abs(x-cargoX(f,time))<.62&&Math.abs(y-f.y-.5)<.5;
        if(f.kind==Kind.SWEEPER)return Math.abs(y-sweepY(f,time))<.25&&x>f.x-.2&&x<f.x+f.w+.2;
        if(!f.contains(x,y))return false;
        switch(f.kind){
            case BRIDGE:return !bridgeOpen(f,time);
            case PRESS:return pressDown(f,time);
            case CRUMBLE:return collapsed(f,time);
            case TRAM:return !onPlatform(f,x,y,time);
            default:return false;
        }
    }
    boolean botAvoid(Cell c,double time){
        for(Feature f:features){
            if(f.kind==Kind.GATE&&gateClosed(f)&&Math.abs(c.x+.5-(f.x+f.w/2))<.8&&c.y==f.y)return true;
            if(dangerous(f,c.x+.5,c.y+.5,time))return true;
        }
        return false;
    }
    boolean blocked(double x,double y,double radius){
        if(x<radius||x>map.width-radius||y<radius||y>map.height-radius)return true;
        for(Rectangle2D.Double wall:walls)if(wall.intersects(x-radius,y-radius,radius*2,radius*2))return true;
        for(Feature f:features)if(f.kind==Kind.GATE&&gateClosed(f)&&new Rectangle2D.Double(f.x,f.y,f.w,f.h).intersects(x-radius,y-radius,radius*2,radius*2))return true;
        return false;
    }
    double speedFactor(double x,double y){for(Feature f:features)if(f.kind==Kind.SPOTLIGHT&&spotlight(f,x,y,now))return .45;return y>=9.8&&x>=6&&x<map.width-6?.72:1;}
    boolean icy(double x,double y){for(Feature f:features)if(f.kind==Kind.ICE&&f.contains(x,y))return true;return false;}
    double windY(double x,double y,double time){
        double force=0;for(Feature f:features)if(f.kind==Kind.WIND&&f.contains(x,y))force+=(f.lane==0?1:-1)*(1.65+.45*Math.sin(time*1.2+f.group));return force;
    }
    boolean canInteract(Race.Pilot p,double time){
        for(Feature f:features)if(f.kind==Kind.LEVER&&Math.hypot(p.x()-f.x-.5,p.y()-f.y-.5)<1.05&&time>=leverReady[f.group])return true;
        return false;
    }
    void interact(Race.Pilot p,double time){
        for(Feature f:features)if(f.kind==Kind.LEVER&&Math.hypot(p.x()-f.x-.5,p.y()-f.y-.5)<1.05&&time>=leverReady[f.group]){
            toggled[f.group]=!toggled[f.group];leverReady[f.group]=time+2;return;
        }
    }
    boolean carry(Race.Pilot p,double oldTime,double time){
        for(Feature f:features)if(f.kind==Kind.TRAM&&onPlatform(f,p.wx,p.wy,oldTime)){
            double dx=platformX(f,time)-platformX(f,oldTime);
            if(!blocked(p.wx+dx,p.wy,Race.RADIUS))p.wx+=dx;
            return f.contains(p.wx,p.wy);
        }
        return false;
    }
    void touch(Race race,Race.Pilot p){
        now=race.time;
        for(Feature f:features)if(dangerous(f,p.wx,p.wy,race.time)&&p.immunity<=0){race.respawn(p);return;}
        for(Feature f:features){
            if(!f.contains(p.wx,p.wy))continue;
            if(f.kind==Kind.CRUMBLE&&race.time-f.triggered>=7)f.triggered=race.time;
            if(f.kind==Kind.PORTAL&&p.portalLock<=0&&Math.hypot(p.wx-f.x-.5,p.wy-f.y-.5)<.30){
                Feature dest=features.get(f.partner);p.wx=dest.x+.5;p.wy=dest.y+.5;p.cell=map.at((int)dest.x,(int)dest.y);
                p.to=null;p.vx=p.vy=0;p.portalLock=1.15;p.returnFlash=.45;race.arrive(p);return;
            }
        }
    }
    String status(Race race){
        switch(map.level){
            case 3:return "Pontes alternam a cada 2,7 s";
            case 4:return "Carrinhos: observe o sinal amarelo";
            case 5:return "Cabine oscilando: procure abrigo";
            case 6:return "Piso racha e cai em 0,8 s";
            case 7:return "Portais: pares com cor e símbolo";
            case 8:return "E perto da alavanca troca as portas";
            case 9:return "Balsas: embarque e aguarde a margem";
            case 10:return "Piso molhado: antecipe a curva e a frenagem";
            case 11:return "Espere o varredor passar";
            case 13:return "Bagagens em trânsito: espere uma abertura";
            case 14:return "Holofotes: fora do feixe você recupera a velocidade";
            default:return "Três rotas, diferentes riscos";
        }
    }
    void write(DataOutputStream out)throws IOException{
        out.writeInt(features.size());for(Feature f:features)out.writeDouble(f.triggered);
        for(int i=0;i<3;i++){out.writeBoolean(toggled[i]);out.writeDouble(leverReady[i]);}
    }
    void read(DataInputStream in)throws IOException{
        if(in.readInt()!=features.size())throw new IOException("Mecanismos incompatíveis");
        for(Feature f:features)f.triggered=in.readDouble();for(int i=0;i<3;i++){toggled[i]=in.readBoolean();leverReady[i]=in.readDouble();}
    }
    static void base(Graphics2D g,Track map){
        if(map.environment>=0){StoryEnvironment.map(g,map,-1);return;}
        g.setColor(Game.color("365D42"));g.fill(new Rectangle2D.Double(0,0,map.width,map.height));
        for(Cell c:map.cells)if(Track.degree(c)>0){
            g.setColor((c.x+c.y)%2==0?Game.color("F0E9D4"):Game.color("E9E2CB"));g.fill(new Rectangle2D.Double(c.x,c.y,1,1));
            for(int d=0;d<4;d++)if(c.next[d]==null){
                double x=c.x+(d==0?1:0),y=c.y+(d==1?1:0);
                ElectionTheme.wall(g,false,x,y,x+(d%2==1?1:0),y+(d%2==0?1:0),.09);
            }
        }
        // Permanent route is legible but longer; every timed hazard has a bypass.
        g.setColor(new Color(44,112,81,65));g.fill(new Rectangle2D.Double(6,10,map.width-12,1));
        g.setColor(new Color(85,113,83,110));g.setStroke(new BasicStroke(.025f));
        for(double x=6.2;x<map.width-6;x+=.6){g.draw(new RoundRectangle2D.Double(x,10.18,.40,.24,.07,.07));g.draw(new RoundRectangle2D.Double(x+.12,10.58,.33,.22,.07,.07));}
    }
    private void label(Graphics2D g,String s,double x,double y,double size,Color color){
        Graphics2D z=(Graphics2D)g.create();z.translate(x,y);z.scale(size,size);z.setColor(color);z.setFont(new Font("SansSerif",Font.BOLD,1));z.drawString(s,0,0);z.dispose();
    }
    void draw(Graphics2D g,double time){
        if(map.environment>=0){StageScenery.features(g,this,time);return;}
        Color gold=Game.color("D3A43D"),red=Game.color("C45445"),blue=Game.color("237790"),dark=Game.NAVY;
        for(int section=0;section<3;section++)label(g,"DESVIO SEGURO • PISO LENTO",8+section*22,10.74,.28,Game.NAVY);
        for(Feature f:features){
            double x=f.x,y=f.y;g.setStroke(new BasicStroke(.055f));
            switch(f.kind){
                case BRIDGE:
                    g.setColor(Game.color("2A6873"));g.fill(new Rectangle2D.Double(x,y,f.w,f.h));
                    if(bridgeOpen(f,time)){
                        double phase=(time+f.group*.55+f.lane*2.7)%5.4;
                        g.setColor(phase>2.1&&(int)(time*10)%2==0?gold:Game.color("C69A5E"));g.fill(new Rectangle2D.Double(x,y+.07,f.w,.86));
                        g.setColor(Game.color("704F34"));for(double a=x+.15;a<x+f.w;a+=.3)g.draw(new Line2D.Double(a,y+.08,a,y+.92));
                    }else {g.setColor(new Color(206,232,225,120));for(double a=x+.2;a<x+f.w;a+=.7)g.draw(new Arc2D.Double(a,y+.3,.45,.3,0,180,Arc2D.OPEN));}
                    g.setColor(bridgeOpen(f,time)?Game.BLUE:red);g.fill(new Ellipse2D.Double(x-.18,y+.2,.17,.17));break;
                case PRESS:
                    boolean down=pressDown(f,time);double phase=(time+f.group*.7+f.lane*.85)%4.6;
                    g.setColor(phase>=1.8&&phase<2.5?gold:down?red:Game.color("A5BBA2"));g.fill(new Rectangle2D.Double(x,y,f.w,1));
                    double reach=down?.47:.10;g.setColor(Game.color("5B6460"));g.fill(new Rectangle2D.Double(x,y,f.w,reach));g.fill(new Rectangle2D.Double(x,y+1-reach,f.w,reach));
                    g.setColor(gold);for(double a=x+.15;a<x+f.w;a+=.4)g.draw(new Line2D.Double(a,y+.14,a+.2,y+.32));break;
                case WIND:
                    g.setColor(new Color(74,143,177,32));g.fill(new Rectangle2D.Double(x,y,f.w,f.h));
                    g.setColor(new Color(71,123,144,170));for(int i=0;i<12;i++){
                        double a=x+.3+i%6*2,b=y+((time*(f.lane==0?2:-2)+i*.7)%f.h+f.h)%f.h;
                        g.draw(new Line2D.Double(a,b,a,b+.55));g.draw(new Line2D.Double(a,b+.55,a-.1,b+.4));
                    }
                    for(double a=x+1;a<x+f.w;a+=4){g.setColor(blue);g.fill(new Ellipse2D.Double(a,y-.34,.7,.7));g.setColor(Color.WHITE);g.draw(new Line2D.Double(a+.35,y-.24,a+.35,y+.26));g.draw(new Line2D.Double(a+.1,y+.01,a+.6,y+.01));}break;
                case CRUMBLE:
                    double age=time-f.triggered;
                    g.setColor(collapsed(f,time)?Game.color("193B33"):age<.8?gold:Game.color("BAA27B"));g.fill(new Rectangle2D.Double(x+.04,y+.04,.92,.92));
                    g.setColor(dark);g.draw(new Line2D.Double(x+.18,y+.2,x+.48,y+.5));g.draw(new Line2D.Double(x+.48,y+.5,x+.3,y+.82));g.draw(new Line2D.Double(x+.48,y+.5,x+.85,y+.32));break;
                case PORTAL:
                    Color c=new Color[]{blue,Game.color("9D5996"),Game.color("BD7434")}[f.group];
                    g.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),60));g.fill(new Ellipse2D.Double(x-.1,y-.1,1.2,1.2));g.setColor(c);g.setStroke(new BasicStroke(.12f));g.draw(new Ellipse2D.Double(x+.1,y+.1,.8,.8));
                    label(g,new String[]{"A","B","C"}[f.group],x+.33,y+.68,.48,dark);break;
                case LEVER:
                    g.setColor(gold);g.fill(new RoundRectangle2D.Double(x+.12,y+.15,.76,.70,.13,.13));g.setColor(dark);g.draw(new Line2D.Double(x+.5,y+.65,x+(toggled[f.group]?.72:.28),y+.25));g.fill(new Ellipse2D.Double(x+(toggled[f.group]?.62:.18),y+.15,.2,.2));
                    label(g,"E",x+.37,y+.93,.25,dark);break;
                case GATE:
                    if(gateClosed(f)){g.setColor(red);g.fill(new Rectangle2D.Double(x,y,f.w,f.h));g.setColor(gold);for(double a=y+.12;a<y+f.h;a+=.24)g.draw(new Line2D.Double(x,a,x+f.w,a+.15));}
                    else {g.setColor(Game.BLUE);g.draw(new Line2D.Double(x,y+.07,x+.25,y+.07));}break;
                case TRAM:
                    g.setColor(Game.color("355F6A"));g.fill(new Rectangle2D.Double(x,y,f.w,1));
                    g.setColor(new Color(173,216,216,120));g.draw(new Line2D.Double(x,y+.5,x+f.w,y+.5));
                    double px=platformX(f,time);g.setColor(gold);g.fill(new RoundRectangle2D.Double(px-.78,y+.06,1.56,.88,.12,.12));g.setColor(dark);g.draw(new RoundRectangle2D.Double(px-.78,y+.06,1.56,.88,.12,.12));
                    g.draw(new Line2D.Double(px-.5,y+.23,px+.5,y+.23));g.draw(new Line2D.Double(px-.5,y+.77,px+.5,y+.77));break;
                case ICE:
                    for(int row=(int)y;row<y+f.h;row++)for(int column=(int)x;column<x+f.w;column++){
                        Cell tile=map.at(column,row);if(tile==null||Track.degree(tile)==0)continue;
                        g.setColor(new Color(135,203,217,180));g.fill(new Rectangle2D.Double(column+.055,row+.055,.89,.89));
                        g.setColor(new Color(245,255,255,210));g.draw(new Line2D.Double(column+.2,row+.8,column+.75,row+.2));
                    }break;
                case CARGO:
                    double cx=cargoX(f,time);g.setColor(new Color(220,170,55,40));g.fill(new Rectangle2D.Double(x,y,f.w,1));
                    g.setColor(Game.color("9B6748"));g.fill(new RoundRectangle2D.Double(cx-.6,y+.08,1.2,.84,.12,.12));g.setColor(gold);g.draw(new Rectangle2D.Double(cx-.3,y+.25,.6,.45));break;
                case SPOTLIGHT:
                    double sy=f.y+f.h/2+Math.sin(time*.8+f.group)*3.3;g.setColor(new Color(240,194,42,80));g.fill(new Rectangle2D.Double(x,sy-.7,f.w,1.4));g.setColor(gold);g.draw(new Rectangle2D.Double(x,sy-.7,f.w,1.4));break;
                case SWEEPER:
                    double by=sweepY(f,time);g.setColor(new Color(182,132,49,50));g.fill(new Rectangle2D.Double(x,y,f.w,f.h));
                    g.setColor(red);g.setStroke(new BasicStroke(.24f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(new Line2D.Double(x,by,x+f.w,by));g.setColor(gold);g.setStroke(new BasicStroke(.08f));g.draw(new Line2D.Double(x,by,x+f.w,by));break;
            }
        }
    }
}
