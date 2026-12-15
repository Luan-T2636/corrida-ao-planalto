package abc;

public class Checks {
    public static void main(String[] args){
        for(int level=0;level<3;level++)for(int seed=1;seed<=20;seed++){
            Race race=new Race(level,seed);race.countdown=0;
            for(int step=0;step<120000&&race.finished<race.racers.length-1;step++)race.tick(.01,-1,false);
            for(int bot=1;bot<race.racers.length;bot++)if(race.racers[bot].finish<0)
                throw new AssertionError("Bot não concluiu: pista "+level+", semente "+seed+", bot "+bot);
            System.out.printf("Pista %d / mapa %d: bots em %.1fs, %.1fs e %.1fs%n",
                level+1,seed,race.racers[1].finish,race.racers[2].finish,race.racers[3].finish);
        }
        System.out.println("OK: 60 mapas, os três bots concluíram.");
    }
}
