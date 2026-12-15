package abc;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;

/** Regression checks for the 2.2 roster, temporary hazards and challenge checkpoints. */
public class ReleaseCheck {
    static int checks;
    static void check(boolean yes,String message){checks++;if(!yes)throw new AssertionError(message);}
    static void paint(Game game,Path dir,String name)throws Exception{
        BufferedImage image=new BufferedImage(Game.W,Game.H,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics();game.paint(g);g.dispose();
        ImageIO.write(image,"png",dir.resolve(name+".png").toFile());
    }
    static void at(Race.Pilot p,Track.Cell cell){p.cell=cell;p.to=null;p.progress=0;p.wx=cell.x+.5;p.wy=cell.y+.5;p.immunity=0;}
    static void noBots(Race r){for(int i=1;i<4;i++)r.racers[i].finish=1;r.countdown=0;r.untilShift=1000;}
    public static void main(String[] args)throws Exception{
        Path dir=Paths.get(args[0]);Files.createDirectories(dir);
        Path profile=dir.resolve("release-profile.properties");Files.deleteIfExists(profile);
        System.setProperty("planalto.profile",profile.toString());
        Game game=new Game();game.setSize(Game.W,Game.H);game.uiTime=.4;
        check(ElectionTheme.PLAYABLE.length==9,"Nine selectable runners");
        game.profile.award("legacy-win",1);game.profile.purchaseOrEquip(0,1);
        for(int who:ElectionTheme.PLAYABLE){
            check(game.profile.choose(who),"Choose runner "+who);
            Profile reloaded=new Profile(profile);
            check(reloaded.character()==who&&reloaded.coins()==40&&reloaded.outfit(0)==1,"Legacy wardrobe survives runner change");
            check(ElectionTheme.HEADS[who].getWidth()>250&&ElectionTheme.HEADS[who].getHeight()>250,"Sharp portrait exists");
            for(int level=0;level<3;level++){
                game.seeds[level]=12;game.start(level);Race r=game.race;
                Set<Integer> cast=new HashSet<>();for(int n:r.characters)cast.add(n);
                check(r.characters[0]==who&&cast.size()==4,"All characters playable against three distinct bots");
                noBots(r);game.banter.reset(r);r.time=10;r.racers[0].falls++;game.banter.update(r);
                check(game.banter.speaker==who&&game.banter.event.equals("fall"),"Every runner supports event captions");
            }
        }
        check(!game.profile.choose(4),"Announcer is not a racing candidate");
        game.menu();game.act(2);paint(game,dir,"00-loja");game.act(17);paint(game,dir,"01-personagens");
        check(game.page==Game.Page.CHARACTERS&&game.hits.size()==10,"Roster has nine choices and back button");
        for(int i=0;i<ElectionTheme.PLAYABLE.length;i++){
            if(game.page!=Game.Page.CHARACTERS)game.act(17);
            paint(game,dir,"selecao-"+i);game.act(i);
            check(game.page==Game.Page.WARDROBE&&game.candidate==ElectionTheme.PLAYABLE[i],"Roster action selects and opens wardrobe");
        }
        for(int level=0;level<3;level++)for(int seed=1;seed<=20;seed++){
            Race r=new Race(level,seed);noBots(r);Track t=r.map;
            check(t.traps.size()>=8&&t.traps.size()<=12,"Moderate trap count on each track");
            int holes=0,spikes=0;
            for(Track.Trap trap:t.traps){
                check(!trap.revealed&&trap.active==0,"Every trap starts concealed");
                if(trap.kind==Track.Trap.Kind.HOLE){holes++;check(trap.hint,"Hole has three-line hint");}
                else {spikes++;check(!trap.hint&&!trap.cell.inside[trap.side]&&!trap.cell.port[trap.side],"Spike emerges from a real closed wall, without a hint");}
                for(Track.Sensor sensor:t.sensors)if(sensor.room==trap.cell.room)check(Math.abs(sensor.column-trap.cell.u)>=2,"Safe space around each checkpoint");
                Race.Pilot p=r.racers[0];Track.Cell saved=p.checkpoint;int falls=p.falls;at(p,trap.cell);r.tick(.01,-1,false);
                check(p.falls==falls+1&&p.cell==saved&&trap.revealed&&Math.abs(trap.active-4)<.0001,"Activation kills and reveals for four seconds");
                trap.tick(3.99);check(trap.revealed&&trap.active>0,"Still visible before four seconds");
                // A different runner still dies while a previously activated trap is visible.
                Race.Pilot other=r.racers[1];other.finish=-1;r.human[1]=true;at(other,trap.cell);int previous=other.falls;
                r.tickAll(.001,new int[]{-1,-1,-1,-1},new boolean[4]);
                check(other.falls==previous+1&&trap.active==4,"Visible traps remain lethal to other runners");other.finish=1;
                trap.tick(4.001);check(!trap.revealed&&trap.active==0,"Trap hides again after the timer");
                at(p,trap.cell);falls=p.falls;r.tick(.001,-1,false);check(p.falls==falls+1&&trap.revealed,"Hidden trap can trigger again");
                trap.active=0;trap.revealed=false;
            }
            check(holes>=4&&spikes>=4,"Both types distributed throughout each track");
            for(Track.Sensor sensor:t.sensors){
                check(sensor.room.label.isEmpty(),"Checkpoint stays on static ground");
                boolean before=false;for(Track.Room room:t.rooms)if(!room.label.isEmpty()&&room.x==sensor.room.x+sensor.room.w)before=true;
                check(before&&sensor.column==sensor.room.w-1,"Checkpoint remains before a moving challenge");
            }
            for(Track.Room moving:t.rooms)if(!moving.label.isEmpty()){
                Track.Trap exitTrap=null;
                for(Track.Trap trap:t.traps)if(trap.cell.room.x==moving.x+moving.w){exitTrap=trap;break;}
                if(exitTrap==null)continue;
                Track.Sensor before=null;
                for(Track.Sensor sensor:t.sensors)if(sensor.x()<moving.x&&(before==null||sensor.x()>before.x()))before=sensor;
                if(before==null)continue;
                Race.Pilot p=r.racers[0];p.checkpoint=before.room.tile[3][before.column];p.checkpointIndex=t.sensors.indexOf(before);
                at(p,exitTrap.cell);r.tick(.001,-1,false);
                check(p.cell==p.checkpoint&&p.cell.x<moving.x,"Death after challenge returns before that challenge");
            }
            if(seed==12){
                game.race=r;game.viewer=0;game.change(Game.Page.RACE);game.banter.enabled=false;
                for(Track.Trap trap:t.traps)trap.trigger();at(r.racers[0],t.rooms.get(2).tile[3][2]);
                r.racers[0].returnFlash=0;r.untilShift=3.2;
                paint(game,dir,"02-pista-"+level);
                at(r.racers[0],t.goal);paint(game,dir,"03-chegada-"+level);
                game.banter.enabled=true;
            }
        }
        // Snapshot round-trip includes the same timed reveal on all clients.
        Race server=new Race(0,12,9),client=new Race(0,12,9);server.map.traps.get(0).trigger();
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();Net.writeState(new DataOutputStream(bytes),server);
        Net.readState(new DataInputStream(new ByteArrayInputStream(bytes.toByteArray())),client);
        check(client.map.traps.get(0).revealed&&client.map.traps.get(0).active==4,"Temporary trap visibility is synchronized");
        game.profile.choose(9);game.menu();paint(game,dir,"04-menu-xi");
        System.out.println("OK: "+checks+" verificações da versão 2.2.");
    }
}
