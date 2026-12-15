package abc;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import static abc.Track.*;

public class PreviewScenes {
    public static void main(String[] args)throws Exception{
        Game game=new Game();game.setSize(Game.W,Game.H);
        for(int level=0;level<3;level++){
            game.seeds[level]=12;game.start(level);Race r=game.race;r.countdown=0;
            if(level==0){
                for(int i=0;i<415;i++)r.tick(.01,-1,false);
                Trap trap=r.map.traps.get(0);Race.Pilot p=r.racers[0];
                for(Sensor sensor:r.map.sensors)if(sensor.room==trap.cell.room&&sensor.column==0){
                    p.checkpoint=sensor.room.tile[trap.cell.v][0];p.checkpointIndex=r.map.sensors.indexOf(sensor);
                }
                int direction=-1;
                for(int d=0;d<4;d++)if(trap.cell.next[d]!=null&&trap.cell.next[d].room==trap.cell.room){
                    p.cell=trap.cell.next[d];direction=(d+2)%4;
                }
                int falls=p.falls;
                for(int i=0;i<40&&p.falls==falls;i++)r.tick(.01,direction,false);
            }else if(level==1){
                for(int i=0;i<160;i++)r.tick(.01,-1,false);
                Race.Pilot p=r.racers[0];Room middle=r.map.rooms.get(2);
                p.cell=middle.tile[5][0];p.wx=p.cell.x+.5;p.wy=p.cell.y+.5;
            }else{
                Race.Pilot p=r.racers[0];p.cell=r.map.switches.get(0);
                r.requestSwap(0);
                for(int i=0;i<45;i++)r.tick(.01,-1,false);
            }
            BufferedImage image=new BufferedImage(Game.W,Game.H,BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics=image.createGraphics();game.paint(graphics);graphics.dispose();
            ImageIO.write(image,"png",new File(args[0]+"/pista-"+(level+1)+".png"));
        }
    }
}
