package abc;
import java.awt.*;import java.awt.event.*;import java.awt.image.*;import java.nio.file.*;import java.util.*;import javax.imageio.*;
public class Acceptance28{
 static int checks;static void ok(boolean y,String why){checks++;if(!y)throw new AssertionError(why);}
 static BufferedImage paint(Game game){BufferedImage i=new BufferedImage(Game.W,Game.H,BufferedImage.TYPE_INT_RGB);Graphics2D g=i.createGraphics();game.paint(g);g.dispose();return i;}
 static void geometry(Game game){paint(game);for(int i=0;i<game.hits.size();i++){Rectangle a=game.hits.get(i);if(a.isEmpty())continue;ok(a.x>=0&&a.y>=0&&a.getMaxX()<=Game.W&&a.getMaxY()<=Game.H,"Botão dentro da tela");for(int j=0;j<i;j++)ok(!a.intersects(game.hits.get(j)),"Alvos sem sobreposição");}}
 static BufferedImage sprite(RunnerArt art,int who,int outfit,int facing,double phase){BufferedImage i=new BufferedImage(220,250,BufferedImage.TYPE_INT_ARGB);Graphics2D g=i.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);g.translate(110,166);g.scale(180,180);RunnerArt.Pose p=RunnerArt.Pose.preview(0,true);p.facing=facing;p.phase=phase;art.draw(g,who,outfit,p,0,0,0,0);g.dispose();return i;}
 static int hash(BufferedImage i){return Arrays.hashCode(i.getRGB(0,0,i.getWidth(),i.getHeight(),null,0,i.getWidth()));}
 static int diff(BufferedImage a,BufferedImage b,int x0,int y0,int x1,int y1){int n=0;for(int y=y0;y<y1;y++)for(int x=x0;x<x1;x++)if(a.getRGB(x,y)!=b.getRGB(x,y))n++;return n;}
 public static void main(String[] args)throws Exception{
  Path out=Paths.get(args[0]);Files.createDirectories(out);Path file=out.resolve("perfil.properties");Files.deleteIfExists(file);System.setProperty("planalto.profile",file.toString());Game game=new Game();game.setSize(Game.W,Game.H);
  for(Game.Page p:Game.Page.values())ok(!p.name().equals("WARDROBE"),"Não existe página de loja");game.act(2);ok(game.page==Game.Page.CHARACTERS,"Menu abre corredores, não loja");geometry(game);ok(game.hits.size()==10,"Nove corredores e voltar");
  game.act(1);ok(game.profile.racingCharacter()==1&&game.page==Game.Page.HOME,"Seleção e volta ao menu");
  for(int i=0;i<3;i++)game.profile.award("antes-"+i,1);ok(game.profile.purchaseOrEquip(1,3),"Teste prepara figurino existente");int coins=game.profile.coins();Profile loaded=new Profile(file);ok(loaded.coins()==coins&&loaded.outfit(1)==3&&loaded.owns(1,3),"Perfil anterior preserva saldo e figurino");
  Set<Integer> assets=new HashSet<>();int count=0;
  for(int who=0;who<10;who++)for(int o=0;o<Outfits.count(who);o++){
   BufferedImage art=ReferenceArt.sprite(who,o);assets.add(hash(art));count++;
   Set<Integer> angles=new HashSet<>();for(int d=0;d<4;d++){BufferedImage a=sprite(game.runnerArt,who,o,d,.4),b=sprite(game.runnerArt,who,o,d,Math.PI+.4);angles.add(hash(a));ok(diff(a,b,0,100,220,205)>45,"Braços alternam "+who+"/"+o+"/"+d);ok(diff(a,b,0,205,220,248)>30,"Pernas alternam "+who+"/"+o+"/"+d);}
   ok(angles.size()==4,"Quatro vistas diferentes "+who+"/"+o);
  }
  ok(count==56&&assets.size()==56,"56 figurinos originais preservados");
  for(int level=0;level<15;level++){
   game.start(level);ok(game.outfits[0]==3,"Roupa equipada na corrida");ok(MazeFurniture.internalCount(game.race.map)>20,"Ambientação integra paredes internas");
   for(int who:game.race.characters)ok(who!=4,"Alexandre somente apresentador");
   game.race.countdown=0;game.race.time=2;game.change(Game.Page.PAUSE);geometry(game);game.act(0);ok(game.page==Game.Page.RACE,"Retomar corrida");
   if(level<3)ImageIO.write(paint(game),"png",out.resolve("pista-"+(level+1)+".png").toFile());
  }
  game.start(0);game.race.countdown=0;Race.Pilot p=game.race.racers[0];RunnerArt.Pose pose=new RunnerArt.Pose();p.travel=5;p.walking=false;for(int i=0;i<120;i++)pose.update(p,1./60);ok(pose.effort<.001&&Math.abs(pose.phase-5*Math.PI*2/1.7)<1e-9,"Parado não pedala");
  game.held.add(KeyEvent.VK_D);game.held.add(KeyEvent.VK_W);ok(game.direction()==3,"Última direção tem prioridade");game.held.remove(KeyEvent.VK_W);ok(game.direction()==0,"Soltar curva volta à direção segurada");game.change(Game.Page.PAUSE);ok(game.direction()==-1,"Pausa limpa teclas");
  game.change(Game.Page.RACE);long[] ms=new long[60];for(int i=0;i<ms.length;i++){long t=System.nanoTime();paint(game);ms[i]=(System.nanoTime()-t)/1000000;}Arrays.sort(ms);System.out.println("Renderização real headless: mediana "+ms[30]+" ms; p95 "+ms[57]+" ms. Não mede a tela do Windows.");
  game.menu();ImageIO.write(paint(game),"png",out.resolve("menu-2.8.png").toFile());
  System.out.println("OK: "+checks+" verificações de menus, preservação de perfil, 56 roupas articuladas em 4 direções e cenários internos.");
 }
}
