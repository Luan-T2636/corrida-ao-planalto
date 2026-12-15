package abc;
public class BeltCheck {
 public static void main(String[] args){
  int samples=0;
  for(int seed=1;seed<=20;seed++){
   Race r=new Race(1,seed);r.countdown=0;
   for(int step=0;step<40000&&r.finished<r.racers.length-1;step++){
    r.tick(.01,-1,false);
    if(step%25!=0)continue;
    for(Race.Pilot p:r.racers)if(p.finish<0){
     samples++;
     if(r.blocked(p.wx,p.wy,r.map.walls()))
      throw new AssertionError("Sobreposição na esteira: seed="+seed+" piloto="+p.id+" t="+r.time+" x="+p.wx+" y="+p.wy);
    }
   }
  }
  System.out.println("OK: "+samples+" amostras de posição livre nas esteiras.");
 }
}
