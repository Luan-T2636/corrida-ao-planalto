package abc;

import java.awt.event.KeyEvent;
import java.net.ServerSocket;
import java.nio.file.*;
import javax.swing.SwingUtilities;

/** End-to-end connection, controls and coin award through the actual Game screens. */
public class MenuNetworkCheck {
    static void check(boolean yes,String message){if(!yes)throw new AssertionError(message);}
    interface Condition {boolean ready();}
    static void await(Condition condition,Game... games)throws Exception{
        long deadline=System.currentTimeMillis()+7000;
        while(System.currentTimeMillis()<deadline){
            SwingUtilities.invokeAndWait(()->{for(Game game:games)game.advance(.016);});
            if(condition.ready())return;Thread.sleep(10);
        }
        for(Game g:games)System.out.println(g.page+" "+g.networkMessage+" "+(g.net==null?"no client":g.net.message));
        throw new AssertionError("Timed out during screen flow");
    }
    public static void main(String[] args)throws Exception{
        Path dir=Paths.get(args[0]);Files.createDirectories(dir);
        System.setProperty("planalto.profile",dir.resolve("host.properties").toString());Files.deleteIfExists(Paths.get(System.getProperty("planalto.profile")));Game host=new Game();
        System.setProperty("planalto.profile",dir.resolve("guest.properties").toString());Files.deleteIfExists(Paths.get(System.getProperty("planalto.profile")));Game guest=new Game();guest.profile.choose(1);
        host.setSize(Game.W,Game.H);guest.setSize(Game.W,Game.H);
        int port;try(ServerSocket free=new ServerSocket(0)){port=free.getLocalPort();}
        host.hostText=guest.hostText="127.0.0.1:"+port;
        try{
            SwingUtilities.invokeAndWait(()->{host.act(1);host.act(0);});
            await(()->host.net!=null&&host.net.connected&&host.net.lobby.count==1,host);
            SwingUtilities.invokeAndWait(()->{guest.act(1);guest.act(1);});
            await(()->host.net.lobby.count==2&&guest.net!=null&&guest.net.lobby.count==2,host,guest);
            check(host.page==Game.Page.LOBBY&&guest.page==Game.Page.LOBBY,"Both users reach lobby from menu");
            host.networkAddress="Servidor de teste local";Preview25.save(host,dir.resolve("sala-multiplayer.png"));
            SwingUtilities.invokeAndWait(()->host.act(0));
            await(()->host.page==Game.Page.RACE&&guest.page==Game.Page.RACE,host,guest);
            check(host.viewer==0&&guest.viewer==1,"Camera and controls follow local player");
            Preview25.save(guest,dir.resolve("corrida-multiplayer.png"));
            synchronized(host.hosted){
                Race r=host.hosted.race;r.countdown=0;r.untilShift=100;
                Race.Pilot p=r.racers[guest.viewer];int d=0;while(p.cell.next[d]==null)d++;
                int[] keys={KeyEvent.VK_RIGHT,KeyEvent.VK_DOWN,KeyEvent.VK_LEFT,KeyEvent.VK_UP};guest.held.add(keys[d]);
            }
            await(()->guest.race.racers[guest.viewer].travel>.15,host,guest);
            check(host.race.racers[0].travel==0,"Guest input does not move host");guest.held.clear();
            synchronized(host.hosted){
                Race r=host.hosted.race;Race.Pilot p=r.racers[guest.viewer];Track.Cell goal=r.map.goal;
                Track.Cell from=null;for(Track.Cell n:goal.next)if(n!=null&&n.room==goal.room){from=n;break;}
                check(from!=null,"Finish has a real entrance");p.cell=from;p.to=goal;p.progress=.999;p.speed=Race.PLAYER_SPEED;
            }
            await(()->guest.page==Game.Page.RESULT,host,guest);
            check(guest.reward==120&&guest.profile.coins()==120,"Server-confirmed guest finish pays coins");
            for(int i=0;i<20;i++)SwingUtilities.invokeAndWait(()->guest.advance(.016));
            check(guest.profile.coins()==120,"Repeated snapshots do not pay twice");
            check(new Profile(guest.profile.file).coins()==120,"Network winnings persist on disk");
            SwingUtilities.invokeAndWait(()->host.menu());
            // A finished player keeps the result visible until choosing to return.
            SwingUtilities.invokeAndWait(()->guest.act(0));
            await(()->guest.net==null&&guest.page==Game.Page.CONNECT,guest);
            check(!guest.networkMessage.isEmpty(),"Host shutdown returns guest to connection screen");
        }finally{host.disconnect();guest.disconnect();}
        System.out.println("OK: fluxo real Menu → Criar/Entrar → Sala → Corrida → prêmio salvo → desconexão.");
    }
}
