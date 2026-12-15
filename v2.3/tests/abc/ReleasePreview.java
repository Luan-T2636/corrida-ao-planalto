package abc;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Previews rendered by the actual 2.2 game code; not a recording of a human match. */
public class ReleasePreview {
    static void paint(Game game,Path dir,String name)throws Exception{
        BufferedImage image=new BufferedImage(Game.W,Game.H,BufferedImage.TYPE_INT_RGB);Graphics2D g=image.createGraphics();game.paint(g);g.dispose();ImageIO.write(image,"png",dir.resolve(name+".png").toFile());
    }
    public static void main(String[] args)throws Exception{
        Path dir=Paths.get(args[0]);Files.createDirectories(dir);
        Path profile=Paths.get(args[1]);Files.deleteIfExists(profile);System.setProperty("planalto.profile",profile.toString());
        Game game=new Game();game.setSize(Game.W,Game.H);game.uiTime=.4;
        game.profile.choose(9);game.candidate=9;paint(game,dir,"00-menu");
        game.act(2);paint(game,dir,"01-loja-xi");game.act(17);paint(game,dir,"02-personagens");game.act(8);game.act(9);game.act(0);paint(game,dir,"03-pistas");
        for(int level=0;level<3;level++){
            game.seeds[level]=12;game.start(level);Race r=game.race;r.countdown=0;r.untilShift=3.2;game.banter.enabled=false;
            Race.Pilot p=r.racers[0];Track.Room exit=r.map.rooms.get(2);p.cell=exit.tile[3][2];p.wx=p.cell.x+.5;p.wy=p.cell.y+.5;p.returnFlash=0;
            for(Track.Trap trap:r.map.traps)trap.trigger();paint(game,dir,"04-pista-"+(level+1));
            p.cell=r.map.goal;p.wx=p.cell.x+.5;p.wy=p.cell.y+.5;paint(game,dir,"05-chegada-"+(level+1));
        }
        // A compact animation shows the shared animated renderer for all nine runners.
        Path frames=Paths.get(args[2]);Files.createDirectories(frames);
        for(int n=0;n<48;n++){
            BufferedImage image=new BufferedImage(1080,600,BufferedImage.TYPE_INT_RGB);Graphics2D g=image.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            Game.fill(g,Game.PAPER,0,0,1080,600);Game.text(g,"CORRIDA AO PLANALTO  /  PERSONAGENS 2.2",32,42,24,true,Game.NAVY);
            for(int i=0;i<ElectionTheme.PLAYABLE.length;i++){
                int who=ElectionTheme.PLAYABLE[i],x=30+i%3*356,y=65+i/3*172;
                Game.fill(g,Color.WHITE,x,y,340,153);Graphics2D z=(Graphics2D)g.create();z.translate(x+67,y+115);z.scale(119,119);
                game.runnerArt.draw(z,who,0,RunnerArt.Pose.preview(n/24.,true),n/24.,0,0,0);z.dispose();
                ElectionTheme.name(g,who,x+131,y+61,18,true,Game.NAVY);Game.text(g,ElectionTheme.COUNTRIES[who],x+131,y+91,15,false,Game.MUTED);
            }
            g.dispose();ImageIO.write(image,"png",frames.resolve(String.format("%03d.png",n)).toFile());
        }
        System.out.println("OK: prévias da versão 2.2 renderizadas.");
    }
}
