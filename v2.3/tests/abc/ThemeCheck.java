package abc;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashSet;
import javax.imageio.ImageIO;

/** Integration checks for selection, event dialogue, and the fourth racer. */
public class ThemeCheck {
    static void check(boolean pass,String message){if(!pass)throw new AssertionError(message);}
    static void paint(Game game,File dir,String name)throws Exception{
        BufferedImage out=new BufferedImage(Game.W,Game.H,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=out.createGraphics();game.paint(g);g.dispose();ImageIO.write(out,"png",new File(dir,name+".png"));
    }
    public static void main(String[] args)throws Exception{
        File out=new File(args[0]);out.mkdirs();
        Game game=new Game();game.setSize(Game.W,Game.H);
        for(int i=0;i<3;i++){game.seeds[i]=12;game.previews[i]=Track.playable(i,12);}
        paint(game,out,"00-menu");
        check(game.hits.size()==3,"Home has two modes and personalization");
        for(int selected=0;selected<3;selected++){
            check(game.profile.choose(selected),"Character choice saved");game.candidate=selected;game.start(2);
            check(game.race.map.level==2&&game.race.characters[0]==selected,"Selection applied");
            HashSet<Integer> cast=new HashSet<>();for(int who:game.race.characters)cast.add(who);
            check(cast.size()==4&&game.race.characters[3]==3,"Four distinct racers, Renan always bot");
            check(game.race.racers.length==4&&game.race.map.start.length==4,"Fourth spawn exists");
            game.menu();
        }
        game.profile.choose(0);
        game.candidate=0;game.start(0);Race r=game.race;Banter b=game.banter;
        r.countdown=0;r.time=10;r.racers[0].falls++;
        b.update(r);check(b.speaker==0&&b.event.equals("fall")&&b.visible(r),"Fall triggers selected candidate");
        double next=b.nextAt;String message=b.line;
        r.time=11;r.racers[1].falls++;b.update(r);
        check(b.nextAt==next&&b.line.equals(message),"Dialogue is rate limited");
        b.toggle();check(!b.visible(r),"B disables dialogue");b.toggle();
        r.time=40;r.animation=.2;b.update(r);
        check(b.speaker==4&&b.event.equals("motion0"),"Xandão reacts to actual rotation");
        paint(game,out,"01-praca-fala");
        // Listening must not consume simulation RNG or alter positions.
        Race observed=new Race(2,17),control=new Race(2,17);Banter passive=new Banter();passive.reset(observed);
        for(int n=0;n<2500;n++){observed.tick(.01,-1,false);passive.update(observed);control.tick(.01,-1,false);}
        for(int i=0;i<4;i++)check(observed.racers[i].cell.u==control.racers[i].cell.u&&observed.racers[i].cell.v==control.racers[i].cell.v&&observed.racers[i].x()==control.racers[i].x()&&observed.racers[i].y()==control.racers[i].y(),"Dialogue cannot change race decisions");
        for(int level=0;level<3;level++){
            game.start(level);game.race.countdown=0;
            Race.Pilot p=game.race.racers[0];
            if(level==0){p.cell=game.race.map.rooms.get(1).tile[5][3];game.race.animation=.35;}
            else if(level==1){p.cell=game.race.map.rooms.get(2).tile[5][0];p.wx=p.cell.x+.5;p.wy=p.cell.y+.5;game.race.map.slideTo(.6);}
            else {p.cell=game.race.map.switches.get(0);game.race.requestSwap(0);game.race.tick(.4,-1,false);}
            game.banter.say(game.race,4,"motion"+level,0,Banter.MOTION[level][0]);
            paint(game,out,"0"+(level+2)+"-fase-"+(level+1));
            p.cell=game.race.map.goal;p.wx=p.cell.x+.5;p.wy=p.cell.y+.5;game.race.animation=-1;
            paint(game,out,"chegada-"+(level+1));
        }
        game.change(Game.Page.PAUSE);paint(game,out,"pausa");
        game.race.racers[0].place=4;game.change(Game.Page.RESULT);paint(game,out,"resultado");
        game.change(Game.Page.FINAL);paint(game,out,"final");
        System.out.println("OK: seleção, quatro participantes, bot, falas reativas, intervalo, opção B, narrador e renderização.");
    }
}
