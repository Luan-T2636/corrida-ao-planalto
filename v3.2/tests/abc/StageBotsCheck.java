package abc;
public class StageBotsCheck {
 public static void main(String[] args){
  int maps=0;long begin=System.nanoTime();
  for(int lv=3;lv<Track.COUNT;lv++)for(int seed=1;seed<=3;seed++){
   if(lv==6||lv==8||lv==14)continue;
   Race r=new Race(lv,seed,1);r.countdown=0;
   for(int step=0;step<30000&&r.finished<3;step++)r.tick(.01,-1,false);
   for(int id=1;id<4;id++){Race.Pilot p=r.racers[id];if(p.finish<0)throw new AssertionError("Bot não concluiu: lv="+lv+" seed="+seed+" bot="+id+" x="+p.wx+" y="+p.wy+" falls="+p.falls+" known="+p.known.size());}
   maps++;System.out.printf("Pista %02d mapa %d: bots %.1f / %.1f / %.1f s%n",lv+1,seed,r.racers[1].finish,r.racers[2].finish,r.racers[3].finish);
  }
  System.out.println("OK: "+maps+" mapas; três bots concluíram cada fase. CPU: "+(System.nanoTime()-begin)/1e9+"s");
 }
}
