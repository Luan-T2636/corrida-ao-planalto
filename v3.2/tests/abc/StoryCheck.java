package abc;
import java.nio.file.*;
import java.util.*;
import java.awt.*;
import java.awt.image.*;
import javax.imageio.*;
public class StoryCheck {
 static int checks;static void check(boolean ok,String s){checks++;if(!ok)throw new AssertionError(s);}
 public static void main(String[] args)throws Exception{
  Path out=Paths.get(args[0]);Files.createDirectories(out);System.setProperty("planalto.profile",out.resolve("story-test.properties").toString());Files.deleteIfExists(Paths.get(System.getProperty("planalto.profile")));
  Game g=new Game();g.setSize(Game.W,Game.H);g.profile.choose(1);g.profile.award("test",1);int coins=g.profile.coins();g.story.fresh();check(g.page==Game.Page.CINEMA,"Abertura real");long seed=g.story.seed;
  g.story.action(0);double time=g.story.elapsed;g.advance(.2);check(g.story.elapsed==time,"Pausa a cena");g.story.action(0);
  Preview25.save(g,out.resolve("abertura.png"));g.story.endScene();check(g.page==Game.Page.RACE&&g.story.chapter==0,"Abertura entra na fase");
  Game restored=new Game();check(restored.story.seed==seed&&restored.story.scene==-1,"Retoma progresso sem reiniciar a abertura");
  for(int c=0;c<15;c++){
   check(g.story.chapter==c&&g.race.map.level==StoryData.LEVELS[c],"Ordem do roteiro "+c);check(g.race.map.environment==StoryData.ENV[c],"Cenário "+c);
   Set<Integer> cast=new HashSet<>();for(int who:g.race.characters)cast.add(who);check(cast.size()==4&&g.race.characters[0]==1,"Elenco estável");
   g.race.racers[0].finish=12;g.race.racers[0].place=2;g.race.racers[1].finish=10;g.race.racers[1].place=1;
   g.story.complete();check(g.page==Game.Page.CINEMA&&g.story.scene==c+1,"Cena depois da chegada");
   if(c==14){g.story.shot=1;check(g.story.dialogue().contains("outro caminho"),"Final reconhece derrota");}
   Preview25.save(g,out.resolve(String.format("cena-%02d.png",c+1)));g.story.endScene();
  }
  check(g.story.chapter==15&&g.page==Game.Page.STORY_MENU,"Campanha concluída");check(g.profile.coins()==coins,"Pular cenas não paga moedas");
  Game r=new Game();check(r.story.chapter==15&&r.story.unlocked==14,"Conclusão persistida");r.story.menuAction(18);check(r.race.map.level==12,"Repetir capítulo final usa regra original");
  g.story.chapter=3;g.story.startChapter();g.race.time=3;g.banter.enabled=false;Preview25.save(g,out.resolve("aviao-jogavel.png"));
  g.story.chapter=6;g.story.startChapter();Preview25.save(g,out.resolve("selva-jogavel.png"));
  g.story.chapter=9;g.story.startChapter();Preview25.save(g,out.resolve("casa-branca-jogavel.png"));
  g.menu();g.act(0);Preview25.save(g,out.resolve("menu-historia.png"));g.story.menuAction(2);check(!g.story.active&&g.page==Game.Page.MENU,"Arcade separado");Preview25.save(g,out.resolve("arcade.png"));
  for(int who:ElectionTheme.PLAYABLE){g.profile.choose(who);g.story.fresh();check(g.story.cast[0]==who,"Todos podem protagonizar");Set<Integer> set=new HashSet<>();for(int v:g.story.cast)set.add(v);check(set.size()==4,"Sem duplicatas");}
  Race cargo=new Race(13,17,1);cargo.countdown=0;StageRules.Feature f=cargo.map.challenge.features.get(0);Race.Pilot p=cargo.racers[0];p.wx=cargo.map.challenge.cargoX(f,.01);p.wy=f.y+.5;p.cell=cargo.map.at((int)p.wx,(int)p.wy);cargo.tick(.01,-1,false);check(p.falls==1,"Bagagem tem efeito real");
  Race spot=new Race(14,17,1);check(spot.elimination!=null&&spot.map.challenge==null,"Praça usa eliminação e mantém corredores");check(Story.TEST_ALL_CHAPTERS,"Capítulos liberados para teste");
  g.story.cinema(0);g.story.action(4);check(g.story.captionSize==27,"Legenda ajustável");g.story.elapsed=44;g.story.advance(2);check(g.story.shot==1,"Avanço automático de plano");Files.delete(g.profile.file);Files.createDirectory(g.profile.file);g.story.endScene();check(g.story.scene==0&&g.story.paused,"Falha ao salvar mantém cena válida");Preview25.save(g,out.resolve("falha-salvar.png"));Files.delete(g.profile.file);
  System.out.println("OK: "+checks+" verificações de história, elenco, progresso, cenas, finais e novos efeitos.");
 }
}
