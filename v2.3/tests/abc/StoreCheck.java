package abc;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Purchase flow through mouse hit areas, local persistence and failure rollback. */
public class StoreCheck {
 static int checks;
 static void check(boolean yes,String why){checks++;if(!yes)throw new AssertionError(why);}
 static void paint(Game game,Path dir,String name)throws Exception{
  BufferedImage im=new BufferedImage(Game.W,Game.H,BufferedImage.TYPE_INT_RGB);
  Graphics2D g=im.createGraphics();game.paint(g);g.dispose();
  if(name!=null)ImageIO.write(im,"png",dir.resolve(name+".png").toFile());
 }
 static void click(Game game,int id,Path dir)throws Exception{
  paint(game,dir,null);Rectangle r=game.hits.get(id);check(!r.isEmpty(),"Action has a visible hit area "+id);
  MouseEvent e=new MouseEvent(game,MouseEvent.MOUSE_PRESSED,System.currentTimeMillis(),0,r.x+r.width/2,r.y+r.height/2,1,false);
  check(game.hit(e)==id,"Visual action matches mouse hit "+id);game.act(game.hit(e));
 }
 public static void main(String[] args)throws Exception{
  Path dir=Paths.get(args[0]);Files.createDirectories(dir);
  Path file=dir.resolve("store-profile.properties");Files.deleteIfExists(file);
  System.setProperty("planalto.profile",file.toString());Game game=new Game();game.setSize(Game.W,Game.H);
  game.profile.award("preview-win",1);game.uiTime=.35;
  paint(game,dir,"00-menu");click(game,2,dir);
  click(game,4,dir);check(game.shopOutfit==1&&!game.profile.owns(0,1)&&game.profile.coins()==120,"Try-on never charges or unlocks");
  paint(game,dir,"01-loja");
  click(game,7,dir);check(game.shopConfirm&&game.profile.coins()==120,"Review requires confirmation");
  paint(game,dir,"02-confirmacao");
  MouseEvent oldButton=new MouseEvent(game,MouseEvent.MOUSE_PRESSED,0,0,1140,483,1,false);
  check(game.hit(oldButton)!=7,"Repeated click on review position cannot confirm purchase");
  click(game,16,dir);check(!game.shopConfirm&&game.profile.coins()==120&&!game.profile.owns(0,1),"Cancel leaves coins and ownership intact");
  click(game,7,dir);click(game,5,dir);check(!game.shopConfirm&&!game.profile.owns(0,2),"Selecting another item clears pending confirmation");
  click(game,4,dir);click(game,7,dir);click(game,7,dir);
  check(game.profile.coins()==40&&game.profile.owns(0,1)&&game.profile.outfit(0)==0,"Confirm charges 80 once, preserves equipped outfit");
  check(game.shopFlash>0,"Purchase triggers unlock feedback");paint(game,dir,"03-compra-concluida");
  click(game,7,dir);check(game.profile.coins()==40&&game.profile.outfit(0)==1,"Owned item equips without charging");
  paint(game,dir,"04-roupa-equipada");
  click(game,15,dir);check(game.shopOwnedOnly&&game.shopOutfit==1,"Wardrobe shows saved outfit");
  paint(game,dir,"05-guarda-roupa");check(game.hits.get(5).isEmpty()&&game.hits.get(6).isEmpty(),"Unowned clothes have no inventory hit target");
  game.act(6);check(game.shopOutfit==1,"Inventory cannot preview a hidden locked item");
  click(game,14,dir);click(game,6,dir);click(game,7,dir);
  check(!game.shopConfirm&&!game.profile.owns(0,3)&&game.profile.coins()==40,"Insufficient funds cannot confirm or charge");
  for(int d=0;d<4;d++){click(game,10+d,dir);check(game.previewDirection==d,"Preview supports direction "+d);}
  boolean moving=game.previewRun;click(game,8,dir);check(game.previewRun!=moving,"Run toggle works");
  Profile reloaded=new Profile(file);check(reloaded.coins()==40&&reloaded.owns(0,1)&&reloaded.outfit(0)==1,"Existing profile format persists coins, clothes and equipment");
  Path bad=dir.resolve("bad-profile");Files.createDirectories(bad);Profile failing=new Profile(bad);failing.data.setProperty("coins","120");
  check(!failing.purchase(0,1)&&failing.coins()==120&&!failing.owns(0,1),"Failed save rolls back purchase and balance");
  game.act(9);game.act(0);game.seeds[0]=12;game.act(3);
  check(game.outfits[0]==1,"Race uses equipped outfit after shopping");
  for(int level=0;level<3;level++){game.seeds[level]=12;game.start(level);game.race.countdown=0;paint(game,dir,"pista-"+(level+1));}
  System.out.println("OK: "+checks+" verificações de loja, confirmação, cancelamento, inventário, mouse e persistência.");
 }
}
