package abc;
public class VariantBots29 {
 public static void main(String[]args){int maps=0,finishers=0;
  for(int level:new int[]{6,14})for(int seed=1;seed<=4;seed++){
   Race r=new Race(level,seed,1);r.countdown=0;if(level==14){r.human[0]=false;r.network=true;}
   for(int n=0;n<60000&&!r.done&&(level==14||r.finished<3);n++)r.tick(.01,-1,false);
   if(level==6){for(int id=1;id<4;id++)if(r.racers[id].finish<0)throw new AssertionError("Bot não concluiu Campo Minado: "+seed+" / "+id);finishers+=3;}
   else if(r.elimination.winner<0)throw new AssertionError("Finalistas não concluíram a praça: "+seed);
   if(level==14)finishers++;maps++;System.out.printf("%s mapa %d: %.2f s; chegadas %d; minas %d; cortes %d%n",Track.NAMES[level],seed,r.time,r.finished,r.map.mines==null?0:r.map.mines.detonated,r.elimination==null?0:r.elimination.cuts);
  }System.out.println("OK: "+maps+" mapas novos; "+finishers+" conclusões por bots competitivos, sem visão das bombas ocultas.");
 }
}
