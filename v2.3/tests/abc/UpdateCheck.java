package abc;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;

public class UpdateCheck {
    static int checks;
    static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    static void paint(Game game,Path dir,String name)throws Exception{
        BufferedImage image=new BufferedImage(Game.W,Game.H,BufferedImage.TYPE_INT_RGB);Graphics2D g=image.createGraphics();game.paint(g);g.dispose();ImageIO.write(image,"png",dir.resolve(name+".png").toFile());
    }
    public static void main(String[] args)throws Exception{
        Path dir=Paths.get(args[0]);Files.createDirectories(dir);Path file=dir.resolve("test-profile.properties");Files.deleteIfExists(file);
        Profile profile=new Profile(file);check(profile.coins()==0,"New progress starts without purchased coins");
        check(!profile.purchaseOrEquip(0,1)&&profile.coins()==0,"Insufficient balance cannot buy");
        check(profile.award("one-finish",1)==120,"Winning grants 120 coins");
        check(profile.award("one-finish",1)==0&&profile.coins()==120,"Same match cannot pay twice");
        check(profile.purchaseOrEquip(0,1)&&profile.coins()==40,"Buying shirt deducts price");
        check(profile.purchaseOrEquip(0,1)&&profile.coins()==40,"Re-equipping is free");
        check(profile.choose(2),"Selecting character saves");
        Profile loaded=new Profile(file);check(loaded.coins()==40&&loaded.outfit(0)==1&&loaded.character()==2,"Progress survives reload");
        check(!loaded.owns(2,1),"Clothes belong to the selected character");
        Path bad=dir.resolve("directory-instead-of-file");Files.createDirectories(bad);Profile failure=new Profile(bad);
        check(failure.award("failure",1)==0&&failure.coins()==0,"Failed save does not report a reward");

        System.setProperty("planalto.profile",dir.resolve("ui-profile.properties").toString());Files.deleteIfExists(Paths.get(System.getProperty("planalto.profile")));
        Game game=new Game();game.setSize(Game.W,Game.H);game.uiTime=.7;paint(game,dir,"00-menu");
        check(game.page==Game.Page.HOME&&game.hits.size()==3,"Home has Solo, Multiplayer, Personalization");
        game.act(2);paint(game,dir,"01-loja");check(game.page==Game.Page.WARDROBE&&game.hits.size()==27,"Wardrobe opens with characters, clothes, preview controls and tabs");
        game.act(20);check(game.candidate==2,"Wardrobe selects Cury");
        game.act(6);check(game.shopOutfit==3&&game.profile.outfit(2)==0,"Trying an outfit does not equip or purchase");
        game.act(7);check(game.profile.coins()==0&&game.profile.outfit(2)==0,"UI cannot equip a locked outfit without coins");
        game.profile.award("demo-win",1);game.act(5);game.act(7);
        check(game.shopConfirm&&game.profile.coins()==120&&!game.profile.owns(2,2),"Review does not purchase");
        game.act(7);check(game.profile.coins()==0&&game.profile.owns(2,2)&&game.profile.outfit(2)==0,"Confirmed purchase adds outfit without auto-equipping");
        game.act(7);check(game.profile.coins()==0&&game.profile.outfit(2)==2,"Equip uses purchased outfit for free");paint(game,dir,"02-paleto");
        game.act(9);game.act(0);paint(game,dir,"03-pistas");check(game.page==Game.Page.MENU&&game.hits.size()==6,"Solo opens track selection");
        game.seeds[0]=12;game.act(3);check(game.page==Game.Page.RACE&&game.race.characters[0]==2&&game.outfits[0]==2,"Solo uses saved character and clothes");
        Race race=game.race;race.countdown=0;race.untilShift=100;Race.Pilot pilot=race.racers[0];
        int direction=-1;for(int d=0;d<4;d++)if(pilot.cell.next[d]!=null){direction=d;break;}
        check(direction>=0,"Start has a passage");race.tick(.02,direction,false);check(pilot.walking&&pilot.travel>0,"Actual movement drives footsteps");
        while(pilot.to!=null)race.tick(.01,-1,false);double distance=pilot.travel;
        race.tick(.01,-1,false);check(!pilot.walking&&pilot.travel==distance,"Idle stops the running cycle");
        int blocked=-1;for(int d=0;d<4;d++)if(pilot.cell.next[d]==null){blocked=d;break;}
        if(blocked>=0){race.tick(.01,blocked,false);check(!pilot.walking&&pilot.travel==distance,"Walking into a wall does not animate a run");}
        game.advance(.016);paint(game,dir,"04-corrida");game.menu();game.act(1);paint(game,dir,"05-conexao");check(game.page==Game.Page.CONNECT,"Multiplayer opens connection screen");
        System.out.println("OK: "+checks+" verificações de menu, loja, progresso e animação.");
    }
}
