package abc;
import java.util.*;
import static abc.Track.*;
public class StageCheck {
 static int checks;
 static void check(boolean yes,String text){checks++;if(!yes)throw new AssertionError(text);}
 static Race fresh(int lv){Race r=new Race(lv,1709,1);r.countdown=0;for(int i=1;i<4;i++)r.racers[i].finish=999;return r;}
 static void place(Race r,double x,double y){Race.Pilot p=r.racers[0];p.wx=x;p.wy=y;p.cell=r.map.at((int)x,(int)y);p.to=null;p.vx=p.vy=0;p.immunity=0;p.portalLock=0;}
 static void tick(Race r,int dir,double seconds){for(int n=0;n<(int)Math.round(seconds*100);n++)r.tick(.01,dir,false);}
 static StageRules.Feature first(Race r,StageRules.Kind k){for(StageRules.Feature f:r.map.challenge.features)if(f.kind==k)return f;throw new AssertionError("Mecanismo ausente: "+k);}
 public static void main(String[] args){
  for(int lv=3;lv<Track.COUNT;lv++)for(int seed=1;seed<=5;seed++){
   if(lv==6||lv==8||lv==14)continue;
   Track t=new Track(lv,seed);check(t.challenge!=null&&!t.challenge.features.isEmpty(),"Fase possui mecanismo real");
   for(Cell start:t.start)check(!Track.path(start,t.goal,null).isEmpty(),"Rota conectada ao destino");
   for(Sensor sensor:t.sensors){Cell c=sensor.room.tile[10][sensor.column];check(Track.degree(c)>0,"Sensor cobre corredor útil");check(!t.challenge.botAvoid(c,3),"Retorno seguro");}
   Race r=fresh(lv);Race.Pilot p=r.racers[0];place(r,4.5,4.5);
   for(int n=0;n<150&&p.wy<10.46;n++)r.tick(.01,1,false);
   check(Math.abs(p.wy-10.5)<.1,"Desvio permanente acessível "+lv);
   tick(r,0,25);check(p.finish>=0&&p.falls==0,"Fase vencível pelo controle real "+lv+" x="+p.wx+" y="+p.wy+" falls="+p.falls+" finish="+p.finish);
   check(p.checkpointIndex==2,"Sensores registram passagem em ordem "+lv);
  }
  Race r=fresh(3);StageRules.Feature f=first(r,StageRules.Kind.BRIDGE);
  r.time=.1;place(r,f.x+1.5,f.y+.5);r.tick(.01,-1,false);check(r.racers[0].falls==0,"Ponte aberta sustenta");
  r.time=3;place(r,f.x+1.5,f.y+.5);r.tick(.01,-1,false);check(r.racers[0].falls==1,"Ponte recolhida retorna ao marco");
  r=fresh(4);f=first(r,StageRules.Kind.PRESS);r.time=1;place(r,f.x+.5,f.y+.5);r.tick(.01,-1,false);check(r.racers[0].falls==0,"Prensa recolhida permite atravessar");
  r.time=3;place(r,f.x+.5,f.y+.5);r.tick(.01,-1,false);check(r.racers[0].falls==1,"Prensa ativa tem colisão");
  r=fresh(5);f=first(r,StageRules.Kind.WIND);place(r,f.x+1.5,2.5);double y=r.racers[0].wy;tick(r,-1,.1);check(r.racers[0].wy>y+.08,"Vento realmente desloca o corredor");
  check(r.racers[0].falls==0&&!r.map.challenge.blocked(r.racers[0].wx,r.racers[0].wy,Race.RADIUS),"Vento respeita paredes");
  // Level 6 now uses MineField; Acceptance29 covers consumed bombs and respawns.
  r=fresh(7);f=first(r,StageRules.Kind.PORTAL);StageRules.Feature dest=r.map.challenge.features.get(f.partner);place(r,f.x+.5,f.y+.5);r.tick(.01,-1,false);
  check(r.racers[0].cell==r.map.at((int)dest.x,(int)dest.y),"Portal muda de setor");tick(r,-1,.5);check(r.racers[0].cell==r.map.at((int)dest.x,(int)dest.y),"Recarga impede laço involuntário");
  // Casa Branca is covered by HouseCheck.
  r=fresh(9);f=first(r,StageRules.Kind.TRAM);place(r,r.map.challenge.platformX(f,0),f.y+.5);double before=r.racers[0].wx;tick(r,-1,3.8);
  check(r.racers[0].falls==0&&r.racers[0].wx>before+4.8,"Vagão transporta até a outra estação");
  r=fresh(9);f=first(r,StageRules.Kind.TRAM);place(r,f.x+3,f.y+.5);r.tick(.01,-1,false);check(r.racers[0].falls==1,"Vão sem plataforma retorna ao marco");
  r=fresh(10);f=first(r,StageRules.Kind.ICE);place(r,f.x+2.5,f.y+.5);tick(r,0,.4);before=r.racers[0].wx;tick(r,-1,.1);check(r.racers[0].wx>before+.1&&r.racers[0].vx>1,"Gelo mantém inércia ao soltar controle");
  check(r.map.at(13,2).next[0]==null&&r.map.at(13,2).next[1]!=null,"Gelo exige curva em vez de reta livre");
  check(r.map.challenge.icy(15.5,3.5),"Curva também tem inércia");
  r=fresh(11);f=first(r,StageRules.Kind.SWEEPER);place(r,f.x+1.5,r.map.challenge.sweepY(f,.01));r.tick(.01,-1,false);check(r.racers[0].falls==1,"Varredor tem colisão no desenho");
  r=fresh(12);Set<StageRules.Kind> kinds=new HashSet<>();for(StageRules.Feature a:r.map.challenge.features)kinds.add(a.kind);check(kinds.size()>=4,"Final combina regras aprendidas");
  System.out.println("OK: "+checks+" verificações das demais fases, controles, desvio, sensores e mecanismos.");
 }
}
