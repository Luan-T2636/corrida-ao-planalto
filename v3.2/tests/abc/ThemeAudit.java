package abc;
import java.nio.file.*;
import java.util.*;
import static abc.Track.*;
/** Renders the real game, not mockups; also checks prop/collision separation. */
public class ThemeAudit {
 static int checks;static void check(boolean yes,String message){checks++;if(!yes)throw new AssertionError(message);}
 public static void main(String[] args)throws Exception{
  Path out=Paths.get(args[0]);Files.createDirectories(out);System.setProperty("planalto.profile",out.resolve("audit-profile.properties").toString());Files.deleteIfExists(Paths.get(System.getProperty("planalto.profile")));
  Game g=new Game();g.setSize(Game.W,Game.H);g.profile.choose(1);g.story.fresh();long seed=20261112;
  check(!ElectionTheme.playable(4)&&ElectionTheme.PLAYABLE.length==9,"Alexandre é apenas apresentador");
  for(int c=0;c<15;c++){
   g.story.chapter=c;g.story.seed=seed;g.story.startChapter();g.race.countdown=0;g.race.time=2.3;g.banter.enabled=false;
   Track t=g.race.map;check(t.environment==StoryData.ENV[c]&&t.chapter==c,"Tema pertence ao capítulo");check(t.scenery!=null&&!t.scenery.props.isEmpty(),"Objetos de ambientação presentes");check(MazeFurniture.internalCount(t)>20,"Cenário integrado às paredes internas");
   for(StageScenery.Prop p:t.scenery.props)if(!p.exterior){check(t.scenery.blockedRectangle((int)p.x,(int)p.y,2,2),"Decoração não ocupa piso caminhável");}
   for(int who:g.race.characters)check(who!=4,"Narrador não entra na corrida");
   for(int where=0;where<3;where++){
    if(where>0){Cell target=null;double x=where==1?t.width*.30:t.width*.75;
     for(Cell a:t.cells)if(Track.degree(a)>0&&(target==null||Math.abs(a.x-x)+Math.abs(a.y-5)<Math.abs(target.x-x)+Math.abs(target.y-5)))target=a;
     Race.Pilot p=g.race.racers[0];p.cell=target;p.wx=target.x+.5;p.wy=target.y+.5;p.to=null;p.progress=0;}
    Preview25.save(g,out.resolve(String.format("fase-%02d-%d.png",c+1,where)));
   }
  }
  g.story.cinema(0);Preview25.save(g,out.resolve("apresentador-preto.png"));
  // A 2.6 save with Alexandre in the roster is migrated without losing progress or cosmetics.
  g.profile.choose(4);g.profile.award("migration-coins",1);g.profile.award("migration-more",1);check(g.profile.purchaseOrEquip(4,1),"Catálogo do apresentador permanece intacto");int balance=g.profile.coins();int[] legacy={4,1,2,3};g.profile.saveStory(7,9,456,legacy,7,4);
  Game loaded=new Game();loaded.setSize(Game.W,Game.H);check(loaded.story.chapter==7&&loaded.story.unlocked==9&&loaded.story.seed==456,"Migração preserva capítulo e semente");
  for(int who:loaded.story.cast)check(who!=4,"Migração remove apresentador da escalação");check(loaded.profile.coins()==balance,"Migração preserva moedas");check(loaded.profile.owns(4,1)&&loaded.profile.outfit(4)==1,"Migração preserva roupas compradas");
  loaded.start(0);for(int who:loaded.race.characters)check(who!=4,"Arcade não escala Alexandre");
  loaded.change(Game.Page.STORY_MENU);loaded.story.menuAction(19);check(loaded.page==Game.Page.CHARACTERS,"Seleção de corrida separada da loja");Preview25.save(loaded,out.resolve("selecao-corredores.png"));check(loaded.hits.size()==10,"Nove corredores e botão voltar");loaded.act(4);check(loaded.profile.racingCharacter()==5,"Quinta opção é Trump, não o apresentador");
  for(int sc=0;sc<16;sc++){g.story.cinema(sc);for(int sh=0;sh<StoryData.LINES[sc].length;sh++){g.story.shot=sh;g.story.elapsed=2.7;Preview25.save(g,out.resolve(String.format("cena-%02d-plano-%02d.png",sc,sh)));}}
  System.out.println("OK: "+checks+" verificações da ambientação, 45 vistas reais das 15 fases e migração do apresentador.");
 }
}
